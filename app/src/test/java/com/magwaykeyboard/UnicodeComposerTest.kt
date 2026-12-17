package com.magwaykeyboard

import com.magwaykeyboard.engine.BackspaceHandler
import com.magwaykeyboard.engine.UnicodeComposer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnicodeComposerTest {

    @Test
    fun visualOrderEVowelReordersWithConsonant() {
        // User taps 'ေ' first
        val step1 = UnicodeComposer.compose("", "\u1031", pendingVisualE = false)
        assertEquals(0, step1.deleteBeforeCursor)
        assertEquals("\u1031", step1.commitText)
        assertTrue(step1.pendingVisualE)

        // User taps 'က' next -> replaces 'ေ' with 'ကေ'
        val step2 = UnicodeComposer.compose("\u1031", "\u1000", pendingVisualE = true)
        assertEquals(1, step2.deleteBeforeCursor)
        assertEquals("\u1000\u1031", step2.commitText)
        assertFalse(step2.pendingVisualE)
    }

    @Test
    fun logicalOrderEVowelDoesNotCorruptNextSyllable() {
        // Text is already "ကေ", user types "မ" -> should NOT become "ကမေ"
        val step = UnicodeComposer.compose("\u1000\u1031", "\u1019", pendingVisualE = false)
        assertEquals(0, step.deleteBeforeCursor)
        assertEquals("\u1019", step.commitText)
        assertFalse(step.pendingVisualE)
    }

    @Test
    fun canonicalMedialAndVowelOrdering() {
        // Typing 'ု' before 'ိ' -> reorders to 'ိ' + 'ု' ('ကို')
        val res = UnicodeComposer.compose("\u1000\u102F", "\u102D", pendingVisualE = false)
        assertEquals(2, res.deleteBeforeCursor)
        assertEquals("\u1000\u102D\u102F", res.commitText)

        // Typing 'ွ' before 'ျ' -> reorders to 'ျ' + 'ွ' ('ကျွ')
        val medialRes = UnicodeComposer.compose("\u1000\u103D", "\u103B", pendingVisualE = false)
        assertEquals(2, medialRes.deleteBeforeCursor)
        assertEquals("\u1000\u103B\u103D", medialRes.commitText)
    }

    @Test
    fun asatBeforeDotBelowPreservedInLogicalOrder() {
        // "ကြည့်" has Asat (U+103A) BEFORE Dot Below (U+1037); trailing syllable is "ည့" -> "ည့်"
        val res = UnicodeComposer.compose("\u1000\u103C\u100A\u1037", "\u103A", pendingVisualE = false)
        assertEquals(2, res.deleteBeforeCursor)
        assertEquals("\u100A\u103A\u1037", res.commitText)
    }

    @Test
    fun backspaceRemovesViramaClusterAndEmojiSurrogatesCleanly() {
        // Stacked consonant "က္ခ" -> deleting after 'ခ' removes both Virama and 'ခ' (2 chars)
        assertEquals(2, BackspaceHandler.computeDeleteLength("\u1000\u1039\u1001"))

        // Emoji surrogate pair "😊" (2 UTF-16 code units)
        assertEquals(2, BackspaceHandler.computeDeleteLength("မင်္ဂလာ😊"))

        // Flag emoji "🇲🇲" (4 UTF-16 code units)
        assertEquals(4, BackspaceHandler.computeDeleteLength("🇲🇲"))
    }
}
