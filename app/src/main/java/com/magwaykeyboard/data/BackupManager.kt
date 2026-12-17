package com.magwaykeyboard.data

import com.magwaykeyboard.keyboard.KeyboardLanguage
import com.magwaykeyboard.settings.KeyboardSettings
import com.magwaykeyboard.theme.KeyboardTheme
import com.magwaykeyboard.theme.ThemeCategory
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
        root.put("app", "com.magwaykeyboard")
        root.put("exportedAt", System.currentTimeMillis())

        val s = JSONObject().apply {
            put("selectedThemeId", settings.selectedThemeId)
            put("favoriteThemeIds", JSONArray(settings.favoriteThemeIds))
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
            put("soundEnabled", settings.soundEnabled)
            put("soundVolume", settings.soundVolume.toDouble())
            put("vibrationEnabled", settings.vibrationEnabled)
            put("vibrationIntensity", settings.vibrationIntensity)
            put("suggestionsEnabled", settings.suggestionsEnabled)
            put("autoCorrectEnabled", settings.autoCorrectEnabled)
            put("emojiSuggestionsEnabled", settings.emojiSuggestionsEnabled)
            put("clipboardHistoryEnabled", settings.clipboardHistoryEnabled)
            put("defaultMyanmarDigits", settings.defaultMyanmarDigits)
            put("defaultEmojiSkinTone", settings.defaultEmojiSkinTone)
            put("favoriteEmojis", JSONArray(settings.favoriteEmojis))
            put("activeLanguage", settings.activeLanguage)
            put("enabledLanguages", JSONArray(settings.enabledLanguages))
            put("japaneseKatakana", settings.japaneseKatakana)
            put("highContrastMode", settings.highContrastMode)
            put("reducedMotion", settings.reducedMotion)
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
                    put("keyColor", t.keyColor)
                    put("specialKeyColor", t.specialKeyColor)
                    put("keyTextColor", t.keyTextColor)
                    put("accentColor", t.accentColor)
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

        val favEmojis = s.optJSONArray("favoriteEmojis")?.let { arr ->
            List(arr.length()) { idx -> arr.optString(idx) }.filter { it.isNotBlank() }
        }.orEmpty()

        val settings = KeyboardSettings(
            selectedThemeId = s.optString("selectedThemeId", "liquid_3d_glass"),
            favoriteThemeIds = favThemes,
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
            soundEnabled = s.optBoolean("soundEnabled", true),
            soundVolume = s.optDouble("soundVolume", 0.65).toFloat(),
            vibrationEnabled = s.optBoolean("vibrationEnabled", true),
            vibrationIntensity = s.optInt("vibrationIntensity", 45),
            suggestionsEnabled = s.optBoolean("suggestionsEnabled", true),
            autoCorrectEnabled = s.optBoolean("autoCorrectEnabled", false),
            emojiSuggestionsEnabled = s.optBoolean("emojiSuggestionsEnabled", true),
            clipboardHistoryEnabled = s.optBoolean("clipboardHistoryEnabled", true),
            defaultMyanmarDigits = s.optBoolean("defaultMyanmarDigits", false),
            defaultEmojiSkinTone = s.optString("defaultEmojiSkinTone", ""),
            favoriteEmojis = favEmojis,
            activeLanguage = s.optString("activeLanguage", KeyboardLanguage.MYANMAR.code),
            enabledLanguages = enabledLangs,
            japaneseKatakana = s.optBoolean("japaneseKatakana", false),
            highContrastMode = s.optBoolean("highContrastMode", false),
            reducedMotion = s.optBoolean("reducedMotion", false)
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
                add(
                    KeyboardTheme(
                        id = obj.optString("id", ""),
                        name = name,
                        nameMy = name,
                        isBuiltIn = false,
                        category = ThemeCategory.CUSTOM,
                        backgroundColor = obj.optLong("backgroundColor", 0xFF0B1220),
                        backgroundSecondaryColor = obj.optLong("backgroundSecondaryColor", 0xFF172542),
                        backgroundPhotoPath = null,
                        keyColor = obj.optLong("keyColor", 0xFF1E2D4A),
                        specialKeyColor = obj.optLong("specialKeyColor", 0xFF152038),
                        keyTextColor = obj.optLong("keyTextColor", 0xFFF8FAFC),
                        accentColor = obj.optLong("accentColor", 0xFF38BDF8),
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
