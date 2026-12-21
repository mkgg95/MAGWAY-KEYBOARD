package com.magway.keyboard.engine

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class TranslateLanguage(
    val code: String,
    val flag: String,
    val label: String,
    val shortCode: String
)

sealed interface TranslationResult {
    data class Success(
        val translatedText: String,
        val sourceCode: String,
        val targetCode: String,
        val isOfflineFallback: Boolean = false
    ) : TranslationResult

    data class Error(
        val message: String,
        val fallbackSuggestion: String? = null
    ) : TranslationResult
}

object TranslatorService {

    val supportedLanguages: List<TranslateLanguage> = listOf(
        TranslateLanguage("auto", "🌐", "Auto", "AUTO"),
        TranslateLanguage("my", "🇲🇲", "မြန်မာ", "MY"),
        TranslateLanguage("en", "🇺🇸", "English", "EN"),
        TranslateLanguage("th", "🇹🇭", "ไทย", "TH"),
        TranslateLanguage("zh-CN", "🇨🇳", "中文", "ZH"),
        TranslateLanguage("ja", "🇯🇵", "日本語", "JA"),
        TranslateLanguage("ko", "🇰🇷", "한국어", "KO"),
        TranslateLanguage("hi", "🇮🇳", "हिन्दी", "HI"),
        TranslateLanguage("ms", "🇲🇾", "Melayu", "MS"),
        TranslateLanguage("id", "🇮🇩", "Indonesia", "ID"),
        TranslateLanguage("fr", "🇫🇷", "Français", "FR"),
        TranslateLanguage("es", "🇪🇸", "Español", "ES"),
        TranslateLanguage("de", "🇩🇪", "Deutsch", "DE"),
        TranslateLanguage("pt", "🇵🇹", "Português", "PT"),
        TranslateLanguage("ru", "🇷🇺", "Русский", "RU"),
        TranslateLanguage("ar", "🇸🇦", "العربية", "AR")
    )

    val targetLanguages: List<TranslateLanguage> = supportedLanguages.filter { it.code != "auto" }

    val offlinePhrases: List<Pair<String, String>> = listOf(
        "Hello" to "မင်္ဂလာပါ",
        "Thank you" to "ကျေးဇူးတင်ပါတယ်",
        "How are you?" to "နေကောင်းလား",
        "I am fine" to "နေကောင်းပါတယ်",
        "Sorry" to "တောင်းပန်ပါတယ်",
        "See you soon" to "မကြာခင်တွေ့မယ်နော်",
        "Okay, got it" to "ဟုတ်ကဲ့ နားလည်ပါပြီ",
        "Good morning" to "မင်္ဂလာနံနက်ခင်းပါ",
        "Good night" to "အိပ်မက်လှလှမက်ပါစေ",
        "Where are you?" to "ဘယ်မှာလဲ",
        "Yes" to "ဟုတ်ကဲ့",
        "No" to "မဟုတ်ပါဘူး",
        "Please wait" to "ခဏစောင့်ပါ",
        "I love you" to "ချစ်တယ်"
    )

    fun findLanguage(code: String): TranslateLanguage {
        return supportedLanguages.firstOrNull { it.code.equals(code, ignoreCase = true) }
            ?: supportedLanguages.first()
    }

    suspend fun translate(
        rawText: String,
        sourceLang: String,
        targetLang: String
    ): TranslationResult = withContext(Dispatchers.IO) {
        val text = rawText.trim()
        if (text.isEmpty()) {
            return@withContext TranslationResult.Error("ဘာသာပြန်ရန် စာသား ထည့်သွင်းပါ")
        }

        val safeSource = sourceLang.ifBlank { "auto" }
        val safeTarget = targetLang.ifBlank { "en" }
        if (safeSource != "auto" && safeSource.equals(safeTarget, ignoreCase = true)) {
            return@withContext TranslationResult.Success(text, safeSource, safeTarget)
        }

        // 1. Primary: Google Translate GTX endpoint (free, no API key required)
        val gtxResult = runCatching {
            val encoded = URLEncoder.encode(text, "UTF-8")
            val urlStr = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=$safeSource&tl=$safeTarget&dt=t&q=$encoded"
            val body = fetchGet(urlStr)
            val parsed = parseGtxResponse(body)
            if (!parsed.isNullOrBlank()) {
                TranslationResult.Success(
                    translatedText = parsed,
                    sourceCode = safeSource,
                    targetCode = safeTarget,
                    isOfflineFallback = false
                )
            } else null
        }.getOrNull()

        if (gtxResult != null) return@withContext gtxResult

        // 2. Secondary fallback: MyMemory public translation endpoint
        val myMemoryResult = runCatching {
            val encoded = URLEncoder.encode(text, "UTF-8")
            val effectiveSrc = if (safeSource == "auto") guessSourceLang(text, safeTarget) else safeSource
            val urlStr = "https://api.mymemory.translated.net/get?q=$encoded&langpair=$effectiveSrc|$safeTarget"
            val body = fetchGet(urlStr)
            val parsed = parseMyMemoryResponse(body)
            if (!parsed.isNullOrBlank()) {
                TranslationResult.Success(
                    translatedText = parsed,
                    sourceCode = effectiveSrc,
                    targetCode = safeTarget,
                    isOfflineFallback = false
                )
            } else null
        }.getOrNull()

        if (myMemoryResult != null) return@withContext myMemoryResult

        // 3. Graceful offline dictionary fallback for common phrases
        val offlineMatch = lookupOfflinePhrase(text, safeTarget)
        if (offlineMatch != null) {
            return@withContext TranslationResult.Success(
                translatedText = offlineMatch,
                sourceCode = safeSource,
                targetCode = safeTarget,
                isOfflineFallback = true
            )
        }

        TranslationResult.Error("အင်တာနက်ချိတ်ဆက်မှု စစ်ဆေးပါ (ဘာသာပြန်၍ မရသေးပါ)")
    }

    internal fun parseGtxResponse(json: String): String? {
        if (json.isBlank()) return null
        val root = JSONArray(json)
        val segments = root.optJSONArray(0) ?: return null
        val sb = StringBuilder()
        for (i in 0 until segments.length()) {
            val seg = segments.optJSONArray(i) ?: continue
            val piece = seg.optString(0, "")
            if (piece.isNotEmpty()) sb.append(piece)
        }
        return sb.toString().trim().takeIf { it.isNotEmpty() }
    }

    internal fun parseMyMemoryResponse(json: String): String? {
        if (json.isBlank()) return null
        val root = JSONObject(json)
        val data = root.optJSONObject("responseData") ?: return null
        val text = data.optString("translatedText", "").trim()
        if (text.isEmpty() || text.startsWith("INVALID LANGUAGE PAIR", ignoreCase = true)) {
            return null
        }
        return text
    }

    internal fun lookupOfflinePhrase(text: String, targetLang: String): String? {
        val needle = text.trim().lowercase()
        for ((en, my) in offlinePhrases) {
            if (targetLang == "my" && en.lowercase() == needle) return my
            if (targetLang == "en" && my == text.trim()) return en
        }
        return null
    }

    private fun guessSourceLang(text: String, targetLang: String): String {
        val hasMyanmar = text.any { it in '\u1000'..'\u109F' }
        return when {
            hasMyanmar -> "my"
            targetLang == "my" -> "en"
            else -> "en"
        }
    }

    private fun fetchGet(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 5000
            readTimeout = 7000
            useCaches = false
            setRequestProperty("User-Agent", "MagwayKeyboard/1.0")
            setRequestProperty("Accept", "application/json")
        }
        return try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                ?: error("HTTP $code")
            val text = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            if (code !in 200..299) error("HTTP $code")
            text
        } finally {
            conn.disconnect()
        }
    }
}
