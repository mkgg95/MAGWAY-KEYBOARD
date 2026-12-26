package com.magway.keyboard.keyboard

import android.inputmethodservice.InputMethodService
import android.util.Log
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import com.magway.keyboard.BuildConfig
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.magway.keyboard.MagwayKeyboardApp
import com.magway.keyboard.engine.VoiceCapabilityInfo
import com.magway.keyboard.engine.VoiceState
import com.magway.keyboard.settings.KeyboardSettings
import com.magway.keyboard.theme.ThemePresets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Native Android InputMethodService for မကွေးကီးဘုတ် (MAGWAY KEYBOARD).
 *
 * Implements LifecycleOwner, ViewModelStoreOwner, and SavedStateRegistryOwner so
 * Jetpack Compose renders reliably inside the system IME window across all Android apps.
 */
class MagwayInputMethodService :
    InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private lateinit var controller: KeyboardController
    // Cache the inflated keyboard ComposeView so re-opening the IME avoids full inflation jank.
    private var cachedInputView: ComposeView? = null

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)

        val app = application as MagwayKeyboardApp
        val target = ImsInputTarget(
            inputConnectionProvider = { currentInputConnection },
            editorInfoProvider = { currentInputEditorInfo },
            defaultActionSender = { sendDefaultEditorAction(true) }
        )
        controller = KeyboardController(
            context = this,
            scope = serviceScope,
            settingsRepository = app.settingsRepository,
            suggestionEngine = app.suggestionEngine,
            clipboardRepository = app.clipboardRepository,
            inputTarget = target
        )
    }

    override fun onCreateInputView(): View {
        attachTreeOwnersToWindowDecor()
        // Reuse cached view if already created for this service lifecycle
        cachedInputView?.let { existing ->
            (existing.parent as? ViewGroup)?.let { parent ->
                parent.removeView(existing)
            }
            existing.setViewTreeLifecycleOwner(this@MagwayInputMethodService)
            existing.setViewTreeViewModelStoreOwner(this@MagwayInputMethodService)
            existing.setViewTreeSavedStateRegistryOwner(this@MagwayInputMethodService)
            controller.onKeyboardTapHaptic = {
                existing.performHapticFeedback(
                    HapticFeedbackConstants.KEYBOARD_TAP,
                    HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
                )
            }
            logLifecycle("onCreateInputView_reused", currentInputEditorInfo, restarting = false)
            return existing
        }
        val app = application as MagwayKeyboardApp

        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@MagwayInputMethodService)
            setViewTreeViewModelStoreOwner(this@MagwayInputMethodService)
            setViewTreeSavedStateRegistryOwner(this@MagwayInputMethodService)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)

            setContent {
                val activeTheme by app.themeRepository.activeThemeFlow.collectAsState(
                    initial = ThemePresets.findById("minimal_white")
                )
                val settings by app.settingsRepository.settingsFlow.collectAsState(
                    initial = KeyboardSettings()
                )
                val uiState by controller.uiState.collectAsState()
                val sessionResetToken by controller.sessionResetToken.collectAsState()
                val voiceState by controller.voiceState.collectAsState(initial = VoiceState.Idle)
                val voiceCapability by controller.voiceCapability.collectAsState(initial = VoiceCapabilityInfo())
                // Only subscribe to clipboard DB emissions while the clipboard panel is open
                val clipboardEntries = if (uiState.activePanel == ActivePanel.CLIPBOARD) {
                    val entries by app.clipboardRepository.recentEntriesFlow.collectAsState(initial = emptyList())
                    entries
                } else {
                    emptyList()
                }
                val onKeyPressedFromGrid = remember {
                    { key: KeyModel, override: String? ->
                        controller.onKeyPressed(key, override, skipViewHaptic = true)
                    }
                }

                MagwayKeyboardView(
                    theme = activeTheme,
                    uiState = uiState,
                    settings = settings,
                    clipboardEntries = clipboardEntries,
                    voiceState = voiceState,
                    voiceCapability = voiceCapability,
                    onKeyPressed = onKeyPressedFromGrid,
                    onBackspaceRepeat = controller::handleBackspaceRepeat,
                    onDeleteWordBackward = controller::handleDeleteWordBackward,
                    onSuggestionClick = controller::commitSuggestion,
                    onEmojiClick = controller::commitEmoji,
                    onToggleFavoriteEmoji = controller::toggleFavoriteEmoji,
                    onSelectLanguage = controller::selectLanguage,
                    onSpaceSwipeLanguage = controller::cycleLanguage,
                    onTogglePanel = controller::togglePanel,
                    onCursorLeft = controller::onCursorLeft,
                    onCursorRight = controller::onCursorRight,
                    onSelectAll = controller::onSelectAll,
                    onCopy = controller::onCopy,
                    onCut = controller::onCut,
                    onPasteSystem = controller::onPasteFromSystem,
                    onUndo = controller::undoLastEdit,
                    onRedo = controller::redoLastEdit,
                    onPasteClipboardItem = controller::pasteClipboardItem,
                    onDeleteClipboardItem = remember {
                        { id: Int -> serviceScope.launch { app.clipboardRepository.deleteEntry(id) } }
                    },
                    onTogglePinClipboardItem = remember {
                        { id: Int, pinned: Boolean -> serviceScope.launch { app.clipboardRepository.togglePinned(id, pinned) } }
                    },
                    onClearClipboard = remember {
                        { serviceScope.launch { app.clipboardRepository.clearAll() } }
                    },
                    onEnableClipboard = remember {
                        { serviceScope.launch { app.settingsRepository.setClipboardHistoryEnabled(true) } }
                    },
                    onToggleMyanmarDigits = controller::toggleMyanmarDigits,
                    onSpaceLongPress = controller::showInputMethodPicker,
                    onStartVoice = controller::startVoiceTyping,
                    onStopVoice = controller::stopVoiceTyping,
                    onCancelVoice = controller::cancelVoiceTyping,
                    onInsertVoiceText = controller::insertVoiceText,
                    onSelectVoiceLanguage = controller::setVoiceLanguage,
                    onRequestMicPermission = remember { { controller.openAppScreen("request_mic") } },
                    onOpenThemes = remember { { controller.openAppScreen("themes") } },
                    onOpenSettings = remember { { controller.openAppScreen("settings") } },
                    onSetOneHandedMode = remember {
                        { mode: String -> serviceScope.launch { app.settingsRepository.setOneHandedMode(mode) } }
                    },
                    onTranslateSourceChange = controller::setTranslateSourceLang,
                    onTranslateTargetChange = controller::setTranslateTargetLang,
                    onSwapTranslateLanguages = controller::swapTranslateLanguages,
                    onTranslateInputChange = controller::setTranslateInput,
                    onPullTextForTranslate = remember { { controller.pullTextForTranslate(autoRunIfNonEmpty = true) } },
                    onRunTranslate = remember { { controller.runTranslate() } },
                    onInsertTranslatedText = remember { { text: String -> controller.insertTranslatedText(text) } },
                    onGlidePreview = controller::previewGlidePath,
                    onCommitGlide = controller::commitGlidePath,
                    onAdjustHeight = remember {
                        { h: Float -> serviceScope.launch { app.settingsRepository.setKeyboardHeightDp(h) } }
                    },
                    onSelectLedMode = remember {
                        { modeId: String -> serviceScope.launch { app.settingsRepository.setLedMode(modeId) } }
                    },
                    onCollapseKeyboard = remember { { requestHideSelf(0) } },
                    sessionResetToken = sessionResetToken
                )
            }
        }
        controller.onKeyboardTapHaptic = {
            composeView.performHapticFeedback(
                HapticFeedbackConstants.KEYBOARD_TAP,
                HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
            )
        }
        cachedInputView = composeView
        return composeView
    }

    override fun onBindInput() {
        super.onBindInput()
        logLifecycle("onBindInput", currentInputEditorInfo, restarting = false)
    }

    override fun onUnbindInput() {
        logLifecycle("onUnbindInput", currentInputEditorInfo, restarting = false)
        if (::controller.isInitialized) {
            controller.onFinishInput()
        }
        super.onUnbindInput()
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        logLifecycle("onStartInput", attribute, restarting = restarting)
        if (::controller.isInitialized) {
            controller.onStartInput(
                editorInfo = attribute,
                restarting = restarting,
                fromStartInputView = false
            )
            // Keep Compose alive when switching directly from Field A to Field B
            // while the IME window remains visible without re-invoking onStartInputView.
            if (isInputViewShown) {
                attachTreeOwnersToWindowDecor()
                safeMoveLifecycleToResumed()
                controller.onWindowShown()
            }
        }
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        logLifecycle("onStartInputView", info, restarting = restarting)
        attachTreeOwnersToWindowDecor()
        safeMoveLifecycleToResumed()
        if (::controller.isInitialized) {
            controller.onStartInput(
                editorInfo = info,
                restarting = restarting,
                fromStartInputView = true
            )
            controller.onWindowShown()
        }
    }

    override fun onWindowShown() {
        super.onWindowShown()
        logLifecycle("onWindowShown", currentInputEditorInfo, restarting = false)
        attachTreeOwnersToWindowDecor()
        safeMoveLifecycleToResumed()
        if (::controller.isInitialized) {
            controller.onWindowShown()
        }
    }

    override fun onWindowHidden() {
        super.onWindowHidden()
        logLifecycle("onWindowHidden", currentInputEditorInfo, restarting = false)
        if (::controller.isInitialized) {
            controller.onWindowHidden()
        }
        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        }
    }

    override fun onFinishInput() {
        logLifecycle("onFinishInput", currentInputEditorInfo, restarting = false)
        runCatching { currentInputConnection?.finishComposingText() }
        if (::controller.isInitialized) {
            controller.onFinishInput()
        }
        super.onFinishInput()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        logLifecycle("onFinishInputView", currentInputEditorInfo, restarting = finishingInput)
        runCatching { currentInputConnection?.finishComposingText() }
        if (::controller.isInitialized) {
            controller.onFinishInputView(finishingInput)
        }
        if (finishingInput && lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        } else if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        }
        super.onFinishInputView(finishingInput)
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int
    ) {
        super.onUpdateSelection(
            oldSelStart,
            oldSelEnd,
            newSelStart,
            newSelEnd,
            candidatesStart,
            candidatesEnd
        )
        if (::controller.isInitialized) {
            controller.onSelectionUpdated(
                oldSelStart = oldSelStart,
                oldSelEnd = oldSelEnd,
                newSelStart = newSelStart,
                newSelEnd = newSelEnd,
                candidatesStart = candidatesStart,
                candidatesEnd = candidatesEnd
            )
        }
    }

    override fun onEvaluateFullscreenMode(): Boolean {
        return false
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::controller.isInitialized) {
            controller.onKeyboardTapHaptic = null
            controller.destroy()
        }
        cachedInputView = null
        if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        }
        store.clear()
        serviceScope.cancel()
    }

    private fun safeMoveLifecycleToResumed() {
        val state = lifecycleRegistry.currentState
        if (state == Lifecycle.State.DESTROYED || !state.isAtLeast(Lifecycle.State.CREATED)) return
        if (!state.isAtLeast(Lifecycle.State.STARTED)) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        }
        if (lifecycleRegistry.currentState == Lifecycle.State.STARTED) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }
    }

    private fun attachTreeOwnersToWindowDecor() {
        val decor = window?.window?.decorView ?: return
        decor.setViewTreeLifecycleOwner(this)
        decor.setViewTreeViewModelStoreOwner(this)
        decor.setViewTreeSavedStateRegistryOwner(this)
    }

    // Privacy-safe diagnostics: NEVER logs typed text, passwords, or clipboard contents.
    private fun logLifecycle(event: String, info: EditorInfo?, restarting: Boolean) {
        if (!BuildConfig.DEBUG) return
        val hasIc = currentInputConnection != null
        val inputClass = (info?.inputType ?: 0) and EditorInfo.TYPE_MASK_CLASS
        val fieldId = info?.fieldId ?: 0
        val shown = isInputViewShown
        val lcState = lifecycleRegistry.currentState.name
        Log.d(
            "MagwayIme",
            "ev=$event restarting=$restarting hasIc=$hasIc inputClass=$inputClass fieldId=$fieldId shown=$shown lc=$lcState"
        )
    }
}
