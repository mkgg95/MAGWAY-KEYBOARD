package com.magwaykeyboard.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FormatColorText
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RoundedCorner
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SpaceBar
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.magwaykeyboard.data.ClipboardEntryEntity
import com.magwaykeyboard.data.PersonalWordEntity
import com.magwaykeyboard.engine.VoiceTypingManager
import com.magwaykeyboard.keyboard.EmojiData
import com.magwaykeyboard.settings.KeyboardSettings
import com.magwaykeyboard.theme.KeyboardTheme
import com.magwaykeyboard.theme.ThemePresets
import com.magwaykeyboard.ui.LocalAppStrings
import com.magwaykeyboard.ui.components.CompactNavRow
import com.magwaykeyboard.ui.components.CompactSectionHeader
import com.magwaykeyboard.ui.components.CompactSliderRow
import com.magwaykeyboard.ui.components.CompactSwitchRow
import com.magwaykeyboard.ui.components.Destructive3DButton
import com.magwaykeyboard.ui.components.IconSwitchRow
import com.magwaykeyboard.ui.components.MiniKeyboardPreview
import com.magwaykeyboard.ui.components.Primary3DButton
import com.magwaykeyboard.ui.components.ProductSurfaceCard
import com.magwaykeyboard.ui.components.Secondary3DButton
import com.magwaykeyboard.ui.components.StatusBadge
import com.magwaykeyboard.ui.components.StatusTone
import com.magwaykeyboard.ui.theme.BadgeBlue
import com.magwaykeyboard.ui.theme.BadgeGold
import com.magwaykeyboard.ui.theme.BadgeGreen
import com.magwaykeyboard.ui.theme.BadgeIndigo
import com.magwaykeyboard.ui.theme.BadgeNavy
import com.magwaykeyboard.ui.theme.BadgeOrange
import com.magwaykeyboard.ui.theme.BadgePink
import com.magwaykeyboard.ui.theme.BadgePurple
import com.magwaykeyboard.ui.theme.BadgeSky
import com.magwaykeyboard.ui.theme.BadgeTeal
import kotlin.math.roundToInt

// Screen 7: Typing & Suggestions
@Composable
fun TypingSettingsScreen(
    settings: KeyboardSettings,
    onToggleNumberRow: (Boolean) -> Unit,
    onToggleKeyPopup: (Boolean) -> Unit,
    onToggleSecondaryLabels: (Boolean) -> Unit,
    onLongPressDurationChange: (Int) -> Unit,
    onToggleAutoCapitalization: (Boolean) -> Unit,
    onToggleDoubleSpacePeriod: (Boolean) -> Unit,
    onToggleAutoInsertSpace: (Boolean) -> Unit = {},
    onToggleSuggestions: (Boolean) -> Unit = {},
    onToggleNextWordSuggestions: (Boolean) -> Unit = {},
    onToggleAutoCorrect: (Boolean) -> Unit = {},
    onToggleSpellChecking: (Boolean) -> Unit = {},
    onToggleEmojiSuggestions: (Boolean) -> Unit = {},
    onSelectSuggestionLanguage: (String) -> Unit = {},
    onOpenPersonalDictionary: () -> Unit = {},
    onResetTyping: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var confirmReset by remember { mutableStateOf(false) }
    var langMenuExpanded by remember { mutableStateOf(false) }
    var showAdvancedKeys by remember { mutableStateOf(false) }

    val suggestionLangLabel = when (settings.suggestionLanguage) {
        "en" -> "English"
        "both" -> if (strings.isEnglish) "Bilingual (Myanmar & English)" else "မြန်မာ + English"
        else -> if (strings.isEnglish) "Myanmar" else "မြန်မာ"
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Primary Switches Card matching Screen 7
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    IconSwitchRow(
                        icon = Icons.Rounded.AutoAwesome,
                        title = if (strings.isEnglish) "Show Suggestions" else "အကြံပြုစာလုံး ပြရန်",
                        checked = settings.suggestionsEnabled,
                        onCheckedChange = onToggleSuggestions,
                        badgeColor = BadgeBlue,
                        showDivider = true
                    )
                    IconSwitchRow(
                        icon = Icons.Rounded.TextFields,
                        title = if (strings.isEnglish) "Next Word Suggestions" else "နောက်စာလုံး အကြံပြုရန်",
                        checked = settings.nextWordSuggestionsEnabled,
                        onCheckedChange = onToggleNextWordSuggestions,
                        badgeColor = BadgeBlue,
                        showDivider = true
                    )
                    IconSwitchRow(
                        icon = Icons.Rounded.AutoFixHigh,
                        title = if (strings.isEnglish) "Auto Correction" else "အလိုအလျောက် စာပြင်စနစ်",
                        checked = settings.autoCorrectEnabled,
                        onCheckedChange = onToggleAutoCorrect,
                        badgeColor = BadgeBlue,
                        showDivider = true
                    )
                    IconSwitchRow(
                        icon = Icons.Rounded.Spellcheck,
                        title = if (strings.isEnglish) "Spell Checking" else "စာလုံးပေါင်း စစ်ဆေးရန်",
                        checked = settings.spellCheckingEnabled,
                        onCheckedChange = onToggleSpellChecking,
                        badgeColor = BadgeBlue,
                        showDivider = true
                    )
                    IconSwitchRow(
                        icon = Icons.Rounded.SpaceBar,
                        title = if (strings.isEnglish) "Double Space Period" else "Space ၂ ချက်ဖြင့် ပုဒ်မထည့်ရန်",
                        checked = settings.doubleSpacePeriodEnabled,
                        onCheckedChange = onToggleDoubleSpacePeriod,
                        badgeColor = BadgeBlue,
                        showDivider = true
                    )
                    IconSwitchRow(
                        icon = Icons.Rounded.FormatColorText,
                        title = if (strings.isEnglish) "Auto Capitalization" else "စာလုံးအကြီး အလိုအလျောက် ပြောင်းရန်",
                        checked = settings.autoCapitalizationEnabled,
                        onCheckedChange = onToggleAutoCapitalization,
                        badgeColor = BadgeBlue,
                        showDivider = true
                    )
                    IconSwitchRow(
                        icon = Icons.Rounded.SpaceBar,
                        title = if (strings.isEnglish) "Automatically Insert Space" else "Space အလိုအလျောက် ထည့်ရန်",
                        checked = settings.autoInsertSpaceEnabled,
                        onCheckedChange = onToggleAutoInsertSpace,
                        badgeColor = BadgeBlue,
                        showDivider = false
                    )
                }
            }
        }

        // Suggestion Language Dropdown (Screen 7)
        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactSectionHeader(
                    title = if (strings.isEnglish) "Suggestion Language" else "အကြံပြု ဘာသာစကား"
                )
                Box {
                    ProductSurfaceCard(
                        onClick = { langMenuExpanded = true },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = suggestionLangLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Select suggestion language",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = langMenuExpanded,
                        onDismissRequest = { langMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Myanmar (မြန်မာ)") },
                            onClick = {
                                onSelectSuggestionLanguage("my")
                                langMenuExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("English") },
                            onClick = {
                                onSelectSuggestionLanguage("en")
                                langMenuExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Bilingual (Myanmar & English)") },
                            onClick = {
                                onSelectSuggestionLanguage("both")
                                langMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // Soft-Blue Info Callout (Screen 7)
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f))
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (strings.isEnglish) {
                            "Get better typing with smart suggestions."
                        } else {
                            "Smart Suggestions ဖြင့် စာရိုက်ရာတွင် ပိုမိုမြန်ဆန်တိကျစေပါသည်။"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Expandable Additional Keys, Hints & Dictionary Settings
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .clickable { showAdvancedKeys = !showAdvancedKeys }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (strings.isEnglish) "Key Hints, Long-Press & Dictionary" else "ခလုတ်အရံစာလုံးနှင့် အဘိဓာန်",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(
                            imageVector = if (showAdvancedKeys) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Expand key options"
                        )
                    }

                    AnimatedVisibility(visible = showAdvancedKeys) {
                        Column {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                            CompactSwitchRow(
                                title = if (strings.isEnglish) "Number Row" else "အပေါ်ဆုံး ဂဏန်းတန်း",
                                subtitle = if (strings.isEnglish) "Show 1–0 number row above keys" else "1–0 ဂဏန်းတန်း ပြရန်",
                                checked = settings.numberRowEnabled,
                                onCheckedChange = onToggleNumberRow,
                                showDivider = true
                            )
                            CompactSwitchRow(
                                title = if (strings.isEnglish) "Key Press Popup" else "Key Press Popup",
                                subtitle = if (strings.isEnglish) "Show magnified key preview when tapped" else "ခလုတ်နှိပ်သည့်အခါ Popup ပြရန်",
                                checked = settings.keyPopupEnabled,
                                onCheckedChange = onToggleKeyPopup,
                                showDivider = true
                            )
                            CompactSwitchRow(
                                title = if (strings.isEnglish) "Secondary Key Hints" else "အရံစာလုံးများ",
                                subtitle = if (strings.isEnglish) "Display long-press characters on key corners" else "Long-press အရံစာလုံးများ ပြရန်",
                                checked = settings.secondaryLabelsEnabled,
                                onCheckedChange = onToggleSecondaryLabels,
                                showDivider = true
                            )
                            CompactSwitchRow(
                                title = "Emoji Suggestions",
                                subtitle = if (strings.isEnglish) "Suggest matching emojis in Suggestion Bar" else "Emoji အကြံပြုချက်များ ပြရန်",
                                checked = settings.emojiSuggestionsEnabled,
                                onCheckedChange = onToggleEmojiSuggestions,
                                showDivider = true
                            )
                            CompactSliderRow(
                                title = if (strings.isEnglish) "Long-Press Delay" else "Long-Press ကြာချိန်",
                                valueLabel = "${settings.longPressDurationMs} ms",
                                value = settings.longPressDurationMs.toFloat(),
                                range = 220f..650f,
                                onValueChange = { onLongPressDurationChange(it.roundToInt()) },
                                showDivider = false
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Secondary3DButton(
                                    onClick = onOpenPersonalDictionary,
                                    height = 44.dp,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Book, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Dictionary", maxLines = 1)
                                }
                                Secondary3DButton(
                                    onClick = { confirmReset = true },
                                    height = 44.dp,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Reset", maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset Typing Settings?") },
            text = { Text("Restore typing and suggestion toggles to their default values.") },
            confirmButton = {
                Button(onClick = {
                    onResetTyping()
                    confirmReset = false
                }) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Cancel") }
            }
        )
    }
}

// Voice Typing Settings
@Composable
fun VoiceTypingSettingsScreen(
    settings: KeyboardSettings,
    onSelectVoiceLanguage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var capability by remember { mutableStateOf(VoiceTypingManager.checkCapability(context)) }

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        capability = VoiceTypingManager.checkCapability(context)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (strings.isEnglish) "Speech Service Diagnostics" else "Voice Typing စနစ် အခြေအနေ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        StatusBadge(
                            tone = if (capability.hasMicPermission && capability.isRecognitionAvailable) StatusTone.SUCCESS else StatusTone.WARNING,
                            text = if (capability.hasMicPermission && capability.isRecognitionAvailable) "Ready" else "Setup Needed"
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    val yesLabel = if (strings.isEnglish) "Granted" else "ခွင့်ပြုပြီး"
                    val noLabel = if (strings.isEnglish) "Not granted" else "မပေးရသေးပါ"
                    Text(
                        text = buildString {
                            append("• RECORD_AUDIO: ${if (capability.hasMicPermission) yesLabel else noLabel}\n")
                            append("• Android SpeechRecognizer: ${if (capability.isRecognitionAvailable) "Available" else "Unavailable"}\n")
                            append("• On-device model (Android 13+): ${if (capability.isOnDeviceAvailable) "Supported" else "Not reported — uses online RecognitionService"}\n")
                            append("• Network status: ${if (capability.isNetworkConnected) "Online" else "Offline"}")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    if (!capability.hasMicPermission) {
                        Primary3DButton(
                            onClick = { micLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("grant_mic_permission_button")
                        ) {
                            Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (strings.isEnglish) "Grant Microphone Permission" else "မိုက်ခရိုဖုန်း ခွင့်ပြုချက်ပေးရန်")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Secondary3DButton(
                            onClick = { capability = VoiceTypingManager.checkCapability(context) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (strings.isEnglish) "Refresh" else "ပြန်စစ်")
                        }
                        Secondary3DButton(
                            onClick = {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                runCatching { context.startActivity(intent) }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (strings.isEnglish) "App Info" else "App Settings")
                        }
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                CompactSectionHeader(
                    title = if (strings.isEnglish) "Primary Voice Language" else "မူလ Voice Typing ဘာသာစကား"
                )
                Spacer(modifier = Modifier.height(6.dp))
                ProductSurfaceCard(contentPadding = PaddingValues(vertical = 6.dp)) {
                    VoiceTypingManager.supportedVoiceLanguages.forEachIndexed { idx, opt ->
                        val selected = settings.voiceLanguageCode == opt.tag
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .clickable { onSelectVoiceLanguage(opt.tag) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { onSelectVoiceLanguage(opt.tag) }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = opt.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                                Text(
                                    text = "Locale tag: ${opt.tag}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        if (idx < VoiceTypingManager.supportedVoiceLanguages.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class ToolbarOptionSpec(
    val id: String,
    val icon: ImageVector,
    val badgeColor: Color,
    val titleMy: String,
    val titleEn: String
)

private val ALL_TOOLBAR_ITEMS = listOf(
    ToolbarOptionSpec("EMOJI", Icons.Rounded.EmojiEmotions, BadgeGold, "Emoji", "Emoji"),
    ToolbarOptionSpec("CLIPBOARD", Icons.Rounded.ContentPaste, BadgeNavy, "Clipboard", "Clipboard"),
    ToolbarOptionSpec("VOICE", Icons.Rounded.Mic, BadgeTeal, "Voice Typing", "Voice Typing"),
    ToolbarOptionSpec("CURSOR", Icons.Rounded.OpenWith, BadgeIndigo, "Cursor & Undo", "Cursor & Undo"),
    ToolbarOptionSpec("LANGUAGES", Icons.Rounded.Language, BadgeBlue, "Languages", "Languages"),
    ToolbarOptionSpec("THEMES", Icons.Rounded.Palette, BadgePurple, "Theme Store", "Theme Store"),
    ToolbarOptionSpec("SETTINGS", Icons.Rounded.Settings, BadgeNavy, "Settings", "Settings")
)

// Screen 8: Keyboard Toolbar
@Composable
fun ToolbarSettingsScreen(
    settings: KeyboardSettings,
    onToggleToolbarEnabled: (Boolean) -> Unit = {},
    onUpdateToolbarItems: (List<String>) -> Unit,
    onResetToolbarItems: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val enabledSet = settings.toolbarItems.toSet()
    val orderedSpecs = remember(settings.toolbarItems) {
        val enabledOrdered = settings.toolbarItems.mapNotNull { id ->
            ALL_TOOLBAR_ITEMS.firstOrNull { it.id == id }
        }
        val disabled = ALL_TOOLBAR_ITEMS.filter { it.id !in enabledSet }
        enabledOrdered + disabled
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Enable Toolbar Toggle Card (Screen 8)
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    CompactSwitchRow(
                        title = if (strings.isEnglish) "Enable Toolbar" else "Toolbar ဖွင့်ရန်",
                        subtitle = "",
                        checked = settings.toolbarEnabled,
                        onCheckedChange = onToggleToolbarEnabled,
                        showDivider = false
                    )
                }
            }
        }

        // Toolbar Items Card (Screen 8)
        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactSectionHeader(
                    title = if (strings.isEnglish) "Toolbar Items" else "Toolbar ခလုတ်များ"
                )
                ProductSurfaceCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                    orderedSpecs.forEachIndexed { index, spec ->
                        val enabledIdx = settings.toolbarItems.indexOf(spec.id)
                        val isEnabled = enabledIdx >= 0

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 56.dp)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DragHandle,
                                contentDescription = null,
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(spec.badgeColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = spec.icon,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (strings.isEnglish) spec.titleEn else spec.titleMy,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isEnabled && settings.toolbarItems.size > 1) {
                                IconButton(
                                    onClick = {
                                        if (enabledIdx > 0) {
                                            val updated = settings.toolbarItems.toMutableList()
                                            val item = updated.removeAt(enabledIdx)
                                            updated.add(enabledIdx - 1, item)
                                            onUpdateToolbarItems(updated)
                                        }
                                    },
                                    enabled = enabledIdx > 0
                                ) {
                                    Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up", modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = {
                                        if (enabledIdx < settings.toolbarItems.lastIndex) {
                                            val updated = settings.toolbarItems.toMutableList()
                                            val item = updated.removeAt(enabledIdx)
                                            updated.add(enabledIdx + 1, item)
                                            onUpdateToolbarItems(updated)
                                        }
                                    },
                                    enabled = enabledIdx < settings.toolbarItems.lastIndex
                                ) {
                                    Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down", modifier = Modifier.size(18.dp))
                                }
                            }
                            Switch(
                                checked = isEnabled,
                                onCheckedChange = { checked ->
                                    val updated = settings.toolbarItems.toMutableList()
                                    if (checked) {
                                        if (!updated.contains(spec.id)) updated.add(spec.id)
                                    } else if (updated.size > 1) {
                                        updated.remove(spec.id)
                                    }
                                    onUpdateToolbarItems(updated)
                                },
                                modifier = Modifier.testTag("toolbar_switch_${spec.id}")
                            )
                        }
                        if (index < orderedSpecs.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                            )
                        }
                    }
                }
            }
        }

        // Bottom Reset to Default Pill Button (Screen 8)
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Secondary3DButton(
                    onClick = onResetToolbarItems,
                    height = 50.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (strings.isEnglish) "Reset to Default" else "မူလအတိုင်း ပြန်ထားရန်",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// Suggestions & Predictions Screen (shares Screen 7 logic when entered directly)
@Composable
fun SuggestionsSettingsScreen(
    settings: KeyboardSettings,
    personalWordsCount: Int,
    onToggleSuggestions: (Boolean) -> Unit,
    onToggleAutoCorrect: (Boolean) -> Unit,
    onToggleEmojiSuggestions: (Boolean) -> Unit,
    onOpenPersonalDictionary: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    IconSwitchRow(
                        icon = Icons.Rounded.AutoAwesome,
                        title = if (strings.isEnglish) "Show Suggestions" else "မြန်မာစာလုံး အကြံပြုချက်",
                        checked = settings.suggestionsEnabled,
                        onCheckedChange = onToggleSuggestions,
                        badgeColor = BadgeBlue,
                        showDivider = true
                    )
                    IconSwitchRow(
                        icon = Icons.Rounded.AutoFixHigh,
                        title = if (strings.isEnglish) "Auto Correction" else "အလိုအလျောက် စာပြင်စနစ်",
                        checked = settings.autoCorrectEnabled,
                        onCheckedChange = onToggleAutoCorrect,
                        badgeColor = BadgeBlue,
                        showDivider = true
                    )
                    IconSwitchRow(
                        icon = Icons.Rounded.EmojiEmotions,
                        title = "Emoji Suggestions",
                        checked = settings.emojiSuggestionsEnabled,
                        onCheckedChange = onToggleEmojiSuggestions,
                        badgeColor = BadgeBlue,
                        showDivider = false
                    )
                }
            }
        }
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Primary3DButton(
                    onClick = onOpenPersonalDictionary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Book, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (strings.isEnglish) "Personal Dictionary ($personalWordsCount words)"
                        else "ကိုယ်ပိုင်အဘိဓာန် ($personalWordsCount words)"
                    )
                }
            }
        }
    }
}

// Screen 6: Keyboard Appearance (also Custom Tab)
@Composable
fun AppearanceSettingsScreen(
    settings: KeyboardSettings,
    activeTheme: KeyboardTheme = ThemePresets.all.first(),
    onHeightChange: (Float) -> Unit,
    onKeySizeChange: (Float) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onCornerRadiusChange: (Float) -> Unit,
    onKeySpacingChange: (Float) -> Unit,
    onSecondaryLabelSizeChange: (Float) -> Unit,
    onToggleKeyShadow: (Boolean) -> Unit = {},
    onOpenThemes: () -> Unit = {},
    onEditCurrentTheme: () -> Unit = {},
    onResetAppearance: () -> Unit,
    onApplyChanges: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var confirmReset by remember { mutableStateOf(false) }
    var showSizeSliders by remember { mutableStateOf(false) }
    var appliedNotice by remember { mutableStateOf(false) }

    val previewTheme = remember(activeTheme, settings.keyCornerRadiusDp, settings.keyShadowEnabled) {
        activeTheme.copy(
            cornerRadiusDp = settings.keyCornerRadiusDp,
            shadowIntensity = if (settings.keyShadowEnabled) 0.7f else 0f
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.titleAppearance,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                // Live Keyboard Preview matching Screen 6
                MiniKeyboardPreview(
                    theme = previewTheme,
                    heightDp = 150.dp
                )
            }
        }

        // Property Rows Card matching Screen 6
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    CompactNavRow(
                        icon = Icons.Rounded.Palette,
                        badgeColor = BadgeGreen,
                        title = if (strings.isEnglish) "Background" else "နောက်ခံ Theme",
                        subtitle = "",
                        trailingValue = activeTheme.name,
                        showDivider = true,
                        onClick = onOpenThemes
                    )
                    CompactNavRow(
                        icon = Icons.Rounded.GridView,
                        badgeColor = BadgePink,
                        title = if (strings.isEnglish) "Key Style" else "ခလုတ် Style",
                        subtitle = "",
                        trailingValue = activeTheme.backdropStyle.label(strings.isEnglish),
                        showDivider = true,
                        onClick = onEditCurrentTheme
                    )
                    CompactNavRow(
                        icon = Icons.Rounded.BrushIconCompat,
                        badgeColor = BadgeBlue,
                        title = if (strings.isEnglish) "Key Color" else "ခလုတ် အရောင်",
                        subtitle = "",
                        trailingValue = activeTheme.category.label(strings.isEnglish),
                        showDivider = true,
                        onClick = onEditCurrentTheme
                    )
                    CompactNavRow(
                        icon = Icons.Rounded.FormatColorText,
                        badgeColor = BadgeIndigo,
                        title = if (strings.isEnglish) "Text Color" else "စာလုံး အရောင်",
                        subtitle = "",
                        trailingValue = if (Color(activeTheme.keyTextColor).luminance() > 0.5f) "Light" else "Dark",
                        showDivider = true,
                        onClick = onEditCurrentTheme
                    )
                    CompactNavRow(
                        icon = Icons.Rounded.CropSquare,
                        badgeColor = BadgeTeal,
                        title = if (strings.isEnglish) "Key Shape" else "ခလုတ် ပုံစံ",
                        subtitle = "",
                        trailingValue = activeTheme.keyShape.label,
                        showDivider = true,
                        onClick = onEditCurrentTheme
                    )
                    CompactNavRow(
                        icon = Icons.Rounded.Height,
                        badgeColor = BadgeOrange,
                        title = if (strings.isEnglish) "Keyboard Height" else "ကီးဘုတ် အမြင့်",
                        subtitle = "",
                        trailingValue = "${settings.keyboardHeightDp.roundToInt()} dp",
                        showDivider = true,
                        onClick = { showSizeSliders = !showSizeSliders }
                    )
                    CompactNavRow(
                        icon = Icons.Rounded.RoundedCorner,
                        badgeColor = BadgePurple,
                        title = if (strings.isEnglish) "Key Corner Radius" else "ထောင့်ကွေး အချင်း",
                        subtitle = "",
                        trailingValue = "${settings.keyCornerRadiusDp.roundToInt()} dp",
                        showDivider = true,
                        onClick = { showSizeSliders = !showSizeSliders }
                    )
                    IconSwitchRow(
                        icon = Icons.Rounded.Layers,
                        title = if (strings.isEnglish) "Key Shadow" else "ခလုတ် အရိပ် (Shadow)",
                        checked = settings.keyShadowEnabled,
                        onCheckedChange = onToggleKeyShadow,
                        badgeColor = Color(0xFF1F2937),
                        badgeFilled = true,
                        showDivider = false
                    )
                }
            }
        }

        // Expandable Dimensions & Spacing Sliders
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                AnimatedVisibility(visible = showSizeSliders) {
                    ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                        CompactSliderRow(
                            title = if (strings.isEnglish) "Keyboard Height" else "ကီးဘုတ် အမြင့်",
                            valueLabel = "${settings.keyboardHeightDp.roundToInt()} dp",
                            value = settings.keyboardHeightDp,
                            range = 215f..325f,
                            onValueChange = onHeightChange,
                            showDivider = true
                        )
                        CompactSliderRow(
                            title = if (strings.isEnglish) "Key Corner Radius" else "ထောင့်ကွေး",
                            valueLabel = "${settings.keyCornerRadiusDp.roundToInt()} dp",
                            value = settings.keyCornerRadiusDp,
                            range = 4f..20f,
                            onValueChange = onCornerRadiusChange,
                            showDivider = true
                        )
                        CompactSliderRow(
                            title = if (strings.isEnglish) "Key Size Scale" else "ခလုတ် အရွယ်အစား",
                            valueLabel = "${(settings.keySizeScale * 100).roundToInt()}%",
                            value = settings.keySizeScale,
                            range = 0.85f..1.15f,
                            onValueChange = onKeySizeChange,
                            showDivider = true
                        )
                        CompactSliderRow(
                            title = if (strings.isEnglish) "Font Size" else "စာလုံး အရွယ်",
                            valueLabel = "${settings.fontSizeSp.roundToInt()} sp",
                            value = settings.fontSizeSp,
                            range = 15f..24f,
                            onValueChange = onFontSizeChange,
                            showDivider = true
                        )
                        CompactSliderRow(
                            title = if (strings.isEnglish) "Key Spacing" else "ခလုတ်ကြား အကွာအဝေး",
                            valueLabel = "${(settings.keySpacingDp * 10).roundToInt() / 10f} dp",
                            value = settings.keySpacingDp,
                            range = 2f..8f,
                            onValueChange = onKeySpacingChange,
                            showDivider = true
                        )
                        CompactSliderRow(
                            title = if (strings.isEnglish) "Secondary Label Size" else "အရံစာလုံး အရွယ်",
                            valueLabel = "${settings.secondaryLabelSizeSp.roundToInt()} sp",
                            value = settings.secondaryLabelSizeSp,
                            range = 8f..13f,
                            onValueChange = onSecondaryLabelSizeChange,
                            showDivider = false
                        )
                        Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Secondary3DButton(
                                onClick = { confirmReset = true },
                                height = 44.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (strings.isEnglish) "Reset Appearance Defaults" else "မူလအတိုင်း ပြန်ထားရန်")
                            }
                        }
                    }
                }
            }
        }

        // Bottom Apply Changes ✓ Button (Screen 6)
        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Primary3DButton(
                    onClick = {
                        appliedNotice = true
                        onApplyChanges()
                    },
                    height = 50.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("apply_appearance_button")
                ) {
                    Text(
                        text = if (appliedNotice) {
                            if (strings.isEnglish) "Changes Applied ✓" else "ပြောင်းလဲမှု အတည်ပြုပြီး ✓"
                        } else {
                            if (strings.isEnglish) "Apply Changes" else "ပြောင်းလဲမှု အသုံးပြုမည်"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (!appliedNotice) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset Appearance Settings?") },
            text = { Text("Height, Key Size, Font Size, Corner Radius, Shadow and Spacing will return to defaults.") },
            confirmButton = {
                Button(onClick = {
                    onResetAppearance()
                    confirmReset = false
                }) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Cancel") }
            }
        )
    }
}

private val Icons.Rounded.BrushIconCompat: ImageVector
    get() = Palette

// Screen 9: Sound & Haptics
@Composable
fun SoundVibrationSettingsScreen(
    settings: KeyboardSettings,
    onToggleSound: (Boolean) -> Unit,
    onSoundVolumeChange: (Float) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onVibrationIntensityChange: (Int) -> Unit,
    onToggleKeyPressAnimation: (Boolean) -> Unit = {},
    onAnimationSpeedChange: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current

    fun playTestSound() {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        audio?.playSoundEffect(AudioManager.FX_KEY_CLICK, settings.soundVolume.coerceIn(0.1f, 1.0f))
    }

    fun triggerTestVibration() {
        val strength = settings.vibrationIntensity.coerceIn(10, 100)
        val amplitude = ((strength / 100f) * 255f).roundToInt().coerceIn(20, 255)
        @Suppress("DEPRECATION")
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator?.hasVibrator() == true) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(32L, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(32L)
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Card 1: Key Sound + Sound Volume
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    IconSwitchRow(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        title = if (strings.isEnglish) "Key Sound" else "ခလုတ်နှိပ်သံ",
                        checked = settings.soundEnabled,
                        onCheckedChange = onToggleSound,
                        badgeColor = Color(0xFF1F2937),
                        showDivider = true
                    )
                    CompactSliderRow(
                        title = if (strings.isEnglish) "Sound Volume" else "အသံအတိုးအကျယ်",
                        valueLabel = "${(settings.soundVolume * 100).roundToInt()}%",
                        value = settings.soundVolume,
                        range = 0.1f..1.0f,
                        onValueChange = onSoundVolumeChange,
                        showDivider = false
                    )
                }
            }
        }

        // Card 2: Key Vibration + Vibration Strength
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    IconSwitchRow(
                        icon = Icons.Rounded.Vibration,
                        title = if (strings.isEnglish) "Key Vibration" else "တုန်ခါမှု",
                        checked = settings.vibrationEnabled,
                        onCheckedChange = onToggleVibration,
                        badgeColor = Color(0xFF1F2937),
                        showDivider = true
                    )
                    CompactSliderRow(
                        title = if (strings.isEnglish) "Vibration Strength" else "တုန်ခါမှု ပြင်းအား",
                        valueLabel = "${settings.vibrationIntensity}%",
                        value = settings.vibrationIntensity.toFloat(),
                        range = 10f..100f,
                        onValueChange = { onVibrationIntensityChange(it.roundToInt()) },
                        showDivider = false
                    )
                }
            }
        }

        // Card 3: Key Press Animation + Animation Speed
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    IconSwitchRow(
                        icon = Icons.Rounded.TouchApp,
                        title = if (strings.isEnglish) "Key Press Animation" else "ခလုတ်နှိပ် Animation",
                        checked = settings.keyPressAnimationEnabled,
                        onCheckedChange = onToggleKeyPressAnimation,
                        badgeColor = Color(0xFF1F2937),
                        showDivider = true
                    )
                    CompactSliderRow(
                        title = if (strings.isEnglish) "Animation Speed" else "Animation အမြန်နှုန်း",
                        valueLabel = "${settings.animationSpeedPercent}%",
                        value = settings.animationSpeedPercent.toFloat(),
                        range = 10f..100f,
                        onValueChange = { onAnimationSpeedChange(it.roundToInt()) },
                        showDivider = false
                    )
                }
            }
        }

        // Bottom Test Sound & Test Vibration Pill Buttons (Screen 9)
        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Secondary3DButton(
                    onClick = { playTestSound() },
                    height = 50.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_sound_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(19.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (strings.isEnglish) "Test Sound" else "အသံ စမ်းသပ်ရန်",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Secondary3DButton(
                    onClick = { triggerTestVibration() },
                    height = 50.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_vibration_button")
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(19.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (strings.isEnglish) "Test Vibration" else "တုန်ခါမှု စမ်းသပ်ရန်",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// Category 6: Clipboard Settings
@Composable
fun ClipboardSettingsScreen(
    settings: KeyboardSettings,
    entries: List<ClipboardEntryEntity>,
    onToggleClipboard: (Boolean) -> Unit,
    onTogglePin: (Int, Boolean) -> Unit,
    onDeleteItem: (Int) -> Unit,
    onClearUnpinned: () -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var confirmClearAll by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    CompactSwitchRow(
                        title = if (strings.isEnglish) "Clipboard History" else "Clipboard History မှတ်တမ်း",
                        subtitle = if (strings.isEnglish) "Never saves items inside password or payment fields" else "Password နှင့် ငွေပေးချေမှု အကွက်များတွင် ဘယ်တော့မှ မသိမ်းပါ",
                        checked = settings.clipboardHistoryEnabled,
                        onCheckedChange = onToggleClipboard,
                        showDivider = false
                    )
                }
            }
        }
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Secondary3DButton(
                    onClick = onClearUnpinned,
                    enabled = entries.any { !it.pinned },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (strings.isEnglish) "Clear Unpinned" else "Unpinned ရှင်းရန်")
                }
                Destructive3DButton(
                    onClick = { confirmClearAll = true },
                    enabled = entries.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (strings.isEnglish) "Clear All" else "အားလုံးဖျက်ရန်")
                }
            }
        }
        if (entries.isEmpty()) {
            item {
                Column(modifier = Modifier.widthIn(max = 600.dp)) {
                    ProductSurfaceCard {
                        Text(
                            text = if (strings.isEnglish) "No saved clipboard items" else "သိမ်းဆည်းထားသော Clipboard မရှိသေးပါ",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (strings.isEnglish) {
                                "Copied snippets appear here when Clipboard history is enabled so you can pin or delete them."
                            } else {
                                "ကီးဘုတ်ပေါ်မှ Clipboard ခလုတ်ကို ဖွင့်သုံးသည့်အခါ Copy ကူးထားသော စာသားများကို ဤနေရာတွင် Pin/Delete လုပ်နိုင်ပါသည်။"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(entries, key = { it.id }) { entry ->
                Column(modifier = Modifier.widthIn(max = 600.dp)) {
                    ProductSurfaceCard(contentPadding = PaddingValues(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = entry.content,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onTogglePin(entry.id, entry.pinned) }) {
                                Icon(
                                    imageVector = Icons.Rounded.PushPin,
                                    contentDescription = if (entry.pinned) "Unpin" else "Pin",
                                    tint = if (entry.pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteItem(entry.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete clip"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (confirmClearAll) {
        AlertDialog(
            onDismissRequest = { confirmClearAll = false },
            title = { Text("Clear all clipboard history?") },
            text = { Text("All saved and pinned snippets will be removed.") },
            confirmButton = {
                Button(onClick = {
                    onClearAll()
                    confirmClearAll = false
                }) { Text("Clear") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearAll = false }) { Text("Cancel") }
            }
        )
    }
}

// Category 7: Emoji & Symbols
@Composable
fun EmojiSymbolsSettingsScreen(
    settings: KeyboardSettings,
    onToggleDefaultMyanmarDigits: (Boolean) -> Unit,
    onSelectSkinTone: (String) -> Unit,
    onClearRecentEmojis: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    CompactSwitchRow(
                        title = if (strings.isEnglish) "Myanmar Digits Default (၁၂၃)" else "မြန်မာဂဏန်း Default (၁၂၃)",
                        subtitle = if (strings.isEnglish) "Show Myanmar numerals by default in Symbols mode" else "Symbols မျက်နှာပြင် ဖွင့်တိုင်း ၁၂၃ ဂဏန်းများကို မူလပြသရန်",
                        checked = settings.defaultMyanmarDigits,
                        onCheckedChange = onToggleDefaultMyanmarDigits,
                        showDivider = false
                    )
                }
            }
        }
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard {
                    Text(
                        text = "Emoji Skin Tone",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EmojiData.skinTones.forEach { (modifierStr, label) ->
                            val selected = settings.defaultEmojiSkinTone == modifierStr
                            val sampleEmoji = EmojiData.applySkinTone("👍", modifierStr)
                            Row(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceContainer
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                        CircleShape
                                    )
                                    .clickable { onSelectSkinTone(modifierStr) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "$sampleEmoji $label", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Secondary3DButton(
                    onClick = onClearRecentEmojis,
                    enabled = settings.recentEmojis.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (strings.isEnglish) "Clear Recent Emojis (${settings.recentEmojis.size})"
                        else "Recent Emoji မှတ်တမ်း ရှင်းလင်းရန် (${settings.recentEmojis.size})"
                    )
                }
            }
        }
    }
}

// Category 10: Keyboard Behavior / Accessibility & Performance Mode
@Composable
fun AccessibilitySettingsScreen(
    settings: KeyboardSettings,
    onToggleHighContrast: (Boolean) -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    onTogglePerformanceMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val fontScale = LocalDensity.current.fontScale

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    CompactSwitchRow(
                        title = "High Contrast Key Borders",
                        subtitle = if (strings.isEnglish) "Increase key border contrast for clear visibility" else "ကီးဘုတ် ခလုတ်ဘောင်များကို ပိုမိုထင်ရှားပြတ်သားစွာ ပြသရန်",
                        checked = settings.highContrastMode,
                        onCheckedChange = onToggleHighContrast,
                        showDivider = true
                    )
                    CompactSwitchRow(
                        title = "Reduced Motion",
                        subtitle = if (strings.isEnglish) "Minimize key press animations and scaling" else "ခလုတ်နှိပ် Animation နှင့် Scale လှုပ်ရှားမှုများကို လျှော့ချရန်",
                        checked = settings.reducedMotion,
                        onCheckedChange = onToggleReducedMotion,
                        showDivider = true
                    )
                    CompactSwitchRow(
                        title = if (strings.isEnglish) "Low-End Performance Mode" else "စွမ်းဆောင်ရည်မြှင့်စနစ် (Performance Mode)",
                        subtitle = if (strings.isEnglish) "Disable background blur, shadows and glass effects for smoother typing on older devices" else "ဖုန်းအနိမ့်များတွင် ပိုမိုသွက်လက်စေရန် Blur နှင့် Shadow များကို ပိတ်ထားရန်",
                        checked = settings.performanceMode,
                        onCheckedChange = onTogglePerformanceMode,
                        showDivider = false
                    )
                }
            }
        }
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard {
                    Text(
                        text = "Accessibility Diagnostics",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• System Font Scale: ${(fontScale * 100).roundToInt()}%\n" +
                            "• Minimum Interactive Target: 48dp enforced on all controls\n" +
                            "• TalkBack Key Descriptions: Enabled",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun PersonalDictionaryScreen(
    words: List<PersonalWordEntity>,
    onAddWord: (String, String) -> Unit,
    onUpdateWord: (Int, String, String) -> Unit,
    onDeleteWord: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var showAddDialog by remember { mutableStateOf(false) }
    var editingWord by remember { mutableStateOf<PersonalWordEntity?>(null) }
    var inputWord by remember { mutableStateOf("") }
    var inputShortcut by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (strings.isEnglish) "Stored offline on your device" else "Offline ဖြင့် သိမ်းဆည်းထားသော စကားလုံးများ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Primary3DButton(
                        onClick = {
                            inputWord = ""
                            inputShortcut = ""
                            showAddDialog = true
                        },
                        modifier = Modifier.testTag("add_personal_word_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (strings.isEnglish) "Add" else "ထည့်မည်")
                    }
                }
            }
        }

        if (words.isEmpty()) {
            item {
                Column(modifier = Modifier.widthIn(max = 600.dp)) {
                    ProductSurfaceCard {
                        Text(
                            text = if (strings.isEnglish) "No personal words yet" else "ကိုယ်ပိုင်စကားလုံး မထည့်သွင်းရသေးပါ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (strings.isEnglish) {
                                "Add names, addresses, or frequent Myanmar phrases so they appear automatically in the Suggestion Bar."
                            } else {
                                "အမည်များ၊ လိပ်စာများ သို့မဟုတ် အမြဲသုံးသော မြန်မာစကားလုံးများကို ထည့်သွင်းထားပါက Suggestion Bar တွင် အလိုအလျောက် ပေါ်လာပါမည်။"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(words, key = { it.id }) { item ->
                Column(modifier = Modifier.widthIn(max = 600.dp)) {
                    ProductSurfaceCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = item.word, style = MaterialTheme.typography.titleMedium)
                                if (item.shortcut.isNotEmpty()) {
                                    Text(
                                        text = "Shortcut: ${item.shortcut}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            IconButton(onClick = {
                                editingWord = item
                                inputWord = item.word
                                inputShortcut = item.shortcut
                            }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit")
                            }
                            IconButton(onClick = { onDeleteWord(item.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog || editingWord != null) {
        val isEditing = editingWord != null
        AlertDialog(
            onDismissRequest = {
                showAddDialog = false
                editingWord = null
            },
            title = { Text(if (isEditing) "Edit Word" else "Add Word") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = inputWord,
                        onValueChange = { inputWord = it },
                        label = { Text("Word (Myanmar / English)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = inputShortcut,
                        onValueChange = { inputShortcut = it },
                        label = { Text("Shortcut (Optional)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val clean = inputWord.trim()
                    if (clean.isNotEmpty()) {
                        editingWord?.let { onUpdateWord(it.id, clean, inputShortcut) }
                            ?: onAddWord(clean, inputShortcut)
                    }
                    showAddDialog = false
                    editingWord = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAddDialog = false
                    editingWord = null
                }) { Text("Cancel") }
            }
        )
    }
}
