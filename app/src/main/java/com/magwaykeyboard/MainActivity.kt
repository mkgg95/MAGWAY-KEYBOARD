package com.magwaykeyboard

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.magwaykeyboard.theme.KeyboardTheme
import com.magwaykeyboard.theme.ThemeCategory
import com.magwaykeyboard.theme.ThemePresets
import com.magwaykeyboard.ui.AppViewModel
import com.magwaykeyboard.ui.LocalAppStrings
import com.magwaykeyboard.ui.appStringsFor
import com.magwaykeyboard.ui.components.LocalReducedMotion
import com.magwaykeyboard.ui.screens.AboutScreen
import com.magwaykeyboard.ui.screens.AccessibilitySettingsScreen
import com.magwaykeyboard.ui.screens.ActivationGuideScreen
import com.magwaykeyboard.ui.screens.AppearanceSettingsScreen
import com.magwaykeyboard.ui.screens.ClipboardSettingsScreen
import com.magwaykeyboard.ui.screens.DataBackupScreen
import com.magwaykeyboard.ui.screens.EmojiSymbolsSettingsScreen
import com.magwaykeyboard.ui.screens.HelpCenterScreen
import com.magwaykeyboard.ui.screens.KeyboardPreviewScreen
import com.magwaykeyboard.ui.screens.LanguageSettingsScreen
import com.magwaykeyboard.ui.screens.PersonalDictionaryScreen
import com.magwaykeyboard.ui.screens.PrivacyScreen
import com.magwaykeyboard.ui.screens.SettingsHubScreen
import com.magwaykeyboard.ui.screens.SoundVibrationSettingsScreen
import com.magwaykeyboard.ui.screens.SuggestionsSettingsScreen
import com.magwaykeyboard.ui.screens.ThemeEditorScreen
import com.magwaykeyboard.ui.screens.ThemeGalleryScreen
import com.magwaykeyboard.ui.screens.ToolbarSettingsScreen
import com.magwaykeyboard.ui.screens.TypingSettingsScreen
import com.magwaykeyboard.ui.screens.VoiceTypingSettingsScreen
import com.magwaykeyboard.ui.screens.WelcomeScreen
import com.magwaykeyboard.ui.theme.MagwayAppTheme

private object Routes {
    const val WELCOME = "welcome"
    const val ACTIVATION = "activation"
    const val PREVIEW = "preview"
    const val THEMES = "themes"
    const val THEME_EDITOR = "theme_editor"
    const val SETTINGS = "settings"
    const val LANGUAGE_SETTINGS = "language_settings"
    const val TYPING_SETTINGS = "typing_settings"
    const val VOICE_SETTINGS = "voice_settings"
    const val SUGGESTIONS_SETTINGS = "suggestions_settings"
    const val PERSONAL_DICTIONARY = "personal_dictionary"
    const val APPEARANCE_SETTINGS = "appearance_settings"
    const val SOUND_SETTINGS = "sound_settings"
    const val TOOLBAR_SETTINGS = "toolbar_settings"
    const val CLIPBOARD_SETTINGS = "clipboard_settings"
    const val EMOJI_SETTINGS = "emoji_settings"
    const val ACCESSIBILITY_SETTINGS = "accessibility_settings"
    const val PRIVACY = "privacy"
    const val DATA_BACKUP = "data_backup"
    const val ABOUT = "about"
    const val HELP = "help"
}

private data class TopTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val rawRoute = intent?.getStringExtra("initial_route")
        val requestMicPermission = rawRoute == "request_mic"
        val startRoute = when (rawRoute) {
            Routes.THEMES, Routes.SETTINGS, Routes.PREVIEW, Routes.APPEARANCE_SETTINGS -> rawRoute
            "request_mic" -> Routes.VOICE_SETTINGS
            else -> Routes.WELCOME
        }

        setContent {
            MagwayAppTheme {
                MagwayAppRoot(
                    startRoute = startRoute,
                    requestMicOnLaunch = requestMicPermission
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MagwayAppRoot(
    startRoute: String = Routes.WELCOME,
    requestMicOnLaunch: Boolean = false,
    vm: AppViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: startRoute

    val settings by vm.settingsState.collectAsStateWithLifecycle()
    val allThemes by vm.allThemesState.collectAsStateWithLifecycle()
    val activeTheme by vm.activeThemeState.collectAsStateWithLifecycle()
    val personalWords by vm.personalWordsState.collectAsStateWithLifecycle()
    val clipboardEntries by vm.clipboardEntriesState.collectAsStateWithLifecycle()
    val themeStorage by vm.themeStorageState.collectAsStateWithLifecycle()
    val imeStatus by vm.imeStatus.collectAsStateWithLifecycle()

    val strings = appStringsFor(settings.appUiLanguage)
    var themeBeingEdited by remember { mutableStateOf<KeyboardTheme>(ThemePresets.all.first()) }
    var showMicRequestDialog by remember { mutableStateOf(requestMicOnLaunch) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        showMicRequestDialog = false
    }

    LaunchedEffect(requestMicOnLaunch) {
        if (requestMicOnLaunch) {
            showMicRequestDialog = true
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                vm.refreshImeStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Bottom Tabs matched to Screen 3: Home | Themes | Custom | Settings
    val tabs = remember(strings) {
        listOf(
            TopTab(Routes.WELCOME, strings.tabHome, Icons.Rounded.Home, Icons.Outlined.Home),
            TopTab(Routes.THEMES, strings.tabThemes, Icons.Rounded.Palette, Icons.Outlined.Palette),
            TopTab(Routes.APPEARANCE_SETTINGS, "Custom", Icons.Rounded.Brush, Icons.Outlined.Brush),
            TopTab(Routes.SETTINGS, strings.tabSettings, Icons.Rounded.Settings, Icons.Outlined.Settings)
        )
    }

    val isTopLevelRoute = tabs.any { it.route == currentRoute }
    val hasCustomHeader = currentRoute == Routes.WELCOME ||
        currentRoute == Routes.PREVIEW ||
        currentRoute == Routes.THEMES ||
        currentRoute == Routes.SETTINGS ||
        currentRoute == Routes.APPEARANCE_SETTINGS

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    CompositionLocalProvider(
        LocalReducedMotion provides settings.reducedMotion,
        LocalAppStrings provides strings
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 680.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    if (!hasCustomHeader) {
                        val title = when (currentRoute) {
                            Routes.ACTIVATION -> strings.titleActivation
                            Routes.THEME_EDITOR -> strings.titleThemeEditor
                            Routes.LANGUAGE_SETTINGS -> strings.titleLanguages
                            Routes.TYPING_SETTINGS -> strings.titleTyping
                            Routes.VOICE_SETTINGS -> strings.titleVoiceTyping
                            Routes.SUGGESTIONS_SETTINGS -> strings.titleSuggestions
                            Routes.PERSONAL_DICTIONARY -> strings.titlePersonalDict
                            Routes.SOUND_SETTINGS -> strings.titleSoundVibration
                            Routes.TOOLBAR_SETTINGS -> strings.titleToolbar
                            Routes.CLIPBOARD_SETTINGS -> strings.titleClipboard
                            Routes.EMOJI_SETTINGS -> strings.titleEmoji
                            Routes.ACCESSIBILITY_SETTINGS -> strings.titleAccessibility
                            Routes.PRIVACY -> strings.titlePrivacy
                            Routes.DATA_BACKUP -> strings.titleBackup
                            Routes.ABOUT -> strings.titleAbout
                            Routes.HELP -> strings.titleHelp
                            else -> strings.appTitle
                        }
                        TopAppBar(
                            title = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            navigationIcon = {
                                IconButton(
                                    onClick = { navController.popBackStack() },
                                    modifier = Modifier.testTag("back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back"
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background
                            )
                        )
                    }
                },
                bottomBar = {
                    if (!useRail && isTopLevelRoute) {
                        NavigationBar(
                            containerColor = Color.White,
                            tonalElevation = 0.dp
                        ) {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail && isTopLevelRoute) {
                        NavigationRail(
                            containerColor = Color.White
                        ) {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = startRoute,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(Routes.WELCOME) {
                            WelcomeScreen(
                                imeStatus = imeStatus,
                                settings = settings,
                                activeTheme = activeTheme,
                                onStartActivation = { navController.navigate(Routes.ACTIVATION) },
                                onOpenPreview = { navController.navigate(Routes.PREVIEW) },
                                onOpenThemes = { navigateTopLevel(Routes.THEMES) },
                                onOpenLanguages = { navController.navigate(Routes.LANGUAGE_SETTINGS) },
                                onOpenAppearance = { navigateTopLevel(Routes.APPEARANCE_SETTINGS) },
                                onOpenClipboard = { navController.navigate(Routes.CLIPBOARD_SETTINGS) },
                                onOpenVoiceSettings = { navController.navigate(Routes.VOICE_SETTINGS) },
                                onOpenHelp = { navController.navigate(Routes.HELP) }
                            )
                        }
                        composable(Routes.ACTIVATION) {
                            ActivationGuideScreen(
                                imeStatus = imeStatus,
                                onRefreshStatus = vm::refreshImeStatus,
                                onGoToPreview = { navController.navigate(Routes.PREVIEW) },
                                onOpenHelp = { navController.navigate(Routes.HELP) }
                            )
                        }
                        composable(Routes.PREVIEW) {
                            KeyboardPreviewScreen(
                                activeTheme = activeTheme,
                                settings = settings,
                                onHeightChange = vm::setKeyboardHeightDp,
                                onToggleNumberRow = vm::setNumberRowEnabled,
                                onOpenThemes = { navigateTopLevel(Routes.THEMES) },
                                onOpenSettings = { navigateTopLevel(Routes.SETTINGS) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Routes.THEMES) {
                            ThemeGalleryScreen(
                                allThemes = allThemes,
                                activeThemeId = activeTheme.id,
                                favoriteThemeIds = settings.favoriteThemeIds,
                                recentThemeIds = settings.recentThemeIds,
                                storageSummary = themeStorage,
                                onApplyTheme = vm::applyTheme,
                                onDownloadThemePack = vm::downloadThemePack,
                                onRemoveThemePack = vm::removeThemePack,
                                onClearThemeCache = vm::clearThemeCache,
                                onToggleFavoriteTheme = vm::toggleFavoriteTheme,
                                onCreateCustomTheme = {
                                    themeBeingEdited = activeTheme.copy(
                                        id = "",
                                        isBuiltIn = false,
                                        name = "My Custom Theme",
                                        category = ThemeCategory.CUSTOM
                                    )
                                    navController.navigate(Routes.THEME_EDITOR)
                                },
                                onEditTheme = { chosen ->
                                    themeBeingEdited = chosen
                                    navController.navigate(Routes.THEME_EDITOR)
                                },
                                onDuplicateTheme = { source ->
                                    vm.duplicateTheme(source)
                                },
                                onExportThemeJson = vm::exportThemeJsonToUri,
                                onImportThemeJson = vm::importThemeJsonFromUri,
                                onRenameTheme = vm::renameCustomTheme,
                                onDeleteTheme = vm::deleteCustomTheme
                            )
                        }
                        composable(Routes.THEME_EDITOR) {
                            ThemeEditorScreen(
                                initialTheme = themeBeingEdited,
                                onImportPhoto = vm::importBackgroundPhoto,
                                onSaveAndApply = { savedDraft ->
                                    vm.saveAndApplyCustomTheme(savedDraft) {
                                        navController.popBackStack()
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable(Routes.SETTINGS) {
                            SettingsHubScreen(
                                settings = settings,
                                activeTheme = activeTheme,
                                personalWordsCount = personalWords.size,
                                clipboardCount = clipboardEntries.size,
                                onSetAppUiLanguage = vm::setAppUiLanguage,
                                onOpenActivation = { navController.navigate(Routes.ACTIVATION) },
                                onOpenLanguage = { navController.navigate(Routes.LANGUAGE_SETTINGS) },
                                onOpenTyping = { navController.navigate(Routes.TYPING_SETTINGS) },
                                onOpenSuggestions = { navController.navigate(Routes.SUGGESTIONS_SETTINGS) },
                                onOpenPersonalDictionary = { navController.navigate(Routes.PERSONAL_DICTIONARY) },
                                onOpenVoiceSettings = { navController.navigate(Routes.VOICE_SETTINGS) },
                                onOpenAppearance = { navigateTopLevel(Routes.APPEARANCE_SETTINGS) },
                                onOpenSoundVibration = { navController.navigate(Routes.SOUND_SETTINGS) },
                                onOpenToolbarSettings = { navController.navigate(Routes.TOOLBAR_SETTINGS) },
                                onOpenThemes = { navigateTopLevel(Routes.THEMES) },
                                onOpenClipboardSettings = { navController.navigate(Routes.CLIPBOARD_SETTINGS) },
                                onOpenEmojiSettings = { navController.navigate(Routes.EMOJI_SETTINGS) },
                                onOpenAccessibility = { navController.navigate(Routes.ACCESSIBILITY_SETTINGS) },
                                onOpenPrivacy = { navController.navigate(Routes.PRIVACY) },
                                onOpenDataBackup = { navController.navigate(Routes.DATA_BACKUP) },
                                onOpenAbout = { navController.navigate(Routes.ABOUT) },
                                onOpenHelp = { navController.navigate(Routes.HELP) }
                            )
                        }
                        composable(Routes.LANGUAGE_SETTINGS) {
                            LanguageSettingsScreen(
                                settings = settings,
                                activeTheme = activeTheme,
                                onToggleLanguage = vm::setLanguageEnabled,
                                onMoveLanguage = vm::moveEnabledLanguage,
                                onSelectActiveLanguage = vm::setActiveLanguage,
                                onToggleJapaneseKatakana = vm::setJapaneseKatakana,
                                onToggleNumberRow = vm::setNumberRowEnabled,
                                onToggleShowLanguageOnSpacebar = vm::setShowLanguageOnSpacebar,
                                onToggleGlobeKey = vm::setGlobeKeyEnabled,
                                onSelectMyanmarLayoutStyle = vm::setMyanmarLayoutStyle,
                                onSaveAndBack = { navController.popBackStack() }
                            )
                        }
                        composable(Routes.TYPING_SETTINGS) {
                            TypingSettingsScreen(
                                settings = settings,
                                onToggleNumberRow = vm::setNumberRowEnabled,
                                onToggleKeyPopup = vm::setKeyPopupEnabled,
                                onToggleSecondaryLabels = vm::setSecondaryLabelsEnabled,
                                onLongPressDurationChange = vm::setLongPressDurationMs,
                                onToggleAutoCapitalization = vm::setAutoCapitalizationEnabled,
                                onToggleDoubleSpacePeriod = vm::setDoubleSpacePeriodEnabled,
                                onToggleAutoInsertSpace = vm::setAutoInsertSpaceEnabled,
                                onToggleSuggestions = vm::setSuggestionsEnabled,
                                onToggleNextWordSuggestions = vm::setNextWordSuggestionsEnabled,
                                onToggleAutoCorrect = vm::setAutoCorrectEnabled,
                                onToggleSpellChecking = vm::setSpellCheckingEnabled,
                                onToggleEmojiSuggestions = vm::setEmojiSuggestionsEnabled,
                                onSelectSuggestionLanguage = vm::setSuggestionLanguage,
                                onOpenPersonalDictionary = { navController.navigate(Routes.PERSONAL_DICTIONARY) },
                                onResetTyping = vm::resetTypingSettings
                            )
                        }
                        composable(Routes.VOICE_SETTINGS) {
                            VoiceTypingSettingsScreen(
                                settings = settings,
                                onSelectVoiceLanguage = vm::setVoiceLanguageCode
                            )
                        }
                        composable(Routes.SUGGESTIONS_SETTINGS) {
                            SuggestionsSettingsScreen(
                                settings = settings,
                                personalWordsCount = personalWords.size,
                                onToggleSuggestions = vm::setSuggestionsEnabled,
                                onToggleAutoCorrect = vm::setAutoCorrectEnabled,
                                onToggleEmojiSuggestions = vm::setEmojiSuggestionsEnabled,
                                onOpenPersonalDictionary = { navController.navigate(Routes.PERSONAL_DICTIONARY) }
                            )
                        }
                        composable(Routes.PERSONAL_DICTIONARY) {
                            PersonalDictionaryScreen(
                                words = personalWords,
                                onAddWord = vm::addPersonalWord,
                                onUpdateWord = vm::updatePersonalWord,
                                onDeleteWord = vm::deletePersonalWord
                            )
                        }
                        composable(Routes.APPEARANCE_SETTINGS) {
                            AppearanceSettingsScreen(
                                settings = settings,
                                activeTheme = activeTheme,
                                onHeightChange = vm::setKeyboardHeightDp,
                                onKeySizeChange = vm::setKeySizeScale,
                                onFontSizeChange = vm::setFontSizeSp,
                                onCornerRadiusChange = vm::setKeyCornerRadiusDp,
                                onKeySpacingChange = vm::setKeySpacingDp,
                                onSecondaryLabelSizeChange = vm::setSecondaryLabelSizeSp,
                                onToggleKeyShadow = vm::setKeyShadowEnabled,
                                onOpenThemes = { navigateTopLevel(Routes.THEMES) },
                                onEditCurrentTheme = {
                                    themeBeingEdited = if (activeTheme.isBuiltIn) {
                                        activeTheme.copy(
                                            id = "",
                                            isBuiltIn = false,
                                            name = "My ${activeTheme.name}",
                                            category = ThemeCategory.CUSTOM
                                        )
                                    } else {
                                        activeTheme
                                    }
                                    navController.navigate(Routes.THEME_EDITOR)
                                },
                                onResetAppearance = vm::resetAppearanceSettings
                            )
                        }
                        composable(Routes.SOUND_SETTINGS) {
                            SoundVibrationSettingsScreen(
                                settings = settings,
                                onToggleSound = vm::setSoundEnabled,
                                onSoundVolumeChange = vm::setSoundVolume,
                                onToggleVibration = vm::setVibrationEnabled,
                                onVibrationIntensityChange = vm::setVibrationIntensity,
                                onToggleKeyPressAnimation = vm::setKeyPressAnimationEnabled,
                                onAnimationSpeedChange = vm::setAnimationSpeedPercent
                            )
                        }
                        composable(Routes.TOOLBAR_SETTINGS) {
                            ToolbarSettingsScreen(
                                settings = settings,
                                onToggleToolbarEnabled = vm::setToolbarEnabled,
                                onUpdateToolbarItems = vm::setToolbarItems,
                                onResetToolbarItems = vm::resetToolbarItems
                            )
                        }
                        composable(Routes.CLIPBOARD_SETTINGS) {
                            ClipboardSettingsScreen(
                                settings = settings,
                                entries = clipboardEntries,
                                onToggleClipboard = vm::setClipboardHistoryEnabled,
                                onTogglePin = vm::togglePinClipboardItem,
                                onDeleteItem = vm::deleteClipboardItem,
                                onClearUnpinned = vm::clearClipboardUnpinned,
                                onClearAll = vm::clearClipboardHistory
                            )
                        }
                        composable(Routes.EMOJI_SETTINGS) {
                            EmojiSymbolsSettingsScreen(
                                settings = settings,
                                onToggleDefaultMyanmarDigits = vm::setDefaultMyanmarDigits,
                                onSelectSkinTone = vm::setDefaultEmojiSkinTone,
                                onClearRecentEmojis = vm::clearRecentEmojis
                            )
                        }
                        composable(Routes.ACCESSIBILITY_SETTINGS) {
                            AccessibilitySettingsScreen(
                                settings = settings,
                                onToggleHighContrast = vm::setHighContrastMode,
                                onToggleReducedMotion = vm::setReducedMotion,
                                onTogglePerformanceMode = vm::setPerformanceMode
                            )
                        }
                        composable(Routes.PRIVACY) {
                            PrivacyScreen()
                        }
                        composable(Routes.DATA_BACKUP) {
                            DataBackupScreen(
                                personalWordsCount = personalWords.size,
                                customThemesCount = allThemes.count { !it.isBuiltIn },
                                clipboardCount = clipboardEntries.size,
                                onExportBackup = vm::exportBackupToUri,
                                onImportBackup = vm::importBackupFromUri,
                                onClearClipboard = vm::clearClipboardHistory,
                                onClearRecentEmojis = vm::clearRecentEmojis,
                                onResetAllSettings = vm::resetAllSettings
                            )
                        }
                        composable(Routes.ABOUT) {
                            AboutScreen(
                                onOpenPrivacy = { navController.navigate(Routes.PRIVACY) }
                            )
                        }
                        composable(Routes.HELP) {
                            HelpCenterScreen(
                                onOpenLanguages = { navController.navigate(Routes.LANGUAGE_SETTINGS) },
                                onOpenVoiceSettings = { navController.navigate(Routes.VOICE_SETTINGS) },
                                onOpenDataBackup = { navController.navigate(Routes.DATA_BACKUP) }
                            )
                        }
                    }
                }
            }
        }

        if (showMicRequestDialog) {
            AlertDialog(
                onDismissRequest = { showMicRequestDialog = false },
                title = {
                    Text(
                        if (strings.isEnglish) "Enable Microphone for Voice Typing"
                        else "Voice Typing အတွက် မိုက်ခရိုဖုန်း ခွင့်ပြုချက်"
                    )
                },
                text = {
                    Text(
                        if (strings.isEnglish) {
                            "MAGWAY KEYBOARD only uses the microphone when you actively tap Voice Typing. Audio is processed via Android Speech Recognition and never saved to disk."
                        } else {
                            "မကွေးကီးဘုတ်သည် Voice Typing ခလုတ်နှိပ်သည့်အခါမှသာ မိုက်ခရိုဖုန်းကို အသုံးပြုပါမည်။ အသံဖိုင်များကို ဖုန်းထဲတွင် သိမ်းဆည်းခြင်းမရှိပါ။"
                        }
                    )
                },
                confirmButton = {
                    Button(onClick = { micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }) {
                        Text(if (strings.isEnglish) "Allow Mic" else "ခွင့်ပြုမည်")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showMicRequestDialog = false }) {
                        Text(if (strings.isEnglish) "Not Now" else "နောက်မှ")
                    }
                }
            )
        }
    }
}
