package com.magway.keyboard.engine

/**
 * Real offline Japanese Romaji -> Hiragana / Katakana Unicode composer.
 * Converts standard Hepburn/Kunrei Romaji sequences live without external dictionaries.
 */
object RomajiKanaComposer {

    data class Result(
        val deleteBeforeCursor: Int,
        val commitText: String
    )

    private val ROMAJI_MAP: Map<String, String> = mapOf(
        // Vowels
        "a" to "あ", "i" to "い", "u" to "う", "e" to "え", "o" to "お",
        // K
        "ka" to "か", "ki" to "き", "ku" to "く", "ke" to "け", "ko" to "こ",
        "kya" to "きゃ", "kyu" to "きゅ", "kyo" to "きょ",
        // S
        "sa" to "さ", "shi" to "し", "si" to "し", "su" to "す", "se" to "せ", "so" to "そ",
        "sha" to "しゃ", "shu" to "しゅ", "sho" to "しょ",
        "sya" to "しゃ", "syu" to "しゅ", "syo" to "しょ",
        // T
        "ta" to "た", "chi" to "ち", "ti" to "ち", "tsu" to "つ", "tu" to "つ", "te" to "て", "to" to "と",
        "cha" to "ちゃ", "chu" to "ちゅ", "cho" to "ちょ",
        "tya" to "ちゃ", "tyu" to "ちゅ", "tyo" to "ちょ",
        // N
        "na" to "な", "ni" to "に", "nu" to "ぬ", "ne" to "ね", "no" to "の",
        "nya" to "にゃ", "nyu" to "にゅ", "nyo" to "にょ",
        "nn" to "ん",
        // H
        "ha" to "は", "hi" to "ひ", "fu" to "ふ", "hu" to "ふ", "he" to "へ", "ho" to "ほ",
        "hya" to "ひゃ", "hyu" to "ひゅ", "hyo" to "ひょ",
        // M
        "ma" to "ま", "mi" to "み", "mu" to "む", "me" to "め", "mo" to "も",
        "mya" to "みゃ", "myu" to "みゅ", "myo" to "みょ",
        // Y
        "ya" to "や", "yu" to "ゆ", "yo" to "よ",
        // R
        "ra" to "ら", "ri" to "り", "ru" to "る", "re" to "れ", "ro" to "ろ",
        "rya" to "りゃ", "ryu" to "りゅ", "ryo" to "りょ",
        // W
        "wa" to "わ", "wi" to "ゐ", "we" to "ゑ", "wo" to "を",
        // G
        "ga" to "が", "gi" to "ぎ", "gu" to "ぐ", "ge" to "げ", "go" to "ご",
        "gya" to "ぎゃ", "gyu" to "ぎゅ", "gyo" to "ぎょ",
        // Z / J
        "za" to "ざ", "ji" to "じ", "zi" to "じ", "zu" to "ず", "ze" to "ぜ", "zo" to "ぞ",
        "ja" to "じゃ", "ju" to "じゅ", "jo" to "じょ",
        "jya" to "じゃ", "jyu" to "じゅ", "jyo" to "じょ",
        // D
        "da" to "だ", "di" to "ぢ", "du" to "づ", "de" to "で", "do" to "ど",
        // B
        "ba" to "ば", "bi" to "び", "bu" to "ぶ", "be" to "べ", "bo" to "ぼ",
        "bya" to "びゃ", "byu" to "びゅ", "byo" to "びょ",
        // P
        "pa" to "ぱ", "pi" to "ぴ", "pu" to "ぷ", "pe" to "ぺ", "po" to "ぽ",
        "pya" to "ぴゃ", "pyu" to "ぴゅ", "pyo" to "ぴょ",
        // Small vowels / F
        "fa" to "ふぁ", "fi" to "ふぃ", "fe" to "ふぇ", "fo" to "ふぉ",
        "xa" to "ぁ", "xi" to "ぃ", "xu" to "ぅ", "xe" to "ぇ", "xo" to "ぉ",
        "xtsu" to "っ", "xtu" to "っ", "ltsu" to "っ",
        "-" to "ー"
    )

    fun compose(textBeforeCursor: String, char: String, katakana: Boolean): Result {
        if (char.length != 1) return Result(0, char)
        val lower = char.lowercase()
        val ch = lower[0]

        if (ch !in 'a'..'z' && ch != '-') {
            return Result(0, char)
        }

        // Extract trailing ASCII romaji letters (up to 4 chars)
        val trailingAscii = extractTrailingAscii(textBeforeCursor, maxLen = 4)
        val candidate = trailingAscii.lowercase() + lower

        // Handle double consonant sokuon (e.g. "kk" -> "っk", "tt" -> "っt", excluding 'n')
        if (trailingAscii.length == 1 && trailingAscii.lowercase()[0] == ch && ch != 'n' && ch !in "aeiou") {
            val sokuon = if (katakana) "ッ" else "っ"
            return Result(1, "$sokuon$lower")
        }

        // Handle 'n' followed by consonant other than 'n', 'y', or vowel -> "ん" + consonant
        if (trailingAscii.equals("n", ignoreCase = true) && ch !in "aeiouny") {
            val nKana = if (katakana) "ン" else "ん"
            return Result(1, "$nKana$lower")
        }

        // Check longest suffix match in ROMAJI_MAP
        for (len in minOf(4, candidate.length) downTo 1) {
            val sub = candidate.takeLast(len)
            val hiragana = ROMAJI_MAP[sub]
            if (hiragana != null) {
                val output = if (katakana) toKatakana(hiragana) else hiragana
                val deleteCount = (len - 1).coerceAtLeast(0)
                return Result(deleteCount, output)
            }
        }

        return Result(0, lower)
    }

    private fun extractTrailingAscii(text: String, maxLen: Int): String {
        var i = text.length - 1
        val sb = StringBuilder()
        while (i >= 0 && sb.length < maxLen) {
            val c = text[i]
            if (c in 'a'..'z' || c in 'A'..'Z') {
                sb.append(c)
                i--
            } else {
                break
            }
        }
        return sb.reverse().toString()
    }

    fun toKatakana(hiragana: String): String = buildString(hiragana.length) {
        for (c in hiragana) {
            if (c in '\u3041'..'\u3096') {
                append((c.code + 0x60).toChar())
            } else {
                append(c)
            }
        }
    }
}
