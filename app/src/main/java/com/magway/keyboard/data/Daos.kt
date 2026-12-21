package com.magway.keyboard.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomThemeDao {
    @Query("SELECT * FROM custom_themes ORDER BY updatedAt DESC")
    fun getAllCustomThemes(): Flow<List<CustomThemeEntity>>

    @Query("SELECT * FROM custom_themes WHERE id = :id LIMIT 1")
    suspend fun getThemeById(id: String): CustomThemeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTheme(theme: CustomThemeEntity)

    @Query("UPDATE custom_themes SET name = :newName, updatedAt = :updatedAt WHERE id = :id")
    suspend fun renameTheme(id: String, newName: String, updatedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM custom_themes WHERE id = :id")
    suspend fun deleteThemeById(id: String)
}

@Dao
interface PersonalWordDao {
    @Query("SELECT * FROM personal_dictionary ORDER BY frequency DESC, createdAt DESC")
    fun getAllWords(): Flow<List<PersonalWordEntity>>

    @Query("SELECT * FROM personal_dictionary ORDER BY frequency DESC")
    suspend fun getAllWordsOnce(): List<PersonalWordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWord(entity: PersonalWordEntity)

    @Query("UPDATE personal_dictionary SET word = :newWord, shortcut = :shortcut WHERE id = :id")
    suspend fun updateWord(id: Int, newWord: String, shortcut: String)

    @Query("DELETE FROM personal_dictionary WHERE id = :id")
    suspend fun deleteWordById(id: Int)
}

@Dao
interface ClipboardDao {
    @Query("SELECT * FROM clipboard_history ORDER BY pinned DESC, createdAt DESC LIMIT 25")
    fun getRecentEntries(): Flow<List<ClipboardEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: ClipboardEntryEntity)

    @Query("DELETE FROM clipboard_history WHERE content = :content")
    suspend fun deleteByContent(content: String)

    @Query("DELETE FROM clipboard_history WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("UPDATE clipboard_history SET pinned = :pinned WHERE id = :id")
    suspend fun setPinned(id: Int, pinned: Boolean)

    @Query("DELETE FROM clipboard_history WHERE pinned = 0")
    suspend fun clearUnpinned()

    @Query("DELETE FROM clipboard_history")
    suspend fun clearAll()
}
