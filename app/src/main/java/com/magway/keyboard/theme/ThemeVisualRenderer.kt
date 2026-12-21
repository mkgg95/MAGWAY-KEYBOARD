package com.magway.keyboard.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun resolveKeyShape(
    style: KeyShapeStyle,
    cornerRadiusDp: Float,
    isSpaceKey: Boolean = false
): Shape = when (style) {
    KeyShapeStyle.PILL -> if (isSpaceKey) CircleShape else RoundedCornerShape(20.dp)
    KeyShapeStyle.SHARP -> RoundedCornerShape(4.dp)
    KeyShapeStyle.SQUIRCLE -> RoundedCornerShape((cornerRadiusDp * 1.25f).coerceAtMost(18f).dp)
    KeyShapeStyle.TACTILE_BEVEL -> RoundedCornerShape(cornerRadiusDp.coerceIn(5f, 12f).dp)
    KeyShapeStyle.CUTE_CLOUD -> RoundedCornerShape((cornerRadiusDp * 1.35f).coerceIn(14f, 24f).dp)
    KeyShapeStyle.HEX_GAMING -> GenericShape { size, _ ->
        val cut = (minOf(size.width, size.height) * 0.22f).coerceIn(4f, 14f)
        moveTo(cut, 0f)
        lineTo(size.width - cut, 0f)
        lineTo(size.width, cut)
        lineTo(size.width, size.height - cut)
        lineTo(size.width - cut, size.height)
        lineTo(cut, size.height)
        lineTo(0f, size.height - cut)
        lineTo(0f, cut)
        close()
    }
    KeyShapeStyle.ROUNDED -> RoundedCornerShape(cornerRadiusDp.dp)
}

/**
 * Shared high-fidelity backdrop renderer used by Store Preview Cards, Full Interactive Preview,
 * and the real Android IME (`MagwayKeyboardView`) so visual themes look 100% consistent everywhere.
 */
@Composable
fun KeyboardBackdropSurface(
    theme: KeyboardTheme,
    performanceMode: Boolean = false,
    reducedMotion: Boolean = false,
    isMiniPreview: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bgPrimary = Color(theme.backgroundColor).copy(alpha = theme.backgroundOpacity)
    val bgSecondary = Color(theme.backgroundSecondaryColor).copy(alpha = theme.backgroundOpacity)
    val accent = Color(theme.accentColor)

    val needsContinuousWave = !performanceMode && !reducedMotion && !isMiniPreview &&
        (theme.backdropStyle == ThemeBackdropStyle.RAINBOW_GLOW ||
            theme.backdropStyle == ThemeBackdropStyle.NEON_RGB ||
            theme.backdropStyle == ThemeBackdropStyle.HOLOGRAPHIC)

    val phase: Float = if (needsContinuousWave) {
        val transition = rememberInfiniteTransition(label = "rgb_backdrop_phase")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "rgb_phase"
        )
        animated
    } else {
        0.2f
    }

    val context = LocalContext.current
    val backgroundPhotoFile = remember(theme.backgroundPhotoPath) {
        theme.backgroundPhotoPath
            ?.takeIf { it.isNotBlank() }
            ?.let { File(it) }
            ?.takeIf { it.exists() }
    }

    Box(modifier = modifier) {
        if (backgroundPhotoFile != null) {
            val blurModifier = if (!performanceMode && !isMiniPreview && theme.backgroundBlurDp > 0.5f) {
                Modifier.blur(theme.backgroundBlurDp.dp)
            } else {
                Modifier
            }
            val imageRequest = remember(backgroundPhotoFile, isMiniPreview, performanceMode) {
                ImageRequest.Builder(context)
                    .data(backgroundPhotoFile)
                    .size(
                        width = if (isMiniPreview) 480 else if (performanceMode) 720 else 1024,
                        height = if (isMiniPreview) 300 else if (performanceMode) 480 else 640
                    )
                    .allowRgb565(true)
                    .crossfade(false)
                    .build()
            }
            AsyncImage(
                model = imageRequest,
                contentDescription = theme.name,
                contentScale = if (theme.backgroundCropCenter) ContentScale.Crop else ContentScale.FillBounds,
                modifier = Modifier
                    .fillMaxSize()
                    .then(blurModifier)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = theme.backgroundDimAlpha.coerceIn(0f, 0.85f)))
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                bgPrimary.copy(alpha = (1f - theme.backgroundOpacity * 0.65f).coerceIn(0.10f, 0.72f)),
                                bgSecondary.copy(alpha = (1f - theme.backgroundOpacity * 0.55f).coerceIn(0.16f, 0.78f))
                            )
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(colors = listOf(bgPrimary, bgSecondary)))
            )
            if (!performanceMode) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawThemeBackdropArt(
                        style = theme.backdropStyle,
                        bgPrimary = bgPrimary,
                        bgSecondary = bgSecondary,
                        accent = accent,
                        keyBorder = Color(theme.keyBorderColor),
                        phase = phase
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawThemeBackdropArt(
    style: ThemeBackdropStyle,
    bgPrimary: Color,
    bgSecondary: Color,
    accent: Color,
    keyBorder: Color,
    phase: Float
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    when (style) {
        ThemeBackdropStyle.SOLID, ThemeBackdropStyle.LINEAR_GRADIENT -> Unit

        ThemeBackdropStyle.LIQUID_GLASS_3D -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(w * 0.22f, h * 0.25f),
                    radius = w * 0.45f
                ),
                radius = w * 0.45f,
                center = Offset(w * 0.22f, h * 0.25f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(w * 0.78f, h * 0.72f),
                    radius = w * 0.40f
                ),
                radius = w * 0.40f,
                center = Offset(w * 0.78f, h * 0.72f)
            )
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = 0.42f), Color.Transparent)
                ),
                start = Offset(0f, 1.5f),
                end = Offset(w, 1.5f),
                strokeWidth = 2.2f
            )
        }

        ThemeBackdropStyle.NEON_RGB -> {
            val shift = phase * w
            val rgbColors = listOf(
                Color(0xFFFF006E).copy(alpha = 0.55f),
                Color(0xFF8338EC).copy(alpha = 0.55f),
                Color(0xFF00F5D4).copy(alpha = 0.55f),
                Color(0xFF3A86FF).copy(alpha = 0.55f),
                Color(0xFFFF006E).copy(alpha = 0.55f)
            )
            drawRect(
                brush = Brush.linearGradient(
                    colors = rgbColors,
                    start = Offset(shift - w, 0f),
                    end = Offset(shift + w, h)
                ),
                alpha = 0.22f
            )
            drawRoundRect(
                brush = Brush.horizontalGradient(rgbColors),
                topLeft = Offset(2f, 2f),
                size = Size(w - 4f, h - 4f),
                cornerRadius = CornerRadius(24f, 24f),
                style = Stroke(width = 3.2f)
            )
        }

        ThemeBackdropStyle.RAINBOW_GLOW -> {
            val rainbow = listOf(
                Color(0xFFFF3B30),
                Color(0xFFFF9500),
                Color(0xFFFFCC00),
                Color(0xFF34C759),
                Color(0xFF00C7BE),
                Color(0xFF5856D6),
                Color(0xFFFF2D55)
            )
            val startX = (phase - 0.5f) * w * 0.6f
            drawRect(
                brush = Brush.linearGradient(
                    colors = rainbow.map { it.copy(alpha = 0.26f) },
                    start = Offset(startX, 0f),
                    end = Offset(startX + w, h)
                )
            )
            drawLine(
                brush = Brush.horizontalGradient(rainbow.map { it.copy(alpha = 0.85f) }),
                start = Offset(0f, 2f),
                end = Offset(w, 2f),
                strokeWidth = 3.5f
            )
        }

        ThemeBackdropStyle.GALAXY_STARS -> {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFC084FC).copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(w * 0.68f, h * 0.38f),
                    radius = w * 0.50f
                ),
                radius = w * 0.50f,
                center = Offset(w * 0.68f, h * 0.38f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF38BDF8).copy(alpha = 0.25f), Color.Transparent),
                    center = Offset(w * 0.25f, h * 0.72f),
                    radius = w * 0.40f
                ),
                radius = w * 0.40f,
                center = Offset(w * 0.25f, h * 0.72f)
            )
            val starCoords = listOf(
                0.12f to 0.18f, 0.26f to 0.42f, 0.41f to 0.16f, 0.58f to 0.30f,
                0.74f to 0.19f, 0.88f to 0.48f, 0.18f to 0.78f, 0.48f to 0.82f,
                0.67f to 0.66f, 0.85f to 0.84f, 0.33f to 0.55f, 0.91f to 0.15f
            )
            starCoords.forEachIndexed { idx, (sx, sy) ->
                val r = if (idx % 3 == 0) 2.8f else 1.7f
                drawCircle(
                    color = Color.White.copy(alpha = if (idx % 2 == 0) 0.85f else 0.55f),
                    radius = r,
                    center = Offset(w * sx, h * sy)
                )
            }
        }

        ThemeBackdropStyle.ANIME_NIGHT -> {
            val moonCenter = Offset(w * 0.76f, h * 0.36f)
            val moonR = minOf(w, h) * 0.28f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.50f), Color.Transparent),
                    center = moonCenter,
                    radius = moonR * 1.9f
                ),
                radius = moonR * 1.9f,
                center = moonCenter
            )
            drawCircle(
                color = accent.copy(alpha = 0.78f),
                radius = moonR,
                center = moonCenter
            )
            // Stylized silhouette peak & sakura/sparkle petals
            val mountain = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.74f)
                lineTo(w * 0.28f, h * 0.50f)
                lineTo(w * 0.56f, h * 0.78f)
                lineTo(w * 0.80f, h * 0.56f)
                lineTo(w, h * 0.76f)
                lineTo(w, h)
                close()
            }
            drawPath(mountain, color = Color.Black.copy(alpha = 0.32f))
            listOf(0.15f to 0.24f, 0.34f to 0.36f, 0.52f to 0.22f, 0.22f to 0.65f).forEach { (px, py) ->
                drawCircle(
                    color = Color(0xFFFDA4AF).copy(alpha = 0.55f),
                    radius = 3.2f,
                    center = Offset(w * px, h * py)
                )
            }
        }

        ThemeBackdropStyle.CARTOON_POP -> {
            // Bold comic polka-dot pop pattern & corner starburst
            val stepX = w / 7f
            val stepY = h / 4f
            for (ix in 0..6) {
                for (iy in 0..3) {
                    val cx = (ix + 0.5f) * stepX
                    val cy = (iy + 0.5f) * stepY
                    drawCircle(
                        color = accent.copy(alpha = 0.14f),
                        radius = minOf(stepX, stepY) * 0.16f,
                        center = Offset(cx, cy)
                    )
                }
            }
            drawRoundRect(
                color = Color(0xFF111827).copy(alpha = 0.35f),
                topLeft = Offset(3f, 3f),
                size = Size(w - 6f, h - 6f),
                cornerRadius = CornerRadius(22f, 22f),
                style = Stroke(width = 3f)
            )
        }

        ThemeBackdropStyle.FLORAL_GARDEN -> {
            val blossoms = listOf(
                Triple(0.16f, 0.26f, 16f),
                Triple(0.84f, 0.28f, 18f),
                Triple(0.24f, 0.78f, 14f),
                Triple(0.75f, 0.75f, 15f),
                Triple(0.50f, 0.45f, 12f)
            )
            blossoms.forEach { (bx, by, br) ->
                val center = Offset(w * bx, h * by)
                for (p in 0 until 5) {
                    val angle = (p * 72.0) * PI / 180.0
                    val px = center.x + (cos(angle) * br).toFloat()
                    val py = center.y + (sin(angle) * br).toFloat()
                    drawCircle(
                        color = accent.copy(alpha = 0.20f),
                        radius = br * 0.55f,
                        center = Offset(px, py)
                    )
                }
                drawCircle(
                    color = Color(0xFFFDE047).copy(alpha = 0.35f),
                    radius = br * 0.32f,
                    center = center
                )
            }
        }

        ThemeBackdropStyle.NATURE_BOTANICAL -> {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.26f), Color.Transparent),
                    center = Offset(w * 0.85f, h * 0.25f),
                    radius = w * 0.45f
                ),
                radius = w * 0.45f,
                center = Offset(w * 0.85f, h * 0.25f)
            )
            val leafPath = Path().apply {
                moveTo(w * 0.08f, h * 0.90f)
                quadraticTo(w * 0.22f, h * 0.38f, w * 0.42f, h * 0.52f)
                quadraticTo(w * 0.26f, h * 0.88f, w * 0.08f, h * 0.90f)
                close()
            }
            drawPath(leafPath, color = accent.copy(alpha = 0.16f))
        }

        ThemeBackdropStyle.OCEAN_WAVE -> {
            for (layer in 0..2) {
                val baseY = h * (0.45f + layer * 0.18f)
                val wave = Path().apply {
                    moveTo(0f, baseY)
                    cubicTo(w * 0.28f, baseY - 22f, w * 0.52f, baseY + 24f, w, baseY - 8f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(
                    wave,
                    color = Color(0xFF7DD3FC).copy(alpha = 0.10f + layer * 0.05f)
                )
            }
        }

        ThemeBackdropStyle.HOLOGRAPHIC -> {
            val holoColors = listOf(
                Color(0xFF67E8F9).copy(alpha = 0.32f),
                Color(0xFFF472B6).copy(alpha = 0.28f),
                Color(0xFFC4B5FD).copy(alpha = 0.30f),
                Color(0xFF5EEAD4).copy(alpha = 0.28f)
            )
            val offsetShift = phase * w * 0.4f
            drawRect(
                brush = Brush.linearGradient(
                    colors = holoColors,
                    start = Offset(offsetShift - w * 0.3f, 0f),
                    end = Offset(offsetShift + w, h)
                )
            )
            drawLine(
                brush = Brush.horizontalGradient(holoColors.map { it.copy(alpha = 0.7f) }),
                start = Offset(0f, 1.5f),
                end = Offset(w, 1.5f),
                strokeWidth = 2.5f
            )
        }

        ThemeBackdropStyle.CYBERPUNK_GRID -> {
            val gridColor = accent.copy(alpha = 0.18f)
            val cols = 8
            for (i in 1 until cols) {
                val x = w * (i.toFloat() / cols)
                drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
            }
            val rows = 4
            for (j in 1 until rows) {
                val y = h * (j.toFloat() / rows)
                drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
            }
            drawLine(
                color = keyBorder.copy(alpha = 0.65f),
                start = Offset(0f, 2f),
                end = Offset(w, 2f),
                strokeWidth = 2.4f
            )
        }

        ThemeBackdropStyle.LUXURY_GOLD -> {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFF59E0B).copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.15f),
                    radius = w * 0.60f
                ),
                radius = w * 0.60f,
                center = Offset(w * 0.5f, h * 0.15f)
            )
            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(
                        Color(0xFFFDE68A).copy(alpha = 0.55f),
                        Color(0xFFD97706).copy(alpha = 0.25f),
                        Color(0xFFFDE68A).copy(alpha = 0.55f)
                    )
                ),
                topLeft = Offset(3f, 3f),
                size = Size(w - 6f, h - 6f),
                cornerRadius = CornerRadius(20f, 20f),
                style = Stroke(width = 2.0f)
            )
        }

        ThemeBackdropStyle.MYANMAR_KANOTE -> {
            // Ornamental Myanmar Kanote golden corner scrolls & center lotus medallion
            val gold = Color(0xFFFBBF24)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(gold.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = minOf(w, h) * 0.65f
                ),
                radius = minOf(w, h) * 0.65f,
                center = Offset(w * 0.5f, h * 0.5f)
            )
            // Ornamental golden border
            drawRoundRect(
                color = gold.copy(alpha = 0.42f),
                topLeft = Offset(4f, 4f),
                size = Size(w - 8f, h - 8f),
                cornerRadius = CornerRadius(18f, 18f),
                style = Stroke(width = 2.2f)
            )
            // Corner Kanote floral curls
            val r = minOf(w, h) * 0.16f
            val corners = listOf(
                Offset(12f, 12f),
                Offset(w - 12f, 12f),
                Offset(12f, h - 12f),
                Offset(w - 12f, h - 12f)
            )
            corners.forEach { c ->
                drawCircle(
                    color = gold.copy(alpha = 0.26f),
                    radius = r,
                    center = c,
                    style = Stroke(width = 2f)
                )
            }
            // Center lotus petals
            val center = Offset(w * 0.5f, h * 0.52f)
            for (k in 0 until 8) {
                val angle = (k * 45.0) * PI / 180.0
                val px = center.x + (cos(angle) * minOf(w, h) * 0.18f).toFloat()
                val py = center.y + (sin(angle) * minOf(w, h) * 0.18f).toFloat()
                drawCircle(
                    color = gold.copy(alpha = 0.15f),
                    radius = minOf(w, h) * 0.09f,
                    center = Offset(px, py)
                )
            }
        }

        ThemeBackdropStyle.CUTE_PASTEL -> {
            val dots = listOf(
                0.14f to 0.22f, 0.86f to 0.22f, 0.22f to 0.78f,
                0.78f to 0.78f, 0.50f to 0.20f, 0.50f to 0.82f
            )
            dots.forEachIndexed { idx, (dx, dy) ->
                drawCircle(
                    color = if (idx % 2 == 0) accent.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.50f),
                    radius = if (idx % 2 == 0) 11f else 7f,
                    center = Offset(w * dx, h * dy)
                )
            }
        }
    }
}
