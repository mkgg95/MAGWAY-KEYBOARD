package com.magway.keyboard

import com.magway.keyboard.engine.HangulComposer
import com.magway.keyboard.engine.RomajiKanaComposer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HangulRomajiTest {

    private fun applyHangul(sequence: CharArray): String {
        val sb = StringBuilder()
        for (jamo in sequence) {
            val res = HangulComposer.compose(sb.toString(), jamo)
            if (res.deleteBeforeCursor > 0 && sb.length >= res.deleteBeforeCursor) {
                sb.delete(sb.length - res.deleteBeforeCursor, sb.length)
            }
            sb.append(res.commitText)
        }
        return sb.toString()
    }

    private fun backspaceHangul(current: String): String {
        val res = HangulComposer.backspace(current) ?: return current.dropLast(1)
        return current.dropLast(res.deleteBeforeCursor) + res.commitText
    }

    @Test
    fun hangulComposesSyllablesAndSplitsFinalConsonant() {
        // ㅎ + ㅏ + ㄴ + ㄱ + ㅡ + ㄹ -> 한글
        assertEquals("한글", applyHangul(charArrayOf('ㅎ', 'ㅏ', 'ㄴ', 'ㄱ', 'ㅡ', 'ㄹ')))

        // ㅎ + ㅏ + ㄴ + ㅏ -> 하나 (final ㄴ splits to become initial of 나)
        assertEquals("하나", applyHangul(charArrayOf('ㅎ', 'ㅏ', 'ㄴ', 'ㅏ')))

        // ㄱ + ㅏ + ㅂ + ㅅ -> 값 (compound final ㅄ)
        assertEquals("값", applyHangul(charArrayOf('ㄱ', 'ㅏ', 'ㅂ', 'ㅅ')))

        // 값 + ㅏ -> 갑사 (compound final ㅄ splits into ㅂ final + ㅅ initial)
        assertEquals("갑사", applyHangul(charArrayOf('ㄱ', 'ㅏ', 'ㅂ', 'ㅅ', 'ㅏ')))
    }

    @Test
    fun hangulBackspaceDecomposesJamoStepByStep() {
        var text = "값"
        text = backspaceHangul(text)
        assertEquals("갑", text)
        text = backspaceHangul(text)
        assertEquals("가", text)
        text = backspaceHangul(text)
        assertEquals("ㄱ", text)
        assertNull(HangulComposer.backspace(text))
    }

    private fun applyRomaji(romaji: String, katakana: Boolean = false): String {
        val sb = StringBuilder()
        for (ch in romaji) {
            val res = RomajiKanaComposer.compose(sb.toString(), ch.toString(), katakana)
            if (res.deleteBeforeCursor > 0 && sb.length >= res.deleteBeforeCursor) {
                sb.delete(sb.length - res.deleteBeforeCursor, sb.length)
            }
            sb.append(res.commitText)
        }
        return sb.toString()
    }

    @Test
    fun romajiConvertsToHiraganaAndKatakana() {
        assertEquals("こんにちは", applyRomaji("konnnichiha", katakana = false))
        assertEquals("わたし", applyRomaji("watashi", katakana = false))
        assertEquals("ありがとう", applyRomaji("arigatou", katakana = false))
        assertEquals("きって", applyRomaji("kitte", katakana = false))
        assertEquals("カタカナ", applyRomaji("katakana", katakana = true))
        assertEquals("トーキョー", applyRomaji("to-kyo-", katakana = true))
    }
}
