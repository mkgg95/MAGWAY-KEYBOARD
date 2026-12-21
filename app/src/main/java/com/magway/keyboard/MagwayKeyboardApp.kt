package com.magway.keyboard

import android.app.Application
import android.content.ComponentCallbacks2
import coil.Coil
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.magway.keyboard.data.ClipboardRepository
import com.magway.keyboard.data.MagwayDatabase
import com.magway.keyboard.settings.SettingsRepository
import com.magway.keyboard.suggestion.MyanmarDictionary
import com.magway.keyboard.suggestion.PersonalDictionary
import com.magway.keyboard.suggestion.SuggestionEngine
import com.magway.keyboard.theme.ThemeRepository

class MagwayKeyboardApp : Application(), ImageLoaderFactory {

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

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.12)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(16L * 1024L * 1024L)
                    .build()
            }
            .allowRgb565(true)
            .crossfade(false)
            .respectCacheHeaders(false)
            .build()
    }

    @Suppress("DEPRECATION")
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
            Coil.imageLoader(this).memoryCache?.clear()
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        Coil.imageLoader(this).memoryCache?.clear()
    }
}
