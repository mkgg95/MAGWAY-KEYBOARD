package com.magway.keyboard

import android.os.Bundle
import android.os.Handler
import android.view.KeyEvent
import android.view.inputmethod.CompletionInfo
import android.view.inputmethod.CorrectionInfo
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.ExtractedText
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputContentInfo
import androidx.test.core.app.ApplicationProvider
import com.magway.keyboard.engine.MyanmarInputNormalizer
import com.magway.keyboard.keyboard.ImsInputTarget
import com.magway.keyboard.keyboard.InputTarget
import com.magway.keyboard.keyboard.KeyModel
import com.magway.keyboard.keyboard.KeyType
import com.magway.keyboard.keyboard.KeyboardController
import com.magway.keyboard.keyboard.KeyboardLayout
import com.magway.keyboard.keyboard.KeyboardMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Comprehensive regression suite for:
 * - Input field switching (A -> B -> A -> B, 24 switches) with distinct connections
 * - Paired onStartInput / onStartInputView deduplication & restarting flag handling
 * - Out-of-order onFinishInputView(false) recovery
 * - Null InputConnection resilience & post-attach re-sync
 * - ImsInputTarget.runBatch() connection snapshotting across mid-batch switches
 * - Backspace repeat stop & zero dropped chars on cursor move/delete/retype
 * - Stale suggestion isolation across field switches
 * - Myanmar Unicode Virama/Vowel E/Kinzi ordering & zero U+25CC in key outputs
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class InputFieldSwitchingAndUnicodeTest {

    private class EditorBuffer(initial: String = "") : InputTarget {
        val text = StringBuilder(initial)
        var commitCalls = 0
        var deleteCalls = 0
        var finishComposingCalls = 0
        var activeSelection: String? = null

        override fun hasInputConnection(): Boolean = true

        override fun finishComposingText() {
            finishComposingCalls++
        }

        override fun getTextBeforeCursor(maxChars: Int): String {
            val start = (text.length - maxChars).coerceAtLeast(0)
            return text.substring(start, text.length)
        }

        override fun getTextAfterCursor(maxChars: Int): String = ""

        override fun commitText(text: String) {
            commitCalls++
            if (!activeSelection.isNullOrEmpty()) activeSelection = null
            this.text.append(text)
        }

        override fun deleteSurrounding(beforeLength: Int, afterLength: Int) {
            deleteSurrounding(beforeLength, afterLength, knownSelectionActive = null)
        }

        override fun deleteSurrounding(
            beforeLength: Int,
            afterLength: Int,
            knownSelectionActive: Boolean?
        ) {
            deleteCalls++
            val hasSel = knownSelectionActive ?: !activeSelection.isNullOrEmpty()
            if (hasSel && beforeLength > 0) {
                activeSelection = null
            } else if (beforeLength > 0 && text.isNotEmpty()) {
                val del = beforeLength.coerceAtMost(text.length)
                text.delete(text.length - del, text.length)
            }
        }

        override fun performEnterAction(): Boolean {
            text.append('\n')
            return true
        }

        override fun moveCursorLeft() = Unit
        override fun moveCursorRight() = Unit
        override fun selectAll() = Unit
        override fun copy() = Unit
        override fun cut() = Unit
        override fun paste() = Unit
        override fun getSelectedText(): String? = activeSelection
    }

    private class SwitchableInputTarget(var current: EditorBuffer? = null) : InputTarget {
        override fun hasInputConnection(): Boolean = current != null
        override fun finishComposingText() { current?.finishComposingText() }
        override fun getTextBeforeCursor(maxChars: Int): String = current?.getTextBeforeCursor(maxChars).orEmpty()
        override fun getTextAfterCursor(maxChars: Int): String = current?.getTextAfterCursor(maxChars).orEmpty()
        override fun commitText(text: String) { current?.commitText(text) }
        override fun deleteSurrounding(beforeLength: Int, afterLength: Int) {
            current?.deleteSurrounding(beforeLength, afterLength)
        }
        override fun deleteSurrounding(beforeLength: Int, afterLength: Int, knownSelectionActive: Boolean?) {
            current?.deleteSurrounding(beforeLength, afterLength, knownSelectionActive)
        }
        override fun performEnterAction(): Boolean = current?.performEnterAction() ?: false
        override fun moveCursorLeft() { current?.moveCursorLeft() }
        override fun moveCursorRight() { current?.moveCursorRight() }
        override fun selectAll() { current?.selectAll() }
        override fun copy() { current?.copy() }
        override fun cut() { current?.cut() }
        override fun paste() { current?.paste() }
        override fun getSelectedText(): String? = current?.getSelectedText()
        override fun runBatch(block: () -> Unit) {
            val snapshot = current
            if (snapshot == null) {
                block()
                return
            }
            val previous = current
            current = snapshot
            try {
                block()
            } finally {
                current = previous
            }
        }
    }

    private class RecordingInputConnection(
        val name: String,
        val onBeginBatch: (() -> Unit)? = null
    ) : InputConnection {
        val log = mutableListOf<String>()
        override fun getTextBeforeCursor(n: Int, flags: Int): CharSequence = ""
        override fun getTextAfterCursor(n: Int, flags: Int): CharSequence = ""
        override fun getSelectedText(flags: Int): CharSequence? = null
        override fun getCursorCapsMode(reqModes: Int): Int = 0
        override fun getExtractedText(request: ExtractedTextRequest?, flags: Int): ExtractedText? = null
        override fun deleteSurroundingText(beforeLength: Int, afterLength: Int): Boolean {
            log.add("delete:$beforeLength:$afterLength")
            return true
        }
        override fun deleteSurroundingTextInCodePoints(beforeLength: Int, afterLength: Int): Boolean = true
        override fun setComposingText(text: CharSequence?, newCursorPosition: Int): Boolean = true
        override fun setComposingRegion(start: Int, end: Int): Boolean = true
        override fun finishComposingText(): Boolean {
            log.add("finishComposing")
            return true
        }
        override fun commitText(text: CharSequence?, newCursorPosition: Int): Boolean {
            log.add("commit:$text")
            return true
        }
        override fun commitCompletion(text: CompletionInfo?): Boolean = true
        override fun commitCorrection(correctionInfo: CorrectionInfo?): Boolean = true
        override fun setSelection(start: Int, end: Int): Boolean = true
        override fun performEditorAction(editorAction: Int): Boolean = true
        override fun performContextMenuAction(id: Int): Boolean = true
        override fun beginBatchEdit(): Boolean {
            log.add("begin")
            onBeginBatch?.invoke()
            return true
        }
        override fun endBatchEdit(): Boolean {
            log.add("end")
            return true
        }
        override fun sendKeyEvent(event: KeyEvent?): Boolean = true
        override fun clearMetaKeyStates(states: Int): Boolean = true
        override fun reportFullscreenMode(enabled: Boolean): Boolean = true
        override fun performPrivateCommand(action: String?, data: Bundle?): Boolean = true
        override fun requestCursorUpdates(cursorUpdateMode: Int): Boolean = true
        override fun getHandler(): Handler? = null
        override fun closeConnection() = Unit
        override fun commitContent(inputContentInfo: InputContentInfo, flags: Int, opts: Bundle?): Boolean = true
    }

    private fun editorInfo(fieldId: Int, sel: Int = 0, inputType: Int = EditorInfo.TYPE_CLASS_TEXT): EditorInfo =
        EditorInfo().apply {
            packageName = "com.example.chat"
            this.fieldId = fieldId
            this.inputType = inputType
            this.initialSelStart = sel
            this.initialSelEnd = sel
        }

    private fun charKey(label: String): KeyModel = KeyModel(label, type = KeyType.CHARACTER)
    private val backspaceKey = KeyModel("Del", type = KeyType.BACKSPACE)

    private fun createController(target: InputTarget, scope: CoroutineScope): KeyboardController {
        val app = ApplicationProvider.getApplicationContext<MagwayKeyboardApp>()
        return KeyboardController(
            context = app,
            scope = scope,
            settingsRepository = app.settingsRepository,
            suggestionEngine = app.suggestionEngine,
            clipboardRepository = app.clipboardRepository,
            inputTarget = target
        )
    }

    @Test
    fun switchFieldsTwentyFourTimesWithoutBleedOrDroppedKeystrokes() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<MagwayKeyboardApp>()
        app.settingsRepository.setActiveLanguage("my")
        val target = SwitchableInputTarget()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        val controller = createController(target, scope)
        try {
            val fieldA = EditorBuffer()
            val fieldB = EditorBuffer()

            for (round in 1..12) {
                // Switch to Field A
                val infoA = editorInfo(fieldId = 101, sel = fieldA.text.length)
                target.current = fieldA
                controller.onStartInput(infoA, restarting = false, fromStartInputView = false)
                controller.onStartInput(infoA, restarting = false, fromStartInputView = true)
                delay(15L)

                val commitsBBefore = fieldB.commitCalls
                val deletesBBefore = fieldB.deleteCalls
                for (ch in "\u1019\u1000\u103D\u1031\u1038") { // မကွေး
                    controller.onKeyPressed(charKey(ch.toString()), skipViewHaptic = true)
                }
                assertEquals("Field B must not be touched while typing in A (round $round)", commitsBBefore, fieldB.commitCalls)
                assertEquals("Field B must not be deleted while typing in A (round $round)", deletesBBefore, fieldB.deleteCalls)
                assertTrue("Field A missing expected Myanmar text at round $round: ${fieldA.text}", fieldA.text.toString().endsWith("မကွေး"))
                controller.onFinishInput()

                // Switch to Field B
                val infoB = editorInfo(fieldId = 202, sel = fieldB.text.length)
                target.current = fieldB
                controller.onStartInput(infoB, restarting = false, fromStartInputView = false)
                controller.onStartInput(infoB, restarting = false, fromStartInputView = true)
                delay(15L)

                val commitsABefore = fieldA.commitCalls
                val deletesABefore = fieldA.deleteCalls
                for (ch in "hi") {
                    controller.onKeyPressed(charKey(ch.toString()), skipViewHaptic = true)
                }
                assertEquals("Field A must not be touched while typing in B (round $round)", commitsABefore, fieldA.commitCalls)
                assertEquals("Field A must not be deleted while typing in B (round $round)", deletesABefore, fieldA.deleteCalls)
                assertTrue("Field B missing expected text at round $round: ${fieldB.text}", fieldB.text.toString().endsWith("hi"))
                controller.onFinishInput()
            }

            assertEquals(12, fieldA.finishComposingCalls)
            assertEquals(12, fieldB.finishComposingCalls)
        } finally {
            controller.destroy()
            scope.cancel()
        }
    }

    @Test
    fun pairedStartInputAndStartInputViewDeduplicatesReset() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<MagwayKeyboardApp>()
        app.settingsRepository.setActiveLanguage("my")
        val field = EditorBuffer()
        val target = SwitchableInputTarget(field)
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        val controller = createController(target, scope)
        try {
            val info = editorInfo(fieldId = 777)
            val before = controller.sessionResetToken.value
            controller.onStartInput(info, restarting = false, fromStartInputView = false)
            val afterStart = controller.sessionResetToken.value
            controller.onStartInput(info, restarting = false, fromStartInputView = true)
            val afterStartView = controller.sessionResetToken.value
            controller.onStartInput(info, restarting = true, fromStartInputView = true)
            val afterRestart = controller.sessionResetToken.value

            assertEquals("sessionResetToken must bump once on onStartInput", before + 1, afterStart)
            assertEquals("paired onStartInputView must not double-reset", afterStart, afterStartView)
            assertEquals("restarting onStartInputView must preserve session", afterStart, afterRestart)
        } finally {
            controller.destroy()
            scope.cancel()
        }
    }

    @Test
    fun finishInputViewFalseAndNullConnectionRecoverCleanly() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<MagwayKeyboardApp>()
        app.settingsRepository.setActiveLanguage("my")
        val target = SwitchableInputTarget(current = null)
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        val controller = createController(target, scope)
        try {
            val fieldB = EditorBuffer("က")
            val infoB = editorInfo(fieldId = 303, sel = 1)

            // Start while IC is null -> must not crash or cache empty string
            controller.onStartInput(infoB, restarting = false, fromStartInputView = false)
            controller.onKeyPressed(charKey("ေ"), skipViewHaptic = true)
            controller.onFinishInputView(finishingInput = false)
            controller.handleBackspaceRepeat() // blocked while inactive

            // Now attach Field B's real InputConnection directly without onStartInputView
            target.current = fieldB
            controller.onStartInput(infoB, restarting = false, fromStartInputView = false)
            delay(15L)
            controller.onKeyPressed(charKey("ေ"), skipViewHaptic = true)
            assertEquals("ကေ", fieldB.text.toString())

            // Delete & retype must stay consistent
            controller.onKeyPressed(backspaceKey, skipViewHaptic = true)
            controller.onKeyPressed(charKey("ါ"), skipViewHaptic = true)
            assertEquals("ကါ", fieldB.text.toString())
        } finally {
            controller.destroy()
            scope.cancel()
        }
    }

    @Test
    fun imsInputTargetSnapshotsSingleConnectionAcrossMidBatchSwitch() {
        val icA: RecordingInputConnection
        val icB = RecordingInputConnection("B")
        var current: InputConnection? = null
        icA = RecordingInputConnection("A", onBeginBatch = { current = icB })
        current = icA

        val target = ImsInputTarget(
            inputConnectionProvider = { current },
            editorInfoProvider = { editorInfo(1) },
            defaultActionSender = { true }
        )

        target.runBatch {
            target.deleteSurrounding(1, 0, knownSelectionActive = false)
            target.commitText("က")
        }

        assertEquals(listOf("begin", "delete:1:0", "commit:က", "end"), icA.log)
        assertTrue("Field B must not receive mid-batch calls from Field A", icB.log.isEmpty())
    }

    @Test
    fun fieldSwitchClearsStaleSuggestionsAndAllowsImmediateSelectionUpdate() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<MagwayKeyboardApp>()
        app.settingsRepository.setActiveLanguage("my")
        app.settingsRepository.setSuggestionsEnabled(true)
        val fieldA = EditorBuffer()
        val fieldB = EditorBuffer("ဟဲ")
        val target = SwitchableInputTarget(fieldA)
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        val controller = createController(target, scope)
        try {
            controller.onStartInput(editorInfo(fieldId = 1), restarting = false)
            delay(20L)
            controller.onKeyPressed(charKey("မ"), skipViewHaptic = true)
            controller.onKeyPressed(charKey("င"), skipViewHaptic = true)
            controller.onKeyPressed(charKey("်"), skipViewHaptic = true)
            delay(40L)

            // Switch immediately (<180ms) to Field B (password)
            controller.onFinishInput()
            target.current = fieldB
            controller.onStartInput(
                editorInfo(
                    fieldId = 2,
                    inputType = EditorInfo.TYPE_CLASS_TEXT or EditorInfo.TYPE_TEXT_VARIATION_PASSWORD
                ),
                restarting = false
            )
            delay(30L)
            assertTrue(controller.uiState.value.suggestions.isEmpty())
            assertTrue(controller.uiState.value.isSensitiveField)
            assertFalse(controller.uiState.value.pendingVisualE)
        } finally {
            controller.destroy()
            scope.cancel()
        }
    }

    @Test
    fun myanmarViramaVowelEAndKinziComposeWithoutDottedCircles() {
        fun type(seq: String): String {
            val normalizer = MyanmarInputNormalizer()
            normalizer.seedFromEditor("")
            val out = StringBuilder()
            for (ch in seq) {
                val cmd = normalizer.processInput(ch.toString())
                if (cmd.deleteBeforeCursor > 0) {
                    val del = cmd.deleteBeforeCursor.coerceAtMost(out.length)
                    out.delete(out.length - del, out.length)
                }
                out.append(cmd.commitText)
            }
            return out.toString()
        }

        // Core vowel E / medial Ra reordering
        assertEquals("ကေ", type("ေက"))
        assertEquals("ပြေ", type("ေြပ"))
        assertEquals("ကို", type("ကို"))
        assertEquals("ကော်", type("ကော\u103A"))
        assertEquals("ပါ", type("ပာ"))
        assertEquals("ကာ", type("ကာ"))
        assertEquals("့်", type("့်"))

        // Visual-order stack with E vowel: ေ + က + ္ + ခ -> က္ခေ (NOT broken ကေ္ခ!)
        assertEquals("က္ခေ", type("\u1031\u1000\u1039\u1001"))
        assertEquals("က္ခေါ", type("\u1031\u1000\u1039\u1001\u102C"))

        // Kinzi preserved: မင်္ဂလာပါ
        assertEquals("မင်္ဂလာပါ", type("\u1019\u1004\u103A\u1039\u1002\u101C\u102C\u1015\u102C"))

        // Pali stack + vowel
        assertEquals("ဏ္ဍု", type("\u100F\u1039\u100D\u102F"))

        // Orphan Virama rejected (prevents standalone dotted circle ◌္)
        assertEquals("", type("\u1039"))
        assertEquals(" ", type(" \u1039"))
        assertEquals("ကိ", type("ကိ\u1039"))
        assertEquals("ေ", type("ေ\u1039"))
    }

    @Test
    fun keyboardLayoutNeverEmitsDottedCircleInKeyOutputs() {
        val modes = listOf(
            KeyboardMode.MYANMAR,
            KeyboardMode.MON,
            KeyboardMode.SHAN,
            KeyboardMode.ENGLISH,
            KeyboardMode.SYMBOLS_1,
            KeyboardMode.SYMBOLS_2,
            KeyboardMode.NUMBER_PAD
        )
        for (mode in modes) {
            for (shifted in listOf(false, true)) {
                val rows = KeyboardLayout.rowsFor(
                    mode = mode,
                    shifted = shifted,
                    useMyanmarDigits = false,
                    showLanguageSwitch = true
                )
                for (row in rows) {
                    for (key in row) {
                        assertFalse(
                            "Key output for mode=$mode shifted=$shifted label=${key.label} must not contain U+25CC",
                            key.output.contains('\u25CC')
                        )
                        for (alt in key.longPressOptions) {
                            assertFalse(
                                "Long-press output for mode=$mode shifted=$shifted label=${key.label} alt=$alt must not contain U+25CC",
                                alt.contains('\u25CC')
                            )
                        }
                    }
                }
            }
        }
    }
}
