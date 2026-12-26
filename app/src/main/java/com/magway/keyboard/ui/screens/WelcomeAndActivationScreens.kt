package com.magway.keyboard.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.magway.keyboard.R
import com.magway.keyboard.engine.VoiceState
import com.magway.keyboard.engine.VoiceTypingManager
import com.magway.keyboard.keyboard.KeyboardLanguage
import com.magway.keyboard.settings.KeyboardSettings
import com.magway.keyboard.theme.EmbossedKeycapOverlay
import com.magway.keyboard.theme.KeyboardBackdropSurface
import com.magway.keyboard.theme.KeyboardLedMode
import com.magway.keyboard.theme.KeyboardTheme
import com.magway.keyboard.theme.LedBackdropOverlay
import com.magway.keyboard.theme.StyledKeyLabel
import com.magway.keyboard.theme.TextEffectConfig
import com.magway.keyboard.theme.computeKeycapBevelColor
import com.magway.keyboard.theme.computeLedColorAt
import com.magway.keyboard.ui.ImeStatus
import com.magway.keyboard.ui.LocalAppStrings
import com.magway.keyboard.ui.components.CompactSectionHeader
import com.magway.keyboard.ui.components.Primary3DButton
import com.magway.keyboard.ui.components.ProductSurfaceCard
import com.magway.keyboard.ui.components.Secondary3DButton
import com.magway.keyboard.ui.components.StatusBadge
import com.magway.keyboard.ui.components.StatusTone
import com.magway.keyboard.ui.theme.LocalKeyboardFontFamily
import com.magway.keyboard.ui.theme.OutfitFontFamily
import com.magway.keyboard.ui.theme.StatusSuccess
import com.magway.keyboard.ui.theme.StatusWarning
import androidx.compose.ui.graphics.luminance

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
    onOpenVoiceSettings: () -> Unit,
    onOpenHelp: () -> Unit,
    onSelectLedMode: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val isReady = imeStatus.isEnabledInSettings && imeStatus.isSelectedAsDefault
    val activeLang = KeyboardLanguage.fromCode(settings.activeLanguage)

    var showVoiceTestDialog by remember { mutableStateOf(false) }

    val bgColor = MaterialTheme.colorScheme.background
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary

    val activeLanguageNames = remember(settings.enabledLanguages) {
        settings.enabledLanguages
            .map { KeyboardLanguage.fromCode(it) }
            .distinct()
            .joinToString(", ") { it.nativeName }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Elevated brand header matching sample dark glassmorphic RGB screenshot
            item {
                Row(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(
                            text = if (strings.isEnglish) "MAGWAY KEYBOARD" else "မကွေးကီးဘုတ်",
                            style = MaterialTheme.typography.headlineSmall,
                            fontFamily = if (strings.isEnglish) OutfitFontFamily else LocalKeyboardFontFamily.current,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF67E8F9)
                        )
                        Text(
                            text = if (strings.isEnglish) "3D Embossed • RGB LED Keyboard" else "3D ဖောင်းကြွ • RGB LED ကီးဘုတ်",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFA5B4FC)
                        )
                    }
                    StatusBadge(
                        tone = if (isReady) StatusTone.SUCCESS else StatusTone.WARNING,
                        text = when {
                            isReady -> strings.statusReady
                            imeStatus.isEnabledInSettings -> strings.statusNeedDefault
                            else -> strings.statusNeedEnable
                        }
                    )
                }
            }

            // Live 3D Embossed + RGB LED Showcase Hero Card
            item {
                Column(modifier = Modifier.widthIn(max = 560.dp)) {
                    LiveLedKeyboardShowcaseCard(
                        activeTheme = activeTheme,
                        settings = settings,
                        isEnglish = strings.isEnglish,
                        onSelectLedMode = onSelectLedMode,
                        onOpenPreview = onOpenPreview,
                        onOpenAppearance = onOpenAppearance
                    )
                }
            }

            // Practical real-time keyboard status card with glowing pill indicators
            item {
                Column(modifier = Modifier.widthIn(max = 560.dp)) {
                    ProductSurfaceCard(contentPadding = PaddingValues(16.dp)) {
                        StatusCheckRow(
                            label = if (strings.isEnglish) "Android Keyboard" else "ကီးဘုတ် ဖွင့်လှစ်မှု",
                            value = if (imeStatus.isEnabledInSettings) "Enabled" else "Off",
                            tone = if (imeStatus.isEnabledInSettings) StatusTone.SUCCESS else StatusTone.WARNING
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        )
                        StatusCheckRow(
                            label = if (strings.isEnglish) "Default Keyboard" else "Default အဖြစ် ရွေးချယ်မှု",
                            value = if (imeStatus.isSelectedAsDefault) "Active" else "Not Selected",
                            tone = if (imeStatus.isSelectedAsDefault) StatusTone.SUCCESS else StatusTone.WARNING
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        )
                        StatusCheckRow(
                            label = if (strings.isEnglish) "Typing Languages" else "ရွေးထားသော ဘာသာစကား",
                            value = activeLanguageNames.ifBlank { activeLang.nativeName },
                            tone = StatusTone.NEUTRAL
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Primary3DButton(
                            onClick = if (isReady) onOpenPreview else onStartActivation,
                            height = 48.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_button")
                        ) {
                            Text(
                                text = if (isReady) strings.testKeyboardBtn else strings.activateNowBtn,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        if (imeStatus.isEnabledInSettings && !imeStatus.isSelectedAsDefault) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Secondary3DButton(
                                    onClick = {
                                        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                                        imm?.showInputMethodPicker()
                                    },
                                    height = 44.dp,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.TouchApp, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.switchKeyboardBtn, maxLines = 1)
                                }
                                Secondary3DButton(
                                    onClick = onOpenHelp,
                                    height = 44.dp,
                                    modifier = Modifier.testTag("home_help_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = strings.titleHelp, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(if (strings.isEnglish) "Help" else "အကူအညီ", maxLines = 1)
                                }
                            }
                        } else {
                            Secondary3DButton(
                                onClick = onOpenHelp,
                                height = 46.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_help_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = strings.titleHelp, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (strings.isEnglish) "Help & Setup Guide" else "အကူအညီနှင့် လမ်းညွှန်",
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Clean, restrained Quick Actions Grid
            item {
                Column(
                    modifier = Modifier.widthIn(max = 560.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompactSectionHeader(title = strings.quickActionsTitle)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionTile(
                            icon = Icons.Rounded.Keyboard,
                            badgeColor = MaterialTheme.colorScheme.primaryContainer,
                            title = if (strings.isEnglish) "Test Keyboard" else "ကီးဘုတ် စမ်းသပ်",
                            subtitle = if (strings.isEnglish) "Unicode & numpad" else "စမ်းရိုက်စစ်ဆေး",
                            onClick = onOpenPreview,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            icon = Icons.Rounded.Language,
                            badgeColor = MaterialTheme.colorScheme.primaryContainer,
                            title = if (strings.isEnglish) "Languages" else "ဘာသာစကား",
                            subtitle = "${settings.enabledLanguages.size} selected",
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
                            badgeColor = MaterialTheme.colorScheme.primaryContainer,
                            title = if (strings.isEnglish) "Themes" else "Theme များ",
                            subtitle = activeTheme.name,
                            onClick = onOpenThemes,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            icon = Icons.Rounded.Mic,
                            badgeColor = MaterialTheme.colorScheme.primaryContainer,
                            title = strings.voiceQuickTestTitle,
                            subtitle = settings.voiceLanguageCode,
                            onClick = { showVoiceTestDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_voice_test_tile")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionTile(
                            icon = Icons.Rounded.Tune,
                            badgeColor = MaterialTheme.colorScheme.primaryContainer,
                            title = if (strings.isEnglish) "Appearance" else "အသွင်အပြင်",
                            subtitle = if (strings.isEnglish) "Size & font" else "အရွယ်နှင့် ဖောင့်",
                            onClick = onOpenAppearance,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            icon = Icons.Rounded.ContentPaste,
                            badgeColor = MaterialTheme.colorScheme.primaryContainer,
                            title = "Clipboard",
                            subtitle = if (settings.clipboardHistoryEnabled) "On" else "Off",
                            onClick = onOpenClipboard,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    if (showVoiceTestDialog) {
        VoiceQuickTestDialog(
            initialLanguageCode = settings.voiceLanguageCode,
            onDismiss = { showVoiceTestDialog = false },
            onOpenVoiceSettings = {
                showVoiceTestDialog = false
                onOpenVoiceSettings()
            }
        )
    }
}

@Composable
private fun LiveLedKeyboardShowcaseCard(
    activeTheme: KeyboardTheme,
    settings: KeyboardSettings,
    isEnglish: Boolean,
    onSelectLedMode: (String) -> Unit,
    onOpenPreview: () -> Unit,
    onOpenAppearance: () -> Unit
) {
    val ledMode = remember(settings.ledMode) { KeyboardLedMode.fromId(settings.ledMode) }
    val isLightBg = remember(activeTheme.backgroundColor) { Color(activeTheme.backgroundColor).luminance() > 0.5f }
    val accent = Color(activeTheme.accentColor)
    val shouldAnimate = ledMode.isAnimated && !settings.reducedMotion && !settings.performanceMode
    val phaseState = if (shouldAnimate) {
        val transition = rememberInfiniteTransition(label = "home_led_showcase")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = (4200f / settings.ledSpeed.coerceIn(0.4f, 2f)).toInt().coerceIn(1600, 9000), easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "home_led_phase"
        )
    } else null
    val phaseProvider: () -> Float = remember(phaseState) { { phaseState?.value ?: 0.25f } }

    val showcaseRows = remember {
        listOf(
            listOf("က", "ခ", "ဂ", "ဃ", "င", "စ", "ဆ"),
            listOf("တ", "ထ", "ဒ", "န", "ပ", "ဖ", "မ")
        )
    }
    // Hero stage always uses dark 3D glass bevelled keys for crisp RGB LED rim luminescence
    val keyFace = Color(0xFF334768)
    val keyBottomFace = Color(0xFF1E2D47)
    val keyText = Color(0xFFF8FBFF)
    val keyIsLight = false
    val bevelColor = Color(0xFF0E1628)

    ProductSurfaceCard(contentPadding = PaddingValues(12.dp)) {
        // Live mini 3D + LED keycap stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onOpenPreview)
        ) {
            KeyboardBackdropSurface(
                theme = activeTheme,
                performanceMode = settings.performanceMode,
                reducedMotion = settings.reducedMotion,
                isMiniPreview = true,
                modifier = Modifier.matchParentSize()
            )
            if (ledMode != KeyboardLedMode.OFF) {
                LedBackdropOverlay(
                    mode = ledMode,
                    intensity = settings.ledIntensity,
                    accent = accent,
                    isLightBackdrop = isLightBg,
                    phaseProvider = phaseProvider,
                    modifier = Modifier.matchParentSize()
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                showcaseRows.forEachIndexed { rIdx, row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        row.forEachIndexed { cIdx, glyph ->
                            val xNorm = cIdx.toFloat() / row.lastIndex.toFloat()
                            val yNorm = rIdx.toFloat() / 2f
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .shadow(4.dp, RoundedCornerShape(10.dp))
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(bevelColor)
                                    .padding(bottom = 3.5.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(keyFace, keyBottomFace)
                                        )
                                    )
                                    .border(
                                        width = 0.9.dp,
                                        color = Color(0xFF7DD3FC).copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(9.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                EmbossedKeycapOverlay(
                                    intensity = activeTheme.keyGlossIntensity.coerceAtLeast(0.4f),
                                    isLightKey = keyIsLight,
                                    isPressed = false,
                                    accentColor = accent,
                                    modifier = Modifier.matchParentSize()
                                )
                                if (ledMode != KeyboardLedMode.OFF && ledMode != KeyboardLedMode.REACTIVE_PRESS) {
                                    Canvas(modifier = Modifier.matchParentSize()) {
                                        val live = computeLedColorAt(ledMode, phaseProvider(), xNorm, yNorm, accent)
                                        drawRoundRect(
                                            color = live.copy(alpha = (0.85f * settings.ledIntensity).coerceIn(0f, 0.98f)),
                                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.2f),
                                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f)
                                        )
                                    }
                                }
                                StyledKeyLabel(
                                    text = glyph,
                                    color = keyText,
                                    fontSize = 19.sp,
                                    lineHeight = 25.sp,
                                    fontFamily = LocalKeyboardFontFamily.current,
                                    fontWeight = FontWeight.Bold,
                                    textEffect = TextEffectConfig(),
                                    embossed = settings.embossedTextEnabled,
                                    embossDepth = settings.embossedTextDepth,
                                    isLightSurface = keyIsLight,
                                    ledMode = ledMode,
                                    ledIntensity = settings.ledIntensity,
                                    ledAccentColor = accent,
                                    ledPhaseProvider = phaseProvider,
                                    keyXNorm = xNorm,
                                    keyYNorm = yNorm
                                )
                            }
                        }
                    }
                }
                // Mini Spacebar & Accent Enter row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1.2f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(bevelColor)
                            .padding(bottom = 3.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(keyFace),
                        contentAlignment = Alignment.Center
                    ) {
                        StyledKeyLabel(
                            text = if (settings.keyboardFontStyle == "NOTO_SERIF") "Serif" else "3D",
                            color = keyText.copy(alpha = 0.94f),
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            textEffect = TextEffectConfig(),
                            embossed = settings.embossedTextEnabled,
                            embossDepth = settings.embossedTextDepth * 0.85f,
                            isLightSurface = keyIsLight,
                            ledMode = ledMode,
                            ledIntensity = settings.ledIntensity,
                            ledAccentColor = accent,
                            ledPhaseProvider = phaseProvider,
                            keyXNorm = 0.1f,
                            keyYNorm = 1f
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(3.8f)
                            .height(34.dp)
                            .clip(CircleShape)
                            .background(bevelColor)
                            .padding(bottom = 3.dp)
                            .clip(CircleShape)
                            .background(keyFace),
                        contentAlignment = Alignment.Center
                    ) {
                        StyledKeyLabel(
                            text = "မြန်မာ ယူနီကုတ်",
                            color = keyText,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            fontFamily = LocalKeyboardFontFamily.current,
                            fontWeight = FontWeight.Bold,
                            textEffect = TextEffectConfig(),
                            embossed = settings.embossedTextEnabled,
                            embossDepth = settings.embossedTextDepth * 0.85f,
                            isLightSurface = keyIsLight,
                            ledMode = ledMode,
                            ledIntensity = settings.ledIntensity,
                            ledAccentColor = accent,
                            ledPhaseProvider = phaseProvider,
                            keyXNorm = 0.5f,
                            keyYNorm = 1f
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1.4f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(computeKeycapBevelColor(accent, isEnter = true))
                            .padding(bottom = 3.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(accent),
                        contentAlignment = Alignment.Center
                    ) {
                        StyledKeyLabel(
                            text = "LED",
                            color = Color.White,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            textEffect = TextEffectConfig(),
                            embossed = settings.embossedTextEnabled,
                            embossDepth = settings.embossedTextDepth * 0.85f,
                            isLightSurface = false
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick one-tap LED Lighting switcher row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KeyboardLedMode.entries.forEach { mode ->
                val active = settings.ledMode.equals(mode.id, ignoreCase = true)
                val colors = mode.previewColors.map { Color(it) }
                Row(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 36.dp)
                        .clip(CircleShape)
                        .background(
                            if (active) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainer
                        )
                        .border(
                            width = if (active) 1.3.dp else 0.7.dp,
                            color = if (active) (colors.firstOrNull() ?: MaterialTheme.colorScheme.primary)
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                            shape = CircleShape
                        )
                        .clickable { onSelectLedMode(mode.id) }
                        .padding(horizontal = 11.dp, vertical = 6.dp)
                        .testTag("home_led_${mode.id.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(
                                if (colors.size >= 2) Brush.linearGradient(colors)
                                else Brush.linearGradient(listOf(Color.Gray, Color.LightGray))
                            )
                    )
                    Text(
                        text = mode.label(isEnglish),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isEnglish) "Active Theme: ${activeTheme.name}" else "လက်ရှိ Theme: ${activeTheme.nameMy}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (isEnglish) "LED & Font Settings >" else "LED & Font ပြင်ဆင်ရန် >",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF67E8F9),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenAppearance)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun VoiceQuickTestDialog(
    initialLanguageCode: String,
    onDismiss: () -> Unit,
    onOpenVoiceSettings: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    val voiceManager = remember { VoiceTypingManager(context) }
    val voiceState by voiceManager.state.collectAsStateWithLifecycle()
    val capability by voiceManager.capability.collectAsStateWithLifecycle()
    var selectedLang by remember { mutableStateOf(initialLanguageCode) }
    var copiedNotice by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        voiceManager.refreshCapability()
        if (granted) {
            voiceManager.startListening(selectedLang)
        }
    }

    DisposableEffect(Unit) {
        onDispose { voiceManager.destroy() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF162038),
        titleContentColor = Color(0xFFF8FAFF),
        textContentColor = Color(0xFFD5E2F5),
        title = {
            Text(
                text = if (strings.isEnglish) "Voice Typing Quick Test" else "Voice Typing စမ်းသပ်မှု",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = when {
                        !capability.hasMicPermission -> if (strings.isEnglish) {
                            "Microphone permission (RECORD_AUDIO) is requested only when you tap Start."
                        } else {
                            "မိုက်ခရိုဖုန်း ခွင့်ပြုချက် (RECORD_AUDIO) ကို စမ်းသပ်သည့်အခါမှသာ တောင်းခံပါမည်။"
                        }
                        !capability.isRecognitionAvailable -> if (strings.isEnglish) {
                            "No Android Speech Recognition service is installed on this device."
                        } else {
                            "ဤစက်တွင် Speech Recognition Service မတွေ့ပါ။"
                        }
                        capability.isOnDeviceAvailable -> if (strings.isEnglish) {
                            "Speech service ready (on-device recognition supported)."
                        } else {
                            "Speech service အသင့်ရှိသည် (On-device mode ပါဝင်သည်)"
                        }
                        else -> if (strings.isEnglish) {
                            "Speech service ready via Android RecognitionService."
                        } else {
                            "Android RecognitionService ဖြင့် အလုပ်လုပ်ပါမည်"
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    VoiceTypingManager.supportedVoiceLanguages.forEach { opt ->
                        val active = selectedLang == opt.tag
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF070C18))
                                .padding(bottom = 2.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) {
                                        Brush.horizontalGradient(listOf(Color(0xFF7C3AED), Color(0xFF0284C7)))
                                    } else {
                                        Brush.verticalGradient(listOf(Color(0xFF233252), Color(0xFF162138)))
                                    }
                                )
                                .border(
                                    1.dp,
                                    if (active) Color(0xFF7DD3FC).copy(alpha = 0.72f)
                                    else Color(0xFF475569).copy(alpha = 0.48f),
                                    CircleShape
                                )
                                .clickable { selectedLang = opt.tag }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = opt.shortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) Color.White else Color(0xFFE2ECF9)
                            )
                        }
                    }
                }

                when (val s = voiceState) {
                    is VoiceState.Listening -> {
                        Text(
                            text = if (strings.isEnglish) "Listening ($selectedLang)..." else "နားထောင်နေသည် ($selectedLang)...",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        LinearProgressIndicator(
                            progress = { s.rmsDb.coerceIn(0.1f, 1f) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (s.partialText.isNotBlank()) {
                            Text(text = s.partialText, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    is VoiceState.Processing -> {
                        Text(
                            text = if (strings.isEnglish) "Processing speech..." else "စကားသံ စီစစ်နေသည်...",
                            style = MaterialTheme.typography.labelLarge
                        )
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    is VoiceState.Result -> {
                        Text(
                            text = s.text,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        TextButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(s.text))
                                copiedNotice = true
                            }
                        ) {
                            Text(if (copiedNotice) "Copied" else "Copy Result")
                        }
                    }
                    is VoiceState.Error -> {
                        Text(
                            text = s.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    is VoiceState.Unavailable -> {
                        Text(
                            text = s.reason,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    VoiceState.PermissionRequired -> {
                        Text(
                            text = if (strings.isEnglish) "Microphone permission is required." else "မိုက်ခရိုဖုန်း ခွင့်ပြုချက် လိုအပ်ပါသည်။",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    VoiceState.Idle -> {
                        Text(
                            text = if (strings.isEnglish) "Tap Start Mic and speak clearly." else "Start ကို နှိပ်ပြီး စကားပြောကြည့်ပါ။",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (voiceState is VoiceState.Listening) {
                Button(onClick = { voiceManager.stopListening() }) {
                    Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (strings.isEnglish) "Stop" else "ရပ်မည်")
                }
            } else {
                Button(
                    onClick = {
                        copiedNotice = false
                        if (VoiceTypingManager.hasMicPermission(context)) {
                            voiceManager.startListening(selectedLang)
                        } else {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (strings.isEnglish) "Start Mic" else "စတင်ပြောမည်")
                }
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onOpenVoiceSettings) {
                    Text(if (strings.isEnglish) "Voice Settings" else "Settings")
                }
                TextButton(onClick = onDismiss) {
                    Text(if (strings.isEnglish) "Close" else "ပိတ်မည်")
                }
            }
        }
    )
}

@Composable
private fun StatusCheckRow(
    label: String,
    value: String,
    tone: StatusTone
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(end = 10.dp)
        )
        StatusBadge(
            tone = tone,
            text = value,
            modifier = Modifier.weight(1f, fill = false)
        )
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    badgeColor: Color,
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
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(badgeColor),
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
fun ActivationGuideScreen(
    imeStatus: ImeStatus,
    onRefreshStatus: () -> Unit,
    onGoToPreview: () -> Unit,
    onOpenHelp: () -> Unit,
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
                    text = strings.titleActivation,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (strings.isEnglish) {
                        "Complete these 2 steps to use MAGWAY KEYBOARD across all Android apps."
                    } else {
                        "မကွေးကီးဘုတ်ကို ဖုန်းတစ်ခုလုံးတွင် သုံးနိုင်ရန် အောက်ပါအဆင့် (၂) ဆင့်ကို လုပ်ဆောင်ပါ။"
                    },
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
                                text = if (strings.isEnglish) "Step 1 — Enable MAGWAY KEYBOARD" else "အဆင့် ၁ — Settings တွင် မကွေးကီးဘုတ်ကို ဖွင့်ပါ",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (imeStatus.isEnabledInSettings) {
                                    if (strings.isEnglish) "Enabled in Android Settings" else "ဖွင့်ပြီးပါပြီ (Enabled)"
                                } else {
                                    if (strings.isEnglish) {
                                        "Turn on MAGWAY KEYBOARD under Languages & input > On-screen keyboard."
                                    } else {
                                        "Languages & input > On-screen keyboard ထဲတွင် မကွေးကီးဘုတ် ကို ဖွင့်ပေးပါ။"
                                    }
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
                        Text(if (strings.isEnglish) "Open Android Keyboard Settings" else "Android Keyboard Settings ဖွင့်ရန်")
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
                                text = if (strings.isEnglish) "Step 2 — Select as Default Keyboard" else "အဆင့် ၂ — Default Keyboard အဖြစ် ရွေးချယ်ပါ",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (imeStatus.isSelectedAsDefault) {
                                    if (strings.isEnglish) "Selected as default keyboard" else "Default Keyboard အဖြစ် ရွေးချယ်ပြီးပါပြီ"
                                } else {
                                    if (strings.isEnglish) "Choose MAGWAY KEYBOARD from the Input Method picker." else "စာရိုက်ရန် မကွေးကီးဘုတ် ကို ရွေးချယ်ပေးပါ။"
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
                        Text(if (strings.isEnglish) "Choose MAGWAY KEYBOARD" else "မကွေးကီးဘုတ် ကို ရွေးချယ်ရန်")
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
                    Text(if (strings.isEnglish) "Refresh Status" else "အခြေအနေ ပြန်စစ်ဆေးရန်")
                }

                Primary3DButton(
                    onClick = onGoToPreview,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Keyboard, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (strings.isEnglish) "Test Keyboard Now" else "စမ်းသပ်စာရိုက်ကြည့်ရန်")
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
                            text = if (strings.isEnglish) {
                                "Offline typing with zero INTERNET permission. Visit Help Center if you run into any issues."
                            } else {
                                "မကွေးကီးဘုတ်သည် Offline စစ်စစ်ဖြစ်ပြီး အခက်အခဲရှိပါက Help Center တွင် စစ်ဆေးနိုင်ပါသည်။"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
