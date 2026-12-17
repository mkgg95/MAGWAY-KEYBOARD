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
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.magwaykeyboard.R
import com.magwaykeyboard.keyboard.KeyboardLanguage
import com.magwaykeyboard.settings.KeyboardSettings
import com.magwaykeyboard.theme.KeyboardTheme
import com.magwaykeyboard.ui.ImeStatus
import com.magwaykeyboard.ui.components.CompactSectionHeader
import com.magwaykeyboard.ui.components.HeroGlassSurface
import com.magwaykeyboard.ui.components.Primary3DButton
import com.magwaykeyboard.ui.components.ProductSurfaceCard
import com.magwaykeyboard.ui.components.Secondary3DButton
import com.magwaykeyboard.ui.components.StatusBadge
import com.magwaykeyboard.ui.components.StatusTone
import com.magwaykeyboard.ui.theme.StatusSuccess
import com.magwaykeyboard.ui.theme.StatusWarning
import kotlin.math.roundToInt

@Composable
fun WelcomeScreen(
    imeStatus: ImeStatus,
    settings: KeyboardSettings,
    activeTheme: KeyboardTheme,
    onStartActivation: () -> Unit,
    onOpenPreview: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenLanguages: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenClipboard: () -> Unit,
    onOpenHelp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isReady = imeStatus.isEnabledInSettings && imeStatus.isSelectedAsDefault
    val activeLang = KeyboardLanguage.fromCode(settings.activeLanguage)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // A. Compact App Header
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_magway_key_fg_1797509080716),
                    contentDescription = "မကွေးကီးဘုတ် Logo",
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "မကွေးကီးဘုတ်",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "MAGWAY KEYBOARD • Unicode Only • Offline",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onOpenHelp,
                    modifier = Modifier.testTag("home_help_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = "အကူအညီ",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // B. Keyboard Status Card (Real Android System Query)
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                HeroGlassSurface(contentPadding = PaddingValues(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ကီးဘုတ် အခြေအနေ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        StatusBadge(
                            tone = if (isReady) StatusTone.SUCCESS else StatusTone.WARNING,
                            text = when {
                                isReady -> "အသင့်သုံးနိုင်ပြီ"
                                imeStatus.isEnabledInSettings -> "Default ရွေးရန်ကျန်"
                                else -> "Enable လုပ်ရန်လို"
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    StatusCheckRow(
                        label = "Android Keyboard Enable",
                        value = if (imeStatus.isEnabledInSettings) "ဖွင့်ပြီး (Enabled)" else "မဖွင့်ရသေးပါ",
                        ok = imeStatus.isEnabledInSettings
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                    )
                    StatusCheckRow(
                        label = "Default Input Method",
                        value = if (imeStatus.isSelectedAsDefault) "မကွေးကီးဘုတ် (Active)" else "မရွေးရသေးပါ",
                        ok = imeStatus.isSelectedAsDefault
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                    )
                    StatusCheckRow(
                        label = "လက်ရှိ ဘာသာစကား",
                        value = "${activeLang.nativeName} (${activeLang.scriptLabel})",
                        ok = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Primary3DButton(
                            onClick = if (isReady) onOpenPreview else onStartActivation,
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("start_button")
                        ) {
                            Icon(
                                imageVector = if (isReady) Icons.Rounded.Keyboard else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isReady) "စမ်းသပ်ရိုက်ရန်" else "စတင်ဖွင့်လှစ်ရန်")
                        }

                        Secondary3DButton(
                            onClick = {
                                if (imeStatus.isEnabledInSettings) {
                                    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                                    imm?.showInputMethodPicker()
                                } else {
                                    onStartActivation()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (imeStatus.isEnabledInSettings) "Switch" else "လမ်းညွှန်")
                        }
                    }
                }
            }
        }

        // C. Quick Actions Grid (2x3)
        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CompactSectionHeader(title = "အမြန်ဝင်ရောက်ရန်")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        icon = Icons.Rounded.Keyboard,
                        title = "Keyboard စမ်းသပ်",
                        subtitle = "Unicode စစ်ဆေး",
                        onClick = onOpenPreview,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.Language,
                        title = "ဘာသာစကား",
                        subtitle = "${settings.enabledLanguages.size} Enabled",
                        onClick = onOpenLanguages,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        icon = Icons.Rounded.Palette,
                        title = "Themes",
                        subtitle = activeTheme.name,
                        onClick = onOpenThemes,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.Height,
                        title = "Keyboard အမြင့်",
                        subtitle = "${settings.keyboardHeightDp.roundToInt()}dp • Font ${settings.fontSizeSp.roundToInt()}sp",
                        onClick = onOpenAppearance,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        icon = Icons.Rounded.ContentPaste,
                        title = "Clipboard",
                        subtitle = if (settings.clipboardHistoryEnabled) "On (Local)" else "Off",
                        onClick = onOpenClipboard,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionTile(
                        icon = Icons.AutoMirrored.Rounded.HelpOutline,
                        title = "Help Center",
                        subtitle = "ဖြေရှင်းနည်းများ",
                        onClick = onOpenHelp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // D. Usage Summary (Real State)
        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactSectionHeader(title = "လက်ရှိစနစ် အကျဉ်းချုပ်")
                ProductSurfaceCard(contentPadding = PaddingValues(14.dp)) {
                    SummaryMetricRow("Enable လုပ်ထားသော ဘာသာစကား", "${settings.enabledLanguages.size} မျိုး")
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                    )
                    SummaryMetricRow("အသုံးပြုနေသော Theme", activeTheme.name)
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                    )
                    SummaryMetricRow(
                        "အသံနှင့် တုန်ခါမှု",
                        buildString {
                            append(if (settings.soundEnabled) "Sound On" else "Sound Off")
                            append(" • ")
                            append(if (settings.vibrationEnabled) "Vibrate ${settings.vibrationIntensity}%" else "Vibrate Off")
                        }
                    )
                }
            }
        }

        // E. Useful Tips
        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactSectionHeader(title = "အသုံးဝင်သော အကြံပြုချက်များ")
                ProductSurfaceCard(contentPadding = PaddingValues(14.dp)) {
                    Text(
                        text = "• Globe (🌐) ကို နှိပ်၍ ဘာသာစကားပြောင်းနိုင်ပြီး ဖိထားပါက Language Picker ပွင့်ပါမည်။",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• သဝေထိုး (ေ) ကို ဗျည်းမရိုက်မီဖြစ်စေ ဗျည်းနောက်မှဖြစ်စေ ရိုက်နိုင်ပြီး Unicode အတိုင်း စီစဉ်ပေးပါသည်။",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• Password နှင့် ငွေပေးချေမှု အကွက်များတွင် Clipboard နှင့် Suggestion တို့ကို အလိုအလျောက် ပိတ်ထားပါသည်။",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusCheckRow(
    label: String,
    value: String,
    ok: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (ok) StatusSuccess else StatusWarning,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ProductSurfaceCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SummaryMetricRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun ActivationGuideScreen(
    imeStatus: ImeStatus,
    onRefreshStatus: () -> Unit,
    onGoToPreview: () -> Unit,
    onOpenHelp: () -> Unit,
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
                    text = "ကီးဘုတ် ဖွင့်လှစ်အသုံးပြုနည်း",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "မကွေးကီးဘုတ်ကို ဖုန်းတစ်ခုလုံးတွင် သုံးနိုင်ရန် အောက်ပါအဆင့် (၂) ဆင့်ကို လုပ်ဆောင်ပါ။",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (imeStatus.isEnabledInSettings) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (imeStatus.isEnabledInSettings) StatusSuccess else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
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
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Primary3DButton(
                        onClick = {
                            val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            runCatching { context.startActivity(intent) }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("enable_keyboard_button")
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Android Keyboard Settings ဖွင့်ရန်")
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (imeStatus.isSelectedAsDefault) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (imeStatus.isSelectedAsDefault) StatusSuccess else MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(26.dp)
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
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Primary3DButton(
                        onClick = {
                            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                            imm?.showInputMethodPicker()
                        },
                        enabled = imeStatus.isEnabledInSettings,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("select_default_keyboard_button")
                    ) {
                        Icon(Icons.Rounded.TouchApp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("မကွေးကီးဘုတ် ကို ရွေးချယ်ရန်")
                    }
                }
            }
        }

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
                        Icon(Icons.Rounded.Keyboard, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("စမ်းသပ်စာရိုက်ကြည့်ရန်")
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(onClick = onOpenHelp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = StatusSuccess
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "မကွေးကီးဘုတ်သည် Offline စစ်စစ်ဖြစ်ပြီး အခက်အခဲရှိပါက Help Center တွင် စစ်ဆေးနိုင်ပါသည်။",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
