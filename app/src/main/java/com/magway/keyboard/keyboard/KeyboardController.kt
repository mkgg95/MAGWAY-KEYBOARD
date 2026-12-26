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
import com.magway.keyboard.engine.MyanmarInputNormalizer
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
import android.util.Log
import com.magway.keyboard.BuildConfig
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

interface InputTarget {
    fun getTextBeforeCursor(maxChars: Int): String
    fun getTextAfterCursor(maxChars: Int): String
    fun commitText(text: String)
    fun deleteSurrounding(beforeLength: Int, afterLength: Int)
    fun deleteSurrounding(beforeLength: Int, afterLength: Int, knownSelectionActive: Boolean?) =
        deleteSurrounding(beforeLength, afterLength)
    fun performEnterAction(): Boolean
    fun moveCursorLeft()
    fun moveCursorRight()
    fun selectAll()
    fun copy()
    fun cut()
    fun paste()
    fun getSelectedText(): String?
    fun hasInputConnection(): Boolean = true
    fun finishComposingText() = Unit
    fun runBatch(block: () -> Unit) = block()
}

class ImsInputTarget(
    private val inputConnectionProvider: () -> InputConnection?,
    private val editorInfoProvider: () -> EditorInfo?,
    private val defaultActionSender: () -> Boolean
) : InputTarget {

    // Snapshots the active InputConnection across a single runBatch() so beginBatchEdit,
    // deleteSurrounding, commitText, and endBatchEdit NEVER split across two different editors.
    private val activeBatchIc = ThreadLocal<InputConnection?>()

    private fun activeConnection(): InputConnection? =
        activeBatchIc.get() ?: inputConnectionProvider()

    private inline fun <T> safeIpc(op: String, fallback: T, block: () -> T): T {
        return try {
            block()
        } catch (t: RuntimeException) {
            if (BuildConfig.DEBUG) {
                Log.w("MagwayPerf", "ic_err op=$op ex=${t.javaClass.simpleName}")
            }
            fallback
        }
    }

    override fun hasInputConnection(): Boolean = activeConnection() != null

    override fun finishComposingText() {
        val conn = activeConnection() ?: return
        safeIpc("finishComposing", Unit) {
            conn.finishComposingText()
        }
    }

    override fun getTextBeforeCursor(maxChars: Int): String {
        val conn = activeConnection() ?: return ""
        return safeIpc("before", "") {
            conn.getTextBeforeCursor(maxChars, 0)?.toString().orEmpty()
        }
    }

    override fun getTextAfterCursor(maxChars: Int): String {
        val conn = activeConnection() ?: return ""
        return safeIpc("after", "") {
            conn.getTextAfterCursor(maxChars, 0)?.toString().orEmpty()
        }
    }

    override fun commitText(text: String) {
        val conn = activeConnection() ?: return
        safeIpc("commit", Unit) {
            conn.commitText(text, 1)
        }
    }

    override fun deleteSurrounding(beforeLength: Int, afterLength: Int) {
        deleteSurrounding(beforeLength, afterLength, knownSelectionActive = null)
    }

    override fun deleteSurrounding(
        beforeLength: Int,
        afterLength: Int,
        knownSelectionActive: Boolean?
    ) {
        val conn = activeConnection() ?: return
        safeIpc("delete", Unit) {
            val hasSelection = when (knownSelectionActive) {
                true -> true
                false -> false
                null -> !conn.getSelectedText(0).isNullOrEmpty()
            }
            if (hasSelection && beforeLength > 0) {
                conn.commitText("", 1)
            } else {
                conn.deleteSurroundingText(beforeLength, afterLength)
            }
        }
    }

    override fun runBatch(block: () -> Unit) {
        val conn = activeConnection()
        if (conn == null) {
            if (BuildConfig.DEBUG) {
                Log.d("MagwayIme", "ev=batch_ic_null")
            }
            block()
            return
        }
        val previous = activeBatchIc.get()
        activeBatchIc.set(conn)
        val begun = safeIpc("beginBatch", false) { conn.beginBatchEdit() }
        try {
            block()
        } finally {
            try {
                if (begun) {
                    safeIpc("endBatch", Unit) { conn.endBatchEdit() }
                }
            } finally {
                if (previous == null) activeBatchIc.remove() else activeBatchIc.set(previous)
            }
        }
    }

    override fun performEnterAction(): Boolean {
        val conn = activeConnection() ?: return false
        val info = editorInfoProvider()
        val action = (info?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
        val isMultiLine = ((info?.inputType ?: 0) and EditorInfo.TYPE_TEXT_FLAG_MULTI_LINE) != 0

        if (!isMultiLine && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            val handled = safeIpc("defaultAction", false) { defaultActionSender() }
            if (handled) return true
        }
        safeIpc("enterCommit", Unit) { conn.commitText("\n", 1) }
        return true
    }

    override fun moveCursorLeft() = safeIpc("moveL", Unit) { CursorController.moveLeft(activeConnection()) }
    override fun moveCursorRight() = safeIpc("moveR", Unit) { CursorController.moveRight(activeConnection()) }
    override fun selectAll() = safeIpc("selectAll", Unit) { CursorController.selectAll(activeConnection()) }
    override fun copy() = safeIpc("copy", Unit) { CursorController.copy(activeConnection()) }
    override fun cut() = safeIpc("cut", Unit) { CursorController.cut(activeConnection()) }
    override fun paste() = safeIpc("paste", Unit) { CursorController.paste(activeConnection()) }

    override fun getSelectedText(): String? {
        val conn = activeConnection() ?: return null
        return safeIpc("selected", null) {
            conn.getSelectedText(0)?.toString()
        }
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

    // Lightweight internal Myanmar syllable buffer — eliminates per-keystroke
    // getTextBeforeCursor() IPC calls that lag on Facebook, Messenger, and Telegram.
    private val myanmarNormalizer = MyanmarInputNormalizer()

    // Lightweight tail mirror (up to 80 UTF-16 chars) across all languages so
    // space auto-period, auto-cap, auto-correct, and suggestions avoid blocking IPC.
    private val recentTextTail = StringBuilder(MAX_TAIL_CHARS)
    private var isTailSynced: Boolean = false

    // Selection state tracked via onUpdateSelection() to avoid double getSelectedText() IPC
    // on every backspace tap and 55ms hold repeat.
    @Volatile
    private var knownHasSelection: Boolean? = null

    // Non-blocking haptic hook backed by View.performHapticFeedback(KEYBOARD_TAP)
    // to avoid slow Vibrator service Binder IPC on every keypress.
    var onKeyboardTapHaptic: (() -> Unit)? = null

    private val undoStack = ArrayDeque<EditOperation>()
    private val redoStack = ArrayDeque<EditOperation>()

    // Guards against Android's asynchronous onUpdateSelection callbacks caused by our own edits
    // so pendingVisualE ('ေ' + 'န' -> 'နေ') is never prematurely cleared and we avoid redundant IPC.
    @Volatile
    private var lastSelfEditTimeMs: Long = 0L

    // Monotonic guards preventing stale async suggestions/glides from overwriting newer typing or
    // leaking across app/field switches.
    private val inputSessionGeneration = AtomicLong(0L)
    private val suggestionRequestId = AtomicLong(0L)
    private val glideRequestId = AtomicLong(0L)

    // Incremented whenever the IME hides or switches fields so cached ComposeView cancels hold timers.
    private val _sessionResetToken = MutableStateFlow(0)
    val sessionResetToken: StateFlow<Int> = _sessionResetToken.asStateFlow()

    @Volatile
    private var isInputViewActive: Boolean = true

    @Volatile
    private var isInputSessionOpen: Boolean = false

    private var activeEditorSignature: String? = null
    private var lastStartInputUptimeMs: Long = 0L

    private var suggestionJob: Job? = null
    private var glideJob: Job? = null
    private var translateJob: Job? = null

    @Volatile
    var latestSettings: KeyboardSettings = KeyboardSettings()
        private set

    private val soundExecutor by lazy {
        Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "magway-key-sound").apply { isDaemon = true }
        }
    }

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

    fun onStartInput(
        editorInfo: EditorInfo?,
        restarting: Boolean = false,
        fromStartInputView: Boolean = false
    ) {
        val now = SystemClock.uptimeMillis()
        val signature = buildEditorSignature(editorInfo)
        val hasIc = inputTarget.hasInputConnection()

        // Deduplicate paired onStartInput() -> onStartInputView() callbacks for the exact same editor
        // so we do not double-reset buffers or interrupt the user's first touch via sessionResetToken.
        if (fromStartInputView &&
            isInputSessionOpen &&
            signature == activeEditorSignature &&
            (restarting || (now - lastStartInputUptimeMs) in 0..450L)
        ) {
            isInputViewActive = true
            val inputType = editorInfo?.inputType ?: 0
            val inputClass = inputType and EditorInfo.TYPE_MASK_CLASS
            val variation = inputType and EditorInfo.TYPE_MASK_VARIATION
            val imeOptions = editorInfo?.imeOptions ?: 0
            val sensitive = isSensitiveInputType(inputClass, variation, imeOptions)
            val numericOnly = inputClass == EditorInfo.TYPE_CLASS_NUMBER ||
                inputClass == EditorInfo.TYPE_CLASS_PHONE ||
                inputClass == EditorInfo.TYPE_CLASS_DATETIME
            if (!sensitive && !numericOnly && hasIc && !myanmarNormalizer.isSynced) {
                val initialBefore = inputTarget.getTextBeforeCursor(MAX_TAIL_CHARS)
                seedTailBuffer(initialBefore)
                myanmarNormalizer.seedFromEditor(initialBefore)
            }
            if (BuildConfig.DEBUG) {
                Log.d(
                    "MagwayIme",
                    "ctrl=startInputView_dedup restarting=$restarting hasIc=$hasIc sessionGen=${inputSessionGeneration.get()}"
                )
            }
            return
        }

        val sessionGen = inputSessionGeneration.incrementAndGet()
        cancelPendingAsyncWork()
        isInputSessionOpen = true
        isInputViewActive = true
        activeEditorSignature = signature
        lastStartInputUptimeMs = now
        // Never allow Field A's recent edit timestamp to suppress Field B's initial selection update.
        lastSelfEditTimeMs = 0L
        _sessionResetToken.update { it + 1 }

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

        knownHasSelection = if (editorInfo != null && editorInfo.initialSelStart >= 0 && editorInfo.initialSelEnd >= 0) {
            editorInfo.initialSelStart != editorInfo.initialSelEnd
        } else {
            null
        }

        undoStack.clear()
        redoStack.clear()
        myanmarNormalizer.reset()
        resetTailBuffer()

        // Single bounded read per field activation when an active InputConnection is attached.
        // If IC is temporarily null, leave buffers unsynced so the first keystroke re-seeds cleanly.
        val initialBefore = if (!sensitive && !numericOnly && hasIc) {
            inputTarget.getTextBeforeCursor(MAX_TAIL_CHARS)
        } else {
            ""
        }
        if (!sensitive && !numericOnly && hasIc) {
            seedTailBuffer(initialBefore)
            myanmarNormalizer.seedFromEditor(initialBefore)
        }
        val shouldAutoCap = !sensitive && !numericOnly && shouldAutoCapitalize(lang.mode, initialBefore)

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
        if (BuildConfig.DEBUG) {
            Log.d(
                "MagwayIme",
                "ctrl=startInput restarting=$restarting fromView=$fromStartInputView hasIc=$hasIc sessionGen=$sessionGen"
            )
        }
        if (!sensitive && hasIc && sessionGen == inputSessionGeneration.get()) {
            scope.launch(Dispatchers.IO) {
                suggestionEngine.refreshPersonalWords()
            }
            refreshSuggestions(if (isTailSynced) recentTextTail.toString() else null)
        }
    }

    fun onWindowShown() {
        isInputViewActive = true
        refreshVoiceCapability()
    }

    fun onWindowHidden() {
        isInputViewActive = false
        lastSelfEditTimeMs = 0L
        inputSessionGeneration.incrementAndGet()
        cancelPendingAsyncWork()
        _sessionResetToken.update { it + 1 }
        myanmarNormalizer.reset()
        resetTailBuffer()
        knownHasSelection = null
        voiceTypingManager.cancel()
        if (_uiState.value.pendingVisualE) {
            _uiState.update { it.copy(pendingVisualE = false) }
        }
        if (BuildConfig.DEBUG) {
            Log.d("MagwayIme", "ctrl=windowHidden sessionGen=${inputSessionGeneration.get()}")
        }
    }

    fun onFinishInputView(finishingInput: Boolean) {
        inputTarget.finishComposingText()
        isInputViewActive = false
        lastSelfEditTimeMs = 0L
        if (finishingInput) {
            onFinishInput()
            return
        }
        cancelPendingAsyncWork()
        _sessionResetToken.update { it + 1 }
        voiceTypingManager.cancel()
        if (BuildConfig.DEBUG) {
            Log.d("MagwayIme", "ctrl=finishInputView restarting=true sessionGen=${inputSessionGeneration.get()}")
        }
    }

    fun onFinishInput() {
        inputTarget.finishComposingText()
        isInputSessionOpen = false
        isInputViewActive = false
        activeEditorSignature = null
        lastStartInputUptimeMs = 0L
        lastSelfEditTimeMs = 0L
        inputSessionGeneration.incrementAndGet()
        cancelPendingAsyncWork()
        _sessionResetToken.update { it + 1 }
        myanmarNormalizer.reset()
        resetTailBuffer()
        undoStack.clear()
        redoStack.clear()
        knownHasSelection = null
        voiceTypingManager.cancel()
        _uiState.update {
            if (!it.pendingVisualE && it.suggestions.isEmpty() && !it.canUndo && !it.canRedo) it
            else it.copy(
                pendingVisualE = false,
                suggestions = emptyList(),
                canUndo = false,
                canRedo = false
            )
        }
        if (BuildConfig.DEBUG) {
            Log.d("MagwayIme", "ctrl=finishInput sessionGen=${inputSessionGeneration.get()}")
        }
    }

    private fun buildEditorSignature(info: EditorInfo?): String {
        if (info == null) return "null"
        return "${info.packageName}|${info.fieldId}|${info.inputType}|${info.imeOptions}|${info.initialSelStart}|${info.initialSelEnd}"
    }

    fun onSelectionUpdated() {
        onSelectionUpdated(
            oldSelStart = -1,
            oldSelEnd = -1,
            newSelStart = -1,
            newSelEnd = -1,
            candidatesStart = -1,
            candidatesEnd = -1
        )
    }

    fun onSelectionUpdated(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int
    ) {
        if (newSelStart >= 0 && newSelEnd >= 0) {
            knownHasSelection = newSelStart != newSelEnd
        }
        val elapsed = SystemClock.uptimeMillis() - lastSelfEditTimeMs
        // Ignore selection callbacks fired by our own commitText/deleteSurrounding calls.
        if (elapsed in 0..180L) return
        // User manually moved cursor or switched fields — reset internal buffers.
        if (oldSelStart == newSelStart && oldSelEnd == newSelEnd && oldSelStart >= 0) return
        myanmarNormalizer.reset()
        resetTailBuffer()
        suggestionJob?.cancel()
        glideJob?.cancel()
        suggestionRequestId.incrementAndGet()
        glideRequestId.incrementAndGet()
        if (_uiState.value.pendingVisualE) {
            _uiState.update { if (it.pendingVisualE) it.copy(pendingVisualE = false) else it }
        }
        refreshSuggestions()
    }

    fun onKeyPressed(
        key: KeyModel,
        overrideOutput: String? = null,
        skipViewHaptic: Boolean = false
    ) {
        val startNanos = if (BuildConfig.DEBUG) SystemClock.elapsedRealtimeNanos() else 0L
        triggerFeedback(key.type, skipViewHaptic = skipViewHaptic)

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
                myanmarNormalizer.reset()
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
        if (BuildConfig.DEBUG) {
            val elapsedMs = (SystemClock.elapsedRealtimeNanos() - startNanos) / 1_000_000L
            if (elapsedMs >= SLOW_KEY_WARN_MS) {
                Log.d("MagwayPerf", "slow_key type=${key.type.name} ms=$elapsedMs")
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
        myanmarNormalizer.reset()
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
        myanmarNormalizer.recordExternalEdit(0, emoji)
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
        val before = currentTailOrFetch(80)
        suggestionJob?.cancel()
        suggestionRequestId.incrementAndGet()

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
        myanmarNormalizer.recordExternalEdit(currentToken.length, commit)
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
        val snapshotPath = pathKeys.toList()
        val reqId = glideRequestId.incrementAndGet()
        val sessionGen = inputSessionGeneration.get()
        glideJob?.cancel()
        glideJob = scope.launch(Dispatchers.Default) {
            val candidates = suggestionEngine.matchGlidePath(
                pathKeys = snapshotPath,
                isMyanmarScript = isMyanmar,
                isSensitiveField = false,
                limit = 5,
                isCancelled = {
                    !isActive || reqId != glideRequestId.get() || sessionGen != inputSessionGeneration.get()
                }
            )
            ensureActive()
            if (reqId != glideRequestId.get() || sessionGen != inputSessionGeneration.get()) return@launch
            if (_uiState.value.isSensitiveField) return@launch
            if (candidates.isNotEmpty()) {
                _uiState.update { it.copy(suggestions = candidates) }
            }
        }
    }

    fun commitGlidePath(pathKeys: List<String>) {
        val state = _uiState.value
        if (state.isSensitiveField || pathKeys.size < 2) return
        val isMyanmar = state.mode == KeyboardMode.MYANMAR ||
            state.mode == KeyboardMode.MON ||
            state.mode == KeyboardMode.SHAN
        val snapshotPath = pathKeys.toList()
        val capsLock = state.capsLock
        val shifted = state.shifted
        val reqId = glideRequestId.incrementAndGet()
        val sessionGen = inputSessionGeneration.get()
        glideJob?.cancel()
        glideJob = scope.launch {
            val candidates = withContext(Dispatchers.Default) {
                suggestionEngine.matchGlidePath(
                    pathKeys = snapshotPath,
                    isMyanmarScript = isMyanmar,
                    isSensitiveField = false,
                    limit = 5,
                    isCancelled = {
                        !isActive || reqId != glideRequestId.get() || sessionGen != inputSessionGeneration.get()
                    }
                )
            }
            if (reqId != glideRequestId.get() || sessionGen != inputSessionGeneration.get()) return@launch
            if (!isInputViewActive || _uiState.value.isSensitiveField) return@launch
            val rawWord = candidates.firstOrNull() ?: return@launch
            val finalWord = when {
                isMyanmar -> rawWord
                capsLock -> rawWord.uppercase()
                shifted -> rawWord.replaceFirstChar { it.uppercase() }
                else -> rawWord
            }
            triggerFeedback(KeyType.CHARACTER)
            val before = currentTailOrFetch(8)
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
            myanmarNormalizer.recordExternalEdit(0, commit)
            _uiState.update {
                it.copy(
                    pendingVisualE = false,
                    shifted = capsLock,
                    suggestions = candidates.drop(1)
                )
            }
            if (trailing.isNotEmpty() && latestSettings.nextWordSuggestionsEnabled) {
                refreshSuggestions(before + commit)
            }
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
            myanmarNormalizer.reset()
        } else {
            applyTextChange(deleteCount = 0, deletedText = "", commitText = clean)
            myanmarNormalizer.recordExternalEdit(0, clean)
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
        myanmarNormalizer.recordExternalEdit(0, finalCommit)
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
        lastSelfEditTimeMs = SystemClock.uptimeMillis()
        inputTarget.runBatch {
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
        }
        redoStack.addLast(op)
        myanmarNormalizer.reset()
        resetTailBuffer()
        syncUndoRedoFlags()
        refreshSuggestions()
    }

    fun redoLastEdit() {
        if (_uiState.value.isSensitiveField || redoStack.isEmpty()) return
        triggerFeedback(KeyType.MODE_SWITCH)
        val op = redoStack.removeLast()
        lastSelfEditTimeMs = SystemClock.uptimeMillis()
        inputTarget.runBatch {
            if (op.deletedText.isNotEmpty()) {
                val before = inputTarget.getTextBeforeCursor(op.deletedText.length + 4)
                inputTarget.deleteSurrounding(
                    op.deletedText.length.coerceAtMost(before.length),
                    0,
                    knownSelectionActive = knownHasSelection
                )
            }
            if (op.insertedText.isNotEmpty()) {
                inputTarget.commitText(op.insertedText)
            }
        }
        undoStack.addLast(op)
        myanmarNormalizer.reset()
        resetTailBuffer()
        syncUndoRedoFlags()
        refreshSuggestions()
    }

    fun toggleMyanmarDigits() {
        triggerFeedback(KeyType.MODE_SWITCH)
        _uiState.update { it.copy(useMyanmarDigits = !it.useMyanmarDigits) }
    }

    fun onCursorLeft() {
        triggerFeedback(KeyType.MODE_SWITCH)
        myanmarNormalizer.reset()
        resetTailBuffer()
        _uiState.update { it.copy(pendingVisualE = false) }
        inputTarget.moveCursorLeft()
    }

    fun onCursorRight() {
        triggerFeedback(KeyType.MODE_SWITCH)
        myanmarNormalizer.reset()
        resetTailBuffer()
        _uiState.update { it.copy(pendingVisualE = false) }
        inputTarget.moveCursorRight()
    }

    fun onSelectAll() {
        triggerFeedback(KeyType.MODE_SWITCH)
        knownHasSelection = true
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
            myanmarNormalizer.recordExternalEdit(0, clipText)
            scope.launch {
                clipboardRepository.saveClip(
                    text = clipText,
                    isSensitiveField = _uiState.value.isSensitiveField,
                    enabled = latestSettings.clipboardHistoryEnabled
                )
            }
        } else {
            myanmarNormalizer.reset()
            inputTarget.paste()
        }
    }

    fun pasteClipboardItem(text: String) {
        triggerFeedback(KeyType.CHARACTER)
        applyTextChange(deleteCount = 0, deletedText = "", commitText = text)
        myanmarNormalizer.recordExternalEdit(0, text)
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
        if (!isInputViewActive) return
        handleBackspace(playSound = false, skipViewHaptic = true)
    }

    fun handleDeleteWordBackward() {
        if (!isInputViewActive) return
        triggerFeedback(KeyType.BACKSPACE)
        if (deleteActiveSelectionIfPresent()) return
        val before = currentTailOrFetch(64)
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
        myanmarNormalizer.recordBackspace(deleteCount)
        val autoCap = !_uiState.value.isSensitiveField && shouldAutoCapitalize(_uiState.value.mode)
        _uiState.update { it.copy(pendingVisualE = false, shifted = if (autoCap) true else it.shifted) }
        refreshSuggestions(if (isTailSynced) recentTextTail.toString() else null)
    }

    fun destroy() {
        isInputViewActive = false
        inputSessionGeneration.incrementAndGet()
        cancelPendingAsyncWork()
        voiceTypingManager.destroy()
        runCatching { soundExecutor.shutdownNow() }
    }

    private fun cancelPendingAsyncWork() {
        suggestionJob?.cancel()
        glideJob?.cancel()
        translateJob?.cancel()
        suggestionRequestId.incrementAndGet()
        glideRequestId.incrementAndGet()
    }

    private fun applyTextChange(deleteCount: Int, deletedText: String, commitText: String) {
        lastSelfEditTimeMs = SystemClock.uptimeMillis()
        val hasSelectionHint = knownHasSelection
        inputTarget.runBatch {
            if (deleteCount > 0) {
                inputTarget.deleteSurrounding(deleteCount, 0, knownSelectionActive = hasSelectionHint)
            }
            if (commitText.isNotEmpty()) {
                inputTarget.commitText(commitText)
            }
        }
        if (knownHasSelection == true) {
            knownHasSelection = false
            resetTailBuffer()
            if (commitText.isNotEmpty()) {
                seedTailBuffer(commitText)
            }
        } else {
            applyToTailBuffer(deleteCount, commitText)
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

    private fun deleteActiveSelectionIfPresent(): Boolean {
        val selState = knownHasSelection
        if (selState == false) return false
        val selected = inputTarget.getSelectedText()
        if (!selected.isNullOrEmpty()) {
            knownHasSelection = true
            applyTextChange(deleteCount = 1, deletedText = selected, commitText = "")
            myanmarNormalizer.reset()
            resetTailBuffer()
            _uiState.update { it.copy(pendingVisualE = false) }
            refreshSuggestions()
            return true
        }
        knownHasSelection = false
        return false
    }

    private fun handleBackspace(playSound: Boolean = true, skipViewHaptic: Boolean = false) {
        if (playSound && !skipViewHaptic) triggerFeedback(KeyType.BACKSPACE)
        if (deleteActiveSelectionIfPresent()) return

        val mode = _uiState.value.mode
        val isMyanmarMode = mode == KeyboardMode.MYANMAR ||
            mode == KeyboardMode.MON ||
            mode == KeyboardMode.SHAN

        // Fast zero-IPC path for Myanmar typing when internal syllable buffer has tracked content.
        if (isMyanmarMode && myanmarNormalizer.isSynced) {
            val buffered = myanmarNormalizer.snapshot()
            if (buffered.isNotEmpty()) {
                val deleteLen = myanmarNormalizer.computeBackspaceDeleteLength(buffered)
                if (deleteLen > 0) {
                    val removed = buffered.takeLast(deleteLen.coerceAtMost(buffered.length))
                    myanmarNormalizer.recordBackspace(deleteLen)
                    applyTextChange(deleteCount = deleteLen, deletedText = removed, commitText = "")
                }
                val newPendingE = myanmarNormalizer.pendingVisualE
                _uiState.update {
                    if (it.pendingVisualE == newPendingE) it
                    else it.copy(pendingVisualE = newPendingE)
                }
                refreshSuggestions(myanmarNormalizer.snapshot())
                return
            }
        }

        val before = if (!isMyanmarMode && isTailSynced && recentTextTail.isNotEmpty()) {
            recentTextTail.toString()
        } else {
            inputTarget.getTextBeforeCursor(32).also {
                if (it.isNotEmpty() || !isTailSynced) seedTailBuffer(it)
            }
        }
        if (before.isEmpty()) {
            myanmarNormalizer.reset()
            val autoCap = !_uiState.value.isSensitiveField && shouldAutoCapitalize(mode, "")
            _uiState.update { it.copy(pendingVisualE = false, suggestions = emptyList(), shifted = autoCap) }
            return
        }

        if (mode == KeyboardMode.KOREAN) {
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

        val deleteLen = if (isMyanmarMode) {
            myanmarNormalizer.seedFromEditor(before)
            val len = myanmarNormalizer.computeBackspaceDeleteLength(before)
            myanmarNormalizer.recordBackspace(len)
            len
        } else {
            BackspaceHandler.computeDeleteLength(before)
        }
        if (deleteLen > 0) {
            val removed = before.takeLast(deleteLen.coerceAtMost(before.length))
            applyTextChange(deleteCount = deleteLen, deletedText = removed, commitText = "")
        }
        val tailAfter = if (isTailSynced) recentTextTail.toString() else ""
        val autoCap = !_uiState.value.isSensitiveField && shouldAutoCapitalize(mode, tailAfter)
        _uiState.update {
            it.copy(
                pendingVisualE = if (isMyanmarMode) myanmarNormalizer.pendingVisualE else false,
                shifted = if (autoCap) true else it.shifted
            )
        }
        refreshSuggestions(if (isMyanmarMode) myanmarNormalizer.snapshot() else if (isTailSynced) tailAfter else null)
    }

    private fun handleSpace() {
        val state = _uiState.value
        _uiState.update { it.copy(pendingVisualE = false) }

        if (state.mode == KeyboardMode.CHINESE_PINYIN && state.suggestions.isNotEmpty()) {
            commitSuggestion(state.suggestions.first())
            return
        }

        if (isLatinAutoPeriodLanguage(state.mode) && latestSettings.doubleSpacePeriodEnabled) {
            val before = currentTailOrFetch(4)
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
            val before = currentTailOrFetch(80)
            val token = suggestionEngine.extractCurrentToken(before)
            val corrected = suggestionEngine.autoCorrectWord(token, isSensitiveField = false)
            if (corrected != null && token.isNotEmpty()) {
                applyTextChange(deleteCount = token.length, deletedText = token, commitText = "$corrected ")
                myanmarNormalizer.recordExternalEdit(token.length, "$corrected ")
                _uiState.update { it.copy(suggestions = emptyList()) }
                return
            }
        }

        applyTextChange(deleteCount = 0, deletedText = "", commitText = " ")
        myanmarNormalizer.recordExternalEdit(0, " ")
        _uiState.update { it.copy(suggestions = emptyList()) }
        if (latestSettings.suggestionsEnabled && latestSettings.nextWordSuggestionsEnabled && !state.isSensitiveField) {
            val before = currentTailOrFetch(40)
            refreshSuggestions(if (before.endsWith(" ")) before else "$before ")
        }
    }

    private fun handleEnter() {
        val state = _uiState.value
        inputTarget.performEnterAction()
        myanmarNormalizer.reset()
        resetTailBuffer()
        val autoCap = !state.isSensitiveField && shouldAutoCapitalize(state.mode, "\n")
        _uiState.update { it.copy(pendingVisualE = false, suggestions = emptyList(), shifted = autoCap) }
    }

    private fun commitCharacterInput(rawInput: String) {
        val state = _uiState.value
        var cachedBefore: String? = null
        when (state.mode) {
            KeyboardMode.MYANMAR, KeyboardMode.MON, KeyboardMode.SHAN -> {
                if (!inputTarget.hasInputConnection()) {
                    myanmarNormalizer.reset()
                    resetTailBuffer()
                    return
                }
                // Seed buffer ONCE after cursor jumps/field switches; fast consecutive taps
                // perform zero getTextBeforeCursor() Binder IPC calls.
                if (!myanmarNormalizer.isSynced) {
                    myanmarNormalizer.seedFromEditor(inputTarget.getTextBeforeCursor(16))
                }
                val beforeSnapshot = myanmarNormalizer.snapshot()
                val cmd = myanmarNormalizer.processInput(rawInput)
                val deleted = if (cmd.deleteBeforeCursor > 0) {
                    beforeSnapshot.takeLast(cmd.deleteBeforeCursor.coerceAtMost(beforeSnapshot.length))
                } else ""
                applyTextChange(
                    deleteCount = cmd.deleteBeforeCursor,
                    deletedText = deleted,
                    commitText = cmd.commitText
                )
                cachedBefore = if (isTailSynced) recentTextTail.toString() else myanmarNormalizer.snapshot()
                if (state.pendingVisualE != cmd.pendingVisualE || state.shifted) {
                    _uiState.update {
                        if (it.pendingVisualE == cmd.pendingVisualE && !it.shifted) it
                        else it.copy(pendingVisualE = cmd.pendingVisualE, shifted = false)
                    }
                }
            }
            KeyboardMode.KOREAN -> {
                val before = currentTailOrFetch(4)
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
                val before = currentTailOrFetch(6)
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
                if (isTailSynced) {
                    cachedBefore = recentTextTail.toString()
                }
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
            suggestionRequestId.incrementAndGet()
            if (state.suggestions.isNotEmpty()) _uiState.update { it.copy(suggestions = emptyList()) }
            return
        }

        if (state.mode == KeyboardMode.CHINESE_PINYIN) {
            val before = cachedBeforeCursor ?: currentTailOrFetch(16)
            val pinyin = PinyinComposer.extractTrailingPinyin(before)
            val candidates = PinyinComposer.candidates(pinyin, limit = 8)
            _uiState.update { it.copy(suggestions = candidates) }
            return
        }

        if (!settings.suggestionsEnabled) {
            suggestionJob?.cancel()
            suggestionRequestId.incrementAndGet()
            if (state.suggestions.isNotEmpty()) _uiState.update { it.copy(suggestions = emptyList()) }
            return
        }

        val before = cachedBeforeCursor ?: currentTailOrFetch(64)
        val mode = state.mode
        val suggestionLang = settings.suggestionLanguage
        val spellCheck = settings.spellCheckingEnabled
        val nextWord = settings.nextWordSuggestionsEnabled
        val emojiEnabled = settings.emojiSuggestionsEnabled
        val skinTone = settings.defaultEmojiSkinTone

        val reqId = suggestionRequestId.incrementAndGet()
        val sessionGen = inputSessionGeneration.get()
        suggestionJob?.cancel()
        suggestionJob = scope.launch(Dispatchers.Default) {
            val startNanos = if (BuildConfig.DEBUG) SystemClock.elapsedRealtimeNanos() else 0L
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

            ensureActive()
            if (reqId != suggestionRequestId.get() || sessionGen != inputSessionGeneration.get()) return@launch

            val emojiMatches = if (emojiEnabled && token.length >= 2 &&
                (mode == KeyboardMode.MYANMAR || isLatinAutoPeriodLanguage(mode))
            ) {
                EmojiData.suggestForText(token, skinTone = skinTone, limit = 2)
            } else {
                emptyList()
            }

            ensureActive()
            if (reqId != suggestionRequestId.get() || sessionGen != inputSessionGeneration.get()) return@launch
            if (_uiState.value.isSensitiveField) return@launch

            val combined = (wordMatches + emojiMatches).distinct().take(6)
            if (BuildConfig.DEBUG) {
                val elapsedMs = (SystemClock.elapsedRealtimeNanos() - startNanos) / 1_000_000L
                if (elapsedMs >= SLOW_SUGGEST_WARN_MS) {
                    Log.d("MagwayPerf", "slow_suggest ms=$elapsedMs count=${combined.size}")
                }
            }
            _uiState.update { current ->
                if (reqId != suggestionRequestId.get() || sessionGen != inputSessionGeneration.get() || current.isSensitiveField) {
                    current
                } else if (current.suggestions == combined) {
                    current
                } else {
                    current.copy(suggestions = combined)
                }
            }
        }
    }

    private fun currentTailOrFetch(maxChars: Int): String {
        if (isTailSynced) {
            val len = recentTextTail.length
            return if (len <= maxChars) recentTextTail.toString() else recentTextTail.substring(len - maxChars, len)
        }
        val fetched = inputTarget.getTextBeforeCursor(maxChars.coerceAtLeast(MAX_TAIL_CHARS))
        seedTailBuffer(fetched)
        return if (fetched.length <= maxChars) fetched else fetched.takeLast(maxChars)
    }

    private fun resetTailBuffer() {
        recentTextTail.setLength(0)
        isTailSynced = false
    }

    private fun seedTailBuffer(text: String) {
        recentTextTail.setLength(0)
        val start = (text.length - MAX_TAIL_CHARS).coerceAtLeast(0)
        recentTextTail.append(text, start, text.length)
        isTailSynced = true
    }

    private fun applyToTailBuffer(deleteCount: Int, commitText: String) {
        if (!isTailSynced) return
        if (deleteCount > 0) {
            if (deleteCount >= recentTextTail.length) {
                // We may have deleted past what our tail cache knows — mark unsynced only if non-empty commit follows
                recentTextTail.setLength(0)
                if (commitText.isEmpty()) {
                    isTailSynced = false
                    return
                }
            } else {
                recentTextTail.delete(recentTextTail.length - deleteCount, recentTextTail.length)
            }
        }
        if (commitText.isNotEmpty()) {
            recentTextTail.append(commitText)
        }
        if (recentTextTail.length > MAX_TAIL_CHARS) {
            recentTextTail.delete(0, recentTextTail.length - MAX_TAIL_CHARS)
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

    private fun shouldAutoCapitalize(mode: KeyboardMode, knownBefore: String? = null): Boolean {
        if (!latestSettings.autoCapitalizationEnabled) return false
        if (!isShiftCapsLockSupported(mode)) return false
        val before = knownBefore ?: currentTailOrFetch(4)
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

    private fun triggerFeedback(type: KeyType, skipViewHaptic: Boolean = false) {
        val settings = latestSettings
        if (settings.soundEnabled) {
            val fx = when (type) {
                KeyType.BACKSPACE -> AudioManager.FX_KEYPRESS_DELETE
                KeyType.SPACE -> AudioManager.FX_KEYPRESS_SPACEBAR
                KeyType.ENTER -> AudioManager.FX_KEYPRESS_RETURN
                else -> AudioManager.FX_KEYPRESS_STANDARD
            }
            val volume = settings.soundVolume.coerceIn(0.1f, 1.0f)
            runCatching {
                soundExecutor.execute {
                    runCatching { audioManager?.playSoundEffect(fx, volume) }
                }
            }
        }
        if (settings.vibrationEnabled && !skipViewHaptic) {
            val viewHaptic = onKeyboardTapHaptic
            if (viewHaptic != null) {
                // Fast, non-blocking platform haptic (no Vibrator Binder IPC stall on keypress)
                runCatching { viewHaptic() }
                return
            }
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

    companion object {
        private const val MAX_TAIL_CHARS = 80
        private const val SLOW_KEY_WARN_MS = 12L
        private const val SLOW_SUGGEST_WARN_MS = 16L
    }
}
