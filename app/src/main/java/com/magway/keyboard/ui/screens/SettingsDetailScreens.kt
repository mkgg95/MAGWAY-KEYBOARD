package com.magway.keyboard.ui.screens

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
import androidx.compose.material.icons.rounded.GifBox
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
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Translate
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.magway.keyboard.data.ClipboardEntryEntity
import com.magway.keyboard.data.PersonalWordEntity
import com.magway.keyboard.engine.VoiceTypingManager
import com.magway.keyboard.keyboard.EmojiData
import com.magway.keyboard.settings.KeyboardSettings
import com.magway.keyboard.theme.KeyPressAnimationStyle
import com.magway.keyboard.theme.KeyShapeStyle
import com.magway.keyboard.theme.KeyboardTheme
import com.magway.keyboard.theme.ThemePresets
import com.magway.keyboard.ui.LocalAppStrings
import com.magway.keyboard.ui.components.CompactNavRow
import com.magway.keyboard.ui.components.CompactSectionHeader
import com.magway.keyboard.ui.components.CompactSliderRow
import com.magway.keyboard.ui.components.CompactSwitchRow
import com.magway.keyboard.ui.components.Destructive3DButton
import com.magway.keyboard.ui.components.IconSwitchRow
import com.magway.keyboard.ui.components.MagwaySlider
import com.magway.keyboard.ui.components.MiniKeyboardPreview
import com.magway.keyboard.ui.components.Primary3DButton
import com.magway.keyboard.ui.components.ProductSurfaceCard
import com.magway.keyboard.ui.components.Secondary3DButton
import com.magway.keyboard.ui.components.StatusBadge
import com.magway.keyboard.ui.components.StatusTone
import com.magway.keyboard.ui.theme.BadgeBlue
import com.magway.keyboard.ui.theme.BadgeGold
import com.magway.keyboard.ui.theme.BadgeGreen
import com.magway.keyboard.ui.theme.BadgeIndigo
import com.magway.keyboard.ui.theme.BadgeNavy
import com.magway.keyboard.ui.theme.BadgeOrange
import com.magway.keyboard.ui.theme.BadgePink
import com.magway.keyboard.ui.theme.BadgePurple
import com.magway.keyboard.ui.theme.BadgeSky
import com.magway.keyboard.ui.theme.BadgeTeal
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
                        .background(Color(0xFF070C18))
                        .padding(bottom = 2.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1A3A63), Color(0xFF122846))
                            )
                        )
                        .border(1.dp, Color(0xFF7DD3FC).copy(alpha = 0.42f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF2563EB), Color(0xFF0284C7))
                                )
                            )
                            .border(0.9.dp, Color.White.copy(alpha = 0.35f), CircleShape),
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
                        color = Color(0xFFE0F2FE),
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
            containerColor = Color(0xFF162038),
            titleContentColor = Color(0xFFF8FAFF),
            textContentColor = Color(0xFFD5E2F5),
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
    ToolbarOptionSpec("GIF", Icons.Rounded.GifBox, BadgeBlue, "GIF", "GIF"),
    ToolbarOptionSpec("STICKER", Icons.Rounded.StickyNote2, BadgeTeal, "Stickers", "Stickers"),
    ToolbarOptionSpec("CLIPBOARD", Icons.Rounded.ContentPaste, BadgeNavy, "Clipboard", "Clipboard"),
    ToolbarOptionSpec("LANGUAGES", Icons.Rounded.Language, BadgeBlue, "Languages", "Languages"),
    ToolbarOptionSpec("THEMES", Icons.Rounded.Palette, BadgePurple, "Theme Switch", "Theme Switch"),
    ToolbarOptionSpec("VOICE", Icons.Rounded.Mic, BadgeTeal, "Voice Typing", "Voice Typing"),
    ToolbarOptionSpec("TRANSLATE", Icons.Rounded.Translate, BadgeIndigo, "Translate", "Translate"),
    ToolbarOptionSpec("SETTINGS", Icons.Rounded.Settings, BadgeNavy, "Settings", "Settings"),
    ToolbarOptionSpec("MORE", Icons.Rounded.GridView, BadgeBlue, "More Tools", "More Tools"),
    ToolbarOptionSpec("CURSOR", Icons.Rounded.OpenWith, BadgeIndigo, "Cursor & Undo", "Cursor & Undo")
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
                                    .size(38.dp)
                                    .shadow(6.dp, RoundedCornerShape(11.dp), ambientColor = spec.badgeColor.copy(alpha = 0.4f))
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                spec.badgeColor.copy(
                                                    red = (spec.badgeColor.red + 0.12f).coerceAtMost(1f),
                                                    green = (spec.badgeColor.green + 0.12f).coerceAtMost(1f),
                                                    blue = (spec.badgeColor.blue + 0.12f).coerceAtMost(1f)
                                                ),
                                                spec.badgeColor.copy(
                                                    red = (spec.badgeColor.red * 0.68f).coerceAtLeast(0f),
                                                    green = (spec.badgeColor.green * 0.68f).coerceAtLeast(0f),
                                                    blue = (spec.badgeColor.blue * 0.82f).coerceAtLeast(0f)
                                                )
                                            )
                                        )
                                    )
                                    .border(0.9.dp, Color.White.copy(alpha = 0.36f), RoundedCornerShape(11.dp)),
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
    onToggleNextWordSuggestions: (Boolean) -> Unit = {},
    onToggleAutoCorrect: (Boolean) -> Unit,
    onToggleSpellChecking: (Boolean) -> Unit = {},
    onToggleEmojiSuggestions: (Boolean) -> Unit,
    onSelectSuggestionLanguage: (String) -> Unit = {},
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
                        icon = Icons.Rounded.SpaceBar,
                        title = if (strings.isEnglish) "Next-Word Suggestions" else "နောက်စာလုံး ခန့်မှန်းချက်",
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
                        title = if (strings.isEnglish) "Myanmar Spell Check" else "စာလုံးပေါင်း စစ်ဆေးမှု",
                        checked = settings.spellCheckingEnabled,
                        onCheckedChange = onToggleSpellChecking,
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
                ProductSurfaceCard {
                    Text(
                        text = if (strings.isEnglish) "Suggestion Language" else "အကြံပြုချက် ဘာသာစကား",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("my" to "🇲🇲 မြန်မာ", "en" to "🇺🇸 EN", "both" to "🌐 နှစ်မျိုးလုံး").forEach { (code, label) ->
                            val selected = settings.suggestionLanguage == code
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF070C18))
                                    .padding(bottom = 2.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) {
                                            Brush.horizontalGradient(listOf(Color(0xFF7C3AED), Color(0xFF0284C7)))
                                        } else {
                                            Brush.verticalGradient(listOf(Color(0xFF233252), Color(0xFF162138)))
                                        }
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) Color(0xFF7DD3FC).copy(alpha = 0.72f)
                                        else Color(0xFF475569).copy(alpha = 0.48f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSelectSuggestionLanguage(code) }
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) Color.White else Color(0xFFE2ECF9),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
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

// Keyboard Appearance (All 12 User-Driven Customization Controls + Live Preview + Apply)
@Composable
fun AppearanceSettingsScreen(
    settings: KeyboardSettings,
    activeTheme: KeyboardTheme = ThemePresets.findById("minimal_white"),
    onHeightChange: (Float) -> Unit,
    onKeySizeChange: (Float) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onCornerRadiusChange: (Float) -> Unit,
    onKeySpacingChange: (Float) -> Unit,
    onSecondaryLabelSizeChange: (Float) -> Unit,
    onToggleKeyShadow: (Boolean) -> Unit = {},
    onToggleKeyPressAnimation: (Boolean) -> Unit = {},
    onOpacityChange: (Float?) -> Unit = {},
    onSelectFontStyle: (String) -> Unit = {},
    onSelectLedMode: (String) -> Unit = {},
    onLedIntensityChange: (Float) -> Unit = {},
    onLedSpeedChange: (Float) -> Unit = {},
    onToggleEmbossedText: (Boolean) -> Unit = {},
    onEmbossedTextDepthChange: (Float) -> Unit = {},
    onImportCustomFont: (Uri, (Result<String>) -> Unit) -> Unit = { _, _ -> },
    onClearCustomFont: () -> Unit = {},
    onOpenThemes: () -> Unit = {},
    onEditCurrentTheme: () -> Unit = {},
    onSaveAppearance: (
        baseTheme: KeyboardTheme,
        backgroundColor: Long,
        backgroundSecondaryColor: Long,
        keyColor: Long,
        keySecondaryColor: Long,
        specialKeyColor: Long,
        keyTextColor: Long,
        keyShape: KeyShapeStyle,
        pressAnimation: KeyPressAnimationStyle,
        keyboardHeightDp: Float,
        keySizeScale: Float,
        fontSizeSp: Float,
        cornerRadiusDp: Float,
        keySpacingDp: Float,
        secondaryLabelSizeSp: Float,
        keyShadowEnabled: Boolean,
        keyPressAnimationEnabled: Boolean,
        opacityOverride: Float?
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
    onResetAppearance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var confirmReset by remember { mutableStateOf(false) }
    var showVisualPalette by remember { mutableStateOf(true) }
    var showSizeSliders by remember { mutableStateOf(true) }
    var appliedNotice by remember { mutableStateOf(false) }
    var fontStatusMessage by remember { mutableStateOf<String?>(null) }

    val fontPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportCustomFont(uri) { result ->
                result.onSuccess { name ->
                    fontStatusMessage = "Font \"$name\" ကို အသုံးပြုထားပါသည်"
                }.onFailure { err ->
                    fontStatusMessage = err.message ?: "Font ဖိုင် ဖတ်၍မရပါ"
                }
            }
        }
    }

    // Draft customization state synced to activeTheme & settings
    var draftBgColor by remember(activeTheme.id) { mutableStateOf(activeTheme.backgroundColor) }
    var draftBgSecondary by remember(activeTheme.id) { mutableStateOf(activeTheme.backgroundSecondaryColor) }
    var draftKeyColor by remember(activeTheme.id) { mutableStateOf(activeTheme.keyColor) }
    var draftKeySecondary by remember(activeTheme.id) { mutableStateOf(activeTheme.keySecondaryColor) }
    var draftSpecialColor by remember(activeTheme.id) { mutableStateOf(activeTheme.specialKeyColor) }
    var draftTextColor by remember(activeTheme.id) { mutableStateOf(activeTheme.keyTextColor) }
    var draftKeyShape by remember(activeTheme.id) { mutableStateOf(activeTheme.keyShape) }
    var draftPressAnim by remember(activeTheme.id) { mutableStateOf(activeTheme.pressAnimation) }

    var draftHeight by remember(settings.keyboardHeightDp) { mutableStateOf(settings.keyboardHeightDp) }
    var draftKeySize by remember(settings.keySizeScale) { mutableStateOf(settings.keySizeScale) }
    var draftFontSize by remember(settings.fontSizeSp) { mutableStateOf(settings.fontSizeSp) }
    var draftCornerRadius by remember(settings.keyCornerRadiusDp) { mutableStateOf(settings.keyCornerRadiusDp) }
    var draftKeySpacing by remember(settings.keySpacingDp) { mutableStateOf(settings.keySpacingDp) }
    var draftSecLabelSize by remember(settings.secondaryLabelSizeSp) { mutableStateOf(settings.secondaryLabelSizeSp) }
    var draftKeyShadow by remember(settings.keyShadowEnabled) { mutableStateOf(settings.keyShadowEnabled) }
    var draftPressAnimEnabled by remember(settings.keyPressAnimationEnabled) { mutableStateOf(settings.keyPressAnimationEnabled) }
    var draftOpacity by remember(settings.keyboardOpacityOverride, activeTheme.id) {
        mutableStateOf(settings.keyboardOpacityOverride ?: activeTheme.backgroundOpacity)
    }

    val bgOptions = remember {
        listOf(
            0xFFF2F5F9L to 0xFFE6ECF3L,
            0xFFFFFFFFL to 0xFFF0F4F8L,
            0xFFEBF1F8L to 0xFFD8E3F0L,
            0xFFE8F3F5L to 0xFFD4E6EBL,
            0xFFF0EDF7L to 0xFFE2DCEFL,
            0xFFEDF5F0L to 0xFFDCEAE2L,
            0xFF1E293BL to 0xFF0F172AL,
            0xFFFBF2F5L to 0xFFF5E3E9L
        )
    }
    val keyOptions = remember {
        listOf(
            0xFFFFFFFFL to 0xFFF1F5F9L,
            0xFFF7F9FCL to 0xFFE8EEF5L,
            0xFFEBF1F8L to 0xFFDCE6F4L,
            0xFF3E649EL to 0xFF2C4B7BL,
            0xFF1E293BL to 0xFF0F172AL,
            0xFF3D7A8EL to 0xFF2F6172L,
            0xFFFFF5F7L to 0xFFFCE8ECL
        )
    }
    val fontColorOptions = remember {
        listOf(
            0xFF1E293BL, 0xFFF8FAFC, 0xFF3E649E, 0xFF3D7A8E, 0xFFB07D3A, 0xFF2E7D60
        )
    }

    val previewTheme = remember(
        activeTheme,
        draftBgColor,
        draftBgSecondary,
        draftKeyColor,
        draftKeySecondary,
        draftSpecialColor,
        draftTextColor,
        draftKeyShape,
        draftPressAnim,
        draftHeight,
        draftKeySize,
        draftFontSize,
        draftCornerRadius,
        draftKeySpacing,
        draftKeyShadow,
        draftPressAnimEnabled,
        draftOpacity
    ) {
        activeTheme.copy(
            backgroundColor = draftBgColor,
            backgroundSecondaryColor = draftBgSecondary,
            keyColor = draftKeyColor,
            keySecondaryColor = draftKeySecondary,
            specialKeyColor = draftSpecialColor,
            keyTextColor = draftTextColor,
            secondaryLabelColor = draftTextColor,
            keyShape = draftKeyShape,
            pressAnimation = if (draftPressAnimEnabled) draftPressAnim else KeyPressAnimationStyle.NONE,
            keyboardHeightDp = draftHeight,
            keySizeScale = draftKeySize,
            fontSizeSp = draftFontSize,
            cornerRadiusDp = draftCornerRadius,
            keySpacingDp = draftKeySpacing,
            shadowIntensity = if (draftKeyShadow) 0.65f else 0f,
            backgroundOpacity = draftOpacity,
            keyOpacity = (draftOpacity * 0.94f).coerceIn(0.35f, 1f)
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
                MiniKeyboardPreview(
                    theme = previewTheme,
                    heightDp = 156.dp
                )
            }
        }

        // Font Style & Custom .TTF Import (Noto Sans default, Noto Serif, Padauk, or Custom .ttf)
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard {
                    Text(
                        text = if (strings.isEnglish) "Myanmar & Keyboard Font" else "မြန်မာစာနှင့် ကီးဘုတ် Font",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (strings.isEnglish) {
                            "Choose sleek Noto Sans Myanmar (default), refined Noto Serif Myanmar, rounded Padauk, or import your own .ttf/.otf font."
                        } else {
                            "ခေတ်မီလှပသော Noto Sans Myanmar (မူလ)၊ ဂန္ထဝင်ဆန်သော Noto Serif Myanmar၊ Padauk သို့မဟုတ် မိမိကြိုက်ရာ .ttf Font ဖိုင်ကို ရွေးချယ်အသုံးပြုနိုင်ပါသည်။"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    val options = listOf(
                        "NOTO" to "Noto Sans",
                        "NOTO_SERIF" to "Noto Serif",
                        "PADAUK" to "Padauk",
                        "CUSTOM" to (settings.customFontName?.take(10) ?: "Custom")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        options.forEach { (styleCode, label) ->
                            val isSelected = settings.keyboardFontStyle == styleCode
                            val canSelect = styleCode != "CUSTOM" || !settings.customFontPath.isNullOrBlank()
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF070C18))
                                    .padding(bottom = 2.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) {
                                            Brush.horizontalGradient(listOf(Color(0xFF7C3AED), Color(0xFF0284C7)))
                                        } else {
                                            Brush.verticalGradient(listOf(Color(0xFF233252), Color(0xFF162138)))
                                        }
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) Color(0xFF7DD3FC).copy(alpha = 0.72f)
                                        else Color(0xFF475569).copy(alpha = 0.48f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        if (canSelect) onSelectFontStyle(styleCode)
                                        else fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "application/octet-stream", "*/*"))
                                    }
                                    .padding(horizontal = 6.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected) Color.White else Color(0xFFE2ECF9),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Secondary3DButton(
                            onClick = {
                                fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "application/octet-stream", "*/*"))
                            },
                            height = 46.dp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("import_custom_font_button")
                        ) {
                            Icon(Icons.Rounded.TextFields, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (strings.isEnglish) "Import .TTF Font" else "Font ဖိုင် (.ttf) ရွေးမည်", maxLines = 1)
                        }
                        if (!settings.customFontPath.isNullOrBlank()) {
                            Secondary3DButton(
                                onClick = {
                                    onClearCustomFont()
                                    fontStatusMessage = "Noto Sans Myanmar သို့ ပြန်ပြောင်းထားပါသည်"
                                },
                                height = 46.dp
                            ) {
                                Text(if (strings.isEnglish) "Clear" else "ဖျက်", maxLines = 1)
                            }
                        }
                    }
                    if (!fontStatusMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = fontStatusMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // RGB LED Lighting Studio Card
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard {
                    Text(
                        text = if (strings.isEnglish) "RGB LED Keyboard Lighting" else "ကီးဘုတ် RGB LED မီးအလင်းရောင်",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (strings.isEnglish) {
                            "Choose animated LED glow strips, rim lights, and reactive press bursts around every 3D keycap."
                        } else {
                            "ကီးဘုတ်ဘောင်နှင့် 3D ခလုတ်တစ်ခုချင်းစီ၏ အနားသတ်များတွင် တောက်ပလှုပ်ရှားနေမည့် LED မီးပုံစံကို ရွေးချယ်ပါ။"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    val ledRows = remember { com.magway.keyboard.theme.KeyboardLedMode.entries.chunked(2) }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ledRows.forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { mode ->
                                    val active = settings.ledMode.equals(mode.id, ignoreCase = true)
                                    val colors = mode.previewColors.map { Color(it) }
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 46.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color(0xFF070C18))
                                            .padding(bottom = 2.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (active) {
                                                    Brush.verticalGradient(listOf(Color(0xFF1D406B), Color(0xFF142B4A)))
                                                } else {
                                                    Brush.verticalGradient(listOf(Color(0xFF21304E), Color(0xFF151F35)))
                                                }
                                            )
                                            .border(
                                                width = if (active) 1.5.dp else 0.9.dp,
                                                color = if (active) (colors.firstOrNull() ?: MaterialTheme.colorScheme.primary)
                                                else Color(0xFF475569).copy(alpha = 0.50f),
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable { onSelectLedMode(mode.id) }
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                            .testTag("appearance_led_${mode.id.lowercase()}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (colors.size >= 2) Brush.linearGradient(colors)
                                                    else Brush.linearGradient(listOf(Color.Gray, Color.LightGray))
                                                )
                                                .border(0.8.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                                        )
                                        Text(
                                            text = mode.label(strings.isEnglish),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                    }
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    if (!settings.ledMode.equals("OFF", ignoreCase = true)) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (strings.isEnglish) "LED Brightness" else "LED အလင်းပြင်းအား",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                text = "${(settings.ledIntensity * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        MagwaySlider(
                            value = settings.ledIntensity,
                            onValueChange = onLedIntensityChange,
                            valueRange = 0.2f..1.0f,
                            compact = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (strings.isEnglish) "LED Speed" else "LED ရွေ့လျားနှုန်း",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                text = "${"%.1f".format(settings.ledSpeed)}x",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        MagwaySlider(
                            value = settings.ledSpeed,
                            onValueChange = onLedSpeedChange,
                            valueRange = 0.4f..2.0f,
                            compact = true
                        )
                    }
                }
            }
        }

        // 3D Embossed Keycap Text Studio Card
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (strings.isEnglish) "3D Embossed Letters" else "ဖောင်းကြွ 3D စာလုံးဒီဇိုင်း",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (strings.isEnglish) {
                                    "Sculpted multi-layer relief so glyphs rise off every keycap."
                                } else {
                                    "စာလုံးများ ခလုတ်ပေါ်တွင် ပြားကပ်မနေဘဲ ဖောင်းကြွထွက်နေသည့် 3D ပုံစံ"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.embossedTextEnabled,
                            onCheckedChange = onToggleEmbossedText,
                            modifier = Modifier.testTag("embossed_text_switch")
                        )
                    }
                    if (settings.embossedTextEnabled) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (strings.isEnglish) "3D Relief Depth" else "ဖောင်းကြွအနက်အတိမ်",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                text = "${(settings.embossedTextDepth * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        MagwaySlider(
                            value = settings.embossedTextDepth,
                            onValueChange = onEmbossedTextDepthChange,
                            valueRange = 0.35f..1.4f,
                            compact = true
                        )
                    }
                }
            }
        }

        // Quick Links: Theme Gallery & Full Theme Studio
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    CompactNavRow(
                        icon = Icons.Rounded.Palette,
                        badgeColor = MaterialTheme.colorScheme.primary,
                        title = if (strings.isEnglish) "Keyboard Background & Themes" else "ကီးဘုတ် နောက်ခံနှင့် Theme များ",
                        subtitle = activeTheme.name,
                        trailingValue = if (strings.isEnglish) "Browse" else "ရွေးမည်",
                        showDivider = true,
                        onClick = onOpenThemes
                    )
                    CompactNavRow(
                        icon = Icons.Rounded.GridView,
                        badgeColor = MaterialTheme.colorScheme.secondary,
                        title = if (strings.isEnglish) "Custom Photo & Advanced Studio" else "ကိုယ်ပိုင်ဓာတ်ပုံနှင့် Theme Studio",
                        subtitle = if (strings.isEnglish) "Upload photo background & fine colors" else "ဓာတ်ပုံနောက်ခံနှင့် အသေးစိတ်အရောင်",
                        trailingValue = "DIY",
                        showDivider = false,
                        onClick = onEditCurrentTheme
                    )
                }
            }
        }

        // Visual Customization: Background, Key Color, Font Color, Key Shape, Press Animation
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .clickable { showVisualPalette = !showVisualPalette }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (strings.isEnglish) "Colors, Shape & Animation" else "အရောင်၊ ခလုတ်ပုံစံနှင့် Animation",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = if (showVisualPalette) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Toggle visual customization"
                        )
                    }

                    AnimatedVisibility(visible = showVisualPalette) {
                        Column(
                            modifier = Modifier.padding(bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                            AppearanceSwatchRow(
                                label = if (strings.isEnglish) "Keyboard Background" else "ကီးဘုတ် နောက်ခံအရောင်",
                                colors = bgOptions.map { it.first },
                                selectedColor = draftBgColor,
                                onSelect = { idx ->
                                    val pair = bgOptions[idx]
                                    draftBgColor = pair.first
                                    draftBgSecondary = pair.second
                                    appliedNotice = false
                                }
                            )

                            AppearanceSwatchRow(
                                label = if (strings.isEnglish) "Key Color" else "ခလုတ် အရောင်",
                                colors = keyOptions.map { it.first },
                                selectedColor = draftKeyColor,
                                onSelect = { idx ->
                                    val pair = keyOptions[idx]
                                    draftKeyColor = pair.first
                                    draftKeySecondary = pair.second
                                    draftSpecialColor = pair.second
                                    appliedNotice = false
                                }
                            )

                            AppearanceSwatchRow(
                                label = if (strings.isEnglish) "Font Color" else "စာလုံး အရောင်",
                                colors = fontColorOptions,
                                selectedColor = draftTextColor,
                                onSelect = { idx ->
                                    draftTextColor = fontColorOptions[idx]
                                    appliedNotice = false
                                }
                            )

                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (strings.isEnglish) "Key Shape" else "ခလုတ် ပုံစံ",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Medium
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    KeyShapeStyle.entries.forEach { shape ->
                                        val selected = draftKeyShape == shape
                                        Box(
                                            modifier = Modifier
                                                .defaultMinSize(minHeight = 40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0xFF070C18))
                                                .padding(bottom = 2.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(
                                                    if (selected) {
                                                        Brush.horizontalGradient(listOf(Color(0xFF7C3AED), Color(0xFF0284C7)))
                                                    } else {
                                                        Brush.verticalGradient(listOf(Color(0xFF233252), Color(0xFF162138)))
                                                    }
                                                )
                                                .border(
                                                    1.dp,
                                                    if (selected) Color(0xFF7DD3FC).copy(alpha = 0.72f)
                                                    else Color(0xFF475569).copy(alpha = 0.48f),
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .clickable {
                                                    draftKeyShape = shape
                                                    appliedNotice = false
                                                }
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = shape.label,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) Color.White else Color(0xFFE2ECF9)
                                            )
                                        }
                                    }
                                }
                            }

                            IconSwitchRow(
                                icon = Icons.Rounded.TouchApp,
                                title = if (strings.isEnglish) "Key Press Animation" else "ခလုတ်နှိပ် Animation",
                                checked = draftPressAnimEnabled,
                                onCheckedChange = {
                                    draftPressAnimEnabled = it
                                    appliedNotice = false
                                    onToggleKeyPressAnimation(it)
                                },
                                badgeColor = MaterialTheme.colorScheme.primary,
                                showDivider = false
                            )

                            if (draftPressAnimEnabled) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(horizontal = 14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    KeyPressAnimationStyle.entries.forEach { anim ->
                                        val selected = draftPressAnim == anim
                                        Box(
                                            modifier = Modifier
                                                .defaultMinSize(minHeight = 40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0xFF070C18))
                                                .padding(bottom = 2.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(
                                                    if (selected) {
                                                        Brush.verticalGradient(listOf(Color(0xFF1E4470), Color(0xFF132D4D)))
                                                    } else {
                                                        Brush.verticalGradient(listOf(Color(0xFF21304E), Color(0xFF151F35)))
                                                    }
                                                )
                                                .border(
                                                    1.dp,
                                                    if (selected) Color(0xFF7DD3FC).copy(alpha = 0.72f)
                                                    else Color(0xFF475569).copy(alpha = 0.48f),
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .clickable {
                                                    draftPressAnim = anim
                                                    appliedNotice = false
                                                }
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = anim.label(strings.isEnglish),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) Color(0xFFBAE6FD) else Color(0xFFE2ECF9)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dimensions, Spacing, Typography, Transparency & Shadow
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .clickable { showSizeSliders = !showSizeSliders }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (strings.isEnglish) "Size, Spacing, Transparency & Shadow" else "အရွယ်အစား၊ အကြားအကွာအဝေး၊ Transparency နှင့် အရိပ်",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = if (showSizeSliders) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Toggle dimensions"
                        )
                    }

                    AnimatedVisibility(visible = showSizeSliders) {
                        Column {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                            CompactSliderRow(
                                title = if (strings.isEnglish) "Keyboard Height" else "ကီးဘုတ် အမြင့်",
                                valueLabel = "${draftHeight.roundToInt()} dp",
                                value = draftHeight,
                                range = 215f..325f,
                                onValueChange = {
                                    draftHeight = it
                                    appliedNotice = false
                                    onHeightChange(it)
                                },
                                showDivider = true
                            )
                            CompactSliderRow(
                                title = if (strings.isEnglish) "Key Size" else "ခလုတ် အရွယ်အစား",
                                valueLabel = "${(draftKeySize * 100).roundToInt()}%",
                                value = draftKeySize,
                                range = 0.85f..1.15f,
                                onValueChange = {
                                    draftKeySize = it
                                    appliedNotice = false
                                    onKeySizeChange(it)
                                },
                                showDivider = true
                            )
                            CompactSliderRow(
                                title = if (strings.isEnglish) "Key Spacing" else "ခလုတ်ကြား အကွာအဝေး",
                                valueLabel = "${(draftKeySpacing * 10).roundToInt() / 10f} dp",
                                value = draftKeySpacing,
                                range = 2f..8f,
                                onValueChange = {
                                    draftKeySpacing = it
                                    appliedNotice = false
                                    onKeySpacingChange(it)
                                },
                                showDivider = true
                            )
                            CompactSliderRow(
                                title = if (strings.isEnglish) "Key Corner Radius" else "ထောင့်ကွေး အချင်း",
                                valueLabel = "${draftCornerRadius.roundToInt()} dp",
                                value = draftCornerRadius,
                                range = 4f..20f,
                                onValueChange = {
                                    draftCornerRadius = it
                                    appliedNotice = false
                                    onCornerRadiusChange(it)
                                },
                                showDivider = true
                            )
                            CompactSliderRow(
                                title = if (strings.isEnglish) "Font Size" else "စာလုံး အရွယ်",
                                valueLabel = "${draftFontSize.roundToInt()} sp",
                                value = draftFontSize,
                                range = 15f..24f,
                                onValueChange = {
                                    draftFontSize = it
                                    appliedNotice = false
                                    onFontSizeChange(it)
                                },
                                showDivider = true
                            )
                            CompactSliderRow(
                                title = if (strings.isEnglish) "Keyboard Transparency" else "ကီးဘုတ် ကြည်လင်မှု (Opacity)",
                                valueLabel = "${(draftOpacity * 100).roundToInt()}%",
                                value = draftOpacity,
                                range = 0.40f..1.0f,
                                onValueChange = {
                                    draftOpacity = it
                                    appliedNotice = false
                                    onOpacityChange(it)
                                },
                                showDivider = true
                            )
                            CompactSliderRow(
                                title = if (strings.isEnglish) "Secondary Label Size" else "အရံစာလုံး အရွယ်",
                                valueLabel = "${draftSecLabelSize.roundToInt()} sp",
                                value = draftSecLabelSize,
                                range = 8f..13f,
                                onValueChange = {
                                    draftSecLabelSize = it
                                    appliedNotice = false
                                    onSecondaryLabelSizeChange(it)
                                },
                                showDivider = true
                            )
                            IconSwitchRow(
                                icon = Icons.Rounded.Layers,
                                title = if (strings.isEnglish) "Key Shadow" else "ခလုတ် အရိပ် (Shadow)",
                                checked = draftKeyShadow,
                                onCheckedChange = {
                                    draftKeyShadow = it
                                    appliedNotice = false
                                    onToggleKeyShadow(it)
                                },
                                badgeColor = MaterialTheme.colorScheme.primary,
                                showDivider = false
                            )
                            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Secondary3DButton(
                                    onClick = { confirmReset = true },
                                    height = 48.dp,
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
        }

        // Bottom Apply Changes Button
        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Primary3DButton(
                    onClick = {
                        onSaveAppearance(
                            activeTheme,
                            draftBgColor,
                            draftBgSecondary,
                            draftKeyColor,
                            draftKeySecondary,
                            draftSpecialColor,
                            draftTextColor,
                            draftKeyShape,
                            draftPressAnim,
                            draftHeight,
                            draftKeySize,
                            draftFontSize,
                            draftCornerRadius,
                            draftKeySpacing,
                            draftSecLabelSize,
                            draftKeyShadow,
                            draftPressAnimEnabled,
                            draftOpacity
                        )
                        appliedNotice = true
                    },
                    height = 50.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("apply_appearance_button")
                ) {
                    Text(
                        text = if (appliedNotice) {
                            if (strings.isEnglish) "Changes Applied" else "ပြောင်းလဲမှု အတည်ပြုပြီး"
                        } else {
                            if (strings.isEnglish) "Apply Changes" else "ပြောင်းလဲမှု အသုံးပြုမည်"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = Color(0xFF162038),
            titleContentColor = Color(0xFFF8FAFF),
            textContentColor = Color(0xFFD5E2F5),
            title = { Text("Reset Appearance Settings?") },
            text = { Text("Height, Key Size, Font Size, Corner Radius, Transparency, Shadow and Spacing will return to defaults.") },
            confirmButton = {
                Button(onClick = {
                    onResetAppearance()
                    appliedNotice = false
                    confirmReset = false
                }) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AppearanceSwatchRow(
    label: String,
    colors: List<Long>,
    selectedColor: Long,
    onSelect: (Int) -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            colors.forEachIndexed { idx, argb ->
                val selected = argb == selectedColor
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(argb))
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            shape = CircleShape
                        )
                        .clickable { onSelect(idx) },
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = if (Color(argb).luminance() > 0.5f) Color(0xFF0F172A) else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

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
                        badgeColor = MaterialTheme.colorScheme.primary,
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
                        badgeColor = MaterialTheme.colorScheme.primary,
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
                        badgeColor = MaterialTheme.colorScheme.primary,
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
            containerColor = Color(0xFF162038),
            titleContentColor = Color(0xFFF8FAFF),
            textContentColor = Color(0xFFD5E2F5),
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

// Category 6: Keyboard Behavior, One-Handed Mode & Accessibility
@Composable
fun AccessibilitySettingsScreen(
    settings: KeyboardSettings,
    onSetOneHandedMode: (String) -> Unit = {},
    onHeightChange: (Float) -> Unit = {},
    onLongPressDurationChange: (Int) -> Unit = {},
    onToggleNumberRow: (Boolean) -> Unit = {},
    onToggleKeyPopup: (Boolean) -> Unit = {},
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
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactSectionHeader(
                    title = if (strings.isEnglish) "One-Handed Mode" else "လက်တစ်ဖက်တည်း စာရိုက်စနစ်"
                )
                ProductSurfaceCard(contentPadding = PaddingValues(14.dp)) {
                    Text(
                        text = if (strings.isEnglish) {
                            "Dock the keyboard left or right for easier thumb reach on large screens."
                        } else {
                            "မျက်နှာပြင်ကြီးဖုန်းများတွင် လက်တစ်ဖက်တည်းဖြင့် အဆင်ပြေစွာ စာရိုက်နိုင်ရန် ဘယ်/ညာ ရွှေ့နိုင်ပါသည်။"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val modes = listOf(
                            "OFF" to if (strings.isEnglish) "Off" else "ပိတ်",
                            "LEFT" to if (strings.isEnglish) "Left" else "ဘယ်",
                            "RIGHT" to if (strings.isEnglish) "Right" else "ညာ"
                        )
                        modes.forEach { (mode, label) ->
                            val selected = settings.oneHandedMode == mode
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceContainer
                                    )
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSetOneHandedMode(mode) }
                                    .testTag("one_handed_${mode.lowercase()}"),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactSectionHeader(
                    title = if (strings.isEnglish) "Layout & Key Input" else "ကီးဘုတ်အမြင့်နှင့် ခလုတ်လုပ်ဆောင်ချက်"
                )
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    CompactSliderRow(
                        title = if (strings.isEnglish) "Keyboard Height" else "ကီးဘုတ် အမြင့်",
                        valueLabel = "${settings.keyboardHeightDp.roundToInt()} dp",
                        value = settings.keyboardHeightDp.coerceIn(215f, 325f),
                        range = 215f..325f,
                        onValueChange = onHeightChange,
                        showDivider = true
                    )
                    CompactSliderRow(
                        title = if (strings.isEnglish) "Long Press Delay" else "အကြာကြီးနှိပ် ကြာချိန်",
                        valueLabel = "${settings.longPressDurationMs} ms",
                        value = settings.longPressDurationMs.toFloat().coerceIn(220f, 650f),
                        range = 220f..650f,
                        onValueChange = { onLongPressDurationChange(it.roundToInt()) },
                        showDivider = true
                    )
                    CompactSwitchRow(
                        title = if (strings.isEnglish) "Number Row" else "ဂဏန်းတန်း အပေါ်ဆုံးပြရန်",
                        subtitle = if (strings.isEnglish) "Always show digits 1–0 above letters" else "အက္ခရာအပေါ်တွင် ဂဏန်းတန်းကို အမြဲပြထားရန်",
                        checked = settings.numberRowEnabled,
                        onCheckedChange = onToggleNumberRow,
                        showDivider = true
                    )
                    CompactSwitchRow(
                        title = if (strings.isEnglish) "Key Popup Preview" else "ခလုတ်နှိပ် Popup ပြရန်",
                        subtitle = if (strings.isEnglish) "Show enlarged character popup on key press" else "ခလုတ်နှိပ်သည့်အခါ စာလုံးကြီး Popup ပြသရန်",
                        checked = settings.keyPopupEnabled,
                        onCheckedChange = onToggleKeyPopup,
                        showDivider = false
                    )
                }
            }
        }
        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactSectionHeader(
                    title = if (strings.isEnglish) "Accessibility & Performance" else "အသုံးပြုရလွယ်ကူမှုနှင့် စွမ်းဆောင်ရည်"
                )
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
                        text = if (strings.isEnglish) "Behavior & Accessibility Diagnostics" else "လုပ်ဆောင်ချက် အချက်အလက်",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• Backspace Repeat: Enabled (hold to delete by grapheme cluster)\n" +
                            "• System Font Scale: ${(fontScale * 100).roundToInt()}%\n" +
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
            containerColor = Color(0xFF162038),
            titleContentColor = Color(0xFFF8FAFF),
            textContentColor = Color(0xFFD5E2F5),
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
