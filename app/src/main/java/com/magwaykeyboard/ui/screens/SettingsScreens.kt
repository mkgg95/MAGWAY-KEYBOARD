package com.magwaykeyboard.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.magway.keyboard.BuildConfig
import com.magway.keyboard.data.PersonalWordEntity
import com.magway.keyboard.keyboard.KeyboardLanguage
import com.magway.keyboard.settings.KeyboardSettings
import com.magway.keyboard.theme.KeyboardTheme
import com.magway.keyboard.ui.components.GlassCard
import com.magway.keyboard.ui.components.MiniKeyboardPreview
import com.magway.keyboard.ui.components.Primary3DButton
import com.magway.keyboard.ui.components.Secondary3DButton
import com.magway.keyboard.ui.components.SettingsNavRow
import kotlin.math.roundToInt

@Composable
fun SettingsHubScreen(
    onOpenActivation: () -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenPersonalDictionary: () -> Unit,
    onOpenSoundVibration: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenAbout: () -> Unit,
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
                    text = "ဆက်တင်များ",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "မကွေးကီးဘုတ် စိတ်ကြိုက်ပြင်ဆင်မှု",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SettingsNavRow(
                    icon = Icons.Rounded.Settings,
                    title = "ကီးဘုတ် ဖွင့်လှစ်မှု လမ်းညွှန်",
                    subtitle = "Android Input Method Enable နှင့် Default ရွေးချယ်မှု",
                    onClick = onOpenActivation
                )
                SettingsNavRow(
                    icon = Icons.Rounded.Language,
                    title = "ဘာသာစကားများနှင့် Unicode စနစ်",
                    subtitle = "Multi-Language Unicode, Suggestion, Auto-correct နှင့် Clipboard",
                    onClick = onOpenLanguage
                )
                SettingsNavRow(
                    icon = Icons.Rounded.Book,
                    title = "ကိုယ်ပိုင်အဘိဓာန် (Personal Dictionary)",
                    subtitle = "မိမိအမြဲသုံးသော စကားလုံးများ ထည့်သွင်း/ပြင်ဆင်/ဖျက်ရန်",
                    onClick = onOpenPersonalDictionary
                )
                SettingsNavRow(
                    icon = Icons.Rounded.VolumeUp,
                    title = "အသံ၊ တုန်ခါမှုနှင့် အရွယ်အစား",
                    subtitle = "Key Sound, Vibration Intensity, Keyboard Height & Key Size",
                    onClick = onOpenSoundVibration
                )
                SettingsNavRow(
                    icon = Icons.Rounded.Palette,
                    title = "Theme များ",
                    subtitle = "Built-in Theme (၉) မျိုးနှင့် Custom Theme Editor",
                    accentColor = MaterialTheme.colorScheme.secondary,
                    onClick = onOpenThemes
                )
                SettingsNavRow(
                    icon = Icons.Rounded.Lock,
                    title = "ကိုယ်ရေးလုံခြုံမှု (Privacy)",
                    subtitle = "100% Offline သိမ်းဆည်းမှုနှင့် လုံခြုံရေးမူဝါဒ",
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    onClick = onOpenPrivacy
                )
                SettingsNavRow(
                    icon = Icons.Rounded.Info,
                    title = "မကွေးကီးဘုတ် အကြောင်း (About)",
                    subtitle = "Version ${BuildConfig.VERSION_NAME} • Package ${BuildConfig.APPLICATION_ID}",
                    onClick = onOpenAbout
                )
            }
        }
    }
}

@Composable
fun LanguageSettingsScreen(
    settings: KeyboardSettings,
    activeTheme: KeyboardTheme,
    onToggleLanguage: (String, Boolean) -> Unit,
    onSelectActiveLanguage: (String) -> Unit,
    onToggleJapaneseKatakana: (Boolean) -> Unit,
    onToggleSuggestions: (Boolean) -> Unit,
    onToggleAutoCorrect: (Boolean) -> Unit,
    onToggleClipboard: (Boolean) -> Unit,
    onClearClipboard: () -> Unit,
    onOpenPersonalDictionary: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeLang = KeyboardLanguage.fromCode(settings.activeLanguage)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Text(
                    text = "ဘာသာစကားများနှင့် Unicode စနစ်",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Strict Unicode-only notice & Live Preview
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Myanmar Unicode Only (UTN #11)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "မကွေးကီးဘုတ်သည် 100% Unicode စံနှုန်းတစ်ခုတည်းကိုသာ အသုံးပြုပါသည်။ Paste စာသားများကို မူလအတိုင်း ထားရှိပြီး သဝေထိုး(ေ) နှင့် စာလုံးဆင့်များကို မှန်ကန်စွာ စီစဉ်ပေးပါသည်။",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "လက်ရှိ Layout Preview — ${activeLang.nativeName}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    MiniKeyboardPreview(
                        theme = activeTheme,
                        mode = activeLang.mode
                    )
                }
            }
        }

        // Multi-language list
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "ကီးဘုတ် ဘာသာစကားများ (${settings.enabledLanguages.size} Active)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "ကီးဘုတ်ပေါ်မှ Globe (🌐) ခလုတ်ကို နှိပ်၍ ဘာသာစကားပြောင်းနိုင်ပြီး ဖိထားပါက Language Picker ပွင့်ပါမည်။",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    KeyboardLanguage.entries.forEachIndexed { idx, lang ->
                        val isEnabled = settings.enabledLanguages.contains(lang.code)
                        val isActive = settings.activeLanguage == lang.code
                        val isPrimary = lang == KeyboardLanguage.MYANMAR

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .then(
                                    if (isEnabled) {
                                        Modifier.clickable { onSelectActiveLanguage(lang.code) }
                                    } else {
                                        Modifier
                                    }
                                )
                                .background(
                                    if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                    else Color.Transparent
                                )
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = if (isActive) "Active language" else null,
                                tint = if (isActive) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = lang.nativeName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                                    )
                                    if (isActive) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                                                .border(
                                                    1.dp,
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                                    CircleShape
                                                )
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "Active",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = lang.scriptLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = isEnabled,
                                enabled = !isPrimary,
                                onCheckedChange = { checked -> onToggleLanguage(lang.code, checked) },
                                modifier = Modifier.testTag("lang_switch_${lang.code}")
                            )
                        }
                        if (idx < KeyboardLanguage.entries.lastIndex) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SettingSwitchRow(
                        title = "Japanese Katakana Mode (カタカナ)",
                        subtitle = "Romaji ရိုက်နှိပ်သည့်အခါ Hiragana အစား Katakana ပြောင်းရန်",
                        checked = settings.japaneseKatakana,
                        onCheckedChange = onToggleJapaneseKatakana
                    )
                }
            }
        }

        // Honest Future Release Notice for Dictionary-Heavy IMEs
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Future Dictionary Release",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Chinese (Simplified / Traditional Pinyin) နှင့် Full Japanese Kanji Conversion တို့သည် Offline Dictionary Database အကြီးစားများ လိုအပ်သောကြောင့် ယခု Offline Release တွင် မထည့်သွင်းသေးဘဲ Future Release အတွက် စီစဉ်ထားပါသည်။",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Typing & Clipboard Settings
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                GlassCard {
                    SettingSwitchRow(
                        title = "မြန်မာစာလုံး အကြံပြုချက် (Suggestions)",
                        subtitle = "Offline အဘိဓာန်မှ စာလုံးအကြံပြုချက်များ ပြသရန်",
                        checked = settings.suggestionsEnabled,
                        onCheckedChange = onToggleSuggestions
                    )
                    SettingSwitchRow(
                        title = "အလိုအလျောက် စာပြင်စနစ် (Auto-correction)",
                        subtitle = "Password အကွက်များတွင် အလိုအလျောက် ပိတ်ထားပါမည်",
                        checked = settings.autoCorrectEnabled,
                        onCheckedChange = onToggleAutoCorrect
                    )
                    SettingSwitchRow(
                        title = "Clipboard History မှတ်တမ်း",
                        subtitle = "Password/Payment အကွက်များတွင် ဘယ်တော့မှ မသိမ်းပါ",
                        checked = settings.clipboardHistoryEnabled,
                        onCheckedChange = onToggleClipboard
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Secondary3DButton(
                        onClick = onClearClipboard,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Clipboard History အားလုံးဖျက်ရန်")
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
                    Icon(Icons.Rounded.Book, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ကိုယ်ပိုင်အဘိဓာန် (Personal Dictionary) ဖွင့်ရန်")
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
                            style = MaterialTheme.typography.bodyMedium,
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
                        height = 48.dp,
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
                    GlassCard {
                        Text(
                            text = "ကိုယ်ပိုင်စကားလုံး မထည့်သွင်းရသေးပါ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "အမည်များ၊ လိပ်စာများ သို့မဟုတ် အမြဲသုံးသော မြန်မာစကားလုံးများကို ထည့်သွင်းထားပါက Suggestion Bar တွင် အလိုအလျောက် ပေါ်လာပါမည်။",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(words, key = { it.id }) { item ->
                Column(modifier = Modifier.widthIn(max = 600.dp)) {
                    GlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = item.word, style = MaterialTheme.typography.titleMedium)
                                if (item.shortcut.isNotEmpty()) {
                                    Text(
                                        text = "Shortcut: ${item.shortcut}",
                                        style = MaterialTheme.typography.bodyMedium,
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

@Composable
fun SoundVibrationSettingsScreen(
    settings: KeyboardSettings,
    onToggleSound: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onVibrationIntensityChange: (Int) -> Unit,
    onHeightChange: (Float) -> Unit,
    onKeySizeChange: (Float) -> Unit,
    onFontSizeChange: (Float) -> Unit,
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
                    text = "အသံ၊ တုန်ခါမှုနှင့် အရွယ်အစား",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                GlassCard {
                    SettingSwitchRow(
                        title = "ခလုတ်နှိပ်သံ (Key Press Sound)",
                        subtitle = "စာရိုက်သည့်အခါ အသံထွက်ရန်",
                        checked = settings.soundEnabled,
                        onCheckedChange = onToggleSound
                    )
                    SettingSwitchRow(
                        title = "တုန်ခါမှု (Haptic Vibration)",
                        subtitle = "ခလုတ်နှိပ်တိုင်း ညင်သာစွာ တုန်ခါရန်",
                        checked = settings.vibrationEnabled,
                        onCheckedChange = onToggleVibration
                    )
                    if (settings.vibrationEnabled) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("တုန်ခါမှု ပြင်းအား (Intensity)", style = MaterialTheme.typography.bodyMedium)
                            Text("${settings.vibrationIntensity}%", color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = settings.vibrationIntensity.toFloat(),
                            onValueChange = { onVibrationIntensityChange(it.roundToInt()) },
                            valueRange = 10f..100f
                        )
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                GlassCard {
                    Text("ကီးဘုတ် အရွယ်အစား", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("ကီးဘုတ် အမြင့် (Height)")
                        Text("${settings.keyboardHeightDp.roundToInt()}dp", color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = settings.keyboardHeightDp,
                        onValueChange = onHeightChange,
                        valueRange = 215f..320f
                    )

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("ခလုတ် အရွယ် (Key Size)")
                        Text("${(settings.keySizeScale * 100).roundToInt()}%", color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = settings.keySizeScale,
                        onValueChange = onKeySizeChange,
                        valueRange = 0.85f..1.15f
                    )

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("စာလုံး အရွယ် (Font Size)")
                        Text("${settings.fontSizeSp.roundToInt()}sp", color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = settings.fontSizeSp,
                        onValueChange = onFontSizeChange,
                        valueRange = 15f..24f
                    )
                }
            }
        }
    }
}

@Composable
fun PrivacyScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Text(
                    text = "ကိုယ်ရေးလုံခြုံမှု (Privacy)",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                GlassCard {
                    Text(
                        text = "၁။ စာသားများကို Server သို့ မပို့ပါ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "မကွေးကီးဘုတ်သည် 100% Offline အလုပ်လုပ်ပါသည်။ AndroidManifest တွင် INTERNET Permission ထည့်သွင်းထားခြင်းမရှိပါ။ သင်ရိုက်နှိပ်သည့် စာသားများကို မည်သည့် Server သို့မှ ပေးပို့ခြင်း၊ Logcat တွင် မှတ်တမ်းတင်ခြင်း မပြုလုပ်ပါ။",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                GlassCard {
                    Text(
                        text = "၂။ Password နှင့် ငွေပေးချေမှု အကွက်များ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Password, PIN, Credit Card နှင့် Sensitive Input အကွက်များတွင် စာလုံးအကြံပြုချက် (Suggestions)၊ Auto-correction နှင့် Clipboard History သိမ်းဆည်းမှုတို့ကို အလိုအလျောက် ပိတ်ထားပါသည်။",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                GlassCard {
                    Text(
                        text = "၃။ Local Storage နှင့် Uninstall အချက်အလက်",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Theme များ၊ ကိုယ်ပိုင်အဘိဓာန်၊ Clipboard မှတ်တမ်းနှင့် ဆက်တင်များအားလုံးကို သင့်ဖုန်း၏ Local Storage (DataStore & Room Database) ထဲတွင်သာ သိမ်းဆည်းပါသည်။ Cloud Backup မရှိသောကြောင့် App ကို Uninstall ပြုလုပ်ပါက Local Data များ ပျက်သွားမည်ဖြစ်ပါသည်။",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun AboutScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                GlassCard {
                    Text(
                        text = "မကွေးကီးဘုတ် (MAGWAY KEYBOARD)",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Version Name: ${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Version Code: ${BuildConfig.VERSION_CODE}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Package Name: ${BuildConfig.APPLICATION_ID}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Myanmar Unicode Only (UTN #11) နှင့် Multi-Language Unicode (မြန်မာ၊ English၊ ไทย၊ Bahasa Melayu/Indonesia၊ 한국어 2-Set၊ 日本語 Romaji-Kana၊ हिन्दी၊ العربية RTL၊ မွန်၊ ရှမ်း) စနစ်များပါဝင်သော Android Native InputMethodService ကီးဘုတ်ဖြစ်ပါသည်။",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                GlassCard {
                    Text(
                        text = "Open Source Font & Library Notices",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• Noto Sans Myanmar & Plus Jakarta Sans — SIL Open Font License (OFL 1.1)\n" +
                            "• Android Jetpack Compose, Room, DataStore, Navigation, Coil — Apache License 2.0",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
