package com.magway.keyboard.suggestion

import com.magway.keyboard.data.PersonalWordEntity
import com.magway.keyboard.engine.UnicodeComposer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SuggestionEngine(
    private val myanmarDictionary: MyanmarDictionary,
    private val personalDictionary: PersonalDictionary
) {
    @Volatile
    private var personalWordsCache: List<PersonalWordEntity> = emptyList()

    suspend fun initialize() {
        myanmarDictionary.ensureLoaded()
        refreshPersonalWords()
    }

    suspend fun refreshPersonalWords() {
        withContext(Dispatchers.IO) {
            personalWordsCache = personalDictionary.loadAllOnce()
        }
    }

    /**
     * Extracts the active word/token immediately before the cursor.
     */
    fun extractCurrentToken(textBeforeCursor: String): String {
        if (textBeforeCursor.isEmpty()) return ""
        var idx = textBeforeCursor.length - 1
        while (idx >= 0) {
            val c = textBeforeCursor[idx]
            if (c.isWhitespace() || c == '။' || c == '၊' || c == '.' || c == ',' || c == '!' || c == '?') {
                break
            }
            idx--
        }
        return textBeforeCursor.substring(idx + 1)
    }

    /**
     * Returns real offline dictionary & personal-dictionary suggestions for [token].
     * Never returns fake/placeholder suggestions when there is no real match or in sensitive fields.
     */
    fun suggest(token: String, isSensitiveField: Boolean, limit: Int = 5): List<String> {
        if (isSensitiveField || token.isBlank()) return emptyList()

        val results = LinkedHashSet<String>()

        // 1. Personal dictionary exact shortcut or prefix matches get top priority
        for (entry in personalWordsCache) {
            if (entry.shortcut.isNotEmpty() && entry.shortcut.equals(token, ignoreCase = true)) {
                results.add(entry.word)
            } else if (entry.word.startsWith(token, ignoreCase = true)) {
                results.add(entry.word)
            }
            if (results.size >= limit) break
        }

        // 2. Built-in offline Myanmar dictionary prefix matches
        if (results.size < limit) {
            val dictMatches = myanmarDictionary.searchPrefix(token, limit = limit)
            for (w in dictMatches) {
                results.add(w)
                if (results.size >= limit) break
            }
        }

        return results.toList().take(limit)
    }

    /**
     * Safe auto-correction on word boundary (e.g. Space pressed).
     * Only corrects canonical Myanmar mark ordering if a known dictionary word matches after normalization,
     * never altering valid words or touching sensitive/password fields.
     */
    fun autoCorrectWord(word: String, isSensitiveField: Boolean): String? {
        if (isSensitiveField || word.isBlank()) return null
        if (myanmarDictionary.containsWord(word)) return null
        val normalized = UnicodeComposer.normalizeMyanmarText(word)
        if (normalized != word && myanmarDictionary.containsWord(normalized)) {
            return normalized
        }
        return null
    }
}
