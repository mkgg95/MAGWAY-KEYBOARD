package com.magway.keyboard.keyboard

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
        val app = application as MagwayKeyboardApp

        return ComposeView(this).apply {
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
                val clipboardEntries by app.clipboardRepository.recentEntriesFlow.collectAsState(
                    initial = emptyList()
                )
                val uiState by controller.uiState.collectAsState()
                val voiceState by controller.voiceState.collectAsState(initial = VoiceState.Idle)
                val voiceCapability by controller.voiceCapability.collectAsState(initial = VoiceCapabilityInfo())

                MagwayKeyboardView(
                    theme = activeTheme,
                    uiState = uiState,
                    settings = settings,
                    clipboardEntries = clipboardEntries,
                    voiceState = voiceState,
                    voiceCapability = voiceCapability,
                    onKeyPressed = controller::onKeyPressed,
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
                    onDeleteClipboardItem = { id ->
                        serviceScope.launch { app.clipboardRepository.deleteEntry(id) }
                    },
                    onTogglePinClipboardItem = { id, pinned ->
                        serviceScope.launch { app.clipboardRepository.togglePinned(id, pinned) }
                    },
                    onClearClipboard = {
                        serviceScope.launch { app.clipboardRepository.clearAll() }
                    },
                    onEnableClipboard = {
                        serviceScope.launch { app.settingsRepository.setClipboardHistoryEnabled(true) }
                    },
                    onToggleMyanmarDigits = controller::toggleMyanmarDigits,
                    onSpaceLongPress = controller::showInputMethodPicker,
                    onStartVoice = controller::startVoiceTyping,
                    onStopVoice = controller::stopVoiceTyping,
                    onCancelVoice = controller::cancelVoiceTyping,
                    onInsertVoiceText = controller::insertVoiceText,
                    onSelectVoiceLanguage = controller::setVoiceLanguage,
                    onRequestMicPermission = { controller.openAppScreen("request_mic") },
                    onOpenThemes = { controller.openAppScreen("themes") },
                    onOpenSettings = { controller.openAppScreen("settings") },
                    onSetOneHandedMode = { mode ->
                        serviceScope.launch { app.settingsRepository.setOneHandedMode(mode) }
                    },
                    onTranslateSourceChange = controller::setTranslateSourceLang,
                    onTranslateTargetChange = controller::setTranslateTargetLang,
                    onSwapTranslateLanguages = controller::swapTranslateLanguages,
                    onTranslateInputChange = controller::setTranslateInput,
                    onPullTextForTranslate = { controller.pullTextForTranslate(autoRunIfNonEmpty = true) },
                    onRunTranslate = { controller.runTranslate() },
                    onInsertTranslatedText = { controller.insertTranslatedText(it) },
                    onGlidePreview = controller::previewGlidePath,
                    onCommitGlide = controller::commitGlidePath,
                    onAdjustHeight = { h ->
                        serviceScope.launch { app.settingsRepository.setKeyboardHeightDp(h) }
                    },
                    onSelectLedMode = { modeId ->
                        serviceScope.launch { app.settingsRepository.setLedMode(modeId) }
                    }
                )
            }
        }
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        if (::controller.isInitialized) {
            controller.onStartInput(attribute)
        }
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        attachTreeOwnersToWindowDecor()
        safeMoveLifecycleToResumed()
        if (::controller.isInitialized) {
            controller.onStartInput(info)
        }
    }

    override fun onWindowShown() {
        super.onWindowShown()
        attachTreeOwnersToWindowDecor()
        safeMoveLifecycleToResumed()
        if (::controller.isInitialized) {
            controller.refreshVoiceCapability()
        }
    }

    override fun onWindowHidden() {
        super.onWindowHidden()
        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        }
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        if (::controller.isInitialized) {
            controller.cancelVoiceTyping()
        }
        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        }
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
        if (::controller.isInitialized && (oldSelStart != newSelStart || oldSelEnd != newSelEnd)) {
            controller.onSelectionUpdated()
        }
    }

    override fun onEvaluateFullscreenMode(): Boolean {
        return false
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::controller.isInitialized) {
            controller.destroy()
        }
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
}
