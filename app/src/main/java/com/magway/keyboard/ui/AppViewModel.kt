package com.magway.keyboard.ui

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.magway.keyboard.MagwayKeyboardApp
import com.magway.keyboard.data.BackupManager
import com.magway.keyboard.data.ClipboardEntryEntity
import com.magway.keyboard.data.PersonalWordEntity
import com.magway.keyboard.keyboard.MagwayInputMethodService
import com.magway.keyboard.settings.KeyboardSettings
import com.magway.keyboard.theme.KeyboardTheme
import com.magway.keyboard.theme.ThemeCategory
import com.magway.keyboard.theme.ThemePresets
import com.magway.keyboard.theme.ThemeStorageSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ImeStatus(
    val isEnabledInSettings: Boolean = false,
    val isSelectedAsDefault: Boolean = false
)

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MagwayKeyboardApp
    val settingsRepository = app.settingsRepository
    val themeRepository = app.themeRepository
    val personalDictionary = app.personalDictionary
    val suggestionEngine = app.suggestionEngine
    val clipboardRepository = app.clipboardRepository

    val settingsState: StateFlow<KeyboardSettings> = settingsRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), KeyboardSettings())

    val allThemesState: StateFlow<List<KeyboardTheme>> = themeRepository.allThemesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemePresets.all)

    val activeThemeState: StateFlow<KeyboardTheme> = themeRepository.activeThemeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemePresets.findById("minimal_white"))

    val personalWordsState: StateFlow<List<PersonalWordEntity>> = personalDictionary.allWordsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val clipboardEntriesState: StateFlow<List<ClipboardEntryEntity>> = clipboardRepository.recentEntriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val themeStorageState: StateFlow<ThemeStorageSummary> = themeRepository.storageSummaryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeStorageSummary())

    private val _hasLoadedSettings = MutableStateFlow(false)
    val hasLoadedSettings: StateFlow<Boolean> = _hasLoadedSettings.asStateFlow()

    private val _imeStatus = MutableStateFlow(ImeStatus())
    val imeStatus: StateFlow<ImeStatus> = _imeStatus.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settingsFlow.first()
            _hasLoadedSettings.value = true
        }
        viewModelScope.launch(Dispatchers.IO) {
            suggestionEngine.initialize()
            themeRepository.refreshStorageSummary()
        }
        refreshImeStatus()
    }

    fun refreshImeStatus() {
        val context = getApplication<Application>()
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        val expectedComponent = ComponentName(context, MagwayInputMethodService::class.java)
        val expectedId = expectedComponent.flattenToShortString()
        val fullId = expectedComponent.flattenToString()

        val enabled = imm?.enabledInputMethodList?.any {
            it.packageName == context.packageName || it.id == expectedId || it.id == fullId
        } == true

        val defaultIme = runCatching {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        }.getOrNull().orEmpty()

        val isDefault = defaultIme == expectedId ||
            defaultIme == fullId ||
            defaultIme.startsWith("${context.packageName}/")

        _imeStatus.value = ImeStatus(
            isEnabledInSettings = enabled,
            isSelectedAsDefault = isDefault
        )
    }

    fun applyTheme(themeId: String) = viewModelScope.launch {
        themeRepository.applyTheme(themeId)
    }

    fun downloadThemePack(theme: KeyboardTheme, onResult: (Result<Long>) -> Unit = {}) = viewModelScope.launch {
        val result = themeRepository.downloadThemePack(theme)
        onResult(result)
    }

    fun removeThemePack(themeId: String) = viewModelScope.launch {
        themeRepository.removeThemePack(themeId)
    }

    fun clearThemeCache(onCleared: (Long) -> Unit = {}) = viewModelScope.launch {
        val freed = themeRepository.clearThemeCache()
        onCleared(freed)
    }

    fun toggleFavoriteTheme(themeId: String) = viewModelScope.launch {
        settingsRepository.toggleFavoriteTheme(themeId)
    }

    fun saveAndApplyCustomTheme(theme: KeyboardTheme, onSaved: (KeyboardTheme) -> Unit = {}) = viewModelScope.launch {
        val saved = themeRepository.saveCustomTheme(theme)
        themeRepository.applyTheme(saved.id)
        onSaved(saved)
    }

    fun renameCustomTheme(id: String, newName: String) = viewModelScope.launch {
        themeRepository.renameCustomTheme(id, newName)
    }

    fun deleteCustomTheme(id: String) = viewModelScope.launch {
        themeRepository.deleteCustomTheme(id)
    }

    fun duplicateTheme(source: KeyboardTheme, onDuplicated: (KeyboardTheme) -> Unit = {}) = viewModelScope.launch {
        val copy = themeRepository.duplicateTheme(source)
        themeRepository.applyTheme(copy.id)
        onDuplicated(copy)
    }

    fun exportThemeJsonToUri(theme: KeyboardTheme, uri: Uri, onResult: (Result<Unit>) -> Unit) = viewModelScope.launch {
        val result = withContext(Dispatchers.IO) {
            runCatching {
                val json = themeRepository.exportSingleThemeJson(theme)
                val stream = getApplication<Application>().contentResolver.openOutputStream(uri)
                    ?: error("Cannot open destination file")
                stream.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                    out.flush()
                }
            }
        }
        onResult(result)
    }

    fun importThemeJsonFromUri(uri: Uri, onResult: (Result<KeyboardTheme>) -> Unit) = viewModelScope.launch {
        val result = withContext(Dispatchers.IO) {
            runCatching {
                val stream = getApplication<Application>().contentResolver.openInputStream(uri)
                    ?: error("Cannot open theme file")
                val json = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val imported = themeRepository.importSingleThemeJson(json).getOrThrow()
                themeRepository.applyTheme(imported.id)
                imported
            }
        }
        onResult(result)
    }

    fun importBackgroundPhoto(uri: Uri, onResult: (String?) -> Unit) = viewModelScope.launch {
        val path = themeRepository.importBackgroundPhoto(uri)
        onResult(path)
    }

    fun importStickerPhoto(uri: Uri, onResult: (String?) -> Unit) = viewModelScope.launch {
        val path = themeRepository.importStickerPhoto(uri)
        onResult(path)
    }

    fun importKeyBackgroundImage(uri: Uri, onResult: (String?) -> Unit) = viewModelScope.launch {
        val path = themeRepository.importKeyBackgroundImage(uri)
        onResult(path)
    }

    fun saveCustomThemeDraft(theme: KeyboardTheme, onSaved: (KeyboardTheme) -> Unit = {}) = viewModelScope.launch {
        val saved = themeRepository.saveCustomTheme(theme)
        onSaved(saved)
    }

    fun addPersonalWord(word: String, shortcut: String) = viewModelScope.launch {
        personalDictionary.addWord(word, shortcut)
        suggestionEngine.refreshPersonalWords()
    }

    fun updatePersonalWord(id: Int, word: String, shortcut: String) = viewModelScope.launch {
        personalDictionary.updateWord(id, word, shortcut)
        suggestionEngine.refreshPersonalWords()
    }

    fun deletePersonalWord(id: Int) = viewModelScope.launch {
        personalDictionary.deleteWord(id)
        suggestionEngine.refreshPersonalWords()
    }

    fun clearClipboardHistory() = viewModelScope.launch {
        clipboardRepository.clearAll()
    }

    fun clearClipboardUnpinned() = viewModelScope.launch {
        clipboardRepository.clearUnpinned()
    }

    fun togglePinClipboardItem(id: Int, currentlyPinned: Boolean) = viewModelScope.launch {
        clipboardRepository.togglePinned(id, currentlyPinned)
    }

    fun deleteClipboardItem(id: Int) = viewModelScope.launch {
        clipboardRepository.deleteEntry(id)
    }

    fun setAppUiLanguage(code: String) = viewModelScope.launch {
        settingsRepository.setAppUiLanguage(code)
    }

    fun setSoundEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setSoundEnabled(enabled)
    }

    fun setSoundVolume(volume: Float) = viewModelScope.launch {
        settingsRepository.setSoundVolume(volume)
    }

    fun setVibrationEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setVibrationEnabled(enabled)
    }

    fun setVibrationIntensity(intensity: Int) = viewModelScope.launch {
        settingsRepository.setVibrationIntensity(intensity)
    }

    fun setKeyboardHeightDp(heightDp: Float) = viewModelScope.launch {
        settingsRepository.setKeyboardHeightDp(heightDp)
    }

    fun setKeySizeScale(scale: Float) = viewModelScope.launch {
        settingsRepository.setKeySizeScale(scale)
    }

    fun setFontSizeSp(sizeSp: Float) = viewModelScope.launch {
        settingsRepository.setFontSizeSp(sizeSp)
    }

    fun setKeyboardFontStyle(style: String) = viewModelScope.launch {
        settingsRepository.setKeyboardFontStyle(style)
    }

    fun setLedMode(modeId: String) = viewModelScope.launch {
        settingsRepository.setLedMode(modeId)
    }

    fun setLedIntensity(intensity: Float) = viewModelScope.launch {
        settingsRepository.setLedIntensity(intensity)
    }

    fun setLedSpeed(speed: Float) = viewModelScope.launch {
        settingsRepository.setLedSpeed(speed)
    }

    fun setEmbossedTextEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setEmbossedTextEnabled(enabled)
    }

    fun setEmbossedTextDepth(depth: Float) = viewModelScope.launch {
        settingsRepository.setEmbossedTextDepth(depth)
    }

    fun importCustomFontFromUri(uri: Uri, onResult: (Result<String>) -> Unit) = viewModelScope.launch {
        val result = withContext(Dispatchers.IO) {
            runCatching {
                val appCtx = getApplication<Application>()
                val fontsDir = java.io.File(appCtx.filesDir, "fonts").apply { mkdirs() }
                val destFile = java.io.File(fontsDir, "custom_keyboard_font.ttf")
                val inputStream = appCtx.contentResolver.openInputStream(uri)
                    ?: error("Font ဖိုင်ကို ဖွင့်၍မရပါ")
                inputStream.use { input ->
                    destFile.outputStream().use { out -> input.copyTo(out) }
                }
                if (destFile.length() < 1024L || destFile.length() > 25L * 1024L * 1024L) {
                    destFile.delete()
                    error("မှန်ကန်သော .ttf / .otf Font ဖိုင် မဟုတ်ပါ")
                }
                // Validate that Android can actually parse the typeface before saving it.
                android.graphics.Typeface.createFromFile(destFile)
                    ?: error("ဤ Font ဖိုင်ကို ဖတ်၍မရပါ")
                val displayName = appCtx.contentResolver.query(
                    uri,
                    arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }?.takeIf { it.isNotBlank() } ?: "Custom Font.ttf"
                settingsRepository.setCustomFont(destFile.absolutePath, displayName)
                displayName
            }
        }
        onResult(result)
    }

    fun clearCustomFont() = viewModelScope.launch {
        withContext(Dispatchers.IO) {
            val fontsDir = java.io.File(getApplication<Application>().filesDir, "fonts")
            java.io.File(fontsDir, "custom_keyboard_font.ttf").delete()
        }
        settingsRepository.setCustomFont(null, null)
    }

    fun setKeyCornerRadiusDp(radiusDp: Float) = viewModelScope.launch {
        settingsRepository.setKeyCornerRadiusDp(radiusDp)
    }

    fun setKeySpacingDp(spacingDp: Float) = viewModelScope.launch {
        settingsRepository.setKeySpacingDp(spacingDp)
    }

    fun setSecondaryLabelSizeSp(sizeSp: Float) = viewModelScope.launch {
        settingsRepository.setSecondaryLabelSizeSp(sizeSp)
    }

    fun setNumberRowEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setNumberRowEnabled(enabled)
    }

    fun setKeyPopupEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setKeyPopupEnabled(enabled)
    }

    fun setSecondaryLabelsEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setSecondaryLabelsEnabled(enabled)
    }

    fun setLongPressDurationMs(durationMs: Int) = viewModelScope.launch {
        settingsRepository.setLongPressDurationMs(durationMs)
    }

    fun setAutoCapitalizationEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setAutoCapitalizationEnabled(enabled)
    }

    fun setDoubleSpacePeriodEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setDoubleSpacePeriodEnabled(enabled)
    }

    fun setAutoInsertSpaceEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setAutoInsertSpaceEnabled(enabled)
    }

    fun setSuggestionsEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setSuggestionsEnabled(enabled)
    }

    fun setNextWordSuggestionsEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setNextWordSuggestionsEnabled(enabled)
    }

    fun setAutoCorrectEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setAutoCorrectEnabled(enabled)
    }

    fun setSpellCheckingEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setSpellCheckingEnabled(enabled)
    }

    fun setEmojiSuggestionsEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setEmojiSuggestionsEnabled(enabled)
    }

    fun setSuggestionLanguage(lang: String) = viewModelScope.launch {
        settingsRepository.setSuggestionLanguage(lang)
    }

    fun setVoiceLanguageCode(code: String) = viewModelScope.launch {
        settingsRepository.setVoiceLanguageCode(code)
    }

    fun setToolbarEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setToolbarEnabled(enabled)
    }

    fun setToolbarItems(items: List<String>) = viewModelScope.launch {
        settingsRepository.setToolbarItems(items)
    }

    fun resetToolbarItems() = viewModelScope.launch {
        settingsRepository.resetToolbarItems()
    }

    fun setKeyPressAnimationEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setKeyPressAnimationEnabled(enabled)
    }

    fun setAnimationSpeedPercent(percent: Int) = viewModelScope.launch {
        settingsRepository.setAnimationSpeedPercent(percent)
    }

    fun setShowLanguageOnSpacebar(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setShowLanguageOnSpacebar(enabled)
    }

    fun setGlobeKeyEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setGlobeKeyEnabled(enabled)
    }

    fun setMyanmarLayoutStyle(style: String) = viewModelScope.launch {
        settingsRepository.setMyanmarLayoutStyle(style)
    }

    fun setKeyShadowEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setKeyShadowEnabled(enabled)
    }

    fun setKeyboardOpacityOverride(opacity: Float?) = viewModelScope.launch {
        settingsRepository.setKeyboardOpacityOverride(opacity)
    }

    fun setOnboardingCompleted(completed: Boolean) = viewModelScope.launch {
        settingsRepository.setOnboardingCompleted(completed)
    }

    fun setOneHandedMode(mode: String) = viewModelScope.launch {
        settingsRepository.setOneHandedMode(mode)
    }

    fun saveAppearanceCustomization(
        baseTheme: KeyboardTheme,
        backgroundColor: Long,
        backgroundSecondaryColor: Long,
        keyColor: Long,
        keySecondaryColor: Long,
        specialKeyColor: Long,
        keyTextColor: Long,
        keyShape: com.magway.keyboard.theme.KeyShapeStyle,
        pressAnimation: com.magway.keyboard.theme.KeyPressAnimationStyle,
        keyboardHeightDp: Float,
        keySizeScale: Float,
        fontSizeSp: Float,
        cornerRadiusDp: Float,
        keySpacingDp: Float,
        secondaryLabelSizeSp: Float,
        keyShadowEnabled: Boolean,
        keyPressAnimationEnabled: Boolean,
        opacityOverride: Float?
    ) = viewModelScope.launch {
        settingsRepository.setKeyboardHeightDp(keyboardHeightDp)
        settingsRepository.setKeySizeScale(keySizeScale)
        settingsRepository.setFontSizeSp(fontSizeSp)
        settingsRepository.setKeyCornerRadiusDp(cornerRadiusDp)
        settingsRepository.setKeySpacingDp(keySpacingDp)
        settingsRepository.setSecondaryLabelSizeSp(secondaryLabelSizeSp)
        settingsRepository.setKeyShadowEnabled(keyShadowEnabled)
        settingsRepository.setKeyPressAnimationEnabled(keyPressAnimationEnabled)
        settingsRepository.setKeyboardOpacityOverride(opacityOverride)

        val visualChanged = backgroundColor != baseTheme.backgroundColor ||
            backgroundSecondaryColor != baseTheme.backgroundSecondaryColor ||
            keyColor != baseTheme.keyColor ||
            keySecondaryColor != baseTheme.keySecondaryColor ||
            specialKeyColor != baseTheme.specialKeyColor ||
            keyTextColor != baseTheme.keyTextColor ||
            keyShape != baseTheme.keyShape ||
            pressAnimation != baseTheme.pressAnimation

        if (visualChanged) {
            val targetId = if (baseTheme.isBuiltIn) "" else baseTheme.id
            val draft = baseTheme.copy(
                id = targetId,
                isBuiltIn = false,
                name = if (baseTheme.isBuiltIn) "Custom ${baseTheme.name}" else baseTheme.name,
                nameMy = if (baseTheme.isBuiltIn) "ကိုယ်ပိုင် ${baseTheme.nameMy}" else baseTheme.nameMy,
                category = ThemeCategory.CUSTOM,
                backgroundColor = backgroundColor,
                backgroundSecondaryColor = backgroundSecondaryColor,
                keyColor = keyColor,
                keySecondaryColor = keySecondaryColor,
                specialKeyColor = specialKeyColor,
                keyTextColor = keyTextColor,
                secondaryLabelColor = keyTextColor,
                keyShape = keyShape,
                pressAnimation = pressAnimation,
                keyboardHeightDp = keyboardHeightDp,
                keySizeScale = keySizeScale,
                fontSizeSp = fontSizeSp,
                cornerRadiusDp = cornerRadiusDp,
                keySpacingDp = keySpacingDp,
                shadowIntensity = if (keyShadowEnabled) baseTheme.shadowIntensity.coerceAtLeast(0.45f) else 0f
            )
            val saved = themeRepository.saveCustomTheme(draft)
            themeRepository.applyTheme(saved.id)
        }
    }

    fun setClipboardHistoryEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setClipboardHistoryEnabled(enabled)
    }

    fun setDefaultMyanmarDigits(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setDefaultMyanmarDigits(enabled)
    }

    fun setDefaultEmojiSkinTone(skinTone: String) = viewModelScope.launch {
        settingsRepository.setDefaultEmojiSkinTone(skinTone)
    }

    fun clearRecentEmojis() = viewModelScope.launch {
        settingsRepository.clearRecentEmojis()
    }

    fun setLanguageEnabled(code: String, enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setLanguageEnabled(code, enabled)
    }

    fun moveEnabledLanguage(code: String, delta: Int) = viewModelScope.launch {
        settingsRepository.moveEnabledLanguage(code, delta)
    }

    fun setActiveLanguage(code: String) = viewModelScope.launch {
        settingsRepository.setActiveLanguage(code)
    }

    fun setJapaneseKatakana(katakana: Boolean) = viewModelScope.launch {
        settingsRepository.setJapaneseKatakana(katakana)
    }

    fun setHighContrastMode(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setHighContrastMode(enabled)
    }

    fun setReducedMotion(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setReducedMotion(enabled)
    }

    fun setPerformanceMode(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setPerformanceMode(enabled)
    }

    fun resetTypingSettings() = viewModelScope.launch {
        settingsRepository.resetTypingSettings()
    }

    fun resetAppearanceSettings() = viewModelScope.launch {
        settingsRepository.resetAppearanceSettings()
    }

    fun resetAllSettings() = viewModelScope.launch {
        settingsRepository.resetAllSettings()
    }

    fun exportBackupToUri(uri: Uri, onResult: (Result<Int>) -> Unit) = viewModelScope.launch {
        val result = withContext(Dispatchers.IO) {
            runCatching {
                val settings = settingsRepository.settingsFlow.first()
                val words = personalDictionary.loadAllOnce()
                val customThemes = themeRepository.customThemesFlow.first()
                val json = BackupManager.serializeToJson(settings, words, customThemes)
                val stream = getApplication<Application>().contentResolver.openOutputStream(uri)
                    ?: error("Cannot open destination file")
                stream.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                    out.flush()
                }
                words.size + customThemes.size
            }
        }
        onResult(result)
    }

    fun importBackupFromUri(uri: Uri, onResult: (Result<Int>) -> Unit) = viewModelScope.launch {
        val result = withContext(Dispatchers.IO) {
            runCatching {
                val stream = getApplication<Application>().contentResolver.openInputStream(uri)
                    ?: error("Cannot open backup file")
                val json = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val payload = BackupManager.parseFromJson(json).getOrThrow()

                settingsRepository.applySettingsSnapshot(payload.settings)

                val existingWords = personalDictionary.loadAllOnce().map { it.word }.toSet()
                var addedCount = 0
                payload.personalWords.forEach { w ->
                    if (!existingWords.contains(w.word)) {
                        personalDictionary.addWord(w.word, w.shortcut)
                        addedCount++
                    }
                }
                payload.customThemes.forEach { theme ->
                    themeRepository.saveCustomTheme(theme)
                    addedCount++
                }
                suggestionEngine.refreshPersonalWords()
                addedCount
            }
        }
        onResult(result)
    }
}
