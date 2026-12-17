package com.magwaykeyboard.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.magwaykeyboard.keyboard.KeyboardLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.magwayDataStore: DataStore<Preferences> by preferencesDataStore(name = "magway_settings")

data class KeyboardSettings(
    val selectedThemeId: String = "liquid_3d_glass",
    val keyboardHeightDp: Float = 258f,
    val keySizeScale: Float = 1.0f,
    val fontSizeSp: Float = 19f,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val vibrationIntensity: Int = 45,
    val suggestionsEnabled: Boolean = true,
    val autoCorrectEnabled: Boolean = false,
    val clipboardHistoryEnabled: Boolean = true,
    val activeLanguage: String = KeyboardLanguage.MYANMAR.code,
    val enabledLanguages: List<String> = KeyboardLanguage.defaultEnabledCodes,
    val japaneseKatakana: Boolean = false,
    val recentEmojis: List<String> = emptyList()
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val SELECTED_THEME_ID = stringPreferencesKey("selected_theme_id")
        val KEYBOARD_HEIGHT_DP = floatPreferencesKey("keyboard_height_dp")
        val KEY_SIZE_SCALE = floatPreferencesKey("key_size_scale")
        val FONT_SIZE_SP = floatPreferencesKey("font_size_sp")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val VIBRATION_INTENSITY = intPreferencesKey("vibration_intensity")
        val SUGGESTIONS_ENABLED = booleanPreferencesKey("suggestions_enabled")
        val AUTO_CORRECT_ENABLED = booleanPreferencesKey("auto_correct_enabled")
        val CLIPBOARD_HISTORY_ENABLED = booleanPreferencesKey("clipboard_history_enabled")
        val ACTIVE_LANGUAGE = stringPreferencesKey("active_language")
        val ENABLED_LANGUAGES = stringPreferencesKey("enabled_languages")
        val JAPANESE_KATAKANA = booleanPreferencesKey("japanese_katakana")
        val RECENT_EMOJIS = stringPreferencesKey("recent_emojis")
    }

    val settingsFlow: Flow<KeyboardSettings> = context.magwayDataStore.data.map { prefs ->
        val recentRaw = prefs[Keys.RECENT_EMOJIS].orEmpty()
        val enabledRaw = prefs[Keys.ENABLED_LANGUAGES]
        val parsedEnabled = if (enabledRaw.isNullOrBlank()) {
            KeyboardLanguage.defaultEnabledCodes
        } else {
            val list = enabledRaw.split(",").map { it.trim() }.filter { it.isNotBlank() }
            if (list.contains(KeyboardLanguage.MYANMAR.code)) list else listOf(KeyboardLanguage.MYANMAR.code) + list
        }

        val activeRaw = prefs[Keys.ACTIVE_LANGUAGE] ?: KeyboardLanguage.MYANMAR.code
        val validActive = if (parsedEnabled.contains(activeRaw)) activeRaw else KeyboardLanguage.MYANMAR.code

        KeyboardSettings(
            selectedThemeId = prefs[Keys.SELECTED_THEME_ID] ?: "liquid_3d_glass",
            keyboardHeightDp = prefs[Keys.KEYBOARD_HEIGHT_DP] ?: 258f,
            keySizeScale = prefs[Keys.KEY_SIZE_SCALE] ?: 1.0f,
            fontSizeSp = prefs[Keys.FONT_SIZE_SP] ?: 19f,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            vibrationIntensity = prefs[Keys.VIBRATION_INTENSITY] ?: 45,
            suggestionsEnabled = prefs[Keys.SUGGESTIONS_ENABLED] ?: true,
            autoCorrectEnabled = prefs[Keys.AUTO_CORRECT_ENABLED] ?: false,
            clipboardHistoryEnabled = prefs[Keys.CLIPBOARD_HISTORY_ENABLED] ?: true,
            activeLanguage = validActive,
            enabledLanguages = parsedEnabled,
            japaneseKatakana = prefs[Keys.JAPANESE_KATAKANA] ?: false,
            recentEmojis = if (recentRaw.isBlank()) emptyList() else recentRaw.split("|").filter { it.isNotBlank() }
        )
    }

    suspend fun setSelectedThemeId(themeId: String) {
        context.magwayDataStore.edit { it[Keys.SELECTED_THEME_ID] = themeId }
    }

    suspend fun setKeyboardHeightDp(heightDp: Float) {
        context.magwayDataStore.edit { it[Keys.KEYBOARD_HEIGHT_DP] = heightDp.coerceIn(215f, 325f) }
    }

    suspend fun setKeySizeScale(scale: Float) {
        context.magwayDataStore.edit { it[Keys.KEY_SIZE_SCALE] = scale.coerceIn(0.85f, 1.18f) }
    }

    suspend fun setFontSizeSp(sizeSp: Float) {
        context.magwayDataStore.edit { it[Keys.FONT_SIZE_SP] = sizeSp.coerceIn(15f, 24f) }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setVibrationIntensity(intensity: Int) {
        context.magwayDataStore.edit { it[Keys.VIBRATION_INTENSITY] = intensity.coerceIn(10, 100) }
    }

    suspend fun setSuggestionsEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.SUGGESTIONS_ENABLED] = enabled }
    }

    suspend fun setAutoCorrectEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.AUTO_CORRECT_ENABLED] = enabled }
    }

    suspend fun setClipboardHistoryEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.CLIPBOARD_HISTORY_ENABLED] = enabled }
    }

    suspend fun setActiveLanguage(langCode: String) {
        context.magwayDataStore.edit { it[Keys.ACTIVE_LANGUAGE] = langCode }
    }

    suspend fun setLanguageEnabled(langCode: String, enabled: Boolean) {
        if (langCode == KeyboardLanguage.MYANMAR.code) return // Primary language stays enabled
        context.magwayDataStore.edit { prefs ->
            val current = prefs[Keys.ENABLED_LANGUAGES]
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotBlank() }
                ?.toMutableList()
                ?: KeyboardLanguage.defaultEnabledCodes.toMutableList()

            if (enabled && !current.contains(langCode)) {
                current.add(langCode)
            } else if (!enabled) {
                current.remove(langCode)
            }
            if (!current.contains(KeyboardLanguage.MYANMAR.code)) {
                current.add(0, KeyboardLanguage.MYANMAR.code)
            }
            prefs[Keys.ENABLED_LANGUAGES] = current.joinToString(",")
            if (prefs[Keys.ACTIVE_LANGUAGE] == langCode && !enabled) {
                prefs[Keys.ACTIVE_LANGUAGE] = KeyboardLanguage.MYANMAR.code
            }
        }
    }

    suspend fun setJapaneseKatakana(katakana: Boolean) {
        context.magwayDataStore.edit { it[Keys.JAPANESE_KATAKANA] = katakana }
    }

    suspend fun recordRecentEmoji(emoji: String) {
        context.magwayDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_EMOJIS]?.split("|")?.filter { it.isNotBlank() }.orEmpty()
            val updated = (listOf(emoji) + current.filterNot { it == emoji }).take(24)
            prefs[Keys.RECENT_EMOJIS] = updated.joinToString("|")
        }
    }
}
