package com.magway.keyboard.keyboard

import android.inputmethodservice.InputMethodService
import android.os.SystemClock
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import com.magway.keyboard.engine.MyanmarInputNormalizer

/**
 * Reference, production-ready `InputMethodService` base implementation demonstrating:
 * 1. Atomic `beginBatchEdit()` / `endBatchEdit()` inside `try-finally` for every multi-step edit.
 * 2. Real-time [MyanmarInputNormalizer] internal syllable buffer so fast typing in Messenger,
 *    Facebook, and Telegram never waits on stale `getTextBeforeCursor()` IPC responses.
 * 3. Safe `currentInputConnection` null checks on every key event.
 * 4. Proper `onUpdateSelection()` buffer reset on manual cursor jumps while ignoring self-edits.
 * 5. Caching the inflated [KeyboardTouchView] across `onStartInputView()` calls to eliminate
 *    memory spikes and flickering on keyboard open.
 *
 * Note: The app's active manifest-registered service (`MagwayInputMethodService`) uses the exact
 * same [MyanmarInputNormalizer] + batch-edit + cached-view architecture with the full Compose UI.
 * To hook this standalone class into a classic XML/View IME, register `.keyboard.MyanmarImeService`
 * in `AndroidManifest.xml` with `BIND_INPUT_METHOD` permission and populate `cachedKeyboardView`.
 */
open class MyanmarImeService : InputMethodService() {

    protected val normalizer = MyanmarInputNormalizer()

    // Cached input view instance reused across onStartInputView() calls (zero re-inflation flicker)
    private var cachedKeyboardView: KeyboardTouchView? = null

    // Tracks our own recent commit timestamps so async onUpdateSelection() echoes don't wipe pending 'ေ'/'ြ'
    @Volatile
    private var lastSelfEditUptimeMs: Long = 0L

    override fun onCreateInputView(): View {
        return cachedKeyboardView ?: createAndWireKeyboardView().also { view ->
            cachedKeyboardView = view
        }
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        // Always reset the internal syllable buffer when switching text fields
        normalizer.reset()
        seedBufferSafely()
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        if (cachedKeyboardView == null) {
            cachedKeyboardView = createAndWireKeyboardView()
        }
        if (!restarting) {
            normalizer.reset()
            seedBufferSafely()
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
        // Ignore asynchronous selection callbacks fired immediately by our own commit/delete calls
        val elapsed = SystemClock.uptimeMillis() - lastSelfEditUptimeMs
        if (elapsed in 0..180L) return

        // User moved the cursor manually or switched position inside the text field
        if (oldSelStart != newSelStart || oldSelEnd != newSelEnd) {
            normalizer.reset()
            seedBufferSafely()
        }
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    /**
     * Commits a Myanmar character or preset token using the internal syllable buffer + atomic BatchEdit.
     */
    protected fun handleCharacterInput(rawOutput: String) {
        val ic = currentInputConnection ?: return
        if (rawOutput.isEmpty()) return

        if (!normalizer.isSynced) {
            seedBufferSafely(ic)
        }

        val edit = normalizer.processInput(rawOutput)
        runBatchEdit(ic) {
            if (edit.deleteBeforeCursor > 0) {
                ic.deleteSurroundingText(edit.deleteBeforeCursor, 0)
            }
            if (edit.commitText.isNotEmpty()) {
                ic.commitText(edit.commitText, 1)
            }
        }
    }

    /**
     * Clean Myanmar Backspace that prefers the internal buffer and removes stacked Virama clusters
     * + orphan marks together without leaving broken dotted circles (◌).
     */
    protected fun handleBackspace() {
        val ic = currentInputConnection ?: return
        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            runBatchEdit(ic) {
                ic.commitText("", 1)
            }
            normalizer.reset()
            seedBufferSafely(ic)
            return
        }

        val fallbackBefore = if (!normalizer.isSynced || normalizer.snapshot().isEmpty()) {
            ic.getTextBeforeCursor(16, 0)?.toString().orEmpty()
        } else {
            null
        }
        val deleteLen = normalizer.computeBackspaceDeleteLength(fallbackBefore)
        if (deleteLen <= 0) return

        runBatchEdit(ic) {
            ic.deleteSurroundingText(deleteLen, 0)
        }
        normalizer.recordBackspace(deleteLen)
    }

    protected fun handleActionKey(type: KeyType) {
        val ic = currentInputConnection ?: return
        when (type) {
            KeyType.SPACE -> {
                runBatchEdit(ic) { ic.commitText(" ", 1) }
                normalizer.recordExternalEdit(0, " ")
            }
            KeyType.ENTER -> {
                if (!sendDefaultEditorAction(true)) {
                    runBatchEdit(ic) { ic.commitText("\n", 1) }
                }
                normalizer.reset()
            }
            KeyType.BACKSPACE -> handleBackspace()
            else -> Unit
        }
    }

    /**
     * Executes multi-step InputConnection edits atomically inside `beginBatchEdit`/`endBatchEdit`
     * with `try-finally` so apps like Messenger and Facebook never render half-updated syllables.
     */
    private inline fun runBatchEdit(ic: InputConnection, block: () -> Unit) {
        lastSelfEditUptimeMs = SystemClock.uptimeMillis()
        ic.beginBatchEdit()
        try {
            block()
        } finally {
            ic.endBatchEdit()
        }
    }

    private fun seedBufferSafely(ic: InputConnection? = currentInputConnection) {
        val before = ic?.getTextBeforeCursor(16, 0)?.toString().orEmpty()
        normalizer.seedFromEditor(before)
    }

    private fun createAndWireKeyboardView(): KeyboardTouchView {
        return KeyboardTouchView(this).apply {
            onKeyCommit = { key -> handleCharacterInput(key.output) }
            onAltCommit = { alt -> handleCharacterInput(alt) }
            onBackspace = { handleBackspace() }
            onActionKey = { type -> handleActionKey(type) }
            onCursorMove = { steps ->
                val ic = currentInputConnection
                if (ic != null && steps != 0) {
                    normalizer.reset()
                    if (steps > 0) {
                        repeat(steps) { com.magway.keyboard.engine.CursorController.moveRight(ic) }
                    } else {
                        repeat(-steps) { com.magway.keyboard.engine.CursorController.moveLeft(ic) }
                    }
                    seedBufferSafely(ic)
                }
            }
        }
    }
}
