package com.magwaykeyboard.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import com.magwaykeyboard.R
import com.magwaykeyboard.engine.VoiceState
import com.magwaykeyboard.engine.VoiceTypingManager
import com.magwaykeyboard.keyboard.KeyboardLanguage
import com.magwaykeyboard.settings.KeyboardSettings
import com.magwaykeyboard.theme.KeyboardTheme
import com.magwaykeyboard.ui.ImeStatus
import com.magwaykeyboard.ui.LocalAppStrings
import com.magwaykeyboard.ui.components.CompactSectionHeader
import com.magwaykeyboard.ui.components.Primary3DButton
import com.magwaykeyboard.ui.components.ProductSurfaceCard
import com.magwaykeyboard.ui.components.Secondary3DButton
import com.magwaykeyboard.ui.components.StatusBadge
import com.magwaykeyboard.ui.components.StatusTone
import com.magwaykeyboard.ui.theme.BadgeBlue
import com.magwaykeyboard.ui.theme.BadgeGreen
import com.magwaykeyboard.ui.theme.BadgeOrange
import com.magwaykeyboard.ui.theme.BadgePurple
import com.magwaykeyboard.ui.theme.BadgeTeal
import com.magwaykeyboard.ui.theme.StatusSuccess
import com.magwaykeyboard.ui.theme.StatusWarning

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
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val isReady = imeStatus.isEnabledInSettings && imeStatus.isSelectedAsDefault
    val activeLang = KeyboardLanguage.fromCode(settings.activeLanguage)

    var showVoiceTestDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        // Screen 1 Flowing Icy-Blue Wave Backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF6F9FF),
                        Color(0xFFE7F0FF),
                        Color(0xFFD6E6FF)
                    )
                )
            )
            val w = size.width
            val h = size.height

            val topWave = Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                lineTo(w, h * 0.24f)
                cubicTo(w * 0.7f, h * 0.14f, w * 0.3f, h * 0.30f, 0f, h * 0.18f)
                close()
            }
            drawPath(
                path = topWave,
                brush = Brush.linearGradient(
                    listOf(Color(0xFFD7E8FF).copy(alpha = 0.7f), Color(0xFFF8FBFF).copy(alpha = 0.3f))
                )
            )

            val lowerWave1 = Path().apply {
                moveTo(0f, h * 0.68f)
                cubicTo(w * 0.28f, h * 0.56f, w * 0.68f, h * 0.78f, w, h * 0.62f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = lowerWave1,
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFB3D1FF).copy(alpha = 0.45f), Color(0xFF7BB0FF).copy(alpha = 0.65f))
                )
            )

            val lowerWave2 = Path().apply {
                moveTo(0f, h * 0.80f)
                cubicTo(w * 0.35f, h * 0.90f, w * 0.70f, h * 0.70f, w, h * 0.82f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = lowerWave2,
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF90BCFF).copy(alpha = 0.45f), Color(0xFF639BFF).copy(alpha = 0.55f))
                )
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Hero Section matching Screen 1
            item {
                Column(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .padding(top = 24.dp, bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .shadow(
                                elevation = 18.dp,
                                shape = RoundedCornerShape(28.dp),
                                ambientColor = Color(0xFF1652F0).copy(alpha = 0.45f),
                                spotColor = Color(0xFF0E47E3).copy(alpha = 0.45f)
                            )
                            .clip(RoundedCornerShape(28.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF3385FF), Color(0xFF0F44D9))
                                )
                            )
                            .border(1.5.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(28.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_magway_key_fg_1797509080716),
                            contentDescription = "MAGWAY KEYBOARD Logo",
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(22.dp))
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "MAGWAY\nKEYBOARD",
                        color = Color(0xFF0B193C),
                        fontSize = 31.sp,
                        lineHeight = 35.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        letterSpacing = 0.5.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (strings.isEnglish) strings.appSubtitle else "မကွေးကီးဘုတ် • ${strings.appSubtitle}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF344C7E),
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    Primary3DButton(
                        onClick = if (isReady) onOpenPreview else onStartActivation,
                        height = 54.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                            .testTag("start_button")
                    ) {
                        Text(
                            text = if (isReady) strings.testKeyboardBtn else strings.activateNowBtn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(
                            tone = if (isReady) StatusTone.SUCCESS else StatusTone.WARNING,
                            text = when {
                                isReady -> strings.statusReady
                                imeStatus.isEnabledInSettings -> strings.statusNeedDefault
                                else -> strings.statusNeedEnable
                            }
                        )
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.85f))
                                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                .clickable(onClick = onOpenPreview)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Keyboard,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (strings.isEnglish) "Chat Test" else "စမ်းရိုက်",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Compact Keyboard Status & Switcher Card
            item {
                Column(modifier = Modifier.widthIn(max = 560.dp)) {
                    ProductSurfaceCard(contentPadding = PaddingValues(14.dp)) {
                        StatusCheckRow(
                            label = if (strings.isEnglish) "Android Keyboard" else "ကီးဘုတ် ဖွင့်လှစ်မှု",
                            value = if (imeStatus.isEnabledInSettings) "Enabled" else "Off",
                            ok = imeStatus.isEnabledInSettings
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                        )
                        StatusCheckRow(
                            label = if (strings.isEnglish) "Default Keyboard" else "Default အဖြစ် ရွေးချယ်မှု",
                            value = if (imeStatus.isSelectedAsDefault) "Active" else "Not Selected",
                            ok = imeStatus.isSelectedAsDefault
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                        )
                        StatusCheckRow(
                            label = if (strings.isEnglish) "Active Language" else "လက်ရှိ ဘာသာစကား",
                            value = "${activeLang.nativeName} • ${activeTheme.name}",
                            ok = true
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Secondary3DButton(
                                onClick = {
                                    if (imeStatus.isEnabledInSettings) {
                                        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                                        imm?.showInputMethodPicker()
                                    } else {
                                        onStartActivation()
                                    }
                                },
                                height = 44.dp,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.TouchApp, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (imeStatus.isEnabledInSettings) strings.switchKeyboardBtn else strings.guideBtn,
                                    maxLines = 1
                                )
                            }
                            Secondary3DButton(
                                onClick = onOpenHelp,
                                height = 44.dp,
                                modifier = Modifier.testTag("home_help_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = strings.titleHelp, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (strings.isEnglish) "Help" else "အကူအညီ")
                            }
                        }
                    }
                }
            }

            // Quick Actions Grid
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
                            badgeColor = BadgeBlue,
                            title = if (strings.isEnglish) "Test Keyboard" else "ကီးဘုတ် စမ်းသပ်",
                            subtitle = if (strings.isEnglish) "Chat Unicode test" else "Unicode စစ်ဆေး",
                            onClick = onOpenPreview,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            icon = Icons.Rounded.Language,
                            badgeColor = BadgeTeal,
                            title = if (strings.isEnglish) "Languages" else "ဘာသာစကား",
                            subtitle = "${settings.enabledLanguages.size} / 17 active",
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
                            badgeColor = BadgePurple,
                            title = "Theme Store",
                            subtitle = activeTheme.name,
                            onClick = onOpenThemes,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            icon = Icons.Rounded.Mic,
                            badgeColor = BadgeOrange,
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
                            badgeColor = BadgeGreen,
                            title = if (strings.isEnglish) "Appearance" else "အသွင်အပြင်",
                            subtitle = "Shape, Color & Size",
                            onClick = onOpenAppearance,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            icon = Icons.Rounded.ContentPaste,
                            badgeColor = BadgeBlue,
                            title = "Clipboard",
                            subtitle = if (settings.clipboardHistoryEnabled) "On (Local)" else "Off",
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
                                .background(
                                    if (active) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainer
                                )
                                .border(
                                    1.dp,
                                    if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    CircleShape
                                )
                                .clickable { selectedLang = opt.tag }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = opt.shortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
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
                            Text(if (copiedNotice) "Copied ✓" else "Copy Result")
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
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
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
                    tint = Color.White,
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
