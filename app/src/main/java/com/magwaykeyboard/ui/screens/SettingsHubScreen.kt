package com.magwaykeyboard.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.magwaykeyboard.BuildConfig
import com.magwaykeyboard.keyboard.KeyboardLanguage
import com.magwaykeyboard.settings.KeyboardSettings
import com.magwaykeyboard.theme.KeyboardTheme
import com.magwaykeyboard.ui.components.CompactNavRow
import com.magwaykeyboard.ui.components.CompactSectionHeader
import com.magwaykeyboard.ui.components.ProductSurfaceCard
import kotlin.math.roundToInt

@Composable
fun SettingsHubScreen(
    settings: KeyboardSettings,
    activeTheme: KeyboardTheme,
    personalWordsCount: Int,
    clipboardCount: Int,
    onOpenActivation: () -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenTyping: () -> Unit,
    onOpenSuggestions: () -> Unit,
    onOpenPersonalDictionary: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenSoundVibration: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenClipboardSettings: () -> Unit,
    onOpenEmojiSettings: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenDataBackup: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenHelp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeLang = KeyboardLanguage.fromCode(settings.activeLanguage)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Text(
                    text = "ဆက်တင်များ",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "မကွေးကီးဘုတ် ပြည့်စုံသော စိတ်ကြိုက်ပြင်ဆင်မှု (၁၂) မျိုး",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Section 1: Setup & Languages
        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CompactSectionHeader(title = "၁။ ဘာသာစကားနှင့် စတင်ဖွင့်လှစ်မှု")
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    CompactNavRow(
                        icon = Icons.Rounded.Language,
                        title = "ဘာသာစကားနှင့် Layout",
                        subtitle = "မြန်မာ Unicode နှင့် ဘာသာစကား (၁၂) မျိုး",
                        trailingValue = "${settings.enabledLanguages.size} • ${activeLang.nativeName}",
                        showDivider = true,
                        onClick = onOpenLanguage
                    )
                    CompactNavRow(
                        icon = Icons.Rounded.Settings,
                        title = "ကီးဘုတ် ဖွင့်လှစ်မှု လမ်းညွှန်",
                        subtitle = "Android Keyboard Enable & Default ရွေးချယ်မှု",
                        showDivider = false,
                        onClick = onOpenActivation
                    )
                }
            }
        }

        // Section 2: Typing & Smart Input
        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CompactSectionHeader(title = "၂။ စာရိုက်စနစ်နှင့် အကြံပြုချက်")
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    CompactNavRow(
                        icon = Icons.Rounded.Keyboard,
                        title = "စာရိုက်ပုံစံ (Typing Settings)",
                        subtitle = "Number Row, Key Popup, Auto-cap, Double-space period",
                        trailingValue = if (settings.numberRowEnabled) "Num Row On" else "Standard",
                        showDivider = true,
                        onClick = onOpenTyping
                    )
                    CompactNavRow(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "စာလုံးအကြံပြုချက် (Suggestions)",
                        subtitle = "Offline Word Prediction, Auto-correct & Emoji Suggestions",
                        trailingValue = if (settings.suggestionsEnabled) "On" else "Off",
                        showDivider = true,
                        onClick = onOpenSuggestions
                    )
                    CompactNavRow(
                        icon = Icons.Rounded.Book,
                        title = "ကိုယ်ပိုင်အဘိဓာန် (Personal Dictionary)",
                        subtitle = "မိမိအမြဲသုံးသော စကားလုံးနှင့် Shortcut များ",
                        trailingValue = "$personalWordsCount words",
                        showDivider = false,
                        onClick = onOpenPersonalDictionary
                    )
                }
            }
        }

        // Section 3: Appearance & Feedback
        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CompactSectionHeader(title = "၃။ အသွင်အပြင်၊ အသံနှင့် တုန်ခါမှု")
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    CompactNavRow(
                        icon = Icons.Rounded.AspectRatio,
                        title = "ကီးဘုတ် အရွယ်အစားနှင့် ပုံစံ",
                        subtitle = "Height, Key Size, Font Size, Corner Radius & Spacing",
                        trailingValue = "${settings.keyboardHeightDp.roundToInt()}dp",
                        showDivider = true,
                        onClick = onOpenAppearance
                    )
                    CompactNavRow(
                        icon = Icons.Rounded.VolumeUp,
                        title = "အသံနှင့် တုန်ခါမှု (Sound & Vibration)",
                        subtitle = "Key Press Sound, Volume & Haptic Intensity",
                        trailingValue = if (settings.soundEnabled) "${(settings.soundVolume * 100).roundToInt()}%" else "Muted",
                        showDivider = true,
                        onClick = onOpenSoundVibration
                    )
                    CompactNavRow(
                        icon = Icons.Rounded.Palette,
                        title = "Theme ပြခန်းနှင့် Editor",
                        subtitle = "Built-in Theme (၁၀) မျိုးနှင့် ဓာတ်ပုံနောက်ခံ",
                        trailingValue = activeTheme.name,
                        showDivider = false,
                        onClick = onOpenThemes
                    )
                }
            }
        }

        // Section 4: Tools & Accessibility
        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CompactSectionHeader(title = "၄။ Clipboard, Emoji နှင့် Accessibility")
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    CompactNavRow(
                        icon = Icons.Rounded.ContentPaste,
                        title = "Clipboard စီမံခန့်ခွဲမှု",
                        subtitle = "Pin, Delete, Unpinned ရှင်းလင်းမှုနှင့် Password ကာကွယ်မှု",
                        trailingValue = if (settings.clipboardHistoryEnabled) "$clipboardCount saved" else "Off",
                        showDivider = true,
                        onClick = onOpenClipboardSettings
                    )
                    CompactNavRow(
                        icon = Icons.Rounded.EmojiEmotions,
                        title = "Emoji နှင့် သင်္ကေတများ",
                        subtitle = "Skin Tone, မြန်မာဂဏန်း Default နှင့် Recent Emoji",
                        trailingValue = if (settings.defaultMyanmarDigits) "၁၂၃" else "123",
                        showDivider = true,
                        onClick = onOpenEmojiSettings
                    )
                    CompactNavRow(
                        icon = Icons.Rounded.AccessibilityNew,
                        title = "သုံးစွဲရလွယ်ကူမှု (Accessibility)",
                        subtitle = "High Contrast Mode, Reduced Motion & Touch Targets",
                        trailingValue = if (settings.highContrastMode) "High Contrast" else "Standard",
                        showDivider = false,
                        onClick = onOpenAccessibility
                    )
                }
            }
        }

        // Section 5: Privacy, Backup & Support
        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CompactSectionHeader(title = "၅။ ကိုယ်ရေးလုံခြုံမှု၊ Backup နှင့် အကူအညီ")
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    CompactNavRow(
                        icon = Icons.Rounded.Lock,
                        title = "ကိုယ်ရေးလုံခြုံမှု (Privacy & Security)",
                        subtitle = "100% Offline, No Internet Permission & Password Safety",
                        trailingValue = "Offline",
                        showDivider = true,
                        onClick = onOpenPrivacy
                    )
                    CompactNavRow(
                        icon = Icons.Rounded.Backup,
                        title = "Data & Backup (JSON Export / Import)",
                        subtitle = "Settings, Dictionary & Custom Themes ကို ဖုန်းထဲတွင် သိမ်းဆည်းရန်",
                        showDivider = true,
                        onClick = onOpenDataBackup
                    )
                    CompactNavRow(
                        icon = Icons.AutoMirrored.Rounded.HelpOutline,
                        title = "Help Center & Troubleshooting",
                        subtitle = "ပြဿနာဖြေရှင်းနည်းများနှင့် Unicode လမ်းညွှန်",
                        showDivider = true,
                        onClick = onOpenHelp
                    )
                    CompactNavRow(
                        icon = Icons.Rounded.Info,
                        title = "မကွေးကီးဘုတ် အကြောင်း (About)",
                        subtitle = "Version ${BuildConfig.VERSION_NAME} • ${BuildConfig.APPLICATION_ID}",
                        showDivider = false,
                        onClick = onOpenAbout
                    )
                }
            }
        }
    }
}
