package com.magway.keyboard.engine

/**
 * Pure Myanmar Unicode composition & canonical ordering engine.
 *
 * Strictly follows Myanmar Unicode (UTN #11 / Pyidaungsu) logical order without
 * running java.text.Normalizer.NFC (which erroneously flips Asat U+103A and Dot-Below U+1037).
 */
object UnicodeComposer {

    const val CHAR_E_VOWEL = '\u1031'      // ေ
    const val CHAR_VIRAMA = '\u1039'       // ္ (stacker)
    const val CHAR_ASAT = '\u103A'         // ်
    const val CHAR_DOT_BELOW = '\u1037'    // ့
    const val CHAR_VISARGA = '\u1038'      // း
    const val CHAR_ANUSVARA = '\u1036'     // ံ
    const val CHAR_TALL_AA = '\u102B'      // ါ
    const val CHAR_AA = '\u102C'           // ာ
    const val CHAR_I = '\u102D'            // ိ
    const val CHAR_II = '\u102E'           // ီ
    const val CHAR_U = '\u102F'            // ု
    const val CHAR_UU = '\u1030'           // ူ
    const val CHAR_AI = '\u1032'           // ဲ
    const val CHAR_YA = '\u103B'           // ျ
    const val CHAR_RA = '\u103C'           // ြ
    const val CHAR_WA = '\u103D'           // ွ
    const val CHAR_HA = '\u103E'           // ှ
    const val CHAR_GREAT_SA = '\u103F'     // ဿ

    data class CompositionResult(
        val deleteBeforeCursor: Int,
        val commitText: String,
        val pendingVisualE: Boolean
    )

    fun isBaseConsonantOrIndependent(c: Char): Boolean {
        return c in '\u1000'..'\u102A' ||
            c == CHAR_GREAT_SA ||
            c == '\u104E' || // ၎
            c in '\u1050'..'\u1055' || // Pali / Sanskrit consonants (ၐ-ၕ)
            c in '\u105A'..'\u105D' || // Mon consonants
            c == '\u1061' || // Karen
            c in '\u1065'..'\u1066' ||
            c in '\u106E'..'\u1070' ||
            c in '\u1075'..'\u1081' || // Shan consonants
            c == '\u108E' ||
            c in '\uAA60'..'\uAA7F' || // Myanmar Extended-A
            c in '\uA9E0'..'\uA9FF'    // Myanmar Extended-B
    }

    fun isMedial(c: Char): Boolean {
        return c in '\u103B'..'\u103E' ||
            c in '\u105E'..'\u1060' || // Mon medials
            c == '\u1082'              // Shan medial
    }

    fun isDependentVowelOrTone(c: Char): Boolean {
        return c in '\u102B'..'\u1038' ||
            c == CHAR_ASAT ||
            c in '\u1083'..'\u108D' ||
            c in '\u109A'..'\u109D'
    }

    fun isMyanmarCombinable(c: Char): Boolean {
        return isMedial(c) || isDependentVowelOrTone(c) || c == CHAR_VIRAMA
    }

    /**
     * Assigns canonical logical-storage rank for combining marks within a single Myanmar syllable.
     * Lower rank MUST precede higher rank inside a syllable after the base consonant.
     */
    fun markRank(c: Char): Int = when (c) {
        CHAR_YA -> 10
        CHAR_RA -> 11
        CHAR_WA -> 12
        CHAR_HA -> 13
        '\u105E' -> 14 // Mon medial na
        '\u105F' -> 15 // Mon medial ma
        '\u1060' -> 16 // Mon medial la
        '\u1082' -> 17 // Shan medial wa
        CHAR_E_VOWEL -> 20
        CHAR_I, CHAR_II -> 30
        CHAR_AI -> 31
        CHAR_U, CHAR_UU -> 32
        '\u1035' -> 33 // E above
        '\u1083', '\u1084', '\u1085', '\u1086' -> 34 // Shan vowels
        CHAR_TALL_AA, CHAR_AA -> 40
        CHAR_ANUSVARA -> 50
        CHAR_ASAT -> 60
        CHAR_DOT_BELOW -> 70
        CHAR_VISARGA -> 80
        in '\u1087'..'\u108D', in '\u109A'..'\u109D' -> 85 // Shan/Aiton tone marks
        else -> 99
    }

    /**
     * Computes what to delete/commit when the user types [input] given [textBeforeCursor]
     * and whether [pendingVisualE] was previously started.
     */
    fun compose(
        textBeforeCursor: String,
        input: String,
        pendingVisualE: Boolean
    ): CompositionResult {
        if (input.isEmpty()) {
            return CompositionResult(0, "", false)
        }

        // Multi-character preset token (e.g., "ေ" or "ော်" or "ို" or English word)
        if (input.length > 1) {
            return composeMultiChar(textBeforeCursor, input, pendingVisualE)
        }

        val ch = input[0]

        // 1. Handle visual-order 'ေ' (user tapped 'ေ' before consonant)
        // Reorder even if pendingVisualE was cleared by an intervening cursor callback,
        // as long as the trailing 'ေ' is genuinely standalone / leading a new syllable.
        val hasLeadingE = textBeforeCursor.endsWith(CHAR_E_VOWEL) &&
            (pendingVisualE || isDanglingLeadingE(textBeforeCursor))
        if (hasLeadingE) {
            if (isBaseConsonantOrIndependent(ch)) {
                // Reorder: replace trailing 'ေ' with '<consonant>ေ'
                return CompositionResult(
                    deleteBeforeCursor = 1,
                    commitText = "$ch$CHAR_E_VOWEL",
                    pendingVisualE = false
                )
            }
            if (ch == CHAR_E_VOWEL) {
                // Ignore duplicate leading 'ေ'
                return CompositionResult(0, "", true)
            }
            // Any non-consonant cancels pending visual 'ေ'
        }

        // 2. Typing 'ေ' (U+1031)
        if (ch == CHAR_E_VOWEL) {
            val syllable = extractTrailingSyllable(textBeforeCursor)
            // If there's no active base consonant, or the active syllable already has a vowel/asat/tone
            // (other than medials), then this 'ေ' begins a NEW syllable in visual order!
            if (syllable.isEmpty() || !canAttachEVowelToSyllable(syllable)) {
                return CompositionResult(
                    deleteBeforeCursor = 0,
                    commitText = CHAR_E_VOWEL.toString(),
                    pendingVisualE = true
                )
            }
            // Otherwise attach 'ေ' into its canonical position inside the current syllable
            val updated = insertMarkIntoSyllable(syllable, CHAR_E_VOWEL)
            return CompositionResult(
                deleteBeforeCursor = syllable.length,
                commitText = updated,
                pendingVisualE = false
            )
        }

        // 3. Typing Virama stacker (U+1039)
        if (ch == CHAR_VIRAMA) {
            if (textBeforeCursor.isEmpty() || textBeforeCursor.endsWith(CHAR_VIRAMA)) {
                return CompositionResult(0, "", false)
            }
            return CompositionResult(0, CHAR_VIRAMA.toString(), false)
        }

        // 4. Typing a base consonant after Virama (stacked consonant, e.g. က + ္ + ခ)
        if (isBaseConsonantOrIndependent(ch)) {
            return CompositionResult(0, ch.toString(), false)
        }

        // 5. Typing a medial or dependent vowel/tone mark
        if (isMedial(ch) || isDependentVowelOrTone(ch)) {
            val syllable = extractTrailingSyllable(textBeforeCursor)
            if (syllable.isEmpty()) {
                // Allow standalone mark only if user explicitly pressed it at empty position
                return CompositionResult(0, ch.toString(), false)
            }
            val updated = insertMarkIntoSyllable(syllable, ch)
            return CompositionResult(
                deleteBeforeCursor = syllable.length,
                commitText = updated,
                pendingVisualE = false
            )
        }

        // 6. Default (digits, punctuation, Latin, spaces, emoji)
        return CompositionResult(0, input, false)
    }

    private fun composeMultiChar(
        textBeforeCursor: String,
        input: String,
        pendingVisualE: Boolean
    ): CompositionResult {
        // When a user taps visual 'ေ' before a stacked consonant cluster (e.g. ဋ္ဌ or ဏ္ဍ),
        // UTN #11 requires 'ေ' AFTER the entire stack (ဋ္ဌေ), never between the stacked bases (ဋေ္ဌ).
        val hasLeadingE = textBeforeCursor.endsWith(CHAR_E_VOWEL) &&
            (pendingVisualE || isDanglingLeadingE(textBeforeCursor))
        if (hasLeadingE && isPureStackedConsonantCluster(input)) {
            return CompositionResult(
                deleteBeforeCursor = 1,
                commitText = "$input$CHAR_E_VOWEL",
                pendingVisualE = false
            )
        }

        // Handle special compound keys like "ော" or "ော်" or "ို"
        var currentBefore = textBeforeCursor
        var currentPendingE = pendingVisualE
        var totalDelete = 0
        val basePrefixLength = textBeforeCursor.length

        for (c in input) {
            val step = compose(currentBefore, c.toString(), currentPendingE)
            val prefixKeep = (currentBefore.length - step.deleteBeforeCursor).coerceAtLeast(0)
            currentBefore = currentBefore.substring(0, prefixKeep) + step.commitText
            currentPendingE = step.pendingVisualE
        }

        // Find longest common prefix between original textBeforeCursor and currentBefore
        var commonPrefix = 0
        val minLen = minOf(basePrefixLength, currentBefore.length)
        while (commonPrefix < minLen && textBeforeCursor[commonPrefix] == currentBefore[commonPrefix]) {
            commonPrefix++
        }
        totalDelete = basePrefixLength - commonPrefix
        val commit = currentBefore.substring(commonPrefix)
        return CompositionResult(totalDelete, commit, currentPendingE)
    }

    private fun isPureStackedConsonantCluster(input: String): Boolean {
        if (input.length < 3 || !input.contains(CHAR_VIRAMA)) return false
        if (!isBaseConsonantOrIndependent(input[0]) || !isBaseConsonantOrIndependent(input.last())) return false
        var expectConsonant = false
        for (i in 1 until input.length) {
            val c = input[i]
            if (expectConsonant) {
                if (!isBaseConsonantOrIndependent(c)) return false
                expectConsonant = false
            } else {
                if (c != CHAR_VIRAMA) return false
                expectConsonant = true
            }
        }
        return !expectConsonant
    }

    /**
     * Extracts the trailing Myanmar syllable (active base consonant + its marks) from [text].
     * Stops cleanly at Virama-linked bases only when appropriate.
     */
    internal fun extractTrailingSyllable(text: String): String {
        if (text.isEmpty()) return ""
        var idx = text.length - 1
        while (idx >= 0) {
            val c = text[idx]
            if (isBaseConsonantOrIndependent(c)) {
                // Include this base consonant and stop (unless this is part of a mark sequence? No, base starts syllable)
                return text.substring(idx)
            }
            if (isMedial(c) || isDependentVowelOrTone(c)) {
                idx--
                continue
            }
            // Hit space, punctuation, Virama, digit, or Latin
            return ""
        }
        return ""
    }

    private fun canAttachEVowelToSyllable(syllable: String): Boolean {
        if (syllable.isEmpty()) return false
        if (!isBaseConsonantOrIndependent(syllable[0])) return false
        for (i in 1 until syllable.length) {
            val c = syllable[i]
            // If syllable already contains E, vowels, asat, or tones, 'ေ' starts the next syllable
            if (!isMedial(c)) {
                return false
            }
        }
        return true
    }

    /**
     * Returns true when [textBeforeCursor] ends with a visual-order 'ေ' that is NOT attached
     * to a preceding bare consonant/medial — e.g.:
     *  - "ေ" (start of text)
     *  - "မင်္ဂလာ ေ" (after whitespace)
     *  - "နေေ" (previous syllable already has 'ေ' or another vowel/asat/tone)
     *  - "မန္ေ" (previous syllable already completed with asat)
     */
    internal fun isDanglingLeadingE(textBeforeCursor: String): Boolean {
        if (!textBeforeCursor.endsWith(CHAR_E_VOWEL)) return false
        val beforeE = textBeforeCursor.dropLast(1)
        if (beforeE.isEmpty()) return true
        val prevSyllable = extractTrailingSyllable(beforeE)
        // If there is no active Myanmar syllable before 'ေ' (space, punctuation, virama, digit, Latin),
        // then this 'ေ' is unequivocally starting a new syllable in visual order.
        if (prevSyllable.isEmpty()) return true
        // If the previous syllable already had a vowel/asat/tone mark, 'ေ' could NOT attach to it
        // and therefore started a brand-new syllable in visual order.
        return !canAttachEVowelToSyllable(prevSyllable)
    }

    internal fun insertMarkIntoSyllable(syllable: String, newMark: Char): String {
        if (syllable.isEmpty()) return newMark.toString()
        val base = syllable[0]
        val marks = syllable.substring(1).toMutableList()

        // Prevent exact duplicate marks within the same syllable (except valid double marks if any)
        if (marks.contains(newMark)) {
            return syllable
        }

        // Prevent conflicting mutually-exclusive vowel pairs in the same syllable
        when (newMark) {
            CHAR_TALL_AA -> marks.remove(CHAR_AA)
            CHAR_AA -> marks.remove(CHAR_TALL_AA)
            CHAR_I -> marks.remove(CHAR_II)
            CHAR_II -> marks.remove(CHAR_I)
            CHAR_U -> marks.remove(CHAR_UU)
            CHAR_UU -> marks.remove(CHAR_U)
        }

        marks.add(newMark)
        marks.sortBy { markRank(it) }
        return buildString(1 + marks.size) {
            append(base)
            marks.forEach { append(it) }
        }
    }

    /**
     * Normalizes an entire Myanmar string into canonical combining order without breaking Asat+DotBelow.
     */
    fun normalizeMyanmarText(text: String): String {
        if (text.isEmpty()) return text
        val out = StringBuilder(text.length)
        var i = 0
        while (i < text.length) {
            val c = text[i]
            if (isBaseConsonantOrIndependent(c)) {
                var j = i + 1
                val marks = mutableListOf<Char>()
                while (j < text.length && (isMedial(text[j]) || isDependentVowelOrTone(text[j]))) {
                    marks.add(text[j])
                    j++
                }
                out.append(c)
                if (marks.isNotEmpty()) {
                    val deduped = marks.distinct()
                    val sorted = deduped.sortedBy { markRank(it) }
                    sorted.forEach { out.append(it) }
                }
                i = j
            } else {
                out.append(c)
                i++
            }
        }
        return out.toString()
    }
}
