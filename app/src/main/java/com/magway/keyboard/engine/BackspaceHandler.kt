package com.magway.keyboard.engine

/**
 * Smart Backspace support for Myanmar Unicode stacks and Unicode emoji grapheme clusters.
 *
 * The returned value is a UTF-16 code-unit count, matching InputConnection.deleteSurroundingText().
 * Java BreakIterator is intentionally avoided because several JDK implementations split regional
 * indicator flag pairs and newer emoji sequences into separate characters.
 */
object BackspaceHandler {

    fun computeDeleteLength(textBeforeCursor: String): Int {
        if (textBeforeCursor.isEmpty()) return 0

        val lastChar = textBeforeCursor.last()

        // Emoji and supplementary characters must be deleted as a complete grapheme cluster.
        if (Character.isLowSurrogate(lastChar) || isEmojiJoinerOrVariation(lastChar)) {
            return graphemeClusterLengthAtEnd(textBeforeCursor)
        }

        // Base + Virama + stacked consonant: remove the stacker and the final consonant together.
        if (UnicodeComposer.isBaseConsonantOrIndependent(lastChar) && textBeforeCursor.length >= 2) {
            if (textBeforeCursor[textBeforeCursor.lastIndex - 1] == UnicodeComposer.CHAR_VIRAMA) {
                return 2
            }
        }

        // Do not leave an orphan Virama behind.
        if (lastChar == UnicodeComposer.CHAR_VIRAMA) return 1

        // Myanmar BMP combining marks are handled by the composer/controller's syllable logic.
        return 1
    }

    private fun isEmojiJoinerOrVariation(c: Char): Boolean =
        c == '\u200D' || c == '\uFE0F' || c == '\uFE0E' || c == '\u20E3'

    /**
     * Finds the final extended-pictographic-like cluster, including:
     * - surrogate-pair emoji,
     * - regional-indicator flags (two code points),
     * - skin-tone modifiers,
     * - variation selectors and keycap marks,
     * - emoji ZWJ sequences and tag sequences.
     *
     * This is a focused keyboard deletion routine, not a general Unicode segmentation library.
     */
    private fun graphemeClusterLengthAtEnd(text: String): Int {
        var start = previousCodePointStart(text, text.length)
        var current = codePointAt(text, start)

        while (start > 0) {
            val previousStart = previousCodePointStart(text, start)
            val previous = codePointAt(text, previousStart)

            when {
                // Extend characters belong to the preceding base (skin tone, VS, keycap, tags,
                // and Unicode combining marks).
                isExtend(current) -> {
                    start = previousStart
                    current = previous
                }

                // A ZWJ connects the code point before it to the cluster already being deleted.
                current == ZERO_WIDTH_JOINER -> {
                    start = previousStart
                    current = previous
                }

                previous == ZERO_WIDTH_JOINER -> {
                    start = previousStart
                    current = previous
                }

                // Regional indicators form flags in pairs. Delete only the final pair if a string
                // contains multiple flags consecutively.
                isRegionalIndicator(current) && isRegionalIndicator(previous) -> {
                    start = previousStart
                    break
                }

                else -> break
            }
        }

        return (text.length - start).coerceAtLeast(1)
    }

    private fun previousCodePointStart(text: String, endExclusive: Int): Int {
        if (endExclusive <= 0) return 0
        val last = text[endExclusive - 1]
        return if (
            Character.isLowSurrogate(last) &&
            endExclusive >= 2 &&
            Character.isHighSurrogate(text[endExclusive - 2])
        ) {
            endExclusive - 2
        } else {
            endExclusive - 1
        }
    }

    private fun codePointAt(text: String, index: Int): Int =
        Character.codePointAt(text, index)

    private fun isRegionalIndicator(codePoint: Int): Boolean =
        codePoint in 0x1F1E6..0x1F1FF

    private fun isExtend(codePoint: Int): Boolean {
        val type = Character.getType(codePoint)
        return codePoint in 0x1F3FB..0x1F3FF || // Emoji skin-tone modifiers
            codePoint == 0xFE0E || codePoint == 0xFE0F || // Variation selectors
            codePoint == 0x20E3 || // Keycap enclosing mark
            codePoint in 0xE0020..0xE007F || // Emoji tag sequences
            type == Character.NON_SPACING_MARK.toInt() ||
            type == Character.COMBINING_SPACING_MARK.toInt() ||
            type == Character.ENCLOSING_MARK.toInt()
    }

    private const val ZERO_WIDTH_JOINER = 0x200D
}
