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
    val favoriteThemeIds: List<String> = emptyList(),
    // Appearance & Size
    val keyboardHeightDp: Float = 258f,
    val keySizeScale: Float = 1.0f,
    val fontSizeSp: Float = 19f,
    val keyCornerRadiusDp: Float = 12f,
    val keySpacingDp: Float = 4.5f,
    val secondaryLabelSizeSp: Float = 9.5f,
    // Typing Behavior
    val numberRowEnabled: Boolean = false,
    val keyPopupEnabled: Boolean = true,
    val secondaryLabelsEnabled: Boolean = true,
    val longPressDurationMs: Int = 360,
    val autoCapitalizationEnabled: Boolean = true,
    val doubleSpacePeriodEnabled: Boolean = true,
    // Sound & Vibration
    val soundEnabled: Boolean = true,
    val soundVolume: Float = 0.65f,
    val vibrationEnabled: Boolean = true,
    val vibrationIntensity: Int = 45,
    // Suggestions & Predictions
    val suggestionsEnabled: Boolean = true,
    val autoCorrectEnabled: Boolean = false,
    val emojiSuggestionsEnabled: Boolean = true,
    // Clipboard & Emoji
    val clipboardHistoryEnabled: Boolean = true,
    val defaultMyanmarDigits: Boolean = false,
    val defaultEmojiSkinTone: String = "",
    val recentEmojis: List<String> = emptyList(),
    val favoriteEmojis: List<String> = emptyList(),
    // Languages
    val activeLanguage: String = KeyboardLanguage.MYANMAR.code,
    val enabledLanguages: List<String> = KeyboardLanguage.defaultEnabledCodes,
    val japaneseKatakana: Boolean = false,
    // Accessibility
    val highContrastMode: Boolean = false,
    val reducedMotion: Boolean = false
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val SELECTED_THEME_ID = stringPreferencesKey("selected_theme_id")
        val FAVORITE_THEME_IDS = stringPreferencesKey("favorite_theme_ids")
        val KEYBOARD_HEIGHT_DP = floatPreferencesKey("keyboard_height_dp")
        val KEY_SIZE_SCALE = floatPreferencesKey("key_size_scale")
        val FONT_SIZE_SP = floatPreferencesKey("font_size_sp")
        val KEY_CORNER_RADIUS_DP = floatPreferencesKey("key_corner_radius_dp")
        val KEY_SPACING_DP = floatPreferencesKey("key_spacing_dp")
        val SECONDARY_LABEL_SIZE_SP = floatPreferencesKey("secondary_label_size_sp")

        val NUMBER_ROW_ENABLED = booleanPreferencesKey("number_row_enabled")
        val KEY_POPUP_ENABLED = booleanPreferencesKey("key_popup_enabled")
        val SECONDARY_LABELS_ENABLED = booleanPreferencesKey("secondary_labels_enabled")
        val LONG_PRESS_DURATION_MS = intPreferencesKey("long_press_duration_ms")
        val AUTO_CAPITALIZATION_ENABLED = booleanPreferencesKey("auto_capitalization_enabled")
        val DOUBLE_SPACE_PERIOD_ENABLED = booleanPreferencesKey("double_space_period_enabled")

        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val VIBRATION_INTENSITY = intPreferencesKey("vibration_intensity")

        val SUGGESTIONS_ENABLED = booleanPreferencesKey("suggestions_enabled")
        val AUTO_CORRECT_ENABLED = booleanPreferencesKey("auto_correct_enabled")
        val EMOJI_SUGGESTIONS_ENABLED = booleanPreferencesKey("emoji_suggestions_enabled")

        val CLIPBOARD_HISTORY_ENABLED = booleanPreferencesKey("clipboard_history_enabled")
        val DEFAULT_MYANMAR_DIGITS = booleanPreferencesKey("default_myanmar_digits")
        val DEFAULT_EMOJI_SKIN_TONE = stringPreferencesKey("default_emoji_skin_tone")
        val RECENT_EMOJIS = stringPreferencesKey("recent_emojis")
        val FAVORITE_EMOJIS = stringPreferencesKey("favorite_emojis")

        val ACTIVE_LANGUAGE = stringPreferencesKey("active_language")
        val ENABLED_LANGUAGES = stringPreferencesKey("enabled_languages")
        val JAPANESE_KATAKANA = booleanPreferencesKey("japanese_katakana")

        val HIGH_CONTRAST_MODE = booleanPreferencesKey("high_contrast_mode")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
    }

    val settingsFlow: Flow<KeyboardSettings> = context.magwayDataStore.data.map { prefs ->
        val recentRaw = prefs[Keys.RECENT_EMOJIS].orEmpty()
        val favEmojiRaw = prefs[Keys.FAVORITE_EMOJIS].orEmpty()
        val favThemesRaw = prefs[Keys.FAVORITE_THEME_IDS].orEmpty()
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
            favoriteThemeIds = favThemesRaw.split(",").map { it.trim() }.filter { it.isNotBlank() },
            keyboardHeightDp = prefs[Keys.KEYBOARD_HEIGHT_DP] ?: 258f,
            keySizeScale = prefs[Keys.KEY_SIZE_SCALE] ?: 1.0f,
            fontSizeSp = prefs[Keys.FONT_SIZE_SP] ?: 19f,
            keyCornerRadiusDp = prefs[Keys.KEY_CORNER_RADIUS_DP] ?: 12f,
            keySpacingDp = prefs[Keys.KEY_SPACING_DP] ?: 4.5f,
            secondaryLabelSizeSp = prefs[Keys.SECONDARY_LABEL_SIZE_SP] ?: 9.5f,
            numberRowEnabled = prefs[Keys.NUMBER_ROW_ENABLED] ?: false,
            keyPopupEnabled = prefs[Keys.KEY_POPUP_ENABLED] ?: true,
            secondaryLabelsEnabled = prefs[Keys.SECONDARY_LABELS_ENABLED] ?: true,
            longPressDurationMs = prefs[Keys.LONG_PRESS_DURATION_MS] ?: 360,
            autoCapitalizationEnabled = prefs[Keys.AUTO_CAPITALIZATION_ENABLED] ?: true,
            doubleSpacePeriodEnabled = prefs[Keys.DOUBLE_SPACE_PERIOD_ENABLED] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            soundVolume = prefs[Keys.SOUND_VOLUME] ?: 0.65f,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            vibrationIntensity = prefs[Keys.VIBRATION_INTENSITY] ?: 45,
            suggestionsEnabled = prefs[Keys.SUGGESTIONS_ENABLED] ?: true,
            autoCorrectEnabled = prefs[Keys.AUTO_CORRECT_ENABLED] ?: false,
            emojiSuggestionsEnabled = prefs[Keys.EMOJI_SUGGESTIONS_ENABLED] ?: true,
            clipboardHistoryEnabled = prefs[Keys.CLIPBOARD_HISTORY_ENABLED] ?: true,
            defaultMyanmarDigits = prefs[Keys.DEFAULT_MYANMAR_DIGITS] ?: false,
            defaultEmojiSkinTone = prefs[Keys.DEFAULT_EMOJI_SKIN_TONE].orEmpty(),
            recentEmojis = if (recentRaw.isBlank()) emptyList() else recentRaw.split("|").filter { it.isNotBlank() },
            favoriteEmojis = if (favEmojiRaw.isBlank()) emptyList() else favEmojiRaw.split("|").filter { it.isNotBlank() },
            activeLanguage = validActive,
            enabledLanguages = parsedEnabled,
            japaneseKatakana = prefs[Keys.JAPANESE_KATAKANA] ?: false,
            highContrastMode = prefs[Keys.HIGH_CONTRAST_MODE] ?: false,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false
        )
    }

    suspend fun setSelectedThemeId(themeId: String) {
        context.magwayDataStore.edit { it[Keys.SELECTED_THEME_ID] = themeId }
    }

    suspend fun toggleFavoriteTheme(themeId: String) {
        context.magwayDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_THEME_IDS]
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotBlank() }
                ?.toMutableSet()
                ?: mutableSetOf()
            if (!current.add(themeId)) current.remove(themeId)
            prefs[Keys.FAVORITE_THEME_IDS] = current.joinToString(",")
        }
    }

    suspend fun setKeyboardHeightDp(heightDp: Float) {
        context.magwayDataStore.edit { it[Keys.KEYBOARD_HEIGHT_DP] = heightDp.coerceIn(215f, 325f) }
    }

    suspend fun setKeySizeScale(scale: Float) {
        context.magwayDataStore.edit { it[Keys.KEY_SIZE_SCALE] = scale.coerceIn(0.85f, 1.15f) }
    }

    suspend fun setFontSizeSp(sizeSp: Float) {
        context.magwayDataStore.edit { it[Keys.FONT_SIZE_SP] = sizeSp.coerceIn(15f, 24f) }
    }

    suspend fun setKeyCornerRadiusDp(radiusDp: Float) {
        context.magwayDataStore.edit { it[Keys.KEY_CORNER_RADIUS_DP] = radiusDp.coerceIn(4f, 20f) }
    }

    suspend fun setKeySpacingDp(spacingDp: Float) {
        context.magwayDataStore.edit { it[Keys.KEY_SPACING_DP] = spacingDp.coerceIn(2f, 8f) }
    }

    suspend fun setSecondaryLabelSizeSp(sizeSp: Float) {
        context.magwayDataStore.edit { it[Keys.SECONDARY_LABEL_SIZE_SP] = sizeSp.coerceIn(8f, 13f) }
    }

    suspend fun setNumberRowEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.NUMBER_ROW_ENABLED] = enabled }
    }

    suspend fun setKeyPopupEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.KEY_POPUP_ENABLED] = enabled }
    }

    suspend fun setSecondaryLabelsEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.SECONDARY_LABELS_ENABLED] = enabled }
    }

    suspend fun setLongPressDurationMs(durationMs: Int) {
        context.magwayDataStore.edit { it[Keys.LONG_PRESS_DURATION_MS] = durationMs.coerceIn(220, 650) }
    }

    suspend fun setAutoCapitalizationEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.AUTO_CAPITALIZATION_ENABLED] = enabled }
    }

    suspend fun setDoubleSpacePeriodEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.DOUBLE_SPACE_PERIOD_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setSoundVolume(volume: Float) {
        context.magwayDataStore.edit { it[Keys.SOUND_VOLUME] = volume.coerceIn(0.1f, 1.0f) }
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

    suspend fun setEmojiSuggestionsEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.EMOJI_SUGGESTIONS_ENABLED] = enabled }
    }

    suspend fun setClipboardHistoryEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.CLIPBOARD_HISTORY_ENABLED] = enabled }
    }

    suspend fun setDefaultMyanmarDigits(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.DEFAULT_MYANMAR_DIGITS] = enabled }
    }

    suspend fun setDefaultEmojiSkinTone(skinTone: String) {
        context.magwayDataStore.edit { it[Keys.DEFAULT_EMOJI_SKIN_TONE] = skinTone }
    }

    suspend fun setActiveLanguage(langCode: String) {
        context.magwayDataStore.edit { it[Keys.ACTIVE_LANGUAGE] = langCode }
    }

    suspend fun setLanguageEnabled(langCode: String, enabled: Boolean) {
        if (langCode == KeyboardLanguage.MYANMAR.code) return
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

    suspend fun setHighContrastMode(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.HIGH_CONTRAST_MODE] = enabled }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun recordRecentEmoji(emoji: String) {
        context.magwayDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_EMOJIS]?.split("|")?.filter { it.isNotBlank() }.orEmpty()
            val updated = (listOf(emoji) + current.filterNot { it == emoji }).take(24)
            prefs[Keys.RECENT_EMOJIS] = updated.joinToString("|")
        }
    }

    suspend fun toggleFavoriteEmoji(emoji: String) {
        context.magwayDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_EMOJIS]?.split("|")?.filter { it.isNotBlank() }?.toMutableList() ?: mutableListOf()
            if (current.contains(emoji)) current.remove(emoji) else current.add(0, emoji)
            prefs[Keys.FAVORITE_EMOJIS] = current.take(36).joinToString("|")
        }
    }

    suspend fun clearRecentEmojis() {
        context.magwayDataStore.edit { it.remove(Keys.RECENT_EMOJIS) }
    }

    suspend fun resetAppearanceSettings() {
        context.magwayDataStore.edit { prefs ->
            prefs[Keys.KEYBOARD_HEIGHT_DP] = 258f
            prefs[Keys.KEY_SIZE_SCALE] = 1.0f
            prefs[Keys.FONT_SIZE_SP] = 19f
            prefs[Keys.KEY_CORNER_RADIUS_DP] = 12f
            prefs[Keys.KEY_SPACING_DP] = 4.5f
            prefs[Keys.SECONDARY_LABEL_SIZE_SP] = 9.5f
        }
    }

    suspend fun resetTypingSettings() {
        context.magwayDataStore.edit { prefs ->
            prefs[Keys.NUMBER_ROW_ENABLED] = false
            prefs[Keys.KEY_POPUP_ENABLED] = true
            prefs[Keys.SECONDARY_LABELS_ENABLED] = true
            prefs[Keys.LONG_PRESS_DURATION_MS] = 360
            prefs[Keys.AUTO_CAPITALIZATION_ENABLED] = true
            prefs[Keys.DOUBLE_SPACE_PERIOD_ENABLED] = true
            prefs[Keys.SUGGESTIONS_ENABLED] = true
            prefs[Keys.AUTO_CORRECT_ENABLED] = false
            prefs[Keys.EMOJI_SUGGESTIONS_ENABLED] = true
        }
    }

    suspend fun resetAllSettings() {
        context.magwayDataStore.edit { it.clear() }
    }

    suspend fun applySettingsSnapshot(s: KeyboardSettings) {
        context.magwayDataStore.edit { prefs ->
            prefs[Keys.SELECTED_THEME_ID] = s.selectedThemeId
            prefs[Keys.FAVORITE_THEME_IDS] = s.favoriteThemeIds.joinToString(",")
            prefs[Keys.KEYBOARD_HEIGHT_DP] = s.keyboardHeightDp.coerceIn(215f, 325f)
            prefs[Keys.KEY_SIZE_SCALE] = s.keySizeScale.coerceIn(0.85f, 1.15f)
            prefs[Keys.FONT_SIZE_SP] = s.fontSizeSp.coerceIn(15f, 24f)
            prefs[Keys.KEY_CORNER_RADIUS_DP] = s.keyCornerRadiusDp.coerceIn(4f, 20f)
            prefs[Keys.KEY_SPACING_DP] = s.keySpacingDp.coerceIn(2f, 8f)
            prefs[Keys.SECONDARY_LABEL_SIZE_SP] = s.secondaryLabelSizeSp.coerceIn(8f, 13f)
            prefs[Keys.NUMBER_ROW_ENABLED] = s.numberRowEnabled
            prefs[Keys.KEY_POPUP_ENABLED] = s.keyPopupEnabled
            prefs[Keys.SECONDARY_LABELS_ENABLED] = s.secondaryLabelsEnabled
            prefs[Keys.LONG_PRESS_DURATION_MS] = s.longPressDurationMs.coerceIn(220, 650)
            prefs[Keys.AUTO_CAPITALIZATION_ENABLED] = s.autoCapitalizationEnabled
            prefs[Keys.DOUBLE_SPACE_PERIOD_ENABLED] = s.doubleSpacePeriodEnabled
            prefs[Keys.SOUND_ENABLED] = s.soundEnabled
            prefs[Keys.SOUND_VOLUME] = s.soundVolume.coerceIn(0.1f, 1.0f)
            prefs[Keys.VIBRATION_ENABLED] = s.vibrationEnabled
            prefs[Keys.VIBRATION_INTENSITY] = s.vibrationIntensity.coerceIn(10, 100)
            prefs[Keys.SUGGESTIONS_ENABLED] = s.suggestionsEnabled
            prefs[Keys.AUTO_CORRECT_ENABLED] = s.autoCorrectEnabled
            prefs[Keys.EMOJI_SUGGESTIONS_ENABLED] = s.emojiSuggestionsEnabled
            prefs[Keys.CLIPBOARD_HISTORY_ENABLED] = s.clipboardHistoryEnabled
            prefs[Keys.DEFAULT_MYANMAR_DIGITS] = s.defaultMyanmarDigits
            prefs[Keys.DEFAULT_EMOJI_SKIN_TONE] = s.defaultEmojiSkinTone
            prefs[Keys.FAVORITE_EMOJIS] = s.favoriteEmojis.joinToString("|")
            val validLangs = if (s.enabledLanguages.contains(KeyboardLanguage.MYANMAR.code)) {
                s.enabledLanguages
            } else {
                listOf(KeyboardLanguage.MYANMAR.code) + s.enabledLanguages
            }
            prefs[Keys.ENABLED_LANGUAGES] = validLangs.joinToString(",")
            prefs[Keys.ACTIVE_LANGUAGE] = if (validLangs.contains(s.activeLanguage)) s.activeLanguage else KeyboardLanguage.MYANMAR.code
            prefs[Keys.JAPANESE_KATAKANA] = s.japaneseKatakana
            prefs[Keys.HIGH_CONTRAST_MODE] = s.highContrastMode
            prefs[Keys.REDUCED_MOTION] = s.reducedMotion
        }
    }
}
