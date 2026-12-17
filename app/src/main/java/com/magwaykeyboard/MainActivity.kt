package com.magwaykeyboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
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
import com.magwaykeyboard.theme.ThemePresets
import com.magwaykeyboard.ui.AppViewModel
import com.magwaykeyboard.ui.screens.AboutScreen
import com.magwaykeyboard.ui.screens.ActivationGuideScreen
import com.magwaykeyboard.ui.screens.KeyboardPreviewScreen
import com.magwaykeyboard.ui.screens.LanguageSettingsScreen
import com.magwaykeyboard.ui.screens.PersonalDictionaryScreen
import com.magwaykeyboard.ui.screens.PrivacyScreen
import com.magwaykeyboard.ui.screens.SettingsHubScreen
import com.magwaykeyboard.ui.screens.SoundVibrationSettingsScreen
import com.magwaykeyboard.ui.screens.ThemeEditorScreen
import com.magwaykeyboard.ui.screens.ThemeGalleryScreen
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
    const val PERSONAL_DICTIONARY = "personal_dictionary"
    const val SOUND_SETTINGS = "sound_settings"
    const val PRIVACY = "privacy"
    const val ABOUT = "about"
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
        val startRoute = intent?.getStringExtra("initial_route")?.takeIf {
            it == Routes.THEMES || it == Routes.SETTINGS || it == Routes.PREVIEW
        } ?: Routes.WELCOME

        setContent {
            MagwayAppTheme {
                MagwayAppRoot(startRoute = startRoute)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MagwayAppRoot(
    startRoute: String = Routes.WELCOME,
    vm: AppViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: startRoute

    val settings by vm.settingsState.collectAsStateWithLifecycle()
    val allThemes by vm.allThemesState.collectAsStateWithLifecycle()
    val activeTheme by vm.activeThemeState.collectAsStateWithLifecycle()
    val personalWords by vm.personalWordsState.collectAsStateWithLifecycle()
    val imeStatus by vm.imeStatus.collectAsStateWithLifecycle()

    var themeBeingEdited by remember { mutableStateOf<KeyboardTheme>(ThemePresets.all.first()) }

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

    val tabs = remember {
        listOf(
            TopTab(Routes.WELCOME, "မူလ", Icons.Rounded.Home, Icons.Outlined.Home),
            TopTab(Routes.PREVIEW, "စမ်းသပ်", Icons.Rounded.Keyboard, Icons.Outlined.Keyboard),
            TopTab(Routes.THEMES, "Themes", Icons.Rounded.Palette, Icons.Outlined.Palette),
            TopTab(Routes.SETTINGS, "ဆက်တင်", Icons.Rounded.Settings, Icons.Outlined.Settings)
        )
    }

    val isTopLevelRoute = tabs.any { it.route == currentRoute }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                if (!isTopLevelRoute) {
                    val title = when (currentRoute) {
                        Routes.ACTIVATION -> "ကီးဘုတ် ဖွင့်လှစ်နည်း"
                        Routes.THEME_EDITOR -> "Theme Editor"
                        Routes.LANGUAGE_SETTINGS -> "ဘာသာစကားနှင့် Unicode"
                        Routes.PERSONAL_DICTIONARY -> "ကိုယ်ပိုင်အဘိဓာန်"
                        Routes.SOUND_SETTINGS -> "အသံနှင့် တုန်ခါမှု"
                        Routes.PRIVACY -> "ကိုယ်ရေးလုံခြုံမှု"
                        Routes.ABOUT -> "မကွေးကီးဘုတ် အကြောင်း"
                        else -> "မကွေးကီးဘုတ်"
                    }
                    TopAppBar(
                        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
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
                    NavigationBar {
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
                                label = { Text(tab.label) },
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
                    NavigationRail {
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
                            enabledLanguageCount = settings.enabledLanguages.size,
                            onStartActivation = { navController.navigate(Routes.ACTIVATION) },
                            onOpenPreview = { navigateTopLevel(Routes.PREVIEW) },
                            onOpenThemes = { navigateTopLevel(Routes.THEMES) },
                            onOpenLanguages = { navController.navigate(Routes.LANGUAGE_SETTINGS) },
                            onOpenPrivacy = { navController.navigate(Routes.PRIVACY) }
                        )
                    }
                    composable(Routes.ACTIVATION) {
                        ActivationGuideScreen(
                            imeStatus = imeStatus,
                            onRefreshStatus = vm::refreshImeStatus,
                            onGoToPreview = { navigateTopLevel(Routes.PREVIEW) }
                        )
                    }
                    composable(Routes.PREVIEW) {
                        KeyboardPreviewScreen(
                            activeTheme = activeTheme,
                            settings = settings,
                            onOpenThemes = { navigateTopLevel(Routes.THEMES) },
                            onOpenSettings = { navigateTopLevel(Routes.SETTINGS) }
                        )
                    }
                    composable(Routes.THEMES) {
                        ThemeGalleryScreen(
                            allThemes = allThemes,
                            activeThemeId = activeTheme.id,
                            onApplyTheme = vm::applyTheme,
                            onCreateCustomTheme = {
                                themeBeingEdited = activeTheme.copy(
                                    id = "",
                                    isBuiltIn = false,
                                    name = "My Custom Theme"
                                )
                                navController.navigate(Routes.THEME_EDITOR)
                            },
                            onEditTheme = { chosen ->
                                themeBeingEdited = chosen
                                navController.navigate(Routes.THEME_EDITOR)
                            },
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
                            onOpenActivation = { navController.navigate(Routes.ACTIVATION) },
                            onOpenLanguage = { navController.navigate(Routes.LANGUAGE_SETTINGS) },
                            onOpenPersonalDictionary = { navController.navigate(Routes.PERSONAL_DICTIONARY) },
                            onOpenSoundVibration = { navController.navigate(Routes.SOUND_SETTINGS) },
                            onOpenThemes = { navigateTopLevel(Routes.THEMES) },
                            onOpenPrivacy = { navController.navigate(Routes.PRIVACY) },
                            onOpenAbout = { navController.navigate(Routes.ABOUT) }
                        )
                    }
                    composable(Routes.LANGUAGE_SETTINGS) {
                        LanguageSettingsScreen(
                            settings = settings,
                            activeTheme = activeTheme,
                            onToggleLanguage = vm::setLanguageEnabled,
                            onSelectActiveLanguage = vm::setActiveLanguage,
                            onToggleJapaneseKatakana = vm::setJapaneseKatakana,
                            onToggleSuggestions = vm::setSuggestionsEnabled,
                            onToggleAutoCorrect = vm::setAutoCorrectEnabled,
                            onToggleClipboard = vm::setClipboardHistoryEnabled,
                            onClearClipboard = vm::clearClipboardHistory,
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
                    composable(Routes.SOUND_SETTINGS) {
                        SoundVibrationSettingsScreen(
                            settings = settings,
                            onToggleSound = vm::setSoundEnabled,
                            onToggleVibration = vm::setVibrationEnabled,
                            onVibrationIntensityChange = vm::setVibrationIntensity,
                            onHeightChange = vm::setKeyboardHeightDp,
                            onKeySizeChange = vm::setKeySizeScale,
                            onFontSizeChange = vm::setFontSizeSp
                        )
                    }
                    composable(Routes.PRIVACY) {
                        PrivacyScreen()
                    }
                    composable(Routes.ABOUT) {
                        AboutScreen()
                    }
                }
            }
        }
    }
}
