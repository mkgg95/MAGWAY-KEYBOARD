package com.magway.keyboard.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CustomThemeEntity::class,
        PersonalWordEntity::class,
        ClipboardEntryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MagwayDatabase : RoomDatabase() {
    abstract fun customThemeDao(): CustomThemeDao
    abstract fun personalWordDao(): PersonalWordDao
    abstract fun clipboardDao(): ClipboardDao

    companion object {
        @Volatile
        private var INSTANCE: MagwayDatabase? = null

        fun getInstance(context: Context): MagwayDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MagwayDatabase::class.java,
                    "magway_keyboard.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
