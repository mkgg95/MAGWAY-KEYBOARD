package com.magway.keyboard.suggestion

import android.content.Context
import com.magway.keyboard.R
import com.magway.keyboard.data.PersonalWordDao
import com.magway.keyboard.data.PersonalWordEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class PersonalDictionary(private val personalWordDao: PersonalWordDao) {

    val allWordsFlow: Flow<List<PersonalWordEntity>> = personalWordDao.getAllWords()

    suspend fun addWord(word: String, shortcut: String = "") {
        val clean = word.trim()
        if (clean.isNotEmpty()) {
            personalWordDao.insertWord(
                PersonalWordEntity(word = clean, shortcut = shortcut.trim())
            )
        }
    }

    suspend fun updateWord(id: Int, word: String, shortcut: String = "") {
        val clean = word.trim()
        if (clean.isNotEmpty()) {
            personalWordDao.updateWord(id, clean, shortcut.trim())
        }
    }

    suspend fun deleteWord(id: Int) {
        personalWordDao.deleteWordById(id)
    }

    suspend fun loadAllOnce(): List<PersonalWordEntity> = personalWordDao.getAllWordsOnce()
}

class MyanmarDictionary(private val context: Context) {

    private val loadMutex = Mutex()

    @Volatile
    private var loadedWords: List<String> = emptyList()

    @Volatile
    private var wordSet: Set<String> = emptySet()

    @Volatile
    private var prefixBuckets: Map<Char, List<String>> = emptyMap()

    @Volatile
    private var isLoaded = false

    suspend fun ensureLoaded() {
        if (isLoaded) return
        loadMutex.withLock {
            if (isLoaded) return
            withContext(Dispatchers.IO) {
                val words = runCatching {
                    context.resources.openRawResource(R.raw.myanmar_words)
                        .bufferedReader(Charsets.UTF_8)
                        .useLines { lines ->
                            lines.map { it.trim() }
                                .filter { it.isNotEmpty() }
                                .distinct()
                                .toList()
                        }
                }.getOrDefault(emptyList())
                val set = HashSet<String>(words.size * 2)
                val buckets = HashMap<Char, MutableList<String>>()
                for (w in words) {
                    set.add(w)
                    val first = w[0]
                    buckets.getOrPut(first) { ArrayList() }.add(w)
                }
                loadedWords = words
                wordSet = set
                prefixBuckets = buckets
                isLoaded = true
            }
        }
    }

    fun searchPrefix(prefix: String, limit: Int = 6): List<String> {
        if (!isLoaded || prefix.isEmpty() || limit <= 0) return emptyList()
        val bucket = prefixBuckets[prefix[0]] ?: return emptyList()
        val exact = mutableListOf<String>()
        val prefixed = mutableListOf<String>()
        for (word in bucket) {
            if (word == prefix) {
                exact.add(word)
            } else if (word.startsWith(prefix)) {
                prefixed.add(word)
                if (exact.size + prefixed.size >= limit * 2) break
            }
        }
        return (exact + prefixed).take(limit)
    }

    fun containsWord(word: String): Boolean {
        if (!isLoaded || word.isEmpty()) return false
        return wordSet.contains(word)
    }

    fun allWords(): List<String> = if (isLoaded) loadedWords else emptyList()
}
