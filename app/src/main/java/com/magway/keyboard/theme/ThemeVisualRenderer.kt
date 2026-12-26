package com.magway.keyboard.theme

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.Context
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Detects budget / low-RAM Android devices so heavy blur/animation work can be scaled down
 * automatically while preserving crisp 3D keycaps and zero-lag typing.
 */
fun isLowEndDevice(context: Context): Boolean {
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    if (am?.isLowRamDevice == true) return true
    val maxHeapMb = Runtime.getRuntime().maxMemory() / (1024L * 1024L)
    return maxHeapMb in 1..192
}

/**
 * Ensures toolbar / suggestion chip text is always high-contrast against the actual toolbar surface,
 * preventing dark-on-dark labels on themes that pair a dark tray with light keycaps (e.g. Rose Gold).
 */
fun resolveReadableToolbarTextColor(
    toolbarColor: Color,
    keyTextColor: Color
): Color {
    val toolbarIsLight = toolbarColor.luminance() > 0.44f
    val textIsLight = keyTextColor.luminance() > 0.52f
    return when {
        toolbarIsLight && !textIsLight -> keyTextColor
        !toolbarIsLight && textIsLight -> keyTextColor
        toolbarIsLight -> Color(0xFF1E293B)
        else -> Color(0xFFFFF8F5)
    }
}

/**
 * Resolves balanced rounded-square / squircle keycap shapes.
 * Caps corner radii so narrow 10-key Myanmar caps never collapse into stretched vertical ovals.
 */
fun resolveKeyShape(
    style: KeyShapeStyle,
    cornerRadiusDp: Float,
    isSpaceKey: Boolean = false
): Shape = when (style) {
    KeyShapeStyle.PILL -> if (isSpaceKey) RoundedCornerShape(percent = 50) else RoundedCornerShape(cornerRadiusDp.coerceIn(7f, 10.5f).dp)
    KeyShapeStyle.SHARP -> RoundedCornerShape(cornerRadiusDp.coerceIn(3f, 5.5f).dp)
    KeyShapeStyle.SQUIRCLE -> RoundedCornerShape(cornerRadiusDp.coerceIn(6.5f, 10f).dp)
    KeyShapeStyle.TACTILE_BEVEL -> RoundedCornerShape(cornerRadiusDp.coerceIn(6f, 9.5f).dp)
    KeyShapeStyle.CUTE_CLOUD -> RoundedCornerShape(cornerRadiusDp.coerceIn(7.5f, 11f).dp)
    KeyShapeStyle.HEX_GAMING -> GenericShape { size, _ ->
        val cut = (minOf(size.width, size.height) * 0.16f).coerceIn(3f, 9f)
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
    KeyShapeStyle.ROUNDED -> RoundedCornerShape(cornerRadiusDp.coerceIn(5.5f, 9.5f).dp)
}

/**
 * Builds a single combined ColorFilter applying saturation, contrast, and brightness
 * without allocating extra bitmaps.
 */
fun buildAdjustedColorFilter(adj: BackgroundAdjustments): ColorFilter? {
    if (adj.brightness == 0f && adj.contrast == 1.0f && adj.saturation == 1.0f) return null
    val sat = ColorMatrix().apply { setToSaturation(adj.saturation.coerceIn(0f, 2f)) }
    val c = adj.contrast.coerceIn(0.5f, 1.8f)
    val b = adj.brightness.coerceIn(-0.5f, 0.5f) * 255f
    val t = 128f * (1f - c) + b
    val cb = ColorMatrix(
        floatArrayOf(
            c, 0f, 0f, 0f, t,
            0f, c, 0f, 0f, t,
            0f, 0f, c, 0f, t,
            0f, 0f, 0f, 1f, 0f
        )
    )
    cb.timesAssign(sat)
    return ColorFilter.colorMatrix(cb)
}

/**
 * Computes a rich, hue-matched darkened 3D base wall color from the keycap face color
 * so light cream/ice/pink keys get matching sculpted side/bottom bevels instead of flat gray.
 */
fun computeKeycapBevelColor(
    faceColor: Color,
    borderOverride: Color? = null,
    isEnter: Boolean = false,
    shadowIntensity: Float = 0.55f
): Color {
    if (borderOverride != null) {
        return Color(
            red = (borderOverride.red * 0.78f).coerceIn(0f, 1f),
            green = (borderOverride.green * 0.78f).coerceIn(0f, 1f),
            blue = (borderOverride.blue * 0.84f).coerceIn(0f, 1f),
            alpha = borderOverride.alpha.coerceIn(0.65f, 1f)
        )
    }
    if (isEnter) {
        return Color(
            red = (faceColor.red * 0.68f).coerceIn(0f, 1f),
            green = (faceColor.green * 0.70f).coerceIn(0f, 1f),
            blue = (faceColor.blue * 0.78f).coerceIn(0f, 1f),
            alpha = 1f
        )
    }
    val lum = (faceColor.red * 0.299f + faceColor.green * 0.587f + faceColor.blue * 0.114f)
    val darkenFactor = when {
        lum > 0.82f -> (0.76f - shadowIntensity * 0.08f).coerceIn(0.66f, 0.80f)
        lum > 0.50f -> (0.72f - shadowIntensity * 0.10f).coerceIn(0.58f, 0.74f)
        else -> (0.58f - shadowIntensity * 0.12f).coerceIn(0.40f, 0.62f)
    }
    // Slight cool blue shift on light/white keys gives the crisp porcelain/ice-cloud 3D depth look
    val coolShiftB = if (lum > 0.78f) 0.055f else 0.015f
    return Color(
        red = (faceColor.red * darkenFactor).coerceIn(0f, 1f),
        green = (faceColor.green * (darkenFactor + 0.015f)).coerceIn(0f, 1f),
        blue = (faceColor.blue * darkenFactor + coolShiftB).coerceIn(0f, 1f),
        alpha = (faceColor.alpha.coerceAtLeast(0.72f)).coerceIn(0.72f, 1f)
    )
}

/**
 * Draws the puffy 3D pillow dome highlight, top specular sheen, inner bottom shadow curve,
 * and glowing press aura matching sculpted jelly/ceramic reference keycaps.
 */
@Composable
fun EmbossedKeycapOverlay(
    intensity: Float,
    isLightKey: Boolean,
    isPressed: Boolean = false,
    accentColor: Color = Color(0xFF38BDF8),
    ledMode: KeyboardLedMode = KeyboardLedMode.OFF,
    ledPhaseProvider: (() -> Float)? = null,
    keyXNorm: Float = 0.5f,
    keyYNorm: Float = 0.5f,
    isCrystalAcrylic: Boolean = false,
    modifier: Modifier = Modifier
) {
    val clamped = intensity.coerceIn(0f, 1f)
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        if (isPressed) {
            val resolvedAccent = if (ledMode != KeyboardLedMode.OFF && ledPhaseProvider != null) {
                computeLedColorAt(ledMode, ledPhaseProvider(), keyXNorm, keyYNorm, accentColor)
            } else {
                accentColor
            }
            // Soft luminous press aura like an illuminated tactile keycap
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        resolvedAccent.copy(alpha = if (isLightKey) 0.36f else 0.48f),
                        resolvedAccent.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = maxOf(w, h) * 0.80f
                )
            )
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = 0.56f), Color.Transparent)
                ),
                start = Offset(w * 0.14f, h * 0.08f),
                end = Offset(w * 0.86f, h * 0.08f),
                strokeWidth = 2.0f
            )
            return@Canvas
        }

        if (clamped <= 0.02f) return@Canvas

        if (isCrystalAcrylic) {
            // Thick-cut 3D acrylic glass refraction bezel matching reference crystal keycaps
            val rimInset = minOf(w, h) * 0.085f
            val innerCr = CornerRadius(minOf(w, h) * 0.22f, minOf(w, h) * 0.22f)
            // 1. Crisp outer inner-glass refractive wall (cool grey/pearl thickness)
            drawRoundRect(
                brush = Brush.verticalGradient(
                    0.0f to Color.White.copy(alpha = 0.92f),
                    0.35f to Color.White.copy(alpha = 0.45f),
                    0.78f to Color(0xFFA698A4).copy(alpha = 0.36f),
                    1.0f to Color(0xFF8C7E8C).copy(alpha = 0.52f)
                ),
                topLeft = Offset(1.2f, 1.2f),
                size = Size((w - 2.4f).coerceAtLeast(1f), (h - 2.4f).coerceAtLeast(1f)),
                cornerRadius = CornerRadius(minOf(w, h) * 0.26f, minOf(w, h) * 0.26f),
                style = Stroke(width = (minOf(w, h) * 0.095f).coerceIn(1.6f, 4.6f))
            )
            // 2. Bright glossy upper inner-lens highlight arc
            drawRoundRect(
                brush = Brush.verticalGradient(
                    0.0f to Color.White.copy(alpha = 0.85f),
                    0.40f to Color.White.copy(alpha = 0.16f),
                    1.0f to Color.Transparent
                ),
                topLeft = Offset(rimInset, rimInset),
                size = Size((w - rimInset * 2f).coerceAtLeast(1f), (h - rimInset * 2f).coerceAtLeast(1f)),
                cornerRadius = innerCr
            )
            // 3. Diagonal crystal specular glint along top-left bevel
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = 0.95f), Color.Transparent)
                ),
                start = Offset(w * 0.16f, rimInset * 0.92f),
                end = Offset(w * 0.84f, rimInset * 0.92f),
                strokeWidth = (h * 0.065f).coerceIn(1.2f, 3.0f)
            )
            // 4. Crisp inner bevel shadow line along bottom floor
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, Color(0xFF8C7E8A).copy(alpha = 0.42f), Color.Transparent)
                ),
                start = Offset(w * 0.18f, h - rimInset * 0.85f),
                end = Offset(w * 0.82f, h - rimInset * 0.85f),
                strokeWidth = (h * 0.05f).coerceIn(1.0f, 2.2f)
            )
            return@Canvas
        }

        // 1. Pillowy radial upper dome glow (gives the soft 3D cushion curve)
        val domeAlpha = (if (isLightKey) 0.62f else 0.24f) * (0.45f + clamped * 0.55f)
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = domeAlpha.coerceAtMost(0.72f)),
                    Color.White.copy(alpha = (domeAlpha * 0.25f).coerceAtMost(0.22f)),
                    Color.Transparent
                ),
                center = Offset(w * 0.46f, h * 0.20f),
                radius = maxOf(w, h) * 0.72f
            )
        )

        // 2. Crisp upper specular gloss strip
        drawRect(
            brush = Brush.verticalGradient(
                0.0f to Color.White.copy(alpha = (0.46f * clamped).coerceAtMost(0.58f)),
                0.34f to Color.White.copy(alpha = (0.12f * clamped).coerceAtMost(0.18f)),
                0.48f to Color.Transparent,
                1.0f to Color.Transparent
            )
        )

        // 3. Soft inner bottom edge ambient occlusion so the face tucks into the 3D base wall
        drawRect(
            brush = Brush.verticalGradient(
                0.0f to Color.Transparent,
                0.76f to Color.Transparent,
                1.0f to Color.Black.copy(alpha = (if (isLightKey) 0.08f else 0.22f) * (0.6f + clamped * 0.4f))
            )
        )
    }
}

/**
 * Draws a crisp glossy top specular sheen over a 3D keycap.
 */
@Composable
fun KeycapGlossOverlay(
    intensity: Float,
    modifier: Modifier = Modifier
) {
    EmbossedKeycapOverlay(
        intensity = intensity,
        isLightKey = true,
        isPressed = false,
        modifier = modifier
    )
}

/**
 * Renders fast, crisp, Myanmar-safe 3D embossed keycap labels with ZERO GPU offscreen layers.
 * Uses cached TextMeasurer + direct Canvas drawText passes so sculpted relief AND real-time
 * RGB LED sweeps run smoothly even on low-end / budget Android devices with zero recompositions.
 */
@Composable
fun StyledKeyLabel(
    text: String,
    color: Color,
    fontSize: TextUnit,
    lineHeight: TextUnit,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    textEffect: TextEffectConfig,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Center,
    isMiniPreview: Boolean = false,
    embossed: Boolean = true,
    embossDepth: Float = 0.85f,
    isLightSurface: Boolean = color.luminance() < 0.45f,
    isPressed: Boolean = false,
    ledGlowColor: Color? = null,
    ledMode: KeyboardLedMode = KeyboardLedMode.OFF,
    ledIntensity: Float = 0.72f,
    ledAccentColor: Color = Color(0xFF38BDF8),
    ledPhaseProvider: (() -> Float)? = null,
    keyXNorm: Float = 0.5f,
    keyYNorm: Float = 0.5f
) {
    val density = LocalDensity.current
    val depthScale = embossDepth.coerceIn(0.25f, 1.35f) * (if (isMiniPreview) 0.52f else 1f)
    val shouldEmboss = embossed && depthScale > 0.12f
    val hasDynamicLed = ledMode != KeyboardLedMode.OFF &&
        ledPhaseProvider != null &&
        ledIntensity > 0.04f &&
        (ledMode != KeyboardLedMode.REACTIVE_PRESS || isPressed)

    val bevelLowerColor = remember(color, isLightSurface) {
        if (isLightSurface) {
            // Soft cool-slate / hue-tinted recessed bevel rather than flat dark mud
            Color(
                red = (color.red * 0.55f + 0.25f).coerceIn(0f, 1f),
                green = (color.green * 0.55f + 0.25f).coerceIn(0f, 1f),
                blue = (color.blue * 0.62f + 0.28f).coerceIn(0f, 1f),
                alpha = 0.36f
            )
        } else {
            Color(0xFF000000).copy(alpha = 0.62f)
        }
    }
    val upperHighlightColor = remember(isLightSurface) {
        if (isLightSurface) Color.White.copy(alpha = 0.92f) else Color.White.copy(alpha = 0.18f)
    }

    val contactShadow = if (textEffect.hasShadow || ledGlowColor != null) {
        when {
            ledGlowColor != null && ledGlowColor.alpha > 0.05f -> Shadow(
                color = ledGlowColor.copy(alpha = if (isPressed) 0.85f else 0.55f),
                offset = Offset(0f, if (isMiniPreview) 0.8f else 1.8f),
                blurRadius = with(density) { (if (isPressed) 6.dp else 3.5.dp).toPx() * (if (isMiniPreview) 0.55f else 1f) }
            )
            textEffect.hasShadow && !isLightSurface -> Shadow(
                color = Color.Black.copy(alpha = textEffect.shadowAlpha.coerceIn(0f, 0.72f)),
                offset = Offset(0f, if (isMiniPreview) 0.8f else 1.8f),
                blurRadius = with(density) { (textEffect.shadowRadiusDp * if (isMiniPreview) 0.55f else 1f).dp.toPx() }
            )
            else -> null
        }
    } else {
        null
    }

    val textMeasurer = rememberTextMeasurer()
    val baseStyle = remember(fontSize, lineHeight, fontFamily, fontWeight, textAlign, contactShadow) {
        TextStyle(
            fontSize = fontSize,
            lineHeight = lineHeight,
            fontFamily = fontFamily,
            fontWeight = fontWeight,
            textAlign = textAlign,
            shadow = contactShadow
        )
    }
    val layoutResult = remember(text, baseStyle) {
        textMeasurer.measure(
            text = text,
            style = baseStyle,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip
        )
    }
    val padHPx = with(density) { (if (isMiniPreview) 1.dp else 2.5.dp).toPx() }
    val padVPx = with(density) { (if (isMiniPreview) 1.dp else 2.5.dp).toPx() }
    val boxW = with(density) { (layoutResult.size.width + padHPx * 2f).toDp() }
    val boxH = with(density) { (layoutResult.size.height + padVPx * 2f).toDp() }
    val stepPx = with(density) { (if (isPressed) 0.35.dp else 0.95.dp).toPx() * depthScale }
    val faceColor = if (isPressed && hasDynamicLed && !isLightSurface) Color.White else color

    Canvas(modifier = modifier.size(boxW, boxH)) {
        val drawX = (size.width - layoutResult.size.width) * 0.5f
        val drawY = (size.height - layoutResult.size.height) * 0.5f
        val origin = Offset(drawX, drawY)

        if (shouldEmboss) {
            // 1. Crisp upper rim highlight gives sculpted porcelain/injected-keycap depth
            drawText(
                textLayoutResult = layoutResult,
                color = upperHighlightColor,
                topLeft = Offset(drawX - stepPx * 0.35f, drawY - stepPx * 0.85f)
            )
            // 2. Tight lower bevel wall grounds the raised glyph firmly into the key dome
            drawText(
                textLayoutResult = layoutResult,
                color = bevelLowerColor,
                topLeft = Offset(drawX + stepPx * 0.45f, drawY + stepPx * 1.10f)
            )
        }

        if (hasDynamicLed && ledPhaseProvider != null) {
            val phase = ledPhaseProvider()
            val liveTint = computeLedTextColor(
                mode = ledMode,
                phase = phase,
                xNorm = keyXNorm,
                yNorm = keyYNorm,
                isLightKeycap = isLightSurface,
                accent = ledAccentColor,
                intensity = ledIntensity,
                isPressed = isPressed
            )
            // Subtle backlit halo on dark or pressed keys — zero offscreen layers!
            if (!isMiniPreview && (!isLightSurface || isPressed)) {
                val raw = computeLedColorAt(ledMode, phase, keyXNorm, keyYNorm, ledAccentColor)
                val glowAlpha = (if (isPressed) 0.46f else 0.24f) * ledIntensity
                val radius = maxOf(size.width, size.height) * 0.85f
                if (radius > 0f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(raw.copy(alpha = glowAlpha), Color.Transparent),
                            center = center,
                            radius = radius
                        ),
                        radius = radius,
                        center = center
                    )
                }
            }
            drawText(
                textLayoutResult = layoutResult,
                color = liveTint,
                topLeft = origin
            )
        } else {
            drawText(
                textLayoutResult = layoutResult,
                color = faceColor,
                topLeft = origin
            )
        }
    }
}

/**
 * Renders action keycap icons (Shift, Backspace, Globe, Enter, Space) with crisp 3D embossed relief
 * and ZERO offscreen GPU layers via VectorPainter + direct Canvas ColorFilter tinting.
 */
@Composable
fun EmbossedKeyIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    tint: Color,
    size: Dp,
    embossed: Boolean = true,
    embossDepth: Float = 0.85f,
    isLightSurface: Boolean = tint.luminance() < 0.45f,
    isPressed: Boolean = false,
    ledMode: KeyboardLedMode = KeyboardLedMode.OFF,
    ledIntensity: Float = 0.72f,
    ledAccentColor: Color = Color(0xFF38BDF8),
    ledPhaseProvider: (() -> Float)? = null,
    keyXNorm: Float = 0.5f,
    keyYNorm: Float = 0.5f,
    modifier: Modifier = Modifier
) {
    val hasDynamicLed = ledMode != KeyboardLedMode.OFF &&
        ledPhaseProvider != null &&
        ledIntensity > 0.04f &&
        (ledMode != KeyboardLedMode.REACTIVE_PRESS || isPressed)

    val density = LocalDensity.current
    val scale = embossDepth.coerceIn(0.25f, 1.35f)
    val shadowPx = with(density) { (if (isPressed) 0.40.dp else 1.0.dp).toPx() * scale }
    val lowerColor = if (isLightSurface) Color.Black.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.62f)
    val upperHighlight = if (isLightSurface) Color.White.copy(alpha = 0.88f) else Color.White.copy(alpha = 0.16f)

    if (!hasDynamicLed && !embossed) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = tint,
            modifier = modifier.size(size)
        )
        return
    }

    val painter = rememberVectorPainter(imageVector)
    val extraPad = 2.dp
    val extraPx = with(density) { extraPad.toPx() }
    val iconPx = with(density) { size.toPx() }
    val iconSize = Size(iconPx, iconPx)

    Box(modifier = modifier.size(size + extraPad * 2), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (embossed) {
                translate(left = extraPx - shadowPx * 0.30f, top = extraPx - shadowPx * 0.70f) {
                    with(painter) {
                        draw(size = iconSize, colorFilter = ColorFilter.tint(upperHighlight))
                    }
                }
                translate(left = extraPx + shadowPx * 0.45f, top = extraPx + shadowPx * 1.05f) {
                    with(painter) {
                        draw(size = iconSize, colorFilter = ColorFilter.tint(lowerColor))
                    }
                }
            }
            val faceTint = if (hasDynamicLed && ledPhaseProvider != null) {
                computeLedTextColor(
                    mode = ledMode,
                    phase = ledPhaseProvider(),
                    xNorm = keyXNorm,
                    yNorm = keyYNorm,
                    isLightKeycap = isLightSurface,
                    accent = ledAccentColor,
                    intensity = ledIntensity,
                    isPressed = isPressed
                )
            } else {
                tint
            }
            translate(left = extraPx, top = extraPx) {
                with(painter) {
                    draw(size = iconSize, colorFilter = ColorFilter.tint(faceTint))
                }
            }
        }
    }
}

/**
 * Shared high-fidelity backdrop renderer used by Store Preview Cards, Full Interactive Preview,
 * and the real Android IME (`MagwayKeyboardView`) so visual themes look 100% consistent everywhere.
 */
@SuppressLint("DiscouragedApi")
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

    val phaseState = if (needsContinuousWave) {
        val transition = rememberInfiniteTransition(label = "rgb_backdrop_phase")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "rgb_phase"
        )
    } else {
        null
    }
    val phaseProvider: () -> Float = remember(phaseState) {
        { phaseState?.value ?: 0.2f }
    }

    val context = LocalContext.current
    val backgroundPhotoFile = remember(theme.backgroundPhotoPath) {
        theme.backgroundPhotoPath
            ?.takeIf { it.isNotBlank() }
            ?.let { File(it) }
            ?.takeIf { it.exists() }
    }
    val drawableResId = remember(theme.backgroundDrawableName, backgroundPhotoFile) {
        if (backgroundPhotoFile != null) 0
        else theme.backgroundDrawableName
            ?.takeIf { it.isNotBlank() }
            ?.let { name -> context.resources.getIdentifier(name, "drawable", context.packageName) }
            ?: 0
    }
    val adj = theme.backgroundAdjustments
    val colorFilter = remember(adj.brightness, adj.contrast, adj.saturation) {
        buildAdjustedColorFilter(adj)
    }

    Box(modifier = modifier.clipToBounds()) {
        val transformModifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = adj.zoom.coerceIn(1f, 3f)
                scaleY = adj.zoom.coerceIn(1f, 3f)
                translationX = adj.offsetX.coerceIn(-1f, 1f) * size.width * 0.45f
                translationY = adj.offsetY.coerceIn(-1f, 1f) * size.height * 0.45f
                rotationZ = adj.rotationDeg.coerceIn(-180f, 180f)
            }
        val blurModifier = if (!performanceMode && !isMiniPreview && theme.backgroundBlurDp > 0.5f) {
            Modifier.blur(theme.backgroundBlurDp.dp)
        } else {
            Modifier
        }

        when {
            backgroundPhotoFile != null -> {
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
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(bgPrimary, bgSecondary)))
                )
                AsyncImage(
                    model = imageRequest,
                    contentDescription = theme.name,
                    colorFilter = colorFilter,
                    contentScale = if (theme.backgroundCropCenter) ContentScale.Crop else ContentScale.FillBounds,
                    modifier = transformModifier
                        .then(blurModifier)
                        .graphicsLayer { alpha = theme.backgroundOpacity.coerceIn(0.15f, 1f) }
                )
                if (theme.backgroundDimAlpha > 0.01f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = theme.backgroundDimAlpha.coerceIn(0f, 0.85f)))
                    )
                }
            }

            drawableResId != 0 -> {
                Image(
                    painter = painterResource(id = drawableResId),
                    contentDescription = theme.name,
                    colorFilter = colorFilter,
                    contentScale = if (theme.backgroundCropCenter) ContentScale.Crop else ContentScale.FillBounds,
                    modifier = transformModifier
                        .then(blurModifier)
                        .graphicsLayer { alpha = theme.backgroundOpacity.coerceIn(0.20f, 1f) }
                )
                if (theme.backgroundDimAlpha > 0.01f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = theme.backgroundDimAlpha.coerceIn(0f, 0.85f)))
                    )
                }
            }

            else -> {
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
                            phase = phaseProvider()
                        )
                    }
                }
            }
        }

        // Optional delicate color wash so bundled blush textures match exact pastel target hues
        theme.backgroundTintColor?.let { tintLong ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(tintLong))
            )
        }

        // Background-layer sticker decorations
        if (theme.decorations.any { it.layer == DecorationLayer.BACKGROUND }) {
            ThemeDecorationsOverlay(
                decorations = theme.decorations,
                layer = DecorationLayer.BACKGROUND,
                isMiniPreview = isMiniPreview,
                baseStickerSizeDp = 36.dp,
                modifier = Modifier.fillMaxSize()
            )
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
            drawRoundRect(
                color = gold.copy(alpha = 0.42f),
                topLeft = Offset(4f, 4f),
                size = Size(w - 8f, h - 8f),
                cornerRadius = CornerRadius(18f, 18f),
                style = Stroke(width = 2.2f)
            )
            val r = minOf(w, h) * 0.16f
            listOf(
                Offset(12f, 12f),
                Offset(w - 12f, 12f),
                Offset(12f, h - 12f),
                Offset(w - 12f, h - 12f)
            ).forEach { c ->
                drawCircle(color = gold.copy(alpha = 0.26f), radius = r, center = c, style = Stroke(width = 2f))
            }
            val center = Offset(w * 0.5f, h * 0.52f)
            for (k in 0 until 8) {
                val angle = (k * 45.0) * PI / 180.0
                val px = center.x + (cos(angle) * minOf(w, h) * 0.18f).toFloat()
                val py = center.y + (sin(angle) * minOf(w, h) * 0.18f).toFloat()
                drawCircle(color = gold.copy(alpha = 0.15f), radius = minOf(w, h) * 0.09f, center = Offset(px, py))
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
