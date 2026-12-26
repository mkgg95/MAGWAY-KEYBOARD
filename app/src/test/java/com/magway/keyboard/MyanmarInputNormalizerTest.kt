package com.magway.keyboard

import com.magway.keyboard.engine.MyanmarInputNormalizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for [MyanmarInputNormalizer] covering UTN #11 ordering,
 * visual prefix reordering (ေ, ြ), Smart Tall AA (ါ vs ာ),
 * diacritic auto-fixing, deduplication, Virama vs Asat separation,
 * Zero vs Wa / Four vs LaGaung code-point integrity, zero-IPC buffer tracking,
 * and clean Myanmar Backspace handling without orphan Virama (◌).
 */
class MyanmarInputNormalizerTest {

    private fun typeBuffered(vararg keys: String): String {
        val normalizer = MyanmarInputNormalizer()
        normalizer.seedFromEditor("")
        val editor = StringBuilder()
        for (key in keys) {
            val cmd = normalizer.processInput(key)
            if (cmd.deleteBeforeCursor > 0) {
                val del = cmd.deleteBeforeCursor.coerceAtMost(editor.length)
                editor.delete(editor.length - del, editor.length)
            }
            editor.append(cmd.commitText)
            assertEquals(
                "Internal buffer must match simulated editor without calling getTextBeforeCursor()",
                editor.toString(),
                normalizer.snapshot()
            )
        }
        return editor.toString()
    }

    @Test
    fun visualEVowelReordersAfterConsonantAndMedials() {
        assertEquals("\u1000\u1031", typeBuffered("\u1031", "\u1000")) // ေ + က -> ကေ
        assertEquals("\u1000\u103C\u1031", typeBuffered("\u1031", "\u1000", "\u103C")) // ေ + က + ြ -> ကြေ
        assertEquals("\u1015\u103C\u1031", typeBuffered("\u1031", "\u103C", "\u1015")) // ေ + ြ + ပ -> ပြေ
    }

    @Test
    fun visualMedialRaReordersAfterConsonant() {
        assertEquals("\u1015\u103C", typeBuffered("\u103C", "\u1015")) // ြ + ပ -> ပြ
        // After a completed syllable ending in AA, visual ြ starts next syllable
        assertEquals(
            "\u1000\u102C\u1015\u103C",
            typeBuffered("\u1000", "\u102C", "\u103C", "\u1015")
        ) // က + ာ + ြ + ပ -> ကာပြ
    }

    @Test
    fun smartTallAaAppliesToRequiredConsonantsIncludingMedials() {
        val required = listOf("\u1001", "\u1002", "\u1004", "\u1012", "\u1015", "\u101D") // ခ ဂ င ဒ ပ ဝ
        for (c in required) {
            val out = typeBuffered(c, "\u102C") // typed Round AA ာ
            assertEquals("Expected Tall AA after $c", "$c\u102B", out)
        }
        // With medials in between: ခွါ, ဂျါ
        assertEquals("\u1001\u103D\u102B", typeBuffered("\u1001", "\u103D", "\u102C"))
        assertEquals("\u1002\u103B\u102B", typeBuffered("\u1002", "\u103B", "\u102C"))
        // With visual E before consonant: ေ + ခ + ာ -> ခေါ (ခ + ေ + ါ)
        assertEquals("\u1001\u1031\u102B", typeBuffered("\u1031", "\u1001", "\u102C"))

        // Non-Tall-AA consonant keeps Round AA ာ
        assertEquals("\u1000\u102C", typeBuffered("\u1000", "\u102C")) // ကာ
        assertEquals("\u101C\u102C", typeBuffered("\u101C", "\u102C")) // လာ
    }

    @Test
    fun outOfOrderDiacriticsAreAutoFixed() {
        // ့ (U+1037) before ် (U+103A) -> ် + ့
        assertEquals("\u100A\u103A\u1037", typeBuffered("\u100A", "\u1037", "\u103A"))
        // း (U+1038) before vowels ု/ူ/ိ/ီ -> vowel + း
        assertEquals("\u1000\u102F\u1038", typeBuffered("\u1000", "\u1038", "\u102F")) // က + း + ု -> ကုး
        assertEquals("\u1000\u1030\u1038", typeBuffered("\u1000", "\u1038", "\u1030")) // က + း + ူ -> ကူး
        assertEquals("\u1000\u102D\u1038", typeBuffered("\u1000", "\u1038", "\u102D")) // က + း + ိ -> ကိး
        assertEquals("\u1000\u102E\u1038", typeBuffered("\u1000", "\u1038", "\u102E")) // က + း + ီ -> ကီး
    }

    @Test
    fun duplicateConsecutiveMarksArePrevented() {
        assertEquals("\u1000\u103A", typeBuffered("\u1000", "\u103A", "\u103A"))
        assertEquals("\u1000\u1037", typeBuffered("\u1000", "\u1037", "\u1037"))
        assertEquals("\u1000\u1038", typeBuffered("\u1000", "\u1038", "\u1038"))
        assertEquals("\u1031", typeBuffered("\u1031", "\u1031"))
    }

    @Test
    fun viramaAndAsatRemainStrictlyDistinct() {
        assertEquals("\u1000\u1039\u1001", typeBuffered("\u1000", "\u1039", "\u1001")) // က္ခ
        assertEquals("\u1000\u103A\u1001", typeBuffered("\u1000", "\u103A", "\u1001")) // က်ခ
        // Duplicate virama ignored
        assertEquals("\u1000\u1039", typeBuffered("\u1000", "\u1039", "\u1039"))
    }

    @Test
    fun zeroVsWaAndFourVsLaGaungAreStrictlyDistinguished() {
        assertTrue(MyanmarInputNormalizer.isZeroDigit('\u1040'))
        assertFalse(MyanmarInputNormalizer.isWaConsonant('\u1040'))
        assertTrue(MyanmarInputNormalizer.isWaConsonant('\u101D'))
        assertFalse(MyanmarInputNormalizer.isZeroDigit('\u101D'))

        assertTrue(MyanmarInputNormalizer.isFourDigit('\u1044'))
        assertFalse(MyanmarInputNormalizer.isLaGaung('\u1044'))
        assertTrue(MyanmarInputNormalizer.isLaGaung('\u104E'))
        assertFalse(MyanmarInputNormalizer.isFourDigit('\u104E'))

        // Typing digit zero followed by Round AA must NOT trigger Tall AA!
        assertEquals("\u1040\u102C", typeBuffered("\u1040", "\u102C"))
        // Typing consonant Wa followed by Round AA MUST trigger Tall AA (ဝါ)!
        assertEquals("\u101D\u102B", typeBuffered("\u101D", "\u102C"))
    }

    @Test
    fun cleanBackspaceRemovesStackedClusterAndOrphanVirama() {
        val normalizer = MyanmarInputNormalizer()
        normalizer.seedFromEditor("\u1000\u1039\u1001") // က္ခ
        val del1 = normalizer.computeBackspaceDeleteLength()
        assertEquals(2, del1) // deletes ္ခ together so no orphan Virama remains
        normalizer.recordBackspace(del1)
        assertEquals("\u1000", normalizer.snapshot())

        // If editor already had an orphan virama after a base (edge case), deleting next char cleans it up
        normalizer.seedFromEditor("\u1000\u1039\u103A")
        val del2 = normalizer.computeBackspaceDeleteLength()
        assertEquals(2, del2)
        normalizer.recordBackspace(del2)
        assertEquals("\u1000", normalizer.snapshot())
    }

    @Test
    fun resetClearsPendingVisualStateOnManualCursorMove() {
        val normalizer = MyanmarInputNormalizer()
        normalizer.seedFromEditor("")
        normalizer.processInput("\u1031")
        assertTrue(normalizer.pendingVisualE)
        normalizer.reset()
        assertFalse(normalizer.pendingVisualE)
        assertFalse(normalizer.pendingVisualRa)
        assertFalse(normalizer.isSynced)
        assertEquals("", normalizer.snapshot())
    }

    @Test
    fun fastConsecutiveTypingMatchesMinimalDiffsAndCorrectOrder() {
        // "ပြောင်း" = ေ + ြ + ပ + ာ + င + ် + း -> ပ + ြ + ေ + ါ + င + ် + း
        val result = typeBuffered("\u1031", "\u103C", "\u1015", "\u102C", "\u1004", "\u103A", "\u1038")
        assertEquals("\u1015\u103C\u1031\u102B\u1004\u103A\u1038", result)
    }
}
