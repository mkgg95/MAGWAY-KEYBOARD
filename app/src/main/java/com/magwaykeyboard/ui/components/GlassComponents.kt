package com.magwaykeyboard.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.magwaykeyboard.keyboard.KeyboardMode
import com.magwaykeyboard.theme.KeyboardTheme
import com.magwaykeyboard.ui.theme.StatusError
import com.magwaykeyboard.ui.theme.StatusSuccess
import com.magwaykeyboard.ui.theme.StatusWarning
import java.io.File

val LocalReducedMotion = compositionLocalOf { false }

/**
 * Restrained crisp surface card used across Settings, Home status, and Theme cards.
 * Uses clean hairline border and soft elevation without pervasive neon glow.
 */
@Composable
fun ProductSurfaceCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val reducedMotion = LocalReducedMotion.current
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && pressed && onClick != null) 0.985f else 1f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 150),
        label = "surface_card_scale"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .then(
                if (onClick != null) {
                    Modifier.pointerInput(onClick) {
                        detectTapGestures(
                            onPress = {
                                pressed = true
                                tryAwaitRelease()
                                pressed = false
                            },
                            onTap = { onClick() }
                        )
                    }
                } else {
                    Modifier
                }
            ),
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

/**
 * Alias kept so any existing screen reference continues working seamlessly while adopting the clean card style.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    ProductSurfaceCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = contentPadding,
        content = content
    )
}

/**
 * Minimal glassmorphic showcase surface reserved specifically for Hero / Keyboard Preview headers.
 */
@Composable
fun HeroGlassSurface(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val surface = MaterialTheme.colorScheme.surface
    val container = MaterialTheme.colorScheme.surfaceContainer

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(4.dp, shape, ambientColor = Color.Black.copy(alpha = 0.12f))
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        surface.copy(alpha = 0.96f),
                        container.copy(alpha = 0.92f)
                    )
                )
            )
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun Primary3DButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    content: @Composable RowScope.() -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && pressed && enabled) 0.97f else 1f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 140),
        label = "primary_btn_scale"
    )
    val shape = RoundedCornerShape(14.dp)
    val topColor = if (enabled) accentColor else accentColor.copy(alpha = 0.38f)
    val bottomColor = if (enabled) {
        Color(
            red = (accentColor.red * 0.86f).coerceIn(0f, 1f),
            green = (accentColor.green * 0.86f).coerceIn(0f, 1f),
            blue = (accentColor.blue * 0.90f).coerceIn(0f, 1f),
            alpha = 1f
        )
    } else {
        accentColor.copy(alpha = 0.28f)
    }

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (!enabled) 0.dp else if (pressed) 1.dp else 4.dp,
                shape = shape,
                ambientColor = accentColor.copy(alpha = 0.25f),
                spotColor = accentColor.copy(alpha = 0.30f)
            )
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (enabled) 0.28f else 0.10f),
                        Color.Black.copy(alpha = 0.12f)
                    )
                ),
                shape = shape
            )
            .then(
                if (enabled) {
                    Modifier.pointerInput(onClick) {
                        detectTapGestures(
                            onPress = {
                                pressed = true
                                tryAwaitRelease()
                                pressed = false
                            },
                            onTap = { onClick() }
                        )
                    }
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            CompositionLocalProvider(
                LocalContentColor provides if (enabled) contentColor else contentColor.copy(alpha = 0.55f)
            ) {
                content()
            }
        }
    }
}

@Composable
fun Secondary3DButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    content: @Composable RowScope.() -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && pressed && enabled) 0.975f else 1f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 140),
        label = "secondary_btn_scale"
    )
    val shape = RoundedCornerShape(14.dp)
    val topColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val bottomColor = MaterialTheme.colorScheme.surfaceContainer
    val onSurface = MaterialTheme.colorScheme.onSurface

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (pressed || !enabled) 0.dp else 2.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.12f)
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        if (enabled) topColor else topColor.copy(alpha = 0.5f),
                        if (enabled) bottomColor else bottomColor.copy(alpha = 0.5f)
                    )
                )
            )
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .then(
                if (enabled) {
                    Modifier.pointerInput(onClick) {
                        detectTapGestures(
                            onPress = {
                                pressed = true
                                tryAwaitRelease()
                                pressed = false
                            },
                            onTap = { onClick() }
                        )
                    }
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            CompositionLocalProvider(
                LocalContentColor provides if (enabled) onSurface else onSurface.copy(alpha = 0.45f)
            ) {
                content()
            }
        }
    }
}

@Composable
fun Destructive3DButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    content: @Composable RowScope.() -> Unit
) {
    Primary3DButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        height = height,
        accentColor = StatusError,
        contentColor = Color.White,
        content = content
    )
}

@Composable
fun TertiaryTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        content = content
    )
}

@Composable
fun CompactSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Clean compact list row used inside grouped ProductSurfaceCards for Settings & Home.
 * Uses uniform primary-tinted icon badge and enforces >= 48.dp touch target.
 */
@Composable
fun CompactNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailingValue: String? = null,
    showDivider: Boolean = false,
    onClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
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
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!trailingValue.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = trailingValue,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 64.dp, end = 14.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
            )
        }
    }
}

@Composable
fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    ProductSurfaceCard(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun CompactSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    showDivider: Boolean = false,
    enabled: Boolean = true
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .clickable(enabled = enabled) { onCheckedChange(!checked) }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = checked,
                enabled = enabled,
                onCheckedChange = onCheckedChange
            )
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 14.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
            )
        }
    }
}

@Composable
fun CompactSliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    subtitle: String? = null,
    showDivider: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range
        )
        if (showDivider) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
        }
    }
}

enum class StatusTone { SUCCESS, WARNING, NEUTRAL }

@Composable
fun StatusBadge(
    tone: StatusTone,
    text: String,
    modifier: Modifier = Modifier
) {
    val (color, icon) = when (tone) {
        StatusTone.SUCCESS -> StatusSuccess to Icons.Rounded.CheckCircle
        StatusTone.WARNING -> StatusWarning to Icons.Rounded.ErrorOutline
        StatusTone.NEUTRAL -> MaterialTheme.colorScheme.primary to Icons.Rounded.Info
    }

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.38f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun StatusPill(
    isPositive: Boolean,
    text: String
) {
    StatusBadge(
        tone = if (isPositive) StatusTone.SUCCESS else StatusTone.WARNING,
        text = text
    )
}

@Composable
fun MiniKeyboardPreview(
    theme: KeyboardTheme,
    modifier: Modifier = Modifier,
    mode: KeyboardMode = KeyboardMode.MYANMAR
) {
    val bg1 = Color(theme.backgroundColor).copy(alpha = theme.backgroundOpacity)
    val bg2 = Color(theme.backgroundSecondaryColor).copy(alpha = theme.backgroundOpacity)
    val keyCol = Color(theme.keyColor).copy(alpha = theme.keyOpacity)
    val specialCol = Color(theme.specialKeyColor).copy(alpha = theme.keyOpacity)
    val textCol = Color(theme.keyTextColor)
    val accentCol = Color(theme.accentColor)
    val keyRadius = (theme.cornerRadiusDp * 0.45f).coerceIn(4f, 11f).dp

    val (row1, row2, spaceLabel, symLabel) = when (mode) {
        KeyboardMode.ENGLISH, KeyboardMode.MALAY, KeyboardMode.INDONESIAN, KeyboardMode.JAPANESE, KeyboardMode.CHINESE_PINYIN ->
            PreviewKeys(
                listOf("q", "w", "e", "r", "t", "y", "u", "i"),
                listOf("a", "s", "d", "f", "g", "h", "j", "k"),
                when (mode) {
                    KeyboardMode.JAPANESE -> "日本語 • Romaji"
                    KeyboardMode.CHINESE_PINYIN -> "中文 (拼音)"
                    else -> mode.name.lowercase().replaceFirstChar { it.uppercase() }
                },
                "?123"
            )
        KeyboardMode.THAI ->
            PreviewKeys(
                listOf("ๆ", "ไ", "ำ", "พ", "ะ", "ั", "ี", "ร"),
                listOf("ฟ", "ห", "ก", "ด", "เ", "้", "่", "า"),
                "ไทย",
                "๑๒๓"
            )
        KeyboardMode.KOREAN ->
            PreviewKeys(
                listOf("ㅂ", "ㅈ", "ㄷ", "ㄱ", "ㅅ", "ㅛ", "ㅕ", "ㅑ"),
                listOf("ㅁ", "ㄴ", "ㅇ", "ㄹ", "ㅎ", "ㅗ", "ㅓ", "ㅏ"),
                "한국어",
                "?123"
            )
        KeyboardMode.HINDI ->
            PreviewKeys(
                listOf("क", "ख", "ग", "घ", "च", "छ", "ज", "ट"),
                listOf("ा", "ि", "ी", "ु", "ू", "े", "ो", "्"),
                "हिन्दी",
                "?१२३"
            )
        KeyboardMode.ARABIC ->
            PreviewKeys(
                listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه"),
                listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن"),
                "العربية",
                "١٢٣"
            )
        KeyboardMode.MON ->
            PreviewKeys(
                listOf("ဆ", "တ", "န", "မ", "အ", "ပ", "က", "ၚ"),
                listOf("ေ", "ျ", "ိ", "်", "ါ", "ံ", "ြ", "ု"),
                "မွန်",
                "၁၂၃"
            )
        KeyboardMode.SHAN ->
            PreviewKeys(
                listOf("ၸ", "တ", "ၼ", "မ", "ဢ", "ပ", "ၵ", "င"),
                listOf("ေ", "ျ", "ိ", "်", "ႃ", "ႇ", "ႈ", "ု"),
                "တႆး",
                "႑႒႓"
            )
        else ->
            PreviewKeys(
                listOf("ဆ", "တ", "န", "မ", "အ", "ပ", "က", "င"),
                listOf("ေ", "ျ", "ိ", "်", "ါ", "့", "ြ", "ု"),
                "မကွေး",
                "၁၂၃"
            )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(94.dp)
            .shadow(3.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.verticalGradient(listOf(bg1, bg2)))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
    ) {
        if (!theme.backgroundPhotoPath.isNullOrBlank() && File(theme.backgroundPhotoPath).exists()) {
            AsyncImage(
                model = File(theme.backgroundPhotoPath),
                contentDescription = theme.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bg1.copy(alpha = 0.45f))
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(7.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                row1.forEach { label ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .shadow(1.dp, RoundedCornerShape(keyRadius))
                            .clip(RoundedCornerShape(keyRadius))
                            .background(keyCol)
                            .border(0.5.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(keyRadius)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = label, color = textCol, fontSize = 9.sp)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                row2.forEach { label ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .shadow(1.dp, RoundedCornerShape(keyRadius))
                            .clip(RoundedCornerShape(keyRadius))
                            .background(keyCol)
                            .border(0.5.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(keyRadius)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = label, color = textCol, fontSize = 9.sp)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1.3f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(keyRadius))
                        .background(specialCol),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = symLabel, color = textCol, fontSize = 8.sp)
                }
                Box(
                    modifier = Modifier
                        .weight(3.8f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(keyRadius))
                        .background(keyCol),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = spaceLabel, color = textCol.copy(alpha = 0.85f), fontSize = 8.sp)
                }
                Box(
                    modifier = Modifier
                        .weight(1.4f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(keyRadius))
                        .background(accentCol),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "↵", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private data class PreviewKeys(
    val row1: List<String>,
    val row2: List<String>,
    val spaceLabel: String,
    val symLabel: String
)
