package com.magway.keyboard

import com.magway.keyboard.engine.PinyinComposer
import com.magway.keyboard.keyboard.EmojiData
import com.magway.keyboard.keyboard.KeyboardLanguage
import com.magway.keyboard.keyboard.KeyboardLayout
import com.magway.keyboard.keyboard.KeyboardMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PinyinAndEngineTest {

    @Test
    fun pinyinComposerExtractsTrailingLettersAndFindsExactAndPrefixCandidates() {
        assertEquals("ni", PinyinComposer.extractTrailingPinyin("你好ni"))
        assertEquals("hao", PinyinComposer.extractTrailingPinyin("你Hao"))
        assertEquals("", PinyinComposer.extractTrailingPinyin("你好 "))

        val niCandidates = PinyinComposer.candidates("ni")
        assertTrue(niCandidates.contains("你"))

        val haoCandidates = PinyinComposer.candidates("hao")
        assertTrue(haoCandidates.contains("好"))

        val zhongCandidates = PinyinComposer.candidates("zhong")
        assertTrue(zhongCandidates.contains("中"))

        val prefix = PinyinComposer.candidates("zh")
        assertTrue(prefix.isNotEmpty())
    }

    @Test
    fun emojiDataAppliesSkinToneAndSuggestsKeywords() {
        val lightThumb = EmojiData.applySkinTone("👍", "\uD83C\uDFFB")
        assertEquals("👍\uD83C\uDFFB", lightThumb)

        // Heart does not support skin tone modifiers
        assertEquals("❤️", EmojiData.applySkinTone("❤️", "\uD83C\uDFFB"))

        val loveSuggestions = EmojiData.suggestForText("love")
        assertTrue(loveSuggestions.isNotEmpty())
    }

    @Test
    fun keyboardLayoutSupports17LanguagesAndOptionalNumberRow() {
        assertEquals(17, KeyboardLanguage.entries.size)
        assertTrue(KeyboardLanguage.entries.any { it == KeyboardLanguage.CHINESE_PINYIN })

        val mmUnshifted = KeyboardLayout.rowsFor(
            mode = KeyboardMode.MYANMAR,
            shifted = false,
            numberRowEnabled = false
        )
        assertEquals(4, mmUnshifted.size)
        assertEquals(
            listOf("ဆ", "တ", "န", "မ", "အ", "ပ", "က", "င", "သ", "စ", "ဟ"),
            mmUnshifted.first().map { it.label }
        )

        val withLatinNumRow = KeyboardLayout.rowsFor(
            mode = KeyboardMode.ENGLISH,
            shifted = false,
            numberRowEnabled = true
        )
        assertEquals(5, withLatinNumRow.size)
        assertEquals(listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"), withLatinNumRow.first().map { it.label })

        val mmShifted = KeyboardLayout.rowsFor(
            mode = KeyboardMode.MYANMAR,
            shifted = true,
            useMyanmarDigits = true,
            numberRowEnabled = true
        )
        assertEquals(5, mmShifted.size)
        assertEquals(listOf("၁", "၂", "၃", "၄", "၅", "၆", "၇", "၈", "၉", "၀"), mmShifted.first().map { it.label })

        val pinyinRows = KeyboardLayout.rowsFor(
            mode = KeyboardMode.CHINESE_PINYIN,
            shifted = false,
            numberRowEnabled = false
        )
        assertEquals(4, pinyinRows.size)
    }
}
