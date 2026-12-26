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

    private val commonEnglishWords: List<String> = listOf(
        "the", "that", "this", "there", "their", "they", "them", "then", "than", "thank", "thanks", "think", "time", "today", "tomorrow", "together", "tell", "talk", "take", "true", "try",
        "and", "are", "about", "after", "again", "all", "also", "always", "already", "another", "answer", "around", "ask", "awesome", "any", "away",
        "you", "your", "yes", "yeah", "yesterday", "yet", "young", "year",
        "for", "from", "friend", "friends", "fine", "feel", "find", "first", "free", "food", "fun", "fast", "family",
        "have", "has", "had", "hello", "hey", "hi", "help", "home", "hope", "happy", "how", "hear", "here", "heart", "hour", "house",
        "with", "will", "would", "what", "when", "where", "which", "who", "why", "work", "want", "well", "week", "welcome", "wait", "watch", "water", "weather", "world", "word", "write",
        "good", "great", "going", "got", "give", "glad", "game", "girl", "go", "get", "morning", "night", "afternoon", "evening",
        "please", "perfect", "phone", "photo", "plan", "people", "place", "pretty", "problem", "play", "post", "part", "pay",
        "sorry", "sure", "see", "soon", "send", "say", "said", "same", "save", "share", "sleep", "smile", "some", "something", "still", "start", "stop", "stay", "story", "sweet", "school",
        "love", "like", "let", "look", "live", "life", "late", "later", "learn", "light", "little", "long", "last", "laugh",
        "can", "come", "call", "chat", "check", "cool", "could", "care", "close", "clean", "clear",
        "make", "maybe", "meet", "message", "miss", "more", "most", "much", "music", "myanmar", "magway", "many", "money", "mom", "man",
        "need", "new", "nice", "next", "name", "near", "never", "now", "number", "no", "not",
        "okay", "ok", "open", "only", "other", "our", "out", "over", "one", "on", "of",
        "really", "ready", "right", "read", "remember", "reply", "rain", "room", "run",
        "just", "join", "job", "know", "keep", "kind", "key", "keyboard",
        "busy", "back", "best", "better", "been", "because", "before", "big", "buy", "but", "bye", "boy", "book",
        "doing", "done", "don't", "day", "dear", "did", "down", "do", "drink", "dream",
        "eat", "enjoy", "every", "everything", "everyone", "easy", "end",
        "very", "video", "visit", "use", "update", "understand", "up", "us", "to", "in", "is", "it", "if", "me", "my", "we", "he", "she", "so", "be", "by", "at", "as"
    ).distinct()

    private val englishPrefixBuckets: Map<Char, List<String>> = commonEnglishWords.groupBy { it[0] }

    private val myanmarNextWords: Map<String, List<String>> = mapOf(
        "မင်္ဂလာပါ" to listOf("နေကောင်းလား", "ခင်ဗျာ", "ရှင့်", "အားလုံးပဲ"),
        "နေကောင်းလား" to listOf("ဗျ", "ရှင့်", "မိတ်ဆွေ", "အဆင်ပြေလား"),
        "ကျေးဇူး" to listOf("တင်ပါတယ်", "အများကြီးတင်ပါတယ်", "ပါပဲ"),
        "ကျေးဇူးတင်ပါတယ်" to listOf("ခင်ဗျာ", "ရှင့်", "အများကြီး"),
        "ဟုတ်ကဲ့" to listOf("နားလည်ပါပြီ", "ကျေးဇူးပါ", "ရပါတယ်", "လုပ်ပေးမယ်"),
        "တောင်းပန်ပါတယ်" to listOf("နော်", "ခင်ဗျာ", "ရှင့်", "နောက်ကျသွားလို့"),
        "ဘယ်မှာလဲ" to listOf("အခု", "အိမ်မှာလား", "ရောက်ပြီလား"),
        "ဘာလုပ်နေလဲ" to listOf("အခု", "အားလား", "ထမင်းစားပြီးပြီလား"),
        "ထမင်း" to listOf("စားပြီးပြီလား", "စားမယ်", "စားနေတယ်"),
        "အဆင်ပြေ" to listOf("ပါတယ်", "လား", "သွားပါပြီ"),
        "မကြာခင်" to listOf("တွေ့မယ်နော်", "ရောက်မယ်", "ပြန်လာမယ်"),
        "အိမ်" to listOf("ပြန်ရောက်ပြီ", "မှာရှိတယ်", "သွားမယ်")
    )

    private val englishNextWords: Map<String, List<String>> = mapOf(
        "hello" to listOf("how", "there", "friend", "everyone"),
        "hi" to listOf("there", "how", "friend"),
        "how" to listOf("are", "is", "was", "about"),
        "are" to listOf("you", "we", "they"),
        "thank" to listOf("you", "god"),
        "thanks" to listOf("for", "a lot", "again"),
        "good" to listOf("morning", "night", "afternoon", "job"),
        "see" to listOf("you", "soon", "tomorrow"),
        "i" to listOf("am", "will", "love", "think", "need"),
        "i'm" to listOf("fine", "good", "busy", "coming", "sorry"),
        "on" to listOf("my", "the", "time"),
        "have" to listOf("a", "to", "you", "fun"),
        "what" to listOf("are", "is", "time", "about"),
        "where" to listOf("are", "is", "did")
    )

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
     * Extracts the previous completed word right before trailing whitespace (for next-word prediction).
     */
    fun extractPreviousWord(textBeforeCursor: String): String {
        if (textBeforeCursor.isEmpty() || !textBeforeCursor.last().isWhitespace()) return ""
        val trimmed = textBeforeCursor.trimEnd()
        if (trimmed.isEmpty()) return ""
        return extractCurrentToken(trimmed)
    }

    /**
     * Returns real offline dictionary, spell-check normalization, and personal-dictionary suggestions for [token].
     */
    fun suggest(
        token: String,
        isSensitiveField: Boolean,
        suggestionLanguage: String = "my",
        spellCheckingEnabled: Boolean = true,
        limit: Int = 5
    ): List<String> {
        if (isSensitiveField || token.isBlank()) return emptyList()

        val results = LinkedHashSet<String>()
        val includeMyanmar = suggestionLanguage == "my" || suggestionLanguage == "both" || suggestionLanguage == "auto"
        val includeEnglish = suggestionLanguage == "en" || suggestionLanguage == "both" || suggestionLanguage == "auto"

        // 0. Spell-check canonical Myanmar ordering candidate if token is non-canonical
        if (spellCheckingEnabled && token.any { it in '\u1000'..'\u109F' }) {
            val normalized = UnicodeComposer.normalizeMyanmarText(token)
            if (normalized != token && normalized.isNotBlank()) {
                results.add(normalized)
            }
        }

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
        val isLatin = token.all { it in 'a'..'z' || it in 'A'..'Z' || it == '\'' }
        if (includeMyanmar && !isLatin && results.size < limit) {
            val dictMatches = myanmarDictionary.searchPrefix(token, limit = limit)
            for (w in dictMatches) {
                results.add(w)
                if (results.size >= limit) break
            }
        }

        // 3. Built-in lightweight English prefix suggestions (first-char bucketed)
        if ((includeEnglish || isLatin) && isLatin && results.size < limit) {
            val lower = token.lowercase()
            val capitalizeFirst = token[0].isUpperCase()
            val bucket = englishPrefixBuckets[lower[0]].orEmpty()
            for (w in bucket) {
                if (w.startsWith(lower) && w != lower) {
                    val formatted = if (capitalizeFirst) w.replaceFirstChar { it.uppercase() } else w
                    results.add(formatted)
                    if (results.size >= limit) break
                }
            }
        }

        return results.toList().take(limit)
    }

    /**
     * Suggests natural next words right after the user inserts a space following a known word.
     */
    fun suggestNextWords(
        textBeforeCursor: String,
        isSensitiveField: Boolean,
        suggestionLanguage: String = "my",
        limit: Int = 4
    ): List<String> {
        if (isSensitiveField) return emptyList()
        val prev = extractPreviousWord(textBeforeCursor)
        if (prev.isEmpty()) return emptyList()

        val includeMyanmar = suggestionLanguage == "my" || suggestionLanguage == "both" || suggestionLanguage == "auto"
        val includeEnglish = suggestionLanguage == "en" || suggestionLanguage == "both" || suggestionLanguage == "auto"

        val candidates = mutableListOf<String>()
        if (includeMyanmar) {
            myanmarNextWords[prev]?.let { candidates.addAll(it) }
        }
        if (includeEnglish) {
            englishNextWords[prev.lowercase()]?.let { candidates.addAll(it) }
        }
        return candidates.distinct().take(limit)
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

    /**
     * Matches a Gboard-style glide/swipe gesture path (ordered list of hovered key outputs,
     * with consecutive repeats collapsed) against offline English, Myanmar, and personal dictionaries.
     */
    fun matchGlidePath(
        pathKeys: List<String>,
        isMyanmarScript: Boolean,
        isSensitiveField: Boolean,
        limit: Int = 4,
        isCancelled: () -> Boolean = { false }
    ): List<String> {
        if (isSensitiveField || pathKeys.size < 2 || isCancelled()) return emptyList()
        val collapsed = mutableListOf<String>()
        for (raw in pathKeys) {
            val k = raw.lowercase()
            if (k.isBlank()) continue
            if (collapsed.lastOrNull() != k) collapsed.add(k)
        }
        if (collapsed.size < 2 || isCancelled()) return emptyList()

        val firstKey = collapsed.first()
        val firstChar = foldGlideChar(firstKey[0], isMyanmarScript)

        val pool = LinkedHashSet<String>()
        for (entry in personalWordsCache) {
            if (entry.word.length >= 2) pool.add(entry.word)
        }
        if (isMyanmarScript) {
            pool.addAll(myanmarDictionary.allWords())
            pool.addAll(myanmarNextWords.keys)
        } else {
            val bucket = englishPrefixBuckets[firstChar]
            if (bucket != null) pool.addAll(bucket) else pool.addAll(commonEnglishWords)
        }

        return matchFromPool(
            collapsed = collapsed,
            pool = pool,
            isMyanmarScript = isMyanmarScript,
            limit = limit,
            isCancelled = isCancelled
        )
    }

    companion object {
        internal fun matchFromPool(
            collapsed: List<String>,
            pool: Collection<String>,
            isMyanmarScript: Boolean,
            limit: Int = 4,
            isCancelled: () -> Boolean = { false }
        ): List<String> {
            if (collapsed.size < 2) return emptyList()
            val firstChar = foldGlideChar(collapsed.first()[0], isMyanmarScript)
            val lastChar = foldGlideChar(collapsed.last().last(), isMyanmarScript)
            val pathString = collapsed.joinToString("").map { foldGlideChar(it, isMyanmarScript) }.joinToString("")
            val collapsedPath = collapseConsecutiveChars(pathString)

            val scored = mutableListOf<Pair<String, Double>>()
            for (candidate in pool) {
                if (isCancelled()) return emptyList()
                val word = candidate.lowercase()
                if (word.length < 2) continue
                val foldedWord = word.map { foldGlideChar(it, isMyanmarScript) }.joinToString("")
                // Endpoints must match first/last key (Gboard glide anchor invariant)
                if (foldedWord.first() != firstChar) continue
                val endMatch = foldedWord.last() == lastChar || (foldedWord.length >= 2 && foldedWord[foldedWord.length - 2] == lastChar)
                if (!endMatch) continue

                // Verify word characters appear in order inside pathString (allowing skipped glide-over letters)
                val compressedWord = collapseConsecutiveChars(foldedWord)
                val matchedInPath = countOrderedSubsequenceMatches(compressedWord, pathString)
                val wordCoverage = matchedInPath.toDouble() / compressedWord.length.toDouble()
                if (wordCoverage < 0.72) continue

                val lengthPenalty = kotlin.math.abs(pathString.length - compressedWord.length).toDouble() * 0.08
                val exactEndBonus = if (foldedWord.last() == lastChar) 0.28 else 0.0
                val exactMatchBonus = if (compressedWord == collapsedPath) 0.35 else 0.0
                val score = wordCoverage * 1.6 + exactEndBonus + exactMatchBonus - lengthPenalty
                scored.add(candidate to score)
            }

            if (isCancelled()) return emptyList()
            if (scored.isEmpty() && !isMyanmarScript) {
                return listOf(collapsed.joinToString(""))
            }
            return scored
                .sortedByDescending { it.second }
                .map { it.first }
                .distinct()
                .take(limit)
        }

        private fun foldGlideChar(ch: Char, isMyanmarScript: Boolean): Char =
            if (isMyanmarScript && ch == '\u102B') '\u102C' else ch

        private fun collapseConsecutiveChars(text: String): String {
            if (text.length <= 1) return text
            val sb = StringBuilder(text.length)
            var prev = '\u0000'
            for (c in text) {
                if (c != prev) {
                    sb.append(c)
                    prev = c
                }
            }
            return sb.toString()
        }

        private fun countOrderedSubsequenceMatches(target: String, source: String): Int {
            if (target.isEmpty() || source.isEmpty()) return 0
            val m = target.length
            val n = source.length
            var prev = IntArray(n + 1)
            var curr = IntArray(n + 1)
            for (i in 1..m) {
                val tc = target[i - 1]
                curr[0] = 0
                for (j in 1..n) {
                    curr[j] = if (tc == source[j - 1]) {
                        prev[j - 1] + 1
                    } else {
                        maxOf(prev[j], curr[j - 1])
                    }
                }
                val tmp = prev
                prev = curr
                curr = tmp
            }
            return prev[n]
        }
    }
}
