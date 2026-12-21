package com.magway.keyboard.theme

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.magway.keyboard.data.CustomThemeDao
import com.magway.keyboard.data.CustomThemeEntity
import com.magway.keyboard.settings.SettingsRepository
import com.magway.keyboard.settings.ThemeStudioExtras
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class ThemeStorageSummary(
    val downloadedPackIds: Set<String> = emptySet(),
    val packSizeBytesById: Map<String, Long> = emptyMap(),
    val photoSizeBytesByThemeId: Map<String, Long> = emptyMap(),
    val totalCacheBytes: Long = 0L,
    val totalPhotoBytes: Long = 0L
) {
    fun formattedSizeFor(theme: KeyboardTheme): String {
        val packBytes = packSizeBytesById[theme.id] ?: 0L
        val photoBytes = photoSizeBytesByThemeId[theme.id] ?: 0L
        val total = packBytes + photoBytes
        return when {
            total > 0L -> formatBytes(total)
            theme.isPremiumPack -> "~18 KB"
            theme.isBuiltIn -> "Built-in"
            else -> "~4 KB"
        }
    }

    companion object {
        fun formatBytes(bytes: Long): String = when {
            bytes < 1024L -> "${bytes} B"
            bytes < 1024L * 1024L -> "${String.format(java.util.Locale.US, "%.1f", bytes / 1024.0)} KB"
            else -> "${String.format(java.util.Locale.US, "%.2f", bytes / (1024.0 * 1024.0))} MB"
        }
    }
}

class ThemeRepository(
    private val context: Context,
    private val customThemeDao: CustomThemeDao,
    private val settingsRepository: SettingsRepository
) {
    private val packsDir: File
        get() = File(context.filesDir, "theme_packs").apply { mkdirs() }

    private val photosDir: File
        get() = File(context.filesDir, "theme_photos").apply { mkdirs() }

    private val _storageSummary = MutableStateFlow(ThemeStorageSummary())
    val storageSummaryFlow: StateFlow<ThemeStorageSummary> = _storageSummary.asStateFlow()

    val customThemesFlow: Flow<List<KeyboardTheme>> = combine(
        customThemeDao.getAllCustomThemes(),
        settingsRepository.customThemeExtrasFlow
    ) { entities, extrasMap ->
        entities.map { entity ->
            val base = entity.toKeyboardTheme().copy(category = ThemeCategory.CUSTOM)
            val extras = extrasMap[base.id]
            if (extras != null) {
                base.copy(
                    backgroundBlurDp = extras.backgroundBlurDp,
                    backgroundDimAlpha = extras.backgroundDimAlpha,
                    backgroundCropCenter = extras.backgroundCropCenter,
                    keySecondaryColor = extras.keySecondaryColor ?: base.keyColor,
                    keyBorderColor = extras.keyBorderColor,
                    keyBorderWidthDp = extras.keyBorderWidthDp,
                    toolbarColor = extras.toolbarColor ?: base.backgroundColor,
                    secondaryLabelColor = extras.secondaryLabelColor ?: base.keyTextColor,
                    pressedKeyColor = extras.pressedKeyColor ?: base.accentColor,
                    pressedScale = extras.pressedScale,
                    keyShape = extras.keyShape,
                    fontWeight = extras.fontWeight,
                    backdropStyle = extras.backdropStyle,
                    pressAnimation = extras.pressAnimation
                )
            } else {
                base
            }
        }
    }

    val allThemesFlow: Flow<List<KeyboardTheme>> = customThemesFlow.mapListMerge()

    private fun Flow<List<KeyboardTheme>>.mapListMerge(): Flow<List<KeyboardTheme>> =
        combine(this, kotlinx.coroutines.flow.flowOf(ThemePresets.all)) { custom, builtIn ->
            builtIn + custom
        }

    val activeThemeFlow: Flow<KeyboardTheme> = combine(
        settingsRepository.settingsFlow,
        customThemesFlow
    ) { settings, customList ->
        val baseTheme = customList.firstOrNull { it.id == settings.selectedThemeId }
            ?: ThemePresets.findById(settings.selectedThemeId)
        val opacity = settings.keyboardOpacityOverride
        val themed = baseTheme.copy(
            keyboardHeightDp = settings.keyboardHeightDp,
            keySizeScale = settings.keySizeScale,
            fontSizeSp = settings.fontSizeSp,
            cornerRadiusDp = settings.keyCornerRadiusDp,
            keySpacingDp = settings.keySpacingDp,
            shadowIntensity = if (settings.keyShadowEnabled) baseTheme.shadowIntensity.coerceAtLeast(0.35f) else 0f,
            backgroundOpacity = opacity ?: baseTheme.backgroundOpacity,
            keyOpacity = if (opacity != null) (opacity * 0.94f).coerceIn(0.35f, 1f) else baseTheme.keyOpacity,
            pressAnimation = if (settings.keyPressAnimationEnabled) baseTheme.pressAnimation else KeyPressAnimationStyle.NONE
        )
        if (settings.performanceMode) {
            themed.copy(
                isGlassEnabled = false,
                shadowIntensity = 0f,
                backgroundBlurDp = 0f,
                pressAnimation = KeyPressAnimationStyle.NONE
            )
        } else {
            themed
        }
    }

    suspend fun refreshStorageSummary() = withContext(Dispatchers.IO) {
        val packFiles = packsDir.listFiles().orEmpty().filter { it.isFile && it.name.endsWith(".json") }
        val packIds = packFiles.map { it.name.removeSuffix(".json") }.toSet()
        val packSizes = packFiles.associate { it.name.removeSuffix(".json") to it.length() }

        val customThemes = customThemesFlow.first()
        val photoSizes = customThemes.mapNotNull { t ->
            val path = t.backgroundPhotoPath ?: return@mapNotNull null
            val f = File(path)
            if (f.exists()) t.id to f.length() else null
        }.toMap()

        val totalPackBytes = packFiles.sumOf { it.length() }
        val totalPhotoBytes = photosDir.listFiles().orEmpty().filter { it.isFile }.sumOf { it.length() }

        _storageSummary.value = ThemeStorageSummary(
            downloadedPackIds = packIds,
            packSizeBytesById = packSizes,
            photoSizeBytesByThemeId = photoSizes,
            totalCacheBytes = totalPackBytes,
            totalPhotoBytes = totalPhotoBytes
        )
    }

    suspend fun downloadThemePack(theme: KeyboardTheme): Result<Long> = withContext(Dispatchers.IO) {
        runCatching {
            val packJson = exportSingleThemeJson(theme)
            val file = File(packsDir, "${theme.id}.json")
            file.writeText(packJson, Charsets.UTF_8)
            refreshStorageSummary()
            file.length()
        }
    }

    suspend fun removeThemePack(themeId: String) = withContext(Dispatchers.IO) {
        val file = File(packsDir, "$themeId.json")
        if (file.exists()) {
            file.delete()
        }
        refreshStorageSummary()
    }

    /**
     * Clears cached theme packs and orphaned custom photo files without deleting
     * the currently active theme's pack or referenced custom theme photos.
     * Returns total bytes freed.
     */
    suspend fun clearThemeCache(): Long = withContext(Dispatchers.IO) {
        val settings = settingsRepository.settingsFlow.first()
        val activeId = settings.selectedThemeId
        val activePhotoPaths = customThemesFlow.first()
            .mapNotNull { it.backgroundPhotoPath }
            .toSet()

        var freed = 0L
        packsDir.listFiles().orEmpty().forEach { f ->
            if (f.isFile && f.name.removeSuffix(".json") != activeId) {
                val len = f.length()
                if (f.delete()) freed += len
            }
        }
        photosDir.listFiles().orEmpty().forEach { f ->
            if (f.isFile && !activePhotoPaths.contains(f.absolutePath)) {
                val len = f.length()
                if (f.delete()) freed += len
            }
        }
        refreshStorageSummary()
        freed
    }

    suspend fun applyTheme(themeId: String) {
        val preset = ThemePresets.all.firstOrNull { it.id == themeId }
        if (preset != null && preset.isPremiumPack) {
            val packFile = File(packsDir, "${preset.id}.json")
            if (!packFile.exists()) {
                downloadThemePack(preset)
            }
        }
        settingsRepository.setSelectedThemeId(themeId)
    }

    suspend fun saveCustomTheme(theme: KeyboardTheme): KeyboardTheme {
        val id = if (theme.id.isBlank() || theme.isBuiltIn) {
            "custom_${UUID.randomUUID().toString().take(8)}"
        } else {
            theme.id
        }
        val toSave = theme.copy(id = id, isBuiltIn = false, category = ThemeCategory.CUSTOM)
        customThemeDao.upsertTheme(CustomThemeEntity.fromKeyboardTheme(toSave))
        settingsRepository.saveCustomThemeExtras(
            id,
            ThemeStudioExtras(
                backgroundBlurDp = toSave.backgroundBlurDp,
                backgroundDimAlpha = toSave.backgroundDimAlpha,
                backgroundCropCenter = toSave.backgroundCropCenter,
                keySecondaryColor = toSave.keySecondaryColor,
                keyBorderColor = toSave.keyBorderColor,
                keyBorderWidthDp = toSave.keyBorderWidthDp,
                toolbarColor = toSave.toolbarColor,
                secondaryLabelColor = toSave.secondaryLabelColor,
                pressedKeyColor = toSave.pressedKeyColor,
                pressedScale = toSave.pressedScale,
                keyShape = toSave.keyShape,
                fontWeight = toSave.fontWeight,
                backdropStyle = toSave.backdropStyle,
                pressAnimation = toSave.pressAnimation
            )
        )
        refreshStorageSummary()
        return toSave
    }

    suspend fun duplicateTheme(source: KeyboardTheme): KeyboardTheme {
        val copyName = "${source.name} Copy"
        val copiedPhotoPath = source.backgroundPhotoPath?.let { path ->
            copyPhotoFile(path)
        }
        return saveCustomTheme(
            source.copy(
                id = "",
                isBuiltIn = false,
                name = copyName,
                nameMy = copyName,
                category = ThemeCategory.CUSTOM,
                backgroundPhotoPath = copiedPhotoPath
            )
        )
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
        settingsRepository.removeCustomThemeExtras(id)
        settingsRepository.setSelectedThemeId(fallbackThemeId)
        refreshStorageSummary()
    }

    fun exportSingleThemeJson(theme: KeyboardTheme): String {
        val root = JSONObject().apply {
            put("type", "magway_theme")
            put("formatVersion", 3)
            put("id", theme.id)
            put("name", theme.name)
            put("nameMy", theme.nameMy)
            put("backgroundColor", theme.backgroundColor)
            put("backgroundSecondaryColor", theme.backgroundSecondaryColor)
            put("backgroundBlurDp", theme.backgroundBlurDp.toDouble())
            put("backgroundDimAlpha", theme.backgroundDimAlpha.toDouble())
            put("backgroundCropCenter", theme.backgroundCropCenter)
            put("keyColor", theme.keyColor)
            put("keySecondaryColor", theme.keySecondaryColor)
            put("keyBorderColor", theme.keyBorderColor)
            put("keyBorderWidthDp", theme.keyBorderWidthDp.toDouble())
            put("specialKeyColor", theme.specialKeyColor)
            put("toolbarColor", theme.toolbarColor)
            put("keyTextColor", theme.keyTextColor)
            put("secondaryLabelColor", theme.secondaryLabelColor)
            put("accentColor", theme.accentColor)
            put("pressedKeyColor", theme.pressedKeyColor)
            put("pressedScale", theme.pressedScale.toDouble())
            put("keyShape", theme.keyShape.name)
            put("fontWeight", theme.fontWeight.name)
            put("backdropStyle", theme.backdropStyle.name)
            put("pressAnimation", theme.pressAnimation.name)
            put("backgroundOpacity", theme.backgroundOpacity.toDouble())
            put("keyOpacity", theme.keyOpacity.toDouble())
            put("cornerRadiusDp", theme.cornerRadiusDp.toDouble())
            put("keySizeScale", theme.keySizeScale.toDouble())
            put("keyboardHeightDp", theme.keyboardHeightDp.toDouble())
            put("fontSizeSp", theme.fontSizeSp.toDouble())
            put("shadowIntensity", theme.shadowIntensity.toDouble())
            put("keySpacingDp", theme.keySpacingDp.toDouble())
            put("isGlassEnabled", theme.isGlassEnabled)
        }
        theme.backgroundPhotoPath?.let { path ->
            val file = File(path)
            if (file.exists() && file.length() in 1..524_288L) {
                runCatching {
                    val encoded = android.util.Base64.encodeToString(file.readBytes(), android.util.Base64.NO_WRAP)
                    root.put("backgroundPhotoBase64", encoded)
                }
            }
        }
        return root.toString(2)
    }

    suspend fun importSingleThemeJson(json: String): Result<KeyboardTheme> = withContext(Dispatchers.IO) {
        runCatching {
            val o = JSONObject(json)
            require(o.optString("type") == "magway_theme") { "Invalid Magway theme file" }
            val name = o.optString("name", "Imported Theme").ifBlank { "Imported Theme" }
            var photoPath: String? = null
            val b64 = o.optString("backgroundPhotoBase64", "")
            if (b64.isNotBlank()) {
                val bytes = android.util.Base64.decode(b64, android.util.Base64.DEFAULT)
                val outFile = File(photosDir, "bg_import_${System.currentTimeMillis()}.jpg")
                outFile.writeBytes(bytes)
                photoPath = outFile.absolutePath
            }

            val draft = KeyboardTheme(
                id = "",
                name = name,
                nameMy = o.optString("nameMy", name).ifBlank { name },
                isBuiltIn = false,
                category = ThemeCategory.CUSTOM,
                backgroundColor = o.optLong("backgroundColor", 0xFF0B1220),
                backgroundSecondaryColor = o.optLong("backgroundSecondaryColor", 0xFF172542),
                backgroundPhotoPath = photoPath,
                backgroundBlurDp = o.optDouble("backgroundBlurDp", 0.0).toFloat(),
                backgroundDimAlpha = o.optDouble("backgroundDimAlpha", 0.35).toFloat(),
                backgroundCropCenter = o.optBoolean("backgroundCropCenter", true),
                keyColor = o.optLong("keyColor", 0xFF1E2D4A),
                keySecondaryColor = o.optLong("keySecondaryColor", o.optLong("keyColor", 0xFF1E2D4A)),
                keyBorderColor = o.optLong("keyBorderColor", 0x26FFFFFF),
                keyBorderWidthDp = o.optDouble("keyBorderWidthDp", 0.8).toFloat(),
                specialKeyColor = o.optLong("specialKeyColor", 0xFF152038),
                toolbarColor = o.optLong("toolbarColor", o.optLong("backgroundColor", 0xFF0B1220)),
                keyTextColor = o.optLong("keyTextColor", 0xFFF8FAFC),
                secondaryLabelColor = o.optLong("secondaryLabelColor", o.optLong("keyTextColor", 0xFFF8FAFC)),
                accentColor = o.optLong("accentColor", 0xFF38BDF8),
                pressedKeyColor = o.optLong("pressedKeyColor", o.optLong("accentColor", 0xFF38BDF8)),
                pressedScale = o.optDouble("pressedScale", 0.94).toFloat(),
                keyShape = KeyShapeStyle.fromName(o.optString("keyShape", "ROUNDED")),
                fontWeight = ThemeFontWeight.fromName(o.optString("fontWeight", "NORMAL")),
                backdropStyle = ThemeBackdropStyle.fromName(o.optString("backdropStyle", "LINEAR_GRADIENT")),
                pressAnimation = KeyPressAnimationStyle.fromName(o.optString("pressAnimation", "SCALE_SPRING")),
                backgroundOpacity = o.optDouble("backgroundOpacity", 0.95).toFloat(),
                keyOpacity = o.optDouble("keyOpacity", 0.86).toFloat(),
                cornerRadiusDp = o.optDouble("cornerRadiusDp", 12.0).toFloat(),
                keySizeScale = o.optDouble("keySizeScale", 1.0).toFloat(),
                keyboardHeightDp = o.optDouble("keyboardHeightDp", 258.0).toFloat(),
                fontSizeSp = o.optDouble("fontSizeSp", 19.0).toFloat(),
                shadowIntensity = o.optDouble("shadowIntensity", 0.45).toFloat(),
                keySpacingDp = o.optDouble("keySpacingDp", 4.5).toFloat(),
                isGlassEnabled = o.optBoolean("isGlassEnabled", true)
            )
            saveCustomTheme(draft)
        }
    }

    suspend fun importBackgroundPhoto(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val outFile = File(photosDir, "bg_${System.currentTimeMillis()}.jpg")

            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            }
            val maxDim = maxOf(boundsOptions.outWidth, boundsOptions.outHeight).coerceAtLeast(1)
            var sampleSize = 1
            while (maxDim / sampleSize > 1024) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: return@runCatching null

            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 82, fos)
            }
            bitmap.recycle()
            outFile.absolutePath
        }.getOrNull()
    }

    private suspend fun copyPhotoFile(sourcePath: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val src = File(sourcePath)
            if (!src.exists()) return@runCatching null
            val dst = File(photosDir, "bg_dup_${System.currentTimeMillis()}.jpg")
            src.copyTo(dst, overwrite = true)
            dst.absolutePath
        }.getOrNull()
    }
}
