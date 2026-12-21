package com.magway.keyboard.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.magway.keyboard.theme.KeyboardTheme

@Entity(tableName = "custom_themes")
data class CustomThemeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val backgroundColor: Long,
    val backgroundSecondaryColor: Long,
    val backgroundPhotoPath: String?,
    val keyColor: Long,
    val specialKeyColor: Long,
    val keyTextColor: Long,
    val accentColor: Long,
    val backgroundOpacity: Float,
    val keyOpacity: Float,
    val cornerRadiusDp: Float,
    val keySizeScale: Float,
    val keyboardHeightDp: Float,
    val fontSizeSp: Float,
    val shadowIntensity: Float,
    val keySpacingDp: Float,
    val isGlassEnabled: Boolean,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toKeyboardTheme(): KeyboardTheme = KeyboardTheme(
        id = id,
        name = name,
        nameMy = name,
        isBuiltIn = false,
        backgroundColor = backgroundColor,
        backgroundSecondaryColor = backgroundSecondaryColor,
        backgroundPhotoPath = backgroundPhotoPath,
        keyColor = keyColor,
        specialKeyColor = specialKeyColor,
        keyTextColor = keyTextColor,
        accentColor = accentColor,
        backgroundOpacity = backgroundOpacity,
        keyOpacity = keyOpacity,
        cornerRadiusDp = cornerRadiusDp,
        keySizeScale = keySizeScale,
        keyboardHeightDp = keyboardHeightDp,
        fontSizeSp = fontSizeSp,
        shadowIntensity = shadowIntensity,
        keySpacingDp = keySpacingDp,
        isGlassEnabled = isGlassEnabled
    )

    companion object {
        fun fromKeyboardTheme(theme: KeyboardTheme): CustomThemeEntity = CustomThemeEntity(
            id = theme.id,
            name = theme.name,
            backgroundColor = theme.backgroundColor,
            backgroundSecondaryColor = theme.backgroundSecondaryColor,
            backgroundPhotoPath = theme.backgroundPhotoPath,
            keyColor = theme.keyColor,
            specialKeyColor = theme.specialKeyColor,
            keyTextColor = theme.keyTextColor,
            accentColor = theme.accentColor,
            backgroundOpacity = theme.backgroundOpacity,
            keyOpacity = theme.keyOpacity,
            cornerRadiusDp = theme.cornerRadiusDp,
            keySizeScale = theme.keySizeScale,
            keyboardHeightDp = theme.keyboardHeightDp,
            fontSizeSp = theme.fontSizeSp,
            shadowIntensity = theme.shadowIntensity,
            keySpacingDp = theme.keySpacingDp,
            isGlassEnabled = theme.isGlassEnabled
        )
    }
}

@Entity(tableName = "personal_dictionary")
data class PersonalWordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val word: String,
    val shortcut: String = "",
    val frequency: Int = 10,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "clipboard_history")
data class ClipboardEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val content: String,
    val pinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
