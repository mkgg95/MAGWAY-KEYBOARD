package com.magway.keyboard.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.magway.keyboard.ui.LocalAppStrings
import com.magway.keyboard.ui.components.CompactSectionHeader
import com.magway.keyboard.ui.components.Destructive3DButton
import com.magway.keyboard.ui.components.Primary3DButton
import com.magway.keyboard.ui.components.ProductSurfaceCard
import com.magway.keyboard.ui.components.Secondary3DButton
import com.magway.keyboard.ui.components.StatusBadge
import com.magway.keyboard.ui.components.StatusTone

// Category 8: Privacy & Security
@Composable
fun PrivacyScreen(modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Text(
                    text = strings.titlePrivacy,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard {
                    StatusBadge(tone = StatusTone.SUCCESS, text = "Offline Typing • On-Demand Translate Only")
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (strings.isEnglish) "1. Keystrokes Stay Private & On-Device" else "၁။ စာရိုက်သမျှကို Server သို့ မပို့ပါ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (strings.isEnglish) {
                            "All typing, Unicode reordering, suggestions, and theme rendering run locally with zero telemetry or keystroke logging. INTERNET permission is only used when you explicitly tap Translate inside the Translate panel."
                        } else {
                            "စာရိုက်ခြင်း၊ Unicode စနစ်၊ စာလုံးအကြံပြုချက်နှင့် Theme များအားလုံး Offline အလုပ်လုပ်ပါသည်။ INTERNET ခွင့်ပြုချက်ကို Translate Panel ထဲတွင် \"ပြန်မည်\" ခလုတ်နှိပ်မှသာ အသုံးပြုပြီး သင့်စာရိုက်မှတ်တမ်းများကို ဘယ်တော့မှ စုဆောင်း/ပေးပို့ခြင်း မပြုလုပ်ပါ။"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard {
                    Text(
                        text = if (strings.isEnglish) "2. Optional Microphone Permission (Voice Typing)" else "၂။ Voice Typing နှင့် Microphone ခွင့်ပြုချက်",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (strings.isEnglish) {
                            "RECORD_AUDIO is only requested when you tap Voice Typing. Speech audio is handed directly to Android's system SpeechRecognizer service and is never stored as audio files on disk by MAGWAY KEYBOARD."
                        } else {
                            "RECORD_AUDIO ခွင့်ပြုချက်ကို Voice Typing ခလုတ်နှိပ်သည့်အခါမှသာ တောင်းခံပါသည်။ အသံကို Android စနစ်၏ SpeechRecognizer Service သို့သာ ပေးပို့ပြီး မကွေးကီးဘုတ်မှ အသံဖိုင်အဖြစ် သိမ်းဆည်းခြင်း လုံးဝမပြုလုပ်ပါ။"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard {
                    Text(
                        text = if (strings.isEnglish) "3. Password & Payment Field Protection" else "၃။ Password နှင့် ငွေပေးချေမှု အကွက်များ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (strings.isEnglish) {
                            "Suggestions, Auto-correction, Undo history, and Clipboard History automatically pause in password, PIN, payment, and incognito fields."
                        } else {
                            "Password, PIN, Credit Card နှင့် Incognito / IME_FLAG_NO_PERSONALIZED_LEARNING အကွက်များတွင် စာလုံးအကြံပြုချက် (Suggestions)၊ Undo မှတ်တမ်းနှင့် Clipboard History သိမ်းဆည်းမှုတို့ကို အလိုအလျောက် ပိတ်ထားပါသည်။"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard {
                    Text(
                        text = if (strings.isEnglish) "4. Local Storage & Backup Control" else "၄။ Local Storage နှင့် Backup ထိန်းချုပ်မှု",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (strings.isEnglish) {
                            "Custom themes, personal dictionary words, clipboard items, and preferences live strictly in your device's local Room & DataStore storage. You can export or reset them anytime."
                        } else {
                            "Theme များ၊ ကိုယ်ပိုင်အဘိဓာန်၊ Clipboard မှတ်တမ်းနှင့် ဆက်တင်များအားလုံးကို သင့်ဖုန်း၏ Local Storage (DataStore & Room Database) ထဲတွင်သာ သိမ်းဆည်းပါသည်။ Data & Backup မှ JSON File အဖြစ် ကိုယ်တိုင် Export / Import ပြုလုပ်နိုင်ပါသည်။"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// Category 9: Data & Backup (Local JSON Export / Import)
@Composable
fun DataBackupScreen(
    personalWordsCount: Int,
    customThemesCount: Int,
    clipboardCount: Int,
    onExportBackup: (Uri, (Result<Int>) -> Unit) -> Unit,
    onImportBackup: (Uri, (Result<Int>) -> Unit) -> Unit,
    onClearClipboard: () -> Unit,
    onClearRecentEmojis: () -> Unit,
    onResetAllSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var statusSuccess by remember { mutableStateOf(true) }
    var confirmResetAll by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            onExportBackup(uri) { res ->
                res.onSuccess { items ->
                    statusSuccess = true
                    statusMessage = "Backup JSON ဖိုင် သိမ်းဆည်းပြီးပါပြီ (Settings + $items items)"
                }.onFailure { err ->
                    statusSuccess = false
                    statusMessage = "Export မအောင်မြင်ပါ: ${err.message ?: "Unknown error"}"
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportBackup(uri) { res ->
                res.onSuccess { restored ->
                    statusSuccess = true
                    statusMessage = "Backup Restore ပြီးပါပြီ (Restored items: $restored)"
                }.onFailure { err ->
                    statusSuccess = false
                    statusMessage = "Backup ဖတ်၍မရပါ: ${err.message ?: "Invalid JSON"}"
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Text(
                    text = strings.titleBackup,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "100% Offline Local JSON Backup",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (statusMessage != null) {
            item {
                Column(modifier = Modifier.widthIn(max = 600.dp)) {
                    ProductSurfaceCard {
                        StatusBadge(
                            tone = if (statusSuccess) StatusTone.SUCCESS else StatusTone.WARNING,
                            text = if (statusSuccess) "အောင်မြင်သည်" else "သတိပြုရန်"
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = statusMessage!!, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactSectionHeader(title = "Local JSON Export / Import")
                ProductSurfaceCard {
                    Text(
                        text = "Personal Words: $personalWordsCount • Custom Themes: $customThemesCount • Settings",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Primary3DButton(
                        onClick = { exportLauncher.launch("magway-keyboard-backup.json") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Export Backup JSON")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Secondary3DButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Import Backup JSON")
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactSectionHeader(title = if (strings.isEnglish) "Clear & Reset" else "Data ရှင်းလင်းမှုနှင့် Reset")
                ProductSurfaceCard {
                    Secondary3DButton(
                        onClick = {
                            onClearClipboard()
                            statusSuccess = true
                            statusMessage = "Clipboard History အားလုံး ရှင်းလင်းပြီးပါပြီ"
                        },
                        enabled = clipboardCount > 0,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Clipboard History ရှင်းရန် ($clipboardCount)")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Secondary3DButton(
                        onClick = {
                            onClearRecentEmojis()
                            statusSuccess = true
                            statusMessage = "Recent Emoji မှတ်တမ်း ရှင်းလင်းပြီးပါပြီ"
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Recent Emoji မှတ်တမ်း ရှင်းရန်")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Destructive3DButton(
                        onClick = { confirmResetAll = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Settings အားလုံး Default ပြန်ထားရန်")
                    }
                }
            }
        }
    }

    if (confirmResetAll) {
        AlertDialog(
            onDismissRequest = { confirmResetAll = false },
            containerColor = androidx.compose.ui.graphics.Color(0xFF162038),
            titleContentColor = androidx.compose.ui.graphics.Color(0xFFF8FAFF),
            textContentColor = androidx.compose.ui.graphics.Color(0xFFD5E2F5),
            title = { Text("Settings အားလုံးကို Reset လုပ်မည်လား?") },
            text = { Text("ဘာသာစကားရွေးချယ်မှု၊ အရွယ်အစား၊ Theme ရွေးချယ်မှုနှင့် စာရိုက်ဆက်တင်အားလုံး မူလအတိုင်း ပြန်ဖြစ်သွားပါမည်။") },
            confirmButton = {
                Button(onClick = {
                    onResetAllSettings()
                    confirmResetAll = false
                    statusSuccess = true
                    statusMessage = "Settings အားလုံး Default သို့ ပြန်လည်သတ်မှတ်ပြီးပါပြီ"
                }) { Text("Reset လုပ်မည်") }
            },
            dismissButton = {
                TextButton(onClick = { confirmResetAll = false }) { Text("ပယ်ဖျက်") }
            }
        )
    }
}
