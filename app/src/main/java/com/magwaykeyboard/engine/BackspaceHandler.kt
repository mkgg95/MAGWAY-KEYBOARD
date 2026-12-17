package com.magwaykeyboard.engine

import java.text.BreakIterator
import java.util.Locale

/**
 * Handles smart Backspace deletion for Myanmar Unicode syllables, stacked consonants (Virama),
 * and multi-codepoint Emoji grapheme clusters so broken half-characters or orphan Viramas never remain.
 */
object BackspaceHandler {

    /**
     * Returns the number of UTF-16 code units to delete before the cursor.
     */
    fun computeDeleteLength(textBeforeCursor: String): Int {
        if (textBeforeCursor.isEmpty()) return 0

        val len = textBeforeCursor.length
        val lastChar = textBeforeCursor[len - 1]

        // 1. If the character before cursor is a low surrogate (Emoji / supplementary char),
        // delete the entire grapheme cluster (handles ZWJ families, flags, skin tones).
        if (Character.isLowSurrogate(lastChar) || isEmojiJoinerOrVariation(lastChar)) {
            return graphemeClusterLengthAtEnd(textBeforeCursor)
        }

        // 2. If cursor is right after a stacked consonant (Base + Virama + Consonant),
        // e.g. "က္ခ" -> deleting 'ခ' should also delete the Virama '္' so orphan "က္" isn't left dangling!
        if (UnicodeComposer.isBaseConsonantOrIndependent(lastChar) && len >= 2) {
            val prevChar = textBeforeCursor[len - 2]
            if (prevChar == UnicodeComposer.CHAR_VIRAMA) {
                return 2
            }
        }

        // 3. If cursor somehow sits right after an orphan Virama '္', delete it cleanly
        if (lastChar == UnicodeComposer.CHAR_VIRAMA) {
            return 1
        }

        // 4. For normal Myanmar combining marks or consonants, delete 1 UTF-16 unit (1 codepoint in BMP)
        return 1
    }

    private fun isEmojiJoinerOrVariation(c: Char): Boolean {
        return c == '\u200D' || c == '\uFE0F' || c == '\uFE0E' || c == '\u20E3'
    }

    private fun graphemeClusterLengthAtEnd(text: String): Int {
        val iterator = BreakIterator.getCharacterInstance(Locale.ROOT)
        iterator.setText(text)
        val end = iterator.last()
        val prev = iterator.previous()
        return if (prev != BreakIterator.DONE && end > prev) {
            end - prev
        } else if (text.length >= 2 && Character.isLowSurrogate(text.last()) &&
            Character.isHighSurrogate(text[text.length - 2])
        ) {
            2
        } else {
            1
        }
    }
}
