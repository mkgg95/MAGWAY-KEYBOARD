package com.magway.keyboard.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.sp
import com.magway.keyboard.keyboard.KeyboardLanguage
import com.magway.keyboard.settings.KeyboardSettings
import com.magway.keyboard.theme.KeyboardTheme
import com.magway.keyboard.ui.LocalAppStrings
import com.magway.keyboard.ui.components.CompactSectionHeader
import com.magway.keyboard.ui.components.CompactSwitchRow
import com.magway.keyboard.ui.components.MiniKeyboardPreview
import com.magway.keyboard.ui.components.Primary3DButton
import com.magway.keyboard.ui.components.ProductSurfaceCard
import com.magway.keyboard.ui.components.StatusBadge
import com.magway.keyboard.ui.components.StatusTone
import com.magway.keyboard.ui.theme.BadgeBlue

private data class QuickLanguageSpec(
    val code: String,
    val flag: String,
    val title: String
)

private val PRIMARY_SELECT_LANGUAGES = listOf(
    QuickLanguageSpec("my", "🇲🇲", "မြန်မာ (Myanmar)"),
    QuickLanguageSpec("en", "🇺🇸", "English"),
    QuickLanguageSpec("th", "🇹🇭", "Thai (ไทย)"),
    QuickLanguageSpec("zh", "🇨🇳", "Chinese (中文)"),
    QuickLanguageSpec("ja", "🇯🇵", "Japanese (日本語)"),
    QuickLanguageSpec("ko", "🇰🇷", "Korean (한국어)")
)

@Composable
fun LanguageSettingsScreen(
    settings: KeyboardSettings,
    activeTheme: KeyboardTheme,
    onToggleLanguage: (String, Boolean) -> Unit,
    onMoveLanguage: (String, Int) -> Unit,
    onSelectActiveLanguage: (String) -> Unit,
    onToggleJapaneseKatakana: (Boolean) -> Unit,
    onToggleNumberRow: (Boolean) -> Unit = {},
    onToggleShowLanguageOnSpacebar: (Boolean) -> Unit = {},
    onToggleGlobeKey: (Boolean) -> Unit = {},
    onSelectMyanmarLayoutStyle: (String) -> Unit = {},
    onSaveAndBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var showAllLanguages by remember { mutableStateOf(false) }

    val orderedLanguages = remember(settings.enabledLanguages) {
        val enabledList = settings.enabledLanguages.map { KeyboardLanguage.fromCode(it) }.distinct()
        val disabledList = KeyboardLanguage.entries.filter { it !in enabledList }
        enabledList + disabledList
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Section 1: Selected Typing Languages (strictly used during typing & switching)
        item {
            val enabledLangs = remember(settings.enabledLanguages) {
                settings.enabledLanguages.map { KeyboardLanguage.fromCode(it) }.distinct()
            }
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactSectionHeader(
                    title = if (strings.isEnglish) {
                        "Selected Languages (${enabledLangs.size})"
                    } else {
                        "ရွေးထားသော ဘာသာစကား (${enabledLangs.size})"
                    }
                )
                ProductSurfaceCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                    enabledLangs.forEachIndexed { idx, lang ->
                        val isActive = settings.activeLanguage == lang.code
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .clickable { onSelectActiveLanguage(lang.code) }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isActive,
                                onClick = { onSelectActiveLanguage(lang.code) }
                            )
                            Box(
                                modifier = Modifier
                                    .padding(end = 10.dp)
                                    .size(width = 38.dp, height = 30.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isActive) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceContainer
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lang.flag,
                                    fontSize = 18.sp
                                )
                            }
                            Text(
                                text = lang.nativeName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (idx < enabledLangs.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }

        // Section 2: Keyboard Layout (Screen 5)
        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactSectionHeader(
                    title = if (strings.isEnglish) "Keyboard Layout" else "ကီးဘုတ် Layout"
                )
                ProductSurfaceCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                    val isMyanmarLayout = settings.myanmarLayoutStyle != "QWERTY"
                    LayoutOptionRow(
                        selected = isMyanmarLayout,
                        badgeLabel = null,
                        useKeyboardIcon = true,
                        title = if (strings.isEnglish) "Myanmar Layout" else "မြန်မာ Unicode Layout",
                        onClick = {
                            onSelectMyanmarLayoutStyle("STANDARD")
                            onSelectActiveLanguage("my")
                        }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                    )
                    LayoutOptionRow(
                        selected = settings.activeLanguage == "en" && !isMyanmarLayout,
                        badgeLabel = "En",
                        useKeyboardIcon = false,
                        title = "QWERTY Layout",
                        onClick = {
                            onSelectMyanmarLayoutStyle("QWERTY")
                            if (!settings.enabledLanguages.contains("en")) {
                                onToggleLanguage("en", true)
                            }
                            onSelectActiveLanguage("en")
                        }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                    )
                    LayoutOptionRow(
                        selected = settings.numberRowEnabled,
                        badgeLabel = "123",
                        useKeyboardIcon = false,
                        title = "Number Row",
                        onClick = { onToggleNumberRow(!settings.numberRowEnabled) }
                    )
                }
            }
        }

        // Section 3: Spacebar & Globe Switches (Screen 5)
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    CompactSwitchRow(
                        title = if (strings.isEnglish) "Show Language Name on Spacebar" else "Spacebar ပေါ်တွင် ဘာသာစကားအမည် ပြရန်",
                        subtitle = "",
                        checked = settings.showLanguageOnSpacebar,
                        onCheckedChange = onToggleShowLanguageOnSpacebar,
                        showDivider = true
                    )
                    CompactSwitchRow(
                        title = if (strings.isEnglish) "Switch Using Globe Key" else "Globe ခလုတ်ဖြင့် ဘာသာစကား ပြောင်းရန်",
                        subtitle = "",
                        checked = settings.globeKeyEnabled,
                        onCheckedChange = onToggleGlobeKey,
                        showDivider = false
                    )
                }
            }
        }

        // Expandable 17-Language Manager & Reordering + Live Preview
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                ProductSurfaceCard(contentPadding = PaddingValues(0.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                            .clickable { showAllLanguages = !showAllLanguages }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (strings.isEnglish) {
                                    "All 17 Languages & Reorder (${settings.enabledLanguages.size} Active)"
                                } else {
                                    "ဘာသာစကား (၁၇) မျိုးနှင့် အစီအစဉ် (${settings.enabledLanguages.size} Active)"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (strings.isEnglish) {
                                    "Manage Mon, Shan, French, Spanish, German, Russian & more"
                                } else {
                                    "မွန်၊ ရှမ်း နှင့် နိုင်ငံတကာ ဘာသာစကားများ စီမံရန်"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (showAllLanguages) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Expand languages"
                        )
                    }

                    AnimatedVisibility(visible = showAllLanguages) {
                        Column(modifier = Modifier.padding(bottom = 8.dp)) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                            Box(modifier = Modifier.padding(12.dp)) {
                                MiniKeyboardPreview(
                                    theme = activeTheme,
                                    mode = KeyboardLanguage.fromCode(settings.activeLanguage).mode
                                )
                            }
                            val enabledCount = settings.enabledLanguages.size
                            orderedLanguages.forEachIndexed { idx, lang ->
                                val enabledIndex = settings.enabledLanguages.indexOf(lang.code)
                                val isEnabled = enabledIndex >= 0
                                val isActive = settings.activeLanguage == lang.code
                                val isPrimary = lang == KeyboardLanguage.MYANMAR

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 52.dp)
                                        .padding(horizontal = 6.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .then(
                                            if (isEnabled) Modifier.clickable { onSelectActiveLanguage(lang.code) }
                                            else Modifier
                                        )
                                        .background(
                                            if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                            else Color.Transparent
                                        )
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (isActive) MaterialTheme.colorScheme.primaryContainer
                                                else MaterialTheme.colorScheme.surfaceContainer
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = lang.flag, fontSize = 18.sp)
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = lang.nativeName,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                                            )
                                            if (isActive) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                StatusBadge(tone = StatusTone.NEUTRAL, text = "Active")
                                            }
                                        }
                                        Text(
                                            text = lang.scriptLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (isEnabled && enabledCount > 1) {
                                        IconButton(
                                            onClick = { onMoveLanguage(lang.code, -1) },
                                            enabled = enabledIndex > 0,
                                            modifier = Modifier.testTag("lang_up_${lang.code}")
                                        ) {
                                            Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up", modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(
                                            onClick = { onMoveLanguage(lang.code, 1) },
                                            enabled = enabledIndex < enabledCount - 1,
                                            modifier = Modifier.testTag("lang_down_${lang.code}")
                                        ) {
                                            Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Switch(
                                        checked = isEnabled,
                                        enabled = !isPrimary,
                                        onCheckedChange = { checked -> onToggleLanguage(lang.code, checked) },
                                        modifier = Modifier.testTag("lang_switch_${lang.code}")
                                    )
                                }
                                if (idx < orderedLanguages.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                    )
                                }
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                            CompactSwitchRow(
                                title = "Japanese Katakana Mode (カタカナ)",
                                subtitle = if (strings.isEnglish) {
                                    "Convert Romaji to Katakana instead of Hiragana"
                                } else {
                                    "Romaji ရိုက်နှိပ်သည့်အခါ Katakana ပြောင်းရန်"
                                },
                                checked = settings.japaneseKatakana,
                                onCheckedChange = onToggleJapaneseKatakana
                            )
                        }
                    }
                }
            }
        }

        // Bottom Save ✓ Button (Screen 5)
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp)) {
                Primary3DButton(
                    onClick = onSaveAndBack,
                    height = 50.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_languages_button")
                ) {
                    Text(
                        text = if (strings.isEnglish) "Save" else "သိမ်းဆည်းမည်",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun LayoutOptionRow(
    selected: Boolean,
    badgeLabel: String?,
    useKeyboardIcon: Boolean,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 54.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick
        )
        Box(
            modifier = Modifier
                .size(width = 38.dp, height = 30.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(
                    androidx.compose.ui.graphics.Brush.linearGradient(
                        listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8))
                    )
                )
                .border(0.9.dp, Color.White.copy(alpha = 0.36f), RoundedCornerShape(9.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (useKeyboardIcon) {
                Icon(
                    imageVector = Icons.Rounded.Keyboard,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Text(
                    text = badgeLabel.orEmpty(),
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
