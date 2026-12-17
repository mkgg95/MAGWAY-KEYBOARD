package com.magwaykeyboard.theme

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.magwaykeyboard.data.CustomThemeDao
import com.magwaykeyboard.data.CustomThemeEntity
import com.magwaykeyboard.settings.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class ThemeRepository(
    private val context: Context,
    private val customThemeDao: CustomThemeDao,
    private val settingsRepository: SettingsRepository
) {
    val customThemesFlow: Flow<List<KeyboardTheme>> = customThemeDao.getAllCustomThemes()
        .map { list -> list.map { it.toKeyboardTheme() } }

    val allThemesFlow: Flow<List<KeyboardTheme>> = customThemesFlow.map { custom ->
        ThemePresets.all + custom
    }

    val activeThemeFlow: Flow<KeyboardTheme> = combine(
        settingsRepository.settingsFlow,
        customThemesFlow
    ) { settings, customList ->
        val baseTheme = customList.firstOrNull { it.id == settings.selectedThemeId }
            ?: ThemePresets.findById(settings.selectedThemeId)
        if (baseTheme.isBuiltIn) {
            baseTheme.copy(
                keyboardHeightDp = settings.keyboardHeightDp,
                keySizeScale = settings.keySizeScale,
                fontSizeSp = settings.fontSizeSp,
                cornerRadiusDp = settings.keyCornerRadiusDp,
                keySpacingDp = settings.keySpacingDp
            )
        } else {
            baseTheme
        }
    }

    suspend fun applyTheme(themeId: String) {
        settingsRepository.setSelectedThemeId(themeId)
    }

    suspend fun saveCustomTheme(theme: KeyboardTheme): KeyboardTheme {
        val id = if (theme.id.isBlank() || theme.isBuiltIn) {
            "custom_${UUID.randomUUID().toString().take(8)}"
        } else {
            theme.id
        }
        val toSave = theme.copy(id = id, isBuiltIn = false)
        customThemeDao.upsertTheme(CustomThemeEntity.fromKeyboardTheme(toSave))
        return toSave
    }

    suspend fun renameCustomTheme(id: String, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isNotEmpty()) {
            customThemeDao.renameTheme(id, trimmed)
        }
    }

    suspend fun deleteCustomTheme(id: String, fallbackThemeId: String = ThemePresets.all.first().id) {
        val existing = customThemeDao.getThemeById(id)
        existing?.backgroundPhotoPath?.let { path ->
            runCatching { File(path).delete() }
        }
        customThemeDao.deleteThemeById(id)
        settingsRepository.setSelectedThemeId(fallbackThemeId)
    }

    /**
     * Copies a photo picked via Android Photo Picker into internal storage with safe downsampling
     * (max 1280px) so the keyboard background never fails across reboots or causes OOM.
     */
    suspend fun importBackgroundPhoto(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "theme_photos").apply { mkdirs() }
            val outFile = File(dir, "bg_${System.currentTimeMillis()}.jpg")

            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            }
            val maxDim = maxOf(boundsOptions.outWidth, boundsOptions.outHeight).coerceAtLeast(1)
            var sampleSize = 1
            while (maxDim / sampleSize > 1280) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: return@runCatching null

            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, fos)
            }
            bitmap.recycle()
            outFile.absolutePath
        }.getOrNull()
    }
}
