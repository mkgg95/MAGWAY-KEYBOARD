package com.magway.keyboard.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.magway.keyboard.keyboard.KeyboardLanguage
import com.magway.keyboard.theme.BackgroundAdjustments
import com.magway.keyboard.theme.KeyDesignOverride
import com.magway.keyboard.theme.KeyPressAnimationStyle
import com.magway.keyboard.theme.KeyShapeStyle
import com.magway.keyboard.theme.TextEffectConfig
import com.magway.keyboard.theme.ThemeBackdropStyle
import com.magway.keyboard.theme.ThemeDecoration
import com.magway.keyboard.theme.ThemeFontWeight
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.magwayDataStore: DataStore<Preferences> by preferencesDataStore(name = "magway_settings")

data class ThemeStudioExtras(
    val backgroundDrawableName: String? = null,
    val backgroundBlurDp: Float = 0f,
    val backgroundDimAlpha: Float = 0.35f,
    val backgroundCropCenter: Boolean = true,
    val backgroundAdjustments: BackgroundAdjustments = BackgroundAdjustments(),
    val keySecondaryColor: Long? = null,
    val keyBorderColor: Long = 0x26FFFFFF,
    val keyBorderWidthDp: Float = 0.8f,
    val toolbarColor: Long? = null,
    val secondaryLabelColor: Long? = null,
    val pressedKeyColor: Long? = null,
    val pressedScale: Float = 0.94f,
    val keyShape: KeyShapeStyle = KeyShapeStyle.ROUNDED,
    val fontWeight: ThemeFontWeight = ThemeFontWeight.NORMAL,
    val backdropStyle: ThemeBackdropStyle = ThemeBackdropStyle.LINEAR_GRADIENT,
    val pressAnimation: KeyPressAnimationStyle = KeyPressAnimationStyle.SCALE_SPRING,
    val keyWidthScale: Float = 1.0f,
    val keyHeightScale: Float = 1.0f,
    val keyDepth3dDp: Float = 2.6f,
    val keyGlossIntensity: Float = 0.18f,
    val keyBackgroundImagePath: String? = null,
    val keyBgBlendMode: Boolean = false,
    val spacebarBgColor: Long? = null,
    val perKeyOverrides: Map<String, KeyDesignOverride> = emptyMap(),
    val decorations: List<ThemeDecoration> = emptyList(),
    val textEffect: TextEffectConfig = TextEffectConfig()
) {
    fun toJson(): JSONObject = JSONObject().apply {
        backgroundDrawableName?.takeIf { it.isNotBlank() }?.let { put("backgroundDrawableName", it) }
        put("backgroundBlurDp", backgroundBlurDp.toDouble())
        put("backgroundDimAlpha", backgroundDimAlpha.toDouble())
        put("backgroundCropCenter", backgroundCropCenter)
        put("backgroundAdjustments", backgroundAdjustments.toJson())
        keySecondaryColor?.let { put("keySecondaryColor", it) }
        put("keyBorderColor", keyBorderColor)
        put("keyBorderWidthDp", keyBorderWidthDp.toDouble())
        toolbarColor?.let { put("toolbarColor", it) }
        secondaryLabelColor?.let { put("secondaryLabelColor", it) }
        pressedKeyColor?.let { put("pressedKeyColor", it) }
        put("pressedScale", pressedScale.toDouble())
        put("keyShape", keyShape.name)
        put("fontWeight", fontWeight.name)
        put("backdropStyle", backdropStyle.name)
        put("pressAnimation", pressAnimation.name)
        put("keyWidthScale", keyWidthScale.toDouble())
        put("keyHeightScale", keyHeightScale.toDouble())
        put("keyDepth3dDp", keyDepth3dDp.toDouble())
        put("keyGlossIntensity", keyGlossIntensity.toDouble())
        keyBackgroundImagePath?.takeIf { it.isNotBlank() }?.let { put("keyBackgroundImagePath", it) }
        put("keyBgBlendMode", keyBgBlendMode)
        spacebarBgColor?.let { put("spacebarBgColor", it) }
        if (perKeyOverrides.isNotEmpty()) {
            put("perKeyOverrides", KeyDesignOverride.mapToJson(perKeyOverrides))
        }
        if (decorations.isNotEmpty()) {
            put("decorations", ThemeDecoration.listToJson(decorations))
        }
        put("textEffect", textEffect.toJson())
    }

    companion object {
        fun fromJson(o: JSONObject): ThemeStudioExtras = ThemeStudioExtras(
            backgroundDrawableName = o.optString("backgroundDrawableName", "").takeIf { it.isNotBlank() },
            backgroundBlurDp = o.optDouble("backgroundBlurDp", 0.0).toFloat(),
            backgroundDimAlpha = o.optDouble("backgroundDimAlpha", 0.35).toFloat(),
            backgroundCropCenter = o.optBoolean("backgroundCropCenter", true),
            backgroundAdjustments = BackgroundAdjustments.fromJson(o.optJSONObject("backgroundAdjustments")),
            keySecondaryColor = if (o.has("keySecondaryColor")) o.optLong("keySecondaryColor") else null,
            keyBorderColor = o.optLong("keyBorderColor", 0x26FFFFFF),
            keyBorderWidthDp = o.optDouble("keyBorderWidthDp", 0.8).toFloat(),
            toolbarColor = if (o.has("toolbarColor")) o.optLong("toolbarColor") else null,
            secondaryLabelColor = if (o.has("secondaryLabelColor")) o.optLong("secondaryLabelColor") else null,
            pressedKeyColor = if (o.has("pressedKeyColor")) o.optLong("pressedKeyColor") else null,
            pressedScale = o.optDouble("pressedScale", 0.94).toFloat(),
            keyShape = KeyShapeStyle.fromName(o.optString("keyShape", "ROUNDED")),
            fontWeight = ThemeFontWeight.fromName(o.optString("fontWeight", "NORMAL")),
            backdropStyle = ThemeBackdropStyle.fromName(o.optString("backdropStyle", "LINEAR_GRADIENT")),
            pressAnimation = KeyPressAnimationStyle.fromName(o.optString("pressAnimation", "SCALE_SPRING")),
            keyWidthScale = o.optDouble("keyWidthScale", 1.0).toFloat().coerceIn(0.82f, 1.08f),
            keyHeightScale = o.optDouble("keyHeightScale", 1.0).toFloat().coerceIn(0.78f, 1.08f),
            keyDepth3dDp = o.optDouble("keyDepth3dDp", 2.6).toFloat().coerceIn(0f, 6f),
            keyGlossIntensity = o.optDouble("keyGlossIntensity", 0.18).toFloat().coerceIn(0f, 1f),
            keyBackgroundImagePath = o.optString("keyBackgroundImagePath", "").takeIf { it.isNotBlank() },
            keyBgBlendMode = o.optBoolean("keyBgBlendMode", false),
            spacebarBgColor = if (o.has("spacebarBgColor")) o.optLong("spacebarBgColor") else null,
            perKeyOverrides = KeyDesignOverride.mapFromJson(o.optJSONObject("perKeyOverrides")),
            decorations = ThemeDecoration.listFromJson(o.optJSONArray("decorations")),
            textEffect = TextEffectConfig.fromJson(o.optJSONObject("textEffect"))
        )
    }
}

data class KeyboardSettings(
    val appUiLanguage: String = "my", // "my" or "en"
    val onboardingCompleted: Boolean = false,
    val selectedThemeId: String = "premium_dark",
    val favoriteThemeIds: List<String> = emptyList(),
    val recentThemeIds: List<String> = emptyList(),
    // Appearance & Size
    val keyboardHeightDp: Float = 258f,
    val keySizeScale: Float = 1.0f,
    val fontSizeSp: Float = 21f,
    val keyboardFontStyle: String = "NOTO", // "NOTO", "NOTO_SERIF", "PADAUK", "CUSTOM"
    val customFontPath: String? = null,
    val customFontName: String? = null,
    val keyCornerRadiusDp: Float = 9f,
    val keySpacingDp: Float = 4.2f,
    val secondaryLabelSizeSp: Float = 8.0f,
    // Typing Behavior & Suggestions
    val numberRowEnabled: Boolean = false,
    val keyPopupEnabled: Boolean = true,
    val secondaryLabelsEnabled: Boolean = true,
    val longPressDurationMs: Int = 280,
    val autoCapitalizationEnabled: Boolean = true,
    val doubleSpacePeriodEnabled: Boolean = true,
    val autoInsertSpaceEnabled: Boolean = true,
    // Sound & Vibration & Key Animation
    val soundEnabled: Boolean = true,
    val soundVolume: Float = 0.70f,
    val vibrationEnabled: Boolean = true,
    val vibrationIntensity: Int = 60,
    val keyPressAnimationEnabled: Boolean = true,
    val animationSpeedPercent: Int = 50,
    // Suggestions & Predictions
    val suggestionsEnabled: Boolean = true,
    val nextWordSuggestionsEnabled: Boolean = true,
    val autoCorrectEnabled: Boolean = true,
    val spellCheckingEnabled: Boolean = true,
    val emojiSuggestionsEnabled: Boolean = true,
    val suggestionLanguage: String = "my",
    // Voice Typing
    val voiceLanguageCode: String = "my-MM",
    // Toolbar Customization
    val toolbarEnabled: Boolean = true,
    val toolbarItems: List<String> = DEFAULT_TOOLBAR_ITEMS,
    // Clipboard & Emoji
    val clipboardHistoryEnabled: Boolean = true,
    val defaultMyanmarDigits: Boolean = false,
    val defaultEmojiSkinTone: String = "",
    val recentEmojis: List<String> = emptyList(),
    val favoriteEmojis: List<String> = emptyList(),
    // Languages & Layouts
    val activeLanguage: String = KeyboardLanguage.MYANMAR.code,
    val enabledLanguages: List<String> = KeyboardLanguage.defaultEnabledCodes,
    val japaneseKatakana: Boolean = false,
    val showLanguageOnSpacebar: Boolean = true,
    val globeKeyEnabled: Boolean = true,
    val myanmarLayoutStyle: String = "STANDARD",
    // Appearance toggles & transparency
    val keyShadowEnabled: Boolean = true,
    val keyboardOpacityOverride: Float? = null,
    val oneHandedMode: String = "OFF", // "OFF", "LEFT", "RIGHT"
    // LED lighting & 3D embossed keycap legends
    val ledMode: String = "AURORA_FLOW",
    val ledIntensity: Float = 0.78f,
    val ledSpeed: Float = 1.0f,
    val embossedTextEnabled: Boolean = true,
    val embossedTextDepth: Float = 0.90f,
    // Accessibility & Performance
    val highContrastMode: Boolean = false,
    val reducedMotion: Boolean = false,
    val performanceMode: Boolean = false
) {
    companion object {
        val ALL_TOOLBAR_ITEMS = listOf(
            "EMOJI", "GIF", "STICKER", "CLIPBOARD", "LANGUAGES",
            "THEMES", "VOICE", "TRANSLATE", "SETTINGS", "MORE", "CURSOR", "COLLAPSE"
        )
        val DEFAULT_TOOLBAR_ITEMS = listOf(
            "MORE", "CLIPBOARD", "EMOJI", "VOICE", "THEMES", "SETTINGS", "COLLAPSE"
        )
    }
}

class SettingsRepository(private val context: Context) {

    private object Keys {
        val APP_UI_LANGUAGE = stringPreferencesKey("app_ui_language")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val SELECTED_THEME_ID = stringPreferencesKey("selected_theme_id")
        val FAVORITE_THEME_IDS = stringPreferencesKey("favorite_theme_ids")
        val RECENT_THEME_IDS = stringPreferencesKey("recent_theme_ids")
        val CUSTOM_THEME_EXTRAS_JSON = stringPreferencesKey("custom_theme_extras_json")

        val KEYBOARD_HEIGHT_DP = floatPreferencesKey("keyboard_height_dp")
        val KEY_SIZE_SCALE = floatPreferencesKey("key_size_scale")
        val FONT_SIZE_SP = floatPreferencesKey("font_size_sp")
        val KEYBOARD_FONT_STYLE = stringPreferencesKey("keyboard_font_style")
        val CUSTOM_FONT_PATH = stringPreferencesKey("custom_font_path")
        val CUSTOM_FONT_NAME = stringPreferencesKey("custom_font_name")
        val KEY_CORNER_RADIUS_DP = floatPreferencesKey("key_corner_radius_dp")
        val KEY_SPACING_DP = floatPreferencesKey("key_spacing_dp")
        val SECONDARY_LABEL_SIZE_SP = floatPreferencesKey("secondary_label_size_sp")

        val NUMBER_ROW_ENABLED = booleanPreferencesKey("number_row_enabled")
        val KEY_POPUP_ENABLED = booleanPreferencesKey("key_popup_enabled")
        val SECONDARY_LABELS_ENABLED = booleanPreferencesKey("secondary_labels_enabled")
        val LONG_PRESS_DURATION_MS = intPreferencesKey("long_press_duration_ms")
        val AUTO_CAPITALIZATION_ENABLED = booleanPreferencesKey("auto_capitalization_enabled")
        val DOUBLE_SPACE_PERIOD_ENABLED = booleanPreferencesKey("double_space_period_enabled")
        val AUTO_INSERT_SPACE_ENABLED = booleanPreferencesKey("auto_insert_space_enabled")

        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val VIBRATION_INTENSITY = intPreferencesKey("vibration_intensity")
        val KEY_PRESS_ANIMATION_ENABLED = booleanPreferencesKey("key_press_animation_enabled")
        val ANIMATION_SPEED_PERCENT = intPreferencesKey("animation_speed_percent")

        val SUGGESTIONS_ENABLED = booleanPreferencesKey("suggestions_enabled")
        val NEXT_WORD_SUGGESTIONS_ENABLED = booleanPreferencesKey("next_word_suggestions_enabled")
        val AUTO_CORRECT_ENABLED = booleanPreferencesKey("auto_correct_enabled")
        val SPELL_CHECKING_ENABLED = booleanPreferencesKey("spell_checking_enabled")
        val EMOJI_SUGGESTIONS_ENABLED = booleanPreferencesKey("emoji_suggestions_enabled")
        val SUGGESTION_LANGUAGE = stringPreferencesKey("suggestion_language")

        val VOICE_LANGUAGE_CODE = stringPreferencesKey("voice_language_code")
        val TOOLBAR_ENABLED = booleanPreferencesKey("toolbar_enabled")
        val TOOLBAR_ITEMS = stringPreferencesKey("toolbar_items")

        val CLIPBOARD_HISTORY_ENABLED = booleanPreferencesKey("clipboard_history_enabled")
        val DEFAULT_MYANMAR_DIGITS = booleanPreferencesKey("default_myanmar_digits")
        val DEFAULT_EMOJI_SKIN_TONE = stringPreferencesKey("default_emoji_skin_tone")
        val RECENT_EMOJIS = stringPreferencesKey("recent_emojis")
        val FAVORITE_EMOJIS = stringPreferencesKey("favorite_emojis")

        val ACTIVE_LANGUAGE = stringPreferencesKey("active_language")
        val ENABLED_LANGUAGES = stringPreferencesKey("enabled_languages")
        val JAPANESE_KATAKANA = booleanPreferencesKey("japanese_katakana")
        val SHOW_LANGUAGE_ON_SPACEBAR = booleanPreferencesKey("show_language_on_spacebar")
        val GLOBE_KEY_ENABLED = booleanPreferencesKey("globe_key_enabled")
        val MYANMAR_LAYOUT_STYLE = stringPreferencesKey("myanmar_layout_style")
        val KEY_SHADOW_ENABLED = booleanPreferencesKey("key_shadow_enabled")
        val KEYBOARD_OPACITY_OVERRIDE = floatPreferencesKey("keyboard_opacity_override")
        val ONE_HANDED_MODE = stringPreferencesKey("one_handed_mode")
        val LED_MODE = stringPreferencesKey("led_mode")
        val LED_INTENSITY = floatPreferencesKey("led_intensity")
        val LED_SPEED = floatPreferencesKey("led_speed")
        val EMBOSSED_TEXT_ENABLED = booleanPreferencesKey("embossed_text_enabled")
        val EMBOSSED_TEXT_DEPTH = floatPreferencesKey("embossed_text_depth")

        val HIGH_CONTRAST_MODE = booleanPreferencesKey("high_contrast_mode")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val PERFORMANCE_MODE = booleanPreferencesKey("performance_mode")
    }

    val customThemeExtrasFlow: Flow<Map<String, ThemeStudioExtras>> = context.magwayDataStore.data.map { prefs ->
        parseCustomExtrasMap(prefs[Keys.CUSTOM_THEME_EXTRAS_JSON])
    }

    val settingsFlow: Flow<KeyboardSettings> = context.magwayDataStore.data.map { prefs ->
        val recentRaw = prefs[Keys.RECENT_EMOJIS].orEmpty()
        val favEmojiRaw = prefs[Keys.FAVORITE_EMOJIS].orEmpty()
        val favThemesRaw = prefs[Keys.FAVORITE_THEME_IDS].orEmpty()
        val recentThemesRaw = prefs[Keys.RECENT_THEME_IDS].orEmpty()
        val enabledRaw = prefs[Keys.ENABLED_LANGUAGES]
        val toolbarRaw = prefs[Keys.TOOLBAR_ITEMS]

        val parsedEnabled = if (enabledRaw.isNullOrBlank()) {
            KeyboardLanguage.defaultEnabledCodes
        } else {
            val list = enabledRaw.split(",").map { it.trim() }.filter { it.isNotBlank() }
            if (list.contains(KeyboardLanguage.MYANMAR.code)) list else listOf(KeyboardLanguage.MYANMAR.code) + list
        }

        val activeRaw = prefs[Keys.ACTIVE_LANGUAGE] ?: KeyboardLanguage.MYANMAR.code
        val validActive = if (parsedEnabled.contains(activeRaw)) activeRaw else KeyboardLanguage.MYANMAR.code

        val parsedToolbar = if (toolbarRaw.isNullOrBlank()) {
            KeyboardSettings.DEFAULT_TOOLBAR_ITEMS
        } else {
            toolbarRaw.split(",").map { it.trim() }.filter { it.isNotBlank() }
                .ifEmpty { KeyboardSettings.DEFAULT_TOOLBAR_ITEMS }
        }

        KeyboardSettings(
            appUiLanguage = prefs[Keys.APP_UI_LANGUAGE]?.takeIf { it == "my" || it == "en" } ?: "my",
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            selectedThemeId = prefs[Keys.SELECTED_THEME_ID] ?: "premium_dark",
            favoriteThemeIds = favThemesRaw.split(",").map { it.trim() }.filter { it.isNotBlank() },
            recentThemeIds = recentThemesRaw.split(",").map { it.trim() }.filter { it.isNotBlank() },
            keyboardHeightDp = prefs[Keys.KEYBOARD_HEIGHT_DP] ?: 258f,
            keySizeScale = prefs[Keys.KEY_SIZE_SCALE] ?: 1.0f,
            fontSizeSp = prefs[Keys.FONT_SIZE_SP] ?: 19f,
            keyboardFontStyle = prefs[Keys.KEYBOARD_FONT_STYLE]?.takeIf {
                it == "NOTO" || it == "NOTO_SERIF" || it == "PADAUK" || it == "CUSTOM"
            } ?: "NOTO",
            customFontPath = prefs[Keys.CUSTOM_FONT_PATH]?.takeIf { it.isNotBlank() },
            customFontName = prefs[Keys.CUSTOM_FONT_NAME]?.takeIf { it.isNotBlank() },
            keyCornerRadiusDp = prefs[Keys.KEY_CORNER_RADIUS_DP] ?: 12f,
            keySpacingDp = prefs[Keys.KEY_SPACING_DP] ?: 4.5f,
            secondaryLabelSizeSp = prefs[Keys.SECONDARY_LABEL_SIZE_SP] ?: 9.5f,
            numberRowEnabled = prefs[Keys.NUMBER_ROW_ENABLED] ?: false,
            keyPopupEnabled = prefs[Keys.KEY_POPUP_ENABLED] ?: true,
            secondaryLabelsEnabled = prefs[Keys.SECONDARY_LABELS_ENABLED] ?: false,
            longPressDurationMs = prefs[Keys.LONG_PRESS_DURATION_MS] ?: 360,
            autoCapitalizationEnabled = prefs[Keys.AUTO_CAPITALIZATION_ENABLED] ?: true,
            doubleSpacePeriodEnabled = prefs[Keys.DOUBLE_SPACE_PERIOD_ENABLED] ?: true,
            autoInsertSpaceEnabled = prefs[Keys.AUTO_INSERT_SPACE_ENABLED] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            soundVolume = prefs[Keys.SOUND_VOLUME] ?: 0.70f,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            vibrationIntensity = prefs[Keys.VIBRATION_INTENSITY] ?: 60,
            keyPressAnimationEnabled = prefs[Keys.KEY_PRESS_ANIMATION_ENABLED] ?: true,
            animationSpeedPercent = prefs[Keys.ANIMATION_SPEED_PERCENT] ?: 50,
            suggestionsEnabled = prefs[Keys.SUGGESTIONS_ENABLED] ?: true,
            nextWordSuggestionsEnabled = prefs[Keys.NEXT_WORD_SUGGESTIONS_ENABLED] ?: true,
            autoCorrectEnabled = prefs[Keys.AUTO_CORRECT_ENABLED] ?: true,
            spellCheckingEnabled = prefs[Keys.SPELL_CHECKING_ENABLED] ?: true,
            emojiSuggestionsEnabled = prefs[Keys.EMOJI_SUGGESTIONS_ENABLED] ?: true,
            suggestionLanguage = prefs[Keys.SUGGESTION_LANGUAGE] ?: "my",
            voiceLanguageCode = prefs[Keys.VOICE_LANGUAGE_CODE] ?: "my-MM",
            toolbarEnabled = prefs[Keys.TOOLBAR_ENABLED] ?: true,
            toolbarItems = parsedToolbar,
            clipboardHistoryEnabled = prefs[Keys.CLIPBOARD_HISTORY_ENABLED] ?: true,
            defaultMyanmarDigits = prefs[Keys.DEFAULT_MYANMAR_DIGITS] ?: false,
            defaultEmojiSkinTone = prefs[Keys.DEFAULT_EMOJI_SKIN_TONE].orEmpty(),
            recentEmojis = if (recentRaw.isBlank()) emptyList() else recentRaw.split("|").filter { it.isNotBlank() },
            favoriteEmojis = if (favEmojiRaw.isBlank()) emptyList() else favEmojiRaw.split("|").filter { it.isNotBlank() },
            activeLanguage = validActive,
            enabledLanguages = parsedEnabled,
            japaneseKatakana = prefs[Keys.JAPANESE_KATAKANA] ?: false,
            showLanguageOnSpacebar = prefs[Keys.SHOW_LANGUAGE_ON_SPACEBAR] ?: true,
            globeKeyEnabled = prefs[Keys.GLOBE_KEY_ENABLED] ?: true,
            myanmarLayoutStyle = prefs[Keys.MYANMAR_LAYOUT_STYLE] ?: "STANDARD",
            keyShadowEnabled = prefs[Keys.KEY_SHADOW_ENABLED] ?: true,
            keyboardOpacityOverride = prefs[Keys.KEYBOARD_OPACITY_OVERRIDE]?.takeIf { it in 0.35f..1.0f },
            oneHandedMode = prefs[Keys.ONE_HANDED_MODE]?.takeIf { it == "LEFT" || it == "RIGHT" } ?: "OFF",
            ledMode = prefs[Keys.LED_MODE]?.takeIf { it.isNotBlank() } ?: "AURORA_FLOW",
            ledIntensity = (prefs[Keys.LED_INTENSITY] ?: 0.72f).coerceIn(0.15f, 1.0f),
            ledSpeed = (prefs[Keys.LED_SPEED] ?: 1.0f).coerceIn(0.4f, 2.0f),
            embossedTextEnabled = prefs[Keys.EMBOSSED_TEXT_ENABLED] ?: true,
            embossedTextDepth = (prefs[Keys.EMBOSSED_TEXT_DEPTH] ?: 0.85f).coerceIn(0.25f, 1.4f),
            highContrastMode = prefs[Keys.HIGH_CONTRAST_MODE] ?: false,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            performanceMode = prefs[Keys.PERFORMANCE_MODE] ?: false
        )
    }

    suspend fun setAppUiLanguage(lang: String) {
        val valid = if (lang == "en") "en" else "my"
        context.magwayDataStore.edit { it[Keys.APP_UI_LANGUAGE] = valid }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.magwayDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setSelectedThemeId(themeId: String) {
        context.magwayDataStore.edit { prefs ->
            prefs[Keys.SELECTED_THEME_ID] = themeId
            val currentRecent = prefs[Keys.RECENT_THEME_IDS]
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotBlank() }
                .orEmpty()
            val updated = (listOf(themeId) + currentRecent.filterNot { it == themeId }).take(12)
            prefs[Keys.RECENT_THEME_IDS] = updated.joinToString(",")
        }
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

    suspend fun saveCustomThemeExtras(themeId: String, extras: ThemeStudioExtras) {
        context.magwayDataStore.edit { prefs ->
            val map = parseCustomExtrasMap(prefs[Keys.CUSTOM_THEME_EXTRAS_JSON]).toMutableMap()
            map[themeId] = extras
            prefs[Keys.CUSTOM_THEME_EXTRAS_JSON] = serializeCustomExtrasMap(map)
        }
    }

    suspend fun removeCustomThemeExtras(themeId: String) {
        context.magwayDataStore.edit { prefs ->
            val map = parseCustomExtrasMap(prefs[Keys.CUSTOM_THEME_EXTRAS_JSON]).toMutableMap()
            map.remove(themeId)
            prefs[Keys.CUSTOM_THEME_EXTRAS_JSON] = serializeCustomExtrasMap(map)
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

    suspend fun setKeyboardFontStyle(style: String) {
        val valid = if (style == "NOTO" || style == "NOTO_SERIF" || style == "PADAUK" || style == "CUSTOM") style else "NOTO"
        context.magwayDataStore.edit { it[Keys.KEYBOARD_FONT_STYLE] = valid }
    }

    suspend fun setCustomFont(path: String?, name: String?) {
        context.magwayDataStore.edit { prefs ->
            if (path.isNullOrBlank()) {
                prefs.remove(Keys.CUSTOM_FONT_PATH)
                prefs.remove(Keys.CUSTOM_FONT_NAME)
                if (prefs[Keys.KEYBOARD_FONT_STYLE] == "CUSTOM") {
                    prefs[Keys.KEYBOARD_FONT_STYLE] = "NOTO"
                }
            } else {
                prefs[Keys.CUSTOM_FONT_PATH] = path
                prefs[Keys.CUSTOM_FONT_NAME] = name.orEmpty().ifBlank { "Custom Font.ttf" }
                prefs[Keys.KEYBOARD_FONT_STYLE] = "CUSTOM"
            }
        }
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

    suspend fun setAutoInsertSpaceEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.AUTO_INSERT_SPACE_ENABLED] = enabled }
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

    suspend fun setKeyPressAnimationEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.KEY_PRESS_ANIMATION_ENABLED] = enabled }
    }

    suspend fun setAnimationSpeedPercent(percent: Int) {
        context.magwayDataStore.edit { it[Keys.ANIMATION_SPEED_PERCENT] = percent.coerceIn(10, 100) }
    }

    suspend fun setSuggestionsEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.SUGGESTIONS_ENABLED] = enabled }
    }

    suspend fun setNextWordSuggestionsEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.NEXT_WORD_SUGGESTIONS_ENABLED] = enabled }
    }

    suspend fun setAutoCorrectEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.AUTO_CORRECT_ENABLED] = enabled }
    }

    suspend fun setSpellCheckingEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.SPELL_CHECKING_ENABLED] = enabled }
    }

    suspend fun setEmojiSuggestionsEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.EMOJI_SUGGESTIONS_ENABLED] = enabled }
    }

    suspend fun setSuggestionLanguage(lang: String) {
        context.magwayDataStore.edit { it[Keys.SUGGESTION_LANGUAGE] = lang }
    }

    suspend fun setVoiceLanguageCode(code: String) {
        context.magwayDataStore.edit { it[Keys.VOICE_LANGUAGE_CODE] = code }
    }

    suspend fun setToolbarEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.TOOLBAR_ENABLED] = enabled }
    }

    suspend fun setToolbarItems(items: List<String>) {
        val valid = items.filter { it in KeyboardSettings.ALL_TOOLBAR_ITEMS }.distinct()
            .ifEmpty { listOf("SETTINGS") }
        context.magwayDataStore.edit { it[Keys.TOOLBAR_ITEMS] = valid.joinToString(",") }
    }

    suspend fun resetToolbarItems() {
        context.magwayDataStore.edit {
            it[Keys.TOOLBAR_ENABLED] = true
            it[Keys.TOOLBAR_ITEMS] = KeyboardSettings.DEFAULT_TOOLBAR_ITEMS.joinToString(",")
        }
    }

    suspend fun setShowLanguageOnSpacebar(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.SHOW_LANGUAGE_ON_SPACEBAR] = enabled }
    }

    suspend fun setGlobeKeyEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.GLOBE_KEY_ENABLED] = enabled }
    }

    suspend fun setMyanmarLayoutStyle(style: String) {
        context.magwayDataStore.edit { it[Keys.MYANMAR_LAYOUT_STYLE] = style }
    }

    suspend fun setKeyShadowEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.KEY_SHADOW_ENABLED] = enabled }
    }

    suspend fun setKeyboardOpacityOverride(opacity: Float?) {
        context.magwayDataStore.edit { prefs ->
            if (opacity == null) {
                prefs.remove(Keys.KEYBOARD_OPACITY_OVERRIDE)
            } else {
                prefs[Keys.KEYBOARD_OPACITY_OVERRIDE] = opacity.coerceIn(0.35f, 1.0f)
            }
        }
    }

    suspend fun setOneHandedMode(mode: String) {
        val valid = if (mode == "LEFT" || mode == "RIGHT") mode else "OFF"
        context.magwayDataStore.edit { it[Keys.ONE_HANDED_MODE] = valid }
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

    suspend fun moveEnabledLanguage(langCode: String, delta: Int) {
        context.magwayDataStore.edit { prefs ->
            val current = prefs[Keys.ENABLED_LANGUAGES]
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotBlank() }
                ?.toMutableList()
                ?: KeyboardLanguage.defaultEnabledCodes.toMutableList()
            val idx = current.indexOf(langCode)
            if (idx < 0) return@edit
            val target = (idx + delta).coerceIn(0, current.lastIndex)
            if (target != idx) {
                val item = current.removeAt(idx)
                current.add(target, item)
                prefs[Keys.ENABLED_LANGUAGES] = current.joinToString(",")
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

    suspend fun setPerformanceMode(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.PERFORMANCE_MODE] = enabled }
    }

    suspend fun setLedMode(modeId: String) {
        context.magwayDataStore.edit { it[Keys.LED_MODE] = modeId }
    }

    suspend fun setLedIntensity(intensity: Float) {
        context.magwayDataStore.edit { it[Keys.LED_INTENSITY] = intensity.coerceIn(0.15f, 1.0f) }
    }

    suspend fun setLedSpeed(speed: Float) {
        context.magwayDataStore.edit { it[Keys.LED_SPEED] = speed.coerceIn(0.4f, 2.0f) }
    }

    suspend fun setEmbossedTextEnabled(enabled: Boolean) {
        context.magwayDataStore.edit { it[Keys.EMBOSSED_TEXT_ENABLED] = enabled }
    }

    suspend fun setEmbossedTextDepth(depth: Float) {
        context.magwayDataStore.edit { it[Keys.EMBOSSED_TEXT_DEPTH] = depth.coerceIn(0.25f, 1.4f) }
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
            prefs[Keys.KEY_SHADOW_ENABLED] = true
            prefs[Keys.KEY_PRESS_ANIMATION_ENABLED] = true
            prefs[Keys.EMBOSSED_TEXT_ENABLED] = true
            prefs[Keys.EMBOSSED_TEXT_DEPTH] = 0.85f
            prefs[Keys.LED_MODE] = "AURORA_FLOW"
            prefs[Keys.LED_INTENSITY] = 0.72f
            prefs[Keys.LED_SPEED] = 1.0f
            prefs.remove(Keys.KEYBOARD_OPACITY_OVERRIDE)
        }
    }

    suspend fun resetTypingSettings() {
        context.magwayDataStore.edit { prefs ->
            prefs[Keys.NUMBER_ROW_ENABLED] = false
            prefs[Keys.KEY_POPUP_ENABLED] = true
            prefs[Keys.SECONDARY_LABELS_ENABLED] = false
            prefs[Keys.LONG_PRESS_DURATION_MS] = 360
            prefs[Keys.AUTO_CAPITALIZATION_ENABLED] = true
            prefs[Keys.DOUBLE_SPACE_PERIOD_ENABLED] = true
            prefs[Keys.AUTO_INSERT_SPACE_ENABLED] = true
            prefs[Keys.SUGGESTIONS_ENABLED] = true
            prefs[Keys.NEXT_WORD_SUGGESTIONS_ENABLED] = true
            prefs[Keys.AUTO_CORRECT_ENABLED] = true
            prefs[Keys.SPELL_CHECKING_ENABLED] = true
            prefs[Keys.EMOJI_SUGGESTIONS_ENABLED] = true
            prefs[Keys.SUGGESTION_LANGUAGE] = "my"
        }
    }

    suspend fun resetAllSettings() {
        context.magwayDataStore.edit { it.clear() }
    }

    suspend fun applySettingsSnapshot(s: KeyboardSettings) {
        context.magwayDataStore.edit { prefs ->
            prefs[Keys.APP_UI_LANGUAGE] = if (s.appUiLanguage == "en") "en" else "my"
            prefs[Keys.ONBOARDING_COMPLETED] = s.onboardingCompleted
            prefs[Keys.SELECTED_THEME_ID] = s.selectedThemeId
            prefs[Keys.FAVORITE_THEME_IDS] = s.favoriteThemeIds.joinToString(",")
            prefs[Keys.RECENT_THEME_IDS] = s.recentThemeIds.joinToString(",")
            prefs[Keys.KEYBOARD_HEIGHT_DP] = s.keyboardHeightDp.coerceIn(215f, 325f)
            prefs[Keys.KEY_SIZE_SCALE] = s.keySizeScale.coerceIn(0.85f, 1.15f)
            prefs[Keys.FONT_SIZE_SP] = s.fontSizeSp.coerceIn(15f, 24f)
            prefs[Keys.KEYBOARD_FONT_STYLE] = if (
                s.keyboardFontStyle == "NOTO_SERIF" ||
                s.keyboardFontStyle == "PADAUK" ||
                s.keyboardFontStyle == "CUSTOM"
            ) s.keyboardFontStyle else "NOTO"
            prefs[Keys.LED_MODE] = s.ledMode
            prefs[Keys.LED_INTENSITY] = s.ledIntensity.coerceIn(0.15f, 1.0f)
            prefs[Keys.LED_SPEED] = s.ledSpeed.coerceIn(0.4f, 2.0f)
            prefs[Keys.EMBOSSED_TEXT_ENABLED] = s.embossedTextEnabled
            prefs[Keys.EMBOSSED_TEXT_DEPTH] = s.embossedTextDepth.coerceIn(0.25f, 1.4f)
            if (!s.customFontPath.isNullOrBlank()) {
                prefs[Keys.CUSTOM_FONT_PATH] = s.customFontPath
                prefs[Keys.CUSTOM_FONT_NAME] = s.customFontName.orEmpty()
            }
            prefs[Keys.KEY_CORNER_RADIUS_DP] = s.keyCornerRadiusDp.coerceIn(4f, 20f)
            prefs[Keys.KEY_SPACING_DP] = s.keySpacingDp.coerceIn(2f, 8f)
            prefs[Keys.SECONDARY_LABEL_SIZE_SP] = s.secondaryLabelSizeSp.coerceIn(8f, 13f)
            prefs[Keys.NUMBER_ROW_ENABLED] = s.numberRowEnabled
            prefs[Keys.KEY_POPUP_ENABLED] = s.keyPopupEnabled
            prefs[Keys.SECONDARY_LABELS_ENABLED] = s.secondaryLabelsEnabled
            prefs[Keys.LONG_PRESS_DURATION_MS] = s.longPressDurationMs.coerceIn(220, 650)
            prefs[Keys.AUTO_CAPITALIZATION_ENABLED] = s.autoCapitalizationEnabled
            prefs[Keys.DOUBLE_SPACE_PERIOD_ENABLED] = s.doubleSpacePeriodEnabled
            prefs[Keys.AUTO_INSERT_SPACE_ENABLED] = s.autoInsertSpaceEnabled
            prefs[Keys.SOUND_ENABLED] = s.soundEnabled
            prefs[Keys.SOUND_VOLUME] = s.soundVolume.coerceIn(0.1f, 1.0f)
            prefs[Keys.VIBRATION_ENABLED] = s.vibrationEnabled
            prefs[Keys.VIBRATION_INTENSITY] = s.vibrationIntensity.coerceIn(10, 100)
            prefs[Keys.KEY_PRESS_ANIMATION_ENABLED] = s.keyPressAnimationEnabled
            prefs[Keys.ANIMATION_SPEED_PERCENT] = s.animationSpeedPercent.coerceIn(10, 100)
            prefs[Keys.SUGGESTIONS_ENABLED] = s.suggestionsEnabled
            prefs[Keys.NEXT_WORD_SUGGESTIONS_ENABLED] = s.nextWordSuggestionsEnabled
            prefs[Keys.AUTO_CORRECT_ENABLED] = s.autoCorrectEnabled
            prefs[Keys.SPELL_CHECKING_ENABLED] = s.spellCheckingEnabled
            prefs[Keys.EMOJI_SUGGESTIONS_ENABLED] = s.emojiSuggestionsEnabled
            prefs[Keys.SUGGESTION_LANGUAGE] = s.suggestionLanguage
            prefs[Keys.VOICE_LANGUAGE_CODE] = s.voiceLanguageCode
            prefs[Keys.TOOLBAR_ENABLED] = s.toolbarEnabled
            prefs[Keys.TOOLBAR_ITEMS] = s.toolbarItems.joinToString(",")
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
            prefs[Keys.SHOW_LANGUAGE_ON_SPACEBAR] = s.showLanguageOnSpacebar
            prefs[Keys.GLOBE_KEY_ENABLED] = s.globeKeyEnabled
            prefs[Keys.MYANMAR_LAYOUT_STYLE] = s.myanmarLayoutStyle
            prefs[Keys.KEY_SHADOW_ENABLED] = s.keyShadowEnabled
            if (s.keyboardOpacityOverride != null) {
                prefs[Keys.KEYBOARD_OPACITY_OVERRIDE] = s.keyboardOpacityOverride.coerceIn(0.35f, 1.0f)
            } else {
                prefs.remove(Keys.KEYBOARD_OPACITY_OVERRIDE)
            }
            prefs[Keys.ONE_HANDED_MODE] = if (s.oneHandedMode == "LEFT" || s.oneHandedMode == "RIGHT") s.oneHandedMode else "OFF"
            prefs[Keys.HIGH_CONTRAST_MODE] = s.highContrastMode
            prefs[Keys.REDUCED_MOTION] = s.reducedMotion
            prefs[Keys.PERFORMANCE_MODE] = s.performanceMode
        }
    }

    private fun parseCustomExtrasMap(raw: String?): Map<String, ThemeStudioExtras> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            buildMap {
                val keys = root.keys()
                while (keys.hasNext()) {
                    val id = keys.next()
                    val o = root.optJSONObject(id) ?: continue
                    put(id, ThemeStudioExtras.fromJson(o))
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun serializeCustomExtrasMap(map: Map<String, ThemeStudioExtras>): String {
        val root = JSONObject()
        map.forEach { (id, e) ->
            root.put(id, e.toJson())
        }
        return root.toString()
    }
}
