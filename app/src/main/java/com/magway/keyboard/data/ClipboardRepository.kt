package com.magway.keyboard.data

import kotlinx.coroutines.flow.Flow

class ClipboardRepository(private val clipboardDao: ClipboardDao) {

    val recentEntriesFlow: Flow<List<ClipboardEntryEntity>> = clipboardDao.getRecentEntries()

    suspend fun saveClip(text: String, isSensitiveField: Boolean, enabled: Boolean) {
        if (!enabled || isSensitiveField) return
        val trimmed = text.trim()
        if (trimmed.isEmpty() || trimmed.length > 2000) return
        // Basic heuristic filter to avoid persisting obvious card numbers or OTPs
        if (looksSensitive(trimmed)) return

        clipboardDao.deleteByContent(trimmed)
        clipboardDao.insertEntry(ClipboardEntryEntity(content = trimmed))
    }

    suspend fun deleteEntry(id: Int) = clipboardDao.deleteById(id)

    suspend fun togglePinned(id: Int, currentlyPinned: Boolean) {
        clipboardDao.setPinned(id, !currentlyPinned)
    }

    suspend fun clearAll() = clipboardDao.clearAll()

    suspend fun clearUnpinned() = clipboardDao.clearUnpinned()

    private fun looksSensitive(text: String): Boolean {
        val digitsOnly = text.filter { it.isDigit() }
        // Credit card / long numeric token heuristic (13-19 digits with minimal letters)
        if (digitsOnly.length in 13..19 && text.count { it.isLetter() } == 0) {
            return true
        }
        return false
    }
}
