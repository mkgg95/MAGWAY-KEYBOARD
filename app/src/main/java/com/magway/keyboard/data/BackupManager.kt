package com.magway.keyboard.data

import com.magway.keyboard.keyboard.KeyboardLanguage
import com.magway.keyboard.settings.KeyboardSettings
import com.magway.keyboard.theme.KeyPressAnimationStyle
import com.magway.keyboard.theme.KeyShapeStyle
import com.magway.keyboard.theme.KeyboardTheme
import com.magway.keyboard.theme.ThemeBackdropStyle
import com.magway.keyboard.theme.ThemeCategory
import com.magway.keyboard.theme.ThemeFontWeight
import org.json.JSONArray
import org.json.JSONObject

data class MagwayBackupPayload(
    val settings: KeyboardSettings,
    val personalWords: List<PersonalWordEntity>,
    val customThemes: List<KeyboardTheme>
)

object BackupManager {

    private const val BACKUP_FORMAT_VERSION = 1

    fun serializeToJson(
        settings: KeyboardSettings,
        personalWords: List<PersonalWordEntity>,
        customThemes: List<KeyboardTheme>
    ): String {
        val root = JSONObject()
        root.put("formatVersion", BACKUP_FORMAT_VERSION)
        root.put("app", "com.magway.keyboard")
        root.put("exportedAt", System.currentTimeMillis())

        val s = JSONObject().apply {
            put("appUiLanguage", settings.appUiLanguage)
            put("selectedThemeId", settings.selectedThemeId)
            put("favoriteThemeIds", JSONArray(settings.favoriteThemeIds))
            put("recentThemeIds", JSONArray(settings.recentThemeIds))
            put("keyboardHeightDp", settings.keyboardHeightDp.toDouble())
            put("keySizeScale", settings.keySizeScale.toDouble())
            put("fontSizeSp", settings.fontSizeSp.toDouble())
            put("keyCornerRadiusDp", settings.keyCornerRadiusDp.toDouble())
            put("keySpacingDp", settings.keySpacingDp.toDouble())
            put("secondaryLabelSizeSp", settings.secondaryLabelSizeSp.toDouble())
            put("numberRowEnabled", settings.numberRowEnabled)
            put("keyPopupEnabled", settings.keyPopupEnabled)
            put("secondaryLabelsEnabled", settings.secondaryLabelsEnabled)
            put("longPressDurationMs", settings.longPressDurationMs)
            put("autoCapitalizationEnabled", settings.autoCapitalizationEnabled)
            put("doubleSpacePeriodEnabled", settings.doubleSpacePeriodEnabled)
            put("autoInsertSpaceEnabled", settings.autoInsertSpaceEnabled)
            put("soundEnabled", settings.soundEnabled)
            put("soundVolume", settings.soundVolume.toDouble())
            put("vibrationEnabled", settings.vibrationEnabled)
            put("vibrationIntensity", settings.vibrationIntensity)
            put("keyPressAnimationEnabled", settings.keyPressAnimationEnabled)
            put("animationSpeedPercent", settings.animationSpeedPercent)
            put("suggestionsEnabled", settings.suggestionsEnabled)
            put("nextWordSuggestionsEnabled", settings.nextWordSuggestionsEnabled)
            put("autoCorrectEnabled", settings.autoCorrectEnabled)
            put("spellCheckingEnabled", settings.spellCheckingEnabled)
            put("emojiSuggestionsEnabled", settings.emojiSuggestionsEnabled)
            put("suggestionLanguage", settings.suggestionLanguage)
            put("voiceLanguageCode", settings.voiceLanguageCode)
            put("toolbarEnabled", settings.toolbarEnabled)
            put("toolbarItems", JSONArray(settings.toolbarItems))
            put("clipboardHistoryEnabled", settings.clipboardHistoryEnabled)
            put("defaultMyanmarDigits", settings.defaultMyanmarDigits)
            put("defaultEmojiSkinTone", settings.defaultEmojiSkinTone)
            put("favoriteEmojis", JSONArray(settings.favoriteEmojis))
            put("activeLanguage", settings.activeLanguage)
            put("enabledLanguages", JSONArray(settings.enabledLanguages))
            put("japaneseKatakana", settings.japaneseKatakana)
            put("showLanguageOnSpacebar", settings.showLanguageOnSpacebar)
            put("globeKeyEnabled", settings.globeKeyEnabled)
            put("myanmarLayoutStyle", settings.myanmarLayoutStyle)
            put("keyShadowEnabled", settings.keyShadowEnabled)
            put("highContrastMode", settings.highContrastMode)
            put("reducedMotion", settings.reducedMotion)
            put("performanceMode", settings.performanceMode)
        }
        root.put("settings", s)

        val wordsArr = JSONArray()
        for (w in personalWords) {
            wordsArr.put(
                JSONObject().apply {
                    put("word", w.word)
                    put("shortcut", w.shortcut)
                    put("frequency", w.frequency)
                }
            )
        }
        root.put("personalWords", wordsArr)

        val themesArr = JSONArray()
        for (t in customThemes.filter { !it.isBuiltIn }) {
            themesArr.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("name", t.name)
                    put("backgroundColor", t.backgroundColor)
                    put("backgroundSecondaryColor", t.backgroundSecondaryColor)
                    put("backgroundBlurDp", t.backgroundBlurDp.toDouble())
                    put("backgroundDimAlpha", t.backgroundDimAlpha.toDouble())
                    put("backgroundCropCenter", t.backgroundCropCenter)
                    put("keyColor", t.keyColor)
                    put("keySecondaryColor", t.keySecondaryColor)
                    put("keyBorderColor", t.keyBorderColor)
                    put("keyBorderWidthDp", t.keyBorderWidthDp.toDouble())
                    put("specialKeyColor", t.specialKeyColor)
                    put("toolbarColor", t.toolbarColor)
                    put("keyTextColor", t.keyTextColor)
                    put("secondaryLabelColor", t.secondaryLabelColor)
                    put("accentColor", t.accentColor)
                    put("pressedKeyColor", t.pressedKeyColor)
                    put("pressedScale", t.pressedScale.toDouble())
                    put("keyShape", t.keyShape.name)
                    put("fontWeight", t.fontWeight.name)
                    put("backdropStyle", t.backdropStyle.name)
                    put("pressAnimation", t.pressAnimation.name)
                    put("backgroundOpacity", t.backgroundOpacity.toDouble())
                    put("keyOpacity", t.keyOpacity.toDouble())
                    put("cornerRadiusDp", t.cornerRadiusDp.toDouble())
                    put("keySizeScale", t.keySizeScale.toDouble())
                    put("keyboardHeightDp", t.keyboardHeightDp.toDouble())
                    put("fontSizeSp", t.fontSizeSp.toDouble())
                    put("shadowIntensity", t.shadowIntensity.toDouble())
                    put("keySpacingDp", t.keySpacingDp.toDouble())
                    put("isGlassEnabled", t.isGlassEnabled)
                }
            )
        }
        root.put("customThemes", themesArr)

        return root.toString(2)
    }

    fun parseFromJson(json: String): Result<MagwayBackupPayload> = runCatching {
        val root = JSONObject(json)
        val version = root.optInt("formatVersion", -1)
        require(version == BACKUP_FORMAT_VERSION) { "Unsupported backup format version" }

        val s = root.getJSONObject("settings")
        val enabledLangs = s.optJSONArray("enabledLanguages")?.let { arr ->
            List(arr.length()) { idx -> arr.optString(idx) }.filter { it.isNotBlank() }
        }.orEmpty().ifEmpty { KeyboardLanguage.defaultEnabledCodes }

        val favThemes = s.optJSONArray("favoriteThemeIds")?.let { arr ->
            List(arr.length()) { idx -> arr.optString(idx) }.filter { it.isNotBlank() }
        }.orEmpty()

        val recentThemes = s.optJSONArray("recentThemeIds")?.let { arr ->
            List(arr.length()) { idx -> arr.optString(idx) }.filter { it.isNotBlank() }
        }.orEmpty()

        val toolbarItems = s.optJSONArray("toolbarItems")?.let { arr ->
            List(arr.length()) { idx -> arr.optString(idx) }.filter { it.isNotBlank() }
        }.orEmpty().ifEmpty { KeyboardSettings.DEFAULT_TOOLBAR_ITEMS }

        val favEmojis = s.optJSONArray("favoriteEmojis")?.let { arr ->
            List(arr.length()) { idx -> arr.optString(idx) }.filter { it.isNotBlank() }
        }.orEmpty()

        val settings = KeyboardSettings(
            appUiLanguage = s.optString("appUiLanguage", "my").let { if (it == "en") "en" else "my" },
            selectedThemeId = s.optString("selectedThemeId", "minimal_white"),
            favoriteThemeIds = favThemes,
            recentThemeIds = recentThemes,
            keyboardHeightDp = s.optDouble("keyboardHeightDp", 258.0).toFloat(),
            keySizeScale = s.optDouble("keySizeScale", 1.0).toFloat(),
            fontSizeSp = s.optDouble("fontSizeSp", 19.0).toFloat(),
            keyCornerRadiusDp = s.optDouble("keyCornerRadiusDp", 12.0).toFloat(),
            keySpacingDp = s.optDouble("keySpacingDp", 4.5).toFloat(),
            secondaryLabelSizeSp = s.optDouble("secondaryLabelSizeSp", 9.5).toFloat(),
            numberRowEnabled = s.optBoolean("numberRowEnabled", false),
            keyPopupEnabled = s.optBoolean("keyPopupEnabled", true),
            secondaryLabelsEnabled = s.optBoolean("secondaryLabelsEnabled", true),
            longPressDurationMs = s.optInt("longPressDurationMs", 360),
            autoCapitalizationEnabled = s.optBoolean("autoCapitalizationEnabled", true),
            doubleSpacePeriodEnabled = s.optBoolean("doubleSpacePeriodEnabled", true),
            autoInsertSpaceEnabled = s.optBoolean("autoInsertSpaceEnabled", true),
            soundEnabled = s.optBoolean("soundEnabled", true),
            soundVolume = s.optDouble("soundVolume", 0.70).toFloat(),
            vibrationEnabled = s.optBoolean("vibrationEnabled", true),
            vibrationIntensity = s.optInt("vibrationIntensity", 60),
            keyPressAnimationEnabled = s.optBoolean("keyPressAnimationEnabled", true),
            animationSpeedPercent = s.optInt("animationSpeedPercent", 50),
            suggestionsEnabled = s.optBoolean("suggestionsEnabled", true),
            nextWordSuggestionsEnabled = s.optBoolean("nextWordSuggestionsEnabled", true),
            autoCorrectEnabled = s.optBoolean("autoCorrectEnabled", true),
            spellCheckingEnabled = s.optBoolean("spellCheckingEnabled", true),
            emojiSuggestionsEnabled = s.optBoolean("emojiSuggestionsEnabled", true),
            suggestionLanguage = s.optString("suggestionLanguage", "my"),
            voiceLanguageCode = s.optString("voiceLanguageCode", "my-MM"),
            toolbarEnabled = s.optBoolean("toolbarEnabled", true),
            toolbarItems = toolbarItems,
            clipboardHistoryEnabled = s.optBoolean("clipboardHistoryEnabled", true),
            defaultMyanmarDigits = s.optBoolean("defaultMyanmarDigits", false),
            defaultEmojiSkinTone = s.optString("defaultEmojiSkinTone", ""),
            favoriteEmojis = favEmojis,
            activeLanguage = s.optString("activeLanguage", KeyboardLanguage.MYANMAR.code),
            enabledLanguages = enabledLangs,
            japaneseKatakana = s.optBoolean("japaneseKatakana", false),
            showLanguageOnSpacebar = s.optBoolean("showLanguageOnSpacebar", true),
            globeKeyEnabled = s.optBoolean("globeKeyEnabled", true),
            myanmarLayoutStyle = s.optString("myanmarLayoutStyle", "STANDARD"),
            keyShadowEnabled = s.optBoolean("keyShadowEnabled", true),
            highContrastMode = s.optBoolean("highContrastMode", false),
            reducedMotion = s.optBoolean("reducedMotion", false),
            performanceMode = s.optBoolean("performanceMode", false)
        )

        val wordsArr = root.optJSONArray("personalWords") ?: JSONArray()
        val words = buildList {
            for (i in 0 until wordsArr.length()) {
                val obj = wordsArr.getJSONObject(i)
                val word = obj.optString("word").trim()
                if (word.isNotEmpty()) {
                    add(
                        PersonalWordEntity(
                            word = word,
                            shortcut = obj.optString("shortcut", "").trim(),
                            frequency = obj.optInt("frequency", 10)
                        )
                    )
                }
            }
        }

        val themesArr = root.optJSONArray("customThemes") ?: JSONArray()
        val customThemes = buildList {
            for (i in 0 until themesArr.length()) {
                val obj = themesArr.getJSONObject(i)
                val name = obj.optString("name", "Restored Theme").ifBlank { "Restored Theme" }
                val bgColor = obj.optLong("backgroundColor", 0xFF0B1220)
                val keyColor = obj.optLong("keyColor", 0xFF1E2D4A)
                val keyTextColor = obj.optLong("keyTextColor", 0xFFF8FAFC)
                val accentColor = obj.optLong("accentColor", 0xFF38BDF8)
                add(
                    KeyboardTheme(
                        id = obj.optString("id", ""),
                        name = name,
                        nameMy = name,
                        isBuiltIn = false,
                        category = ThemeCategory.CUSTOM,
                        backgroundColor = bgColor,
                        backgroundSecondaryColor = obj.optLong("backgroundSecondaryColor", 0xFF172542),
                        backgroundPhotoPath = null,
                        backgroundBlurDp = obj.optDouble("backgroundBlurDp", 0.0).toFloat(),
                        backgroundDimAlpha = obj.optDouble("backgroundDimAlpha", 0.35).toFloat(),
                        backgroundCropCenter = obj.optBoolean("backgroundCropCenter", true),
                        keyColor = keyColor,
                        keySecondaryColor = obj.optLong("keySecondaryColor", keyColor),
                        keyBorderColor = obj.optLong("keyBorderColor", 0x26FFFFFF),
                        keyBorderWidthDp = obj.optDouble("keyBorderWidthDp", 0.8).toFloat(),
                        specialKeyColor = obj.optLong("specialKeyColor", 0xFF152038),
                        toolbarColor = obj.optLong("toolbarColor", bgColor),
                        keyTextColor = keyTextColor,
                        secondaryLabelColor = obj.optLong("secondaryLabelColor", keyTextColor),
                        accentColor = accentColor,
                        pressedKeyColor = obj.optLong("pressedKeyColor", accentColor),
                        pressedScale = obj.optDouble("pressedScale", 0.94).toFloat(),
                        keyShape = KeyShapeStyle.fromName(obj.optString("keyShape", KeyShapeStyle.ROUNDED.name)),
                        fontWeight = ThemeFontWeight.fromName(obj.optString("fontWeight", ThemeFontWeight.NORMAL.name)),
                        backdropStyle = ThemeBackdropStyle.fromName(obj.optString("backdropStyle", ThemeBackdropStyle.LINEAR_GRADIENT.name)),
                        pressAnimation = KeyPressAnimationStyle.fromName(obj.optString("pressAnimation", KeyPressAnimationStyle.SCALE_SPRING.name)),
                        backgroundOpacity = obj.optDouble("backgroundOpacity", 0.94).toFloat(),
                        keyOpacity = obj.optDouble("keyOpacity", 0.82).toFloat(),
                        cornerRadiusDp = obj.optDouble("cornerRadiusDp", 12.0).toFloat(),
                        keySizeScale = obj.optDouble("keySizeScale", 1.0).toFloat(),
                        keyboardHeightDp = obj.optDouble("keyboardHeightDp", 258.0).toFloat(),
                        fontSizeSp = obj.optDouble("fontSizeSp", 19.0).toFloat(),
                        shadowIntensity = obj.optDouble("shadowIntensity", 0.45).toFloat(),
                        keySpacingDp = obj.optDouble("keySpacingDp", 4.5).toFloat(),
                        isGlassEnabled = obj.optBoolean("isGlassEnabled", true)
                    )
                )
            }
        }

        MagwayBackupPayload(
            settings = settings,
            personalWords = words,
            customThemes = customThemes
        )
    }
}
