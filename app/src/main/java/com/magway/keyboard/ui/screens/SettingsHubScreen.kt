package com.magway.keyboard.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.magway.keyboard.BuildConfig
import com.magway.keyboard.keyboard.KeyboardLanguage
import com.magway.keyboard.settings.KeyboardSettings
import com.magway.keyboard.theme.KeyboardTheme
import com.magway.keyboard.ui.LocalAppStrings
import com.magway.keyboard.ui.components.CompactNavRow
import com.magway.keyboard.ui.components.CompactSectionHeader
import com.magway.keyboard.ui.components.ProductSurfaceCard
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import com.magway.keyboard.ui.theme.BadgeBlue
import com.magway.keyboard.ui.theme.BadgeCoral
import com.magway.keyboard.ui.theme.BadgeGreen
import com.magway.keyboard.ui.theme.BadgeIndigo
import com.magway.keyboard.ui.theme.BadgeOrange
import com.magway.keyboard.ui.theme.BadgePink
import com.magway.keyboard.ui.theme.BadgePurple
import com.magway.keyboard.ui.theme.BadgeSky
import com.magway.keyboard.ui.theme.BadgeTeal

private data class SettingsSectionGroup(
    val headerMy: String,
    val headerEn: String,
    val rows: List<SettingsRowSpec>
)

private data class SettingsRowSpec(
    val icon: ImageVector,
    val badgeColor: Color,
    val titleMy: String,
    val titleEn: String,
    val subtitleMy: String,
    val subtitleEn: String,
    val trailingValue: String? = null,
    val keywords: String,
    val onClick: () -> Unit
)

@Composable
fun SettingsHubScreen(
    settings: KeyboardSettings,
    activeTheme: KeyboardTheme,
    personalWordsCount: Int,
    clipboardCount: Int,
    onSetAppUiLanguage: (String) -> Unit,
    onOpenActivation: () -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenTyping: () -> Unit,
    onOpenSuggestions: () -> Unit,
    onOpenPersonalDictionary: () -> Unit,
    onOpenVoiceSettings: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenSoundVibration: () -> Unit,
    onOpenToolbarSettings: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenClipboardSettings: () -> Unit,
    onOpenEmojiSettings: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenDataBackup: () -> Unit = {},
    onOpenAbout: () -> Unit,
    onOpenHelp: () -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val activeLang = KeyboardLanguage.fromCode(settings.activeLanguage)
    var searchQuery by remember { mutableStateOf("") }
    var showSearchBar by remember { mutableStateOf(false) }

    val primaryBadge = BadgeBlue
    val secondaryBadge = BadgePurple
    val tertiaryBadge = BadgePink

    val sections = remember(settings, activeTheme, personalWordsCount, clipboardCount, activeLang, primaryBadge, secondaryBadge, tertiaryBadge) {
        listOf(
            SettingsSectionGroup(
                headerMy = "အဓိက ဆက်တင်များ",
                headerEn = "Keyboard Settings",
                rows = listOf(
                    SettingsRowSpec(
                        icon = Icons.Rounded.Palette,
                        badgeColor = BadgePurple,
                        titleMy = "ကီးဘုတ် အသွင်အပြင်",
                        titleEn = "Keyboard Appearance",
                        subtitleMy = "LED မီး, 3D စာလုံး, Font & Theme",
                        subtitleEn = "LED, 3D Letters, Font & Theme",
                        keywords = "appearance theme background color key shape height size font radius spacing led rgb neon aurora embossed 3d",
                        onClick = onOpenAppearance
                    ),
                    SettingsRowSpec(
                        icon = Icons.Rounded.Language,
                        badgeColor = BadgeBlue,
                        titleMy = "ဘာသာစကားနှင့် Layout",
                        titleEn = "Languages & Layouts",
                        subtitleMy = "မြန်မာ, English, အခြားဘာသာများ",
                        subtitleEn = "Myanmar, English, Others",
                        keywords = "language layout myanmar english thai chinese japanese korean 17 reorder",
                        onClick = onOpenLanguage
                    ),
                    SettingsRowSpec(
                        icon = Icons.Rounded.Edit,
                        badgeColor = BadgePink,
                        titleMy = "စာရိုက်စနစ်နှင့် အကြံပြုချက်",
                        titleEn = "Typing & Suggestions",
                        subtitleMy = "Auto Correction, Suggestions",
                        subtitleEn = "Auto Correction, Suggestions",
                        keywords = "typing suggestions prediction auto correction spell check number row popup",
                        onClick = onOpenTyping
                    ),
                    SettingsRowSpec(
                        icon = Icons.Rounded.Tune,
                        badgeColor = BadgeIndigo,
                        titleMy = "ကီးဘုတ် Toolbar",
                        titleEn = "Keyboard Toolbar",
                        subtitleMy = "Emoji, GIF, Sticker, Voice",
                        subtitleEn = "Emoji, GIF, Sticker, Voice",
                        keywords = "toolbar tools emoji gif sticker clipboard voice translate more cursor icons order",
                        onClick = onOpenToolbarSettings
                    ),
                    SettingsRowSpec(
                        icon = Icons.Rounded.EmojiEmotions,
                        badgeColor = BadgePurple,
                        titleMy = "Emoji နှင့် GIF",
                        titleEn = "Emoji & GIF",
                        subtitleMy = "10 Categories, Skin Tone & Symbols",
                        subtitleEn = "10 Categories, Skin Tone & Symbols",
                        keywords = "emoji gif sticker skin tone symbols myanmar digits",
                        onClick = onOpenEmojiSettings
                    ),
                    SettingsRowSpec(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        badgeColor = BadgeCoral,
                        titleMy = "အသံနှင့် တုန်ခါမှု",
                        titleEn = "Sound & Vibration",
                        subtitleMy = "Sound, Haptic Feedback",
                        subtitleEn = "Sound, Haptic Feedback",
                        keywords = "sound volume vibration haptic feedback animation test",
                        onClick = onOpenSoundVibration
                    ),
                    SettingsRowSpec(
                        icon = Icons.Rounded.AccessibilityNew,
                        badgeColor = BadgeTeal,
                        titleMy = "ကီးဘုတ် လုပ်ဆောင်ချက်",
                        titleEn = "Keyboard Behavior",
                        subtitleMy = "Height, One-Handed Mode, Delay",
                        subtitleEn = "Height, One-Handed Mode, Delay",
                        keywords = "behavior one handed height delay popup number row accessibility performance mode",
                        onClick = onOpenAccessibility
                    ),
                    SettingsRowSpec(
                        icon = Icons.Rounded.Book,
                        badgeColor = BadgeSky,
                        titleMy = "အဘိဓာန်နှင့် ကိုယ်ပိုင်စာလုံး",
                        titleEn = "Dictionary & Personalization",
                        subtitleMy = "Personal Dictionary ($personalWordsCount)",
                        subtitleEn = "Personal Dictionary ($personalWordsCount)",
                        keywords = "personal dictionary shortcut custom words",
                        onClick = onOpenPersonalDictionary
                    ),
                    SettingsRowSpec(
                        icon = Icons.Rounded.Lock,
                        badgeColor = BadgePurple,
                        titleMy = "ကိုယ်ရေးလုံခြုံမှု",
                        titleEn = "Privacy & Security",
                        subtitleMy = "Permissions, Offline Safety",
                        subtitleEn = "Permissions, Offline Safety",
                        keywords = "privacy security offline permission internet microphone",
                        onClick = onOpenPrivacy
                    ),
                    SettingsRowSpec(
                        icon = Icons.Rounded.Info,
                        badgeColor = BadgeBlue,
                        titleMy = "App အကြောင်း",
                        titleEn = "About App",
                        subtitleMy = "Version ${BuildConfig.VERSION_NAME}",
                        subtitleEn = "Version ${BuildConfig.VERSION_NAME}",
                        keywords = "about version license credits rate share contact",
                        onClick = onOpenAbout
                    )
                )
            ),
            SettingsSectionGroup(
                headerMy = "အခြား ကိရိယာများနှင့် ချိန်ညှိမှု",
                headerEn = "Tools & Setup",
                rows = listOf(
                    SettingsRowSpec(
                        icon = Icons.Rounded.Settings,
                        badgeColor = BadgeGreen,
                        titleMy = "ကီးဘုတ် ဖွင့်လှစ်မှု",
                        titleEn = "Keyboard Activation",
                        subtitleMy = "Enable & Select Default IME",
                        subtitleEn = "Enable & Select Default IME",
                        keywords = "activate enable default ime setup guide",
                        onClick = onOpenActivation
                    ),
                    SettingsRowSpec(
                        icon = Icons.Rounded.Mic,
                        badgeColor = BadgeOrange,
                        titleMy = "Voice Typing",
                        titleEn = "Voice Typing",
                        subtitleMy = "Speech Language (${settings.voiceLanguageCode})",
                        subtitleEn = "Speech Language (${settings.voiceLanguageCode})",
                        keywords = "voice typing mic speech recognition my-mm",
                        onClick = onOpenVoiceSettings
                    ),
                    SettingsRowSpec(
                        icon = Icons.Rounded.AutoAwesome,
                        badgeColor = tertiaryBadge,
                        titleMy = "Theme စတိုး (${com.magway.keyboard.theme.ThemePresets.all.size})",
                        titleEn = "Theme Store (${com.magway.keyboard.theme.ThemePresets.all.size})",
                        subtitleMy = activeTheme.name,
                        subtitleEn = activeTheme.name,
                        keywords = "theme store gallery diy studio photo",
                        onClick = onOpenThemes
                    ),
                    SettingsRowSpec(
                        icon = Icons.Rounded.ContentPaste,
                        badgeColor = primaryBadge,
                        titleMy = "Clipboard Manager",
                        titleEn = "Clipboard Manager",
                        subtitleMy = if (settings.clipboardHistoryEnabled) "$clipboardCount saved" else "Off",
                        subtitleEn = if (settings.clipboardHistoryEnabled) "$clipboardCount saved" else "Off",
                        keywords = "clipboard history copy paste pin",
                        onClick = onOpenClipboardSettings
                    ),
                    SettingsRowSpec(
                        icon = Icons.Rounded.Save,
                        badgeColor = BadgeIndigo,
                        titleMy = "Data & Backup",
                        titleEn = "Data & Backup",
                        subtitleMy = "Export / Import JSON & Reset",
                        subtitleEn = "Export / Import JSON & Reset",
                        keywords = "backup restore export import json clear reset data",
                        onClick = onOpenDataBackup
                    ),
                    SettingsRowSpec(
                        icon = Icons.AutoMirrored.Rounded.HelpOutline,
                        badgeColor = secondaryBadge,
                        titleMy = "Help Center",
                        titleEn = "Help Center",
                        subtitleMy = "Troubleshooting & Guides",
                        subtitleEn = "Troubleshooting & Guides",
                        keywords = "help faq troubleshooting",
                        onClick = onOpenHelp
                    )
                )
            )
        )
    }

    val trimmedQuery = searchQuery.trim().lowercase()
    val filteredSections = remember(sections, trimmedQuery) {
        if (trimmedQuery.isEmpty()) {
            sections
        } else {
            sections.mapNotNull { section ->
                val matchingRows = section.rows.filter { row ->
                    row.titleMy.lowercase().contains(trimmedQuery) ||
                        row.titleEn.lowercase().contains(trimmedQuery) ||
                        row.subtitleMy.lowercase().contains(trimmedQuery) ||
                        row.subtitleEn.lowercase().contains(trimmedQuery) ||
                        row.keywords.lowercase().contains(trimmedQuery)
                }
                if (matchingRows.isEmpty()) null else section.copy(rows = matchingRows)
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Screen 4 Header: <- Settings / MAGWAY KEYBOARD   🔍
        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                    Text(
                        text = strings.settingsTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { showSearchBar = !showSearchBar },
                        modifier = Modifier.testTag("settings_search_toggle")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .shadow(6.dp, RoundedCornerShape(13.dp), ambientColor = Color(0xFF38BDF8).copy(alpha = 0.25f))
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF243452), Color(0xFF172238))
                                    )
                                )
                                .border(1.dp, Color(0xFF7DD3FC).copy(alpha = 0.35f), RoundedCornerShape(13.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search Settings",
                                tint = Color(0xFF7DD3FC),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = showSearchBar || searchQuery.isNotEmpty()) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(strings.searchSettingsHint) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_search_input")
                    )
                }
            }
        }

        if (filteredSections.isEmpty()) {
            item {
                Column(modifier = Modifier.widthIn(max = 600.dp)) {
                    ProductSurfaceCard {
                        Text(
                            text = if (strings.isEnglish) {
                                "No settings match \"$searchQuery\""
                            } else {
                                "\"$searchQuery\" နှင့် ကိုက်ညီသော ဆက်တင် မတွေ့ပါ"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        } else {
            filteredSections.forEachIndexed { secIndex, section ->
                item {
                    Column(
                        modifier = Modifier.widthIn(max = 600.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (secIndex > 0) {
                            CompactSectionHeader(
                                title = if (strings.isEnglish) section.headerEn else section.headerMy
                            )
                        }
                        ProductSurfaceCard(contentPadding = PaddingValues(10.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                section.rows.forEach { row ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color(0xCC22314E), Color(0xCC18233B))
                                                )
                                            )
                                            .border(
                                                width = 0.85.dp,
                                                color = Color(0xFF7DD3FC).copy(alpha = 0.22f),
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                    ) {
                                        CompactNavRow(
                                            icon = row.icon,
                                            badgeColor = row.badgeColor,
                                            title = if (strings.isEnglish) row.titleEn else row.titleMy,
                                            subtitle = if (strings.isEnglish) row.subtitleEn else row.subtitleMy,
                                            trailingValue = row.trailingValue,
                                            showDivider = false,
                                            onClick = row.onClick
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // App UI Language Switcher Card
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(14.dp)) {
                    Text(
                        text = strings.appUiLanguageTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = strings.appUiLanguageSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UiLangChip(
                            label = "🇲🇲 မြန်မာ",
                            selected = settings.appUiLanguage != "en",
                            onClick = { onSetAppUiLanguage("my") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ui_lang_my")
                        )
                        UiLangChip(
                            label = "🇺🇸 English",
                            selected = settings.appUiLanguage == "en",
                            onClick = { onSetAppUiLanguage("en") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ui_lang_en")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UiLangChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(androidx.compose.foundation.shape.CircleShape)
            .background(androidx.compose.ui.graphics.Color(0xFF070C18))
            .padding(bottom = 2.dp)
            .clip(androidx.compose.foundation.shape.CircleShape)
            .background(
                if (selected) {
                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                        listOf(
                            androidx.compose.ui.graphics.Color(0xFF7C3AED),
                            androidx.compose.ui.graphics.Color(0xFF0284C7)
                        )
                    )
                } else {
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(
                            androidx.compose.ui.graphics.Color(0xFF233252),
                            androidx.compose.ui.graphics.Color(0xFF162138)
                        )
                    )
                }
            )
            .border(
                width = 1.dp,
                color = if (selected) androidx.compose.ui.graphics.Color(0xFF7DD3FC).copy(alpha = 0.72f)
                else androidx.compose.ui.graphics.Color(0xFF475569).copy(alpha = 0.48f),
                shape = androidx.compose.foundation.shape.CircleShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            color = if (selected) androidx.compose.ui.graphics.Color.White else androidx.compose.ui.graphics.Color(0xFFE2ECF9),
            textAlign = TextAlign.Center
        )
    }
}
