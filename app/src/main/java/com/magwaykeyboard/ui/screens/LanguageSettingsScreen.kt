package com.magwaykeyboard.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.magwaykeyboard.keyboard.KeyboardLanguage
import com.magwaykeyboard.settings.KeyboardSettings
import com.magwaykeyboard.theme.KeyboardTheme
import com.magwaykeyboard.ui.components.CompactSwitchRow
import com.magwaykeyboard.ui.components.MiniKeyboardPreview
import com.magwaykeyboard.ui.components.ProductSurfaceCard
import com.magwaykeyboard.ui.components.StatusBadge
import com.magwaykeyboard.ui.components.StatusTone

@Composable
fun LanguageSettingsScreen(
    settings: KeyboardSettings,
    activeTheme: KeyboardTheme,
    onToggleLanguage: (String, Boolean) -> Unit,
    onSelectActiveLanguage: (String) -> Unit,
    onToggleJapaneseKatakana: (Boolean) -> Unit,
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
                    text = "ဘာသာစကားနှင့် Layout (၁၂ မျိုး)",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Strict Unicode-only notice & Live Preview
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard {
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
                                text = "မကွေးကီးဘုတ်သည် Unicode စံနှုန်းတစ်ခုတည်းကိုသာ အသုံးပြုပြီး သဝေထိုး(ေ) နှင့် စာလုံးဆင့်များကို မှန်ကန်စွာ စီစဉ်ပေးပါသည်။",
                                style = MaterialTheme.typography.bodySmall,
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

        // Multi-language list (12 languages)
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "ကီးဘုတ် ဘာသာစကားများ (${settings.enabledLanguages.size} Active)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Globe (🌐) ကို နှိပ်၍ ဘာသာစကားပြောင်းနိုင်ပြီး ဖိထားပါက Language Picker ပွင့်ပါမည်။",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))

                    KeyboardLanguage.entries.forEachIndexed { idx, lang ->
                        val isEnabled = settings.enabledLanguages.contains(lang.code)
                        val isActive = settings.activeLanguage == lang.code
                        val isPrimary = lang == KeyboardLanguage.MYANMAR

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 56.dp)
                                .padding(horizontal = 6.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .then(
                                    if (isEnabled) {
                                        Modifier.clickable { onSelectActiveLanguage(lang.code) }
                                    } else {
                                        Modifier
                                    }
                                )
                                .background(
                                    if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                    else Color.Transparent
                                )
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = if (isActive) "Active language" else null,
                                tint = if (isActive) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f),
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
                                        StatusBadge(tone = StatusTone.NEUTRAL, text = "Active")
                                    }
                                }
                                Text(
                                    text = lang.scriptLabel,
                                    style = MaterialTheme.typography.bodySmall,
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
                                modifier = Modifier.padding(horizontal = 14.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        color = MaterialTheme.colorScheme.outline
                    )
                    CompactSwitchRow(
                        title = "Japanese Katakana Mode (カタカナ)",
                        subtitle = "Romaji ရိုက်နှိပ်သည့်အခါ Hiragana အစား Katakana ပြောင်းရန်",
                        checked = settings.japaneseKatakana,
                        onCheckedChange = onToggleJapaneseKatakana
                    )
                }
            }
        }

        // Honest note on offline Pinyin & Kana engine scope
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Offline Engine Scope",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "中文 (拼音) သည် Offline Mandarin Syllable-to-Hanzi (~400 syllables) ကို အသုံးပြုပြီး 日本語 သည် Offline Romaji-to-Hiragana/Katakana ကို အသုံးပြုပါသည်။ Multi-character Phrase/Kanji Cloud IME မဟုတ်ပါ။",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
