package com.magway.keyboard.keyboard

import android.content.Intent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SpaceBar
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import android.content.res.Configuration
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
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
import com.magway.keyboard.theme.CornerRibbonBowBadge
import com.magway.keyboard.theme.DecorationLayer
import com.magway.keyboard.theme.EmbossedKeyIcon
import com.magway.keyboard.theme.EmbossedKeycapOverlay
import com.magway.keyboard.theme.KeyPressAnimationStyle
import com.magway.keyboard.theme.KeyShapeStyle
import com.magway.keyboard.theme.KeyboardBackdropSurface
import com.magway.keyboard.theme.KeyboardLedMode
import com.magway.keyboard.theme.KeyboardTheme
import com.magway.keyboard.theme.KeycapGlossOverlay
import com.magway.keyboard.theme.LedBackdropOverlay
import com.magway.keyboard.theme.StyledKeyLabel
import com.magway.keyboard.theme.ThemeDecorationsOverlay
import com.magway.keyboard.theme.ThemeFontWeight
import com.magway.keyboard.theme.computeKeycapBevelColor
import com.magway.keyboard.theme.computeLedColorAt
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
import kotlin.math.hypot
import kotlin.math.roundToInt

private data class RegisteredKeyBounds(
    val id: String,
    val key: KeyModel,
    val rowIndex: Int,
    val rootBounds: Rect
)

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
    onGlidePreview: (List<String>) -> Unit = {},
    onCommitGlide: (List<String>) -> Unit = {},
    onAdjustHeight: (Float) -> Unit = {},
    onSelectLedMode: (String) -> Unit = {},
    onCollapseKeyboard: () -> Unit = {},
    modifier: Modifier = Modifier,
    applySystemNavPadding: Boolean = true,
    sessionResetToken: Int = 0
) {
    val activeFontFamily = remember(settings.keyboardFontStyle, settings.customFontPath) {
        resolveKeyboardFontFamily(settings.keyboardFontStyle, settings.customFontPath)
    }
    CompositionLocalProvider(LocalKeyboardFontFamily provides activeFontFamily) {
    val context = LocalContext.current
    val isBudgetDevice = remember(context) { com.magway.keyboard.theme.isLowEndDevice(context) }
    val effectivePerfMode = settings.performanceMode || isBudgetDevice
    val accent = Color(theme.accentColor)
    val keyText = Color(theme.keyTextColor)
    val ledMode = remember(settings.ledMode) { KeyboardLedMode.fromId(settings.ledMode) }
    val ledIntensity = if (effectivePerfMode) settings.ledIntensity * 0.65f else settings.ledIntensity
    val isLightBackdrop = remember(theme.backgroundColor) { Color(theme.backgroundColor).luminance() > 0.5f }
    val shouldAnimateLed = ledMode.isAnimated && !effectivePerfMode && !settings.reducedMotion
    val ledPhaseState = if (shouldAnimateLed) {
        val durationMs = (4200f / settings.ledSpeed.coerceIn(0.4f, 2.0f)).toInt().coerceIn(1400, 9500)
        val transition = rememberInfiniteTransition(label = "kb_led_master")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = durationMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "kb_led_phase"
        )
    } else {
        null
    }
    val ledPhaseProvider: () -> Float = remember(ledPhaseState) {
        { ledPhaseState?.value ?: 0.25f }
    }

    val containerModifier = modifier
        .fillMaxWidth()
        .background(Color.White)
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp)
        ) {
            KeyboardBackdropSurface(
                theme = theme,
                performanceMode = effectivePerfMode,
                reducedMotion = settings.reducedMotion,
                isMiniPreview = false,
                modifier = Modifier.matchParentSize()
            )

            if (ledMode != KeyboardLedMode.OFF) {
                LedBackdropOverlay(
                    mode = ledMode,
                    intensity = ledIntensity,
                    accent = accent,
                    isLightBackdrop = isLightBackdrop,
                    phaseProvider = ledPhaseProvider,
                    modifier = Modifier.matchParentSize()
                )
            }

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
                modifier = Modifier.fillMaxWidth()
            ) {
            if (settings.toolbarEnabled || (uiState.activePanel == ActivePanel.KEYS && uiState.suggestions.isNotEmpty() && !uiState.isSensitiveField)) {
                KeyboardTopBar(
                    theme = theme,
                    uiState = uiState,
                    toolbarItems = settings.toolbarItems,
                    onSuggestionClick = onSuggestionClick,
                    onTogglePanel = onTogglePanel,
                    onOpenThemes = onOpenThemes,
                    onOpenSettings = onOpenSettings,
                    onCollapseKeyboard = onCollapseKeyboard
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
                uiState.mode != KeyboardMode.SYMBOLS_2 &&
                uiState.mode != KeyboardMode.NUMBER_PAD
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

                        val keyBoundsMap = remember { HashMap<String, RegisteredKeyBounds>() }
                        var containerOriginInRoot by remember { mutableStateOf(Offset.Zero) }
                        var containerSizePx by remember { mutableStateOf(IntSize.Zero) }
                        var pressedKeyId by remember { mutableStateOf<String?>(null) }
                        var hoveredGlideKeyId by remember { mutableStateOf<String?>(null) }
                        var activeAltKeyId by remember { mutableStateOf<String?>(null) }
                        var highlightedAltIndex by remember { mutableIntStateOf(0) }
                        val glideTrailPoints = remember { mutableStateListOf<Offset>() }
                        var isGlideVisualActive by remember { mutableStateOf(false) }

                        val validKeyIds = remember(rows) {
                            buildSet {
                                rows.forEachIndexed { rIdx, r ->
                                    r.forEachIndexed { cIdx, k ->
                                        add("${rIdx}_${cIdx}_${k.type.name}_${k.label}")
                                    }
                                }
                            }
                        }
                        LaunchedEffect(validKeyIds) {
                            keyBoundsMap.keys.retainAll(validKeyIds)
                            if (pressedKeyId != null && pressedKeyId !in validKeyIds) pressedKeyId = null
                            if (activeAltKeyId != null && activeAltKeyId !in validKeyIds) activeAltKeyId = null
                        }
                        LaunchedEffect(sessionResetToken) {
                            pressedKeyId = null
                            hoveredGlideKeyId = null
                            activeAltKeyId = null
                            isGlideVisualActive = false
                            glideTrailPoints.clear()
                        }

                        val trailFadeAlphaState = animateFloatAsState(
                            targetValue = if (isGlideVisualActive) 1f else 0f,
                            animationSpec = tween(durationMillis = if (isGlideVisualActive) 45 else 210),
                            label = "glide_trail_alpha"
                        )
                        LaunchedEffect(isGlideVisualActive) {
                            if (!isGlideVisualActive && glideTrailPoints.isNotEmpty()) {
                                delay(240L)
                                if (!isGlideVisualActive) glideTrailPoints.clear()
                            }
                        }

                        val density = LocalDensity.current
                        val haptic = LocalHapticFeedback.current
                        val hostView = LocalView.current
                        val gestureScope = rememberCoroutineScope()
                        val currentOnKeyPressed by rememberUpdatedState(onKeyPressed)
                        val currentOnBackspaceRepeat by rememberUpdatedState(onBackspaceRepeat)
                        val currentOnDeleteWordBackward by rememberUpdatedState(onDeleteWordBackward)
                        val currentOnCursorLeft by rememberUpdatedState(onCursorLeft)
                        val currentOnCursorRight by rememberUpdatedState(onCursorRight)
                        val currentOnSpaceLongPress by rememberUpdatedState(onSpaceLongPress)
                        val currentOnLanguageLongPress by rememberUpdatedState { onTogglePanel(ActivePanel.LANGUAGE_PICKER) }
                        val currentOnGlidePreview by rememberUpdatedState(onGlidePreview)
                        val currentOnCommitGlide by rememberUpdatedState(onCommitGlide)
                        val currentSettings by rememberUpdatedState(settings)
                        val currentMode by rememberUpdatedState(uiState.mode)

                        val spaceStepPx = with(density) { 16.dp.toPx() }.coerceAtLeast(30f)
                        val backspaceSwipePx = with(density) { 24.dp.toPx() }.coerceAtLeast(48f)
                        val glideStartPx = with(density) { 18.dp.toPx() }.coerceAtLeast(26f)
                        val hitPaddingPx = with(density) { 4.dp.toPx() }
                        val altPillWidthPx = with(density) { 42.dp.toPx() }
                        val altPillGapPx = with(density) { 4.dp.toPx() }
                        val altPopupPadPx = with(density) { 6.dp.toPx() }

                        fun localBoundsOf(entry: RegisteredKeyBounds): Rect {
                            val r = entry.rootBounds
                            return Rect(
                                left = r.left - containerOriginInRoot.x,
                                top = r.top - containerOriginInRoot.y,
                                right = r.right - containerOriginInRoot.x,
                                bottom = r.bottom - containerOriginInRoot.y
                            )
                        }

                        fun findKeyAt(localPos: Offset, onlyCharacter: Boolean = false): RegisteredKeyBounds? {
                            var exactMatch: RegisteredKeyBounds? = null
                            var bestInflated: RegisteredKeyBounds? = null
                            var bestInflatedDist = Float.MAX_VALUE
                            var bestWide: RegisteredKeyBounds? = null
                            var bestWideDist = Float.MAX_VALUE
                            val widePad = hitPaddingPx * 2.5f

                            for (entry in keyBoundsMap.values) {
                                if (entry.id !in validKeyIds) continue
                                if (onlyCharacter && entry.key.type != KeyType.CHARACTER) continue
                                val b = localBoundsOf(entry)
                                if (b.contains(localPos)) {
                                    exactMatch = entry
                                    break
                                }
                                if (localPos.x >= b.left - hitPaddingPx &&
                                    localPos.x <= b.right + hitPaddingPx &&
                                    localPos.y >= b.top - hitPaddingPx &&
                                    localPos.y <= b.bottom + hitPaddingPx
                                ) {
                                    val d = hypot(localPos.x - b.center.x, localPos.y - b.center.y)
                                    if (d < bestInflatedDist) {
                                        bestInflatedDist = d
                                        bestInflated = entry
                                    }
                                } else if (onlyCharacter &&
                                    localPos.x >= b.left - widePad &&
                                    localPos.x <= b.right + widePad &&
                                    localPos.y >= b.top - widePad &&
                                    localPos.y <= b.bottom + widePad
                                ) {
                                    val d = hypot(localPos.x - b.center.x, localPos.y - b.center.y)
                                    if (d < bestWideDist) {
                                        bestWideDist = d
                                        bestWide = entry
                                    }
                                }
                            }
                            return exactMatch ?: bestInflated ?: bestWide
                        }

                        fun computeAltPopupStartX(entry: RegisteredKeyBounds, count: Int): Float {
                            val b = localBoundsOf(entry)
                            val popupWidth = count * altPillWidthPx + (count - 1).coerceAtLeast(0) * altPillGapPx + altPopupPadPx * 2f
                            val cw = containerSizePx.width.toFloat().coerceAtLeast(popupWidth)
                            val desiredLeft = when {
                                b.center.x < cw * 0.24f -> b.left
                                b.center.x > cw * 0.76f -> b.right - popupWidth
                                else -> b.center.x - popupWidth / 2f
                            }
                            return desiredLeft.coerceIn(0f, (cw - popupWidth).coerceAtLeast(0f))
                        }

                        BoxWithConstraints(
                            modifier = Modifier
                                .weight(if (isOneHanded) 0.86f else 1f)
                                .fillMaxHeight()
                                .onGloballyPositioned { coords ->
                                    val pos = coords.positionInRoot()
                                    if (abs(pos.x - containerOriginInRoot.x) > 1f || abs(pos.y - containerOriginInRoot.y) > 1f) {
                                        containerOriginInRoot = pos
                                    }
                                    val sz = coords.size
                                    if (abs(sz.width - containerSizePx.width) > 1 || abs(sz.height - containerSizePx.height) > 1) {
                                        containerSizePx = sz
                                    }
                                }
                                .pointerInput(sessionResetToken) {
                                    awaitEachGesture {
                                        val down = awaitFirstDown(requireUnconsumed = false)
                                        val startPos = down.position
                                        val startEntry = findKeyAt(startPos) ?: return@awaitEachGesture
                                        val startKey = startEntry.key
                                        val activeMode = currentMode
                                        val activeSettings = currentSettings
                                        val isGlideMode = activeMode != KeyboardMode.NUMBER_PAD &&
                                            activeMode != KeyboardMode.SYMBOLS_1 &&
                                            activeMode != KeyboardMode.SYMBOLS_2 &&
                                            startKey.type == KeyType.CHARACTER &&
                                            startKey.label.isNotBlank()

                                        pressedKeyId = startEntry.id
                                        hoveredGlideKeyId = null
                                        activeAltKeyId = null
                                        highlightedAltIndex = 0
                                        if (activeSettings.vibrationEnabled) {
                                            hostView.performHapticFeedback(
                                                HapticFeedbackConstants.KEYBOARD_TAP
                                            )
                                        }

                                        var longPressed = false
                                        var cursorMoved = false
                                        var deletedWord = false
                                        var backspaceRepeatCount = 0
                                        var isGliding = false
                                        var cancelled = false
                                        var primaryReleased = false
                                        var primaryCommittedViaRollover = false
                                        var lastStepX = startPos.x
                                        var totalSpaceMoved = 0f
                                        val glidePath = mutableListOf<String>()
                                        // Fast multi-touch rollover queue (max ~4 concurrent thumbs)
                                        val rolloverIds = ArrayList<PointerId>(4)
                                        val rolloverEntries = ArrayList<RegisteredKeyBounds>(4)

                                        val holdJob = gestureScope.launch {
                                            when (startKey.type) {
                                                KeyType.SPACE -> {
                                                    delay(activeSettings.longPressDurationMs.toLong())
                                                    if (!cursorMoved && !isGliding) {
                                                        longPressed = true
                                                        pressedKeyId = null
                                                        if (activeSettings.vibrationEnabled) {
                                                            hostView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                                        }
                                                        currentOnSpaceLongPress()
                                                    }
                                                }
                                                KeyType.BACKSPACE -> {
                                                    delay(380L)
                                                    while (!deletedWord) {
                                                        currentOnBackspaceRepeat()
                                                        backspaceRepeatCount++
                                                        delay(55L)
                                                    }
                                                }
                                                else -> {
                                                    delay(activeSettings.longPressDurationMs.toLong())
                                                    if (!isGliding && !cancelled) {
                                                        when {
                                                            startKey.longPressOptions.isNotEmpty() -> {
                                                                longPressed = true
                                                                pressedKeyId = null
                                                                activeAltKeyId = startEntry.id
                                                                val startX = computeAltPopupStartX(startEntry, startKey.longPressOptions.size)
                                                                val initialIdx = (((startPos.x - startX - altPopupPadPx) / (altPillWidthPx + altPillGapPx)).toInt())
                                                                    .coerceIn(0, startKey.longPressOptions.lastIndex)
                                                                highlightedAltIndex = initialIdx
                                                                if (activeSettings.vibrationEnabled) {
                                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                }
                                                            }
                                                            startKey.type == KeyType.LANGUAGE_SWITCH -> {
                                                                longPressed = true
                                                                pressedKeyId = null
                                                                if (activeSettings.vibrationEnabled) {
                                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                }
                                                                currentOnLanguageLongPress()
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        try {
                                            while (true) {
                                                val event = awaitPointerEvent()

                                                // Handle secondary/rollover fingers (two-thumb fast typing)
                                                for (evChange in event.changes) {
                                                    if (evChange.id == down.id) continue
                                                    val existingIdx = rolloverIds.indexOf(evChange.id)
                                                    if (evChange.pressed && !evChange.previousPressed && existingIdx < 0) {
                                                        val secEntry = findKeyAt(evChange.position) ?: continue
                                                        val secKey = secEntry.key
                                                        // Rollover only applies to character/shift/space/backspace quick taps
                                                        if (!isGliding && activeAltKeyId == null && !cursorMoved && !deletedWord) {
                                                            // Flush primary key immediately if it's a quick character tap
                                                            if (!primaryReleased && !primaryCommittedViaRollover &&
                                                                !longPressed && !cancelled &&
                                                                startKey.type == KeyType.CHARACTER
                                                            ) {
                                                                holdJob.cancel()
                                                                primaryCommittedViaRollover = true
                                                                currentOnKeyPressed(startKey, null)
                                                            }
                                                            // Flush any prior held rollover character key before tracking the newest one
                                                            for (ri in rolloverEntries.size - 1 downTo 0) {
                                                                val prev = rolloverEntries[ri]
                                                                if (prev.key.type == KeyType.CHARACTER) {
                                                                    currentOnKeyPressed(prev.key, null)
                                                                    rolloverIds.removeAt(ri)
                                                                    rolloverEntries.removeAt(ri)
                                                                }
                                                            }
                                                            if (secKey.type == KeyType.CHARACTER || secKey.type == KeyType.SPACE || secKey.type == KeyType.BACKSPACE) {
                                                                rolloverIds.add(evChange.id)
                                                                rolloverEntries.add(secEntry)
                                                                pressedKeyId = secEntry.id
                                                                evChange.consume()
                                                            }
                                                        }
                                                    } else if (!evChange.pressed && existingIdx >= 0) {
                                                        val releasedEntry = rolloverEntries.removeAt(existingIdx)
                                                        rolloverIds.removeAt(existingIdx)
                                                        if (pressedKeyId == releasedEntry.id) {
                                                            pressedKeyId = null
                                                        }
                                                        currentOnKeyPressed(releasedEntry.key, null)
                                                        evChange.consume()
                                                    }
                                                }

                                                val change = event.changes.firstOrNull { it.id == down.id }
                                                if (change == null || !change.pressed) {
                                                    if (!primaryReleased) {
                                                        primaryReleased = true
                                                        holdJob.cancel()
                                                        // If primary hasn't been emitted yet and rollover fingers are still down,
                                                        // commit the primary tap immediately so visual order stays exact.
                                                        if (rolloverIds.isNotEmpty()) {
                                                            if (!primaryCommittedViaRollover && !longPressed && !cancelled &&
                                                                !isGliding && !cursorMoved && !deletedWord &&
                                                                activeAltKeyId == null &&
                                                                (startKey.type != KeyType.BACKSPACE || backspaceRepeatCount == 0)
                                                            ) {
                                                                primaryCommittedViaRollover = true
                                                                currentOnKeyPressed(startKey, null)
                                                            }
                                                        }
                                                    }
                                                    // Keep listening until all rollover pointers lift
                                                    if (rolloverIds.isEmpty()) break
                                                    continue
                                                }
                                                if (primaryReleased || primaryCommittedViaRollover) {
                                                    // Primary already handled via rollover; only wait for rollover pointers above
                                                    if (rolloverIds.isEmpty()) break
                                                    continue
                                                }
                                                val pos = change.position

                                                when {
                                                    // Press-and-slide alternate selection
                                                    activeAltKeyId != null && startKey.longPressOptions.isNotEmpty() -> {
                                                        val count = startKey.longPressOptions.size
                                                        val popupStartX = computeAltPopupStartX(startEntry, count)
                                                        val rawIdx = ((pos.x - popupStartX - altPopupPadPx) / (altPillWidthPx + altPillGapPx)).toInt()
                                                        val clampedIdx = rawIdx.coerceIn(0, count - 1)
                                                        if (clampedIdx != highlightedAltIndex) {
                                                            highlightedAltIndex = clampedIdx
                                                            if (currentSettings.vibrationEnabled) {
                                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            }
                                                        }
                                                        change.consume()
                                                    }
                                                    // Gboard Spacebar cursor trackpad
                                                    startKey.type == KeyType.SPACE && !longPressed -> {
                                                        val dxFromStep = pos.x - lastStepX
                                                        totalSpaceMoved += abs(dxFromStep)
                                                        if (abs(dxFromStep) >= spaceStepPx) {
                                                            cursorMoved = true
                                                            holdJob.cancel()
                                                            val steps = (dxFromStep / spaceStepPx).toInt()
                                                            if (steps != 0) {
                                                                repeat(abs(steps).coerceAtMost(4)) {
                                                                    if (steps > 0) currentOnCursorRight() else currentOnCursorLeft()
                                                                }
                                                                if (currentSettings.vibrationEnabled) {
                                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                }
                                                                lastStepX += steps * spaceStepPx
                                                                change.consume()
                                                            }
                                                        } else if (!cursorMoved && totalSpaceMoved > 18f) {
                                                            holdJob.cancel()
                                                        }
                                                    }
                                                    // Gboard Backspace swipe-left delete-word
                                                    startKey.type == KeyType.BACKSPACE -> {
                                                        val dx = pos.x - startPos.x
                                                        if (dx <= -backspaceSwipePx && !deletedWord) {
                                                            deletedWord = true
                                                            holdJob.cancel()
                                                            currentOnDeleteWordBackward()
                                                            if (currentSettings.vibrationEnabled) {
                                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            }
                                                            change.consume()
                                                        }
                                                    }
                                                    // Gboard Glide / Swipe Typing across letter keys
                                                    isGlideMode && !longPressed -> {
                                                        val dist = hypot(pos.x - startPos.x, pos.y - startPos.y)
                                                        val hitChar = findKeyAt(pos, onlyCharacter = true)
                                                        val enteredDifferentKey = hitChar != null && hitChar.id != startEntry.id
                                                        if (!isGliding && (enteredDifferentKey || dist >= glideStartPx)) {
                                                            isGliding = true
                                                            holdJob.cancel()
                                                            pressedKeyId = null
                                                            glidePath.clear()
                                                            glidePath.add(startKey.label)
                                                            if (hitChar != null && hitChar.key.label != glidePath.lastOrNull()) {
                                                                glidePath.add(hitChar.key.label)
                                                            }
                                                            hoveredGlideKeyId = hitChar?.id
                                                            if (!currentSettings.performanceMode && !currentSettings.reducedMotion) {
                                                                glideTrailPoints.clear()
                                                                glideTrailPoints.add(startPos)
                                                                glideTrailPoints.add(pos)
                                                                isGlideVisualActive = true
                                                            }
                                                            if (currentSettings.vibrationEnabled) {
                                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            }
                                                            currentOnGlidePreview(glidePath.toList())
                                                            change.consume()
                                                        } else if (isGliding) {
                                                            if (!currentSettings.performanceMode && !currentSettings.reducedMotion) {
                                                                val lastPt = glideTrailPoints.lastOrNull()
                                                                if (lastPt == null || hypot(pos.x - lastPt.x, pos.y - lastPt.y) >= 6f) {
                                                                    glideTrailPoints.add(pos)
                                                                    if (glideTrailPoints.size > 44) {
                                                                        glideTrailPoints.removeAt(0)
                                                                    }
                                                                }
                                                            }
                                                            if (hitChar != null) {
                                                                if (hitChar.id != hoveredGlideKeyId) {
                                                                    hoveredGlideKeyId = hitChar.id
                                                                    if (hitChar.key.label.isNotBlank() && glidePath.lastOrNull() != hitChar.key.label) {
                                                                        glidePath.add(hitChar.key.label)
                                                                        currentOnGlidePreview(glidePath.toList())
                                                                    }
                                                                }
                                                            }
                                                            change.consume()
                                                        }
                                                    }
                                                    // Standard non-glide key drift cancellation
                                                    !longPressed -> {
                                                        val startBounds = localBoundsOf(startEntry)
                                                        if (abs(pos.x - startPos.x) > startBounds.width * 1.4f ||
                                                            abs(pos.y - startPos.y) > startBounds.height * 1.6f
                                                        ) {
                                                            cancelled = true
                                                            pressedKeyId = null
                                                            holdJob.cancel()
                                                        }
                                                    }
                                                }
                                            }
                                        } finally {
                                            holdJob.cancel()
                                            pressedKeyId = null
                                            hoveredGlideKeyId = null
                                            isGlideVisualActive = false
                                        }

                                        val pickedAlt = if (activeAltKeyId != null && startKey.longPressOptions.isNotEmpty()) {
                                            startKey.longPressOptions.getOrNull(highlightedAltIndex)
                                        } else {
                                            null
                                        }
                                        activeAltKeyId = null

                                        when {
                                            primaryCommittedViaRollover -> Unit
                                            pickedAlt != null -> currentOnKeyPressed(startKey, pickedAlt)
                                            isGliding -> {
                                                if (glidePath.size >= 2) {
                                                    currentOnCommitGlide(glidePath.toList())
                                                } else {
                                                    currentOnKeyPressed(startKey, null)
                                                }
                                            }
                                            startKey.type == KeyType.SPACE -> {
                                                if (!cursorMoved && !longPressed) currentOnKeyPressed(startKey, null)
                                            }
                                            startKey.type == KeyType.BACKSPACE -> {
                                                if (!deletedWord && backspaceRepeatCount == 0) currentOnKeyPressed(startKey, null)
                                            }
                                            else -> {
                                                if (!cancelled && !longPressed) currentOnKeyPressed(startKey, null)
                                            }
                                        }
                                    }
                                }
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
                            val isNumberPad = uiState.mode == KeyboardMode.NUMBER_PAD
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
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color(theme.specialKeyColor).copy(alpha = 0.55f))
                                                .border(0.8.dp, keyText.copy(alpha = 0.16f), RoundedCornerShape(10.dp))
                                                .clickable {
                                                    onKeyPressed(
                                                        KeyModel("123", type = KeyType.MODE_SWITCH, targetMode = KeyboardMode.NUMBER_PAD),
                                                        null
                                                    )
                                                }
                                                .padding(horizontal = 10.dp, vertical = 3.dp)
                                                .testTag("open_number_pad_button")
                                        ) {
                                            Text(
                                                text = if (uiState.useMyanmarDigits) "၁၂၃ ပြား" else "123 Pad",
                                                color = keyText.copy(alpha = 0.9f),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                fontFamily = LocalKeyboardFontFamily.current
                                            )
                                        }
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
                            } else if (isNumberPad) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(keyText.copy(alpha = 0.12f))
                                            .clickable { onToggleMyanmarDigits() }
                                            .padding(horizontal = 10.dp, vertical = 2.dp)
                                            .testTag("numpad_digit_toggle")
                                    ) {
                                        Text(
                                            text = if (uiState.useMyanmarDigits) "123" else "၁၂၃",
                                            color = keyText.copy(alpha = 0.88f),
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
                                    isNumberPad -> (letterRowHeight - 5.dp).coerceAtLeast(42.dp)
                                    isCompactNumRow -> numberRowHeight
                                    else -> letterRowHeight
                                }
                                val rowHorizontalGap = when {
                                    isNumberPad && rowIndex == 3 -> 2.dp
                                    row.size >= 11 -> (theme.keySpacingDp * 0.72f).coerceIn(2.4f, 3.6f).dp
                                    else -> theme.keySpacingDp.dp
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(currentRowHeight),
                                    horizontalArrangement = Arrangement.spacedBy(rowHorizontalGap)
                                ) {
                                    row.forEachIndexed { colIndex, key ->
                                        val keyId = "${rowIndex}_${colIndex}_${key.type.name}_${key.label}"
                                        val popupHorizontalAlignment = when {
                                            colIndex <= 1 -> Alignment.TopStart
                                            colIndex >= row.lastIndex - 1 -> Alignment.TopEnd
                                            else -> Alignment.TopCenter
                                        }
                                        val keyXNorm = if (row.size <= 1) 0.5f else colIndex.toFloat() / row.lastIndex.toFloat()
                                        val keyYNorm = if (rows.size <= 1) 0.5f else rowIndex.toFloat() / rows.lastIndex.toFloat()
                                        KeyboardKeyButton(
                                            key = key,
                                            theme = theme,
                                            mode = uiState.mode,
                                            shifted = uiState.shifted,
                                            capsLock = uiState.capsLock,
                                            enterLabel = uiState.enterLabel,
                                            settings = settings,
                                            isCompactRow = isCompactRow || isCompactNumRow,
                                            isTopRow = rowIndex == 0,
                                            isPressed = pressedKeyId == keyId || hoveredGlideKeyId == keyId,
                                            isGlideHighlight = hoveredGlideKeyId == keyId,
                                            showAlternatesPopup = activeAltKeyId == keyId,
                                            highlightedAltIndex = if (activeAltKeyId == keyId) highlightedAltIndex else -1,
                                            popupHorizontalAlignment = popupHorizontalAlignment,
                                            ledMode = ledMode,
                                            ledIntensity = ledIntensity,
                                            ledPhaseProvider = ledPhaseProvider,
                                            keyXNorm = keyXNorm,
                                            keyYNorm = keyYNorm,
                                            onAltOptionClick = { alt ->
                                                activeAltKeyId = null
                                                onKeyPressed(key, alt)
                                            },
                                            onDismissAlternates = { activeAltKeyId = null },
                                            modifier = Modifier
                                                .weight(key.weight)
                                                .fillMaxHeight()
                                                .onGloballyPositioned { coords ->
                                                    val newRect = coords.boundsInRoot()
                                                    val prev = keyBoundsMap[keyId]
                                                    if (prev == null ||
                                                        prev.key != key ||
                                                        prev.rowIndex != rowIndex ||
                                                        abs(prev.rootBounds.left - newRect.left) > 1f ||
                                                        abs(prev.rootBounds.top - newRect.top) > 1f ||
                                                        abs(prev.rootBounds.right - newRect.right) > 1f ||
                                                        abs(prev.rootBounds.bottom - newRect.bottom) > 1f
                                                    ) {
                                                        keyBoundsMap[keyId] = RegisteredKeyBounds(keyId, key, rowIndex, newRect)
                                                    }
                                                }
                                        )
                                    }
                                }
                            }
                        }
                            if (uiState.mode == KeyboardMode.NUMBER_PAD) {
                                Row(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .padding(top = 24.dp, bottom = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Spacer(modifier = Modifier.weight(0.78f))
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .fillMaxHeight()
                                            .background(keyText.copy(alpha = 0.16f))
                                    )
                                    Spacer(modifier = Modifier.weight(3.45f))
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .fillMaxHeight()
                                            .background(keyText.copy(alpha = 0.16f))
                                    )
                                    Spacer(modifier = Modifier.weight(0.92f))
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
                            // Glowing tapered Gboard-style glide typing ribbon trail (draw-phase alpha read)
                            if (!settings.performanceMode && !settings.reducedMotion) {
                                Canvas(modifier = Modifier.matchParentSize()) {
                                    val trailFadeAlpha = trailFadeAlphaState.value
                                    val count = glideTrailPoints.size
                                    if (trailFadeAlpha <= 0.01f || count < 2) return@Canvas
                                    for (i in 1 until count) {
                                        val progress = i.toFloat() / (count - 1).coerceAtLeast(1)
                                        val p0 = glideTrailPoints[i - 1]
                                        val p1 = glideTrailPoints[i]
                                        val alpha = (progress * progress).coerceIn(0.08f, 1f) * trailFadeAlpha
                                        drawLine(
                                            color = accent.copy(alpha = alpha * 0.34f),
                                            start = p0,
                                            end = p1,
                                            strokeWidth = (5f + 18f * progress),
                                            cap = StrokeCap.Round
                                        )
                                        drawLine(
                                            color = accent.copy(alpha = alpha * 0.88f),
                                            start = p0,
                                            end = p1,
                                            strokeWidth = (2.2f + 8.5f * progress),
                                            cap = StrokeCap.Round
                                        )
                                        drawLine(
                                            color = Color.White.copy(alpha = alpha * 0.58f),
                                            start = p0,
                                            end = p1,
                                            strokeWidth = (1.0f + 3.2f * progress),
                                            cap = StrokeCap.Round
                                        )
                                    }
                                    val tip = glideTrailPoints[count - 1]
                                    drawCircle(
                                        color = accent.copy(alpha = 0.28f * trailFadeAlpha),
                                        radius = 16f,
                                        center = tip
                                    )
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.82f * trailFadeAlpha),
                                        radius = 4.5f,
                                        center = tip
                                    )
                                }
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
                        currentHeightDp = settings.keyboardHeightDp,
                        currentLedModeId = settings.ledMode,
                        heightDp = bodyHeight,
                        onOpenPanel = onTogglePanel,
                        onOpenNumberPad = {
                            onKeyPressed(
                                KeyModel("123", type = KeyType.MODE_SWITCH, targetMode = KeyboardMode.NUMBER_PAD),
                                null
                            )
                        },
                        onAdjustHeight = onAdjustHeight,
                        onSelectLedMode = onSelectLedMode,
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
}

@Composable
private fun KeyboardTopBar(
    theme: KeyboardTheme,
    uiState: KeyboardUiState,
    toolbarItems: List<String>,
    onSuggestionClick: (String) -> Unit,
    onTogglePanel: (ActivePanel) -> Unit,
    onOpenThemes: () -> Unit,
    onOpenSettings: () -> Unit,
    onCollapseKeyboard: () -> Unit = {}
) {
    val barSolid = Color(theme.toolbarColor)
    val barBg = if (theme.isGlassEnabled) barSolid.copy(alpha = 0.72f) else barSolid.copy(alpha = 0.94f)
    val toolbarIsLight = barSolid.luminance() > 0.44f
    val textColor = com.magway.keyboard.theme.resolveReadableToolbarTextColor(barSolid, Color(theme.keyTextColor))
    val accentColor = Color(theme.accentColor)
    val pillBg = if (toolbarIsLight) Color.White else Color.White.copy(alpha = 0.14f)
    val activeItems = toolbarItems.ifEmpty { KeyboardSettings.DEFAULT_TOOLBAR_ITEMS }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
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
                            .background(if (idx == 0) accentColor.copy(alpha = if (toolbarIsLight) 0.22f else 0.36f) else pillBg)
                            .border(
                                width = 0.8.dp,
                                color = if (idx == 0) accentColor.copy(alpha = 0.60f) else textColor.copy(alpha = 0.16f),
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
                            fontWeight = if (idx == 0) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
                isMinimalFlat = !theme.isGlassEnabled && toolbarIsLight && theme.keyDepth3dDp <= 2f,
                onClick = { onTogglePanel(ActivePanel.VOICE) }
            )
            ToolbarIconChip(
                icon = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Collapse Keyboard",
                active = false,
                textColor = textColor,
                accentColor = accentColor,
                isMinimalFlat = !theme.isGlassEnabled && toolbarIsLight && theme.keyDepth3dDp <= 2f,
                onClick = onCollapseKeyboard
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val chipSize = if (maxWidth < 330.dp) 34.dp else 38.dp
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
                                chipSizeDp = chipSize,
                                onClick = { onTogglePanel(ActivePanel.VOICE) }
                            )
                            "EMOJI" -> ToolbarIconChip(
                                icon = Icons.Rounded.SentimentSatisfied,
                                contentDescription = "Emoji",
                                active = uiState.activePanel == ActivePanel.EMOJI,
                                textColor = textColor,
                                accentColor = accentColor,
                                chipSizeDp = chipSize,
                                onClick = { onTogglePanel(ActivePanel.EMOJI) }
                            )
                            "GIF" -> ToolbarIconChip(
                                icon = Icons.Rounded.GifBox,
                                contentDescription = "GIF",
                                active = uiState.activePanel == ActivePanel.GIF_STICKERS,
                                textColor = textColor,
                                accentColor = accentColor,
                                chipSizeDp = chipSize,
                                onClick = { onTogglePanel(ActivePanel.GIF_STICKERS) }
                            )
                            "STICKER" -> ToolbarIconChip(
                                icon = Icons.Rounded.StickyNote2,
                                contentDescription = "Sticker",
                                active = uiState.activePanel == ActivePanel.GIF_STICKERS,
                                textColor = textColor,
                                accentColor = accentColor,
                                chipSizeDp = chipSize,
                                onClick = { onTogglePanel(ActivePanel.GIF_STICKERS) }
                            )
                            "CLIPBOARD" -> ToolbarIconChip(
                                icon = Icons.Rounded.ContentPaste,
                                contentDescription = "Clipboard",
                                active = uiState.activePanel == ActivePanel.CLIPBOARD,
                                textColor = textColor,
                                accentColor = accentColor,
                                chipSizeDp = chipSize,
                                onClick = { onTogglePanel(ActivePanel.CLIPBOARD) }
                            )
                            "CURSOR" -> ToolbarIconChip(
                                icon = Icons.Rounded.OpenWith,
                                contentDescription = "Cursor Control",
                                active = uiState.activePanel == ActivePanel.CURSOR_TOOLS,
                                textColor = textColor,
                                accentColor = accentColor,
                                chipSizeDp = chipSize,
                                onClick = { onTogglePanel(ActivePanel.CURSOR_TOOLS) }
                            )
                            "LANGUAGES" -> ToolbarIconChip(
                                icon = Icons.Rounded.Language,
                                contentDescription = "Languages",
                                active = uiState.activePanel == ActivePanel.LANGUAGE_PICKER,
                                textColor = textColor,
                                accentColor = accentColor,
                                chipSizeDp = chipSize,
                                onClick = { onTogglePanel(ActivePanel.LANGUAGE_PICKER) }
                            )
                            "THEMES" -> ToolbarIconChip(
                                icon = Icons.Rounded.Palette,
                                contentDescription = "Themes",
                                active = false,
                                textColor = textColor,
                                accentColor = accentColor,
                                chipSizeDp = chipSize,
                                onClick = onOpenThemes
                            )
                            "TRANSLATE" -> ToolbarIconChip(
                                icon = Icons.Rounded.Translate,
                                contentDescription = "Translate",
                                active = uiState.activePanel == ActivePanel.TRANSLATE,
                                textColor = textColor,
                                accentColor = accentColor,
                                chipSizeDp = chipSize,
                                onClick = { onTogglePanel(ActivePanel.TRANSLATE) }
                            )
                            "MORE" -> ToolbarIconChip(
                                icon = Icons.Rounded.GridView,
                                contentDescription = "More Tools",
                                active = uiState.activePanel == ActivePanel.MORE_TOOLS,
                                textColor = textColor,
                                accentColor = accentColor,
                                chipSizeDp = chipSize,
                                onClick = { onTogglePanel(ActivePanel.MORE_TOOLS) }
                            )
                            "SETTINGS" -> ToolbarIconChip(
                                icon = Icons.Rounded.Settings,
                                contentDescription = "Settings",
                                active = false,
                                textColor = textColor,
                                accentColor = accentColor,
                                chipSizeDp = chipSize,
                                isMinimalFlat = !theme.isGlassEnabled && toolbarIsLight && theme.keyDepth3dDp <= 2f,
                                onClick = onOpenSettings
                            )
                            "COLLAPSE" -> ToolbarIconChip(
                                icon = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Collapse Keyboard",
                                active = false,
                                textColor = textColor,
                                accentColor = accentColor,
                                chipSizeDp = chipSize,
                                isMinimalFlat = !theme.isGlassEnabled && toolbarIsLight && theme.keyDepth3dDp <= 2f,
                                onClick = onCollapseKeyboard
                            )
                        }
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
    chipSizeDp: androidx.compose.ui.unit.Dp = 38.dp,
    isMinimalFlat: Boolean = false,
    onClick: () -> Unit
) {
    if (isMinimalFlat) {
        Box(
            modifier = Modifier
                .size(chipSizeDp)
                .clip(CircleShape)
                .background(if (active) accentColor.copy(alpha = 0.14f) else Color.Transparent)
                .clickable(onClick = onClick)
                .testTag("toolbar_${contentDescription.lowercase().replace(' ', '_')}"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) accentColor else textColor.copy(alpha = 0.78f),
                modifier = Modifier.size(20.dp)
            )
        }
        return
    }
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
            .size(chipSizeDp)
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
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun KeyboardKeyButton(
    key: KeyModel,
    theme: KeyboardTheme,
    mode: KeyboardMode,
    shifted: Boolean,
    capsLock: Boolean,
    enterLabel: String,
    settings: KeyboardSettings,
    isCompactRow: Boolean = false,
    isTopRow: Boolean = false,
    isPressed: Boolean = false,
    isGlideHighlight: Boolean = false,
    showAlternatesPopup: Boolean = false,
    highlightedAltIndex: Int = -1,
    popupHorizontalAlignment: Alignment = Alignment.TopCenter,
    ledMode: KeyboardLedMode = KeyboardLedMode.OFF,
    ledIntensity: Float = 0.72f,
    ledPhaseProvider: () -> Float = { 0f },
    keyXNorm: Float = 0.5f,
    keyYNorm: Float = 0.5f,
    onAltOptionClick: (String) -> Unit = {},
    onDismissAlternates: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val targetScale = when {
        !isPressed || settings.reducedMotion || settings.performanceMode || !settings.keyPressAnimationEnabled -> 1f
        isGlideHighlight -> 1.04f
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
    val isActiveShift = key.type == KeyType.SHIFT && (shifted || capsLock)
    val keyOverride = remember(theme.perKeyOverrides, key.type, key.label) {
        resolveKeyOverrideFor(theme.perKeyOverrides, key.type.name, key.label)
    }

    val effectiveAlpha = if (theme.keyBgBlendMode && !isEnter && !isSpace && keyOverride?.backgroundColor == null) {
        theme.keyOpacity.coerceIn(0.20f, 0.72f)
    } else {
        theme.keyOpacity
    }

    val isNumberPad = mode == KeyboardMode.NUMBER_PAD
    val isNumpadPill = isNumberPad && (isEnter || key.type == KeyType.MODE_SWITCH && (key.label == "ကခ" || key.label == "ABC"))
    val isNumpadFrameless = isNumberPad && !isNumpadPill

    val useTopRowTint = isTopRow && !isNumberPad && theme.topRowKeyColor != null && keyOverride?.backgroundColor == null
    val unpressedColor = when {
        keyOverride?.backgroundColor != null -> Color(keyOverride.backgroundColor)
        useTopRowTint -> Color(theme.topRowKeyColor!!)
        isEnter -> Color(theme.accentColor)
        isNumpadFrameless -> Color.Transparent
        isNumpadPill -> Color(theme.specialKeyColor).copy(alpha = (effectiveAlpha * 0.78f).coerceIn(0.28f, 0.72f))
        isSpace && theme.spacebarBgColor != null -> Color(theme.spacebarBgColor)
        isActiveShift -> Color(theme.accentColor).copy(alpha = 0.35f)
        isActionKey -> Color(theme.specialKeyColor).copy(alpha = effectiveAlpha)
        else -> Color(theme.keyColor).copy(alpha = effectiveAlpha)
    }
    val secondaryGradColor = when {
        keyOverride?.secondaryColor != null -> Color(keyOverride.secondaryColor)
        keyOverride?.backgroundColor != null -> Color(keyOverride.backgroundColor)
        useTopRowTint -> Color(theme.topRowKeySecondaryColor ?: theme.topRowKeyColor!!)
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
        useTopRowTint && theme.topRowTextColor != null -> Color(theme.topRowTextColor)
        isEnter -> Color.White
        isActiveShift -> Color(theme.accentColor)
        else -> Color(theme.keyTextColor)
    }
    val secTextColor = if (useTopRowTint && theme.topRowTextColor != null) {
        Color(theme.topRowTextColor).copy(alpha = 0.78f)
    } else {
        Color(theme.secondaryLabelColor)
    }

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
        isNumpadFrameless || isPressed || !settings.keyShadowEnabled || settings.performanceMode || bottomBevelLipDp <= 0.dp -> Color.Transparent
        else -> computeKeycapBevelColor(
            faceColor = unpressedColor,
            borderOverride = keyOverride?.borderColor?.let { Color(it) },
            isEnter = isEnter,
            shadowIntensity = theme.shadowIntensity
        )
    }
    val pressGlowColor = Color(theme.pressedKeyColor)

    val showCornerBow = theme.cornerBowOnModifiers &&
        !isNumpadFrameless &&
        (key.type == KeyType.SHIFT || key.type == KeyType.BACKSPACE || key.type == KeyType.MODE_SWITCH || key.type == KeyType.ENTER)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale * theme.keyWidthScale.coerceIn(0.84f, 1.06f)
                scaleY = scale * theme.keyHeightScale.coerceIn(0.80f, 1.06f)
                translationY = if (isNumpadFrameless) 0f else pressOffsetY
            }
    ) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (isNumpadFrameless) {
                    Modifier
                } else {
                    Modifier.shadow(
                        elevation = if (isPressed) (if (theme.pressAnimation == KeyPressAnimationStyle.GLOW_FLASH || theme.pressAnimation == KeyPressAnimationStyle.NEON_PULSE) 8.dp else 1.dp) else shadowDp,
                        shape = cornerShape,
                        ambientColor = if (isPressed) pressGlowColor.copy(alpha = 0.55f) else if (isLightKeycap) Color(0xFF475569).copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.44f),
                        spotColor = if (isPressed) pressGlowColor.copy(alpha = 0.65f) else if (isLightKeycap) Color(0xFF334155).copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.56f)
                    )
                }
            )
            .clip(if (isNumpadFrameless) RoundedCornerShape(14.dp) else cornerShape)
            .background(if (isNumpadFrameless) Color.Transparent else bevelLipColor)
            .padding(bottom = if (isNumpadFrameless) 0.dp else activeLipDp)
            .clip(if (isNumpadFrameless) RoundedCornerShape(14.dp) else cornerShape)
            .background(
                if (isNumpadFrameless) {
                    Brush.verticalGradient(
                        if (isPressed) listOf(Color(theme.keyTextColor).copy(alpha = 0.16f), Color(theme.keyTextColor).copy(alpha = 0.10f))
                        else listOf(Color.Transparent, Color.Transparent)
                    )
                } else {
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
                }
            )
            .then(
                if (isNumpadFrameless) {
                    Modifier
                } else {
                    Modifier.border(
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
                }
            )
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
        if (!isNumpadFrameless && !settings.performanceMode && (effectiveGloss > 0.02f || isPressed)) {
            EmbossedKeycapOverlay(
                intensity = effectiveGloss.coerceAtLeast(0.28f),
                isLightKey = isLightKeycap && !isEnter,
                isPressed = isPressed,
                accentColor = pressGlowColor,
                ledMode = ledMode,
                ledPhaseProvider = ledPhaseProvider,
                keyXNorm = keyXNorm,
                keyYNorm = keyYNorm,
                isCrystalAcrylic = theme.isCrystalAcrylic,
                modifier = Modifier.matchParentSize()
            )
        }
        // Zero-recomposition real-time LED rim halo drawn per-key on the GPU Canvas layer
        if (!isNumpadFrameless && ledMode != KeyboardLedMode.OFF && ledIntensity > 0.05f &&
            (ledMode != KeyboardLedMode.REACTIVE_PRESS || isPressed)
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val liveLed = computeLedColorAt(ledMode, ledPhaseProvider(), keyXNorm, keyYNorm, Color(theme.accentColor))
                val strokeAlpha = (if (isPressed) 0.90f else if (isLightKeycap) 0.36f else 0.48f) * ledIntensity
                val cr = androidx.compose.ui.geometry.CornerRadius(effectiveCornerRadius.dp.toPx(), effectiveCornerRadius.dp.toPx())
                drawRoundRect(
                    color = liveLed.copy(alpha = strokeAlpha.coerceIn(0f, 1f)),
                    topLeft = Offset(1f, 1f),
                    size = androidx.compose.ui.geometry.Size((size.width - 2f).coerceAtLeast(1f), (size.height - 2f).coerceAtLeast(1f)),
                    cornerRadius = cr,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = if (isPressed) 3.0f else 1.5f)
                )
                if (isPressed || ledMode == KeyboardLedMode.CYBER_NEON || ledMode == KeyboardLedMode.RAINBOW_WAVE) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.74f to Color.Transparent,
                            1.0f to liveLed.copy(alpha = (if (isPressed) 0.38f else 0.14f) * ledIntensity)
                        )
                    )
                }
            }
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
        if (isPressed && !isGlideHighlight && settings.keyPopupEnabled && key.type == KeyType.CHARACTER && !showAlternatesPopup) {
            // Floating teardrop/pill preview bubble positioned directly above the pressed key
            val teardropShape = remember {
                GenericShape { size, _ ->
                    val w = size.width
                    val h = size.height
                    val neckH = h * 0.20f
                    val bodyH = h - neckH
                    val r = minOf(w, bodyH) * 0.42f
                    val stemHalf = w * 0.22f
                    moveTo(r, 0f)
                    lineTo(w - r, 0f)
                    quadraticTo(w, 0f, w, r)
                    lineTo(w, bodyH - r * 0.7f)
                    quadraticTo(w, bodyH, w * 0.5f + stemHalf, bodyH + neckH * 0.28f)
                    quadraticTo(w * 0.5f + stemHalf * 0.65f, h, w * 0.5f, h)
                    quadraticTo(w * 0.5f - stemHalf * 0.65f, h, w * 0.5f - stemHalf, bodyH + neckH * 0.28f)
                    quadraticTo(0f, bodyH, 0f, bodyH - r * 0.7f)
                    lineTo(0f, r)
                    quadraticTo(0f, 0f, r, 0f)
                    close()
                }
            }
            Popup(
                alignment = popupHorizontalAlignment,
                offset = IntOffset(0, -158),
                properties = PopupProperties(focusable = false)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 48.dp, height = 62.dp)
                        .shadow(10.dp, teardropShape)
                        .clip(teardropShape)
                        .background(Color(theme.keyColor))
                        .border(1.dp, Color(theme.accentColor).copy(alpha = 0.38f), teardropShape)
                        .padding(bottom = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = KeyboardLayout.formatKeyDisplayLabel(key.label),
                        color = Color(theme.keyTextColor),
                        fontSize = (theme.fontSizeSp + 6f).sp,
                        fontFamily = LocalKeyboardFontFamily.current,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        if (showAlternatesPopup && key.longPressOptions.isNotEmpty()) {
            Popup(
                alignment = popupHorizontalAlignment,
                offset = IntOffset(0, -152),
                onDismissRequest = onDismissAlternates,
                properties = PopupProperties(focusable = false)
            ) {
                Row(
                    modifier = Modifier
                        .shadow(14.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(theme.keyColor))
                        .border(1.dp, Color(theme.accentColor).copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    key.longPressOptions.forEachIndexed { idx, alt ->
                        val isHighlighted = idx == highlightedAltIndex
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    if (isHighlighted) Color(theme.accentColor)
                                    else Color(theme.specialKeyColor).copy(alpha = 0.45f)
                                )
                                .clickable { onAltOptionClick(alt) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = KeyboardLayout.formatKeyDisplayLabel(alt),
                                color = if (isHighlighted) Color.White else Color(theme.keyTextColor),
                                fontSize = theme.fontSizeSp.sp,
                                fontWeight = if (isHighlighted) FontWeight.SemiBold else resolvedFontWeight,
                                fontFamily = LocalKeyboardFontFamily.current,
                                maxLines = 1,
                                softWrap = false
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
        val hasLongPressAlts = key.longPressOptions.isNotEmpty()
        val showHint = settings.secondaryLabelsEnabled &&
            hintText.isNotEmpty() &&
            key.type == KeyType.CHARACTER &&
            !hideRedundantDigitHint
        if (showHint) {
            if (isDigitHint || hintText.length == 1 && hintText[0].code < 128) {
                Text(
                    text = hintText,
                    color = secTextColor.copy(alpha = if (settings.highContrastMode) 0.80f else 0.56f),
                    fontSize = settings.secondaryLabelSizeSp.coerceAtMost(7.5f).sp,
                    lineHeight = 7.5.sp,
                    fontFamily = LocalKeyboardFontFamily.current,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 1.5.dp, end = 2.5.dp)
                )
            } else if (hasLongPressAlts) {
                // Clean muted hint dot for Myanmar keys with long-press slide alternates
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 3.5.dp, end = 3.5.dp)
                        .size(3.5.dp)
                        .clip(CircleShape)
                        .background(secTextColor.copy(alpha = if (settings.highContrastMode) 0.85f else 0.42f))
                )
            }
        }

        val useEmbossed = settings.embossedTextEnabled && !settings.performanceMode
        val embossDepth = settings.embossedTextDepth
        val activeLedMode = if (settings.performanceMode) KeyboardLedMode.OFF else ledMode
        val ledAccent = Color(theme.accentColor)

        when (key.type) {
            KeyType.BACKSPACE -> EmbossedKeyIcon(
                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = "Backspace",
                tint = textColor,
                size = 21.dp,
                embossed = useEmbossed,
                embossDepth = embossDepth,
                isLightSurface = isLightKeycap && !isEnter,
                isPressed = isPressed,
                ledMode = activeLedMode,
                ledIntensity = ledIntensity,
                ledAccentColor = ledAccent,
                ledPhaseProvider = ledPhaseProvider,
                keyXNorm = keyXNorm,
                keyYNorm = keyYNorm
            )
            KeyType.SHIFT -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                EmbossedKeyIcon(
                    imageVector = when {
                        capsLock -> Icons.Rounded.KeyboardCapslock
                        shifted -> Icons.Rounded.ArrowUpward
                        else -> Icons.Rounded.KeyboardArrowUp
                    },
                    contentDescription = if (capsLock) "Caps Lock" else "Shift",
                    tint = textColor,
                    size = 23.dp,
                    embossed = useEmbossed,
                    embossDepth = embossDepth,
                    isLightSurface = isLightKeycap && !isEnter,
                    isPressed = isPressed,
                    ledMode = activeLedMode,
                    ledIntensity = ledIntensity,
                    ledAccentColor = ledAccent,
                    ledPhaseProvider = ledPhaseProvider,
                    keyXNorm = keyXNorm,
                    keyYNorm = keyYNorm
                )
                if (capsLock) {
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
            KeyType.LANGUAGE_SWITCH -> EmbossedKeyIcon(
                imageVector = Icons.Rounded.Language,
                contentDescription = "Switch Language",
                tint = textColor,
                size = 21.dp,
                embossed = useEmbossed,
                embossDepth = embossDepth,
                isLightSurface = isLightKeycap && !isEnter,
                isPressed = isPressed,
                ledMode = activeLedMode,
                ledIntensity = ledIntensity,
                ledAccentColor = ledAccent,
                ledPhaseProvider = ledPhaseProvider,
                keyXNorm = keyXNorm,
                keyYNorm = keyYNorm
            )
            KeyType.ENTER -> {
                if (enterLabel == "↵") {
                    EmbossedKeyIcon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardReturn,
                        contentDescription = "Enter",
                        tint = textColor,
                        size = 21.dp,
                        embossed = useEmbossed,
                        embossDepth = embossDepth,
                        isLightSurface = isLightKeycap,
                        isPressed = isPressed
                    )
                } else {
                    StyledKeyLabel(
                        text = enterLabel,
                        color = textColor,
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        fontFamily = LocalKeyboardFontFamily.current,
                        fontWeight = FontWeight.SemiBold,
                        textEffect = theme.textEffect,
                        embossed = useEmbossed,
                        embossDepth = embossDepth,
                        isLightSurface = isLightKeycap,
                        isPressed = isPressed
                    )
                }
            }
            KeyType.SPACE -> if (isNumberPad) {
                EmbossedKeyIcon(
                    imageVector = Icons.Rounded.SpaceBar,
                    contentDescription = "Space",
                    tint = textColor.copy(alpha = 0.90f),
                    size = 22.dp,
                    embossed = useEmbossed,
                    embossDepth = embossDepth,
                    isLightSurface = isLightKeycap,
                    isPressed = isPressed,
                    ledMode = activeLedMode,
                    ledIntensity = ledIntensity,
                    ledAccentColor = ledAccent,
                    ledPhaseProvider = ledPhaseProvider,
                    keyXNorm = keyXNorm,
                    keyYNorm = keyYNorm
                )
            } else {
                StyledKeyLabel(
                    text = if (settings.showLanguageOnSpacebar) key.label else "",
                    color = textColor.copy(alpha = 0.94f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontFamily = LocalKeyboardFontFamily.current,
                    fontWeight = FontWeight.SemiBold,
                    textEffect = theme.textEffect,
                    embossed = useEmbossed,
                    embossDepth = embossDepth * 0.85f,
                    isLightSurface = isLightKeycap,
                    isPressed = isPressed,
                    ledMode = activeLedMode,
                    ledIntensity = ledIntensity,
                    ledAccentColor = ledAccent,
                    ledPhaseProvider = ledPhaseProvider,
                    keyXNorm = keyXNorm,
                    keyYNorm = keyYNorm
                )
            }
            KeyType.MODE_SWITCH, KeyType.KANA_TOGGLE -> StyledKeyLabel(
                text = key.label,
                color = textColor,
                fontSize = if (key.label.length > 4) 12.sp else 14.sp,
                lineHeight = 18.sp,
                fontFamily = LocalKeyboardFontFamily.current,
                fontWeight = FontWeight.SemiBold,
                textEffect = theme.textEffect,
                embossed = useEmbossed,
                embossDepth = embossDepth * 0.88f,
                isLightSurface = isLightKeycap && !isEnter,
                isPressed = isPressed,
                ledMode = activeLedMode,
                ledIntensity = ledIntensity,
                ledAccentColor = ledAccent,
                ledPhaseProvider = ledPhaseProvider,
                keyXNorm = keyXNorm,
                keyYNorm = keyYNorm
            )
            else -> {
                val displayText = KeyboardLayout.formatKeyDisplayLabel(key.label)
                val isMyanmarMark = displayText != key.label
                val isNumpadDigit = isNumberPad && key.label.length == 1 && (key.label[0] in '0'..'9' || key.label[0] in '၀'..'၉')
                val visibleBaseCount = remember(key.label) {
                    key.label.count { ch ->
                        ch != '\u25CC' &&
                            ch != '\u1039' &&
                            ch != '\u200C' &&
                            ch != '\u200D' &&
                            Character.getType(ch) != Character.NON_SPACING_MARK.toInt()
                    }.coerceAtLeast(1)
                }
                val isStackedMyanmar = key.label.contains('\u1039')
                val baseFontSize = when {
                    isNumpadDigit -> 26f
                    isNumberPad -> 19f
                    isCompactRow -> (theme.fontSizeSp * 0.88f).coerceIn(14f, 17.5f)
                    else -> theme.fontSizeSp
                }
                val widthScaleFactor = when {
                    visibleBaseCount >= 3 -> 0.78f
                    visibleBaseCount == 2 && isStackedMyanmar -> 0.86f
                    visibleBaseCount == 2 -> 0.84f
                    isStackedMyanmar -> 0.90f
                    else -> 1f
                }
                val hintPenalty = when {
                    showHint && isCompactRow -> 1.0f
                    showHint -> 1.2f
                    isMyanmarMark -> 0.3f
                    else -> 0f
                }
                val resolvedFontSize = ((baseFontSize * widthScaleFactor) - hintPenalty).coerceAtLeast(13.5f)
                StyledKeyLabel(
                    text = displayText,
                    color = textColor,
                    fontSize = resolvedFontSize.sp,
                    lineHeight = (resolvedFontSize + 7f).sp,
                    fontFamily = LocalKeyboardFontFamily.current,
                    fontWeight = if (isNumpadDigit) FontWeight.SemiBold else resolvedFontWeight,
                    textEffect = if (settings.performanceMode) com.magway.keyboard.theme.TextEffectConfig() else theme.textEffect,
                    textAlign = TextAlign.Center,
                    embossed = useEmbossed,
                    embossDepth = embossDepth,
                    isLightSurface = isLightKeycap && !isEnter,
                    isPressed = isPressed,
                    ledMode = activeLedMode,
                    ledIntensity = ledIntensity,
                    ledAccentColor = ledAccent,
                    ledPhaseProvider = ledPhaseProvider,
                    keyXNorm = keyXNorm,
                    keyYNorm = keyYNorm,
                    modifier = Modifier
                        .padding(horizontal = 1.5.dp)
                        .then(
                            when {
                                showHint && isCompactRow -> Modifier.padding(top = 3.dp)
                                showHint -> Modifier.padding(top = 5.dp)
                                isMyanmarMark -> Modifier.padding(bottom = 1.dp)
                                else -> Modifier
                            }
                        )
                )
            }
        }
    }
    if (showCornerBow) {
        CornerRibbonBowBadge(
            size = if (isCompactRow) 16.dp else 20.dp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-3).dp, y = (-4).dp)
        )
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
                text = "ရွေးထားသော ဘာသာစကား (${enabledLangs.size})",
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
    currentHeightDp: Float,
    currentLedModeId: String,
    heightDp: androidx.compose.ui.unit.Dp,
    onOpenPanel: (ActivePanel) -> Unit,
    onOpenNumberPad: () -> Unit,
    onAdjustHeight: (Float) -> Unit,
    onSelectLedMode: (String) -> Unit,
    onOpenThemes: () -> Unit,
    onOpenSettings: () -> Unit,
    onSetOneHandedMode: (String) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val textColor = Color(theme.keyTextColor)
    val accent = Color(theme.accentColor)
    val isLightText = textColor.luminance() > 0.55f
    val pillBg = if (isLightText) {
        Color.White.copy(alpha = 0.16f)
    } else {
        Color.White.copy(alpha = 0.78f)
    }
    val pillBorder = if (isLightText) {
        Color.White.copy(alpha = 0.24f)
    } else {
        Color.Black.copy(alpha = 0.08f)
    }
    var showResizeControls by remember { mutableStateOf(false) }

    val nextOneHand = when (oneHandedMode) {
        "OFF" -> "LEFT"
        "LEFT" -> "RIGHT"
        else -> "OFF"
    }
    val oneHandLabel = when (oneHandedMode) {
        "LEFT" -> "ဘယ်ဘက်သုံး"
        "RIGHT" -> "ညာဘက်သုံး"
        else -> "တစ်ဖက်တည်း"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Sleek frosted header matching Gboard quick-menu strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(pillBg)
                    .border(0.8.dp, pillBorder, CircleShape)
                    .clickable(onClick = onClose)
                    .testTag("more_tools_close"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close tools",
                    tint = textColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = if (showResizeControls) "ကီးဘုတ်အရွယ်အစား" else "ကိရိယာများ",
                color = textColor,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = LocalKeyboardFontFamily.current,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.20f))
                    .clickable { onOpenPanel(ActivePanel.VOICE) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = "Voice Typing",
                    tint = accent,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        if (showResizeControls) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(pillBg)
                    .border(0.8.dp, pillBorder, RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${currentHeightDp.toInt()} dp",
                    color = textColor,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = LocalKeyboardFontFamily.current
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.20f))
                            .clickable { onAdjustHeight((currentHeightDp - 14f).coerceIn(200f, 340f)) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease height", tint = accent)
                    }
                    listOf("ကျဉ်း" to 224f, "ပုံမှန်" to 258f, "မြင့်" to 296f).forEach { (label, dpVal) ->
                        val active = kotlin.math.abs(currentHeightDp - dpVal) < 8f
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) accent else Color.Transparent)
                                .border(1.dp, if (active) accent else pillBorder, RoundedCornerShape(14.dp))
                                .clickable { onAdjustHeight(dpVal) }
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else textColor,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = LocalKeyboardFontFamily.current
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.20f))
                            .clickable { onAdjustHeight((currentHeightDp + 14f).coerceIn(200f, 340f)) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase height", tint = accent)
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent)
                        .clickable { showResizeControls = false }
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "ပြီးပြီ",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = LocalKeyboardFontFamily.current
                    )
                }
            }
        } else {
            // Compact one-tap RGB LED mode bar right inside More Tools
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                KeyboardLedMode.entries.forEach { mode ->
                    val active = currentLedModeId.equals(mode.id, ignoreCase = true)
                    val swatchColors = mode.previewColors.map { Color(it) }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (active) accent.copy(alpha = 0.28f) else pillBg)
                            .border(
                                width = if (active) 1.3.dp else 0.8.dp,
                                color = if (active) swatchColors.firstOrNull() ?: accent else pillBorder,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onSelectLedMode(mode.id) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("more_led_${mode.id.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(
                                    if (swatchColors.size >= 2) Brush.linearGradient(swatchColors)
                                    else Brush.linearGradient(listOf(Color.Gray, Color.LightGray))
                                )
                        )
                        Text(
                            text = mode.labelMy,
                            color = textColor,
                            fontSize = 11.5.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            fontFamily = LocalKeyboardFontFamily.current,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // 2-column Gboard-inspired frosted pill grid with crisp, unclipped Myanmar labels
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GboardToolPill(
                        label = oneHandLabel,
                        icon = Icons.Rounded.SwapHoriz,
                        bg = if (oneHandedMode != "OFF") accent.copy(alpha = 0.24f) else pillBg,
                        borderColor = if (oneHandedMode != "OFF") accent.copy(alpha = 0.6f) else pillBorder,
                        iconTint = if (oneHandedMode != "OFF") accent else textColor,
                        textColor = textColor,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    ) { onSetOneHandedMode(nextOneHand) }
                    GboardToolPill(
                        label = "စာသားပြင်ဆင်",
                        icon = Icons.Rounded.OpenWith,
                        bg = pillBg,
                        borderColor = pillBorder,
                        iconTint = textColor,
                        textColor = textColor,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    ) { onOpenPanel(ActivePanel.CURSOR_TOOLS) }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GboardToolPill(
                        label = "ကလစ်ဘုတ်",
                        icon = Icons.Rounded.ContentPaste,
                        bg = pillBg,
                        borderColor = pillBorder,
                        iconTint = textColor,
                        textColor = textColor,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    ) { onOpenPanel(ActivePanel.CLIPBOARD) }
                    GboardToolPill(
                        label = "ဘာသာပြန်",
                        icon = Icons.Rounded.Translate,
                        bg = pillBg,
                        borderColor = pillBorder,
                        iconTint = textColor,
                        textColor = textColor,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    ) { onOpenPanel(ActivePanel.TRANSLATE) }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GboardToolPill(
                        label = "နံပါတ်ပြား",
                        icon = Icons.Rounded.Dialpad,
                        bg = pillBg,
                        borderColor = pillBorder,
                        iconTint = textColor,
                        textColor = textColor,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    ) { onOpenNumberPad() }
                    GboardToolPill(
                        label = "အရွယ်ပြင်ရန်",
                        icon = Icons.Rounded.Height,
                        bg = pillBg,
                        borderColor = pillBorder,
                        iconTint = textColor,
                        textColor = textColor,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    ) { showResizeControls = true }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GboardToolPill(
                        label = "မျှဝေရန်",
                        icon = Icons.Rounded.Share,
                        bg = pillBg,
                        borderColor = pillBorder,
                        iconTint = textColor,
                        textColor = textColor,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    ) {
                        runCatching {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "မကွေးကီးဘုတ် (MAGWAY KEYBOARD) — Myanmar Unicode Keyboard")
                            }
                            val chooser = Intent.createChooser(sendIntent, "Share MAGWAY KEYBOARD").apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(chooser)
                        }
                    }
                    GboardToolPill(
                        label = "ဆက်တင်များ",
                        icon = Icons.Rounded.Settings,
                        bg = accent.copy(alpha = 0.22f),
                        borderColor = accent.copy(alpha = 0.55f),
                        iconTint = accent,
                        textColor = textColor,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    ) { onOpenSettings() }
                }
            }
        }
    }
}

@Composable
private fun GboardToolPill(
    label: String,
    icon: ImageVector,
    bg: Color,
    borderColor: Color,
    iconTint: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(bg)
            .border(0.9.dp, borderColor, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = label,
            color = textColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = LocalKeyboardFontFamily.current,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}


