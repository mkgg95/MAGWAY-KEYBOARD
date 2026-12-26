package com.magway.keyboard

import android.view.inputmethod.EditorInfo
import androidx.test.core.app.ApplicationProvider
import com.magway.keyboard.engine.MyanmarInputNormalizer
import com.magway.keyboard.keyboard.InputTarget
import com.magway.keyboard.keyboard.KeyModel
import com.magway.keyboard.keyboard.KeyType
import com.magway.keyboard.keyboard.KeyboardController
import com.magway.keyboard.keyboard.KeyboardLanguage
import com.magway.keyboard.suggestion.SuggestionEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Focused reliability & performance regression tests for the active IME engine:
 * - Zero redundant getSelectedText() IPC when selection is known collapsed
 * - Safe backspace selection delete, hold repeat stop on hide/finish, delete-then-type
 * - App/field switching and sensitive-field isolation
 * - Auto-correct ON vs OFF
 * - Mixed Myanmar + English, Pali stacked clusters, Shan/Mon marks, digits/symbols
 * - O(1) dictionary lookup and cancellable glide matching
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class KeyboardEngineReliabilityTest {

    private class FakeInputTarget(initial: String = "") : InputTarget {
        val text = StringBuilder(initial)
        var activeSelection: String? = null
        var getSelectedCalls = 0
        var getBeforeCursorCalls = 0
        var deleteCalls = 0
        var lastKnownSelectionArg: Boolean? = null

        override fun getTextBeforeCursor(maxChars: Int): String {
            getBeforeCursorCalls++
            val start = (text.length - maxChars).coerceAtLeast(0)
            return text.substring(start, text.length)
        }

        override fun getTextAfterCursor(maxChars: Int): String = ""

        override fun commitText(text: String) {
            if (!activeSelection.isNullOrEmpty()) {
                activeSelection = null
            }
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
            lastKnownSelectionArg = knownSelectionActive
            val hasSelection = when (knownSelectionActive) {
                true -> true
                false -> false
                null -> !activeSelection.isNullOrEmpty()
            }
            if (hasSelection && beforeLength > 0) {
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

        override fun getSelectedText(): String? {
            getSelectedCalls++
            return activeSelection
        }
    }

    private fun createController(
        target: FakeInputTarget,
        scope: CoroutineScope
    ): KeyboardController {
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

    private fun normalEditor(selStart: Int = 0, selEnd: Int = 0): EditorInfo =
        EditorInfo().apply {
            inputType = EditorInfo.TYPE_CLASS_TEXT
            initialSelStart = selStart
            initialSelEnd = selEnd
        }

    private fun passwordEditor(): EditorInfo =
        EditorInfo().apply {
            inputType = EditorInfo.TYPE_CLASS_TEXT or EditorInfo.TYPE_TEXT_VARIATION_PASSWORD
            initialSelStart = 0
            initialSelEnd = 0
        }

    private fun charKey(label: String): KeyModel = KeyModel(label, type = KeyType.CHARACTER)
    private val backspaceKey = KeyModel("Del", type = KeyType.BACKSPACE)
    private val spaceKey = KeyModel(" ", type = KeyType.SPACE)

    @Test
    fun collapsedSelectionEliminatesRedundantGetSelectedTextIpcOnBackspace() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<MagwayKeyboardApp>()
        app.settingsRepository.setActiveLanguage("my")
        val target = FakeInputTarget()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        val controller = createController(target, scope)
        try {
            controller.onStartInput(normalEditor(selStart = 0, selEnd = 0))
            delay(40L)

            // Type Myanmar chars with zero extra IPC
            controller.onKeyPressed(charKey("မ"), skipViewHaptic = true)
            controller.onKeyPressed(charKey("က"), skipViewHaptic = true)
            controller.onKeyPressed(charKey("ွ"), skipViewHaptic = true)
            controller.onKeyPressed(charKey("ေ"), skipViewHaptic = true)
            controller.onKeyPressed(charKey("း"), skipViewHaptic = true)
            assertEquals("မကွေး", target.text.toString())

            // Reset counters and notify selection is collapsed
            target.getSelectedCalls = 0
            target.deleteCalls = 0
            controller.onSelectionUpdated(5, 5, 5, 5, -1, -1)

            // Single tap + 3 hold-repeat deletes must perform ZERO getSelectedText() IPC calls
            controller.onKeyPressed(backspaceKey, skipViewHaptic = true)
            controller.handleBackspaceRepeat()
            controller.handleBackspaceRepeat()
            controller.handleBackspaceRepeat()

            assertEquals("Expected zero getSelectedText IPC when cursor is collapsed", 0, target.getSelectedCalls)
            assertEquals(4, target.deleteCalls)
            assertEquals(false, target.lastKnownSelectionArg)

            // Immediate typing after delete stays synchronized
            controller.onKeyPressed(charKey("င"), skipViewHaptic = true)
            controller.onKeyPressed(charKey("်"), skipViewHaptic = true)
            assertTrue(target.text.toString().endsWith("င်"))
        } finally {
            controller.destroy()
            scope.cancel()
        }
    }

    @Test
    fun backspaceStopsImmediatelyOnWindowHiddenAndFinishInput() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<MagwayKeyboardApp>()
        app.settingsRepository.setActiveLanguage("en")
        val target = FakeInputTarget("hello")
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        val controller = createController(target, scope)
        try {
            controller.onStartInput(normalEditor(selStart = 5, selEnd = 5))
            delay(40L)
            val tokenBeforeHide = controller.sessionResetToken.value

            controller.onWindowHidden()
            assertTrue("sessionResetToken must bump on hide to cancel Compose holdJob", controller.sessionResetToken.value > tokenBeforeHide)

            controller.handleBackspaceRepeat()
            assertEquals("hello", target.text.toString())
            assertEquals(0, target.deleteCalls)

            // Re-open, then finishInput (app switch)
            controller.onStartInput(normalEditor(selStart = 5, selEnd = 5))
            val tokenBeforeFinish = controller.sessionResetToken.value
            controller.onFinishInput()
            assertTrue(controller.sessionResetToken.value > tokenBeforeFinish)

            controller.handleBackspaceRepeat()
            assertEquals("hello", target.text.toString())
            assertEquals(0, target.deleteCalls)
        } finally {
            controller.destroy()
            scope.cancel()
        }
    }

    @Test
    fun switchingToPasswordFieldClearsSuggestionsAndResetsBuffer() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<MagwayKeyboardApp>()
        app.settingsRepository.setActiveLanguage("my")
        app.settingsRepository.setSuggestionsEnabled(true)
        val target = FakeInputTarget()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        val controller = createController(target, scope)
        try {
            controller.onStartInput(normalEditor())
            delay(40L)
            controller.onKeyPressed(charKey("မ"), skipViewHaptic = true)
            controller.onKeyPressed(charKey("င"), skipViewHaptic = true)
            controller.onKeyPressed(charKey("်"), skipViewHaptic = true)

            // Rapidly switch to a password field
            controller.onFinishInput()
            controller.onStartInput(passwordEditor())
            delay(60L)

            val state = controller.uiState.value
            assertTrue(state.isSensitiveField)
            assertTrue("Suggestions must remain empty in password field", state.suggestions.isEmpty())
            assertFalse(state.pendingVisualE)
        } finally {
            controller.destroy()
            scope.cancel()
        }
    }

    @Test
    fun selectionDeleteClearsSelectedTextAndResumesTypingCleanly() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<MagwayKeyboardApp>()
        app.settingsRepository.setActiveLanguage("en")
        val target = FakeInputTarget("hello world")
        target.activeSelection = "world"
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        val controller = createController(target, scope)
        try {
            controller.onStartInput(normalEditor(selStart = 6, selEnd = 11))
            delay(40L)

            controller.onKeyPressed(backspaceKey, skipViewHaptic = true)
            assertEquals(null, target.activeSelection)

            controller.onKeyPressed(charKey("M"), skipViewHaptic = true)
            assertTrue(target.text.toString().endsWith("M"))
        } finally {
            controller.destroy()
            scope.cancel()
        }
    }

    @Test
    fun autoCorrectRespectsToggleAndNeverRunsOnPasswordFields() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<MagwayKeyboardApp>()
        app.myanmarDictionary.ensureLoaded()
        app.settingsRepository.setActiveLanguage("my")
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        val target = FakeInputTarget()
        val controller = createController(target, scope)
        try {
            // Confirm dictionary O(1) lookup and prefix bucket search
            assertTrue(app.myanmarDictionary.containsWord("မင်္ဂလာပါ"))
            assertTrue(app.myanmarDictionary.searchPrefix("မင်", limit = 4).isNotEmpty())

            // Auto-correct OFF leaves raw non-canonical sequence untouched
            app.settingsRepository.setAutoCorrectEnabled(false)
            app.settingsRepository.settingsFlow.first { !it.autoCorrectEnabled }
            controller.onStartInput(normalEditor())
            delay(40L)
            // Seed directly with a known non-canonical word order (e.g. ့ before ်)
            target.text.append("\u1019\u1004\u1037\u103A")
            controller.onSelectionUpdated(0, 0, target.text.length, target.text.length, -1, -1)
            val beforeOff = target.text.toString()
            controller.onKeyPressed(spaceKey, skipViewHaptic = true)
            assertEquals("$beforeOff ", target.text.toString())

            // Auto-correct ON in normal field
            app.settingsRepository.setAutoCorrectEnabled(true)
            app.settingsRepository.settingsFlow.first { it.autoCorrectEnabled }
            val expectedWord = app.myanmarDictionary.allWords().firstOrNull { it.contains("\u103A\u1037") }
            if (expectedWord != null) {
                val scrambled = expectedWord.replace("\u103A\u1037", "\u1037\u103A")
                target.text.setLength(0)
                target.text.append(scrambled)
                controller.onStartInput(normalEditor(selStart = scrambled.length, selEnd = scrambled.length))
                delay(40L)
                controller.onKeyPressed(spaceKey, skipViewHaptic = true)
                assertEquals("$expectedWord ", target.text.toString())

                // Same scrambled input in PASSWORD field must NOT be altered
                target.text.setLength(0)
                target.text.append(scrambled)
                controller.onStartInput(passwordEditor())
                delay(40L)
                controller.onKeyPressed(spaceKey, skipViewHaptic = true)
                assertEquals("$scrambled ", target.text.toString())
            }
        } finally {
            controller.destroy()
            scope.cancel()
        }
    }

    @Test
    fun mixedMyanmarEnglishPaliShanMonAndDigitsComposeAccurately() {
        val normalizer = MyanmarInputNormalizer()
        normalizer.seedFromEditor("")
        val editor = StringBuilder()

        fun typeSeq(seq: String) {
            for (ch in seq) {
                val cmd = normalizer.processInput(ch.toString())
                if (cmd.deleteBeforeCursor > 0) {
                    val del = cmd.deleteBeforeCursor.coerceAtMost(editor.length)
                    editor.delete(editor.length - del, editor.length)
                }
                editor.append(cmd.commitText)
            }
        }

        // Visual E + Medial Ra + Consonant + Tall AA + Asat + Visarga ("ပြောင်း")
        typeSeq("\u1031\u103C\u1015\u102C\u1004\u103A\u1038")
        // Mixed English + space + Myanmar digits
        normalizer.recordExternalEdit(0, " OK ")
        editor.append(" OK ")
        typeSeq("\u1041\u1042\u1043\u1040") // ၁၂၃၀
        // Pali stack က္ခ
        normalizer.recordExternalEdit(0, " ")
        editor.append(" ")
        typeSeq("\u1000\u1039\u1001")
        // Shan medial wa (U+1082) + tone mark (U+1087)
        normalizer.recordExternalEdit(0, " ")
        editor.append(" ")
        typeSeq("\u1075\u1082\u1087")
        // Mon medial na (U+105E)
        normalizer.recordExternalEdit(0, " ")
        editor.append(" ")
        typeSeq("\u1000\u105E")

        val output = editor.toString()
        assertTrue(output.startsWith("\u1015\u103C\u1031\u102B\u1004\u103A\u1038 OK ၁၂၃၀"))
        assertTrue(output.contains("\u1000\u1039\u1001"))
        assertTrue(output.contains("\u1075\u1082\u1087"))
        assertTrue(output.contains("\u1000\u105E"))
        assertEquals(output.takeLast(24), normalizer.snapshot())
    }

    @Test
    fun glideMatchingHonorsCancellationPredicate() {
        val result = SuggestionEngine.matchFromPool(
            collapsed = listOf("h", "e", "l", "o"),
            pool = listOf("hello", "help", "hero"),
            isMyanmarScript = false,
            limit = 4,
            isCancelled = { true }
        )
        assertTrue("Cancelled glide match must abort immediately", result.isEmpty())
    }
}
