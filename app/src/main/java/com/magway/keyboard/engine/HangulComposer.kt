package com.magway.keyboard.engine

/**
 * Pure Korean Hangul 2-Set (Dubeolsik) Unicode syllable composer & Jamo decomposer.
 * Uses official Unicode Hangul Syllables block (U+AC00..U+D7A3).
 */
object HangulComposer {

    private val INITIALS = charArrayOf(
        'ㄱ', 'ㄲ', 'ㄴ', 'ㄷ', 'ㄸ', 'ㄹ', 'ㅁ', 'ㅂ', 'ㅃ', 'ㅅ',
        'ㅆ', 'ㅇ', 'ㅈ', 'ㅉ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ'
    )

    private val MEDIALS = charArrayOf(
        'ㅏ', 'ㅐ', 'ㅑ', 'ㅒ', 'ㅓ', 'ㅔ', 'ㅕ', 'ㅖ', 'ㅗ', 'ㅘ',
        'ㅙ', 'ㅚ', 'ㅛ', 'ㅜ', 'ㅝ', 'ㅞ', 'ㅟ', 'ㅠ', 'ㅡ', 'ㅢ', 'ㅣ'
    )

    private val FINALS = charArrayOf(
        '\u0000', 'ㄱ', 'ㄲ', 'ㄳ', 'ㄴ', 'ㄵ', 'ㄶ', 'ㄷ', 'ㄹ', 'ㄺ',
        'ㄻ', 'ㄼ', 'ㄽ', 'ㄾ', 'ㄿ', 'ㅀ', 'ㅁ', 'ㅂ', 'ㅄ', 'ㅅ',
        'ㅆ', 'ㅇ', 'ㅈ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ'
    )

    private val COMPOUND_VOWELS = mapOf(
        Pair('ㅗ', 'ㅏ') to 'ㅘ',
        Pair('ㅗ', 'ㅐ') to 'ㅙ',
        Pair('ㅗ', 'ㅣ') to 'ㅚ',
        Pair('ㅜ', 'ㅓ') to 'ㅝ',
        Pair('ㅜ', 'ㅔ') to 'ㅞ',
        Pair('ㅜ', 'ㅣ') to 'ㅟ',
        Pair('ㅡ', 'ㅣ') to 'ㅢ'
    )

    private val SPLIT_COMPOUND_VOWELS = COMPOUND_VOWELS.entries.associate { (k, v) -> v to k }

    private val COMPOUND_FINALS = mapOf(
        Pair('ㄱ', 'ㅅ') to 'ㄳ',
        Pair('ㄴ', 'ㅈ') to 'ㄵ',
        Pair('ㄴ', 'ㅎ') to 'ㄶ',
        Pair('ㄹ', 'ㄱ') to 'ㄺ',
        Pair('ㄹ', 'ㅁ') to 'ㄻ',
        Pair('ㄹ', 'ㅂ') to 'ㄼ',
        Pair('ㄹ', 'ㅅ') to 'ㄽ',
        Pair('ㄹ', 'ㅌ') to 'ㄾ',
        Pair('ㄹ', 'ㅍ') to 'ㄿ',
        Pair('ㄹ', 'ㅎ') to 'ㅀ',
        Pair('ㅂ', 'ㅅ') to 'ㅄ'
    )

    private val SPLIT_COMPOUND_FINALS = COMPOUND_FINALS.entries.associate { (k, v) -> v to k }

    data class Result(
        val deleteBeforeCursor: Int,
        val commitText: String
    )

    fun isConsonant(c: Char): Boolean = INITIALS.contains(c) || FINALS.contains(c)
    fun isVowel(c: Char): Boolean = MEDIALS.contains(c)
    fun isSyllable(c: Char): Boolean = c in '\uAC00'..'\uD7A3'

    fun compose(textBeforeCursor: String, jamo: Char): Result {
        if (textBeforeCursor.isEmpty()) {
            return Result(0, jamo.toString())
        }
        val prev = textBeforeCursor.last()

        // 1. Previous char is a standalone consonant Jamo
        val prevInitIdx = INITIALS.indexOf(prev)
        if (prevInitIdx >= 0 && isVowel(jamo)) {
            val medIdx = MEDIALS.indexOf(jamo)
            val syllable = buildSyllable(prevInitIdx, medIdx, 0)
            return Result(1, syllable.toString())
        }

        // 2. Previous char is a standalone vowel Jamo -> try compound vowel
        if (isVowel(prev) && isVowel(jamo)) {
            val combined = COMPOUND_VOWELS[Pair(prev, jamo)]
            if (combined != null) {
                return Result(1, combined.toString())
            }
        }

        // 3. Previous char is a composed Hangul syllable
        if (isSyllable(prev)) {
            val code = prev.code - 0xAC00
            val initIdx = code / 588
            val medIdx = (code % 588) / 28
            val finalIdx = code % 28
            val currentMed = MEDIALS[medIdx]
            val currentFinal = FINALS[finalIdx]

            if (finalIdx == 0) {
                // Syllable has no final consonant yet
                if (isVowel(jamo)) {
                    val combinedMed = COMPOUND_VOWELS[Pair(currentMed, jamo)]
                    if (combinedMed != null) {
                        val newMedIdx = MEDIALS.indexOf(combinedMed)
                        return Result(1, buildSyllable(initIdx, newMedIdx, 0).toString())
                    }
                } else if (isConsonant(jamo)) {
                    val newFinalIdx = FINALS.indexOf(jamo)
                    if (newFinalIdx > 0) {
                        return Result(1, buildSyllable(initIdx, medIdx, newFinalIdx).toString())
                    }
                }
            } else {
                // Syllable already has a final consonant
                if (isConsonant(jamo)) {
                    val combinedFinal = COMPOUND_FINALS[Pair(currentFinal, jamo)]
                    if (combinedFinal != null) {
                        val newFinalIdx = FINALS.indexOf(combinedFinal)
                        return Result(1, buildSyllable(initIdx, medIdx, newFinalIdx).toString())
                    }
                } else if (isVowel(jamo)) {
                    // Split final consonant into next syllable's initial!
                    val split = SPLIT_COMPOUND_FINALS[currentFinal]
                    val newVowelIdx = MEDIALS.indexOf(jamo)
                    if (split != null) {
                        val remainFinalIdx = FINALS.indexOf(split.first)
                        val nextInitIdx = INITIALS.indexOf(split.second)
                        if (nextInitIdx >= 0) {
                            val firstSyl = buildSyllable(initIdx, medIdx, remainFinalIdx)
                            val secondSyl = buildSyllable(nextInitIdx, newVowelIdx, 0)
                            return Result(1, "$firstSyl$secondSyl")
                        }
                    } else {
                        val nextInitIdx = INITIALS.indexOf(currentFinal)
                        if (nextInitIdx >= 0) {
                            val firstSyl = buildSyllable(initIdx, medIdx, 0)
                            val secondSyl = buildSyllable(nextInitIdx, newVowelIdx, 0)
                            return Result(1, "$firstSyl$secondSyl")
                        }
                    }
                }
            }
        }

        return Result(0, jamo.toString())
    }

    /**
     * Decomposes the trailing Hangul syllable by one Jamo on Backspace.
     * Returns null if normal character deletion should run instead.
     */
    fun backspace(textBeforeCursor: String): Result? {
        if (textBeforeCursor.isEmpty()) return null
        val prev = textBeforeCursor.last()
        if (!isSyllable(prev)) return null

        val code = prev.code - 0xAC00
        val initIdx = code / 588
        val medIdx = (code % 588) / 28
        val finalIdx = code % 28

        if (finalIdx > 0) {
            val currentFinal = FINALS[finalIdx]
            val split = SPLIT_COMPOUND_FINALS[currentFinal]
            val nextFinalIdx = if (split != null) FINALS.indexOf(split.first) else 0
            return Result(1, buildSyllable(initIdx, medIdx, nextFinalIdx).toString())
        }

        val currentMed = MEDIALS[medIdx]
        val splitVowel = SPLIT_COMPOUND_VOWELS[currentMed]
        if (splitVowel != null) {
            val nextMedIdx = MEDIALS.indexOf(splitVowel.first)
            return Result(1, buildSyllable(initIdx, nextMedIdx, 0).toString())
        }

        return Result(1, INITIALS[initIdx].toString())
    }

    private fun buildSyllable(initIdx: Int, medIdx: Int, finalIdx: Int): Char {
        return (0xAC00 + (initIdx * 21 + medIdx) * 28 + finalIdx).toChar()
    }
}
