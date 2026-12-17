package com.magwaykeyboard.keyboard

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputMethodManager
import com.magwaykeyboard.MainActivity
import com.magwaykeyboard.data.ClipboardRepository
import com.magwaykeyboard.engine.BackspaceHandler
import com.magwaykeyboard.engine.CursorController
import com.magwaykeyboard.engine.HangulComposer
import com.magwaykeyboard.engine.PinyinComposer
import com.magwaykeyboard.engine.RomajiKanaComposer
import com.magwaykeyboard.engine.UnicodeComposer
import com.magwaykeyboard.settings.KeyboardSettings
import com.magwaykeyboard.settings.SettingsRepository
import com.magwaykeyboard.suggestion.SuggestionEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

interface InputTarget {
    fun getTextBeforeCursor(maxChars: Int): String
    fun getTextAfterCursor(maxChars: Int): String
    fun commitText(text: String)
    fun deleteSurrounding(beforeLength: Int, afterLength: Int)
    fun performEnterAction(): Boolean
    fun moveCursorLeft()
    fun moveCursorRight()
    fun selectAll()
    fun copy()
    fun cut()
    fun paste()
    fun getSelectedText(): String?
}

class ImsInputTarget(
    private val inputConnectionProvider: () -> InputConnection?,
    private val editorInfoProvider: () -> EditorInfo?,
    private val defaultActionSender: () -> Boolean
) : InputTarget {

    private val ic: InputConnection?
        get() = inputConnectionProvider()

    override fun getTextBeforeCursor(maxChars: Int): String {
        return ic?.getTextBeforeCursor(maxChars, 0)?.toString().orEmpty()
    }

    override fun getTextAfterCursor(maxChars: Int): String {
        return ic?.getTextAfterCursor(maxChars, 0)?.toString().orEmpty()
    }

    override fun commitText(text: String) {
        ic?.commitText(text, 1)
    }

    override fun deleteSurrounding(beforeLength: Int, afterLength: Int) {
        val conn = ic ?: return
        val selected = conn.getSelectedText(0)
        if (!selected.isNullOrEmpty() && beforeLength > 0) {
            conn.commitText("", 1)
        } else {
            conn.deleteSurroundingText(beforeLength, afterLength)
        }
    }

    override fun performEnterAction(): Boolean {
        val conn = ic ?: return false
        val info = editorInfoProvider()
        val action = (info?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
        val isMultiLine = ((info?.inputType ?: 0) and EditorInfo.TYPE_TEXT_FLAG_MULTI_LINE) != 0

        if (!isMultiLine && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            if (defaultActionSender()) return true
        }
        conn.commitText("\n", 1)
        return true
    }

    override fun moveCursorLeft() = CursorController.moveLeft(ic)
    override fun moveCursorRight() = CursorController.moveRight(ic)
    override fun selectAll() = CursorController.selectAll(ic)
    override fun copy() = CursorController.copy(ic)
    override fun cut() = CursorController.cut(ic)
    override fun paste() = CursorController.paste(ic)

    override fun getSelectedText(): String? {
        return ic?.getSelectedText(0)?.toString()
    }
}

data class KeyboardUiState(
    val mode: KeyboardMode = KeyboardMode.MYANMAR,
    val activeLanguage: KeyboardLanguage = KeyboardLanguage.MYANMAR,
    val shifted: Boolean = false,
    val capsLock: Boolean = false,
    val useMyanmarDigits: Boolean = false,
    val activePanel: ActivePanel = ActivePanel.KEYS,
    val suggestions: List<String> = emptyList(),
    val isSensitiveField: Boolean = false,
    val enterLabel: String = "↵",
    val pendingVisualE: Boolean = false
)

class KeyboardController(
    private val context: Context,
    private val scope: CoroutineScope,
    private val settingsRepository: SettingsRepository,
    private val suggestionEngine: SuggestionEngine,
    private val clipboardRepository: ClipboardRepository,
    private val inputTarget: InputTarget
) {
    private val _uiState = MutableStateFlow(KeyboardUiState())
    val uiState: StateFlow<KeyboardUiState> = _uiState.asStateFlow()

    @Volatile
    var latestSettings: KeyboardSettings = KeyboardSettings()
        private set

    private val audioManager by lazy {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    init {
        scope.launch(Dispatchers.IO) {
            suggestionEngine.initialize()
        }
        scope.launch {
            settingsRepository.settingsFlow.collect { settings ->
                val digitsDefaultChanged = latestSettings.defaultMyanmarDigits != settings.defaultMyanmarDigits
                latestSettings = settings
                val lang = KeyboardLanguage.fromCode(settings.activeLanguage)
                _uiState.update { state ->
                    val isSymbolMode = state.mode == KeyboardMode.SYMBOLS_1 || state.mode == KeyboardMode.SYMBOLS_2
                    state.copy(
                        activeLanguage = lang,
                        mode = if (isSymbolMode) state.mode else lang.mode,
                        useMyanmarDigits = if (digitsDefaultChanged) settings.defaultMyanmarDigits else state.useMyanmarDigits
                    )
                }
            }
        }
    }

    fun onStartInput(editorInfo: EditorInfo?) {
        val inputType = editorInfo?.inputType ?: 0
        val imeOptions = editorInfo?.imeOptions ?: 0
        val inputClass = inputType and EditorInfo.TYPE_MASK_CLASS
        val variation = inputType and EditorInfo.TYPE_MASK_VARIATION

        val sensitive = isSensitiveInputType(inputClass, variation, imeOptions)
        val numericOnly = inputClass == EditorInfo.TYPE_CLASS_NUMBER ||
            inputClass == EditorInfo.TYPE_CLASS_PHONE ||
            inputClass == EditorInfo.TYPE_CLASS_DATETIME

        val enterLabel = resolveEnterLabel(imeOptions, inputType)
        val lang = KeyboardLanguage.fromCode(latestSettings.activeLanguage)
        val shouldAutoCap = !sensitive && !numericOnly && shouldAutoCapitalize(lang.mode)

        _uiState.update {
            it.copy(
                activeLanguage = lang,
                mode = if (numericOnly) KeyboardMode.SYMBOLS_1 else lang.mode,
                shifted = shouldAutoCap,
                capsLock = false,
                useMyanmarDigits = latestSettings.defaultMyanmarDigits,
                activePanel = ActivePanel.KEYS,
                suggestions = emptyList(),
                isSensitiveField = sensitive,
                enterLabel = enterLabel,
                pendingVisualE = false
            )
        }
        if (!sensitive) {
            scope.launch(Dispatchers.IO) {
                suggestionEngine.refreshPersonalWords()
            }
            refreshSuggestions()
        }
    }

    fun onSelectionUpdated() {
        _uiState.update { it.copy(pendingVisualE = false) }
        refreshSuggestions()
    }

    fun onKeyPressed(key: KeyModel, overrideOutput: String? = null) {
        triggerFeedback(key.type)

        when (key.type) {
            KeyType.SHIFT -> handleShift()
            KeyType.BACKSPACE -> handleBackspace()
            KeyType.ENTER -> handleEnter()
            KeyType.SPACE -> handleSpace()
            KeyType.LANGUAGE_SWITCH -> cycleLanguage()
            KeyType.MODE_SWITCH -> {
                val target = if (key.targetMode == KeyboardMode.MYANMAR &&
                    (_uiState.value.mode == KeyboardMode.SYMBOLS_1 || _uiState.value.mode == KeyboardMode.SYMBOLS_2)
                ) {
                    _uiState.value.activeLanguage.mode
                } else {
                    key.targetMode ?: _uiState.value.activeLanguage.mode
                }
                _uiState.update {
                    it.copy(
                        mode = target,
                        shifted = false,
                        capsLock = false,
                        activePanel = ActivePanel.KEYS,
                        pendingVisualE = false
                    )
                }
            }
            KeyType.KANA_TOGGLE -> {
                scope.launch {
                    settingsRepository.setJapaneseKatakana(!latestSettings.japaneseKatakana)
                }
            }
            KeyType.CHARACTER -> {
                val text = overrideOutput ?: key.output
                commitCharacterInput(text)
            }
        }
    }

    fun selectLanguage(lang: KeyboardLanguage) {
        triggerFeedback(KeyType.LANGUAGE_SWITCH)
        val autoCap = !_uiState.value.isSensitiveField && shouldAutoCapitalize(lang.mode)
        _uiState.update {
            it.copy(
                activeLanguage = lang,
                mode = lang.mode,
                shifted = autoCap,
                capsLock = false,
                activePanel = ActivePanel.KEYS,
                pendingVisualE = false,
                suggestions = emptyList()
            )
        }
        scope.launch {
            settingsRepository.setActiveLanguage(lang.code)
        }
        refreshSuggestions()
    }

    fun commitEmoji(emoji: String) {
        triggerFeedback(KeyType.CHARACTER)
        _uiState.update { it.copy(pendingVisualE = false) }
        inputTarget.commitText(emoji)
        scope.launch {
            settingsRepository.recordRecentEmoji(emoji)
        }
    }

    fun toggleFavoriteEmoji(emoji: String) {
        triggerFeedback(KeyType.MODE_SWITCH)
        scope.launch {
            settingsRepository.toggleFavoriteEmoji(emoji)
        }
    }

    fun commitSuggestion(word: String) {
        if (_uiState.value.isSensitiveField) return
        triggerFeedback(KeyType.CHARACTER)

        val state = _uiState.value
        val before = inputTarget.getTextBeforeCursor(80)

        if (state.mode == KeyboardMode.CHINESE_PINYIN) {
            val pinyin = PinyinComposer.extractTrailingPinyin(before)
            if (pinyin.isNotEmpty()) {
                inputTarget.deleteSurrounding(pinyin.length, 0)
            }
            inputTarget.commitText(word)
            _uiState.update { it.copy(pendingVisualE = false, suggestions = emptyList()) }
            return
        }

        // If user tapped an emoji suggestion chip, append it after a space rather than erasing the word
        if (isEmojiSuggestion(word)) {
            inputTarget.commitText(" $word ")
            _uiState.update { it.copy(pendingVisualE = false, suggestions = emptyList()) }
            scope.launch { settingsRepository.recordRecentEmoji(word) }
            return
        }

        val currentToken = suggestionEngine.extractCurrentToken(before)
        if (currentToken.isNotEmpty()) {
            inputTarget.deleteSurrounding(currentToken.length, 0)
        }
        inputTarget.commitText("$word ")
        _uiState.update { it.copy(pendingVisualE = false, suggestions = emptyList()) }
    }

    fun togglePanel(panel: ActivePanel) {
        triggerFeedback(KeyType.MODE_SWITCH)
        _uiState.update { state ->
            val next = if (state.activePanel == panel) ActivePanel.KEYS else panel
            state.copy(activePanel = next)
        }
        if (_uiState.value.activePanel == ActivePanel.CLIPBOARD) {
            captureSystemClipboardOnOpen()
        }
    }

    fun toggleMyanmarDigits() {
        triggerFeedback(KeyType.MODE_SWITCH)
        _uiState.update { it.copy(useMyanmarDigits = !it.useMyanmarDigits) }
    }

    fun onCursorLeft() {
        triggerFeedback(KeyType.MODE_SWITCH)
        _uiState.update { it.copy(pendingVisualE = false) }
        inputTarget.moveCursorLeft()
    }

    fun onCursorRight() {
        triggerFeedback(KeyType.MODE_SWITCH)
        _uiState.update { it.copy(pendingVisualE = false) }
        inputTarget.moveCursorRight()
    }

    fun onSelectAll() {
        triggerFeedback(KeyType.MODE_SWITCH)
        inputTarget.selectAll()
    }

    fun onCopy() {
        triggerFeedback(KeyType.MODE_SWITCH)
        val selected = inputTarget.getSelectedText()
        inputTarget.copy()
        if (!selected.isNullOrBlank()) {
            scope.launch {
                clipboardRepository.saveClip(
                    text = selected,
                    isSensitiveField = _uiState.value.isSensitiveField,
                    enabled = latestSettings.clipboardHistoryEnabled
                )
            }
        }
    }

    fun onCut() {
        triggerFeedback(KeyType.MODE_SWITCH)
        val selected = inputTarget.getSelectedText()
        inputTarget.cut()
        if (!selected.isNullOrBlank()) {
            scope.launch {
                clipboardRepository.saveClip(
                    text = selected,
                    isSensitiveField = _uiState.value.isSensitiveField,
                    enabled = latestSettings.clipboardHistoryEnabled
                )
            }
        }
    }

    fun onPasteFromSystem() {
        triggerFeedback(KeyType.MODE_SWITCH)
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clipText = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()
        if (!clipText.isNullOrEmpty()) {
            inputTarget.commitText(clipText)
            scope.launch {
                clipboardRepository.saveClip(
                    text = clipText,
                    isSensitiveField = _uiState.value.isSensitiveField,
                    enabled = latestSettings.clipboardHistoryEnabled
                )
            }
        } else {
            inputTarget.paste()
        }
    }

    fun pasteClipboardItem(text: String) {
        triggerFeedback(KeyType.CHARACTER)
        inputTarget.commitText(text)
        _uiState.update { it.copy(activePanel = ActivePanel.KEYS, pendingVisualE = false) }
    }

    fun showInputMethodPicker() {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.showInputMethodPicker()
    }

    fun openAppScreen(route: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra("initial_route", route)
        }
        runCatching { context.startActivity(intent) }
    }

    fun handleBackspaceRepeat() {
        handleBackspace(playSound = false)
    }

    private fun captureSystemClipboardOnOpen() {
        if (_uiState.value.isSensitiveField || !latestSettings.clipboardHistoryEnabled) return
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        val text = cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString() ?: return
        scope.launch {
            clipboardRepository.saveClip(
                text = text,
                isSensitiveField = _uiState.value.isSensitiveField,
                enabled = latestSettings.clipboardHistoryEnabled
            )
        }
    }

    private fun handleShift() {
        _uiState.update { state ->
            when (state.mode) {
                KeyboardMode.ENGLISH, KeyboardMode.MALAY, KeyboardMode.INDONESIAN -> {
                    if (!state.shifted) state.copy(shifted = true, capsLock = false)
                    else if (!state.capsLock) state.copy(shifted = true, capsLock = true)
                    else state.copy(shifted = false, capsLock = false)
                }
                else -> state.copy(shifted = !state.shifted)
            }
        }
    }

    private fun handleBackspace(playSound: Boolean = true) {
        if (playSound) triggerFeedback(KeyType.BACKSPACE)
        val selected = inputTarget.getSelectedText()
        if (!selected.isNullOrEmpty()) {
            inputTarget.deleteSurrounding(1, 0)
            _uiState.update { it.copy(pendingVisualE = false) }
            refreshSuggestions()
            return
        }

        val before = inputTarget.getTextBeforeCursor(32)
        if (before.isEmpty()) {
            val autoCap = !_uiState.value.isSensitiveField && shouldAutoCapitalize(_uiState.value.mode)
            _uiState.update { it.copy(pendingVisualE = false, suggestions = emptyList(), shifted = autoCap) }
            return
        }

        if (_uiState.value.mode == KeyboardMode.KOREAN) {
            val hangulBackspace = HangulComposer.backspace(before)
            if (hangulBackspace != null) {
                inputTarget.deleteSurrounding(hangulBackspace.deleteBeforeCursor, 0)
                inputTarget.commitText(hangulBackspace.commitText)
                return
            }
        }

        val deleteLen = BackspaceHandler.computeDeleteLength(before)
        if (deleteLen > 0) {
            inputTarget.deleteSurrounding(deleteLen, 0)
        }
        val autoCap = !_uiState.value.isSensitiveField && shouldAutoCapitalize(_uiState.value.mode)
        _uiState.update { it.copy(pendingVisualE = false, shifted = if (autoCap) true else it.shifted) }
        refreshSuggestions()
    }

    private fun handleSpace() {
        val state = _uiState.value
        _uiState.update { it.copy(pendingVisualE = false) }

        if (state.mode == KeyboardMode.CHINESE_PINYIN && state.suggestions.isNotEmpty()) {
            commitSuggestion(state.suggestions.first())
            return
        }

        val isLatinMode = state.mode == KeyboardMode.ENGLISH ||
            state.mode == KeyboardMode.MALAY ||
            state.mode == KeyboardMode.INDONESIAN

        if (isLatinMode && latestSettings.doubleSpacePeriodEnabled) {
            val before = inputTarget.getTextBeforeCursor(4)
            if (before.length >= 2 && before.endsWith(" ") && before[before.length - 2].isLetterOrDigit()) {
                inputTarget.deleteSurrounding(1, 0)
                inputTarget.commitText(". ")
                val autoCap = !state.isSensitiveField && latestSettings.autoCapitalizationEnabled
                _uiState.update { it.copy(suggestions = emptyList(), shifted = autoCap) }
                return
            }
        }

        if (latestSettings.autoCorrectEnabled &&
            !state.isSensitiveField &&
            state.mode == KeyboardMode.MYANMAR
        ) {
            val before = inputTarget.getTextBeforeCursor(80)
            val token = suggestionEngine.extractCurrentToken(before)
            val corrected = suggestionEngine.autoCorrectWord(token, isSensitiveField = false)
            if (corrected != null && token.isNotEmpty()) {
                inputTarget.deleteSurrounding(token.length, 0)
                inputTarget.commitText("$corrected ")
                _uiState.update { it.copy(suggestions = emptyList()) }
                return
            }
        }

        inputTarget.commitText(" ")
        _uiState.update { it.copy(suggestions = emptyList()) }
    }

    private fun handleEnter() {
        val state = _uiState.value
        inputTarget.performEnterAction()
        val autoCap = !state.isSensitiveField && shouldAutoCapitalize(state.mode)
        _uiState.update { it.copy(pendingVisualE = false, suggestions = emptyList(), shifted = autoCap) }
    }

    private fun cycleLanguage() {
        val enabled = latestSettings.enabledLanguages
            .map { KeyboardLanguage.fromCode(it) }
            .distinct()
            .ifEmpty { listOf(KeyboardLanguage.MYANMAR) }
        val current = _uiState.value.activeLanguage
        val currentIndex = enabled.indexOf(current)
        val nextLang = enabled[(currentIndex + 1) % enabled.size]
        selectLanguage(nextLang)
    }

    private fun commitCharacterInput(rawInput: String) {
        val state = _uiState.value
        when (state.mode) {
            KeyboardMode.MYANMAR, KeyboardMode.MON, KeyboardMode.SHAN -> {
                val before = inputTarget.getTextBeforeCursor(32)
                val result = UnicodeComposer.compose(
                    textBeforeCursor = before,
                    input = rawInput,
                    pendingVisualE = state.pendingVisualE
                )
                if (result.deleteBeforeCursor > 0) {
                    inputTarget.deleteSurrounding(result.deleteBeforeCursor, 0)
                }
                if (result.commitText.isNotEmpty()) {
                    inputTarget.commitText(result.commitText)
                }
                _uiState.update { it.copy(pendingVisualE = result.pendingVisualE, shifted = false) }
            }
            KeyboardMode.KOREAN -> {
                val before = inputTarget.getTextBeforeCursor(4)
                val jamo = rawInput.firstOrNull()
                if (jamo != null && (HangulComposer.isConsonant(jamo) || HangulComposer.isVowel(jamo))) {
                    val result = HangulComposer.compose(before, jamo)
                    if (result.deleteBeforeCursor > 0) {
                        inputTarget.deleteSurrounding(result.deleteBeforeCursor, 0)
                    }
                    inputTarget.commitText(result.commitText)
                } else {
                    inputTarget.commitText(rawInput)
                }
                if (state.shifted) _uiState.update { it.copy(shifted = false) }
            }
            KeyboardMode.JAPANESE -> {
                val before = inputTarget.getTextBeforeCursor(6)
                val result = RomajiKanaComposer.compose(
                    textBeforeCursor = before,
                    char = rawInput,
                    katakana = latestSettings.japaneseKatakana
                )
                if (result.deleteBeforeCursor > 0) {
                    inputTarget.deleteSurrounding(result.deleteBeforeCursor, 0)
                }
                inputTarget.commitText(result.commitText)
            }
            KeyboardMode.ENGLISH, KeyboardMode.MALAY, KeyboardMode.INDONESIAN -> {
                inputTarget.commitText(rawInput)
                val autoCapAfterPunct = !state.isSensitiveField &&
                    latestSettings.autoCapitalizationEnabled &&
                    (rawInput == "." || rawInput == "!" || rawInput == "?")
                _uiState.update {
                    it.copy(
                        shifted = if (state.capsLock) true else autoCapAfterPunct
                    )
                }
            }
            else -> {
                inputTarget.commitText(rawInput)
                if (state.shifted) {
                    _uiState.update { it.copy(shifted = false) }
                }
            }
        }
        refreshSuggestions()
    }

    private fun refreshSuggestions() {
        val state = _uiState.value
        if (state.isSensitiveField) {
            if (state.suggestions.isNotEmpty()) _uiState.update { it.copy(suggestions = emptyList()) }
            return
        }

        if (state.mode == KeyboardMode.CHINESE_PINYIN) {
            val before = inputTarget.getTextBeforeCursor(16)
            val pinyin = PinyinComposer.extractTrailingPinyin(before)
            val candidates = PinyinComposer.candidates(pinyin, limit = 8)
            _uiState.update { it.copy(suggestions = candidates) }
            return
        }

        if (!latestSettings.suggestionsEnabled) {
            if (state.suggestions.isNotEmpty()) _uiState.update { it.copy(suggestions = emptyList()) }
            return
        }

        val before = inputTarget.getTextBeforeCursor(64)
        val token = suggestionEngine.extractCurrentToken(before)

        val wordMatches = if (state.mode == KeyboardMode.MYANMAR) {
            suggestionEngine.suggest(token, isSensitiveField = false, limit = 5)
        } else {
            emptyList()
        }

        val emojiMatches = if (latestSettings.emojiSuggestionsEnabled &&
            (state.mode == KeyboardMode.MYANMAR || state.mode == KeyboardMode.ENGLISH || state.mode == KeyboardMode.MALAY || state.mode == KeyboardMode.INDONESIAN)
        ) {
            EmojiData.suggestForText(token, skinTone = latestSettings.defaultEmojiSkinTone, limit = 2)
        } else {
            emptyList()
        }

        val combined = (wordMatches + emojiMatches).distinct().take(6)
        _uiState.update { it.copy(suggestions = combined) }
    }

    private fun shouldAutoCapitalize(mode: KeyboardMode): Boolean {
        if (!latestSettings.autoCapitalizationEnabled) return false
        if (mode != KeyboardMode.ENGLISH && mode != KeyboardMode.MALAY && mode != KeyboardMode.INDONESIAN) return false
        val before = inputTarget.getTextBeforeCursor(4)
        return before.isEmpty() ||
            before.endsWith("\n") ||
            before.endsWith(". ") ||
            before.endsWith("! ") ||
            before.endsWith("? ")
    }

    private fun isEmojiSuggestion(text: String): Boolean {
        if (text.isEmpty()) return false
        val first = Character.codePointAt(text, 0)
        return first >= 0x2600
    }

    private fun triggerFeedback(type: KeyType) {
        val settings = latestSettings
        if (settings.soundEnabled) {
            val fx = when (type) {
                KeyType.BACKSPACE -> AudioManager.FX_KEYPRESS_DELETE
                KeyType.SPACE -> AudioManager.FX_KEYPRESS_SPACEBAR
                KeyType.ENTER -> AudioManager.FX_KEYPRESS_RETURN
                else -> AudioManager.FX_KEYPRESS_STANDARD
            }
            runCatching { audioManager?.playSoundEffect(fx, settings.soundVolume.coerceIn(0.1f, 1.0f)) }
        }
        if (settings.vibrationEnabled) {
            val vib = vibrator ?: return
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val amplitude = ((settings.vibrationIntensity / 100f) * 200).toInt().coerceIn(10, 220)
                    vib.vibrate(VibrationEffect.createOneShot(14L, amplitude))
                } else {
                    @Suppress("DEPRECATION")
                    vib.vibrate(14L)
                }
            }
        }
    }

    private fun isSensitiveInputType(inputClass: Int, variation: Int, imeOptions: Int): Boolean {
        if ((imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0) return true
        if (inputClass == EditorInfo.TYPE_CLASS_TEXT) {
            return variation == EditorInfo.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == EditorInfo.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                variation == EditorInfo.TYPE_TEXT_VARIATION_WEB_PASSWORD
        }
        if (inputClass == EditorInfo.TYPE_CLASS_NUMBER) {
            return variation == EditorInfo.TYPE_NUMBER_VARIATION_PASSWORD
        }
        return false
    }

    private fun resolveEnterLabel(imeOptions: Int, inputType: Int): String {
        val multiLine = (inputType and EditorInfo.TYPE_TEXT_FLAG_MULTI_LINE) != 0
        if (multiLine) return "↵"
        return when (imeOptions and EditorInfo.IME_MASK_ACTION) {
            EditorInfo.IME_ACTION_SEARCH -> "ရှာ"
            EditorInfo.IME_ACTION_SEND -> "ပို့"
            EditorInfo.IME_ACTION_GO -> "သွား"
            EditorInfo.IME_ACTION_NEXT -> "နောက်"
            EditorInfo.IME_ACTION_DONE -> "ပြီး"
            else -> "↵"
        }
    }
}
