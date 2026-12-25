package com.magway.keyboard

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.magway.keyboard.theme.KeyboardTheme
import com.magway.keyboard.theme.ThemeCategory
import com.magway.keyboard.theme.ThemePresets
import com.magway.keyboard.ui.AppViewModel
import com.magway.keyboard.ui.LocalAppStrings
import com.magway.keyboard.ui.appStringsFor
import com.magway.keyboard.ui.components.LocalReducedMotion
import com.magway.keyboard.ui.screens.AboutScreen
import com.magway.keyboard.ui.screens.AccessibilitySettingsScreen
import com.magway.keyboard.ui.screens.ActivationGuideScreen
import com.magway.keyboard.ui.screens.AppearanceSettingsScreen
import com.magway.keyboard.ui.screens.ClipboardSettingsScreen
import com.magway.keyboard.ui.screens.DataBackupScreen
import com.magway.keyboard.ui.screens.EmojiSymbolsSettingsScreen
import com.magway.keyboard.ui.screens.HelpCenterScreen
import com.magway.keyboard.ui.screens.KeyboardPreviewScreen
import com.magway.keyboard.ui.screens.LanguageSettingsScreen
import com.magway.keyboard.ui.screens.PersonalDictionaryScreen
import com.magway.keyboard.ui.screens.PrivacyScreen
import com.magway.keyboard.ui.screens.SettingsHubScreen
import com.magway.keyboard.ui.screens.SoundVibrationSettingsScreen
import com.magway.keyboard.ui.screens.SuggestionsSettingsScreen
import com.magway.keyboard.ui.screens.ThemeEditorScreen
import com.magway.keyboard.ui.screens.ThemeGalleryScreen
import com.magway.keyboard.ui.screens.ToolbarSettingsScreen
import com.magway.keyboard.ui.screens.TypingSettingsScreen
import com.magway.keyboard.ui.screens.VoiceTypingSettingsScreen
import com.magway.keyboard.ui.screens.WelcomeScreen
import com.magway.keyboard.ui.theme.MagwayAppTheme
import com.magway.keyboard.ui.theme.buildAppTypography
import com.magway.keyboard.ui.theme.LocalKeyboardFontFamily
import com.magway.keyboard.ui.theme.resolveKeyboardFontFamily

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
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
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
    val hasLoadedSettings by vm.hasLoadedSettings.collectAsStateWithLifecycle()
    val allThemes by vm.allThemesState.collectAsStateWithLifecycle()
    val activeTheme by vm.activeThemeState.collectAsStateWithLifecycle()
    val personalWords by vm.personalWordsState.collectAsStateWithLifecycle()
    val clipboardEntries by vm.clipboardEntriesState.collectAsStateWithLifecycle()
    val themeStorage by vm.themeStorageState.collectAsStateWithLifecycle()
    val imeStatus by vm.imeStatus.collectAsStateWithLifecycle()

    val strings = appStringsFor(settings.appUiLanguage)
    var themeBeingEdited by remember { mutableStateOf<KeyboardTheme>(ThemePresets.findById("minimal_white")) }
    var showMicRequestDialog by remember { mutableStateOf(requestMicOnLaunch) }
    var pendingPostOnboardingRoute by remember { mutableStateOf<String?>(null) }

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

    // Exact 4 Top-Level Tabs: Home | Keyboard | Themes | Settings
    val tabs = remember(strings) {
        listOf(
            TopTab(Routes.WELCOME, strings.tabHome, Icons.Rounded.Home, Icons.Outlined.Home),
            TopTab(
                Routes.PREVIEW,
                if (strings.isEnglish) "Keyboard" else "ကီးဘုတ်",
                Icons.Rounded.Keyboard,
                Icons.Outlined.Keyboard
            ),
            TopTab(Routes.THEMES, strings.tabThemes, Icons.Rounded.Palette, Icons.Outlined.Palette),
            TopTab(Routes.SETTINGS, strings.tabSettings, Icons.Rounded.Settings, Icons.Outlined.Settings)
        )
    }

    val isTopLevelRoute = tabs.any { it.route == currentRoute }
    val hasCustomHeader = currentRoute == Routes.WELCOME ||
        currentRoute == Routes.PREVIEW ||
        currentRoute == Routes.THEMES ||
        currentRoute == Routes.SETTINGS

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val transitionDuration = if (settings.reducedMotion) 0 else 220

    val activeFontFamily = remember(settings.keyboardFontStyle, settings.customFontPath) {
        resolveKeyboardFontFamily(settings.keyboardFontStyle, settings.customFontPath)
    }
    val dynamicTypography = remember(activeFontFamily) {
        buildAppTypography(activeFontFamily)
    }

    CompositionLocalProvider(
        LocalReducedMotion provides settings.reducedMotion,
        LocalAppStrings provides strings,
        LocalKeyboardFontFamily provides activeFontFamily
    ) {
        MaterialTheme(
            colorScheme = MaterialTheme.colorScheme,
            typography = dynamicTypography
        ) {
        LaunchedEffect(pendingPostOnboardingRoute) {
            val target = pendingPostOnboardingRoute ?: return@LaunchedEffect
            navController.navigate(target) {
                launchSingleTop = true
            }
            pendingPostOnboardingRoute = null
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 680.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                ),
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
                            Routes.APPEARANCE_SETTINGS -> strings.titleAppearance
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
                        FloatingBottomNavBar(
                            tabs = tabs,
                            currentRoute = currentRoute,
                            reducedMotion = settings.reducedMotion,
                            onSelectTab = ::navigateTopLevel
                        )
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
                            containerColor = MaterialTheme.colorScheme.surface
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
                                    label = { Text(tab.label, maxLines = 1) }
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = startRoute,
                        modifier = Modifier.weight(1f),
                        enterTransition = { fadeIn(animationSpec = tween(transitionDuration)) },
                        exitTransition = { fadeOut(animationSpec = tween(transitionDuration)) },
                        popEnterTransition = { fadeIn(animationSpec = tween(transitionDuration)) },
                        popExitTransition = { fadeOut(animationSpec = tween(transitionDuration)) }
                    ) {
                        composable(Routes.WELCOME) {
                            WelcomeScreen(
                                imeStatus = imeStatus,
                                settings = settings,
                                activeTheme = activeTheme,
                                onStartActivation = { navController.navigate(Routes.ACTIVATION) },
                                onOpenPreview = { navigateTopLevel(Routes.PREVIEW) },
                                onOpenThemes = { navigateTopLevel(Routes.THEMES) },
                                onOpenLanguages = { navController.navigate(Routes.LANGUAGE_SETTINGS) },
                                onOpenAppearance = { navController.navigate(Routes.APPEARANCE_SETTINGS) },
                                onOpenClipboard = { navController.navigate(Routes.CLIPBOARD_SETTINGS) },
                                onOpenVoiceSettings = { navController.navigate(Routes.VOICE_SETTINGS) },
                                onOpenHelp = { navController.navigate(Routes.HELP) },
                                onSelectLedMode = vm::setLedMode
                            )
                        }
                        composable(Routes.ACTIVATION) {
                            ActivationGuideScreen(
                                imeStatus = imeStatus,
                                onRefreshStatus = vm::refreshImeStatus,
                                onGoToPreview = { navigateTopLevel(Routes.PREVIEW) },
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
                                onOpenAppearance = { navController.navigate(Routes.APPEARANCE_SETTINGS) },
                                onOpenSettings = { navigateTopLevel(Routes.SETTINGS) },
                                onBack = { navigateTopLevel(Routes.WELCOME) }
                            )
                        }
                        composable(Routes.THEMES) {
                            ThemeGalleryScreen(
                                allThemes = allThemes,
                                activeThemeId = activeTheme.id,
                                activeLedModeId = settings.ledMode,
                                favoriteThemeIds = settings.favoriteThemeIds,
                                recentThemeIds = settings.recentThemeIds,
                                storageSummary = themeStorage,
                                onApplyTheme = vm::applyTheme,
                                onSelectLedMode = vm::setLedMode,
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
                                onImportSticker = vm::importStickerPhoto,
                                onImportKeyImage = vm::importKeyBackgroundImage,
                                onSaveOnly = vm::saveCustomThemeDraft,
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
                                onOpenAppearance = { navController.navigate(Routes.APPEARANCE_SETTINGS) },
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
                                onToggleNextWordSuggestions = vm::setNextWordSuggestionsEnabled,
                                onToggleAutoCorrect = vm::setAutoCorrectEnabled,
                                onToggleSpellChecking = vm::setSpellCheckingEnabled,
                                onToggleEmojiSuggestions = vm::setEmojiSuggestionsEnabled,
                                onSelectSuggestionLanguage = vm::setSuggestionLanguage,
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
                                onToggleKeyPressAnimation = vm::setKeyPressAnimationEnabled,
                                onOpacityChange = vm::setKeyboardOpacityOverride,
                                onSelectFontStyle = vm::setKeyboardFontStyle,
                                onSelectLedMode = vm::setLedMode,
                                onLedIntensityChange = vm::setLedIntensity,
                                onLedSpeedChange = vm::setLedSpeed,
                                onToggleEmbossedText = vm::setEmbossedTextEnabled,
                                onEmbossedTextDepthChange = vm::setEmbossedTextDepth,
                                onImportCustomFont = vm::importCustomFontFromUri,
                                onClearCustomFont = vm::clearCustomFont,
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
                                onSaveAppearance = vm::saveAppearanceCustomization,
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
                                onSetOneHandedMode = vm::setOneHandedMode,
                                onHeightChange = vm::setKeyboardHeightDp,
                                onLongPressDurationChange = vm::setLongPressDurationMs,
                                onToggleNumberRow = vm::setNumberRowEnabled,
                                onToggleKeyPopup = vm::setKeyPopupEnabled,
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
}

@Composable
private fun FloatingBottomNavBar(
    tabs: List<TopTab>,
    currentRoute: String,
    reducedMotion: Boolean,
    onSelectTab: (String) -> Unit
) {
    val barShape = RoundedCornerShape(28.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = 14.dp,
                    shape = barShape,
                    ambientColor = Color(0xFF6366F1).copy(alpha = 0.14f),
                    spotColor = Color(0xFF334155).copy(alpha = 0.16f)
                )
                .clip(barShape)
                .background(Color(0xFFDCE1EE).copy(alpha = 0.90f))
                .padding(bottom = 3.dp)
                .clip(barShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFFFFFFFF),
                            Color(0xFFFBFCFF)
                        )
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.95f), barShape)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) Color(0xFFEEF2FF) else Color.Transparent,
                        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 220),
                        label = "nav_pill_${tab.route}"
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) Color(0xFF6366F1) else Color(0xFF475569),
                        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 220),
                        label = "nav_tint_${tab.route}"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected && !reducedMotion) 1.08f else 1f,
                        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 180),
                        label = "nav_scale_${tab.route}"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 56.dp)
                            .then(
                                if (selected) Modifier.shadow(2.dp, RoundedCornerShape(20.dp), ambientColor = Color(0xFF6366F1).copy(alpha = 0.18f))
                                else Modifier
                            )
                            .clip(RoundedCornerShape(20.dp))
                            .background(pillColor)
                            .then(
                                if (selected) {
                                    Modifier.border(
                                        width = 1.dp,
                                        color = Color(0xFF6366F1).copy(alpha = 0.24f),
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { onSelectTab(tab.route) }
                            .padding(vertical = 7.dp, horizontal = 4.dp)
                            .testTag("nav_${tab.route}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                            tint = contentColor,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(lineHeight = 16.sp),
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

