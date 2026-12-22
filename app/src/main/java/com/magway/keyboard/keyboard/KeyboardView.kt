package com.magway.keyboard.keyboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FrontHand
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.GifBox
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.KeyboardCapslock
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import android.content.res.Configuration
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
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
import coil.request.ImageRequest
import com.magway.keyboard.data.ClipboardEntryEntity
import com.magway.keyboard.engine.VoiceCapabilityInfo
import com.magway.keyboard.engine.VoiceState
import com.magway.keyboard.engine.VoiceTypingManager
import com.magway.keyboard.settings.KeyboardSettings
import com.magway.keyboard.theme.DecorationLayer
import com.magway.keyboard.theme.EmbossedKeycapOverlay
import com.magway.keyboard.theme.KeyPressAnimationStyle
import com.magway.keyboard.theme.KeyShapeStyle
import com.magway.keyboard.theme.KeyboardBackdropSurface
import com.magway.keyboard.theme.KeyboardTheme
import com.magway.keyboard.theme.KeycapGlossOverlay
import com.magway.keyboard.theme.StyledKeyLabel
import com.magway.keyboard.theme.ThemeDecorationsOverlay
import com.magway.keyboard.theme.ThemeFontWeight
import com.magway.keyboard.theme.computeKeycapBevelColor
import com.magway.keyboard.theme.resolveKeyOverrideFor
import com.magway.keyboard.theme.resolveKeyShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import com.magway.keyboard.engine.TranslatorService
import com.magway.keyboard.ui.theme.LocalKeyboardFontFamily
import com.magway.keyboard.ui.theme.resolveKeyboardFontFamily
import java.io.File
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun MagwayKeyboardView(
    theme: KeyboardTheme,
    uiState: KeyboardUiState,
    settings: KeyboardSettings,
    clipboardEntries: List<ClipboardEntryEntity>,
    voiceState: VoiceState = VoiceState.Idle,
    voiceCapability: VoiceCapabilityInfo = VoiceCapabilityInfo(),
    onKeyPressed: (KeyModel, String?) -> Unit,
    onBackspaceRepeat: () -> Unit,
    onDeleteWordBackward: () -> Unit = {},
    onSuggestionClick: (String) -> Unit,
    onEmojiClick: (String) -> Unit,
    onToggleFavoriteEmoji: (String) -> Unit = {},
    onSelectLanguage: (KeyboardLanguage) -> Unit,
    onSpaceSwipeLanguage: (Int) -> Unit = {},
    onTogglePanel: (ActivePanel) -> Unit,
    onCursorLeft: () -> Unit,
    onCursorRight: () -> Unit,
    onSelectAll: () -> Unit,
    onCopy: () -> Unit,
    onCut: () -> Unit,
    onPasteSystem: () -> Unit,
    onUndo: () -> Unit = {},
    onRedo: () -> Unit = {},
    onPasteClipboardItem: (String) -> Unit,
    onDeleteClipboardItem: (Int) -> Unit,
    onTogglePinClipboardItem: (Int, Boolean) -> Unit,
    onClearClipboard: () -> Unit,
    onEnableClipboard: () -> Unit,
    onToggleMyanmarDigits: () -> Unit,
    onSpaceLongPress: () -> Unit,
    onStartVoice: () -> Unit = {},
    onStopVoice: () -> Unit = {},
    onCancelVoice: () -> Unit = {},
    onInsertVoiceText: (String) -> Unit = {},
    onSelectVoiceLanguage: (String) -> Unit = {},
    onRequestMicPermission: () -> Unit = {},
    onOpenThemes: () -> Unit,
    onOpenSettings: () -> Unit,
    onSetOneHandedMode: (String) -> Unit = {},
    onTranslateSourceChange: (String) -> Unit = {},
    onTranslateTargetChange: (String) -> Unit = {},
    onSwapTranslateLanguages: () -> Unit = {},
    onTranslateInputChange: (String) -> Unit = {},
    onPullTextForTranslate: () -> Unit = {},
    onRunTranslate: () -> Unit = {},
    onInsertTranslatedText: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    applySystemNavPadding: Boolean = true
) {
    val activeFontFamily = remember(settings.keyboardFontStyle, settings.customFontPath) {
        resolveKeyboardFontFamily(settings.keyboardFontStyle, settings.customFontPath)
    }
    CompositionLocalProvider(LocalKeyboardFontFamily provides activeFontFamily) {
    val accent = Color(theme.accentColor)
    val keyText = Color(theme.keyTextColor)

    val containerModifier = modifier
        .fillMaxWidth()
        .then(
            if (applySystemNavPadding) {
                Modifier.windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                )
            } else {
                Modifier
            }
        )

    Box(modifier = containerModifier) {
        KeyboardBackdropSurface(
            theme = theme,
            performanceMode = settings.performanceMode,
            reducedMotion = settings.reducedMotion,
            isMiniPreview = false,
            modifier = Modifier.matchParentSize()
        )

        if (theme.isGlassEnabled && !settings.performanceMode) {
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
            if (settings.toolbarEnabled || (uiState.activePanel == ActivePanel.KEYS && uiState.suggestions.isNotEmpty() && !uiState.isSensitiveField)) {
                KeyboardTopBar(
                    theme = theme,
                    uiState = uiState,
                    toolbarItems = settings.toolbarItems,
                    onSuggestionClick = onSuggestionClick,
                    onTogglePanel = onTogglePanel,
                    onOpenThemes = onOpenThemes,
                    onOpenSettings = onOpenSettings
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            val showLangSwitch = settings.globeKeyEnabled && settings.enabledLanguages.size > 1
            val keyRows = if (uiState.activePanel == ActivePanel.KEYS) {
                remember(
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
                        activeLanguageLabel = "${uiState.activeLanguage.flag} ${uiState.activeLanguage.nativeName}",
                        numberRowEnabled = settings.numberRowEnabled
                    )
                }
            } else {
                emptyList()
            }
            val hasCompactNumberRow = settings.numberRowEnabled &&
                uiState.mode != KeyboardMode.SYMBOLS_1 &&
                uiState.mode != KeyboardMode.SYMBOLS_2
            val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
            val bodyHeight = when {
                isLandscape && uiState.activePanel == ActivePanel.KEYS && keyRows.size >= 5 ->
                    (theme.keyboardHeightDp * 0.72f).coerceIn(185f, 215f).dp
                isLandscape ->
                    (theme.keyboardHeightDp * 0.68f).coerceIn(165f, 200f).dp
                uiState.activePanel == ActivePanel.KEYS && hasCompactNumberRow && keyRows.size >= 6 ->
                    (theme.keyboardHeightDp * 1.18f).coerceIn(290f, 365f).dp
                uiState.activePanel == ActivePanel.KEYS && keyRows.size >= 5 ->
                    (theme.keyboardHeightDp * 1.10f).coerceIn(268f, 340f).dp
                else ->
                    theme.keyboardHeightDp.dp
            }
            when (uiState.activePanel) {
                ActivePanel.KEYS -> {
                    val rows = keyRows

                    val isOneHanded = settings.oneHandedMode == "LEFT" || settings.oneHandedMode == "RIGHT"
                    val isOneHandedLeft = settings.oneHandedMode == "LEFT"

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(bodyHeight),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isOneHanded && !isOneHandedLeft) {
                            OneHandedRail(
                                isLeftDock = false,
                                iconColor = keyText.copy(alpha = 0.85f),
                                surfaceColor = Color(theme.specialKeyColor).copy(alpha = 0.55f),
                                onExpand = { onSetOneHandedMode("OFF") },
                                onSwapSide = { onSetOneHandedMode("LEFT") },
                                modifier = Modifier
                                    .weight(0.14f)
                                    .fillMaxHeight()
                                    .padding(end = 3.dp)
                            )
                        }

                        BoxWithConstraints(
                            modifier = Modifier
                                .weight(if (isOneHanded) 0.86f else 1f)
                                .fillMaxHeight()
                        ) {
                            val rowSpacing = if (isLandscape) (theme.keySpacingDp * 0.85f).coerceAtLeast(2.5f).dp else (theme.keySpacingDp * 1.15f).dp
                            val totalSpacing = rowSpacing * (rows.size - 1)
                            val totalWeightUnits = if (hasCompactNumberRow && rows.size > 1) {
                                0.72f + (rows.size - 1).toFloat()
                            } else {
                                rows.size.toFloat()
                            }
                            val baseRowHeight = (maxHeight - totalSpacing) / totalWeightUnits
                            val letterRowHeight = baseRowHeight * theme.keySizeScale.coerceIn(0.88f, 1.05f)
                            val numberRowHeight = (baseRowHeight * 0.72f).coerceIn(30.dp, 40.dp)
                            val isCompactRow = isLandscape || letterRowHeight < 42.dp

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
                                        fontFamily = LocalKeyboardFontFamily.current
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
                                            fontFamily = LocalKeyboardFontFamily.current
                                        )
                                    }
                                }
                            }

                            rows.forEachIndexed { rowIndex, row ->
                                val isCompactNumRow = hasCompactNumberRow && rowIndex == 0
                                val currentRowHeight = when {
                                    uiState.mode == KeyboardMode.SYMBOLS_1 -> (letterRowHeight - 6.dp).coerceAtLeast(32.dp)
                                    isCompactNumRow -> numberRowHeight
                                    else -> letterRowHeight
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(currentRowHeight),
                                    horizontalArrangement = Arrangement.spacedBy(theme.keySpacingDp.dp)
                                ) {
                                    row.forEach { key ->
                                        KeyboardKeyButton(
                                            key = key,
                                            theme = theme,
                                            uiState = uiState,
                                            settings = settings,
                                            isCompactRow = isCompactRow || isCompactNumRow,
                                            modifier = Modifier
                                                .weight(key.weight)
                                                .fillMaxHeight(),
                                            onPress = { alt -> onKeyPressed(key, alt) },
                                            onBackspaceRepeat = onBackspaceRepeat,
                                            onDeleteWordBackward = onDeleteWordBackward,
                                            onCursorLeft = onCursorLeft,
                                            onCursorRight = onCursorRight,
                                            onSpaceLongPress = onSpaceLongPress,
                                            onSpaceSwipeLanguage = onSpaceSwipeLanguage,
                                            onLanguageLongPress = { onTogglePanel(ActivePanel.LANGUAGE_PICKER) }
                                        )
                                    }
                                }
                            }
                        }
                            if (!settings.performanceMode && theme.decorations.any { it.layer == DecorationLayer.OVER_KEYS }) {
                                ThemeDecorationsOverlay(
                                    decorations = theme.decorations,
                                    layer = DecorationLayer.OVER_KEYS,
                                    editable = false,
                                    isMiniPreview = false,
                                    baseStickerSizeDp = 30.dp,
                                    modifier = Modifier.matchParentSize()
                                )
                            }
                        }

                        if (isOneHanded && isOneHandedLeft) {
                            OneHandedRail(
                                isLeftDock = true,
                                iconColor = keyText.copy(alpha = 0.85f),
                                surfaceColor = Color(theme.specialKeyColor).copy(alpha = 0.55f),
                                onExpand = { onSetOneHandedMode("OFF") },
                                onSwapSide = { onSetOneHandedMode("RIGHT") },
                                modifier = Modifier
                                    .weight(0.14f)
                                    .fillMaxHeight()
                                    .padding(start = 3.dp)
                            )
                        }
                    }
                }

                ActivePanel.VOICE -> {
                    VoiceTypingPanel(
                        theme = theme,
                        voiceState = voiceState,
                        voiceCapability = voiceCapability,
                        selectedVoiceLanguage = settings.voiceLanguageCode,
                        heightDp = bodyHeight,
                        onStartVoice = onStartVoice,
                        onStopVoice = onStopVoice,
                        onCancelVoice = onCancelVoice,
                        onInsertText = onInsertVoiceText,
                        onSelectVoiceLanguage = onSelectVoiceLanguage,
                        onRequestMicPermission = onRequestMicPermission,
                        onClose = {
                            onCancelVoice()
                            onTogglePanel(ActivePanel.KEYS)
                        }
                    )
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
                        canUndo = uiState.canUndo,
                        canRedo = uiState.canRedo,
                        heightDp = bodyHeight,
                        onCursorLeft = onCursorLeft,
                        onCursorRight = onCursorRight,
                        onSelectAll = onSelectAll,
                        onCopy = onCopy,
                        onCut = onCut,
                        onPaste = onPasteSystem,
                        onUndo = onUndo,
                        onRedo = onRedo,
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

                ActivePanel.GIF_STICKERS -> {
                    GifStickerPanel(
                        theme = theme,
                        supportsGif = uiState.supportsGif,
                        supportsSticker = uiState.supportsSticker,
                        heightDp = bodyHeight,
                        onInsertTextSticker = onEmojiClick,
                        onClose = { onTogglePanel(ActivePanel.KEYS) }
                    )
                }

                ActivePanel.TRANSLATE -> {
                    TranslatePanel(
                        theme = theme,
                        uiState = uiState,
                        heightDp = bodyHeight,
                        onSourceChange = onTranslateSourceChange,
                        onTargetChange = onTranslateTargetChange,
                        onSwapLanguages = onSwapTranslateLanguages,
                        onInputChange = onTranslateInputChange,
                        onPullFromEditor = onPullTextForTranslate,
                        onTranslate = onRunTranslate,
                        onInsertText = onInsertTranslatedText,
                        onClose = { onTogglePanel(ActivePanel.KEYS) }
                    )
                }

                ActivePanel.MORE_TOOLS -> {
                    MoreToolsPanel(
                        theme = theme,
                        oneHandedMode = settings.oneHandedMode,
                        heightDp = bodyHeight,
                        onOpenPanel = onTogglePanel,
                        onOpenThemes = onOpenThemes,
                        onOpenSettings = onOpenSettings,
                        onSetOneHandedMode = onSetOneHandedMode,
                        onClose = { onTogglePanel(ActivePanel.KEYS) }
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun KeyboardTopBar(
    theme: KeyboardTheme,
    uiState: KeyboardUiState,
    toolbarItems: List<String>,
    onSuggestionClick: (String) -> Unit,
    onTogglePanel: (ActivePanel) -> Unit,
    onOpenThemes: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val textColor = Color(theme.keyTextColor)
    val accentColor = Color(theme.accentColor)
    val pillBg = Color(theme.specialKeyColor).copy(alpha = theme.keyOpacity)
    val barBg = Color(theme.toolbarColor).copy(alpha = 0.55f)
    val activeItems = toolbarItems.ifEmpty { KeyboardSettings.DEFAULT_TOOLBAR_ITEMS }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(barBg)
            .padding(horizontal = 4.dp),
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
                            fontFamily = LocalKeyboardFontFamily.current,
                            fontWeight = if (idx == 0) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(4.dp))
            ToolbarIconChip(
                icon = Icons.Rounded.Mic,
                contentDescription = "Voice Typing",
                active = false,
                textColor = textColor,
                accentColor = accentColor,
                onClick = { onTogglePanel(ActivePanel.VOICE) }
            )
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
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                activeItems.take(7).forEach { item ->
                    when (item) {
                        "VOICE" -> ToolbarIconChip(
                            icon = Icons.Rounded.Mic,
                            contentDescription = "Voice Typing",
                            active = uiState.activePanel == ActivePanel.VOICE,
                            textColor = textColor,
                            accentColor = accentColor,
                            onClick = { onTogglePanel(ActivePanel.VOICE) }
                        )
                        "EMOJI" -> ToolbarIconChip(
                            icon = Icons.Rounded.SentimentSatisfied,
                            contentDescription = "Emoji",
                            active = uiState.activePanel == ActivePanel.EMOJI,
                            textColor = textColor,
                            accentColor = accentColor,
                            onClick = { onTogglePanel(ActivePanel.EMOJI) }
                        )
                        "GIF" -> ToolbarIconChip(
                            icon = Icons.Rounded.GifBox,
                            contentDescription = "GIF",
                            active = uiState.activePanel == ActivePanel.GIF_STICKERS,
                            textColor = textColor,
                            accentColor = accentColor,
                            onClick = { onTogglePanel(ActivePanel.GIF_STICKERS) }
                        )
                        "STICKER" -> ToolbarIconChip(
                            icon = Icons.Rounded.StickyNote2,
                            contentDescription = "Sticker",
                            active = uiState.activePanel == ActivePanel.GIF_STICKERS,
                            textColor = textColor,
                            accentColor = accentColor,
                            onClick = { onTogglePanel(ActivePanel.GIF_STICKERS) }
                        )
                        "CLIPBOARD" -> ToolbarIconChip(
                            icon = Icons.Rounded.ContentPaste,
                            contentDescription = "Clipboard",
                            active = uiState.activePanel == ActivePanel.CLIPBOARD,
                            textColor = textColor,
                            accentColor = accentColor,
                            onClick = { onTogglePanel(ActivePanel.CLIPBOARD) }
                        )
                        "CURSOR" -> ToolbarIconChip(
                            icon = Icons.Rounded.OpenWith,
                            contentDescription = "Cursor Control",
                            active = uiState.activePanel == ActivePanel.CURSOR_TOOLS,
                            textColor = textColor,
                            accentColor = accentColor,
                            onClick = { onTogglePanel(ActivePanel.CURSOR_TOOLS) }
                        )
                        "LANGUAGES" -> ToolbarIconChip(
                            icon = Icons.Rounded.Language,
                            contentDescription = "Languages",
                            active = uiState.activePanel == ActivePanel.LANGUAGE_PICKER,
                            textColor = textColor,
                            accentColor = accentColor,
                            onClick = { onTogglePanel(ActivePanel.LANGUAGE_PICKER) }
                        )
                        "THEMES" -> ToolbarIconChip(
                            icon = Icons.Rounded.Palette,
                            contentDescription = "Themes",
                            active = false,
                            textColor = textColor,
                            accentColor = accentColor,
                            onClick = onOpenThemes
                        )
                        "TRANSLATE" -> ToolbarIconChip(
                            icon = Icons.Rounded.Translate,
                            contentDescription = "Translate",
                            active = uiState.activePanel == ActivePanel.TRANSLATE,
                            textColor = textColor,
                            accentColor = accentColor,
                            onClick = { onTogglePanel(ActivePanel.TRANSLATE) }
                        )
                        "MORE" -> ToolbarIconChip(
                            icon = Icons.Rounded.GridView,
                            contentDescription = "More Tools",
                            active = uiState.activePanel == ActivePanel.MORE_TOOLS,
                            textColor = textColor,
                            accentColor = accentColor,
                            onClick = { onTogglePanel(ActivePanel.MORE_TOOLS) }
                        )
                        "SETTINGS" -> ToolbarIconChip(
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
    val isLightText = textColor.luminance() > 0.55f
    val chipBg = when {
        active -> accentColor.copy(alpha = 0.28f)
        isLightText -> Color.White.copy(alpha = 0.14f)
        else -> Color.White.copy(alpha = 0.62f)
    }
    val chipBevel = when {
        active -> accentColor.copy(alpha = 0.45f)
        isLightText -> Color.Black.copy(alpha = 0.34f)
        else -> Color(0xFF94A3B8).copy(alpha = 0.38f)
    }
    Box(
        modifier = Modifier
            .size(38.dp)
            .shadow(if (active) 4.dp else 2.dp, CircleShape)
            .clip(CircleShape)
            .background(chipBevel)
            .padding(bottom = 1.6.dp)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        chipBg.copy(alpha = (chipBg.alpha + 0.14f).coerceAtMost(1f)),
                        chipBg
                    )
                )
            )
            .border(
                width = 0.8.dp,
                color = if (active) accentColor.copy(alpha = 0.72f) else Color.White.copy(alpha = if (isLightText) 0.22f else 0.78f),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .testTag("toolbar_${contentDescription.lowercase().replace(' ', '_')}"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) accentColor else textColor.copy(alpha = 0.88f),
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun KeyboardKeyButton(
    key: KeyModel,
    theme: KeyboardTheme,
    uiState: KeyboardUiState,
    settings: KeyboardSettings,
    isCompactRow: Boolean = false,
    modifier: Modifier = Modifier,
    onPress: (String?) -> Unit,
    onBackspaceRepeat: () -> Unit,
    onDeleteWordBackward: () -> Unit,
    onCursorLeft: () -> Unit,
    onCursorRight: () -> Unit,
    onSpaceLongPress: () -> Unit,
    onSpaceSwipeLanguage: (Int) -> Unit,
    onLanguageLongPress: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    var showAlternatesPopup by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    val targetScale = when {
        !isPressed || settings.reducedMotion || settings.performanceMode || !settings.keyPressAnimationEnabled -> 1f
        theme.pressAnimation == KeyPressAnimationStyle.NONE -> 1f
        theme.pressAnimation == KeyPressAnimationStyle.BOUNCE_3D -> (theme.pressedScale - 0.03f).coerceIn(0.84f, 0.98f)
        else -> theme.pressedScale.coerceIn(0.88f, 0.99f)
    }

    val stiffnessScale = (settings.animationSpeedPercent.coerceIn(10, 100) / 50f).coerceIn(0.4f, 2.0f)
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = if (theme.pressAnimation == KeyPressAnimationStyle.BOUNCE_3D) {
            spring(dampingRatio = 0.45f, stiffness = 750f * stiffnessScale)
        } else {
            spring(dampingRatio = 0.7f, stiffness = 900f * stiffnessScale)
        },
        label = "key_scale"
    )

    val isActionKey = key.type != KeyType.CHARACTER && key.type != KeyType.SPACE
    val isEnter = key.type == KeyType.ENTER
    val isSpace = key.type == KeyType.SPACE
    val isActiveShift = key.type == KeyType.SHIFT && (uiState.shifted || uiState.capsLock)
    val keyOverride = remember(theme.perKeyOverrides, key.type, key.label) {
        resolveKeyOverrideFor(theme.perKeyOverrides, key.type.name, key.label)
    }

    val effectiveAlpha = if (theme.keyBgBlendMode && !isEnter && !isSpace && keyOverride?.backgroundColor == null) {
        theme.keyOpacity.coerceIn(0.20f, 0.72f)
    } else {
        theme.keyOpacity
    }

    val unpressedColor = when {
        keyOverride?.backgroundColor != null -> Color(keyOverride.backgroundColor)
        isSpace && theme.spacebarBgColor != null -> Color(theme.spacebarBgColor)
        isEnter -> Color(theme.accentColor)
        isActiveShift -> Color(theme.accentColor).copy(alpha = 0.35f)
        isActionKey -> Color(theme.specialKeyColor).copy(alpha = effectiveAlpha)
        else -> Color(theme.keyColor).copy(alpha = effectiveAlpha)
    }
    val secondaryGradColor = when {
        keyOverride?.secondaryColor != null -> Color(keyOverride.secondaryColor)
        keyOverride?.backgroundColor != null -> Color(keyOverride.backgroundColor)
        isSpace && theme.spacebarBgColor != null -> Color(theme.spacebarBgColor)
        isEnter -> Color(theme.accentColor)
        isActiveShift -> Color(theme.accentColor).copy(alpha = 0.28f)
        isActionKey -> Color(theme.specialKeyColor).copy(alpha = (effectiveAlpha - 0.06f).coerceAtLeast(0.20f))
        else -> Color(theme.keySecondaryColor).copy(alpha = effectiveAlpha)
    }
    val pressedTintAlpha = when (theme.pressAnimation) {
        KeyPressAnimationStyle.NEON_PULSE -> 0.78f
        KeyPressAnimationStyle.GLOW_FLASH -> 0.62f
        else -> 0.38f
    }
    val baseColor = if (isPressed && !isEnter) {
        Color(theme.pressedKeyColor).copy(alpha = pressedTintAlpha)
    } else {
        unpressedColor
    }

    val textColor = when {
        keyOverride?.textColor != null -> Color(keyOverride.textColor)
        isEnter -> Color.White
        isActiveShift -> Color(theme.accentColor)
        else -> Color(theme.keyTextColor)
    }
    val secTextColor = Color(theme.secondaryLabelColor)

    val effectiveCornerRadius = keyOverride?.cornerRadiusDp ?: theme.cornerRadiusDp
    val cornerShape: Shape = resolveKeyShape(
        style = theme.keyShape,
        cornerRadiusDp = effectiveCornerRadius,
        isSpaceKey = isSpace
    )

    val shadowDp = if (settings.performanceMode || !settings.keyShadowEnabled) 0.dp else {
        val boost = if (theme.keyShape == KeyShapeStyle.TACTILE_BEVEL) 1.35f else 1f
        (theme.shadowIntensity * 5f * boost).dp
    }

    val resolvedFontWeight = when (theme.fontWeight) {
        ThemeFontWeight.NORMAL -> FontWeight.Normal
        ThemeFontWeight.MEDIUM -> FontWeight.Medium
        ThemeFontWeight.SEMIBOLD -> FontWeight.SemiBold
    }

    val effectiveBorderWidth = keyOverride?.borderWidthDp ?: theme.keyBorderWidthDp
    val borderStrokeWidth = when {
        settings.highContrastMode -> 1.4.dp
        isPressed && theme.pressAnimation == KeyPressAnimationStyle.NEON_PULSE -> (effectiveBorderWidth + 0.9f).dp
        theme.keyShape == KeyShapeStyle.TACTILE_BEVEL -> (effectiveBorderWidth + 0.35f).dp
        else -> effectiveBorderWidth.coerceAtLeast(0.4f).dp
    }
    val context = LocalContext.current
    val keyBgFile = remember(keyOverride?.backgroundImagePath, theme.keyBackgroundImagePath) {
        (keyOverride?.backgroundImagePath ?: theme.keyBackgroundImagePath)
            ?.takeIf { it.isNotBlank() }
            ?.let { File(it) }
            ?.takeIf { it.exists() }
    }
    val effectiveGloss = if (settings.performanceMode) 0f else (keyOverride?.glossIntensity ?: theme.keyGlossIntensity)

    val gestureModifier = when (key.type) {
        // Gboard behavior: Spacebar horizontal drag = smooth cursor trackpad; long-press = language picker
        KeyType.SPACE -> Modifier.pointerInput(key, settings.longPressDurationMs, settings.vibrationEnabled) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                isPressed = true
                var lastStepX = down.position.x
                var totalMoved = 0f
                var cursorMoved = false
                var longPressed = false
                val stepPx = 26f
                val longPressJob = scope.launch {
                    delay(settings.longPressDurationMs.toLong())
                    if (!cursorMoved) {
                        longPressed = true
                        isPressed = false
                        onSpaceLongPress()
                    }
                }
                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) break
                    val dxFromStep = change.position.x - lastStepX
                    totalMoved += abs(dxFromStep)
                    if (!longPressed && abs(dxFromStep) >= stepPx) {
                        cursorMoved = true
                        longPressJob.cancel()
                        val steps = (dxFromStep / stepPx).toInt()
                        if (steps != 0) {
                            repeat(abs(steps).coerceAtMost(4)) {
                                if (steps > 0) onCursorRight() else onCursorLeft()
                            }
                            if (settings.vibrationEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            lastStepX += steps * stepPx
                            change.consume()
                        }
                    } else if (!cursorMoved && totalMoved > 20f) {
                        longPressJob.cancel()
                    }
                }
                longPressJob.cancel()
                isPressed = false
                if (!cursorMoved && !longPressed) {
                    onPress(null)
                }
            }
        }
        // Gboard behavior: Backspace swipe-left = delete word; hold = accelerating delete repeat
        KeyType.BACKSPACE -> Modifier.pointerInput(key, settings.longPressDurationMs, settings.vibrationEnabled) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                isPressed = true
                val startX = down.position.x
                var deletedWord = false
                var repeatCount = 0
                val repeatJob = scope.launch {
                    delay(settings.longPressDurationMs.toLong())
                    while (!deletedWord) {
                        onBackspaceRepeat()
                        repeatCount++
                        val nextDelay = when {
                            repeatCount > 16 -> 32L
                            repeatCount > 8 -> 48L
                            else -> 72L
                        }
                        delay(nextDelay)
                    }
                }
                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) break
                    val dx = change.position.x - startX
                    if (dx <= -56f && !deletedWord) {
                        deletedWord = true
                        repeatJob.cancel()
                        onDeleteWordBackward()
                        if (settings.vibrationEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        change.consume()
                    }
                }
                repeatJob.cancel()
                isPressed = false
                if (!deletedWord && repeatCount == 0) {
                    onPress(null)
                }
            }
        }
        // Snappy zero-lag frame-0 press feedback & crisp long-press alternates popup for all other keys
        else -> Modifier.pointerInput(key, uiState.mode, uiState.shifted, settings.longPressDurationMs) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                isPressed = true
                var longPressed = false
                val longPressJob = scope.launch {
                    delay(settings.longPressDurationMs.toLong())
                    when {
                        key.longPressOptions.isNotEmpty() -> {
                            longPressed = true
                            isPressed = false
                            showAlternatesPopup = true
                        }
                        key.type == KeyType.LANGUAGE_SWITCH -> {
                            longPressed = true
                            isPressed = false
                            onLanguageLongPress()
                        }
                    }
                }
                var cancelled = false
                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) break
                    if (abs(change.position.x - down.position.x) > size.width * 1.4f ||
                        abs(change.position.y - down.position.y) > size.height * 1.6f
                    ) {
                        cancelled = true
                        break
                    }
                }
                longPressJob.cancel()
                isPressed = false
                if (!cancelled && !longPressed && !showAlternatesPopup) {
                    onPress(null)
                }
            }
        }
    }

    val isLightKeycap = unpressedColor.luminance() > 0.55f
    val bottomBevelLipDp = if (settings.performanceMode || !settings.keyShadowEnabled) 0.dp else {
        theme.keyDepth3dDp.coerceIn(0f, 6f).dp
    }
    val activeLipDp = if (isPressed) 0.dp else bottomBevelLipDp
    val pressOffsetY = if (isPressed && !settings.reducedMotion && !settings.performanceMode && settings.keyPressAnimationEnabled) {
        (bottomBevelLipDp.value * 1.35f).coerceIn(2.0f, 5.5f)
    } else {
        0f
    }
    val resolvedBorderColor = Color(keyOverride?.borderColor ?: theme.keyBorderColor)
    val bevelLipColor = when {
        isPressed || !settings.keyShadowEnabled || settings.performanceMode || bottomBevelLipDp <= 0.dp -> Color.Transparent
        else -> computeKeycapBevelColor(
            faceColor = unpressedColor,
            borderOverride = keyOverride?.borderColor?.let { Color(it) },
            isEnter = isEnter,
            shadowIntensity = theme.shadowIntensity
        )
    }
    val pressGlowColor = Color(theme.pressedKeyColor)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale * theme.keyWidthScale.coerceIn(0.84f, 1.06f)
                scaleY = scale * theme.keyHeightScale.coerceIn(0.80f, 1.06f)
                translationY = pressOffsetY
            }
            .shadow(
                elevation = if (isPressed) (if (theme.pressAnimation == KeyPressAnimationStyle.GLOW_FLASH || theme.pressAnimation == KeyPressAnimationStyle.NEON_PULSE) 8.dp else 1.dp) else shadowDp,
                shape = cornerShape,
                ambientColor = if (isPressed) pressGlowColor.copy(alpha = 0.55f) else if (isLightKeycap) Color(0xFF475569).copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.44f),
                spotColor = if (isPressed) pressGlowColor.copy(alpha = 0.65f) else if (isLightKeycap) Color(0xFF334155).copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.56f)
            )
            .clip(cornerShape)
            .background(bevelLipColor)
            .padding(bottom = activeLipDp)
            .clip(cornerShape)
            .background(
                Brush.verticalGradient(
                    colors = if (isPressed && !isEnter) {
                        listOf(
                            baseColor.copy(alpha = (baseColor.alpha + 0.14f).coerceAtMost(1f)),
                            baseColor
                        )
                    } else if (theme.isGlassEnabled && !settings.performanceMode) {
                        listOf(
                            unpressedColor.copy(alpha = (unpressedColor.alpha + 0.12f).coerceAtMost(1f)),
                            unpressedColor,
                            secondaryGradColor
                        )
                    } else {
                        listOf(
                            unpressedColor,
                            secondaryGradColor
                        )
                    }
                )
            )
            .border(
                width = if (isPressed) (borderStrokeWidth + 0.6.dp) else borderStrokeWidth,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        when {
                            settings.highContrastMode -> Color.White.copy(alpha = 0.65f)
                            isPressed -> pressGlowColor.copy(alpha = 0.92f)
                            keyOverride?.borderColor != null -> resolvedBorderColor
                            isLightKeycap -> Color.White.copy(alpha = 0.94f)
                            else -> Color.White.copy(alpha = 0.36f)
                        },
                        when {
                            isPressed -> Color(theme.accentColor).copy(alpha = 0.85f)
                            keyOverride?.borderColor != null -> resolvedBorderColor
                            theme.keyShape == KeyShapeStyle.TACTILE_BEVEL -> resolvedBorderColor.copy(alpha = 0.88f)
                            else -> resolvedBorderColor.copy(alpha = if (isLightKeycap) 0.82f else 0.62f)
                        }
                    )
                ),
                shape = cornerShape
            )
            .then(gestureModifier)
            .testTag("key_${key.label}"),
        contentAlignment = Alignment.Center
    ) {
        if (keyBgFile != null && !settings.performanceMode) {
            val keyReq = remember(keyBgFile) {
                ImageRequest.Builder(context)
                    .data(keyBgFile)
                    .size(256, 256)
                    .allowRgb565(false)
                    .crossfade(false)
                    .build()
            }
            AsyncImage(
                model = keyReq,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = theme.keyOpacity.coerceIn(0.35f, 1f) }
            )
        }
        if (!settings.performanceMode && (effectiveGloss > 0.02f || isPressed)) {
            EmbossedKeycapOverlay(
                intensity = effectiveGloss,
                isLightKey = isLightKeycap && !isEnter,
                isPressed = isPressed,
                accentColor = pressGlowColor,
                modifier = Modifier.matchParentSize()
            )
        }
        if (isSpace && !settings.performanceMode && theme.decorations.any { it.layer == DecorationLayer.SPACEBAR }) {
            ThemeDecorationsOverlay(
                decorations = theme.decorations,
                layer = DecorationLayer.SPACEBAR,
                editable = false,
                isMiniPreview = false,
                baseStickerSizeDp = 28.dp,
                modifier = Modifier.matchParentSize()
            )
        }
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
                        text = KeyboardLayout.formatKeyDisplayLabel(key.label),
                        color = Color(theme.keyTextColor),
                        fontSize = (theme.fontSizeSp + 6f).sp,
                        fontFamily = LocalKeyboardFontFamily.current,
                        fontWeight = resolvedFontWeight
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
                                fontFamily = LocalKeyboardFontFamily.current
                            )
                        }
                    }
                }
            }
        }

        val hintText = key.hintLabel.orEmpty()
        val isDigitHint = hintText.length == 1 && hintText[0] in '0'..'9'
        val isDigitKey = key.label.length == 1 && (key.label[0] in '0'..'9' || key.label[0] in '၀'..'၉')
        val hideRedundantDigitHint = isDigitHint && (isDigitKey || settings.numberRowEnabled)
        val showHint = settings.secondaryLabelsEnabled &&
            hintText.isNotEmpty() &&
            key.type == KeyType.CHARACTER &&
            !hideRedundantDigitHint
        if (showHint) {
            Text(
                text = hintText,
                color = secTextColor.copy(alpha = if (settings.highContrastMode) 0.78f else 0.36f),
                fontSize = settings.secondaryLabelSizeSp.coerceAtMost(8.0f).sp,
                lineHeight = 8.5.sp,
                fontFamily = LocalKeyboardFontFamily.current,
                maxLines = 1,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 1.5.dp, end = 3.dp)
            )
        }

        when (key.type) {
            KeyType.BACKSPACE -> Icon(
                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = "Backspace",
                tint = textColor,
                modifier = Modifier.size(20.dp)
            )
            KeyType.SHIFT -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = when {
                        uiState.capsLock -> Icons.Rounded.KeyboardCapslock
                        uiState.shifted -> Icons.Rounded.ArrowUpward
                        else -> Icons.Rounded.KeyboardArrowUp
                    },
                    contentDescription = if (uiState.capsLock) "Caps Lock" else "Shift",
                    tint = textColor,
                    modifier = Modifier.size(22.dp)
                )
                if (uiState.capsLock) {
                    Spacer(modifier = Modifier.height(1.dp))
                    Box(
                        modifier = Modifier
                            .width(14.dp)
                            .height(2.2.dp)
                            .clip(CircleShape)
                            .background(Color(theme.accentColor))
                    )
                }
            }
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
                        fontFamily = LocalKeyboardFontFamily.current,
                        maxLines = 1
                    )
                }
            }
            KeyType.SPACE -> Text(
                text = if (settings.showLanguageOnSpacebar) key.label else "",
                color = textColor.copy(alpha = 0.90f),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = LocalKeyboardFontFamily.current,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            KeyType.MODE_SWITCH, KeyType.KANA_TOGGLE -> Text(
                text = key.label,
                color = textColor,
                fontSize = if (key.label.length > 4) 11.sp else 13.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = LocalKeyboardFontFamily.current,
                maxLines = 1
            )
            else -> {
                val displayText = KeyboardLayout.formatKeyDisplayLabel(key.label)
                val isMyanmarMark = displayText != key.label
                val baseFontSize = if (isCompactRow) {
                    (theme.fontSizeSp * 0.86f).coerceIn(13f, 17f)
                } else {
                    theme.fontSizeSp
                }
                val resolvedFontSize = if (isMyanmarMark) (baseFontSize - 0.5f).coerceAtLeast(12.5f) else baseFontSize
                StyledKeyLabel(
                    text = displayText,
                    color = textColor,
                    fontSize = resolvedFontSize.sp,
                    lineHeight = (resolvedFontSize + 7f).sp,
                    fontFamily = LocalKeyboardFontFamily.current,
                    fontWeight = resolvedFontWeight,
                    textEffect = if (settings.performanceMode) com.magway.keyboard.theme.TextEffectConfig() else theme.textEffect,
                    textAlign = TextAlign.Center,
                    modifier = when {
                        showHint && isCompactRow -> Modifier.padding(top = 1.dp)
                        showHint -> Modifier.padding(top = 2.dp)
                        isMyanmarMark -> Modifier.padding(bottom = 1.dp)
                        else -> Modifier
                    }
                )
            }
        }
    }
}

@Composable
private fun VoiceTypingPanel(
    theme: KeyboardTheme,
    voiceState: VoiceState,
    voiceCapability: VoiceCapabilityInfo,
    selectedVoiceLanguage: String,
    heightDp: androidx.compose.ui.unit.Dp,
    onStartVoice: () -> Unit,
    onStopVoice: () -> Unit,
    onCancelVoice: () -> Unit,
    onInsertText: (String) -> Unit,
    onSelectVoiceLanguage: (String) -> Unit,
    onRequestMicPermission: () -> Unit,
    onClose: () -> Unit
) {
    val textColor = Color(theme.keyTextColor)
    val accent = Color(theme.accentColor)
    val cardBg = Color(theme.keyColor).copy(alpha = theme.keyOpacity)
    var draftText by remember(voiceState) {
        mutableStateOf(
            when (voiceState) {
                is VoiceState.Result -> voiceState.text
                is VoiceState.Listening -> voiceState.partialText
                is VoiceState.Processing -> voiceState.partialText
                else -> ""
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = "Voice",
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "မြန်မာအသံဖြင့် စာရိုက်ခြင်း",
                    color = textColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = LocalKeyboardFontFamily.current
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
                    contentDescription = "Close Voice Panel",
                    tint = textColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            VoiceTypingManager.supportedVoiceLanguages.forEach { opt ->
                val active = opt.tag == selectedVoiceLanguage
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) accent.copy(alpha = 0.25f) else cardBg)
                        .border(
                            width = 0.8.dp,
                            color = if (active) accent else Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelectVoiceLanguage(opt.tag) }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = opt.shortLabel,
                        color = if (active) accent else textColor,
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        fontFamily = LocalKeyboardFontFamily.current
                    )
                }
            }
        }

        val statusHint = when {
            !voiceCapability.isRecognitionAvailable -> "Speech service မတွေ့ပါ (Google Speech Services လိုအပ်သည်)"
            voiceCapability.isOnDeviceAvailable -> "On-device & Online Speech Recognition ရရှိနိုင်သည်"
            voiceCapability.isNetworkConnected -> "Online Speech Recognition (System Service)"
            else -> "အင်တာနက်မရှိပါ — Offline Myanmar model မပါဝင်ပါ"
        }
        Text(
            text = statusHint,
            color = textColor.copy(alpha = 0.68f),
            fontSize = 10.5.sp,
            fontFamily = LocalKeyboardFontFamily.current,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(cardBg)
                .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                .padding(10.dp)
        ) {
            when (voiceState) {
                is VoiceState.PermissionRequired -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "အသံဖြင့် စာရိုက်ရန် မိုက်ခရိုဖုန်း ခွင့်ပြုချက် လိုအပ်ပါသည်",
                            color = textColor,
                            fontSize = 12.sp,
                            fontFamily = LocalKeyboardFontFamily.current,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(accent)
                                .clickable(onClick = onRequestMicPermission)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "မိုက်ခွင့်ပြုချက် ပေးမည်",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = LocalKeyboardFontFamily.current
                            )
                        }
                    }
                }
                is VoiceState.Unavailable -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MicOff,
                            contentDescription = "Unavailable",
                            tint = textColor.copy(alpha = 0.6f),
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = voiceState.reason,
                            color = textColor.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            fontFamily = LocalKeyboardFontFamily.current,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                is VoiceState.Listening -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "နားထောင်နေပါသည် — စကားပြောပါ...",
                                color = accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = LocalKeyboardFontFamily.current
                            )
                            LinearProgressIndicator(
                                progress = { voiceState.rmsDb.coerceIn(0.08f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = accent,
                                trackColor = textColor.copy(alpha = 0.14f)
                            )
                            if (voiceState.partialText.isNotBlank()) {
                                Text(
                                    text = voiceState.partialText,
                                    color = textColor,
                                    fontSize = 13.sp,
                                    fontFamily = LocalKeyboardFontFamily.current,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(theme.specialKeyColor))
                                    .clickable(onClick = onCancelVoice)
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "ပယ်ဖျက်", color = textColor, fontSize = 12.sp, fontFamily = LocalKeyboardFontFamily.current)
                            }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(accent)
                                    .clickable(onClick = onStopVoice)
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Stop, contentDescription = "Stop", tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "ရပ်မည်", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, fontFamily = LocalKeyboardFontFamily.current)
                            }
                        }
                    }
                }
                is VoiceState.Processing -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "အသံကို စာသားအဖြစ် ပြောင်းလဲနေပါသည်...",
                            color = accent,
                            fontSize = 12.sp,
                            fontFamily = LocalKeyboardFontFamily.current
                        )
                        if (voiceState.partialText.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = voiceState.partialText,
                                color = textColor,
                                fontSize = 13.sp,
                                fontFamily = LocalKeyboardFontFamily.current,
                                maxLines = 2
                            )
                        }
                    }
                }
                is VoiceState.Result -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = draftText,
                            color = textColor,
                            fontSize = 14.sp,
                            fontFamily = LocalKeyboardFontFamily.current,
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf("၊", "။", " ").forEach { punct ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(theme.specialKeyColor))
                                        .clickable { draftText += punct }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (punct == " ") "Space" else punct,
                                        color = textColor,
                                        fontSize = 12.sp,
                                        fontFamily = LocalKeyboardFontFamily.current
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(theme.specialKeyColor))
                                    .clickable(onClick = onStartVoice)
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Retry", tint = textColor, modifier = Modifier.size(16.dp))
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(accent)
                                    .clickable { onInsertText(draftText) }
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = "Insert", tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "ထည့်သွင်းမည်", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, fontFamily = LocalKeyboardFontFamily.current)
                            }
                        }
                    }
                }
                is VoiceState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = voiceState.message,
                            color = textColor.copy(alpha = 0.88f),
                            fontSize = 12.sp,
                            fontFamily = LocalKeyboardFontFamily.current,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(accent)
                                    .clickable(onClick = onStartVoice)
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                            ) {
                                Text(text = "ထပ်မံပြောမည်", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, fontFamily = LocalKeyboardFontFamily.current)
                            }
                        }
                    }
                }
                VoiceState.Idle -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(accent)
                                .clickable(onClick = onStartVoice)
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Mic, contentDescription = "Start Voice", tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "စတင်ပြောမည်",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = LocalKeyboardFontFamily.current
                            )
                        }
                    }
                }
            }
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
                fontFamily = LocalKeyboardFontFamily.current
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
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) accent.copy(alpha = 0.22f)
                                else textColor.copy(alpha = 0.08f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = lang.flag,
                            fontSize = 18.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lang.nativeName,
                            color = textColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = LocalKeyboardFontFamily.current
                        )
                        Text(
                            text = lang.scriptLabel,
                            color = textColor.copy(alpha = 0.72f),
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
                            EmojiCategory.PEOPLE -> Icons.Rounded.Groups
                            EmojiCategory.ANIMALS_NATURE -> Icons.Rounded.LocalFlorist
                            EmojiCategory.FOOD_DRINK -> Icons.Rounded.Restaurant
                            EmojiCategory.TRAVEL_PLACES -> Icons.Rounded.DirectionsCar
                            EmojiCategory.ACTIVITIES -> Icons.Rounded.SportsEsports
                            EmojiCategory.OBJECTS -> Icons.Rounded.Category
                            EmojiCategory.SYMBOLS -> Icons.Rounded.Tag
                            EmojiCategory.FLAGS -> Icons.Rounded.Flag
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
                                fontFamily = LocalKeyboardFontFamily.current,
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
                fontFamily = LocalKeyboardFontFamily.current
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
                            fontFamily = LocalKeyboardFontFamily.current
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
                        fontFamily = LocalKeyboardFontFamily.current,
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
                        fontFamily = LocalKeyboardFontFamily.current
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
                            fontFamily = LocalKeyboardFontFamily.current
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
                        fontFamily = LocalKeyboardFontFamily.current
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
                                fontFamily = LocalKeyboardFontFamily.current,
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
    canUndo: Boolean,
    canRedo: Boolean,
    heightDp: androidx.compose.ui.unit.Dp,
    onCursorLeft: () -> Unit,
    onCursorRight: () -> Unit,
    onSelectAll: () -> Unit,
    onCopy: () -> Unit,
    onCut: () -> Unit,
    onPaste: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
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
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Cursor & Edit Tools",
                color = textColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = LocalKeyboardFontFamily.current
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
                    fontFamily = LocalKeyboardFontFamily.current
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
                label = "Undo",
                icon = Icons.AutoMirrored.Rounded.Undo,
                bg = cardBg,
                textColor = if (canUndo) textColor else textColor.copy(alpha = 0.35f),
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { if (canUndo) onUndo() }
            )
            ToolActionTile(
                label = "Redo",
                icon = Icons.AutoMirrored.Rounded.Redo,
                bg = cardBg,
                textColor = if (canRedo) textColor else textColor.copy(alpha = 0.35f),
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { if (canRedo) onRedo() }
            )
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
        Icon(imageVector = icon, contentDescription = label, tint = textColor, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = textColor,
            fontSize = 10.5.sp,
            fontFamily = LocalKeyboardFontFamily.current,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun OneHandedRail(
    isLeftDock: Boolean,
    iconColor: Color,
    surfaceColor: Color,
    onExpand: () -> Unit,
    onSwapSide: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(surfaceColor)
            .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        IconButton(
            onClick = onExpand,
            modifier = Modifier.testTag("one_handed_expand_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.OpenInFull,
                contentDescription = "Exit one-handed mode",
                tint = iconColor,
                modifier = Modifier.size(22.dp)
            )
        }
        IconButton(
            onClick = onSwapSide,
            modifier = Modifier.testTag("one_handed_swap_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.SwapHoriz,
                contentDescription = if (isLeftDock) "Move keyboard to right" else "Move keyboard to left",
                tint = iconColor,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun GifStickerPanel(
    theme: KeyboardTheme,
    supportsGif: Boolean,
    supportsSticker: Boolean,
    heightDp: androidx.compose.ui.unit.Dp,
    onInsertTextSticker: (String) -> Unit,
    onClose: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = GIF, 1 = Sticker
    val textColor = Color(theme.keyTextColor)
    val accent = Color(theme.accentColor)
    val cardBg = Color(theme.keyColor).copy(alpha = theme.keyOpacity)

    val offlineStickers = remember {
        listOf(
            "မင်္ဂလာပါ 🙏", "ကျေးဇူးတင်ပါတယ် ✨", "ကောင်းသောနေ့ပါ ☀️", "အရမ်းကောင်းတယ် 👍",
            "(づ｡◕‿‿◕｡)づ", "ヾ(≧▽≦*)o", "(｡♥‿♥｡)", "＼(＾O＾)／",
            "သာဓု သာဓု 🙏", "ဂုဏ်ယူပါတယ် 🎉", "အိပ်တော့မယ် 😴", "ချစ်တယ် ❤️"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(0 to "GIF", 1 to "Stickers").forEach { (idx, label) ->
                val active = selectedTab == idx
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) accent.copy(alpha = 0.28f) else cardBg)
                        .border(
                            0.8.dp,
                            if (active) accent else textColor.copy(alpha = 0.14f),
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { selectedTab = idx }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = label,
                        color = if (active) accent else textColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Rounded.Keyboard,
                    contentDescription = "Back to Keyboard",
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (selectedTab == 0) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(cardBg)
                    .border(0.8.dp, textColor.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.GifBox,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (supportsGif) {
                        "GIFs require internet access (Offline Mode)"
                    } else {
                        "This text field does not accept GIF media"
                    },
                    color = textColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "MAGWAY KEYBOARD has zero INTERNET permission to protect your privacy. Switch to Stickers tab for offline text stickers.",
                    color = textColor.copy(alpha = 0.72f),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (supportsSticker) {
                        "Offline Text Stickers • Media supported in this app"
                    } else {
                        "Offline Text Stickers • Works in all apps"
                    },
                    color = textColor.copy(alpha = 0.72f),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(offlineStickers) { sticker ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(cardBg)
                                .border(0.8.dp, textColor.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                                .clickable { onInsertTextSticker(sticker) }
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = sticker,
                                color = textColor,
                                fontSize = 13.sp,
                                fontFamily = LocalKeyboardFontFamily.current,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TranslatePanel(
    theme: KeyboardTheme,
    uiState: KeyboardUiState,
    heightDp: androidx.compose.ui.unit.Dp,
    onSourceChange: (String) -> Unit,
    onTargetChange: (String) -> Unit,
    onSwapLanguages: () -> Unit,
    onInputChange: (String) -> Unit,
    onPullFromEditor: () -> Unit,
    onTranslate: () -> Unit,
    onInsertText: (String) -> Unit,
    onClose: () -> Unit
) {
    val textColor = Color(theme.keyTextColor)
    val accent = Color(theme.accentColor)
    val cardBg = Color(theme.keyColor).copy(alpha = theme.keyOpacity.coerceIn(0.65f, 1f))
    val fontFamily = LocalKeyboardFontFamily.current
    val srcLang = remember(uiState.translateSourceLang) { TranslatorService.findLanguage(uiState.translateSourceLang) }
    val dstLang = remember(uiState.translateTargetLang) { TranslatorService.findLanguage(uiState.translateTargetLang) }
    val phrases = remember { TranslatorService.offlinePhrases.take(8) }

    var pickingSide by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Header: Source Flag <-> Swap <-> Target Flag | Close
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (pickingSide == "src") accent.copy(alpha = 0.22f) else cardBg)
                    .border(
                        width = if (pickingSide == "src") 1.2.dp else 0.8.dp,
                        color = if (pickingSide == "src") accent else textColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { pickingSide = if (pickingSide == "src") null else "src" }
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(text = srcLang.flag, fontSize = 15.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = srcLang.label,
                    color = textColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = fontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onSwapLanguages,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapHoriz,
                    contentDescription = "Swap languages",
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (pickingSide == "dst") accent.copy(alpha = 0.22f) else cardBg)
                    .border(
                        width = if (pickingSide == "dst") 1.2.dp else 0.8.dp,
                        color = if (pickingSide == "dst") accent else textColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { pickingSide = if (pickingSide == "dst") null else "dst" }
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(text = dstLang.flag, fontSize = 15.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = dstLang.label,
                    color = textColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = fontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onClose,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Keyboard,
                    contentDescription = "Back to Keyboard",
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (pickingSide != null) {
            val langList = if (pickingSide == "src") {
                TranslatorService.supportedLanguages
            } else {
                TranslatorService.targetLanguages
            }
            val selectedCode = if (pickingSide == "src") uiState.translateSourceLang else uiState.translateTargetLang
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(langList) { item ->
                    val isSelected = item.code == selectedCode
                    Row(
                        modifier = Modifier
                            .height(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) accent else cardBg)
                            .border(0.8.dp, textColor.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                            .clickable {
                                if (pickingSide == "src") onSourceChange(item.code)
                                else onTargetChange(item.code)
                                pickingSide = null
                            }
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(text = item.flag, fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = item.shortCode,
                            color = if (isSelected) Color.White else textColor,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        } else {
            // Input row: editable box + Pull text button + Translate action
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(cardBg)
                        .border(0.9.dp, textColor.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (uiState.translateInput.isEmpty()) {
                        Text(
                            text = "ဘာသာပြန်ရန် စာသားရိုက်ထည့်ပါ...",
                            color = textColor.copy(alpha = 0.48f),
                            fontSize = 12.sp,
                            fontFamily = fontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = uiState.translateInput,
                        onValueChange = onInputChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = textColor,
                            fontSize = 13.sp,
                            fontFamily = fontFamily
                        ),
                        cursorBrush = SolidColor(accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("translate_input_field")
                    )
                }

                Box(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(cardBg)
                        .border(0.9.dp, textColor.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
                        .clickable { onPullFromEditor() }
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentPaste,
                        contentDescription = "Pull typed text",
                        tint = textColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent)
                        .clickable(enabled = !uiState.translateLoading) { onTranslate() }
                        .padding(horizontal = 14.dp)
                        .testTag("translate_run_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.translateLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Text(
                            text = "ပြန်မည်",
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily
                        )
                    }
                }
            }

            when {
                uiState.translateError != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFD97706).copy(alpha = 0.15f))
                            .border(0.8.dp, Color(0xFFD97706).copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = uiState.translateError,
                            color = textColor,
                            fontSize = 11.5.sp,
                            fontFamily = fontFamily
                        )
                    }
                }
                uiState.translateOutput.isNotEmpty() -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.copy(alpha = 0.14f))
                            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiState.translateOutput,
                                color = textColor,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = fontFamily,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (uiState.translateIsOfflineFallback) {
                                Text(
                                    text = "Offline Phrase Match",
                                    color = textColor.copy(alpha = 0.65f),
                                    fontSize = 10.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(accent)
                                .clickable { onInsertText(uiState.translateOutput) }
                                .padding(horizontal = 12.dp)
                                .testTag("translate_insert_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "ထည့်မည်",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = fontFamily
                            )
                        }
                    }
                }
            }

            Text(
                text = "အသုံးများသော စကားစုများ (Quick Phrases)",
                color = textColor.copy(alpha = 0.68f),
                fontSize = 10.5.sp,
                fontFamily = fontFamily
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                items(phrases) { (en, my) ->
                    val displayPrimary = if (uiState.translateTargetLang == "my") my else en
                    val displaySecondary = if (uiState.translateTargetLang == "my") en else my
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(cardBg)
                            .border(0.7.dp, textColor.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                            .clickable { onInsertText(displayPrimary) }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = displayPrimary,
                            color = textColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = fontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = displaySecondary,
                            color = textColor.copy(alpha = 0.62f),
                            fontSize = 10.sp,
                            fontFamily = fontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreToolsPanel(
    theme: KeyboardTheme,
    oneHandedMode: String,
    heightDp: androidx.compose.ui.unit.Dp,
    onOpenPanel: (ActivePanel) -> Unit,
    onOpenThemes: () -> Unit,
    onOpenSettings: () -> Unit,
    onSetOneHandedMode: (String) -> Unit,
    onClose: () -> Unit
) {
    val textColor = Color(theme.keyTextColor)
    val accent = Color(theme.accentColor)
    val cardBg = Color(theme.keyColor).copy(alpha = theme.keyOpacity)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.GridView, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "More Tools • ကိရိယာများ",
                color = textColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = LocalKeyboardFontFamily.current,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Rounded.Keyboard,
                    contentDescription = "Back to Keyboard",
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ToolActionTile("GIF", Icons.Rounded.GifBox, cardBg, textColor, Modifier.weight(1f).fillMaxHeight()) {
                onOpenPanel(ActivePanel.GIF_STICKERS)
            }
            ToolActionTile("Stickers", Icons.Rounded.StickyNote2, cardBg, textColor, Modifier.weight(1f).fillMaxHeight()) {
                onOpenPanel(ActivePanel.GIF_STICKERS)
            }
            ToolActionTile("Translate", Icons.Rounded.Translate, cardBg, textColor, Modifier.weight(1f).fillMaxHeight()) {
                onOpenPanel(ActivePanel.TRANSLATE)
            }
            ToolActionTile("Cursor", Icons.Rounded.OpenWith, cardBg, textColor, Modifier.weight(1f).fillMaxHeight()) {
                onOpenPanel(ActivePanel.CURSOR_TOOLS)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val nextOneHand = when (oneHandedMode) {
                "OFF" -> "LEFT"
                "LEFT" -> "RIGHT"
                else -> "OFF"
            }
            val oneHandLabel = when (oneHandedMode) {
                "LEFT" -> "Left Mode"
                "RIGHT" -> "Right Mode"
                else -> "One-Hand"
            }
            ToolActionTile(oneHandLabel, Icons.Rounded.SwapHoriz, cardBg, textColor, Modifier.weight(1f).fillMaxHeight()) {
                onSetOneHandedMode(nextOneHand)
            }
            ToolActionTile("Themes", Icons.Rounded.Palette, cardBg, textColor, Modifier.weight(1f).fillMaxHeight(), onOpenThemes)
            ToolActionTile("Clipboard", Icons.Rounded.ContentPaste, cardBg, textColor, Modifier.weight(1f).fillMaxHeight()) {
                onOpenPanel(ActivePanel.CLIPBOARD)
            }
            ToolActionTile("Settings", Icons.Rounded.Settings, accent.copy(alpha = 0.24f), accent, Modifier.weight(1f).fillMaxHeight(), onOpenSettings)
        }
    }
}


