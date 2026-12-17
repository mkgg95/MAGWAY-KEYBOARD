package com.magwaykeyboard.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.magwaykeyboard.data.ClipboardEntryEntity
import com.magwaykeyboard.data.PersonalWordEntity
import com.magwaykeyboard.keyboard.EmojiData
import com.magwaykeyboard.settings.KeyboardSettings
import com.magwaykeyboard.ui.components.CompactSectionHeader
import com.magwaykeyboard.ui.components.CompactSliderRow
import com.magwaykeyboard.ui.components.CompactSwitchRow
import com.magwaykeyboard.ui.components.Destructive3DButton
import com.magwaykeyboard.ui.components.Primary3DButton
import com.magwaykeyboard.ui.components.ProductSurfaceCard
import com.magwaykeyboard.ui.components.Secondary3DButton
import kotlin.math.roundToInt

// Category 2: Typing Settings
@Composable
fun TypingSettingsScreen(
    settings: KeyboardSettings,
    onToggleNumberRow: (Boolean) -> Unit,
    onToggleKeyPopup: (Boolean) -> Unit,
    onToggleSecondaryLabels: (Boolean) -> Unit,
    onLongPressDurationChange: (Int) -> Unit,
    onToggleAutoCapitalization: (Boolean) -> Unit,
    onToggleDoubleSpacePeriod: (Boolean) -> Unit,
    onResetTyping: () -> Unit,
    modifier: Modifier = Modifier
) {
    var confirmReset by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Text(
                    text = "စာရိုက်ပုံစံ (Typing Settings)",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactSectionHeader(title = "ခလုတ်နှင့် မြင်ကွင်း")
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    CompactSwitchRow(
                        title = "အပေါ်ဆုံး ဂဏန်းတန်း (Number Row)",
                        subtitle = "စာရိုက်ကီးဘုတ် အပေါ်တွင် 1–0 / ၁–၀ ဂဏန်းတန်း ထည့်သွင်းရန်",
                        checked = settings.numberRowEnabled,
                        onCheckedChange = onToggleNumberRow,
                        showDivider = true
                    )
                    CompactSwitchRow(
                        title = "Key Press Popup ပြသရန်",
                        subtitle = "ခလုတ်နှိပ်သည့်အခါ အပေါ်တွင် စာလုံးကြီး ပေါ်စေရန်",
                        checked = settings.keyPopupEnabled,
                        onCheckedChange = onToggleKeyPopup,
                        showDivider = true
                    )
                    CompactSwitchRow(
                        title = "ခလုတ်အပေါ် အရံစာလုံးများ (Secondary Hints)",
                        subtitle = "Long-press လုပ်နိုင်သော အရံစာလုံးများကို ခလုတ်ထောင့်တွင် ပြရန်",
                        checked = settings.secondaryLabelsEnabled,
                        onCheckedChange = onToggleSecondaryLabels,
                        showDivider = true
                    )
                    CompactSliderRow(
                        title = "Long-Press ကြာချိန်",
                        subtitle = "အရံစာလုံး Popup ပွင့်ရန် ဖိထားရမည့်အချိန်",
                        valueLabel = "${settings.longPressDurationMs} ms",
                        value = settings.longPressDurationMs.toFloat(),
                        range = 220f..650f,
                        onValueChange = { onLongPressDurationChange(it.roundToInt()) },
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
                CompactSectionHeader(title = "Smart Punctuation")
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    CompactSwitchRow(
                        title = "Auto-Capitalization (English / Latin)",
                        subtitle = "စာကြောင်းအစတွင် စာလုံးအကြီး အလိုအလျောက် ပြောင်းရန်",
                        checked = settings.autoCapitalizationEnabled,
                        onCheckedChange = onToggleAutoCapitalization,
                        showDivider = true
                    )
                    CompactSwitchRow(
                        title = "Double-Space Period (\". \")",
                        subtitle = "Space ၂ ချက်နှိပ်ပါက အစက်နှင့် Space ထည့်ပေးရန်",
                        checked = settings.doubleSpacePeriodEnabled,
                        onCheckedChange = onToggleDoubleSpacePeriod,
                        showDivider = false
                    )
                }
            }
        }
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Secondary3DButton(
                    onClick = { confirmReset = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Typing Settings ကို Default ပြန်ထားရန်")
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Typing Settings ပြန်လည်သတ်မှတ်မည်လား?") },
            text = { Text("စာရိုက်ပုံစံနှင့် Suggestion ဆက်တင်များကို မူလအတိုင်း ပြန်ထားပါမည်။") },
            confirmButton = {
                Button(onClick = {
                    onResetTyping()
                    confirmReset = false
                }) { Text("ပြန်ထားမည်") }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("ပယ်ဖျက်") }
            }
        )
    }
}

// Category 3: Suggestions & Predictions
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
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Text(
                    text = "စာလုံးအကြံပြုချက် (Suggestions)",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    CompactSwitchRow(
                        title = "မြန်မာစာလုံး အကြံပြုချက် (Word Predictions)",
                        subtitle = "Offline အဘိဓာန်မှ စာလုံးအကြံပြုချက်များ ပြသရန်",
                        checked = settings.suggestionsEnabled,
                        onCheckedChange = onToggleSuggestions,
                        showDivider = true
                    )
                    CompactSwitchRow(
                        title = "အလိုအလျောက် စာပြင်စနစ် (Auto-correction)",
                        subtitle = "Space နှိပ်သည့်အခါ Unicode စာလုံးပေါင်းစပ်မှု စစ်ဆေးပြင်ဆင်ရန်",
                        checked = settings.autoCorrectEnabled,
                        onCheckedChange = onToggleAutoCorrect,
                        showDivider = true
                    )
                    CompactSwitchRow(
                        title = "Emoji Suggestions",
                        subtitle = "စာလုံးနှင့် ကိုက်ညီသော Emoji များ Suggestion Bar တွင် ပြရန်",
                        checked = settings.emojiSuggestionsEnabled,
                        onCheckedChange = onToggleEmojiSuggestions,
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
                    Text("ကိုယ်ပိုင်အဘိဓာန် ($personalWordsCount words) ဖွင့်ရန်")
                }
            }
        }
    }
}

// Category 4: Appearance & Size
@Composable
fun AppearanceSettingsScreen(
    settings: KeyboardSettings,
    onHeightChange: (Float) -> Unit,
    onKeySizeChange: (Float) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onCornerRadiusChange: (Float) -> Unit,
    onKeySpacingChange: (Float) -> Unit,
    onSecondaryLabelSizeChange: (Float) -> Unit,
    onResetAppearance: () -> Unit,
    modifier: Modifier = Modifier
) {
    var confirmReset by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Text(
                    text = "ကီးဘုတ် အရွယ်အစားနှင့် ပုံစံ",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    CompactSliderRow(
                        title = "ကီးဘုတ် အမြင့် (Keyboard Height)",
                        valueLabel = "${settings.keyboardHeightDp.roundToInt()} dp",
                        value = settings.keyboardHeightDp,
                        range = 215f..325f,
                        onValueChange = onHeightChange,
                        showDivider = true
                    )
                    CompactSliderRow(
                        title = "ခလုတ် အရွယ်အစား (Key Scale)",
                        valueLabel = "${(settings.keySizeScale * 100).roundToInt()}%",
                        value = settings.keySizeScale,
                        range = 0.85f..1.15f,
                        onValueChange = onKeySizeChange,
                        showDivider = true
                    )
                    CompactSliderRow(
                        title = "စာလုံး အရွယ် (Font Size)",
                        valueLabel = "${settings.fontSizeSp.roundToInt()} sp",
                        value = settings.fontSizeSp,
                        range = 15f..24f,
                        onValueChange = onFontSizeChange,
                        showDivider = true
                    )
                    CompactSliderRow(
                        title = "ထောင့်ကွေး (Key Corner Radius)",
                        valueLabel = "${settings.keyCornerRadiusDp.roundToInt()} dp",
                        value = settings.keyCornerRadiusDp,
                        range = 4f..20f,
                        onValueChange = onCornerRadiusChange,
                        showDivider = true
                    )
                    CompactSliderRow(
                        title = "ခလုတ်ကြား အကွာအဝေး (Key Spacing)",
                        valueLabel = "${(settings.keySpacingDp * 10).roundToInt() / 10f} dp",
                        value = settings.keySpacingDp,
                        range = 2f..8f,
                        onValueChange = onKeySpacingChange,
                        showDivider = true
                    )
                    CompactSliderRow(
                        title = "အရံစာလုံး အရွယ် (Secondary Label)",
                        valueLabel = "${settings.secondaryLabelSizeSp.roundToInt()} sp",
                        value = settings.secondaryLabelSizeSp,
                        range = 8f..13f,
                        onValueChange = onSecondaryLabelSizeChange,
                        showDivider = false
                    )
                }
            }
        }
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Secondary3DButton(
                    onClick = { confirmReset = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("အရွယ်အစား ဆက်တင်များကို Default ပြန်ထားရန်")
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("အရွယ်အစား ဆက်တင်များ ပြန်ထားမည်လား?") },
            text = { Text("Height, Key Size, Font Size, Corner Radius နှင့် Spacing တို့ကို မူလတန်ဖိုးသို့ ပြန်ပြောင်းပါမည်။") },
            confirmButton = {
                Button(onClick = {
                    onResetAppearance()
                    confirmReset = false
                }) { Text("ပြန်ထားမည်") }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("ပယ်ဖျက်") }
            }
        )
    }
}

// Category 5: Sound & Vibration
@Composable
fun SoundVibrationSettingsScreen(
    settings: KeyboardSettings,
    onToggleSound: (Boolean) -> Unit,
    onSoundVolumeChange: (Float) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onVibrationIntensityChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Text(
                    text = "အသံနှင့် တုန်ခါမှု (Sound & Vibration)",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    CompactSwitchRow(
                        title = "ခလုတ်နှိပ်သံ (Key Press Sound)",
                        subtitle = "စာရိုက်သည့်အခါ ခလုတ်သံထွက်ရန်",
                        checked = settings.soundEnabled,
                        onCheckedChange = onToggleSound,
                        showDivider = true
                    )
                    if (settings.soundEnabled) {
                        CompactSliderRow(
                            title = "အသံအတိုးအကျယ် (Sound Volume)",
                            valueLabel = "${(settings.soundVolume * 100).roundToInt()}%",
                            value = settings.soundVolume,
                            range = 0.1f..1.0f,
                            onValueChange = onSoundVolumeChange,
                            showDivider = true
                        )
                    }
                    CompactSwitchRow(
                        title = "တုန်ခါမှု (Haptic Vibration)",
                        subtitle = "ခလုတ်နှိပ်တိုင်း ညင်သာစွာ တုန်ခါရန်",
                        checked = settings.vibrationEnabled,
                        onCheckedChange = onToggleVibration,
                        showDivider = settings.vibrationEnabled
                    )
                    if (settings.vibrationEnabled) {
                        CompactSliderRow(
                            title = "တုန်ခါမှု ပြင်းအား (Intensity)",
                            valueLabel = "${settings.vibrationIntensity}%",
                            value = settings.vibrationIntensity.toFloat(),
                            range = 10f..100f,
                            onValueChange = { onVibrationIntensityChange(it.roundToInt()) },
                            showDivider = false
                        )
                    }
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
    var confirmClearAll by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Text(
                    text = "Clipboard စီမံခန့်ခွဲမှု",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    CompactSwitchRow(
                        title = "Clipboard History မှတ်တမ်း",
                        subtitle = "Password နှင့် ငွေပေးချေမှု အကွက်များတွင် ဘယ်တော့မှ မသိမ်းပါ",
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
                    Text("Unpinned ရှင်းရန်")
                }
                Destructive3DButton(
                    onClick = { confirmClearAll = true },
                    enabled = entries.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("အားလုံးဖျက်ရန်")
                }
            }
        }
        if (entries.isEmpty()) {
            item {
                Column(modifier = Modifier.widthIn(max = 600.dp)) {
                    ProductSurfaceCard {
                        Text(
                            text = "သိမ်းဆည်းထားသော Clipboard မရှိသေးပါ",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ကီးဘုတ်ပေါ်မှ Clipboard ခလုတ်ကို ဖွင့်သုံးသည့်အခါ Copy ကူးထားသော စာသားများကို ဤနေရာတွင် Pin/Delete လုပ်နိုင်ပါသည်။",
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
            title = { Text("Clipboard History အားလုံးဖျက်မည်လား?") },
            text = { Text("Pin လုပ်ထားသည့် စာသားများအပါအဝင် Clipboard မှတ်တမ်းအားလုံးကို ဖျက်ပါမည်။") },
            confirmButton = {
                Button(onClick = {
                    onClearAll()
                    confirmClearAll = false
                }) { Text("ဖျက်မည်") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearAll = false }) { Text("ပယ်ဖျက်") }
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
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Text(
                    text = "Emoji နှင့် သင်္ကေတများ",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    CompactSwitchRow(
                        title = "မြန်မာဂဏန်း Default (၁၂၃)",
                        subtitle = "Symbols မျက်နှာပြင် ဖွင့်တိုင်း ၁၂၃ ဂဏန်းများကို မူလပြသရန်",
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
                        text = "Emoji Skin Tone (လက်ဟန် Emoji အရောင်)",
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
                    Text("Recent Emoji မှတ်တမ်း ရှင်းလင်းရန် (${settings.recentEmojis.size})")
                }
            }
        }
    }
}

// Category 10: Accessibility
@Composable
fun AccessibilitySettingsScreen(
    settings: KeyboardSettings,
    onToggleHighContrast: (Boolean) -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val fontScale = LocalDensity.current.fontScale

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Text(
                    text = "သုံးစွဲရလွယ်ကူမှု (Accessibility)",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    CompactSwitchRow(
                        title = "High Contrast Key Borders",
                        subtitle = "ကီးဘုတ် ခလုတ်ဘောင်များကို ပိုမိုထင်ရှားပြတ်သားစွာ ပြသရန်",
                        checked = settings.highContrastMode,
                        onCheckedChange = onToggleHighContrast,
                        showDivider = true
                    )
                    CompactSwitchRow(
                        title = "Reduced Motion",
                        subtitle = "ခလုတ်နှိပ် Animation နှင့် Scale လှုပ်ရှားမှုများကို လျှော့ချရန်",
                        checked = settings.reducedMotion,
                        onCheckedChange = onToggleReducedMotion,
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
                            "• Minimum Interactive Target: 48dp enforced on primary app controls\n" +
                            "• Keyboard TalkBack Labels: Key labels & special action descriptions enabled",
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ကိုယ်ပိုင်အဘိဓာန်",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Offline ဖြင့် သိမ်းဆည်းထားသော စကားလုံးများ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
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
                        Text("ထည့်မည်")
                    }
                }
            }
        }

        if (words.isEmpty()) {
            item {
                Column(modifier = Modifier.widthIn(max = 600.dp)) {
                    ProductSurfaceCard {
                        Text(
                            text = "ကိုယ်ပိုင်စကားလုံး မထည့်သွင်းရသေးပါ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "အမည်များ၊ လိပ်စာများ သို့မဟုတ် အမြဲသုံးသော မြန်မာစကားလုံးများကို ထည့်သွင်းထားပါက Suggestion Bar တွင် အလိုအလျောက် ပေါ်လာပါမည်။",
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
            title = { Text(if (isEditing) "စကားလုံးပြင်ဆင်ရန်" else "စကားလုံးအသစ်ထည့်ရန်") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = inputWord,
                        onValueChange = { inputWord = it },
                        label = { Text("စကားလုံး (Myanmar / English)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = inputShortcut,
                        onValueChange = { inputShortcut = it },
                        label = { Text("အတိုကောက် (Optional Shortcut)") },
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
                }) {
                    Text("သိမ်းမည်")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAddDialog = false
                    editingWord = null
                }) { Text("ပယ်ဖျက်") }
            }
        )
    }
}
