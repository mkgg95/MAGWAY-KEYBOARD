package com.magwaykeyboard.ui.screens

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.magwaykeyboard.R
import com.magwaykeyboard.ui.ImeStatus
import com.magwaykeyboard.ui.components.GlassCard
import com.magwaykeyboard.ui.components.Primary3DButton
import com.magwaykeyboard.ui.components.Secondary3DButton
import com.magwaykeyboard.ui.components.SettingsNavRow
import com.magwaykeyboard.ui.components.StatusPill

@Composable
fun WelcomeScreen(
    imeStatus: ImeStatus,
    enabledLanguageCount: Int,
    onStartActivation: () -> Unit,
    onOpenPreview: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenLanguages: () -> Unit,
    onOpenPrivacy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isReady = imeStatus.isEnabledInSettings && imeStatus.isSelectedAsDefault

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                // 3D Elevated Hero Banner Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(216.dp)
                        .shadow(14.dp, RoundedCornerShape(26.dp))
                        .clip(RoundedCornerShape(26.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(26.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_welcome_hero_1797509081461),
                        contentDescription = "မကွေးကီးဘုတ် Hero Illustration",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x33090D16),
                                        Color(0xF0090D16)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(20.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_magway_key_fg_1797509080716),
                                contentDescription = "မကွေးကီးဘုတ် Logo",
                                modifier = Modifier
                                    .size(50.dp)
                                    .shadow(8.dp, RoundedCornerShape(15.dp))
                                    .clip(RoundedCornerShape(15.dp))
                                    .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(15.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "မကွေးကီးဘုတ်",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "MAGWAY KEYBOARD • UNICODE ONLY",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFFDE68A)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "မြန်မာ Unicode စာလုံးပေါင်းစပ်မှု တိကျမှန်ကန်ပြီး Multi-Language Unicode နှင့် 3D Liquid Glass ဒီဇိုင်းဖြင့် နေ့စဉ်သုံး Android ကီးဘုတ်အစစ်",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFE2E8F0)
                        )
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ကီးဘုတ် အခြေအနေ",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            StatusPill(
                                isPositive = isReady,
                                text = when {
                                    isReady -> "အသင့်သုံးနိုင်ပါပြီ (Default Active)"
                                    imeStatus.isEnabledInSettings -> "Enable ပြီးပြီ • Default ရွေးရန်ကျန်"
                                    else -> "Android Settings တွင် Enable လုပ်ရန်လိုအပ်သည်"
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Primary3DButton(
                        onClick = if (isReady) onOpenPreview else onStartActivation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("start_button")
                    ) {
                        Icon(
                            imageVector = if (isReady) Icons.Rounded.Keyboard else Icons.Rounded.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isReady) "စမ်းသပ်ရိုက်ကြည့်ရန်" else "စတင်အသုံးပြုရန်",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SettingsNavRow(
                    icon = Icons.Rounded.Settings,
                    title = "ကီးဘုတ်ဖွင့်နည်း လမ်းညွှန်",
                    subtitle = "Android Settings တွင် Enable နှင့် Default ရွေးချယ်ရန်",
                    onClick = onStartActivation
                )
                SettingsNavRow(
                    icon = Icons.Rounded.Language,
                    title = "ဘာသာစကားများ ($enabledLanguageCount Enabled)",
                    subtitle = "မြန်မာ Unicode, English, ไทย, 한국어, 日本語, العربية နှင့် အခြား Unicode များ",
                    accentColor = MaterialTheme.colorScheme.primary,
                    onClick = onOpenLanguages
                )
                SettingsNavRow(
                    icon = Icons.Rounded.Keyboard,
                    title = "ကီးဘုတ် စမ်းသပ်ရိုက်ရန်",
                    subtitle = "မြန်မာ Unicode မှန်ကန်မှုနှင့် ဘာသာစကားအားလုံး စမ်းသပ်ရန်",
                    onClick = onOpenPreview
                )
                SettingsNavRow(
                    icon = Icons.Rounded.Palette,
                    title = "Theme များနှင့် ကိုယ်ပိုင်ပြင်ဆင်မှု",
                    subtitle = "3D Glass, Black Gold, Custom Photo Background များ",
                    accentColor = MaterialTheme.colorScheme.secondary,
                    onClick = onOpenThemes
                )
                SettingsNavRow(
                    icon = Icons.Rounded.Lock,
                    title = "ကိုယ်ရေးလုံခြုံမှု (Privacy)",
                    subtitle = "100% Offline အလုပ်လုပ်ပုံနှင့် Password ကာကွယ်မှု",
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    onClick = onOpenPrivacy
                )
            }
        }
    }
}

@Composable
fun ActivationGuideScreen(
    imeStatus: ImeStatus,
    onRefreshStatus: () -> Unit,
    onGoToPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Text(
                    text = "ကီးဘုတ် ဖွင့်လှစ်အသုံးပြုနည်း",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "မကွေးကီးဘုတ်ကို Messenger, Facebook, Telegram, Chrome နှင့် ဖုန်းတစ်ခုလုံးတွင် သုံးနိုင်ရန် အောက်ပါအဆင့် (၂) ဆင့်ကို လုပ်ဆောင်ပါ။",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Step 1: Enable in Settings
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (imeStatus.isEnabledInSettings) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (imeStatus.isEnabledInSettings) Color(0xFF10B981) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "အဆင့် ၁ — Settings တွင် မကွေးကီးဘုတ်ကို ဖွင့်ပါ",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (imeStatus.isEnabledInSettings) {
                                    "ဖွင့်ပြီးပါပြီ (Enabled)"
                                } else {
                                    "Languages & input > On-screen keyboard ထဲတွင် မကွေးကီးဘုတ် ကို ဖွင့်ပေးပါ။"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Primary3DButton(
                        onClick = {
                            val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            runCatching { context.startActivity(intent) }
                        },
                        height = 48.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("enable_keyboard_button")
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Android Keyboard Settings ဖွင့်ရန်")
                    }
                }
            }
        }

        // Step 2: Select Default Input Method
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (imeStatus.isSelectedAsDefault) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (imeStatus.isSelectedAsDefault) Color(0xFF10B981) else MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "အဆင့် ၂ — Default Keyboard အဖြစ် ရွေးချယ်ပါ",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (imeStatus.isSelectedAsDefault) {
                                    "Default Keyboard အဖြစ် ရွေးချယ်ပြီးပါပြီ"
                                } else {
                                    "စာရိုက်ရန် မကွေးကီးဘုတ် ကို ရွေးချယ်ပေးပါ။"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Primary3DButton(
                        onClick = {
                            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                            imm?.showInputMethodPicker()
                        },
                        enabled = imeStatus.isEnabledInSettings,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                        height = 48.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("select_default_keyboard_button")
                    ) {
                        Icon(Icons.Rounded.TouchApp, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("မကွေးကီးဘုတ် ကို ရွေးချယ်ရန်")
                    }
                }
            }
        }

        // Step 3: Refresh / Test
        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Secondary3DButton(
                    onClick = onRefreshStatus,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("အခြေအနေ ပြန်စစ်ဆေးရန်")
                }

                if (imeStatus.isEnabledInSettings && imeStatus.isSelectedAsDefault) {
                    Primary3DButton(
                        onClick = onGoToPreview,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Keyboard, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("စမ်းသပ်စာရိုက်ကြည့်ရန်")
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = Color(0xFF10B981)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "မကွေးကီးဘုတ်သည် Offline စစ်စစ်ဖြစ်ပြီး စာရိုက်အချက်အလက်များကို မည်သည့်နေရာသို့မှ မပို့ပါ။",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
