package com.magway.keyboard.keyboard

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
import androidx.core.view.inputmethod.EditorInfoCompat
import com.magway.keyboard.MainActivity
import com.magway.keyboard.data.ClipboardRepository
import com.magway.keyboard.engine.BackspaceHandler
import com.magway.keyboard.engine.CursorController
import com.magway.keyboard.engine.HangulComposer
import com.magway.keyboard.engine.PinyinComposer
import com.magway.keyboard.engine.RomajiKanaComposer
import com.magway.keyboard.engine.TranslationResult
import com.magway.keyboard.engine.TranslatorService
import com.magway.keyboard.engine.UnicodeComposer
import com.magway.keyboard.engine.VoiceCapabilityInfo
import com.magway.keyboard.engine.VoiceState
import com.magway.keyboard.engine.VoiceTypingManager
import com.magway.keyboard.settings.KeyboardSettings
import com.magway.keyboard.settings.SettingsRepository
import com.magway.keyboard.suggestion.SuggestionEngine
import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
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
    fun runBatch(block: () -> Unit) = block()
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

    override fun runBatch(block: () -> Unit) {
        val conn = ic
        if (conn == null) {
            block()
            return
        }
        conn.beginBatchEdit()
        try {
            block()
        } finally {
            conn.endBatchEdit()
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

private data class EditOperation(
    val deletedText: String,
    val insertedText: String
)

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
    val pendingVisualE: Boolean = false,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val supportsGif: Boolean = false,
    val supportsSticker: Boolean = false,
    // Live Translate state
    val translateSourceLang: String = "my",
    val translateTargetLang: String = "en",
    val translateInput: String = "",
    val translateOutput: String = "",
    val translateLoading: Boolean = false,
    val translateError: String? = null,
    val translateIsOfflineFallback: Boolean = false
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

    private val voiceTypingManager = VoiceTypingManager(context)
    val voiceState: StateFlow<VoiceState> = voiceTypingManager.state
    val voiceCapability: StateFlow<VoiceCapabilityInfo> = voiceTypingManager.capability

    private val undoStack = ArrayDeque<EditOperation>()
    private val redoStack = ArrayDeque<EditOperation>()

    // Guards against Android's asynchronous onUpdateSelection callbacks caused by our own edits
    // so pendingVisualE ('ေ' + 'န' -> 'နေ') is never prematurely cleared and we avoid redundant IPC.
    @Volatile
    private var lastSelfEditTimeMs: Long = 0L
    private var suggestionJob: Job? = null
    private var translateJob: Job? = null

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
                    val isSymbolMode = state.mode == KeyboardMode.SYMBOLS_1 ||
                        state.mode == KeyboardMode.SYMBOLS_2 ||
                        state.mode == KeyboardMode.NUMBER_PAD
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

        undoStack.clear()
        redoStack.clear()
        voiceTypingManager.cancel()
        scope.launch(Dispatchers.IO) {
            voiceTypingManager.refreshCapability()
        }

        val mimeTypes = editorInfo?.let { EditorInfoCompat.getContentMimeTypes(it) } ?: emptyArray()
        val supportsGif = mimeTypes.any { mime ->
            mime.equals("image/gif", ignoreCase = true) || mime.equals("image/*", ignoreCase = true)
        }
        val supportsSticker = mimeTypes.any { mime ->
            mime.equals("image/png", ignoreCase = true) ||
                mime.equals("image/webp", ignoreCase = true) ||
                mime.equals("image/gif", ignoreCase = true) ||
                mime.equals("image/*", ignoreCase = true)
        }

        _uiState.update {
            it.copy(
                activeLanguage = lang,
                mode = if (numericOnly) KeyboardMode.NUMBER_PAD else lang.mode,
                shifted = shouldAutoCap,
                capsLock = false,
                useMyanmarDigits = latestSettings.defaultMyanmarDigits,
                activePanel = ActivePanel.KEYS,
                suggestions = emptyList(),
                isSensitiveField = sensitive,
                enterLabel = enterLabel,
                pendingVisualE = false,
                canUndo = false,
                canRedo = false,
                supportsGif = supportsGif,
                supportsSticker = supportsSticker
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
        val elapsed = SystemClock.uptimeMillis() - lastSelfEditTimeMs
        // Ignore selection callbacks fired by our own commitText/deleteSurrounding calls.
        if (elapsed in 0..180L) return
        if (_uiState.value.pendingVisualE) {
            _uiState.update { if (it.pendingVisualE) it.copy(pendingVisualE = false) else it }
        }
        refreshSuggestions()
    }

    fun onKeyPressed(key: KeyModel, overrideOutput: String? = null) {
        triggerFeedback(key.type)

        when (key.type) {
            KeyType.SHIFT -> handleShift()
            KeyType.BACKSPACE -> handleBackspace()
            KeyType.ENTER -> handleEnter()
            KeyType.SPACE -> handleSpace()
            KeyType.LANGUAGE_SWITCH -> cycleLanguage(1)
            KeyType.MODE_SWITCH -> {
                val target = if (key.targetMode == KeyboardMode.MYANMAR &&
                    (_uiState.value.mode == KeyboardMode.SYMBOLS_1 ||
                        _uiState.value.mode == KeyboardMode.SYMBOLS_2 ||
                        _uiState.value.mode == KeyboardMode.NUMBER_PAD)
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

    fun cycleLanguage(delta: Int = 1) {
        val enabled = latestSettings.enabledLanguages
            .map { KeyboardLanguage.fromCode(it) }
            .distinct()
            .ifEmpty { listOf(KeyboardLanguage.MYANMAR) }
        if (enabled.size <= 1) return
        val current = _uiState.value.activeLanguage
        val currentIndex = enabled.indexOf(current).coerceAtLeast(0)
        val nextIndex = ((currentIndex + delta) % enabled.size + enabled.size) % enabled.size
        selectLanguage(enabled[nextIndex])
    }

    fun selectLanguage(lang: KeyboardLanguage) {
        val enabled = latestSettings.enabledLanguages
        if (enabled.isNotEmpty() && !enabled.contains(lang.code)) return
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
        applyTextChange(deleteCount = 0, deletedText = "", commitText = emoji)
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
            applyTextChange(deleteCount = pinyin.length, deletedText = pinyin, commitText = word)
            _uiState.update { it.copy(pendingVisualE = false, suggestions = emptyList()) }
            return
        }

        if (isEmojiSuggestion(word)) {
            applyTextChange(deleteCount = 0, deletedText = "", commitText = " $word ")
            _uiState.update { it.copy(pendingVisualE = false, suggestions = emptyList()) }
            scope.launch { settingsRepository.recordRecentEmoji(word) }
            return
        }

        val currentToken = suggestionEngine.extractCurrentToken(before)
        val trailingSpace = if (latestSettings.autoInsertSpaceEnabled) " " else ""
        val commit = "$word$trailingSpace"
        applyTextChange(deleteCount = currentToken.length, deletedText = currentToken, commitText = commit)
        val updatedBefore = before.dropLast(currentToken.length.coerceAtMost(before.length)) + commit
        _uiState.update { it.copy(pendingVisualE = false, suggestions = emptyList()) }
        if (latestSettings.autoInsertSpaceEnabled && latestSettings.nextWordSuggestionsEnabled) {
            refreshSuggestions(updatedBefore)
        }
    }

    fun previewGlidePath(pathKeys: List<String>) {
        val state = _uiState.value
        if (state.isSensitiveField || pathKeys.size < 2) return
        val isMyanmar = state.mode == KeyboardMode.MYANMAR ||
            state.mode == KeyboardMode.MON ||
            state.mode == KeyboardMode.SHAN
        val candidates = suggestionEngine.matchGlidePath(
            pathKeys = pathKeys,
            isMyanmarScript = isMyanmar,
            isSensitiveField = false,
            limit = 5
        )
        if (candidates.isNotEmpty()) {
            _uiState.update { it.copy(suggestions = candidates) }
        }
    }

    fun commitGlidePath(pathKeys: List<String>) {
        val state = _uiState.value
        if (state.isSensitiveField || pathKeys.size < 2) return
        val isMyanmar = state.mode == KeyboardMode.MYANMAR ||
            state.mode == KeyboardMode.MON ||
            state.mode == KeyboardMode.SHAN
        val candidates = suggestionEngine.matchGlidePath(
            pathKeys = pathKeys,
            isMyanmarScript = isMyanmar,
            isSensitiveField = false,
            limit = 5
        )
        val rawWord = candidates.firstOrNull() ?: return
        val finalWord = when {
            isMyanmar -> rawWord
            state.capsLock -> rawWord.uppercase()
            state.shifted -> rawWord.replaceFirstChar { it.uppercase() }
            else -> rawWord
        }
        triggerFeedback(KeyType.CHARACTER)
        val before = inputTarget.getTextBeforeCursor(8)
        val needsLeadingSpace = before.isNotEmpty() &&
            !before.last().isWhitespace() &&
            before.last() != '(' &&
            before.last() != '"' &&
            before.last() != '\'' &&
            before.last() != '\n'
        val leading = if (needsLeadingSpace) " " else ""
        val trailing = if (latestSettings.autoInsertSpaceEnabled && !isMyanmar) " " else ""
        val commit = "$leading$finalWord$trailing"
        applyTextChange(deleteCount = 0, deletedText = "", commitText = commit)
        _uiState.update {
            it.copy(
                pendingVisualE = false,
                shifted = if (state.capsLock) true else false,
                suggestions = candidates.drop(1)
            )
        }
        if (trailing.isNotEmpty() && latestSettings.nextWordSuggestionsEnabled) {
            refreshSuggestions(before + commit)
        }
    }

    fun togglePanel(panel: ActivePanel) {
        triggerFeedback(KeyType.MODE_SWITCH)
        val currentlyOpen = _uiState.value.activePanel
        val next = if (currentlyOpen == panel) ActivePanel.KEYS else panel
        if (currentlyOpen == ActivePanel.VOICE && next != ActivePanel.VOICE) {
            voiceTypingManager.cancel()
        }
        _uiState.update { it.copy(activePanel = next) }
        when (next) {
            ActivePanel.CLIPBOARD -> captureSystemClipboardOnOpen()
            ActivePanel.VOICE -> {
                voiceTypingManager.refreshCapability()
                if (voiceTypingManager.capability.value.hasMicPermission) {
                    voiceTypingManager.startListening(latestSettings.voiceLanguageCode)
                }
            }
            ActivePanel.TRANSLATE -> pullTextForTranslate(autoRunIfNonEmpty = false)
            else -> Unit
        }
    }

    fun setTranslateSourceLang(code: String) {
        _uiState.update { it.copy(translateSourceLang = code, translateError = null) }
    }

    fun setTranslateTargetLang(code: String) {
        _uiState.update { it.copy(translateTargetLang = code, translateError = null) }
    }

    fun swapTranslateLanguages() {
        _uiState.update { state ->
            val src = if (state.translateSourceLang == "auto") "my" else state.translateSourceLang
            val dst = state.translateTargetLang
            state.copy(
                translateSourceLang = dst,
                translateTargetLang = src,
                translateInput = state.translateOutput.ifBlank { state.translateInput },
                translateOutput = "",
                translateError = null,
                translateIsOfflineFallback = false
            )
        }
    }

    fun setTranslateInput(text: String) {
        _uiState.update { it.copy(translateInput = text, translateError = null) }
    }

    fun pullTextForTranslate(autoRunIfNonEmpty: Boolean = true) {
        val selected = inputTarget.getSelectedText()?.trim().orEmpty()
        val candidate = if (selected.isNotEmpty()) {
            selected
        } else {
            val before = inputTarget.getTextBeforeCursor(200).trim()
            before.substringAfterLast('\n').trim()
        }
        if (candidate.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    translateInput = candidate,
                    translateError = null,
                    translateOutput = ""
                )
            }
            if (autoRunIfNonEmpty) runTranslate()
        }
    }

    fun runTranslate(overrideText: String? = null) {
        val state = _uiState.value
        val text = (overrideText ?: state.translateInput).trim()
        if (text.isEmpty()) {
            _uiState.update {
                it.copy(translateError = "ဘာသာပြန်ရန် စာသား ထည့်သွင်းပါ", translateLoading = false)
            }
            return
        }
        translateJob?.cancel()
        _uiState.update {
            it.copy(
                translateInput = text,
                translateLoading = true,
                translateError = null,
                translateIsOfflineFallback = false
            )
        }
        val src = state.translateSourceLang
        val dst = state.translateTargetLang
        translateJob = scope.launch {
            when (val result = TranslatorService.translate(text, src, dst)) {
                is TranslationResult.Success -> {
                    _uiState.update {
                        it.copy(
                            translateOutput = result.translatedText,
                            translateLoading = false,
                            translateError = null,
                            translateIsOfflineFallback = result.isOfflineFallback
                        )
                    }
                }
                is TranslationResult.Error -> {
                    _uiState.update {
                        it.copy(
                            translateLoading = false,
                            translateError = result.message,
                            translateIsOfflineFallback = false
                        )
                    }
                }
            }
        }
    }

    fun insertTranslatedText(text: String, replaceSelection: Boolean = true) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        triggerFeedback(KeyType.CHARACTER)
        val selected = if (replaceSelection) inputTarget.getSelectedText() else null
        if (!selected.isNullOrEmpty()) {
            applyTextChange(deleteCount = 1, deletedText = selected, commitText = clean)
        } else {
            applyTextChange(deleteCount = 0, deletedText = "", commitText = clean)
        }
        _uiState.update {
            it.copy(
                activePanel = ActivePanel.KEYS,
                pendingVisualE = false
            )
        }
        refreshSuggestions()
    }

    fun startVoiceTyping() {
        triggerFeedback(KeyType.MODE_SWITCH)
        voiceTypingManager.startListening(latestSettings.voiceLanguageCode)
    }

    fun stopVoiceTyping() {
        triggerFeedback(KeyType.MODE_SWITCH)
        voiceTypingManager.stopListening()
    }

    fun cancelVoiceTyping() {
        triggerFeedback(KeyType.MODE_SWITCH)
        voiceTypingManager.cancel()
        _uiState.update { it.copy(activePanel = ActivePanel.KEYS) }
    }

    fun insertVoiceText(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        triggerFeedback(KeyType.CHARACTER)
        val before = inputTarget.getTextBeforeCursor(2)
        val needsLeadingSpace = before.isNotEmpty() &&
            !before.last().isWhitespace() &&
            !clean.startsWith("၊") &&
            !clean.startsWith("။") &&
            !clean.startsWith(",") &&
            !clean.startsWith(".")
        val finalCommit = if (needsLeadingSpace) " $clean" else clean
        applyTextChange(deleteCount = 0, deletedText = "", commitText = finalCommit)
        voiceTypingManager.resetToIdle()
        _uiState.update { it.copy(activePanel = ActivePanel.KEYS, pendingVisualE = false) }
        refreshSuggestions()
    }

    fun setVoiceLanguage(languageTag: String) {
        triggerFeedback(KeyType.MODE_SWITCH)
        scope.launch {
            settingsRepository.setVoiceLanguageCode(languageTag)
        }
        if (voiceState.value is VoiceState.Listening) {
            voiceTypingManager.startListening(languageTag)
        }
    }

    fun refreshVoiceCapability() {
        voiceTypingManager.refreshCapability()
    }

    fun undoLastEdit() {
        if (_uiState.value.isSensitiveField || undoStack.isEmpty()) return
        triggerFeedback(KeyType.MODE_SWITCH)
        val op = undoStack.removeLast()
        if (op.insertedText.isNotEmpty()) {
            val before = inputTarget.getTextBeforeCursor(op.insertedText.length + 4)
            if (before.endsWith(op.insertedText)) {
                inputTarget.deleteSurrounding(op.insertedText.length, 0)
            } else {
                inputTarget.deleteSurrounding(op.insertedText.length.coerceAtMost(before.length), 0)
            }
        }
        if (op.deletedText.isNotEmpty()) {
            inputTarget.commitText(op.deletedText)
        }
        redoStack.addLast(op)
        syncUndoRedoFlags()
        refreshSuggestions()
    }

    fun redoLastEdit() {
        if (_uiState.value.isSensitiveField || redoStack.isEmpty()) return
        triggerFeedback(KeyType.MODE_SWITCH)
        val op = redoStack.removeLast()
        if (op.deletedText.isNotEmpty()) {
            val before = inputTarget.getTextBeforeCursor(op.deletedText.length + 4)
            inputTarget.deleteSurrounding(op.deletedText.length.coerceAtMost(before.length), 0)
        }
        if (op.insertedText.isNotEmpty()) {
            inputTarget.commitText(op.insertedText)
        }
        undoStack.addLast(op)
        syncUndoRedoFlags()
        refreshSuggestions()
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
            applyTextChange(deleteCount = 0, deletedText = "", commitText = clipText)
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
        applyTextChange(deleteCount = 0, deletedText = "", commitText = text)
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

    fun handleDeleteWordBackward() {
        triggerFeedback(KeyType.BACKSPACE)
        val selected = inputTarget.getSelectedText()
        if (!selected.isNullOrEmpty()) {
            applyTextChange(deleteCount = 1, deletedText = selected, commitText = "")
            _uiState.update { it.copy(pendingVisualE = false) }
            refreshSuggestions()
            return
        }
        val before = inputTarget.getTextBeforeCursor(64)
        if (before.isEmpty()) return
        var idx = before.length
        // Skip trailing spaces first
        while (idx > 0 && before[idx - 1].isWhitespace()) idx--
        // Delete back to previous whitespace or start (respecting Myanmar punctuation)
        while (idx > 0 && !before[idx - 1].isWhitespace() && before[idx - 1] != '။' && before[idx - 1] != '၊') {
            idx--
        }
        val deleteCount = (before.length - idx).coerceAtLeast(1)
        val removed = before.takeLast(deleteCount)
        applyTextChange(deleteCount = deleteCount, deletedText = removed, commitText = "")
        val autoCap = !_uiState.value.isSensitiveField && shouldAutoCapitalize(_uiState.value.mode)
        _uiState.update { it.copy(pendingVisualE = false, shifted = if (autoCap) true else it.shifted) }
        refreshSuggestions()
    }

    fun destroy() {
        suggestionJob?.cancel()
        translateJob?.cancel()
        voiceTypingManager.destroy()
    }

    private fun applyTextChange(deleteCount: Int, deletedText: String, commitText: String) {
        lastSelfEditTimeMs = SystemClock.uptimeMillis()
        inputTarget.runBatch {
            if (deleteCount > 0) {
                inputTarget.deleteSurrounding(deleteCount, 0)
            }
            if (commitText.isNotEmpty()) {
                inputTarget.commitText(commitText)
            }
        }
        if (!_uiState.value.isSensitiveField && (deleteCount > 0 || commitText.isNotEmpty())) {
            if (undoStack.size >= 40) undoStack.removeFirst()
            undoStack.addLast(EditOperation(deletedText = deletedText, insertedText = commitText))
            redoStack.clear()
            syncUndoRedoFlags()
        }
    }

    private fun syncUndoRedoFlags() {
        val allowed = !_uiState.value.isSensitiveField
        val newUndo = allowed && undoStack.isNotEmpty()
        val newRedo = allowed && redoStack.isNotEmpty()
        val current = _uiState.value
        if (current.canUndo == newUndo && current.canRedo == newRedo) return
        _uiState.update {
            if (it.canUndo == newUndo && it.canRedo == newRedo) it
            else it.copy(canUndo = newUndo, canRedo = newRedo)
        }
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
            if (isShiftCapsLockSupported(state.mode)) {
                if (!state.shifted) state.copy(shifted = true, capsLock = false)
                else if (!state.capsLock) state.copy(shifted = true, capsLock = true)
                else state.copy(shifted = false, capsLock = false)
            } else {
                state.copy(shifted = !state.shifted)
            }
        }
    }

    private fun handleBackspace(playSound: Boolean = true) {
        if (playSound) triggerFeedback(KeyType.BACKSPACE)
        val selected = inputTarget.getSelectedText()
        if (!selected.isNullOrEmpty()) {
            applyTextChange(deleteCount = 1, deletedText = selected, commitText = "")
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
                val removed = if (hangulBackspace.deleteBeforeCursor > 0) {
                    before.takeLast(hangulBackspace.deleteBeforeCursor.coerceAtMost(before.length))
                } else ""
                applyTextChange(
                    deleteCount = hangulBackspace.deleteBeforeCursor,
                    deletedText = removed,
                    commitText = hangulBackspace.commitText
                )
                return
            }
        }

        val deleteLen = BackspaceHandler.computeDeleteLength(before)
        if (deleteLen > 0) {
            val removed = before.takeLast(deleteLen.coerceAtMost(before.length))
            applyTextChange(deleteCount = deleteLen, deletedText = removed, commitText = "")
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

        if (isLatinAutoPeriodLanguage(state.mode) && latestSettings.doubleSpacePeriodEnabled) {
            val before = inputTarget.getTextBeforeCursor(4)
            if (before.length >= 2 && before.endsWith(" ") && before[before.length - 2].isLetterOrDigit()) {
                applyTextChange(deleteCount = 1, deletedText = " ", commitText = ". ")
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
                applyTextChange(deleteCount = token.length, deletedText = token, commitText = "$corrected ")
                _uiState.update { it.copy(suggestions = emptyList()) }
                return
            }
        }

        applyTextChange(deleteCount = 0, deletedText = "", commitText = " ")
        _uiState.update { it.copy(suggestions = emptyList()) }
        if (latestSettings.suggestionsEnabled && latestSettings.nextWordSuggestionsEnabled && !state.isSensitiveField) {
            val before = inputTarget.getTextBeforeCursor(40)
            refreshSuggestions(if (before.endsWith(" ")) before else "$before ")
        }
    }

    private fun handleEnter() {
        val state = _uiState.value
        inputTarget.performEnterAction()
        val autoCap = !state.isSensitiveField && shouldAutoCapitalize(state.mode)
        _uiState.update { it.copy(pendingVisualE = false, suggestions = emptyList(), shifted = autoCap) }
    }

    private fun commitCharacterInput(rawInput: String) {
        val state = _uiState.value
        var cachedBefore: String? = null
        when (state.mode) {
            KeyboardMode.MYANMAR, KeyboardMode.MON, KeyboardMode.SHAN -> {
                val before = inputTarget.getTextBeforeCursor(32)
                val result = UnicodeComposer.compose(
                    textBeforeCursor = before,
                    input = rawInput,
                    pendingVisualE = state.pendingVisualE
                )
                val deleted = if (result.deleteBeforeCursor > 0) {
                    before.takeLast(result.deleteBeforeCursor.coerceAtMost(before.length))
                } else ""
                applyTextChange(
                    deleteCount = result.deleteBeforeCursor,
                    deletedText = deleted,
                    commitText = result.commitText
                )
                val keepLen = (before.length - result.deleteBeforeCursor).coerceAtLeast(0)
                cachedBefore = before.substring(0, keepLen) + result.commitText
                if (state.pendingVisualE != result.pendingVisualE || state.shifted) {
                    _uiState.update {
                        if (it.pendingVisualE == result.pendingVisualE && !it.shifted) it
                        else it.copy(pendingVisualE = result.pendingVisualE, shifted = false)
                    }
                }
            }
            KeyboardMode.KOREAN -> {
                val before = inputTarget.getTextBeforeCursor(4)
                val jamo = rawInput.firstOrNull()
                if (jamo != null && (HangulComposer.isConsonant(jamo) || HangulComposer.isVowel(jamo))) {
                    val result = HangulComposer.compose(before, jamo)
                    val deleted = if (result.deleteBeforeCursor > 0) {
                        before.takeLast(result.deleteBeforeCursor.coerceAtMost(before.length))
                    } else ""
                    applyTextChange(
                        deleteCount = result.deleteBeforeCursor,
                        deletedText = deleted,
                        commitText = result.commitText
                    )
                } else {
                    applyTextChange(deleteCount = 0, deletedText = "", commitText = rawInput)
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
                val deleted = if (result.deleteBeforeCursor > 0) {
                    before.takeLast(result.deleteBeforeCursor.coerceAtMost(before.length))
                } else ""
                applyTextChange(
                    deleteCount = result.deleteBeforeCursor,
                    deletedText = deleted,
                    commitText = result.commitText
                )
            }
            else -> {
                applyTextChange(deleteCount = 0, deletedText = "", commitText = rawInput)
                if (isShiftCapsLockSupported(state.mode)) {
                    val autoCapAfterPunct = !state.isSensitiveField &&
                        latestSettings.autoCapitalizationEnabled &&
                        (rawInput == "." || rawInput == "!" || rawInput == "?")
                    _uiState.update {
                        it.copy(
                            shifted = if (state.capsLock) true else autoCapAfterPunct
                        )
                    }
                } else if (state.shifted) {
                    _uiState.update { it.copy(shifted = false) }
                }
            }
        }
        refreshSuggestions(cachedBefore)
    }

    private fun refreshSuggestions(cachedBeforeCursor: String? = null) {
        val state = _uiState.value
        val settings = latestSettings
        if (state.isSensitiveField) {
            suggestionJob?.cancel()
            if (state.suggestions.isNotEmpty()) _uiState.update { it.copy(suggestions = emptyList()) }
            return
        }

        if (state.mode == KeyboardMode.CHINESE_PINYIN) {
            val before = cachedBeforeCursor ?: inputTarget.getTextBeforeCursor(16)
            val pinyin = PinyinComposer.extractTrailingPinyin(before)
            val candidates = PinyinComposer.candidates(pinyin, limit = 8)
            _uiState.update { it.copy(suggestions = candidates) }
            return
        }

        if (!settings.suggestionsEnabled) {
            suggestionJob?.cancel()
            if (state.suggestions.isNotEmpty()) _uiState.update { it.copy(suggestions = emptyList()) }
            return
        }

        val before = cachedBeforeCursor ?: inputTarget.getTextBeforeCursor(64)
        val mode = state.mode
        val suggestionLang = settings.suggestionLanguage
        val spellCheck = settings.spellCheckingEnabled
        val nextWord = settings.nextWordSuggestionsEnabled
        val emojiEnabled = settings.emojiSuggestionsEnabled
        val skinTone = settings.defaultEmojiSkinTone

        suggestionJob?.cancel()
        suggestionJob = scope.launch(Dispatchers.Default) {
            val token = suggestionEngine.extractCurrentToken(before)

            val wordMatches = when {
                token.isEmpty() && nextWord && before.lastOrNull()?.isWhitespace() == true -> {
                    suggestionEngine.suggestNextWords(
                        textBeforeCursor = before,
                        isSensitiveField = false,
                        suggestionLanguage = suggestionLang,
                        limit = 4
                    )
                }
                token.isNotEmpty() && (mode == KeyboardMode.MYANMAR || isLatinAutoPeriodLanguage(mode) || suggestionLang == "both") -> {
                    suggestionEngine.suggest(
                        token = token,
                        isSensitiveField = false,
                        suggestionLanguage = if (isLatinAutoPeriodLanguage(mode) && suggestionLang == "my") "both" else suggestionLang,
                        spellCheckingEnabled = spellCheck,
                        limit = 5
                    )
                }
                else -> emptyList()
            }

            val emojiMatches = if (emojiEnabled && token.length >= 2 &&
                (mode == KeyboardMode.MYANMAR || isLatinAutoPeriodLanguage(mode))
            ) {
                EmojiData.suggestForText(token, skinTone = skinTone, limit = 2)
            } else {
                emptyList()
            }

            val combined = (wordMatches + emojiMatches).distinct().take(6)
            _uiState.update { current ->
                if (current.suggestions == combined) current else current.copy(suggestions = combined)
            }
        }
    }

    private fun isShiftCapsLockSupported(mode: KeyboardMode): Boolean =
        isLatinAutoPeriodLanguage(mode) || mode == KeyboardMode.RUSSIAN

    private fun isLatinAutoPeriodLanguage(mode: KeyboardMode): Boolean =
        mode == KeyboardMode.ENGLISH ||
            mode == KeyboardMode.MALAY ||
            mode == KeyboardMode.INDONESIAN ||
            mode == KeyboardMode.FRENCH ||
            mode == KeyboardMode.SPANISH ||
            mode == KeyboardMode.GERMAN ||
            mode == KeyboardMode.PORTUGUESE

    private fun shouldAutoCapitalize(mode: KeyboardMode): Boolean {
        if (!latestSettings.autoCapitalizationEnabled) return false
        if (!isShiftCapsLockSupported(mode)) return false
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
