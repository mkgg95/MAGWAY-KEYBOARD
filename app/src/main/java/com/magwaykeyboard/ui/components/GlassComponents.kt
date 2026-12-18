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
import com.magwaykeyboard.theme.KeyPressAnimationStyle
import com.magwaykeyboard.theme.KeyShapeStyle
import com.magwaykeyboard.theme.KeyboardBackdropSurface
import com.magwaykeyboard.theme.resolveKeyShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardCapslock
import androidx.compose.material.icons.rounded.Language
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.magwaykeyboard.keyboard.KeyboardMode
import com.magwaykeyboard.theme.KeyboardTheme
import com.magwaykeyboard.ui.theme.StatusError
import com.magwaykeyboard.ui.theme.StatusSuccess
import com.magwaykeyboard.ui.theme.StatusWarning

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
    val shape = CircleShape
    val useRoyalGloss = accentColor == MaterialTheme.colorScheme.primary
    val topColor = when {
        !enabled -> accentColor.copy(alpha = 0.38f)
        useRoyalGloss -> Color(0xFF3182FF)
        else -> accentColor
    }
    val bottomColor = when {
        !enabled -> accentColor.copy(alpha = 0.28f)
        useRoyalGloss -> Color(0xFF0E47E3)
        else -> Color(
            red = (accentColor.red * 0.86f).coerceIn(0f, 1f),
            green = (accentColor.green * 0.86f).coerceIn(0f, 1f),
            blue = (accentColor.blue * 0.90f).coerceIn(0f, 1f),
            alpha = 1f
        )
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
                elevation = if (!enabled) 0.dp else if (pressed) 2.dp else 6.dp,
                shape = shape,
                ambientColor = topColor.copy(alpha = 0.32f),
                spotColor = bottomColor.copy(alpha = 0.36f)
            )
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (enabled) 0.34f else 0.12f),
                        Color.Black.copy(alpha = 0.10f)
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
            .padding(horizontal = 20.dp),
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
    val shape = CircleShape
    val topColor = MaterialTheme.colorScheme.surface
    val bottomColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
    val tintColor = MaterialTheme.colorScheme.primary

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
                ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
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
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.24f), shape)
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
                LocalContentColor provides if (enabled) tintColor else tintColor.copy(alpha = 0.45f)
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
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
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
 * Clean compact list row used inside grouped ProductSurfaceCards for Settings & Appearance.
 * Supports solid colorful rounded-square icon badges matching the screenshot.
 */
@Composable
fun CompactNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailingValue: String? = null,
    badgeColor: Color? = null,
    showDivider: Boolean = false,
    onClick: () -> Unit
) {
    val resolvedBadgeBg = badgeColor ?: MaterialTheme.colorScheme.primary
    val resolvedTint = if (badgeColor != null) Color.White else MaterialTheme.colorScheme.primary
    val boxColor = if (badgeColor != null) resolvedBadgeBg else MaterialTheme.colorScheme.primaryContainer

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(boxColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = resolvedTint,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (!trailingValue.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = trailingValue,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                modifier = Modifier.padding(start = 66.dp, end = 14.dp),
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
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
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
fun IconSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    badgeColor: Color = MaterialTheme.colorScheme.primary,
    badgeFilled: Boolean = false,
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
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(if (badgeFilled) RoundedCornerShape(10.dp) else CircleShape)
                    .background(if (badgeFilled) badgeColor else badgeColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (badgeFilled) Color.White else badgeColor,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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
    mode: KeyboardMode = KeyboardMode.ENGLISH,
    heightDp: Dp = 132.dp
) {
    val toolbarCol = Color(theme.toolbarColor).copy(alpha = 0.68f)
    val keyCol = Color(theme.keyColor).copy(alpha = theme.keyOpacity)
    val keySecCol = Color(theme.keySecondaryColor).copy(alpha = theme.keyOpacity)
    val specialCol = Color(theme.specialKeyColor).copy(alpha = theme.keyOpacity)
    val borderCol = Color(theme.keyBorderColor)
    val textCol = Color(theme.keyTextColor)
    val accentCol = Color(theme.accentColor)
    val previewCorner = (theme.cornerRadiusDp * 0.55f).coerceIn(3f, 12f)
    val keyShape = resolveKeyShape(
        style = theme.keyShape,
        cornerRadiusDp = previewCorner,
        isSpaceKey = false
    )
    val spaceShape = resolveKeyShape(
        style = theme.keyShape,
        cornerRadiusDp = previewCorner,
        isSpaceKey = true
    )
    val keyWeight = when (theme.fontWeight) {
        com.magwaykeyboard.theme.ThemeFontWeight.NORMAL -> FontWeight.Medium
        com.magwaykeyboard.theme.ThemeFontWeight.MEDIUM -> FontWeight.SemiBold
        com.magwaykeyboard.theme.ThemeFontWeight.SEMIBOLD -> FontWeight.Bold
    }
    val letterFontSize = if (heightDp >= 140.dp) 9.5.sp else 8.5.sp
    val smallLabelSize = if (heightDp >= 140.dp) 8.sp else 7.2.sp
    val iconSize = if (heightDp >= 140.dp) 11.dp else 9.5.dp

    val previewRows = when (mode) {
        KeyboardMode.ENGLISH, KeyboardMode.MALAY, KeyboardMode.INDONESIAN, KeyboardMode.JAPANESE, KeyboardMode.CHINESE_PINYIN ->
            PreviewKeys(
                row1 = listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
                row2 = listOf("A", "S", "D", "F", "G", "H", "J", "K", "L"),
                row3 = listOf("Z", "X", "C", "V", "B", "N", "M"),
                spaceLabel = when (mode) {
                    KeyboardMode.JAPANESE -> "Romaji"
                    KeyboardMode.CHINESE_PINYIN -> "Pinyin"
                    else -> "English"
                },
                symLabel = "123"
            )
        KeyboardMode.FRENCH ->
            PreviewKeys(
                row1 = listOf("A", "Z", "E", "R", "T", "Y", "U", "I", "O", "P"),
                row2 = listOf("Q", "S", "D", "F", "G", "H", "J", "K", "L"),
                row3 = listOf("W", "X", "C", "V", "B", "N", "M"),
                spaceLabel = "Français",
                symLabel = "123"
            )
        KeyboardMode.SPANISH ->
            PreviewKeys(
                row1 = listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
                row2 = listOf("A", "S", "D", "F", "G", "H", "J", "K", "Ñ"),
                row3 = listOf("Z", "X", "C", "V", "B", "N", "M"),
                spaceLabel = "Español",
                symLabel = "123"
            )
        KeyboardMode.GERMAN ->
            PreviewKeys(
                row1 = listOf("Q", "W", "E", "R", "T", "Z", "U", "I", "O", "Ü"),
                row2 = listOf("A", "S", "D", "F", "G", "H", "J", "Ö", "Ä"),
                row3 = listOf("Y", "X", "C", "V", "B", "N", "M"),
                spaceLabel = "Deutsch",
                symLabel = "123"
            )
        KeyboardMode.PORTUGUESE ->
            PreviewKeys(
                row1 = listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
                row2 = listOf("A", "S", "D", "F", "G", "H", "J", "K", "Ç"),
                row3 = listOf("Z", "X", "C", "V", "B", "N", "M"),
                spaceLabel = "Português",
                symLabel = "123"
            )
        KeyboardMode.RUSSIAN ->
            PreviewKeys(
                row1 = listOf("й", "ц", "у", "к", "е", "н", "г", "ш", "щ", "з"),
                row2 = listOf("ф", "ы", "в", "а", "п", "р", "о", "л", "д"),
                row3 = listOf("я", "ч", "с", "м", "и", "т", "ь"),
                spaceLabel = "Русский",
                symLabel = "123"
            )
        KeyboardMode.THAI ->
            PreviewKeys(
                row1 = listOf("ๆ", "ไ", "ำ", "พ", "ะ", "ั", "ี", "ร", "น", "ย"),
                row2 = listOf("ฟ", "ห", "ก", "ด", "เ", "้", "่", "า", "ส"),
                row3 = listOf("ผ", "ป", "แ", "อ", "ิ", "ื", "ท"),
                spaceLabel = "ไทย",
                symLabel = "๑๒๓"
            )
        KeyboardMode.KOREAN ->
            PreviewKeys(
                row1 = listOf("ㅂ", "ㅈ", "ㄷ", "ㄱ", "ㅅ", "ㅛ", "ㅕ", "ㅑ", "ㅐ", "ㅔ"),
                row2 = listOf("ㅁ", "ㄴ", "ㅇ", "ㄹ", "ㅎ", "ㅗ", "ㅓ", "ㅏ", "ㅣ"),
                row3 = listOf("ㅋ", "ㅌ", "ㅊ", "ㅍ", "ㅠ", "ㅜ", "ㅡ"),
                spaceLabel = "한국어",
                symLabel = "123"
            )
        KeyboardMode.HINDI ->
            PreviewKeys(
                row1 = listOf("क", "ख", "ग", "घ", "च", "छ", "ज", "ट", "ठ", "ड"),
                row2 = listOf("ा", "ि", "ी", "ु", "ू", "े", "ो", "्", "त"),
                row3 = listOf("प", "फ", "ब", "भ", "म", "य", "र"),
                spaceLabel = "हिन्दी",
                symLabel = "१२३"
            )
        KeyboardMode.ARABIC ->
            PreviewKeys(
                row1 = listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح"),
                row2 = listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م"),
                row3 = listOf("ئ", "ء", "ؤ", "ر", "لا", "ى", "ة"),
                spaceLabel = "العربية",
                symLabel = "١٢٣"
            )
        KeyboardMode.MON ->
            PreviewKeys(
                row1 = listOf("ဆ", "တ", "န", "မ", "အ", "ပ", "က", "င", "သ", "ၚ"),
                row2 = listOf("ေ", "ျ", "ိ", "်", "ါ", "ံ", "ြ", "ု", "ူ"),
                row3 = listOf("ၜ", "ၝ", "ၞ", "ၟ", "ည", "ယ", "ဝ"),
                spaceLabel = "မွန်",
                symLabel = "၁၂၃"
            )
        KeyboardMode.SHAN ->
            PreviewKeys(
                row1 = listOf("ၸ", "တ", "ၼ", "မ", "ဢ", "ပ", "ၵ", "င", "သ", "ႁ"),
                row2 = listOf("ေ", "ျ", "ိ", "်", "ႃ", "ႇ", "ႈ", "ု", "ူ"),
                row3 = listOf("ၽ", "ထ", "ၶ", "လ", "ၺ", "ယ", "ဝ"),
                spaceLabel = "တႆး",
                symLabel = "႑႒႓"
            )
        else ->
            PreviewKeys(
                row1 = listOf("ဆ", "တ", "န", "မ", "အ", "ပ", "က", "င", "သ", "စ"),
                row2 = listOf("ေ", "ျ", "ိ", "်", "ါ", "့", "ြ", "ု", "ူ"),
                row3 = listOf("ဖ", "ထ", "ခ", "လ", "ဘ", "ည", "ဝ"),
                spaceLabel = "မြန်မာ Unicode",
                symLabel = "၁၂၃"
            )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp)
            .shadow((theme.shadowIntensity * 4f).dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, borderCol.copy(alpha = 0.60f), RoundedCornerShape(12.dp))
    ) {
        KeyboardBackdropSurface(
            theme = theme,
            performanceMode = false,
            reducedMotion = true,
            isMiniPreview = true,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.5.dp)
        ) {
            // Compact top suggestion/tool strip matching real keyboard
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(toolbarCol)
                    .padding(horizontal = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(14.dp, 4.dp).clip(CircleShape).background(accentCol.copy(alpha = 0.85f)))
                Box(modifier = Modifier.size(12.dp, 4.dp).clip(CircleShape).background(textCol.copy(alpha = 0.28f)))
                Box(modifier = Modifier.size(12.dp, 4.dp).clip(CircleShape).background(textCol.copy(alpha = 0.28f)))
                Spacer(modifier = Modifier.weight(1f))
                Text(text = "😊", fontSize = 7.5.sp, maxLines = 1)
            }

            // Row 1: Q W E R T Y U I O P
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                previewRows.row1.forEach { label ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .shadow((theme.shadowIntensity * 1.4f).dp, keyShape)
                            .clip(keyShape)
                            .background(Brush.verticalGradient(listOf(keyCol, keySecCol)))
                            .border(theme.keyBorderWidthDp.coerceAtLeast(0.4f).dp, borderCol, keyShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = textCol,
                            fontSize = letterFontSize,
                            fontWeight = keyWeight,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Row 2: A S D F G H J K L (centered with side inset)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Spacer(modifier = Modifier.weight(0.45f))
                previewRows.row2.forEach { label ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .shadow((theme.shadowIntensity * 1.4f).dp, keyShape)
                            .clip(keyShape)
                            .background(Brush.verticalGradient(listOf(keyCol, keySecCol)))
                            .border(theme.keyBorderWidthDp.coerceAtLeast(0.4f).dp, borderCol, keyShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = textCol,
                            fontSize = letterFontSize,
                            fontWeight = keyWeight,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(0.45f))
            }

            // Row 3: Shift + Z X C V B N M + Backspace
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1.35f)
                        .fillMaxSize()
                        .clip(keyShape)
                        .background(specialCol)
                        .border(theme.keyBorderWidthDp.coerceAtLeast(0.4f).dp, borderCol, keyShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardCapslock,
                        contentDescription = "Shift",
                        tint = textCol,
                        modifier = Modifier.size(iconSize)
                    )
                }
                previewRows.row3.forEach { label ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .shadow((theme.shadowIntensity * 1.4f).dp, keyShape)
                            .clip(keyShape)
                            .background(Brush.verticalGradient(listOf(keyCol, keySecCol)))
                            .border(theme.keyBorderWidthDp.coerceAtLeast(0.4f).dp, borderCol, keyShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = textCol,
                            fontSize = letterFontSize,
                            fontWeight = keyWeight,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1.35f)
                        .fillMaxSize()
                        .clip(keyShape)
                        .background(specialCol)
                        .border(theme.keyBorderWidthDp.coerceAtLeast(0.4f).dp, borderCol, keyShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "Backspace",
                        tint = textCol,
                        modifier = Modifier.size(iconSize)
                    )
                }
            }

            // Row 4: 123 | Globe | English (Spacebar) | Enter
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1.35f)
                        .fillMaxSize()
                        .clip(keyShape)
                        .background(specialCol)
                        .border(theme.keyBorderWidthDp.coerceAtLeast(0.4f).dp, borderCol, keyShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = previewRows.symLabel,
                        color = textCol,
                        fontSize = smallLabelSize,
                        fontWeight = keyWeight,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxSize()
                        .clip(keyShape)
                        .background(specialCol)
                        .border(theme.keyBorderWidthDp.coerceAtLeast(0.4f).dp, borderCol, keyShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = "Globe",
                        tint = textCol,
                        modifier = Modifier.size(iconSize)
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(4.1f)
                        .fillMaxSize()
                        .clip(spaceShape)
                        .background(Brush.verticalGradient(listOf(keyCol, keySecCol)))
                        .border(theme.keyBorderWidthDp.coerceAtLeast(0.4f).dp, borderCol, spaceShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = previewRows.spaceLabel,
                        color = textCol.copy(alpha = 0.88f),
                        fontSize = smallLabelSize,
                        fontWeight = keyWeight,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1.45f)
                        .fillMaxSize()
                        .clip(keyShape)
                        .background(accentCol),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardReturn,
                        contentDescription = "Enter",
                        tint = Color.White,
                        modifier = Modifier.size(iconSize)
                    )
                }
            }
        }
    }
}

private enum class PreviewLayoutTab(val label: String) {
    ENGLISH("QWERTY"),
    MYANMAR("မြန်မာ"),
    SYMBOLS("123 & Sym"),
    EMOJI("Emoji 😊")
}

@Composable
fun InteractiveKeyboardPreview(
    theme: KeyboardTheme,
    modifier: Modifier = Modifier
) {
    var typedText by remember { mutableStateOf("Hello Magway ") }
    var activeTab by remember { mutableStateOf(PreviewLayoutTab.ENGLISH) }
    var shifted by remember { mutableStateOf(false) }

    val mode = when (activeTab) {
        PreviewLayoutTab.ENGLISH -> KeyboardMode.ENGLISH
        PreviewLayoutTab.SYMBOLS -> KeyboardMode.SYMBOLS_1
        else -> KeyboardMode.MYANMAR
    }
    val rows = remember(mode, shifted) {
        com.magwaykeyboard.keyboard.KeyboardLayout.rowsFor(
            mode = mode,
            shifted = shifted,
            useMyanmarDigits = false,
            showLanguageSwitch = true,
            activeLanguageLabel = if (activeTab == PreviewLayoutTab.ENGLISH) "EN" else "MY"
        )
    }

    val textCol = Color(theme.keyTextColor)
    val accentCol = Color(theme.accentColor)
    val toolbarCol = Color(theme.toolbarColor).copy(alpha = 0.62f)
    val keyFontWeight = when (theme.fontWeight) {
        com.magwaykeyboard.theme.ThemeFontWeight.NORMAL -> FontWeight.Normal
        com.magwaykeyboard.theme.ThemeFontWeight.MEDIUM -> FontWeight.Medium
        com.magwaykeyboard.theme.ThemeFontWeight.SEMIBOLD -> FontWeight.SemiBold
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = typedText.ifEmpty { "Tap keys below to test..." },
                color = if (typedText.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            TextButton(onClick = { typedText = "" }) {
                Text("Clear")
            }
        }

        // Layout switcher bar: Myanmar / QWERTY English / 123 Symbols / Emoji Toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PreviewLayoutTab.entries.forEach { tab ->
                val selected = activeTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) accentCol.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainer)
                        .border(
                            1.dp,
                            if (selected) accentCol else MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            activeTab = tab
                            shifted = false
                        }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) accentCol else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, Color(theme.keyBorderColor), RoundedCornerShape(16.dp))
        ) {
            KeyboardBackdropSurface(
                theme = theme,
                performanceMode = false,
                reducedMotion = false,
                isMiniPreview = false,
                modifier = Modifier.matchParentSize()
            )

            Column(
                modifier = Modifier.padding(6.dp),
                verticalArrangement = Arrangement.spacedBy((theme.keySpacingDp * 1.1f).dp)
            ) {
                // Toolbar inside Preview matching real IME top bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(toolbarCol)
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("မင်္ဂလာပါ", "မကွေး", "ကျေးဇူး").forEach { chip ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(accentCol.copy(alpha = 0.18f))
                                    .clickable { typedText += "$chip " }
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(text = chip, color = textCol, fontSize = 10.sp)
                            }
                        }
                    }
                    Text(
                        text = if (activeTab == PreviewLayoutTab.EMOJI) "ABC" else "😊",
                        fontSize = 14.sp,
                        color = textCol,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                activeTab = if (activeTab == PreviewLayoutTab.EMOJI) PreviewLayoutTab.MYANMAR else PreviewLayoutTab.EMOJI
                            }
                            .padding(horizontal = 6.dp)
                    )
                }

                if (activeTab == PreviewLayoutTab.EMOJI) {
                    val sampleEmojis = listOf(
                        "😊", "❤️", "🙏", "🇲🇲", "🔥", "🎉", "😂", "✨",
                        "🥰", "👍", "🌸", "🌟", "💯", "🥳", "😍", "😎",
                        "🎶", "🫶", "🌈", "🦋", "☕", "🍀", "💎", "🚀"
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        sampleEmojis.chunked(8).forEach { emojiRow ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                emojiRow.forEach { emoji ->
                                    val keyShape = resolveKeyShape(theme.keyShape, theme.cornerRadiusDp)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .clip(keyShape)
                                            .background(Color(theme.keyColor).copy(alpha = theme.keyOpacity))
                                            .border(
                                                theme.keyBorderWidthDp.coerceAtLeast(0.4f).dp,
                                                Color(theme.keyBorderColor),
                                                keyShape
                                            )
                                            .clickable { typedText += emoji },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = emoji, fontSize = 18.sp)
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val btnShape = resolveKeyShape(theme.keyShape, theme.cornerRadiusDp)
                            Box(
                                modifier = Modifier
                                    .weight(1.5f)
                                    .fillMaxSize()
                                    .clip(btnShape)
                                    .background(Color(theme.specialKeyColor).copy(alpha = theme.keyOpacity))
                                    .clickable { activeTab = PreviewLayoutTab.MYANMAR },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("ABC", color = textCol, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(4f)
                                    .fillMaxSize()
                                    .clip(resolveKeyShape(theme.keyShape, theme.cornerRadiusDp, isSpaceKey = true))
                                    .background(Color(theme.keyColor).copy(alpha = theme.keyOpacity))
                                    .clickable { typedText += " " },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Space", color = textCol.copy(alpha = 0.78f), fontSize = 11.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1.5f)
                                    .fillMaxSize()
                                    .clip(btnShape)
                                    .background(Color(theme.specialKeyColor).copy(alpha = theme.keyOpacity))
                                    .clickable {
                                        if (typedText.isNotEmpty()) {
                                            val del = com.magwaykeyboard.engine.BackspaceHandler.computeDeleteLength(typedText)
                                            typedText = typedText.dropLast(del.coerceAtLeast(1))
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("⌫", color = textCol, fontSize = 13.sp)
                            }
                        }
                    }
                } else {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp),
                            horizontalArrangement = Arrangement.spacedBy(theme.keySpacingDp.dp)
                        ) {
                            row.forEach { key ->
                                var isPressed by remember { mutableStateOf(false) }
                                val targetScale = when {
                                    !isPressed || theme.pressAnimation == KeyPressAnimationStyle.NONE -> 1f
                                    theme.pressAnimation == KeyPressAnimationStyle.BOUNCE_3D -> 0.88f
                                    else -> theme.pressedScale.coerceIn(0.88f, 0.99f)
                                }
                                val scale by animateFloatAsState(
                                    targetValue = targetScale,
                                    animationSpec = tween(durationMillis = 85),
                                    label = "preview_key_scale"
                                )
                                val isEnter = key.type == com.magwaykeyboard.keyboard.KeyType.ENTER
                                val isAction = key.type != com.magwaykeyboard.keyboard.KeyType.CHARACTER && key.type != com.magwaykeyboard.keyboard.KeyType.SPACE
                                val bg = when {
                                    isEnter -> accentCol
                                    isPressed -> Color(theme.pressedKeyColor).copy(alpha = 0.60f)
                                    key.type == com.magwaykeyboard.keyboard.KeyType.SHIFT && shifted -> accentCol.copy(alpha = 0.35f)
                                    isAction -> Color(theme.specialKeyColor).copy(alpha = theme.keyOpacity)
                                    else -> Color(theme.keyColor).copy(alpha = theme.keyOpacity)
                                }
                                val keyShape = resolveKeyShape(
                                    style = theme.keyShape,
                                    cornerRadiusDp = theme.cornerRadiusDp,
                                    isSpaceKey = key.type == com.magwaykeyboard.keyboard.KeyType.SPACE
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(key.weight)
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            scaleX = scale
                                            scaleY = scale
                                        }
                                        .clip(keyShape)
                                        .background(bg)
                                        .border(
                                            theme.keyBorderWidthDp.coerceAtLeast(0.4f).dp,
                                            if (isPressed) accentCol else Color(theme.keyBorderColor),
                                            keyShape
                                        )
                                        .pointerInput(key, mode, shifted) {
                                            detectTapGestures(
                                                onPress = {
                                                    isPressed = true
                                                    val ok = tryAwaitRelease()
                                                    isPressed = false
                                                    if (ok) {
                                                        when (key.type) {
                                                            com.magwaykeyboard.keyboard.KeyType.SHIFT -> shifted = !shifted
                                                            com.magwaykeyboard.keyboard.KeyType.MODE_SWITCH -> {
                                                                activeTab = if (activeTab == PreviewLayoutTab.SYMBOLS) PreviewLayoutTab.MYANMAR else PreviewLayoutTab.SYMBOLS
                                                                shifted = false
                                                            }
                                                            com.magwaykeyboard.keyboard.KeyType.LANGUAGE_SWITCH -> {
                                                                activeTab = if (activeTab == PreviewLayoutTab.ENGLISH) PreviewLayoutTab.MYANMAR else PreviewLayoutTab.ENGLISH
                                                                shifted = false
                                                            }
                                                            com.magwaykeyboard.keyboard.KeyType.BACKSPACE -> {
                                                                if (typedText.isNotEmpty()) {
                                                                    val del = com.magwaykeyboard.engine.BackspaceHandler.computeDeleteLength(typedText)
                                                                    typedText = typedText.dropLast(del.coerceAtLeast(1))
                                                                }
                                                            }
                                                            com.magwaykeyboard.keyboard.KeyType.ENTER -> typedText += "\n"
                                                            com.magwaykeyboard.keyboard.KeyType.SPACE -> typedText += " "
                                                            com.magwaykeyboard.keyboard.KeyType.CHARACTER -> {
                                                                if (activeTab == PreviewLayoutTab.MYANMAR) {
                                                                    val res = com.magwaykeyboard.engine.UnicodeComposer.compose(typedText, key.output, false)
                                                                    val trimmed = if (res.deleteBeforeCursor > 0) typedText.dropLast(res.deleteBeforeCursor.coerceAtMost(typedText.length)) else typedText
                                                                    typedText = trimmed + res.commitText
                                                                } else {
                                                                    typedText += key.output
                                                                }
                                                                if (shifted) shifted = false
                                                            }
                                                            else -> Unit
                                                        }
                                                    }
                                                }
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    val display = when (key.type) {
                                        com.magwaykeyboard.keyboard.KeyType.SHIFT -> "⇧"
                                        com.magwaykeyboard.keyboard.KeyType.BACKSPACE -> "⌫"
                                        com.magwaykeyboard.keyboard.KeyType.LANGUAGE_SWITCH -> "🌐"
                                        com.magwaykeyboard.keyboard.KeyType.ENTER -> "↵"
                                        com.magwaykeyboard.keyboard.KeyType.SPACE -> if (activeTab == PreviewLayoutTab.ENGLISH) "English (US)" else "မကွေး • Unicode"
                                        else -> key.label
                                    }
                                    Text(
                                        text = display,
                                        color = if (isEnter) Color.White else textCol,
                                        fontSize = if (key.type == com.magwaykeyboard.keyboard.KeyType.SPACE) 10.sp else 13.sp,
                                        fontWeight = keyFontWeight,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class PreviewKeys(
    val row1: List<String>,
    val row2: List<String>,
    val row3: List<String>,
    val spaceLabel: String,
    val symLabel: String
)
