package com.magway.keyboard

import android.app.Application
import com.magway.keyboard.data.ClipboardRepository
import com.magway.keyboard.data.MagwayDatabase
import com.magway.keyboard.settings.SettingsRepository
import com.magway.keyboard.suggestion.MyanmarDictionary
import com.magway.keyboard.suggestion.PersonalDictionary
import com.magway.keyboard.suggestion.SuggestionEngine
import com.magway.keyboard.theme.ThemeRepository

class MagwayKeyboardApp : Application() {

    val database: MagwayDatabase by lazy { MagwayDatabase.getInstance(this) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }
    val themeRepository: ThemeRepository by lazy {
        ThemeRepository(this, database.customThemeDao(), settingsRepository)
    }
    val personalDictionary: PersonalDictionary by lazy {
        PersonalDictionary(database.personalWordDao())
    }
    val myanmarDictionary: MyanmarDictionary by lazy {
        MyanmarDictionary(this)
    }
    val suggestionEngine: SuggestionEngine by lazy {
        SuggestionEngine(myanmarDictionary, personalDictionary)
    }
    val clipboardRepository: ClipboardRepository by lazy {
        ClipboardRepository(database.clipboardDao())
    }
}
