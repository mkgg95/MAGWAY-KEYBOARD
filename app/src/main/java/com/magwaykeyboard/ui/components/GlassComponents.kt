package com.magwaykeyboard.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.magwaykeyboard.keyboard.KeyboardMode
import com.magwaykeyboard.theme.KeyboardTheme
import java.io.File

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val borderColor = MaterialTheme.colorScheme.outline
    val shape = RoundedCornerShape(22.dp)

    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.985f else 1f,
        animationSpec = spring(stiffness = 650f),
        label = "card_scale"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.22f),
                spotColor = Color.Black.copy(alpha = 0.28f)
            )
            .clip(shape)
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
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        surfaceColor.copy(alpha = 0.96f),
                        surfaceVariant.copy(alpha = 0.65f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.22f),
                        borderColor
                    )
                ),
                shape = shape
            ),
        shape = shape,
        color = Color.Transparent,
        tonalElevation = 0.dp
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
    height: Dp = 52.dp,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    content: @Composable RowScope.() -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.965f else 1f,
        animationSpec = spring(stiffness = 750f),
        label = "primary_btn_scale"
    )
    val shape = RoundedCornerShape(16.dp)
    val topColor = if (enabled) accentColor else accentColor.copy(alpha = 0.35f)
    val bottomColor = if (enabled) {
        Color(
            red = (accentColor.red * 0.78f).coerceIn(0f, 1f),
            green = (accentColor.green * 0.78f).coerceIn(0f, 1f),
            blue = (accentColor.blue * 0.85f).coerceIn(0f, 1f),
            alpha = 1f
        )
    } else {
        accentColor.copy(alpha = 0.22f)
    }

    Box(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (!enabled) 0.dp else if (pressed) 2.dp else 10.dp,
                shape = shape,
                ambientColor = accentColor.copy(alpha = 0.45f),
                spotColor = accentColor.copy(alpha = 0.55f)
            )
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (enabled) 0.42f else 0.12f),
                        Color.Black.copy(alpha = 0.18f)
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
            horizontalArrangement = Arrangement.Center,
            content = {
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.material3.LocalContentColor provides
                        if (enabled) contentColor else contentColor.copy(alpha = 0.5f)
                ) {
                    content()
                }
            }
        )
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
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = 750f),
        label = "secondary_btn_scale"
    )
    val shape = RoundedCornerShape(14.dp)
    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface

    Box(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (pressed || !enabled) 1.dp else 5.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.18f),
                spotColor = Color.Black.copy(alpha = 0.24f)
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        surfaceColor.copy(alpha = if (enabled) 0.95f else 0.45f),
                        MaterialTheme.colorScheme.surface.copy(alpha = if (enabled) 0.95f else 0.45f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.24f),
                        MaterialTheme.colorScheme.outline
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
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides
                    if (enabled) onSurface else onSurface.copy(alpha = 0.45f)
            ) {
                content()
            }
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
    GlassCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .shadow(4.dp, RoundedCornerShape(13.dp))
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                accentColor.copy(alpha = 0.26f),
                                accentColor.copy(alpha = 0.12f)
                            )
                        )
                    )
                    .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(23.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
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
        KeyboardMode.ENGLISH, KeyboardMode.MALAY, KeyboardMode.INDONESIAN, KeyboardMode.JAPANESE ->
            PreviewKeys(
                listOf("q", "w", "e", "r", "t", "y", "u", "i"),
                listOf("a", "s", "d", "f", "g", "h", "j", "k"),
                if (mode == KeyboardMode.JAPANESE) "日本語 • Romaji" else mode.name.lowercase().replaceFirstChar { it.uppercase() },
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
            .height(96.dp)
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(bg1, bg2)))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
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
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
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
                            .shadow(2.dp, RoundedCornerShape(keyRadius))
                            .clip(RoundedCornerShape(keyRadius))
                            .background(keyCol)
                            .border(0.6.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(keyRadius)),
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
                            .shadow(2.dp, RoundedCornerShape(keyRadius))
                            .clip(RoundedCornerShape(keyRadius))
                            .background(keyCol)
                            .border(0.6.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(keyRadius)),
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
                        .shadow(2.dp, RoundedCornerShape(keyRadius))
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
                        .shadow(2.dp, RoundedCornerShape(keyRadius))
                        .clip(RoundedCornerShape(keyRadius))
                        .background(keyCol),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = spaceLabel, color = textCol.copy(alpha = 0.8f), fontSize = 8.sp)
                }
                Box(
                    modifier = Modifier
                        .weight(1.4f)
                        .fillMaxSize()
                        .shadow(3.dp, RoundedCornerShape(keyRadius))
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

@Composable
fun StatusPill(
    isPositive: Boolean,
    text: String
) {
    val color = if (isPositive) Color(0xFF10B981) else Color(0xFFF59E0B)
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.45f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelLarge
        )
    }
}
