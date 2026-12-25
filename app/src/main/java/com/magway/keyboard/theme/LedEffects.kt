package com.magway.keyboard.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Multi-mode RGB / LED lighting effects rendered around the keyboard frame,
 * under-key cavity, keycap rims, and backlit 3D embossed key legends.
 */
enum class KeyboardLedMode(
    val id: String,
    val labelEn: String,
    val labelMy: String,
    val previewColors: List<Long>
) {
    OFF(
        id = "OFF",
        labelEn = "Off",
        labelMy = "ပိတ်",
        previewColors = listOf(0xFF64748B, 0xFF94A3B8)
    ),
    AURORA_FLOW(
        id = "AURORA_FLOW",
        labelEn = "Aurora",
        labelMy = "အော်ရိုရာ",
        previewColors = listOf(0xFF10B981, 0xFF06B6D4, 0xFF6366F1, 0xFFA855F7)
    ),
    RAINBOW_WAVE(
        id = "RAINBOW_WAVE",
        labelEn = "Rainbow",
        labelMy = "သက်တံ့",
        previewColors = listOf(0xFFFF3B6B, 0xFFFF9F1C, 0xFFFFE600, 0xFF2EC4B6, 0xFF3A86FF, 0xFF9B5DE5)
    ),
    CYBER_NEON(
        id = "CYBER_NEON",
        labelEn = "Cyber Neon",
        labelMy = "ဆိုင်ဘာ",
        previewColors = listOf(0xFFFF007F, 0xFF8338EC, 0xFF00F5FF)
    ),
    BREATHING(
        id = "BREATHING",
        labelEn = "Breathing",
        labelMy = "အသက်ရှူမီး",
        previewColors = listOf(0xFF38BDF8, 0xFF818CF8, 0xFFC084FC)
    ),
    REACTIVE_PRESS(
        id = "REACTIVE_PRESS",
        labelEn = "Tap Glow",
        labelMy = "နှိပ်ချက်မီး",
        previewColors = listOf(0xFF00F5D4, 0xFF00BBF9, 0xFF9B5DE5)
    ),
    STARFALL(
        id = "STARFALL",
        labelEn = "Starfall",
        labelMy = "ကြယ်မိုးမီး",
        previewColors = listOf(0xFF0EA5E9, 0xFF67E8F9, 0xFFFDE047)
    ),
    WARM_GOLD(
        id = "WARM_GOLD",
        labelEn = "Gold Luxe",
        labelMy = "ရွှေရောင်မီး",
        previewColors = listOf(0xFFF59E0B, 0xFFFDE68A, 0xFFD97706)
    );

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelMy

    val isAnimated: Boolean
        get() = this != OFF && this != REACTIVE_PRESS

    companion object {
        fun fromId(id: String?): KeyboardLedMode =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: AURORA_FLOW
    }
}

private val RAINBOW_PALETTE = listOf(
    Color(0xFFFF3B6B),
    Color(0xFFFF9F1C),
    Color(0xFFFDE047),
    Color(0xFF10B981),
    Color(0xFF06B6D4),
    Color(0xFF6366F1),
    Color(0xFFA855F7)
)
private val AURORA_PALETTE = listOf(
    Color(0xFF10B981),
    Color(0xFF06B6D4),
    Color(0xFF6366F1),
    Color(0xFFA855F7),
    Color(0xFF38BDF8)
)
private val CYBER_PALETTE = listOf(
    Color(0xFFFF007F),
    Color(0xFF8338EC),
    Color(0xFF00F5FF),
    Color(0xFF3A86FF)
)
private val REACTIVE_PALETTE = listOf(
    Color(0xFF00F5D4),
    Color(0xFF00BBF9),
    Color(0xFF9B5DE5)
)
private val STARFALL_PALETTE = listOf(
    Color(0xFF0EA5E9),
    Color(0xFF67E8F9),
    Color(0xFFFDE047),
    Color(0xFF38BDF8)
)
private val GOLD_PALETTE = listOf(
    Color(0xFFD97706),
    Color(0xFFF59E0B),
    Color(0xFFFDE68A),
    Color(0xFFF59E0B)
)

private fun samplePalette(colors: List<Color>, t: Float): Color {
    if (colors.isEmpty()) return Color.Cyan
    if (colors.size == 1) return colors[0]
    val wrapped = ((t % 1f) + 1f) % 1f
    val scaled = wrapped * colors.size
    val idx = scaled.toInt() % colors.size
    val next = (idx + 1) % colors.size
    val frac = scaled - scaled.toInt()
    return lerp(colors[idx], colors[next], frac)
}

fun ledPaletteColors(mode: KeyboardLedMode, accent: Color = Color(0xFF38BDF8)): List<Color> =
    when (mode) {
        KeyboardLedMode.OFF -> emptyList()
        KeyboardLedMode.BREATHING -> listOf(
            accent,
            Color(0xFF818CF8),
            Color(0xFF38BDF8),
            accent
        )
        else -> mode.previewColors.map { Color(it) }
    }

/**
 * Computes the real-time LED rim / backlight color for a given key position (xNorm, yNorm).
 * Pure math with zero allocations for silky 60/120fps rendering.
 */
fun computeLedColorAt(
    mode: KeyboardLedMode,
    phase: Float,
    xNorm: Float,
    yNorm: Float,
    accent: Color = Color(0xFF38BDF8)
): Color {
    return when (mode) {
        KeyboardLedMode.OFF -> Color.Transparent
        KeyboardLedMode.RAINBOW_WAVE -> {
            samplePalette(RAINBOW_PALETTE, xNorm * 0.85f + yNorm * 0.15f - phase)
        }
        KeyboardLedMode.AURORA_FLOW -> {
            val wave = sin((xNorm * 2.4f + yNorm * 1.4f + phase * 2f) * PI).toFloat() * 0.2f
            samplePalette(AURORA_PALETTE, xNorm * 0.55f + phase * 0.7f + wave)
        }
        KeyboardLedMode.CYBER_NEON -> {
            samplePalette(CYBER_PALETTE, abs(xNorm - 0.5f) * 1.6f + yNorm * 0.4f - phase)
        }
        KeyboardLedMode.BREATHING -> {
            val pulse = 0.5f + 0.5f * sin(phase * 2f * PI).toFloat()
            lerp(accent, Color(0xFF38BDF8), pulse * 0.65f)
        }
        KeyboardLedMode.REACTIVE_PRESS -> {
            samplePalette(REACTIVE_PALETTE, xNorm * 0.6f + yNorm * 0.4f)
        }
        KeyboardLedMode.STARFALL -> {
            samplePalette(STARFALL_PALETTE, yNorm * 0.9f + xNorm * 0.35f - phase * 1.4f)
        }
        KeyboardLedMode.WARM_GOLD -> {
            samplePalette(GOLD_PALETTE, xNorm * 0.7f + yNorm * 0.2f - phase * 0.75f)
        }
    }
}

/**
 * Computes the synchronized LED legend color applied directly onto keycap letters/icons
 * in the Draw phase (zero recompositions).
 * - On DARK keycaps: luminous backlit RGB legend brightened toward pure white.
 * - On LIGHT keycaps: rich jewel-toned saturated LED hue with crisp contrast against porcelain keys.
 */
fun computeLedTextColor(
    mode: KeyboardLedMode,
    phase: Float,
    xNorm: Float,
    yNorm: Float,
    isLightKeycap: Boolean,
    accent: Color = Color(0xFF38BDF8),
    intensity: Float = 0.72f,
    isPressed: Boolean = false
): Color {
    if (mode == KeyboardLedMode.OFF) return Color.Transparent
    val raw = computeLedColorAt(mode, phase, xNorm, yNorm, accent)
    val clamped = intensity.coerceIn(0.15f, 1f)
    if (isLightKeycap) {
        // Deepen hue cleanly so letters shimmer richly on white/pink/ice keycaps without washing out
        val deepened = Color(
            red = (raw.red * 0.68f).coerceIn(0f, 1f),
            green = (raw.green * 0.64f).coerceIn(0f, 1f),
            blue = (raw.blue * 0.76f).coerceIn(0f, 1f),
            alpha = if (isPressed) 0.96f else (0.58f + clamped * 0.32f).coerceIn(0.45f, 0.92f)
        )
        return deepened
    } else {
        // Brighten hue slightly for authentic glowing backlit legends on dark keycaps
        val luminous = lerp(raw, Color.White, if (isPressed) 0.48f else 0.26f)
        return luminous.copy(alpha = if (isPressed) 1f else (0.68f + clamped * 0.30f).coerceIn(0.50f, 0.98f))
    }
}

/**
 * Single GPU-drawn Canvas layer that adds refined RGB LED perimeter filaments,
 * atmospheric under-key glow washes, and starfall accents with zero per-frame recompositions.
 */
@Composable
fun LedBackdropOverlay(
    mode: KeyboardLedMode,
    intensity: Float,
    accent: Color,
    isLightBackdrop: Boolean,
    phaseProvider: () -> Float,
    modifier: Modifier = Modifier
) {
    if (mode == KeyboardLedMode.OFF || intensity <= 0.02f) return
    val clamped = intensity.coerceIn(0.1f, 1f)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val phase = phaseProvider()
        val washScale = if (isLightBackdrop) 0.16f else 0.26f
        val rimScale = if (isLightBackdrop) 0.60f else 0.86f

        when (mode) {
            KeyboardLedMode.OFF -> Unit

            KeyboardLedMode.RAINBOW_WAVE,
            KeyboardLedMode.AURORA_FLOW,
            KeyboardLedMode.CYBER_NEON,
            KeyboardLedMode.WARM_GOLD -> {
                val c0 = computeLedColorAt(mode, phase, 0.0f, 0.2f, accent)
                val c1 = computeLedColorAt(mode, phase, 0.33f, 0.5f, accent)
                val c2 = computeLedColorAt(mode, phase, 0.66f, 0.5f, accent)
                val c3 = computeLedColorAt(mode, phase, 1.0f, 0.8f, accent)

                // Soft atmospheric under-key glow wash
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            c0.copy(alpha = washScale * clamped),
                            c1.copy(alpha = washScale * 0.82f * clamped),
                            c2.copy(alpha = washScale * 0.82f * clamped),
                            c3.copy(alpha = washScale * clamped)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    )
                )

                // Crisp top glowing LED filament strip
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(
                            c0.copy(alpha = rimScale * clamped),
                            c1.copy(alpha = rimScale * clamped),
                            c2.copy(alpha = rimScale * clamped),
                            c3.copy(alpha = rimScale * clamped)
                        )
                    ),
                    start = Offset(0f, 1.8f),
                    end = Offset(w, 1.8f),
                    strokeWidth = 2.6f + clamped * 1.4f,
                    cap = StrokeCap.Round
                )

                // Soft downward light diffusion
                drawRect(
                    brush = Brush.verticalGradient(
                        0.0f to c1.copy(alpha = (if (isLightBackdrop) 0.14f else 0.22f) * clamped),
                        0.18f to c2.copy(alpha = 0.04f * clamped),
                        0.34f to Color.Transparent
                    )
                )

                // Subtle glowing outer perimeter hairline
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            c0.copy(alpha = rimScale * 0.50f * clamped),
                            c1.copy(alpha = rimScale * 0.36f * clamped),
                            c2.copy(alpha = rimScale * 0.44f * clamped),
                            c3.copy(alpha = rimScale * 0.56f * clamped)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    ),
                    topLeft = Offset(1.5f, 1.5f),
                    size = Size((w - 3f).coerceAtLeast(1f), (h - 3f).coerceAtLeast(1f)),
                    cornerRadius = CornerRadius(22f, 22f),
                    style = Stroke(width = 1.6f + clamped * 0.8f)
                )
            }

            KeyboardLedMode.BREATHING -> {
                val breath = 0.35f + 0.65f * (0.5f + 0.5f * sin(phase * 2f * PI).toFloat())
                val core = computeLedColorAt(mode, phase, 0.5f, 0.5f, accent)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            core.copy(alpha = washScale * 1.15f * breath * clamped),
                            core.copy(alpha = washScale * 0.32f * breath * clamped),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, h * 0.52f),
                        radius = maxOf(w, h) * 0.72f
                    ),
                    radius = maxOf(w, h) * 0.72f,
                    center = Offset(w * 0.5f, h * 0.52f)
                )
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            core.copy(alpha = rimScale * breath * clamped),
                            Color.Transparent
                        )
                    ),
                    start = Offset(0f, 2f),
                    end = Offset(w, 2f),
                    strokeWidth = 3.2f + breath * 2.2f
                )
                drawRoundRect(
                    color = core.copy(alpha = rimScale * 0.62f * breath * clamped),
                    topLeft = Offset(2f, 2f),
                    size = Size((w - 4f).coerceAtLeast(1f), (h - 4f).coerceAtLeast(1f)),
                    cornerRadius = CornerRadius(24f, 24f),
                    style = Stroke(width = 2.2f + breath * 1.2f)
                )
            }

            KeyboardLedMode.REACTIVE_PRESS -> {
                // Subtle standby edge filament indicating tap-reactive LED mode is armed
                val c0 = Color(0xFF00F5D4).copy(alpha = 0.38f * clamped)
                val c1 = Color(0xFF00BBF9).copy(alpha = 0.34f * clamped)
                val c2 = Color(0xFF9B5DE5).copy(alpha = 0.38f * clamped)
                drawLine(
                    brush = Brush.horizontalGradient(listOf(c0, c1, c2)),
                    start = Offset(0f, 1.5f),
                    end = Offset(w, 1.5f),
                    strokeWidth = 2.6f
                )
            }

            KeyboardLedMode.STARFALL -> {
                val columns = 9
                for (i in 0 until columns) {
                    val x = w * ((i + 0.5f) / columns)
                    val speedOffset = (i * 0.37f) % 1f
                    val yNorm = ((phase * 1.15f + speedOffset) % 1f)
                    val y = yNorm * h
                    val starColor = if (i % 3 == 0) Color(0xFFFDE047) else if (i % 2 == 0) Color(0xFF67E8F9) else Color(0xFF38BDF8)
                    val trailLen = h * 0.28f
                    drawLine(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, starColor.copy(alpha = 0.42f * clamped)),
                            startY = (y - trailLen).coerceAtLeast(0f),
                            endY = y
                        ),
                        start = Offset(x, (y - trailLen).coerceAtLeast(0f)),
                        end = Offset(x, y),
                        strokeWidth = 2.8f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                starColor.copy(alpha = 0.72f * clamped),
                                starColor.copy(alpha = 0.14f * clamped),
                                Color.Transparent
                            ),
                            center = Offset(x, y),
                            radius = 18f + clamped * 12f
                        ),
                        radius = 18f + clamped * 12f,
                        center = Offset(x, y)
                    )
                }
                val edgeColor = lerp(Color(0xFF0EA5E9), Color(0xFFFDE047), 0.5f + 0.5f * cos(phase * 2f * PI).toFloat())
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color(0xFF38BDF8).copy(alpha = rimScale * clamped), edgeColor.copy(alpha = rimScale * clamped), Color(0xFF0EA5E9).copy(alpha = rimScale * clamped))
                    ),
                    start = Offset(0f, 2f),
                    end = Offset(w, 2f),
                    strokeWidth = 3.0f
                )
            }
        }
    }
}
