package com.magway.keyboard

import com.magway.keyboard.engine.TranslatorService
import com.magway.keyboard.keyboard.KeyboardLayout
import com.magway.keyboard.keyboard.KeyboardMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TranslatorAndLayoutTest {

    @Test
    fun translatorParsesGtxAndMyMemoryResponses() {
        val gtx = """[[["မင်္ဂလာပါ","Hello",null,null,10]],null,"en"]"""
        assertEquals("မင်္ဂလာပါ", TranslatorService.parseGtxResponse(gtx))

        val multiSeg = """[[["Hello ","မင်္ဂလာ",null,null],["friend","သူငယ်ချင်း",null,null]]]"""
        assertEquals("Hello friend", TranslatorService.parseGtxResponse(multiSeg))

        val myMemory = """{"responseData":{"translatedText":"ကျေးဇူးတင်ပါတယ်"},"responseStatus":200}"""
        assertEquals("ကျေးဇူးတင်ပါတယ်", TranslatorService.parseMyMemoryResponse(myMemory))
    }

    @Test
    fun translatorOfflinePhraseLookupWorksBothDirections() {
        assertEquals("မင်္ဂလာပါ", TranslatorService.lookupOfflinePhrase("hello", "my"))
        assertEquals("Thank you", TranslatorService.lookupOfflinePhrase("ကျေးဇူးတင်ပါတယ်", "en"))
        assertNotNull(TranslatorService.findLanguage("my"))
        assertTrue(TranslatorService.supportedLanguages.size >= 15)
    }

    @Test
    fun myanmarNumberRowIsAddedWhenEnabled() {
        val withoutRow = KeyboardLayout.rowsFor(
            mode = KeyboardMode.MYANMAR,
            shifted = false,
            numberRowEnabled = false
        )
        val withArabicDigits = KeyboardLayout.rowsFor(
            mode = KeyboardMode.MYANMAR,
            shifted = false,
            useMyanmarDigits = false,
            numberRowEnabled = true
        )
        val withMyanmarDigits = KeyboardLayout.rowsFor(
            mode = KeyboardMode.MYANMAR,
            shifted = false,
            useMyanmarDigits = true,
            numberRowEnabled = true
        )
        assertEquals(withoutRow.size + 1, withArabicDigits.size)
        assertEquals("1", withArabicDigits.first().first().output)
        assertEquals("၁", withMyanmarDigits.first().first().output)
    }
}
