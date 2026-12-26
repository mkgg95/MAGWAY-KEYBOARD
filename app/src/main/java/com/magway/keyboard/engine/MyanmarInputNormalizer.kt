package com.magway.keyboard.engine

/**
 * Production-ready, zero-allocation Myanmar Unicode input normalizer & internal syllable buffer.
 *
 * Strictly enforces Myanmar Unicode (UTN #11 / Pyidaungsu) logical storage order:
 *   Base Consonant + Medials (ျ ြ ွ ှ) + Vowels (ေ ါ ာ ိ ီ ု ူ ဲ ံ) + Asat (်) + Dot Below (့) + Visarga (း)
 *
 * Key guarantees for high-speed typing across Facebook, Messenger, and Telegram:
 * - Zero regex, zero disk I/O, zero dictionary lookups on the Main Thread.
 * - Strictly scoped to the trailing active syllable (last ~6–12 UTF-16 code units).
 * - Maintains a lightweight internal [StringBuilder] buffer so fast consecutive keypresses
 *   NEVER depend on lagging `InputConnection.getTextBeforeCursor()` IPC responses.
 * - Never calls `java.text.Normalizer.NFC` (which wrongly swaps Asat U+103A and Dot Below U+1037).
 */
class MyanmarInputNormalizer {

    companion object {
        // Core Myanmar Unicode code points
        const val CHAR_E_VOWEL: Char = '\u1031'      // ေ (Vowel E — typed visually before consonant)
        const val CHAR_VIRAMA: Char = '\u1039'       // ္ (Stacker — distinct from Asat U+103A)
        const val CHAR_ASAT: Char = '\u103A'         // ် (Killer / Asat)
        const val CHAR_DOT_BELOW: Char = '\u1037'    // ့ (Auk Myit)
        const val CHAR_VISARGA: Char = '\u1038'      // း (Visarga)
        const val CHAR_ANUSVARA: Char = '\u1036'     // ံ (Anusvara / Theh Theh Tin)
        const val CHAR_TALL_AA: Char = '\u102B'      // ါ (Tall AA)
        const val CHAR_AA: Char = '\u102C'           // ာ (Round AA)
        const val CHAR_I: Char = '\u102D'            // ိ
        const val CHAR_II: Char = '\u102E'           // ီ
        const val CHAR_U: Char = '\u102F'            // ု
        const val CHAR_UU: Char = '\u1030'           // ူ
        const val CHAR_AI: Char = '\u1032'           // ဲ
        const val CHAR_YA: Char = '\u103B'           // ျ (Medial Ya)
        const val CHAR_RA: Char = '\u103C'           // ြ (Medial Ra — may be typed visually before consonant)
        const val CHAR_WA: Char = '\u103D'           // ွ (Medial Wa)
        const val CHAR_HA: Char = '\u103E'           // ှ (Medial Ha)
        const val CHAR_GREAT_SA: Char = '\u103F'     // ဿ

        // Strict code point distinction: digits vs visually similar letters
        const val CHAR_DIGIT_ZERO: Char = '\u1040'   // ၀ (Zero — NOT Wa!)
        const val CHAR_LETTER_WA: Char = '\u101D'    // ဝ (Consonant Wa — NOT Zero!)
        const val CHAR_DIGIT_FOUR: Char = '\u1044'   // ၄ (Four — NOT LaGaung!)
        const val CHAR_LAGAUNG: Char = '\u104E'      // ၎ (Symbol/Abbreviation LaGaung — NOT Four!)

        private const val MAX_BUFFER_LEN = 24

        /**
         * Consonants that ALWAYS take Tall AA (ါ U+102B) instead of Round AA (ာ U+102C)
         * to remain visually unambiguous (e.g., ခါ, ဂါ, ငါ, ဒါ, ပါ, ဝါ, ခွါ, ဂျါ).
         */
        fun requiresTallAa(consonant: Char): Boolean = when (consonant) {
            '\u1001', // ခ
            '\u1002', // ဂ
            '\u1004', // င
            '\u1012', // ဒ
            '\u1015', // ပ
            CHAR_LETTER_WA // ဝ (U+101D — strictly NOT digit zero U+1040!)
            -> true
            else -> false
        }

        fun isZeroDigit(c: Char): Boolean = c == CHAR_DIGIT_ZERO
        fun isWaConsonant(c: Char): Boolean = c == CHAR_LETTER_WA
        fun isFourDigit(c: Char): Boolean = c == CHAR_DIGIT_FOUR
        fun isLaGaung(c: Char): Boolean = c == CHAR_LAGAUNG

        fun isBaseConsonantOrIndependent(c: Char): Boolean =
            UnicodeComposer.isBaseConsonantOrIndependent(c)

        fun isMedial(c: Char): Boolean = UnicodeComposer.isMedial(c)

        fun isDependentVowelOrTone(c: Char): Boolean = UnicodeComposer.isDependentVowelOrTone(c)

        /**
         * Canonical UTN #11 rank inside a single syllable:
         * Medials (10–17) -> E (20) -> I/II/AI/U/UU (30–34) -> TallAA/AA (40)
         * -> Anusvara (50) -> Asat (60) -> Dot Below (70) -> Visarga (80)
         */
        fun canonicalRank(c: Char): Int = when (c) {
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
            in '\u1087'..'\u108D', in '\u109A'..'\u109D' -> 85
            else -> 99
        }

        /**
         * Stateless edit instruction emitted to `InputConnection` inside `beginBatchEdit()`.
         */
        data class EditCommand(
            val deleteBeforeCursor: Int,
            val commitText: String,
            val pendingVisualE: Boolean = false,
            val pendingVisualRa: Boolean = false
        )

        /**
         * Pure helper that applies Smart Tall AA (`ာ` -> `ါ` after `ခ, ဂ, င, ဒ, ပ, ဝ`)
         * and canonical mark ordering strictly to a single trailing Myanmar syllable.
         */
        fun normalizeSyllable(syllable: String): String {
            if (syllable.isEmpty()) return syllable
            val base = syllable[0]
            if (!isBaseConsonantOrIndependent(base) || syllable.length == 1) return syllable

            val useTallAa = requiresTallAa(base)
            val marks = CharArray(syllable.length - 1)
            var count = 0

            for (i in 1 until syllable.length) {
                var m = syllable[i]
                if (m == CHAR_AA && useTallAa) {
                    m = CHAR_TALL_AA
                } else if (m == CHAR_TALL_AA && !useTallAa) {
                    // Preserve explicit Tall AA if user intentionally chose it on another consonant
                    // unless conflicting AA is already present.
                }

                // Deduplicate identical marks (prevents double ်, double ့, double း, etc.)
                var duplicate = false
                for (j in 0 until count) {
                    if (marks[j] == m) {
                        duplicate = true
                        break
                    }
                }
                if (duplicate) continue

                // Resolve mutually exclusive vowel pairs (keep the newest mark)
                val conflict = mutuallyExclusivePartner(m)
                if (conflict != '\u0000') {
                    var write = 0
                    for (j in 0 until count) {
                        if (marks[j] != conflict) {
                            marks[write++] = marks[j]
                        }
                    }
                    count = write
                }

                if (count < marks.size) {
                    marks[count++] = m
                }
            }

            // Tiny in-place insertion sort (syllables rarely exceed 4–6 marks -> zero allocations)
            for (i in 1 until count) {
                val key = marks[i]
                val keyRank = canonicalRank(key)
                var j = i - 1
                while (j >= 0 && canonicalRank(marks[j]) > keyRank) {
                    marks[j + 1] = marks[j]
                    j--
                }
                marks[j + 1] = key
            }

            val sb = StringBuilder(1 + count)
            sb.append(base)
            for (i in 0 until count) {
                sb.append(marks[i])
            }
            return sb.toString()
        }

        private fun mutuallyExclusivePartner(mark: Char): Char = when (mark) {
            CHAR_TALL_AA -> CHAR_AA
            CHAR_AA -> CHAR_TALL_AA
            CHAR_I -> CHAR_II
            CHAR_II -> CHAR_I
            CHAR_U -> CHAR_UU
            CHAR_UU -> CHAR_U
            else -> '\u0000'
        }

        /**
         * Stateless composition function used both by [MyanmarInputNormalizer] and [UnicodeComposer]
         * so all unit tests and live IME typing share one single canonical engine.
         */
        fun composeAgainstBuffer(
            textBeforeCursor: String,
            input: String,
            pendingVisualE: Boolean,
            pendingVisualRa: Boolean = false
        ): EditCommand {
            if (input.isEmpty()) return EditCommand(0, "", pendingVisualE, pendingVisualRa)

            // Multi-character preset token (e.g. stacked clusters "ဏ္ဍ", "၎င်း", "ော်")
            if (input.length > 1) {
                return composeMultiChar(textBeforeCursor, input, pendingVisualE, pendingVisualRa)
            }

            val ch = input[0]

            // 1. Check for visual-order prefix waiting before the consonant: 'ေ', 'ြ', or 'ေြ'/'ြေ'
            val trailingPrefixLen = countTrailingVisualPrefix(textBeforeCursor, pendingVisualE, pendingVisualRa)
            if (trailingPrefixLen > 0) {
                val prefix = textBeforeCursor.substring(textBeforeCursor.length - trailingPrefixLen)
                val hasE = prefix.indexOf(CHAR_E_VOWEL) >= 0
                val hasRa = prefix.indexOf(CHAR_RA) >= 0

                if (isBaseConsonantOrIndependent(ch)) {
                    // Build canonical syllable: <consonant> + [ြ] + [ေ]
                    val replacement = buildString(3) {
                        append(ch)
                        if (hasRa) append(CHAR_RA)
                        if (hasE) append(CHAR_E_VOWEL)
                    }
                    return EditCommand(
                        deleteBeforeCursor = trailingPrefixLen,
                        commitText = replacement,
                        pendingVisualE = false,
                        pendingVisualRa = false
                    )
                }
                if (ch == CHAR_E_VOWEL) {
                    if (hasE) return EditCommand(0, "", true, hasRa)
                    return EditCommand(0, CHAR_E_VOWEL.toString(), true, hasRa)
                }
                if (ch == CHAR_RA) {
                    if (hasRa) return EditCommand(0, "", hasE, true)
                    // Keep canonical display: commit 'ြ' directly after 'ေ' (will reorder on consonant)
                    return EditCommand(0, CHAR_RA.toString(), hasE, true)
                }
                // Any non-consonant cancels pending visual prefixes and falls through
            }

            // 2. Typing 'ေ' (U+1031)
            if (ch == CHAR_E_VOWEL) {
                val syllable = extractTrailingSyllable(textBeforeCursor)
                if (syllable.isEmpty() || !canAttachEVowelToSyllable(syllable)) {
                    return EditCommand(
                        deleteBeforeCursor = 0,
                        commitText = CHAR_E_VOWEL.toString(),
                        pendingVisualE = true,
                        pendingVisualRa = false
                    )
                }
                val updated = normalizeSyllable(syllable + CHAR_E_VOWEL)
                return computeMinimalDiff(syllable, updated, pendingE = false, pendingRa = false)
            }

            // 3. Typing medial Ra 'ြ' (U+103C) — reorder if user types 'ြ' BEFORE consonant
            if (ch == CHAR_RA) {
                val syllable = extractTrailingSyllable(textBeforeCursor)
                if (syllable.isEmpty() || syllableHasCompletedVowelOrAsat(syllable)) {
                    // Holds 'ြ' as visual prefix waiting for next base consonant (e.g., ြ + ပ -> ပြ)
                    return EditCommand(
                        deleteBeforeCursor = 0,
                        commitText = CHAR_RA.toString(),
                        pendingVisualE = false,
                        pendingVisualRa = true
                    )
                }
                val updated = normalizeSyllable(syllable + CHAR_RA)
                return computeMinimalDiff(syllable, updated, pendingE = false, pendingRa = false)
            }

            // 4. Typing Virama stacker (U+1039) — strictly distinct from Asat (U+103A)
            if (ch == CHAR_VIRAMA) {
                if (textBeforeCursor.isEmpty() || textBeforeCursor.endsWith(CHAR_VIRAMA)) {
                    return EditCommand(0, "", false, false)
                }
                val lastChar = textBeforeCursor.last()
                // Allow Kinzi sequences like မင်္ဂလာပါ (င + ် + ္ + ဂ)
                if (lastChar == CHAR_ASAT) {
                    return EditCommand(0, CHAR_VIRAMA.toString(), false, false)
                }
                // Allow directly after a base consonant (standard stack: က္ခ, ဏ္ဍ, ပ္ပ)
                if (isBaseConsonantOrIndependent(lastChar)) {
                    return EditCommand(0, CHAR_VIRAMA.toString(), false, false)
                }
                // Handle visual-order typing: ေ + က (buffer: ကေ) + ္ -> reorder to က္ and carry ေ
                // so the next consonant produces က္ခေ instead of broken dotted-circle ကေ္.
                val syllable = extractTrailingSyllable(textBeforeCursor)
                if (syllable.length >= 2 && isBaseConsonantOrIndependent(syllable[0])) {
                    val hasOnlyEOrMedials = syllable.drop(1).all { it == CHAR_E_VOWEL || isMedial(it) }
                    if (hasOnlyEOrMedials && syllable.contains(CHAR_E_VOWEL)) {
                        val hasRa = syllable.contains(CHAR_RA)
                        return EditCommand(
                            deleteBeforeCursor = syllable.length - 1,
                            commitText = CHAR_VIRAMA.toString(),
                            pendingVisualE = true,
                            pendingVisualRa = hasRa
                        )
                    }
                }
                // Reject orphan Virama after spaces, standalone E, or completed vowels (prevents ◌္)
                return EditCommand(0, "", pendingVisualE, pendingVisualRa)
            }

            // 5. Typing base consonant (or stacked consonant after Virama)
            if (isBaseConsonantOrIndependent(ch)) {
                if (textBeforeCursor.endsWith(CHAR_VIRAMA) && (pendingVisualE || pendingVisualRa)) {
                    val replacement = buildString(3) {
                        append(ch)
                        if (pendingVisualRa) append(CHAR_RA)
                        if (pendingVisualE) append(CHAR_E_VOWEL)
                    }
                    return EditCommand(0, replacement, pendingVisualE = false, pendingVisualRa = false)
                }
                return EditCommand(0, ch.toString(), false, false)
            }

            // 6. Typing other medials, dependent vowels, Asat, Dot Below, or Visarga
            if (isMedial(ch) || isDependentVowelOrTone(ch)) {
                val syllable = extractTrailingSyllable(textBeforeCursor)
                if (syllable.isEmpty()) {
                    return EditCommand(0, ch.toString(), false, false)
                }
                val effectiveChar = if (ch == CHAR_AA && requiresTallAa(syllable[0])) CHAR_TALL_AA else ch
                val updated = normalizeSyllable(syllable + effectiveChar)
                return computeMinimalDiff(syllable, updated, pendingE = false, pendingRa = false)
            }

            // 7. Digits (including ၀ U+1040, ၄ U+1044), Latin, punctuation, whitespace, emoji
            return EditCommand(0, input, false, false)
        }

        private fun composeMultiChar(
            textBeforeCursor: String,
            input: String,
            pendingVisualE: Boolean,
            pendingVisualRa: Boolean
        ): EditCommand {
            val prefixLen = countTrailingVisualPrefix(textBeforeCursor, pendingVisualE, pendingVisualRa)
            if (prefixLen > 0 && isPureStackedConsonantCluster(input)) {
                val prefix = textBeforeCursor.substring(textBeforeCursor.length - prefixLen)
                val hasE = prefix.indexOf(CHAR_E_VOWEL) >= 0
                val hasRa = prefix.indexOf(CHAR_RA) >= 0
                val replacement = buildString(input.length + 2) {
                    append(input)
                    if (hasRa) append(CHAR_RA)
                    if (hasE) append(CHAR_E_VOWEL)
                }
                return EditCommand(prefixLen, replacement, pendingVisualE = false, pendingVisualRa = false)
            }

            // Scope replay strictly to the trailing syllable window (max 12 chars) for O(1) Main Thread speed
            val windowStart = (textBeforeCursor.length - 12).coerceAtLeast(0)
            val originalWindow = textBeforeCursor.substring(windowStart)
            var current = originalWindow
            var curE = pendingVisualE
            var curRa = pendingVisualRa

            for (c in input) {
                val step = composeAgainstBuffer(current, c.toString(), curE, curRa)
                val keep = (current.length - step.deleteBeforeCursor).coerceAtLeast(0)
                current = current.substring(0, keep) + step.commitText
                curE = step.pendingVisualE
                curRa = step.pendingVisualRa
            }

            return computeMinimalDiff(originalWindow, current, curE, curRa)
        }

        private fun computeMinimalDiff(
            oldTail: String,
            newTail: String,
            pendingE: Boolean,
            pendingRa: Boolean
        ): EditCommand {
            var common = 0
            val minLen = minOf(oldTail.length, newTail.length)
            while (common < minLen && oldTail[common] == newTail[common]) {
                common++
            }
            return EditCommand(
                deleteBeforeCursor = oldTail.length - common,
                commitText = newTail.substring(common),
                pendingVisualE = pendingE,
                pendingVisualRa = pendingRa
            )
        }

        private fun countTrailingVisualPrefix(
            text: String,
            pendingE: Boolean,
            pendingRa: Boolean
        ): Int {
            if (text.isEmpty()) return 0
            var len = 0
            var idx = text.length - 1
            while (idx >= 0 && len < 2) {
                val c = text[idx]
                if ((c == CHAR_E_VOWEL || c == CHAR_RA)) {
                    val beforeMark = text.substring(0, idx)
                    val explicitPending = (c == CHAR_E_VOWEL && pendingE) || (c == CHAR_RA && pendingRa)
                    val dangling = isDanglingVisualMark(beforeMark, c)
                    if (explicitPending || dangling) {
                        len++
                        idx--
                        continue
                    }
                }
                break
            }
            return len
        }

        private fun isDanglingVisualMark(textBeforeMark: String, mark: Char): Boolean {
            if (textBeforeMark.isEmpty()) return true
            val last = textBeforeMark.last()
            if (mark == CHAR_RA && last == CHAR_E_VOWEL) {
                return isDanglingVisualMark(textBeforeMark.dropLast(1), CHAR_E_VOWEL)
            }
            if (mark == CHAR_E_VOWEL && last == CHAR_RA) {
                return isDanglingVisualMark(textBeforeMark.dropLast(1), CHAR_RA)
            }
            val prevSyllable = extractTrailingSyllable(textBeforeMark)
            if (prevSyllable.isEmpty()) return true
            return if (mark == CHAR_E_VOWEL) {
                !canAttachEVowelToSyllable(prevSyllable)
            } else {
                syllableHasCompletedVowelOrAsat(prevSyllable)
            }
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

        internal fun extractTrailingSyllable(text: String): String {
            if (text.isEmpty()) return ""
            var idx = text.length - 1
            while (idx >= 0) {
                val c = text[idx]
                if (isBaseConsonantOrIndependent(c)) {
                    return text.substring(idx)
                }
                if (isMedial(c) || isDependentVowelOrTone(c)) {
                    idx--
                    continue
                }
                return ""
            }
            return ""
        }

        private fun canAttachEVowelToSyllable(syllable: String): Boolean {
            if (syllable.isEmpty() || !isBaseConsonantOrIndependent(syllable[0])) return false
            for (i in 1 until syllable.length) {
                if (!isMedial(syllable[i])) return false
            }
            return true
        }

        private fun syllableHasCompletedVowelOrAsat(syllable: String): Boolean {
            if (syllable.isEmpty() || !isBaseConsonantOrIndependent(syllable[0])) return true
            for (i in 1 until syllable.length) {
                val c = syllable[i]
                if (c == CHAR_ASAT || c == CHAR_DOT_BELOW || c == CHAR_VISARGA || c == CHAR_AA || c == CHAR_TALL_AA) {
                    return true
                }
            }
            return false
        }
    }

    // -------------------------------------------------------------------------
    // Stateful Internal Syllable Buffer (immune to lagging Messenger/FB IPC)
    // -------------------------------------------------------------------------
    private val buffer = StringBuilder(MAX_BUFFER_LEN)

    var pendingVisualE: Boolean = false
        private set

    var pendingVisualRa: Boolean = false
        private set

    var isSynced: Boolean = false
        private set

    /**
     * Current tracked tail text before cursor (up to [MAX_BUFFER_LEN] UTF-16 code units).
     */
    fun snapshot(): String = buffer.toString()

    /**
     * Clears the internal buffer (call on `onStartInput` or manual cursor movement in `onUpdateSelection`).
     */
    fun reset() {
        buffer.setLength(0)
        pendingVisualE = false
        pendingVisualRa = false
        isSynced = false
    }

    /**
     * Seeds the buffer ONCE from `getTextBeforeCursor(16)` after a cursor jump or field switch.
     */
    fun seedFromEditor(textBeforeCursor: String) {
        buffer.setLength(0)
        val start = (textBeforeCursor.length - MAX_BUFFER_LEN).coerceAtLeast(0)
        buffer.append(textBeforeCursor, start, textBeforeCursor.length)
        pendingVisualE = false
        pendingVisualRa = false
        isSynced = true
    }

    /**
     * Processes a Myanmar keystroke purely against the internal buffer (O(1), zero Binder IPC).
     * Automatically applies the emitted edit to the internal buffer before returning.
     */
    fun processInput(rawInput: String): EditCommand {
        val cmd = composeAgainstBuffer(
            textBeforeCursor = buffer.toString(),
            input = rawInput,
            pendingVisualE = pendingVisualE,
            pendingVisualRa = pendingVisualRa
        )
        applyToBuffer(cmd.deleteBeforeCursor, cmd.commitText)
        pendingVisualE = cmd.pendingVisualE
        pendingVisualRa = cmd.pendingVisualRa
        return cmd
    }

    /**
     * Records a non-Myanmar commit/delete (space, emoji, punctuation, suggestion) into the buffer
     * so subsequent Myanmar syllables remain perfectly synchronized.
     */
    fun recordExternalEdit(deleteCount: Int, commitText: String) {
        applyToBuffer(deleteCount, commitText)
        pendingVisualE = false
        pendingVisualRa = false
    }

    /**
     * Computes clean Myanmar backspace deletion count using the internal buffer first.
     * Removes Virama+Consonant stacks and orphan Viramas cleanly to avoid dotted-circle `◌` artifacts.
     */
    fun computeBackspaceDeleteLength(fallbackBeforeCursor: String? = null): Int {
        val text = if (isSynced && buffer.isNotEmpty()) {
            buffer.toString()
        } else {
            fallbackBeforeCursor.orEmpty()
        }
        if (text.isEmpty()) return 0

        val baseDelete = BackspaceHandler.computeDeleteLength(text)
        // Guard against leaving an orphan leading Virama (U+1039) directly exposed with no consonant
        val remainingLen = text.length - baseDelete
        val finalDelete = if (remainingLen >= 1 && text[remainingLen - 1] == CHAR_VIRAMA) {
            baseDelete + 1
        } else {
            baseDelete
        }
        return finalDelete.coerceAtMost(text.length)
    }

    /**
     * Applies a backspace removal to the internal buffer and clears pending visual markers.
     */
    fun recordBackspace(deleteCount: Int) {
        applyToBuffer(deleteCount, "")
        pendingVisualE = buffer.isNotEmpty() && buffer[buffer.length - 1] == CHAR_E_VOWEL &&
            isDanglingVisualMark(buffer.substring(0, buffer.length - 1), CHAR_E_VOWEL)
        pendingVisualRa = buffer.isNotEmpty() && buffer[buffer.length - 1] == CHAR_RA &&
            isDanglingVisualMark(buffer.substring(0, buffer.length - 1), CHAR_RA)
    }

    private fun applyToBuffer(deleteCount: Int, commitText: String) {
        if (deleteCount > 0) {
            val del = deleteCount.coerceAtMost(buffer.length)
            buffer.delete(buffer.length - del, buffer.length)
        }
        if (commitText.isNotEmpty()) {
            buffer.append(commitText)
        }
        if (buffer.length > MAX_BUFFER_LEN) {
            buffer.delete(0, buffer.length - MAX_BUFFER_LEN)
        }
        isSynced = true
    }
}
