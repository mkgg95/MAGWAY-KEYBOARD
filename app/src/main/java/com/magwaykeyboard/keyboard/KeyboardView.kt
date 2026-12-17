package com.magwaykeyboard.keyboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FrontHand
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.KeyboardCapslock
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import coil.compose.AsyncImage
import com.magwaykeyboard.data.ClipboardEntryEntity
import com.magwaykeyboard.settings.KeyboardSettings
import com.magwaykeyboard.theme.KeyboardTheme
import com.magwaykeyboard.ui.theme.NotoMyanmarFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun MagwayKeyboardView(
    theme: KeyboardTheme,
    uiState: KeyboardUiState,
    settings: KeyboardSettings,
    clipboardEntries: List<ClipboardEntryEntity>,
    onKeyPressed: (KeyModel, String?) -> Unit,
    onBackspaceRepeat: () -> Unit,
    onSuggestionClick: (String) -> Unit,
    onEmojiClick: (String) -> Unit,
    onToggleFavoriteEmoji: (String) -> Unit = {},
    onSelectLanguage: (KeyboardLanguage) -> Unit,
    onTogglePanel: (ActivePanel) -> Unit,
    onCursorLeft: () -> Unit,
    onCursorRight: () -> Unit,
    onSelectAll: () -> Unit,
    onCopy: () -> Unit,
    onCut: () -> Unit,
    onPasteSystem: () -> Unit,
    onPasteClipboardItem: (String) -> Unit,
    onDeleteClipboardItem: (Int) -> Unit,
    onTogglePinClipboardItem: (Int, Boolean) -> Unit,
    onClearClipboard: () -> Unit,
    onEnableClipboard: () -> Unit,
    onToggleMyanmarDigits: () -> Unit,
    onSpaceLongPress: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    applySystemNavPadding: Boolean = true
) {
    val bgPrimary = Color(theme.backgroundColor).copy(alpha = theme.backgroundOpacity)
    val bgSecondary = Color(theme.backgroundSecondaryColor).copy(alpha = theme.backgroundOpacity)
    val accent = Color(theme.accentColor)
    val keyText = Color(theme.keyTextColor)

    val containerModifier = modifier
        .fillMaxWidth()
        .then(if (applySystemNavPadding) Modifier.navigationBarsPadding() else Modifier)

    Box(modifier = containerModifier) {
        if (!theme.backgroundPhotoPath.isNullOrBlank() && File(theme.backgroundPhotoPath).exists()) {
            AsyncImage(
                model = File(theme.backgroundPhotoPath),
                contentDescription = "Keyboard background",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                bgPrimary.copy(alpha = (1f - theme.backgroundOpacity * 0.45f).coerceIn(0.25f, 0.85f)),
                                bgSecondary.copy(alpha = (1f - theme.backgroundOpacity * 0.35f).coerceIn(0.35f, 0.90f))
                            )
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Brush.verticalGradient(colors = listOf(bgPrimary, bgSecondary)))
            )
        }

        if (theme.isGlassEnabled) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.22f))
                    .align(Alignment.TopCenter)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp)
        ) {
            KeyboardTopBar(
                theme = theme,
                uiState = uiState,
                onSuggestionClick = onSuggestionClick,
                onTogglePanel = onTogglePanel,
                onOpenThemes = onOpenThemes,
                onOpenSettings = onOpenSettings
            )

            Spacer(modifier = Modifier.height(4.dp))

            val bodyHeight = theme.keyboardHeightDp.dp
            when (uiState.activePanel) {
                ActivePanel.KEYS -> {
                    val showLangSwitch = settings.enabledLanguages.size > 1
                    val rows = remember(
                        uiState.mode,
                        uiState.shifted,
                        uiState.useMyanmarDigits,
                        showLangSwitch,
                        settings.japaneseKatakana,
                        settings.numberRowEnabled,
                        uiState.activeLanguage
                    ) {
                        KeyboardLayout.rowsFor(
                            mode = uiState.mode,
                            shifted = uiState.shifted,
                            useMyanmarDigits = uiState.useMyanmarDigits,
                            showLanguageSwitch = showLangSwitch,
                            japaneseKatakana = settings.japaneseKatakana,
                            activeLanguageLabel = uiState.activeLanguage.nativeName,
                            numberRowEnabled = settings.numberRowEnabled
                        )
                    }

                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(bodyHeight)
                    ) {
                        val rowSpacing = (theme.keySpacingDp * 1.15f).dp
                        val totalSpacing = rowSpacing * (rows.size - 1)
                        val rawRowHeight = (maxHeight - totalSpacing) / rows.size
                        val rowHeight = rawRowHeight * theme.keySizeScale.coerceIn(0.88f, 1.05f)

                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(rowSpacing, Alignment.CenterVertically)
                        ) {
                            if (uiState.mode == KeyboardMode.SYMBOLS_1) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (uiState.useMyanmarDigits) "မြန်မာဂဏန်း (၁၂၃)" else "Digits (123)",
                                        color = keyText.copy(alpha = 0.72f),
                                        fontSize = 11.sp,
                                        fontFamily = NotoMyanmarFontFamily
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(accent.copy(alpha = 0.22f))
                                            .clickable { onToggleMyanmarDigits() }
                                            .padding(horizontal = 10.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = if (uiState.useMyanmarDigits) "123 ပြောင်း" else "၁၂၃ ပြောင်း",
                                            color = accent,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFamily = NotoMyanmarFontFamily
                                        )
                                    }
                                }
                            }

                            rows.forEach { row ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(if (uiState.mode == KeyboardMode.SYMBOLS_1) (rowHeight - 6.dp).coerceAtLeast(36.dp) else rowHeight),
                                    horizontalArrangement = Arrangement.spacedBy(theme.keySpacingDp.dp)
                                ) {
                                    row.forEach { key ->
                                        KeyboardKeyButton(
                                            key = key,
                                            theme = theme,
                                            uiState = uiState,
                                            settings = settings,
                                            modifier = Modifier
                                                .weight(key.weight)
                                                .fillMaxHeight(),
                                            onPress = { alt -> onKeyPressed(key, alt) },
                                            onBackspaceRepeat = onBackspaceRepeat,
                                            onSpaceLongPress = onSpaceLongPress,
                                            onLanguageLongPress = { onTogglePanel(ActivePanel.LANGUAGE_PICKER) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                ActivePanel.EMOJI -> {
                    EmojiPickerPanel(
                        theme = theme,
                        recentEmojis = settings.recentEmojis,
                        favoriteEmojis = settings.favoriteEmojis,
                        skinTone = settings.defaultEmojiSkinTone,
                        heightDp = bodyHeight,
                        onEmojiClick = onEmojiClick,
                        onToggleFavoriteEmoji = onToggleFavoriteEmoji,
                        onBackspace = { onKeyPressed(KeyModel("Del", type = KeyType.BACKSPACE), null) },
                        onClose = { onTogglePanel(ActivePanel.KEYS) }
                    )
                }

                ActivePanel.CLIPBOARD -> {
                    ClipboardPanel(
                        theme = theme,
                        entries = clipboardEntries,
                        isSensitiveField = uiState.isSensitiveField,
                        isClipboardEnabled = settings.clipboardHistoryEnabled,
                        heightDp = bodyHeight,
                        onPasteItem = onPasteClipboardItem,
                        onDeleteItem = onDeleteClipboardItem,
                        onTogglePin = onTogglePinClipboardItem,
                        onClearAll = onClearClipboard,
                        onEnableClipboard = onEnableClipboard,
                        onClose = { onTogglePanel(ActivePanel.KEYS) }
                    )
                }

                ActivePanel.CURSOR_TOOLS -> {
                    CursorToolsPanel(
                        theme = theme,
                        heightDp = bodyHeight,
                        onCursorLeft = onCursorLeft,
                        onCursorRight = onCursorRight,
                        onSelectAll = onSelectAll,
                        onCopy = onCopy,
                        onCut = onCut,
                        onPaste = onPasteSystem,
                        onBackspace = { onKeyPressed(KeyModel("Del", type = KeyType.BACKSPACE), null) },
                        onClose = { onTogglePanel(ActivePanel.KEYS) }
                    )
                }

                ActivePanel.LANGUAGE_PICKER -> {
                    LanguagePickerPanel(
                        theme = theme,
                        enabledCodes = settings.enabledLanguages,
                        activeLanguage = uiState.activeLanguage,
                        heightDp = bodyHeight,
                        onSelectLanguage = onSelectLanguage,
                        onOpenLanguageSettings = onOpenSettings,
                        onClose = { onTogglePanel(ActivePanel.KEYS) }
                    )
                }
            }
        }
    }
}

@Composable
private fun KeyboardTopBar(
    theme: KeyboardTheme,
    uiState: KeyboardUiState,
    onSuggestionClick: (String) -> Unit,
    onTogglePanel: (ActivePanel) -> Unit,
    onOpenThemes: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val textColor = Color(theme.keyTextColor)
    val accentColor = Color(theme.accentColor)
    val pillBg = Color(theme.specialKeyColor).copy(alpha = theme.keyOpacity)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (uiState.activePanel == ActivePanel.KEYS &&
            uiState.suggestions.isNotEmpty() &&
            !uiState.isSensitiveField
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                uiState.suggestions.forEachIndexed { idx, word ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (idx == 0) accentColor.copy(alpha = 0.24f) else pillBg)
                            .border(
                                width = 0.8.dp,
                                color = if (idx == 0) accentColor.copy(alpha = 0.55f) else textColor.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSuggestionClick(word) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = word,
                            color = textColor,
                            fontSize = 14.sp,
                            fontFamily = NotoMyanmarFontFamily,
                            fontWeight = if (idx == 0) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(4.dp))
            ToolbarIconChip(
                icon = Icons.Rounded.SentimentSatisfied,
                contentDescription = "Emoji",
                active = false,
                textColor = textColor,
                accentColor = accentColor,
                onClick = { onTogglePanel(ActivePanel.EMOJI) }
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ToolbarIconChip(
                    icon = Icons.Rounded.SentimentSatisfied,
                    contentDescription = "Emoji",
                    active = uiState.activePanel == ActivePanel.EMOJI,
                    textColor = textColor,
                    accentColor = accentColor,
                    onClick = { onTogglePanel(ActivePanel.EMOJI) }
                )
                ToolbarIconChip(
                    icon = Icons.Rounded.ContentPaste,
                    contentDescription = "Clipboard",
                    active = uiState.activePanel == ActivePanel.CLIPBOARD,
                    textColor = textColor,
                    accentColor = accentColor,
                    onClick = { onTogglePanel(ActivePanel.CLIPBOARD) }
                )
                ToolbarIconChip(
                    icon = Icons.Rounded.OpenWith,
                    contentDescription = "Cursor Control",
                    active = uiState.activePanel == ActivePanel.CURSOR_TOOLS,
                    textColor = textColor,
                    accentColor = accentColor,
                    onClick = { onTogglePanel(ActivePanel.CURSOR_TOOLS) }
                )
                ToolbarIconChip(
                    icon = Icons.Rounded.Language,
                    contentDescription = "Languages",
                    active = uiState.activePanel == ActivePanel.LANGUAGE_PICKER,
                    textColor = textColor,
                    accentColor = accentColor,
                    onClick = { onTogglePanel(ActivePanel.LANGUAGE_PICKER) }
                )
                ToolbarIconChip(
                    icon = Icons.Rounded.Palette,
                    contentDescription = "Themes",
                    active = false,
                    textColor = textColor,
                    accentColor = accentColor,
                    onClick = onOpenThemes
                )
                ToolbarIconChip(
                    icon = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    active = false,
                    textColor = textColor,
                    accentColor = accentColor,
                    onClick = onOpenSettings
                )
            }
        }
    }
}

@Composable
private fun ToolbarIconChip(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    textColor: Color,
    accentColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(if (active) accentColor.copy(alpha = 0.25f) else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) accentColor else textColor.copy(alpha = 0.85f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun KeyboardKeyButton(
    key: KeyModel,
    theme: KeyboardTheme,
    uiState: KeyboardUiState,
    settings: KeyboardSettings,
    modifier: Modifier = Modifier,
    onPress: (String?) -> Unit,
    onBackspaceRepeat: () -> Unit,
    onSpaceLongPress: () -> Unit,
    onLanguageLongPress: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    var showAlternatesPopup by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && !settings.reducedMotion) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 900f),
        label = "key_scale"
    )

    val isActionKey = key.type != KeyType.CHARACTER && key.type != KeyType.SPACE
    val isEnter = key.type == KeyType.ENTER
    val isActiveShift = key.type == KeyType.SHIFT && (uiState.shifted || uiState.capsLock)

    val baseColor = when {
        isEnter -> Color(theme.accentColor)
        isActiveShift -> Color(theme.accentColor).copy(alpha = 0.35f)
        isActionKey -> Color(theme.specialKeyColor).copy(alpha = theme.keyOpacity)
        else -> Color(theme.keyColor).copy(alpha = theme.keyOpacity)
    }

    val textColor = when {
        isEnter -> Color.White
        isActiveShift -> Color(theme.accentColor)
        else -> Color(theme.keyTextColor)
    }

    val cornerShape = RoundedCornerShape(theme.cornerRadiusDp.dp)
    val shadowDp = (theme.shadowIntensity * 5f).dp

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (isPressed) 0.dp else shadowDp,
                shape = cornerShape,
                ambientColor = Color.Black.copy(alpha = 0.5f),
                spotColor = Color.Black.copy(alpha = 0.6f)
            )
            .clip(cornerShape)
            .background(
                Brush.verticalGradient(
                    colors = if (theme.isGlassEnabled) {
                        listOf(
                            baseColor.copy(alpha = (baseColor.alpha + 0.12f).coerceAtMost(1f)),
                            baseColor,
                            baseColor.copy(alpha = (baseColor.alpha - 0.06f).coerceAtLeast(0.25f))
                        )
                    } else {
                        listOf(baseColor, baseColor)
                    }
                )
            )
            .border(
                width = if (settings.highContrastMode) 1.4.dp else if (theme.isGlassEnabled) 0.9.dp else 0.5.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(
                            alpha = when {
                                settings.highContrastMode -> 0.52f
                                isPressed -> 0.42f
                                theme.isGlassEnabled -> 0.24f
                                else -> 0.10f
                            }
                        ),
                        Color.Black.copy(alpha = if (settings.highContrastMode) 0.45f else if (theme.isGlassEnabled) 0.28f else 0.12f)
                    )
                ),
                shape = cornerShape
            )
            .pointerInput(key, uiState.mode, uiState.shifted, settings.longPressDurationMs) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        var repeatJob: kotlinx.coroutines.Job? = null
                        if (key.type == KeyType.BACKSPACE) {
                            repeatJob = scope.launch {
                                delay(settings.longPressDurationMs.toLong())
                                while (true) {
                                    onBackspaceRepeat()
                                    delay(55L)
                                }
                            }
                        }
                        val released = tryAwaitRelease()
                        repeatJob?.cancel()
                        isPressed = false
                        if (released && !showAlternatesPopup) {
                            onPress(null)
                        }
                    },
                    onLongPress = {
                        isPressed = false
                        when {
                            key.longPressOptions.isNotEmpty() -> showAlternatesPopup = true
                            key.type == KeyType.LANGUAGE_SWITCH -> onLanguageLongPress()
                            key.type == KeyType.SPACE -> onSpaceLongPress()
                        }
                    }
                )
            }
            .testTag("key_${key.label}"),
        contentAlignment = Alignment.Center
    ) {
        if (isPressed && settings.keyPopupEnabled && key.type == KeyType.CHARACTER && !showAlternatesPopup) {
            Popup(
                alignment = Alignment.TopCenter,
                offset = IntOffset(0, -135),
                properties = PopupProperties(focusable = false)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 48.dp, height = 54.dp)
                        .shadow(10.dp, RoundedCornerShape(14.dp))
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(theme.keyColor))
                        .border(1.2.dp, Color(theme.accentColor).copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = key.label,
                        color = Color(theme.keyTextColor),
                        fontSize = (theme.fontSizeSp + 6f).sp,
                        fontFamily = NotoMyanmarFontFamily,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        if (showAlternatesPopup && key.longPressOptions.isNotEmpty()) {
            Popup(
                alignment = Alignment.TopCenter,
                offset = IntOffset(0, -145),
                onDismissRequest = { showAlternatesPopup = false },
                properties = PopupProperties(focusable = true)
            ) {
                Row(
                    modifier = Modifier
                        .shadow(12.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(theme.backgroundSecondaryColor))
                        .border(1.dp, Color(theme.accentColor).copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    key.longPressOptions.forEach { alt ->
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(theme.keyColor).copy(alpha = 0.92f))
                                .clickable {
                                    showAlternatesPopup = false
                                    onPress(alt)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = alt,
                                color = Color(theme.keyTextColor),
                                fontSize = theme.fontSizeSp.sp,
                                fontFamily = NotoMyanmarFontFamily
                            )
                        }
                    }
                }
            }
        }

        if (settings.secondaryLabelsEnabled && !key.hintLabel.isNullOrEmpty() && key.type == KeyType.CHARACTER) {
            Text(
                text = key.hintLabel,
                color = textColor.copy(alpha = if (settings.highContrastMode) 0.72f else 0.48f),
                fontSize = settings.secondaryLabelSizeSp.sp,
                fontFamily = NotoMyanmarFontFamily,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 2.dp, end = 3.dp)
            )
        }

        when (key.type) {
            KeyType.BACKSPACE -> Icon(
                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = "Backspace",
                tint = textColor,
                modifier = Modifier.size(20.dp)
            )
            KeyType.SHIFT -> Icon(
                imageVector = Icons.Rounded.KeyboardCapslock,
                contentDescription = "Shift",
                tint = textColor,
                modifier = Modifier.size(22.dp)
            )
            KeyType.LANGUAGE_SWITCH -> Icon(
                imageVector = Icons.Rounded.Language,
                contentDescription = "Switch Language",
                tint = textColor,
                modifier = Modifier.size(20.dp)
            )
            KeyType.ENTER -> {
                if (uiState.enterLabel == "↵") {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardReturn,
                        contentDescription = "Enter",
                        tint = textColor,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = uiState.enterLabel,
                        color = textColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = NotoMyanmarFontFamily,
                        maxLines = 1
                    )
                }
            }
            KeyType.SPACE -> Text(
                text = key.label,
                color = textColor.copy(alpha = 0.75f),
                fontSize = 12.sp,
                fontFamily = NotoMyanmarFontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            KeyType.MODE_SWITCH, KeyType.KANA_TOGGLE -> Text(
                text = key.label,
                color = textColor,
                fontSize = if (key.label.length > 4) 11.sp else 13.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = NotoMyanmarFontFamily,
                maxLines = 1
            )
            else -> Text(
                text = key.label,
                color = textColor,
                fontSize = theme.fontSizeSp.sp,
                fontFamily = NotoMyanmarFontFamily,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LanguagePickerPanel(
    theme: KeyboardTheme,
    enabledCodes: List<String>,
    activeLanguage: KeyboardLanguage,
    heightDp: androidx.compose.ui.unit.Dp,
    onSelectLanguage: (KeyboardLanguage) -> Unit,
    onOpenLanguageSettings: () -> Unit,
    onClose: () -> Unit
) {
    val textColor = Color(theme.keyTextColor)
    val accent = Color(theme.accentColor)
    val cardBg = Color(theme.keyColor).copy(alpha = theme.keyOpacity)
    val enabledLangs = enabledCodes.map { KeyboardLanguage.fromCode(it) }.distinct()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp)
            .padding(horizontal = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ဘာသာစကား ရွေးချယ်ရန်",
                color = textColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = NotoMyanmarFontFamily
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenLanguageSettings)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Manage",
                        color = accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close Language Picker",
                        tint = textColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(enabledLangs, key = { it.code }) { lang ->
                val isSelected = lang == activeLanguage
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) accent.copy(alpha = 0.24f) else cardBg)
                        .border(
                            width = if (isSelected) 1.dp else 0.6.dp,
                            color = if (isSelected) accent.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelectLanguage(lang) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lang.nativeName,
                            color = textColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = NotoMyanmarFontFamily
                        )
                        Text(
                            text = lang.scriptLabel,
                            color = textColor.copy(alpha = 0.68f),
                            fontSize = 11.sp
                        )
                    }
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Selected",
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmojiPickerPanel(
    theme: KeyboardTheme,
    recentEmojis: List<String>,
    favoriteEmojis: List<String>,
    skinTone: String,
    heightDp: androidx.compose.ui.unit.Dp,
    onEmojiClick: (String) -> Unit,
    onToggleFavoriteEmoji: (String) -> Unit,
    onBackspace: () -> Unit,
    onClose: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(EmojiCategory.SMILEYS) }
    var searchMode by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val textColor = Color(theme.keyTextColor)
    val accent = Color(theme.accentColor)
    val cardBg = Color(theme.keyColor).copy(alpha = theme.keyOpacity)

    val emojis = remember(selectedCategory, recentEmojis, favoriteEmojis, skinTone, searchMode, searchQuery) {
        if (searchMode) {
            EmojiData.search(searchQuery, skinTone)
        } else {
            EmojiData.forCategory(selectedCategory, recentEmojis, favoriteEmojis, skinTone)
        }
    }

    val quickSearchTags = listOf("smile", "love", "heart", "laugh", "pray", "sad", "fire", "flower", "food", "myanmar")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp)
            .padding(horizontal = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (searchMode) accent.copy(alpha = 0.25f) else cardBg)
                    .clickable { searchMode = !searchMode },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search Emoji",
                    tint = if (searchMode) accent else textColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (searchMode) {
                    quickSearchTags.forEach { tag ->
                        val active = searchQuery == tag
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) accent.copy(alpha = 0.28f) else cardBg)
                                .clickable { searchQuery = if (active) "" else tag }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(text = tag, color = if (active) accent else textColor, fontSize = 12.sp)
                        }
                    }
                } else {
                    EmojiCategory.entries.forEach { cat ->
                        val active = selectedCategory == cat
                        val catIcon = when (cat) {
                            EmojiCategory.FAVORITES -> Icons.Rounded.Star
                            EmojiCategory.RECENT -> Icons.Rounded.Schedule
                            EmojiCategory.SMILEYS -> Icons.Rounded.SentimentSatisfied
                            EmojiCategory.GESTURES -> Icons.Rounded.FrontHand
                            EmojiCategory.HEARTS -> Icons.Rounded.Favorite
                            EmojiCategory.OBJECTS -> Icons.Rounded.Category
                            EmojiCategory.NATURE_FOOD -> Icons.Rounded.LocalFlorist
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) accent.copy(alpha = 0.25f) else Color.Transparent)
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = catIcon,
                                contentDescription = cat.label,
                                tint = if (active) accent else textColor.copy(alpha = 0.8f),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = cat.label,
                                color = if (active) accent else textColor.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                fontFamily = NotoMyanmarFontFamily,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onBackspace),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = "Backspace",
                    tint = textColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Keyboard,
                    contentDescription = "Back to Keyboard",
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 44.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(emojis) { emoji ->
                val isFav = favoriteEmojis.contains(emoji)
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isFav && selectedCategory != EmojiCategory.FAVORITES) accent.copy(alpha = 0.14f) else Color.Transparent)
                        .pointerInput(emoji) {
                            detectTapGestures(
                                onTap = { onEmojiClick(emoji) },
                                onLongPress = { onToggleFavoriteEmoji(emoji) }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = 24.sp)
                }
            }
        }
    }
}

@Composable
private fun ClipboardPanel(
    theme: KeyboardTheme,
    entries: List<ClipboardEntryEntity>,
    isSensitiveField: Boolean,
    isClipboardEnabled: Boolean,
    heightDp: androidx.compose.ui.unit.Dp,
    onPasteItem: (String) -> Unit,
    onDeleteItem: (Int) -> Unit,
    onTogglePin: (Int, Boolean) -> Unit,
    onClearAll: () -> Unit,
    onEnableClipboard: () -> Unit,
    onClose: () -> Unit
) {
    val textColor = Color(theme.keyTextColor)
    val accent = Color(theme.accentColor)
    val cardBg = Color(theme.keyColor).copy(alpha = theme.keyOpacity)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp)
            .padding(horizontal = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ကလစ်ဘုတ် မှတ်တမ်း (Clipboard)",
                color = textColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = NotoMyanmarFontFamily
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (entries.isNotEmpty() && !isSensitiveField && isClipboardEnabled) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onClearAll)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "အားလုံးဖျက်",
                            color = accent,
                            fontSize = 12.sp,
                            fontFamily = NotoMyanmarFontFamily
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close Clipboard",
                        tint = textColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        when {
            isSensitiveField -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "လုံခြုံရေးအတွက် Password နှင့် Payment အကွက်များတွင်\nClipboard History ကို ပိတ်ထားပါသည်။",
                        color = textColor.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        fontFamily = NotoMyanmarFontFamily,
                        textAlign = TextAlign.Center
                    )
                }
            }
            !isClipboardEnabled -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Clipboard History ကို ပိတ်ထားပါသည်",
                        color = textColor.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        fontFamily = NotoMyanmarFontFamily
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent)
                            .clickable(onClick = onEnableClipboard)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Clipboard ဖွင့်မည်",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = NotoMyanmarFontFamily
                        )
                    }
                }
            }
            entries.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "သိမ်းဆည်းထားသော Clipboard စာသား မရှိသေးပါ",
                        color = textColor.copy(alpha = 0.65f),
                        fontSize = 13.sp,
                        fontFamily = NotoMyanmarFontFamily
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(entries, key = { it.id }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(cardBg)
                                .border(0.7.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                                .clickable { onPasteItem(item.content) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.content,
                                color = textColor,
                                fontSize = 13.sp,
                                fontFamily = NotoMyanmarFontFamily,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable { onTogglePin(item.id, item.pinned) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PushPin,
                                    contentDescription = "Pin",
                                    tint = if (item.pinned) accent else textColor.copy(alpha = 0.5f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable { onDeleteItem(item.id) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete",
                                    tint = textColor.copy(alpha = 0.65f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CursorToolsPanel(
    theme: KeyboardTheme,
    heightDp: androidx.compose.ui.unit.Dp,
    onCursorLeft: () -> Unit,
    onCursorRight: () -> Unit,
    onSelectAll: () -> Unit,
    onCopy: () -> Unit,
    onCut: () -> Unit,
    onPaste: () -> Unit,
    onBackspace: () -> Unit,
    onClose: () -> Unit
) {
    val textColor = Color(theme.keyTextColor)
    val accent = Color(theme.accentColor)
    val cardBg = Color(theme.keyColor).copy(alpha = theme.keyOpacity)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Cursor နှင့် စာသားပြင်ဆင်မှု",
                color = textColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = NotoMyanmarFontFamily
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.2f))
                    .clickable(onClick = onClose)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "ကီးဘုတ်သို့",
                    color = accent,
                    fontSize = 12.sp,
                    fontFamily = NotoMyanmarFontFamily
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ToolActionTile(
                label = "ဘယ်ရွှေ့",
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                bg = cardBg,
                textColor = textColor,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = onCursorLeft
            )
            ToolActionTile(
                label = "ညာရွှေ့",
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                bg = cardBg,
                textColor = textColor,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = onCursorRight
            )
            ToolActionTile(
                label = "ဖျက်မည်",
                icon = Icons.AutoMirrored.Rounded.Backspace,
                bg = Color(theme.specialKeyColor).copy(alpha = theme.keyOpacity),
                textColor = textColor,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = onBackspace
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ToolActionTile(
                label = "Select All",
                icon = Icons.Rounded.SelectAll,
                bg = cardBg,
                textColor = textColor,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = onSelectAll
            )
            ToolActionTile(
                label = "Copy",
                icon = Icons.Rounded.ContentCopy,
                bg = cardBg,
                textColor = textColor,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = onCopy
            )
            ToolActionTile(
                label = "Cut",
                icon = Icons.Rounded.ContentCut,
                bg = cardBg,
                textColor = textColor,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = onCut
            )
            ToolActionTile(
                label = "Paste",
                icon = Icons.Rounded.ContentPaste,
                bg = accent.copy(alpha = 0.25f),
                textColor = accent,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = onPaste
            )
        }
    }
}

@Composable
private fun ToolActionTile(
    label: String,
    icon: ImageVector,
    bg: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = textColor, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = textColor,
            fontSize = 11.sp,
            fontFamily = NotoMyanmarFontFamily,
            maxLines = 1
        )
    }
}
