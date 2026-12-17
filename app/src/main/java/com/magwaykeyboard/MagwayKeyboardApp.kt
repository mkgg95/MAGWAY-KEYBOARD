package com.magwaykeyboard

import android.app.Application
import com.magwaykeyboard.data.ClipboardRepository
import com.magwaykeyboard.data.MagwayDatabase
import com.magwaykeyboard.settings.SettingsRepository
import com.magwaykeyboard.suggestion.MyanmarDictionary
import com.magwaykeyboard.suggestion.PersonalDictionary
import com.magwaykeyboard.suggestion.SuggestionEngine
import com.magwaykeyboard.theme.ThemeRepository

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
