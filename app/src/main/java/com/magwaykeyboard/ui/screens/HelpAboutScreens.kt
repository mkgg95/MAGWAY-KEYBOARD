package com.magwaykeyboard.ui.screens

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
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
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.magwaykeyboard.BuildConfig
import com.magwaykeyboard.ui.components.CompactSectionHeader
import com.magwaykeyboard.ui.components.Primary3DButton
import com.magwaykeyboard.ui.components.ProductSurfaceCard
import com.magwaykeyboard.ui.components.Secondary3DButton

// Category 11: About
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
                ProductSurfaceCard {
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
                        text = "Myanmar Unicode Only (UTN #11) နှင့် Multi-Language Unicode (မြန်မာ၊ English၊ ไทย၊ Bahasa Melayu/Indonesia၊ 中文 (拼音)၊ 日本語 Romaji-Kana၊ 한국어 2-Set၊ हिन्दी၊ العربية RTL၊ မွန်၊ ရှမ်း) စနစ် (၁၂) မျိုး ပါဝင်သော Android Native InputMethodService ကီးဘုတ်ဖြစ်ပါသည်။",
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
                        text = "Open Source Font & Library Notices",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• Noto Sans Myanmar & Plus Jakarta Sans — SIL Open Font License (OFL 1.1)\n" +
                            "• Android Jetpack Compose, Room, DataStore, Navigation, Coil — Apache License 2.0",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// Category 12: Help & Troubleshooting
@Composable
fun HelpCenterScreen(
    onOpenLanguages: () -> Unit,
    onOpenDataBackup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Text(
                    text = "အကူအညီနှင့် ဖြေရှင်းနည်းများ",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "ကီးဘုတ်အသုံးပြုရာတွင် ကြုံတွေ့နိုင်သော ပြဿနာများကို တိုက်ရိုက်ဖြေရှင်းရန်",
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
                CompactSectionHeader(title = "၁။ ကီးဘုတ် Enable / Default ပြဿနာ")
                ProductSurfaceCard {
                    Text(
                        text = "စာရိုက်သည့်အခါ မကွေးကီးဘုတ် မပေါ်ပါက",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Android Input Method Settings ထဲတွင် မကွေးကီးဘုတ်ကို ဖွင့်ထားပြီး Default Keyboard အဖြစ် ရွေးချယ်ထားရန် လိုအပ်ပါသည်။",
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
                        Text("Android Keyboard Settings ဖွင့်ရန်")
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
                        Text("Input Method Picker ဖွင့်ရန်")
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactSectionHeader(title = "၂။ မြန်မာ Unicode နှင့် ဘာသာစကားများ")
                ProductSurfaceCard {
                    Text(
                        text = "သဝေထိုး (ေ)၊ အသတ် (်)၊ အောက်မြစ် (့) နှင့် Multi-Language",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "• မြန်မာ Unicode တွင် အသတ် (်) သည် အောက်မြစ် (့) ရှေ့တွင် ရှိရပါသည် (ဥပမာ - ကြည့်)။\n" +
                            "• Globe (🌐) ကို နှိပ်၍ Enable လုပ်ထားသော ဘာသာစကားများကြား ပြောင်းနိုင်ပါသည်။",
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
                        Text("ဘာသာစကား Settings ဖွင့်ရန်")
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactSectionHeader(title = "၃။ Clipboard နှင့် Backup")
                ProductSurfaceCard {
                    Text(
                        text = "Password အကွက်တွင် Clipboard မသိမ်းခြင်းနှင့် JSON Backup",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "• လုံခြုံရေးအတွက် Password/PIN/Card အကွက်များတွင် Clipboard နှင့် Suggestion များကို အလိုအလျောက် ပိတ်ထားပါသည်။\n" +
                            "• Backup JSON Import လုပ်ရာတွင် မကွေးကီးဘုတ် Export ထုတ်ထားသော `.json` ဖိုင်အစစ်ကိုသာ ရွေးချယ်ပါ။",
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
                        Text("Data & Backup ဖွင့်ရန်")
                    }
                }
            }
        }
    }
}
