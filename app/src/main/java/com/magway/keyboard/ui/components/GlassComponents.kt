package com.magway.keyboard.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.magway.keyboard.theme.CornerRibbonBowBadge
import com.magway.keyboard.theme.DecorationLayer
import com.magway.keyboard.theme.EmbossedKeycapOverlay
import com.magway.keyboard.theme.KeyPressAnimationStyle
import com.magway.keyboard.theme.KeyShapeStyle
import com.magway.keyboard.theme.KeyboardBackdropSurface
import com.magway.keyboard.theme.KeycapGlossOverlay
import com.magway.keyboard.theme.StyledKeyLabel
import com.magway.keyboard.theme.ThemeDecorationsOverlay
import com.magway.keyboard.theme.computeKeycapBevelColor
import com.magway.keyboard.theme.resolveKeyOverrideFor
import com.magway.keyboard.theme.resolveKeyShape
import com.magway.keyboard.theme.resolveReadableToolbarTextColor
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardCapslock
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.magway.keyboard.keyboard.KeyboardMode
import com.magway.keyboard.theme.KeyboardTheme
import com.magway.keyboard.ui.theme.LightDisabledContainer
import com.magway.keyboard.ui.theme.LightDisabledContent
import com.magway.keyboard.ui.theme.LightPrimaryGlossBottom
import com.magway.keyboard.ui.theme.LightPrimaryGlossTop
import com.magway.keyboard.ui.theme.NotoMyanmarFontFamily
import com.magway.keyboard.ui.theme.StatusError
import com.magway.keyboard.ui.theme.StatusSuccess
import com.magway.keyboard.ui.theme.StatusWarning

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
    val shape = RoundedCornerShape(22.dp)
    val reducedMotion = LocalReducedMotion.current
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && pressed && onClick != null) 0.985f else 1f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 150),
        label = "surface_card_scale"
    )
    val lipHeight = if (pressed && onClick != null) 1.dp else 3.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (pressed && onClick != null) 4.dp else 14.dp,
                shape = shape,
                ambientColor = Color(0xFF38BDF8).copy(alpha = 0.22f),
                spotColor = Color.Black.copy(alpha = 0.68f)
            )
            .clip(shape)
            .background(Color(0xFF070C18))
            .padding(bottom = lipHeight)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xF5233252),
                        Color(0xF5162138),
                        Color(0xF510182B)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF93C5FD).copy(alpha = 0.44f),
                        Color(0xFF38BDF8).copy(alpha = 0.16f),
                        Color(0xFF0F172A).copy(alpha = 0.60f)
                    )
                ),
                shape = shape
            )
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
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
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
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = Color(0xFF38BDF8).copy(alpha = 0.26f),
                spotColor = Color.Black.copy(alpha = 0.70f)
            )
            .clip(shape)
            .background(Color(0xFF070C18))
            .padding(bottom = 3.5.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xF5263759),
                        Color(0xF5151F35),
                        Color(0xF50F1629)
                    )
                )
            )
            .border(
                width = 1.1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color(0xFF7DD3FC).copy(alpha = 0.50f),
                        Color(0xFF3B82F6).copy(alpha = 0.18f)
                    )
                ),
                shape = shape
            )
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
    val haptic = LocalHapticFeedback.current
    var pressed by remember { mutableStateOf(false) }

    val pressOffsetY by animateDpAsState(
        targetValue = if (!reducedMotion && pressed && enabled) 3.5.dp else 0.dp,
        animationSpec = if (reducedMotion) tween(0) else spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "primary_btn_offset"
    )
    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && pressed && enabled) 0.98f else 1f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 120),
        label = "primary_btn_scale"
    )

    val shape = CircleShape
    val depthLip = 4.dp
    val useBrandGradient = accentColor == MaterialTheme.colorScheme.primary
    val leftTopColor = when {
        !enabled -> LightDisabledContainer
        useBrandGradient -> Color(0xFF7C3AED)
        else -> accentColor
    }
    val rightBottomColor = when {
        !enabled -> LightDisabledContainer
        useBrandGradient -> Color(0xFF0284C7)
        else -> Color(
            red = (accentColor.red * 0.76f).coerceIn(0f, 1f),
            green = (accentColor.green * 0.80f).coerceIn(0f, 1f),
            blue = (accentColor.blue * 0.86f).coerceIn(0f, 1f),
            alpha = 1f
        )
    }
    val resolvedTextColor = when {
        !enabled -> LightDisabledContent
        useBrandGradient -> Color.White
        accentColor.luminance() > 0.52f -> Color(0xFF041320)
        else -> Color.White
    }
    val baseLipColor = when {
        !enabled -> Color.Transparent
        useBrandGradient -> Color(0xFF2E1065)
        else -> Color(
            red = (accentColor.red * 0.48f).coerceIn(0f, 1f),
            green = (accentColor.green * 0.48f).coerceIn(0f, 1f),
            blue = (accentColor.blue * 0.56f).coerceIn(0f, 1f),
            alpha = 1f
        )
    }

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .height(height + depthLip)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (enabled) {
                    Modifier.pointerInput(onClick) {
                        detectTapGestures(
                            onPress = {
                                pressed = true
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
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
    ) {
        // 3D base lip underneath the raised cap
        if (enabled) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
                    .align(Alignment.BottomCenter)
                    .shadow(
                        elevation = if (pressed) 1.dp else 6.dp,
                        shape = shape,
                        ambientColor = baseLipColor.copy(alpha = 0.28f),
                        spotColor = baseLipColor.copy(alpha = 0.36f)
                    )
                    .clip(shape)
                    .background(baseLipColor)
            )
        }

        // Raised interactive 3D cap with top specular reflection
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = pressOffsetY)
                .clip(shape)
                .background(Brush.horizontalGradient(listOf(leftTopColor, rightBottomColor)))
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (enabled) 0.50f else 0.25f),
                            Color.White.copy(alpha = 0.08f)
                        )
                    ),
                    shape = shape
                )
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides if (enabled) resolvedTextColor else LightDisabledContent
                ) {
                    content()
                }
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
    val haptic = LocalHapticFeedback.current
    var pressed by remember { mutableStateOf(false) }

    val pressOffsetY by animateDpAsState(
        targetValue = if (!reducedMotion && pressed && enabled) 3.dp else 0.dp,
        animationSpec = if (reducedMotion) tween(0) else spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "secondary_btn_offset"
    )
    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && pressed && enabled) 0.98f else 1f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 120),
        label = "secondary_btn_scale"
    )

    val shape = CircleShape
    val depthLip = 3.dp
    val topColor = if (enabled) Color(0xFF2A3C5E) else LightDisabledContainer
    val bottomColor = if (enabled) Color(0xFF17223B) else LightDisabledContainer
    val baseLipColor = if (enabled) Color(0xFF0A101E) else Color.Transparent
    val tintColor = if (enabled) Color(0xFFF0F9FF) else LightDisabledContent

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .height(height + depthLip)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (enabled) {
                    Modifier.pointerInput(onClick) {
                        detectTapGestures(
                            onPress = {
                                pressed = true
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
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
    ) {
        if (enabled) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
                    .align(Alignment.BottomCenter)
                    .shadow(
                        elevation = if (pressed) 1.dp else 5.dp,
                        shape = shape,
                        ambientColor = Color(0xFF38BDF8).copy(alpha = 0.22f)
                    )
                    .clip(shape)
                    .background(baseLipColor)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = pressOffsetY)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        if (enabled) {
                            listOf(
                                Color(0xFF7DD3FC).copy(alpha = 0.45f),
                                Color(0xFF3B82F6).copy(alpha = 0.18f)
                            )
                        } else {
                            listOf(MaterialTheme.colorScheme.outline, MaterialTheme.colorScheme.outline)
                        }
                    ),
                    shape = shape
                )
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides tintColor
                ) {
                    content()
                }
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
    val tint = if (enabled) Color(0xFF7DD3FC) else LightDisabledContent
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .clip(CircleShape)
            .background(if (enabled) Color(0xFF090E1A) else Color.Transparent)
            .padding(bottom = if (enabled) 2.dp else 0.dp)
            .clip(CircleShape)
            .background(
                if (enabled) {
                    Brush.verticalGradient(listOf(Color(0xFF243554), Color(0xFF162138)))
                } else {
                    Brush.verticalGradient(listOf(LightDisabledContainer, LightDisabledContainer))
                }
            )
            .border(
                width = 1.dp,
                color = if (enabled) Color(0xFF7DD3FC).copy(alpha = 0.36f) else Color.Transparent,
                shape = CircleShape
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            CompositionLocalProvider(LocalContentColor provides tint) {
                content()
            }
        }
    }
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
                    .size(42.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(13.dp),
                        ambientColor = resolvedBadgeBg.copy(alpha = 0.45f),
                        spotColor = resolvedBadgeBg.copy(alpha = 0.50f)
                    )
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                resolvedBadgeBg.copy(
                                    red = (resolvedBadgeBg.red + 0.14f).coerceAtMost(1f),
                                    green = (resolvedBadgeBg.green + 0.14f).coerceAtMost(1f),
                                    blue = (resolvedBadgeBg.blue + 0.14f).coerceAtMost(1f)
                                ),
                                resolvedBadgeBg.copy(
                                    red = (resolvedBadgeBg.red * 0.72f).coerceAtLeast(0f),
                                    green = (resolvedBadgeBg.green * 0.72f).coerceAtLeast(0f),
                                    blue = (resolvedBadgeBg.blue * 0.88f).coerceAtLeast(0f)
                                )
                            )
                        )
                    )
                    .border(
                        width = 0.9.dp,
                        color = Color.White.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(13.dp)
                    ),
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
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                    fontWeight = FontWeight.SemiBold,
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
                    .size(42.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(13.dp),
                        ambientColor = accentColor.copy(alpha = 0.45f)
                    )
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                accentColor.copy(
                                    red = (accentColor.red + 0.14f).coerceAtMost(1f),
                                    green = (accentColor.green + 0.14f).coerceAtMost(1f),
                                    blue = (accentColor.blue + 0.14f).coerceAtMost(1f)
                                ),
                                accentColor.copy(
                                    red = (accentColor.red * 0.72f).coerceAtLeast(0f),
                                    green = (accentColor.green * 0.72f).coerceAtLeast(0f),
                                    blue = (accentColor.blue * 0.88f).coerceAtLeast(0f)
                                )
                            )
                        )
                    )
                    .border(0.9.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(13.dp)),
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
            val badgeShape = if (badgeFilled) RoundedCornerShape(12.dp) else CircleShape
            Box(
                modifier = Modifier
                    .size(if (badgeFilled) 38.dp else 36.dp)
                    .shadow(
                        elevation = if (badgeFilled) 8.dp else 4.dp,
                        shape = badgeShape,
                        ambientColor = badgeColor.copy(alpha = if (badgeFilled) 0.45f else 0.25f)
                    )
                    .clip(badgeShape)
                    .background(
                        if (badgeFilled) {
                            Brush.linearGradient(
                                listOf(
                                    badgeColor.copy(
                                        red = (badgeColor.red + 0.12f).coerceAtMost(1f),
                                        green = (badgeColor.green + 0.12f).coerceAtMost(1f),
                                        blue = (badgeColor.blue + 0.12f).coerceAtMost(1f)
                                    ),
                                    badgeColor.copy(
                                        red = (badgeColor.red * 0.68f).coerceAtLeast(0f),
                                        green = (badgeColor.green * 0.68f).coerceAtLeast(0f),
                                        blue = (badgeColor.blue * 0.82f).coerceAtLeast(0f)
                                    )
                                )
                            )
                        } else {
                            Brush.verticalGradient(
                                listOf(
                                    badgeColor.copy(alpha = 0.28f),
                                    badgeColor.copy(alpha = 0.14f)
                                )
                            )
                        }
                    )
                    .border(
                        width = 0.9.dp,
                        color = if (badgeFilled) Color.White.copy(alpha = 0.38f) else badgeColor.copy(alpha = 0.48f),
                        shape = badgeShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (badgeFilled) Color.White else badgeColor.copy(
                        red = (badgeColor.red + 0.22f).coerceAtMost(1f),
                        green = (badgeColor.green + 0.22f).coerceAtMost(1f),
                        blue = (badgeColor.blue + 0.22f).coerceAtMost(1f)
                    ),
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

/**
 * Signature sculpted pill slider used across Settings, Preview, and Theme Editor Studio.
 * Replaces the stock Material line+dot slider with a recessed groove track, gradient fill,
 * precision tick dots, and a dual-grip tactile fader thumb that lifts with spring motion.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MagwaySlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    steps: Int = 0,
    compact: Boolean = false,
    showTicks: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
    onActiveChange: ((Boolean) -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isDragged by interactionSource.collectIsDraggedAsState()
    val isPressed by interactionSource.collectIsPressedAsState()
    val isActive = isDragged || isPressed

    LaunchedEffect(isActive) {
        onActiveChange?.invoke(isActive)
    }

    val thumbScale by animateFloatAsState(
        targetValue = if (isActive) 1.12f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "magway_slider_thumb_scale"
    )
    val thumbElevation by animateDpAsState(
        targetValue = if (isActive) 10.dp else 4.dp,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 450f),
        label = "magway_slider_thumb_elevation"
    )
    val activeTrackHeight by animateDpAsState(
        targetValue = when {
            compact && isActive -> 10.dp
            compact -> 8.dp
            isActive -> 13.dp
            else -> 11.dp
        },
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 450f),
        label = "magway_slider_track_height"
    )

    val thumbWidth = if (compact) 24.dp else 28.dp
    val thumbHeight = if (compact) 20.dp else 23.dp
    val thumbCorner = if (compact) 8.dp else 9.dp
    val gripHeight = if (compact) 7.dp else 9.dp

    Slider(
        value = value.coerceIn(valueRange.start, valueRange.endInclusive),
        onValueChange = onValueChange,
        valueRange = valueRange,
        enabled = enabled,
        steps = steps,
        interactionSource = interactionSource,
        onValueChangeFinished = onValueChangeFinished,
        modifier = modifier.fillMaxWidth(),
        thumb = {
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = thumbScale
                        scaleY = thumbScale
                    }
                    .size(width = thumbWidth, height = thumbHeight)
                    .shadow(
                        elevation = if (enabled) thumbElevation else 0.dp,
                        shape = RoundedCornerShape(thumbCorner),
                        ambientColor = colorScheme.primary.copy(alpha = 0.35f),
                        spotColor = colorScheme.primary.copy(alpha = 0.45f)
                    )
                    .clip(RoundedCornerShape(thumbCorner))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                colorScheme.surface,
                                colorScheme.surfaceContainerLow
                            )
                        )
                    )
                    .border(
                        width = if (isActive) 2.dp else 1.5.dp,
                        color = if (enabled) {
                            if (isActive) colorScheme.primary else colorScheme.primary.copy(alpha = 0.75f)
                        } else {
                            colorScheme.outline
                        },
                        shape = RoundedCornerShape(thumbCorner)
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Soft upper specular reflection on the fader knob
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .align(Alignment.TopCenter)
                        .background(Color.White.copy(alpha = 0.45f))
                )
                // Dual tactile grip lines
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(2) {
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(gripHeight)
                                .clip(CircleShape)
                                .background(
                                    if (enabled) {
                                        if (isActive) colorScheme.primary else colorScheme.primary.copy(alpha = 0.65f)
                                    } else {
                                        colorScheme.outline
                                    }
                                )
                        )
                    }
                }
            }
        },
        track = { sliderState ->
            val span = (sliderState.valueRange.endInclusive - sliderState.valueRange.start)
                .takeIf { it > 0f } ?: 1f
            val fraction = ((sliderState.value - sliderState.valueRange.start) / span)
                .coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(activeTrackHeight)
                    .clip(CircleShape)
                    .background(colorScheme.surfaceContainerHigh)
                    .border(
                        width = 0.8.dp,
                        color = colorScheme.outline.copy(alpha = 0.50f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.CenterStart
            ) {
                if (showTicks) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(5) {
                            Box(
                                modifier = Modifier
                                    .size(if (compact) 2.5.dp else 3.dp)
                                    .clip(CircleShape)
                                    .background(colorScheme.onSurfaceVariant.copy(alpha = 0.28f))
                            )
                        }
                    }
                }

                if (fraction > 0.005f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = if (enabled) {
                                        listOf(
                                            colorScheme.primary,
                                            colorScheme.secondary
                                        )
                                    } else {
                                        listOf(
                                            colorScheme.outline,
                                            colorScheme.outline.copy(alpha = 0.7f)
                                        )
                                    }
                                )
                            )
                    ) {
                        // Delicate glossy highlight across the top edge of the active fill
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(activeTrackHeight * 0.36f)
                                .align(Alignment.TopCenter)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.White.copy(alpha = 0.38f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }
                }
            }
        }
    )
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
    var isDragging by remember { mutableStateOf(false) }
    val badgeBg by animateColorAsState(
        targetValue = if (isDragging) Color(0xFF0284C7) else Color(0xFF1A3658),
        animationSpec = tween(160),
        label = "slider_badge_bg"
    )
    val badgeFg by animateColorAsState(
        targetValue = if (isDragging) Color.White else Color(0xFFBAE6FD),
        animationSpec = tween(160),
        label = "slider_badge_fg"
    )
    val badgeScale by animateFloatAsState(
        targetValue = if (isDragging) 1.07f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "slider_badge_scale"
    )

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
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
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
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = badgeScale
                        scaleY = badgeScale
                    }
                    .clip(CircleShape)
                    .background(badgeBg)
                    .border(
                        width = 1.dp,
                        color = Color(0xFF7DD3FC).copy(alpha = if (isDragging) 0.85f else 0.40f),
                        shape = CircleShape
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = valueLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = badgeFg
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        MagwaySlider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            onActiveChange = { isDragging = it }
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
    val (bgColor, fgColor, icon) = when (tone) {
        StatusTone.SUCCESS -> Triple(Color(0xFF0E3828), Color(0xFF86EFAC), Icons.Rounded.CheckCircle)
        StatusTone.WARNING -> Triple(Color(0xFF3A290D), Color(0xFFFDE047), Icons.Rounded.ErrorOutline)
        StatusTone.NEUTRAL -> Triple(Color(0xFF143558), Color(0xFFBAE6FD), Icons.Rounded.Info)
    }

    Row(
        modifier = modifier
            .shadow(4.dp, CircleShape, ambientColor = fgColor.copy(alpha = 0.28f))
            .clip(CircleShape)
            .background(Color(0xFF070C17))
            .padding(bottom = 1.5.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, fgColor.copy(alpha = 0.60f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fgColor,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = text,
            color = fgColor,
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
    mode: KeyboardMode = KeyboardMode.MYANMAR,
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
        com.magway.keyboard.theme.ThemeFontWeight.NORMAL -> FontWeight.Medium
        com.magway.keyboard.theme.ThemeFontWeight.MEDIUM -> FontWeight.SemiBold
        com.magway.keyboard.theme.ThemeFontWeight.SEMIBOLD -> FontWeight.Bold
    }
    val smallLabelSize = if (heightDp >= 140.dp) 7.8.sp else 6.6.sp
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
                row1 = listOf("ဆ", "တ", "န", "မ", "အ", "ပ", "က", "င", "သ", "စ", "ၚ"),
                row2 = listOf("ေ", "ျ", "ိ", "်", "ါ", "ံ", "ြ", "ု", "ူ", "း", "ာ"),
                row3 = listOf("ၜ", "ၝ", "ၞ", "ၟ", "ၠ", "လ", "ဝ", "ရ"),
                spaceLabel = "မွန်",
                symLabel = "?၁၂၃",
                commaLabel = "၊",
                periodLabel = "။"
            )
        KeyboardMode.SHAN ->
            PreviewKeys(
                row1 = listOf("ၵ", "ၶ", "င", "ၸ", "သ", "ၺ", "တ", "ထ", "ၼ", "ပ"),
                row2 = listOf("ၽ", "ၾ", "မ", "ယ", "ရ", "လ", "ဝ", "ႁ", "ဢ", "ႂ"),
                row3 = listOf("ႃ", "ိ", "ီ", "ု", "ူ", "ေ", "ႄ", "ႆ"),
                spaceLabel = "တႆး",
                symLabel = "?၁၂၃",
                commaLabel = "၊",
                periodLabel = "။"
            )
        else ->
            PreviewKeys(
                row1 = listOf("ဆ", "တ", "န", "မ", "အ", "ပ", "က", "င", "သ", "စ", "ဟ"),
                row2 = listOf("ေ", "ျ", "ိ", "်", "ါ", "့", "ြ", "ု", "ူ", "း", "ာ"),
                row3 = listOf("ဖ", "ထ", "ခ", "လ", "ဘ", "ည", "ယ", "ဝ"),
                spaceLabel = "မြန်မာ",
                symLabel = "?၁၂၃",
                commaLabel = "၊",
                periodLabel = "။"
            )
    }

    val isLightTheme = Color(theme.keyColor).luminance() > 0.55f
    val bevelLipCol = if (isLightTheme) {
        Color(0xFF94A3B8).copy(alpha = 0.45f)
    } else {
        Color.Black.copy(alpha = 0.44f)
    }
    val enterLipCol = Color(
        red = (accentCol.red * 0.72f).coerceIn(0f, 1f),
        green = (accentCol.green * 0.72f).coerceIn(0f, 1f),
        blue = (accentCol.blue * 0.78f).coerceIn(0f, 1f),
        alpha = 1f
    )
    val miniKeyLipDp = 1.3.dp

    // Single source of truth for Myanmar: render exact 4-row Gboard layout across ALL theme previews
    if (mode == KeyboardMode.MYANMAR) {
        val mmRows = remember {
            com.magway.keyboard.keyboard.KeyboardLayout.rowsFor(
                mode = KeyboardMode.MYANMAR,
                shifted = false,
                showLanguageSwitch = true
            )
        }
        val mmFontSize = if (heightDp >= 140.dp) 8.4.sp else 7.3.sp
        val mmHintSize = if (heightDp >= 140.dp) 4.4.sp else 3.8.sp

        val miniKeyLipDp = (theme.keyDepth3dDp * 0.48f).coerceIn(0f, 2.2f).dp
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(heightDp)
                .shadow((theme.shadowIntensity * 4f).dp, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, borderCol.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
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
                    .padding(horizontal = 3.dp, vertical = 3.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                mmRows.forEachIndexed { rowIndex, row ->
                    val isTopRow = rowIndex == 0
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(1.6.dp)
                    ) {
                        row.forEach { key ->
                            val isEnter = key.type == com.magway.keyboard.keyboard.KeyType.ENTER
                            val isSpace = key.type == com.magway.keyboard.keyboard.KeyType.SPACE
                            val isAction = key.type != com.magway.keyboard.keyboard.KeyType.CHARACTER && !isSpace
                            val ov = resolveKeyOverrideFor(theme.perKeyOverrides, key.type.name, key.label)
                            val useTopTint = isTopRow && theme.topRowKeyColor != null && ov?.backgroundColor == null
                            val shape = resolveKeyShape(
                                style = theme.keyShape,
                                cornerRadiusDp = ov?.cornerRadiusDp ?: theme.cornerRadiusDp,
                                isSpaceKey = isSpace
                            )
                            val effAlpha = if (theme.keyBgBlendMode && !isEnter && !isSpace && ov?.backgroundColor == null) {
                                theme.keyOpacity.coerceIn(0.24f, 0.70f)
                            } else theme.keyOpacity
                            val capTop = when {
                                ov?.backgroundColor != null -> Color(ov.backgroundColor)
                                useTopTint -> Color(theme.topRowKeyColor!!)
                                isSpace && theme.spacebarBgColor != null -> Color(theme.spacebarBgColor)
                                isEnter -> accentCol
                                isAction -> specialCol.copy(alpha = effAlpha)
                                else -> keyCol.copy(alpha = effAlpha)
                            }
                            val capBot = when {
                                ov?.secondaryColor != null -> Color(ov.secondaryColor)
                                ov?.backgroundColor != null -> Color(ov.backgroundColor)
                                useTopTint -> Color(theme.topRowKeySecondaryColor ?: theme.topRowKeyColor!!)
                                isSpace && theme.spacebarBgColor != null -> Color(theme.spacebarBgColor)
                                isEnter -> enterLipCol
                                isAction -> specialCol.copy(alpha = (effAlpha - 0.05f).coerceAtLeast(0.2f))
                                else -> keySecCol.copy(alpha = effAlpha)
                            }
                            val capText = when {
                                ov?.textColor != null -> Color(ov.textColor)
                                useTopTint && theme.topRowTextColor != null -> Color(theme.topRowTextColor)
                                isEnter -> Color.White
                                else -> textCol
                            }
                            val capBorder = Color(ov?.borderColor ?: theme.keyBorderColor)
                            val capLip = computeKeycapBevelColor(
                                faceColor = capTop,
                                borderOverride = ov?.borderColor?.let { Color(it) },
                                isEnter = isEnter,
                                shadowIntensity = theme.shadowIntensity
                            )
                            val capIsLight = capTop.luminance() > 0.55f
                            val showMiniBow = theme.cornerBowOnModifiers &&
                                (key.type == com.magway.keyboard.keyboard.KeyType.SHIFT ||
                                    key.type == com.magway.keyboard.keyboard.KeyType.BACKSPACE ||
                                    key.type == com.magway.keyboard.keyboard.KeyType.MODE_SWITCH ||
                                    key.type == com.magway.keyboard.keyboard.KeyType.ENTER)
                            Box(
                                modifier = Modifier
                                    .weight(key.weight)
                                    .fillMaxSize()
                            ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .shadow((theme.shadowIntensity * 2.0f).dp, shape)
                                    .clip(shape)
                                    .background(capLip)
                                    .padding(bottom = miniKeyLipDp)
                                    .clip(shape)
                                    .background(Brush.verticalGradient(listOf(capTop, capBot)))
                                    .border(
                                        width = (ov?.borderWidthDp ?: theme.keyBorderWidthDp).coerceIn(0.4f, 1.3f).dp,
                                        color = if (capIsLight && !isEnter && ov?.borderColor == null) Color.White.copy(alpha = 0.88f) else capBorder.copy(alpha = 0.72f),
                                        shape = shape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                val effGloss = ov?.glossIntensity ?: theme.keyGlossIntensity
                                if (effGloss > 0.04f) {
                                    EmbossedKeycapOverlay(
                                        intensity = effGloss,
                                        isLightKey = capIsLight && !isEnter,
                                        isPressed = false,
                                        isCrystalAcrylic = theme.isCrystalAcrylic,
                                        modifier = Modifier.matchParentSize()
                                    )
                                }
                                if (isSpace && theme.decorations.any { it.layer == DecorationLayer.SPACEBAR }) {
                                    ThemeDecorationsOverlay(
                                        decorations = theme.decorations,
                                        layer = DecorationLayer.SPACEBAR,
                                        isMiniPreview = true,
                                        baseStickerSizeDp = 20.dp,
                                        modifier = Modifier.matchParentSize()
                                    )
                                }
                                if (!key.hintLabel.isNullOrEmpty()) {
                                    Text(
                                        text = key.hintLabel,
                                        color = capText.copy(alpha = 0.55f),
                                        fontSize = mmHintSize,
                                        lineHeight = mmHintSize,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(top = 0.5.dp, end = 1.5.dp)
                                    )
                                }
                                when (key.type) {
                                    com.magway.keyboard.keyboard.KeyType.SHIFT -> Icon(
                                        imageVector = Icons.Rounded.KeyboardCapslock,
                                        contentDescription = "Shift",
                                        tint = capText,
                                        modifier = Modifier.size(iconSize)
                                    )
                                    com.magway.keyboard.keyboard.KeyType.BACKSPACE -> Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                        contentDescription = "Backspace",
                                        tint = capText,
                                        modifier = Modifier.size(iconSize)
                                    )
                                    com.magway.keyboard.keyboard.KeyType.LANGUAGE_SWITCH -> Icon(
                                        imageVector = Icons.Rounded.Language,
                                        contentDescription = "Globe",
                                        tint = capText,
                                        modifier = Modifier.size(iconSize)
                                    )
                                    com.magway.keyboard.keyboard.KeyType.ENTER -> Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardReturn,
                                        contentDescription = "Enter",
                                        tint = capText,
                                        modifier = Modifier.size(iconSize)
                                    )
                                    com.magway.keyboard.keyboard.KeyType.SPACE -> Text(
                                        text = "မြန်မာ",
                                        color = capText.copy(alpha = 0.88f),
                                        fontSize = smallLabelSize,
                                        fontWeight = keyWeight,
                                        fontFamily = NotoMyanmarFontFamily,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    com.magway.keyboard.keyboard.KeyType.MODE_SWITCH -> Text(
                                        text = key.label,
                                        color = capText,
                                        fontSize = smallLabelSize,
                                        fontWeight = keyWeight,
                                        fontFamily = NotoMyanmarFontFamily,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    else -> StyledKeyLabel(
                                        text = com.magway.keyboard.keyboard.KeyboardLayout.formatKeyDisplayLabel(key.label),
                                        color = capText,
                                        fontSize = mmFontSize,
                                        lineHeight = (mmFontSize.value + 3f).sp,
                                        fontWeight = keyWeight,
                                        fontFamily = NotoMyanmarFontFamily,
                                        textEffect = theme.textEffect,
                                        isMiniPreview = true,
                                        embossed = true,
                                        embossDepth = 0.85f,
                                        isLightSurface = capIsLight && !isEnter
                                    )
                                }
                            }
                            if (showMiniBow) {
                                CornerRibbonBowBadge(
                                    size = if (heightDp < 140.dp) 8.5.dp else 10.5.dp,
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .offset(x = (-1.5).dp, y = (-2).dp)
                                )
                            }
                            }
                        }
                    }
                }
            }
            if (theme.decorations.any { it.layer == DecorationLayer.OVER_KEYS }) {
                ThemeDecorationsOverlay(
                    decorations = theme.decorations,
                    layer = DecorationLayer.OVER_KEYS,
                    isMiniPreview = true,
                    baseStickerSizeDp = 24.dp,
                    modifier = Modifier.matchParentSize()
                )
            }
        }
        return
    }

    val isDenseLayout = previewRows.row1.size >= 11
    val keyGap = if (isDenseLayout) 1.5.dp else 2.dp
    val letterFontSize = when {
        isDenseLayout && heightDp >= 140.dp -> 9.6.sp
        isDenseLayout -> 8.2.sp
        heightDp >= 140.dp -> 10.6.sp
        else -> 9.4.sp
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
                .padding(horizontal = if (isDenseLayout) 3.dp else 4.dp, vertical = 4.dp),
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
                Icon(
                    imageVector = Icons.Rounded.SentimentSatisfiedAlt,
                    contentDescription = "Emoji",
                    tint = textCol.copy(alpha = 0.80f),
                    modifier = Modifier.size(9.dp)
                )
            }

            // Row 1
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(keyGap)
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
                            fontFamily = NotoMyanmarFontFamily,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Row 2 (centered inset only for 9-key rows; full width for 10/11-key Myanmar rows)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(keyGap)
            ) {
                if (previewRows.row2.size <= 9) {
                    Spacer(modifier = Modifier.weight(0.45f))
                }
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
                            fontFamily = NotoMyanmarFontFamily,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                if (previewRows.row2.size <= 9) {
                    Spacer(modifier = Modifier.weight(0.45f))
                }
            }

            // Row 3: Shift + Row3 keys + Backspace
            val sideActionWeight = if (previewRows.row3.size >= 8) 1.25f else 1.35f
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(keyGap)
            ) {
                Box(
                    modifier = Modifier
                        .weight(sideActionWeight)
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
                            fontFamily = NotoMyanmarFontFamily,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(sideActionWeight)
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

            // Row 4: ?၁၂၃ | Globe | (၊) | Spacebar | (။) | Enter
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(keyGap)
            ) {
                Box(
                    modifier = Modifier
                        .weight(if (previewRows.commaLabel != null) 1.65f else 1.35f)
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
                        fontFamily = NotoMyanmarFontFamily,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(if (previewRows.commaLabel != null) 1.0f else 1.1f)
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
                if (previewRows.commaLabel != null) {
                    Box(
                        modifier = Modifier
                            .weight(0.8f)
                            .fillMaxSize()
                            .clip(keyShape)
                            .background(Brush.verticalGradient(listOf(keyCol, keySecCol)))
                            .border(theme.keyBorderWidthDp.coerceAtLeast(0.4f).dp, borderCol, keyShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = previewRows.commaLabel,
                            color = textCol,
                            fontSize = letterFontSize,
                            fontWeight = keyWeight,
                            fontFamily = NotoMyanmarFontFamily,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(if (previewRows.commaLabel != null) 3.45f else 4.1f)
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
                        fontFamily = NotoMyanmarFontFamily,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                if (previewRows.periodLabel != null) {
                    Box(
                        modifier = Modifier
                            .weight(0.8f)
                            .fillMaxSize()
                            .clip(keyShape)
                            .background(Brush.verticalGradient(listOf(keyCol, keySecCol)))
                            .border(theme.keyBorderWidthDp.coerceAtLeast(0.4f).dp, borderCol, keyShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = previewRows.periodLabel,
                            color = textCol,
                            fontSize = letterFontSize,
                            fontWeight = keyWeight,
                            fontFamily = NotoMyanmarFontFamily,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1.4f)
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
    MYANMAR("မြန်မာ"),
    ENGLISH("QWERTY"),
    SYMBOLS("၁၂၃ & Sym"),
    EMOJI("Emoji")
}

@Composable
fun InteractiveKeyboardPreview(
    theme: KeyboardTheme,
    modifier: Modifier = Modifier,
    editableDecorations: Boolean = false,
    selectedDecorationId: String? = null,
    onSelectDecoration: ((String) -> Unit)? = null,
    onMoveDecoration: ((String, Float, Float) -> Unit)? = null,
    panBackgroundMode: Boolean = false,
    onPanBackground: ((Float, Float) -> Unit)? = null
) {
    var typedText by remember { mutableStateOf("မင်္ဂလာပါ မကွေး ") }
    var activeTab by remember { mutableStateOf(PreviewLayoutTab.MYANMAR) }
    var lastScriptTab by remember { mutableStateOf(PreviewLayoutTab.MYANMAR) }
    var shifted by remember { mutableStateOf(false) }

    val mode = when (activeTab) {
        PreviewLayoutTab.ENGLISH -> KeyboardMode.ENGLISH
        PreviewLayoutTab.SYMBOLS -> KeyboardMode.SYMBOLS_1
        else -> KeyboardMode.MYANMAR
    }
    val rows = remember(mode, shifted, lastScriptTab) {
        com.magway.keyboard.keyboard.KeyboardLayout.rowsFor(
            mode = mode,
            shifted = shifted,
            useMyanmarDigits = lastScriptTab == PreviewLayoutTab.MYANMAR,
            showLanguageSwitch = true,
            activeLanguageLabel = if (lastScriptTab == PreviewLayoutTab.ENGLISH) "EN" else "မြန်မာ"
        )
    }

    val textCol = Color(theme.keyTextColor)
    val accentCol = Color(theme.accentColor)
    val toolbarSolidCol = Color(theme.toolbarColor)
    val toolbarCol = toolbarSolidCol.copy(alpha = 0.80f)
    val toolbarTextCol = resolveReadableToolbarTextColor(toolbarSolidCol, textCol)
    val toolbarIsLight = toolbarSolidCol.luminance() > 0.44f
    val keyFontWeight = when (theme.fontWeight) {
        com.magway.keyboard.theme.ThemeFontWeight.NORMAL -> FontWeight.Medium
        com.magway.keyboard.theme.ThemeFontWeight.MEDIUM -> FontWeight.SemiBold
        com.magway.keyboard.theme.ThemeFontWeight.SEMIBOLD -> FontWeight.Bold
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = typedText.ifEmpty { "စာရိုက်စမ်းသပ်ရန် ခလုတ်များကို နှိပ်ပါ..." },
                color = if (typedText.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = NotoMyanmarFontFamily,
                lineHeight = 22.sp,
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.82f))
                    .clickable { typedText = "" }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Clear",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
            }
        }

        // Sleek segmented pill layout switcher bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            PreviewLayoutTab.entries.forEach { tab ->
                val selected = activeTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 36.dp)
                        .then(
                            if (selected) Modifier.shadow(2.dp, RoundedCornerShape(11.dp))
                            else Modifier
                        )
                        .clip(RoundedCornerShape(11.dp))
                        .background(if (selected) MaterialTheme.colorScheme.surface else Color.Transparent)
                        .then(
                            if (selected) Modifier.border(0.8.dp, accentCol.copy(alpha = 0.40f), RoundedCornerShape(11.dp))
                            else Modifier
                        )
                        .clickable {
                            if (tab == PreviewLayoutTab.MYANMAR || tab == PreviewLayoutTab.ENGLISH) {
                                lastScriptTab = tab
                            }
                            activeTab = tab
                            shifted = false
                        }
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = NotoMyanmarFontFamily,
                        lineHeight = 16.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) accentCol else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }

        val context = androidx.compose.ui.platform.LocalContext.current
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, Color(theme.keyBorderColor), RoundedCornerShape(16.dp))
                .then(
                    if (panBackgroundMode && onPanBackground != null) {
                        Modifier.pointerInput(theme.backgroundAdjustments.offsetX, theme.backgroundAdjustments.offsetY) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val dx = dragAmount.x / size.width.coerceAtLeast(1) * 1.4f
                                val dy = dragAmount.y / size.height.coerceAtLeast(1) * 1.4f
                                onPanBackground(dx, dy)
                            }
                        }
                    } else Modifier
                )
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
                // Toolbar inside Preview matching real IME top bar with guaranteed contrast
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(toolbarCol)
                        .padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                        listOf("မင်္ဂလာပါ", "မကွေး", "ကျေးဇူး").forEachIndexed { idx, chip ->
                            val chipBg = when {
                                idx == 0 -> accentCol.copy(alpha = if (toolbarIsLight) 0.20f else 0.34f)
                                toolbarIsLight -> Color.White.copy(alpha = 0.62f)
                                else -> Color.White.copy(alpha = 0.14f)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(chipBg)
                                    .clickable { typedText += "$chip " }
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = chip,
                                    color = toolbarTextCol,
                                    fontSize = 10.5.sp,
                                    fontWeight = if (idx == 0) FontWeight.SemiBold else FontWeight.Medium,
                                    fontFamily = NotoMyanmarFontFamily,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    if (activeTab == PreviewLayoutTab.EMOJI) {
                        Text(
                            text = "ကခ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = NotoMyanmarFontFamily,
                            color = toolbarTextCol,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { activeTab = lastScriptTab }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { activeTab = PreviewLayoutTab.EMOJI }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SentimentSatisfiedAlt,
                                contentDescription = "Emoji panel",
                                tint = toolbarTextCol,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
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
                                    .clickable { activeTab = lastScriptTab },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (lastScriptTab == PreviewLayoutTab.ENGLISH) "ABC" else "ကခ",
                                    color = textCol,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = NotoMyanmarFontFamily
                                )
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
                                Text(
                                    text = if (lastScriptTab == PreviewLayoutTab.ENGLISH) "Space" else "မြန်မာ",
                                    color = textCol.copy(alpha = 0.78f),
                                    fontSize = 11.sp,
                                    fontFamily = NotoMyanmarFontFamily
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1.5f)
                                    .fillMaxSize()
                                    .clip(btnShape)
                                    .background(Color(theme.specialKeyColor).copy(alpha = theme.keyOpacity))
                                    .clickable {
                                        if (typedText.isNotEmpty()) {
                                            val del = com.magway.keyboard.engine.BackspaceHandler.computeDeleteLength(typedText)
                                            typedText = typedText.dropLast(del.coerceAtLeast(1))
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                    contentDescription = "Backspace",
                                    tint = textCol,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                } else {
                    val previewGapDp = (theme.keySpacingDp * 0.72f).coerceIn(2.4f, 3.6f)
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val maxRowKeys = rows.maxOfOrNull { it.size }?.coerceAtLeast(1) ?: 10
                        val approxKeyW = ((maxWidth.value - previewGapDp * (maxRowKeys - 1)) / maxRowKeys).coerceAtLeast(22f)
                        val balancedRowHeight = (approxKeyW * 1.15f).coerceIn(30f, 40f).dp
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy((previewGapDp * 1.15f).dp)
                        ) {
                    rows.forEachIndexed { rowIndex, row ->
                        val isTopRow = rowIndex == 0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(balancedRowHeight),
                            horizontalArrangement = Arrangement.spacedBy(previewGapDp.dp)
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
                                val isEnter = key.type == com.magway.keyboard.keyboard.KeyType.ENTER
                                val isSpace = key.type == com.magway.keyboard.keyboard.KeyType.SPACE
                                val isAction = key.type != com.magway.keyboard.keyboard.KeyType.CHARACTER && !isSpace
                                val ov = resolveKeyOverrideFor(theme.perKeyOverrides, key.type.name, key.label)
                                val useTopTint = isTopRow && theme.topRowKeyColor != null && ov?.backgroundColor == null
                                val effAlpha = if (theme.keyBgBlendMode && !isEnter && !isSpace && ov?.backgroundColor == null) {
                                    theme.keyOpacity.coerceIn(0.22f, 0.72f)
                                } else theme.keyOpacity
                                val bgTop = when {
                                    ov?.backgroundColor != null -> Color(ov.backgroundColor)
                                    useTopTint -> Color(theme.topRowKeyColor!!)
                                    isSpace && theme.spacebarBgColor != null -> Color(theme.spacebarBgColor)
                                    isEnter -> accentCol
                                    isPressed -> Color(theme.pressedKeyColor).copy(alpha = 0.60f)
                                    key.type == com.magway.keyboard.keyboard.KeyType.SHIFT && shifted -> accentCol.copy(alpha = 0.35f)
                                    isAction -> Color(theme.specialKeyColor).copy(alpha = effAlpha)
                                    else -> Color(theme.keyColor).copy(alpha = effAlpha)
                                }
                                val bgBot = when {
                                    ov?.secondaryColor != null -> Color(ov.secondaryColor)
                                    ov?.backgroundColor != null -> Color(ov.backgroundColor)
                                    useTopTint -> Color(theme.topRowKeySecondaryColor ?: theme.topRowKeyColor!!)
                                    isSpace && theme.spacebarBgColor != null -> Color(theme.spacebarBgColor)
                                    isEnter -> Color(red = accentCol.red * 0.78f, green = accentCol.green * 0.78f, blue = accentCol.blue * 0.85f, alpha = 1f)
                                    isPressed -> bgTop
                                    isAction -> Color(theme.specialKeyColor).copy(alpha = (effAlpha - 0.05f).coerceAtLeast(0.22f))
                                    else -> Color(theme.keySecondaryColor).copy(alpha = effAlpha)
                                }
                                val keyLabelCol = when {
                                    ov?.textColor != null -> Color(ov.textColor)
                                    useTopTint && theme.topRowTextColor != null -> Color(theme.topRowTextColor)
                                    isEnter -> Color.White
                                    else -> textCol
                                }
                                val isLightPreviewKey = bgTop.luminance() > 0.55f
                                val resolvedBorder = Color(ov?.borderColor ?: theme.keyBorderColor)
                                val previewLipColor = when {
                                    isPressed || theme.keyDepth3dDp <= 0.1f -> Color.Transparent
                                    else -> computeKeycapBevelColor(
                                        faceColor = bgTop,
                                        borderOverride = ov?.borderColor?.let { Color(it) },
                                        isEnter = isEnter,
                                        shadowIntensity = theme.shadowIntensity
                                    )
                                }
                                val previewLipDp = if (isPressed) 0.dp else (theme.keyDepth3dDp * 0.82f).coerceIn(0f, 4.6f).dp
                                val keyShape = resolveKeyShape(
                                    style = theme.keyShape,
                                    cornerRadiusDp = ov?.cornerRadiusDp ?: theme.cornerRadiusDp,
                                    isSpaceKey = isSpace
                                )
                                val keyBgFile = remember(ov?.backgroundImagePath, theme.keyBackgroundImagePath) {
                                    (ov?.backgroundImagePath ?: theme.keyBackgroundImagePath)
                                        ?.takeIf { it.isNotBlank() }
                                        ?.let { java.io.File(it) }
                                        ?.takeIf { it.exists() }
                                }
                                val effGloss = ov?.glossIntensity ?: theme.keyGlossIntensity
                                val showPreviewBow = theme.cornerBowOnModifiers &&
                                    (key.type == com.magway.keyboard.keyboard.KeyType.SHIFT ||
                                        key.type == com.magway.keyboard.keyboard.KeyType.BACKSPACE ||
                                        key.type == com.magway.keyboard.keyboard.KeyType.MODE_SWITCH ||
                                        key.type == com.magway.keyboard.keyboard.KeyType.ENTER)
                                Box(
                                    modifier = Modifier
                                        .weight(key.weight)
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            scaleX = scale * theme.keyWidthScale.coerceIn(0.84f, 1.06f)
                                            scaleY = scale * theme.keyHeightScale.coerceIn(0.80f, 1.06f)
                                            translationY = if (isPressed) 2f else 0f
                                        }
                                ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(keyShape)
                                        .background(previewLipColor)
                                        .padding(bottom = previewLipDp)
                                        .clip(keyShape)
                                        .background(Brush.verticalGradient(listOf(bgTop, bgBot)))
                                        .border(
                                            (ov?.borderWidthDp ?: theme.keyBorderWidthDp).coerceAtLeast(0.5f).dp,
                                            when {
                                                isPressed -> accentCol
                                                ov?.borderColor != null -> resolvedBorder
                                                isLightPreviewKey && !isEnter -> Color.White.copy(alpha = 0.88f)
                                                else -> resolvedBorder
                                            },
                                            keyShape
                                        )
                                        .then(
                                            if (!panBackgroundMode) {
                                                Modifier.pointerInput(key, mode, shifted) {
                                                    detectTapGestures(
                                                        onPress = {
                                                            isPressed = true
                                                            val ok = tryAwaitRelease()
                                                            isPressed = false
                                                            if (ok) {
                                                                when (key.type) {
                                                                    com.magway.keyboard.keyboard.KeyType.SHIFT -> shifted = !shifted
                                                                    com.magway.keyboard.keyboard.KeyType.MODE_SWITCH -> {
                                                                        activeTab = if (activeTab == PreviewLayoutTab.SYMBOLS) lastScriptTab else PreviewLayoutTab.SYMBOLS
                                                                        shifted = false
                                                                    }
                                                                    com.magway.keyboard.keyboard.KeyType.LANGUAGE_SWITCH -> {
                                                                        val next = if (lastScriptTab == PreviewLayoutTab.ENGLISH) PreviewLayoutTab.MYANMAR else PreviewLayoutTab.ENGLISH
                                                                        lastScriptTab = next
                                                                        activeTab = next
                                                                        shifted = false
                                                                    }
                                                                    com.magway.keyboard.keyboard.KeyType.BACKSPACE -> {
                                                                        if (typedText.isNotEmpty()) {
                                                                            val del = com.magway.keyboard.engine.BackspaceHandler.computeDeleteLength(typedText)
                                                                            typedText = typedText.dropLast(del.coerceAtLeast(1))
                                                                        }
                                                                    }
                                                                    com.magway.keyboard.keyboard.KeyType.ENTER -> typedText += "\n"
                                                                    com.magway.keyboard.keyboard.KeyType.SPACE -> typedText += " "
                                                                    com.magway.keyboard.keyboard.KeyType.CHARACTER -> {
                                                                        if (activeTab == PreviewLayoutTab.MYANMAR) {
                                                                            val res = com.magway.keyboard.engine.UnicodeComposer.compose(typedText, key.output, false)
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
                                                }
                                            } else Modifier
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (keyBgFile != null) {
                                        val req = remember(keyBgFile) {
                                            coil.request.ImageRequest.Builder(context)
                                                .data(keyBgFile)
                                                .size(200, 200)
                                                .allowRgb565(false)
                                                .crossfade(false)
                                                .build()
                                        }
                                        coil.compose.AsyncImage(
                                            model = req,
                                            contentDescription = null,
                                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                            modifier = Modifier.matchParentSize()
                                        )
                                    }
                                    if (effGloss > 0.02f || isPressed) {
                                        EmbossedKeycapOverlay(
                                            intensity = effGloss,
                                            isLightKey = isLightPreviewKey && !isEnter,
                                            isPressed = isPressed,
                                            accentColor = Color(theme.pressedKeyColor),
                                            isCrystalAcrylic = theme.isCrystalAcrylic,
                                            modifier = Modifier.matchParentSize()
                                        )
                                    }
                                    if (isSpace && theme.decorations.any { it.layer == DecorationLayer.SPACEBAR }) {
                                        ThemeDecorationsOverlay(
                                            decorations = theme.decorations,
                                            layer = DecorationLayer.SPACEBAR,
                                            editable = editableDecorations,
                                            selectedDecorationId = selectedDecorationId,
                                            onSelectDecoration = onSelectDecoration,
                                            onMoveDecoration = onMoveDecoration,
                                            isMiniPreview = false,
                                            baseStickerSizeDp = 24.dp,
                                            modifier = Modifier.matchParentSize()
                                        )
                                    }
                                    when (key.type) {
                                        com.magway.keyboard.keyboard.KeyType.SHIFT -> Icon(
                                            imageVector = Icons.Rounded.KeyboardCapslock,
                                            contentDescription = "Shift",
                                            tint = keyLabelCol,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        com.magway.keyboard.keyboard.KeyType.BACKSPACE -> Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                            contentDescription = "Backspace",
                                            tint = keyLabelCol,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        com.magway.keyboard.keyboard.KeyType.LANGUAGE_SWITCH -> Icon(
                                            imageVector = Icons.Rounded.Language,
                                            contentDescription = "Language",
                                            tint = keyLabelCol,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        com.magway.keyboard.keyboard.KeyType.ENTER -> Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.KeyboardReturn,
                                            contentDescription = "Enter",
                                            tint = keyLabelCol,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        else -> {
                                            val display = if (isSpace) {
                                                if (activeTab == PreviewLayoutTab.ENGLISH) "English (US)" else "မြန်မာ"
                                            } else {
                                                com.magway.keyboard.keyboard.KeyboardLayout.formatKeyDisplayLabel(key.label)
                                            }
                                            StyledKeyLabel(
                                                text = display,
                                                color = keyLabelCol,
                                                fontSize = when {
                                                    isSpace -> 11.sp
                                                    key.type == com.magway.keyboard.keyboard.KeyType.MODE_SWITCH -> 10.5.sp
                                                    else -> (theme.fontSizeSp * 0.74f).coerceIn(12f, 17.5f).sp
                                                },
                                                lineHeight = 19.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                fontFamily = NotoMyanmarFontFamily,
                                                textEffect = theme.textEffect,
                                                embossed = true,
                                                embossDepth = 0.90f,
                                                isLightSurface = isLightPreviewKey && !isEnter,
                                                isPressed = isPressed
                                            )
                                        }
                                    }
                                }
                                if (showPreviewBow) {
                                    CornerRibbonBowBadge(
                                        size = 15.dp,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .offset(x = (-2.5).dp, y = (-3).dp)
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

            if (theme.decorations.any { it.layer == DecorationLayer.OVER_KEYS }) {
                ThemeDecorationsOverlay(
                    decorations = theme.decorations,
                    layer = DecorationLayer.OVER_KEYS,
                    editable = editableDecorations,
                    selectedDecorationId = selectedDecorationId,
                    onSelectDecoration = onSelectDecoration,
                    onMoveDecoration = onMoveDecoration,
                    isMiniPreview = false,
                    baseStickerSizeDp = 28.dp,
                    modifier = Modifier.matchParentSize()
                )
            }
        }
    }
}

private data class PreviewKeys(
    val row1: List<String>,
    val row2: List<String>,
    val row3: List<String>,
    val spaceLabel: String,
    val symLabel: String,
    val commaLabel: String? = null,
    val periodLabel: String? = null
)
