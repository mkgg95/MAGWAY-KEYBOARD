package com.magway.keyboard

import com.magway.keyboard.engine.BackspaceHandler
import com.magway.keyboard.engine.UnicodeComposer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnicodeComposerTest {

    private fun typeMyanmarSequence(keys: List<String>): String {
        val sb = StringBuilder()
        var pendingE = false
        for (key in keys) {
            val res = UnicodeComposer.compose(sb.toString(), key, pendingVisualE = pendingE)
            if (res.deleteBeforeCursor > 0 && sb.length >= res.deleteBeforeCursor) {
                sb.delete(sb.length - res.deleteBeforeCursor, sb.length)
            }
            sb.append(res.commitText)
            pendingE = res.pendingVisualE
        }
        return sb.toString()
    }

    @Test
    fun visualOrderEVowelReordersWithConsonant() {
        val step1 = UnicodeComposer.compose("", "\u1031", pendingVisualE = false)
        assertEquals(0, step1.deleteBeforeCursor)
        assertEquals("\u1031", step1.commitText)
        assertTrue(step1.pendingVisualE)

        val step2 = UnicodeComposer.compose("\u1031", "\u1000", pendingVisualE = true)
        assertEquals(1, step2.deleteBeforeCursor)
        assertEquals("\u1000\u1031", step2.commitText)
        assertFalse(step2.pendingVisualE)
    }

    @Test
    fun visualOrderEWithMedialsProducesCanonicalUnicode() {
        // User types 'ေ' + 'က' + 'ြ' -> "ကြေ" (\u1000\u103C\u1031)
        val result = typeMyanmarSequence(listOf("\u1031", "\u1000", "\u103C"))
        assertEquals("\u1000\u103C\u1031", result)
    }

    @Test
    fun logicalOrderEVowelDoesNotCorruptNextSyllable() {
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
        // "ကြည့်" has Asat (U+103A) BEFORE Dot Below (U+1037)
        val res = UnicodeComposer.compose("\u1000\u103C\u100A\u1037", "\u103A", pendingVisualE = false)
        assertEquals(2, res.deleteBeforeCursor)
        assertEquals("\u100A\u103A\u1037", res.commitText)
    }

    @Test
    fun stackedViramaAndKinziNormalizeCorrectly() {
        // "မင်္ဂလာ" -> မ + င + ် + ္ + ဂ + လ + ာ
        val mingalaba = typeMyanmarSequence(
            listOf("\u1019", "\u1004", "\u103A", "\u1039", "\u1002", "\u101C", "\u102C")
        )
        assertEquals("မင်္ဂလာ", mingalaba)

        // "က္ခ" stacked Pali consonant
        val stacked = typeMyanmarSequence(listOf("\u1000", "\u1039", "\u1001"))
        assertEquals("\u1000\u1039\u1001", stacked)
    }

    @Test
    fun backspaceRemovesViramaClusterAndEmojiSurrogatesCleanly() {
        assertEquals(2, BackspaceHandler.computeDeleteLength("\u1000\u1039\u1001"))
        assertEquals(2, BackspaceHandler.computeDeleteLength("မင်္ဂလာ😊"))
        assertEquals(4, BackspaceHandler.computeDeleteLength("🇲🇲"))
    }

    @Test
    fun paliAndRaConsonantsComposeProperly() {
        // ရေ (visual-order ေ + ရ -> ရေ)
        val ye = typeMyanmarSequence(listOf("\u1031", "\u101B"))
        assertEquals("ရေ", ye)

        // Pali base character ၐ (U+1050) accepts dependent vowel ိ (U+102D)
        assertTrue(UnicodeComposer.isBaseConsonantOrIndependent('\u1050'))
        assertTrue(UnicodeComposer.isBaseConsonantOrIndependent('\u1055'))
        val pali = typeMyanmarSequence(listOf("\u1050", "\u102D"))
        assertEquals("\u1050\u102D", pali)
    }

    @Test
    fun danglingLeadingEStillReordersWhenPendingFlagCleared() {
        // Simulates Android firing onUpdateSelection after committing 'ေ' and clearing pendingVisualE
        val step = UnicodeComposer.compose("\u1031", "\u1014", pendingVisualE = false)
        assertEquals(1, step.deleteBeforeCursor)
        assertEquals("\u1014\u1031", step.commitText) // "နေ"
        assertFalse(step.pendingVisualE)

        // After whitespace: "မင်္ဂလာ ေ" + "န" -> "မင်္ဂလာ နေ"
        val afterSpace = UnicodeComposer.compose("မင်္ဂလာ \u1031", "\u1014", pendingVisualE = false)
        assertEquals(1, afterSpace.deleteBeforeCursor)
        assertEquals("နေ", afterSpace.commitText)

        // Immediately after a completed syllable with 'ေ': "နေေ" + "က" -> "နေကေ"
        val afterSyllable = UnicodeComposer.compose("နေ\u1031", "\u1000", pendingVisualE = false)
        assertEquals(1, afterSyllable.deleteBeforeCursor)
        assertEquals("ကေ", afterSyllable.commitText)
    }

    @Test
    fun complexWordsWithLeadingEComposeCleanly() {
        // "နောက်" = ေ + န + ာ + က + ်
        val nout = typeMyanmarSequence(listOf("\u1031", "\u1014", "\u102C", "\u1000", "\u103A"))
        assertEquals("နောက်", nout)

        // "ကောင်း" = ေ + က + ာ + င + ် + း
        val kaung = typeMyanmarSequence(listOf("\u1031", "\u1000", "\u102C", "\u1004", "\u103A", "\u1038"))
        assertEquals("ကောင်း", kaung)

        // "ပြေ" = ေ + ပ + ြ
        val pyay = typeMyanmarSequence(listOf("\u1031", "\u1015", "\u103C"))
        assertEquals("ပြေ", pyay)
    }
}
