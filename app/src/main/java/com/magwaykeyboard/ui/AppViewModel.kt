package com.magwaykeyboard.ui

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.magwaykeyboard.MagwayKeyboardApp
import com.magwaykeyboard.data.ClipboardEntryEntity
import com.magwaykeyboard.data.PersonalWordEntity
import com.magwaykeyboard.keyboard.MagwayInputMethodService
import com.magwaykeyboard.settings.KeyboardSettings
import com.magwaykeyboard.theme.KeyboardTheme
import com.magwaykeyboard.theme.ThemePresets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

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
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemePresets.all.first())

    val personalWordsState: StateFlow<List<PersonalWordEntity>> = personalDictionary.allWordsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val clipboardEntriesState: StateFlow<List<ClipboardEntryEntity>> = clipboardRepository.recentEntriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _imeStatus = MutableStateFlow(ImeStatus())
    val imeStatus: StateFlow<ImeStatus> = _imeStatus.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            suggestionEngine.initialize()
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

    fun importBackgroundPhoto(uri: Uri, onResult: (String?) -> Unit) = viewModelScope.launch {
        val path = themeRepository.importBackgroundPhoto(uri)
        onResult(path)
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

    fun setSoundEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setSoundEnabled(enabled)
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

    fun setSuggestionsEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setSuggestionsEnabled(enabled)
    }

    fun setAutoCorrectEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setAutoCorrectEnabled(enabled)
    }

    fun setClipboardHistoryEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setClipboardHistoryEnabled(enabled)
    }

    fun setLanguageEnabled(code: String, enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setLanguageEnabled(code, enabled)
    }

    fun setActiveLanguage(code: String) = viewModelScope.launch {
        settingsRepository.setActiveLanguage(code)
    }

    fun setJapaneseKatakana(katakana: Boolean) = viewModelScope.launch {
        settingsRepository.setJapaneseKatakana(katakana)
    }
}
