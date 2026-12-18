package com.magwaykeyboard.ui.screens

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.magwaykeyboard.BuildConfig
import com.magwaykeyboard.R
import com.magwaykeyboard.ui.LocalAppStrings
import com.magwaykeyboard.ui.components.CompactSectionHeader
import com.magwaykeyboard.ui.components.Primary3DButton
import com.magwaykeyboard.ui.components.ProductSurfaceCard
import com.magwaykeyboard.ui.components.Secondary3DButton
import com.magwaykeyboard.ui.theme.BadgeGold

// Screen 10: About App
@Composable
fun AboutScreen(
    onOpenPrivacy: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var showRateDialog by remember { mutableStateOf(false) }
    var showContactDialog by remember { mutableStateOf(false) }
    var selectedStars by remember { mutableStateOf(5) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Logo + Version + Description (Screen 10)
        item {
            Column(
                modifier = Modifier.widthIn(max = 560.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .shadow(14.dp, RoundedCornerShape(24.dp), ambientColor = Color(0xFF1652F0).copy(alpha = 0.4f))
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF3385FF), Color(0xFF0F44D9))
                            )
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_magway_key_fg_1797509080716),
                        contentDescription = "MAGWAY KEYBOARD Logo",
                        modifier = Modifier
                            .size(78.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "MAGWAY KEYBOARD",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0B193C),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0B193C)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Smart • Fast • Beautiful",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF344C7E)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (strings.isEnglish) {
                        "A premium Myanmar keyboard with multiple languages and beautiful themes."
                    } else {
                        "မြန်မာ Unicode စံနှုန်းနှင့် ဘာသာစကား (၁၇) မျိုး၊ Theme ဒီဇိုင်းမျိုးစုံ ပါဝင်သော Android Native ကီးဘုတ်"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF476094),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Action Card: Rate Us (5 stars), Share App, Contact Us, Privacy Policy (Screen 10)
        item {
            Column(modifier = Modifier.widthIn(max = 560.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    AboutActionRow(
                        icon = Icons.Rounded.Star,
                        title = if (strings.isEnglish) "Rate Us" else "အဆင့်သတ်မှတ်ရန်",
                        onClick = { showRateDialog = true },
                        trailing = {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                repeat(5) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = BadgeGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                    )
                    AboutActionRow(
                        icon = Icons.Rounded.Share,
                        title = if (strings.isEnglish) "Share App" else "App မျှဝေရန်",
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Try MAGWAY KEYBOARD (မကွေးကီးဘုတ်) — Smart • Fast • Beautiful Myanmar Unicode Keyboard!"
                                )
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(shareIntent, "Share MAGWAY KEYBOARD"))
                            }
                        }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                    )
                    AboutActionRow(
                        icon = Icons.Rounded.Email,
                        title = if (strings.isEnglish) "Contact Us" else "ဆက်သွယ်ရန်",
                        onClick = { showContactDialog = true }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                    )
                    AboutActionRow(
                        icon = Icons.Rounded.Lock,
                        title = if (strings.isEnglish) "Privacy Policy" else "ကိုယ်ရေးလုံခြုံမှု မူဝါဒ",
                        onClick = onOpenPrivacy
                    )
                }
            }
        }

        // Open Source Font & Copyright Footer
        item {
            Column(
                modifier = Modifier.widthIn(max = 560.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "© 2025 MAGWAY KEYBOARD",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0B193C)
                )
                Text(
                    text = "Package: ${BuildConfig.APPLICATION_ID} • Offline UTN #11 Unicode\n" +
                        "Noto Sans Myanmar & Plus Jakarta Sans (OFL 1.1) • Jetpack Compose (Apache 2.0)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (showRateDialog) {
        AlertDialog(
            onDismissRequest = { showRateDialog = false },
            title = { Text("Rate MAGWAY KEYBOARD", fontWeight = FontWeight.Bold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "How are you enjoying typing with Magway Keyboard?",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..5).forEach { star ->
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clickable { selectedStars = star },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = "$star stars",
                                    tint = if (star <= selectedStars) BadgeGold else Color(0xFFCBD5E1),
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showRateDialog = false }) {
                    Text("Thank You!")
                }
            }
        )
    }

    if (showContactDialog) {
        AlertDialog(
            onDismissRequest = { showContactDialog = false },
            title = { Text("Contact Magway Keyboard", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Repository: github.com/mkgg95/MAGWAY-KEYBOARD\n" +
                        "App ID: ${BuildConfig.APPLICATION_ID}\n" +
                        "Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = { showContactDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun AboutActionRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = Color(0xFF0B193C),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF0B193C),
            modifier = Modifier.weight(1f)
        )
        if (trailing != null) {
            trailing()
        }
    }
}

// Category 12: Help & Troubleshooting
@Composable
fun HelpCenterScreen(
    onOpenLanguages: () -> Unit,
    onOpenVoiceSettings: () -> Unit,
    onOpenDataBackup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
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
                    text = if (strings.isEnglish) {
                        "Quick fixes for keyboard activation, Myanmar Unicode, Voice Typing, and backups."
                    } else {
                        "ကီးဘုတ်အသုံးပြုရာတွင် ကြုံတွေ့နိုင်သော ပြဿနာများကို တိုက်ရိုက်ဖြေရှင်းရန်"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactSectionHeader(title = if (strings.isEnglish) "1. Enable / Default Keyboard" else "၁။ ကီးဘုတ် Enable / Default ပြဿနာ")
                ProductSurfaceCard {
                    Text(
                        text = if (strings.isEnglish) "Keyboard doesn't appear when tapping text fields" else "စာရိုက်သည့်အခါ မကွေးကီးဘုတ် မပေါ်ပါက",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (strings.isEnglish) {
                            "Enable MAGWAY KEYBOARD in Android Input Method Settings, then select it as your active input method."
                        } else {
                            "Android Input Method Settings ထဲတွင် မကွေးကီးဘုတ်ကို ဖွင့်ထားပြီး Default Keyboard အဖြစ် ရွေးချယ်ထားရန် လိုအပ်ပါသည်။"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Primary3DButton(
                        onClick = {
                            val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            runCatching { context.startActivity(intent) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open Android Keyboard Settings")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Secondary3DButton(
                        onClick = {
                            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                            imm?.showInputMethodPicker()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.TouchApp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open Input Method Picker")
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactSectionHeader(title = if (strings.isEnglish) "2. Myanmar Unicode & Spacebar Swipe" else "၂။ မြန်မာ Unicode နှင့် ဘာသာစကား (၁၇) မျိုး")
                ProductSurfaceCard {
                    Text(
                        text = if (strings.isEnglish) "Unicode ordering & quick language switching" else "သဝေထိုး (ေ)၊ အသတ် (်)၊ Spacebar Swipe နှင့် Multi-Language",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (strings.isEnglish) {
                            "• Virama/Asat (်) precedes Lower Dot (့) automatically per UTN #11.\n" +
                                "• Swipe left/right on the Spacebar or tap Globe (🌐) to switch between your enabled languages."
                        } else {
                            "• မြန်မာ Unicode တွင် အသတ် (်) သည် အောက်မြစ် (့) ရှေ့တွင် ရှိရပါသည် (ဥပမာ - ကြည့်)။\n" +
                                "• Spacebar ကို ဘယ်/ညာ ပွတ်ဆွဲ၍ သို့မဟုတ် Globe (🌐) ကို နှိပ်၍ Enable လုပ်ထားသော ဘာသာစကား (၁၇) မျိုးကြား ပြောင်းနိုင်ပါသည်။"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Secondary3DButton(
                        onClick = onOpenLanguages,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (strings.isEnglish) "Open Language Settings" else "ဘာသာစကား Settings ဖွင့်ရန်")
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactSectionHeader(title = if (strings.isEnglish) "3. Myanmar Voice Typing" else "၃။ Myanmar Voice Typing ဖြေရှင်းနည်း")
                ProductSurfaceCard {
                    Text(
                        text = if (strings.isEnglish) "Mic permission or speech engine errors" else "မိုက်ခရိုဖုန်း ခွင့်ပြုချက်နှင့် အင်တာနက် အခြေအနေ",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (strings.isEnglish) {
                            "• Grant RECORD_AUDIO permission when prompted.\n" +
                                "• Voice typing relies on your Android device's Speech Recognition Service."
                        } else {
                            "• အသံဖြင့် စာရိုက်ရန် RECORD_AUDIO ခွင့်ပြုချက် ပေးထားရန် လိုအပ်ပါသည်။\n" +
                                "• Android Speech Recognition Service ကို အသုံးပြုပါသည်။"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Secondary3DButton(
                        onClick = onOpenVoiceSettings,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (strings.isEnglish) "Open Voice Typing Settings" else "Voice Typing Settings ဖွင့်ရန်")
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactSectionHeader(title = if (strings.isEnglish) "4. Clipboard & Backup" else "၄။ Clipboard နှင့် Backup")
                ProductSurfaceCard {
                    Text(
                        text = if (strings.isEnglish) "Password protection & JSON Backup" else "Password အကွက်တွင် Clipboard မသိမ်းခြင်းနှင့် JSON Backup",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (strings.isEnglish) {
                            "• Clipboard history and suggestions pause automatically inside password/PIN/payment fields.\n" +
                                "• Only import `.json` backups exported from MAGWAY KEYBOARD."
                        } else {
                            "• လုံခြုံရေးအတွက် Password/PIN/Card အကွက်များတွင် Clipboard နှင့် Suggestion များကို အလိုအလျောက် ပိတ်ထားပါသည်။\n" +
                                "• Backup JSON Import လုပ်ရာတွင် မကွေးကီးဘုတ် Export ထုတ်ထားသော `.json` ဖိုင်အစစ်ကိုသာ ရွေးချယ်ပါ။"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Secondary3DButton(
                        onClick = onOpenDataBackup,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open Data & Backup")
                    }
                }
            }
        }
    }
}
