package com.magway.keyboard.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Renders all decorations belonging to [layer] inside the parent keyboard/preview Box.
 * When [editable] is false (IME and previews), decorations are strictly touch-passthrough.
 */
@Composable
fun ThemeDecorationsOverlay(
    decorations: List<ThemeDecoration>,
    layer: DecorationLayer,
    modifier: Modifier = Modifier,
    editable: Boolean = false,
    selectedDecorationId: String? = null,
    isMiniPreview: Boolean = false,
    baseStickerSizeDp: Dp = 32.dp,
    onSelectDecoration: ((String) -> Unit)? = null,
    onMoveDecoration: ((String, Float, Float) -> Unit)? = null
) {
    val filtered = remember(decorations, layer) {
        decorations.filter { it.layer == layer }.sortedBy { it.zOrder }
    }
    if (filtered.isEmpty()) return

    val context = LocalContext.current
    val density = LocalDensity.current

    BoxWithConstraints(modifier = modifier) {
        val widthPx = with(density) { maxWidth.toPx().coerceAtLeast(1f) }
        val heightPx = with(density) { maxHeight.toPx().coerceAtLeast(1f) }
        val sizeScaleFactor = if (isMiniPreview) 0.56f else 1.0f

        filtered.forEach { dec ->
            val sticker = remember(dec.stickerKey) { BuiltInSticker.fromKey(dec.stickerKey) }
            val imageFile = remember(dec.imagePath) {
                dec.imagePath
                    ?.takeIf { it.isNotBlank() }
                    ?.let { File(it) }
                    ?.takeIf { it.exists() }
            }
            if (sticker == null && imageFile == null) return@forEach

            val isLace = sticker == BuiltInSticker.LACE_TRIM
            val itemWidthDp = if (isLace) {
                (maxWidth * (0.48f * dec.scale).coerceIn(0.22f, 1.05f))
            } else {
                baseStickerSizeDp * sizeScaleFactor * dec.scale
            }
            val itemHeightDp = if (isLace) {
                (14.dp * sizeScaleFactor * dec.scale).coerceIn(6.dp, 28.dp)
            } else {
                baseStickerSizeDp * sizeScaleFactor * dec.scale
            }

            val halfW = with(density) { itemWidthDp.toPx() / 2f }
            val halfH = with(density) { itemHeightDp.toPx() / 2f }
            val centerX = dec.xNorm * widthPx
            val centerY = dec.yNorm * heightPx

            val isSelected = editable && dec.id == selectedDecorationId
            val currentDec by rememberUpdatedState(dec)
            val currentMove by rememberUpdatedState(onMoveDecoration)
            val currentSelect by rememberUpdatedState(onSelectDecoration)

            val interactionModifier = if (editable && onMoveDecoration != null) {
                Modifier
                    .pointerInput(dec.id) {
                        detectTapGestures(onTap = { currentSelect?.invoke(dec.id) })
                    }
                    .pointerInput(dec.id, widthPx, heightPx) {
                        detectDragGestures(
                            onDragStart = { currentSelect?.invoke(dec.id) },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                val latest = currentDec
                                val nextX = (latest.xNorm + dragAmount.x / widthPx).coerceIn(0f, 1f)
                                val nextY = (latest.yNorm + dragAmount.y / heightPx).coerceIn(0f, 1f)
                                currentMove?.invoke(latest.id, nextX, nextY)
                            }
                        )
                    }
            } else {
                Modifier
            }

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (centerX - halfW).roundToInt(),
                            (centerY - halfH).roundToInt()
                        )
                    }
                    .size(width = itemWidthDp, height = itemHeightDp)
                    .graphicsLayer {
                        rotationZ = dec.rotationDeg
                        alpha = dec.opacity.coerceIn(0.05f, 1f)
                    }
                    .then(
                        if (isSelected) {
                            Modifier.border(1.5.dp, Color(0xFF38BDF8), RoundedCornerShape(6.dp))
                        } else {
                            Modifier
                        }
                    )
                    .then(interactionModifier)
            ) {
                if (imageFile != null) {
                    // Use ARGB_8888 (allowRgb565 = false) to preserve PNG alpha transparency!
                    val request = remember(imageFile, isMiniPreview) {
                        val px = if (isMiniPreview) 160 else 384
                        ImageRequest.Builder(context)
                            .data(imageFile)
                            .size(px, px)
                            .allowRgb565(false)
                            .crossfade(false)
                            .build()
                    }
                    AsyncImage(
                        model = request,
                        contentDescription = "Theme sticker",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (sticker != null) {
                    BuiltInStickerArt(
                        sticker = sticker,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
fun BuiltInStickerArt(
    sticker: BuiltInSticker,
    modifier: Modifier = Modifier,
    alpha: Float = 1f
) {
    Canvas(modifier = modifier.alpha(alpha)) {
        when (sticker) {
            BuiltInSticker.PINK_BOW -> drawSatinBow(
                primary = Color(0xFFFF8DB8),
                highlight = Color(0xFFFFCFE2),
                stroke = Color(0xFF6B2D45)
            )
            BuiltInSticker.LAVENDER_BOW -> drawSatinBow(
                primary = Color(0xFFB794F4),
                highlight = Color(0xFFE9D8FD),
                stroke = Color(0xFF2B213A)
            )
            BuiltInSticker.SAKURA_BLOSSOM -> drawSakuraBlossom()
            BuiltInSticker.OCEAN_WAVE -> drawWaveCrest()
            BuiltInSticker.SPARKLE_STAR -> drawSparkleStar()
            BuiltInSticker.PASTEL_HEART -> drawGlossyHeart()
            BuiltInSticker.CRESCENT_MOON -> drawCrescentMoon()
            BuiltInSticker.LACE_TRIM -> drawLaceTrim()
            BuiltInSticker.CUTE_PAW -> drawCutePaw()
            BuiltInSticker.GOTHIC_DIAMOND -> drawCharmGem()
        }
    }
}

private fun DrawScope.drawSatinBow(primary: Color, highlight: Color, stroke: Color) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.48f
    val strokeW = (minOf(w, h) * 0.055f).coerceAtLeast(1.1f)

    // Hanging tails
    val leftTail = Path().apply {
        moveTo(cx - w * 0.05f, cy + h * 0.06f)
        lineTo(cx - w * 0.24f, h * 0.90f)
        lineTo(cx - w * 0.11f, h * 0.80f)
        lineTo(cx - w * 0.02f, cy + h * 0.12f)
        close()
    }
    val rightTail = Path().apply {
        moveTo(cx + w * 0.05f, cy + h * 0.06f)
        lineTo(cx + w * 0.24f, h * 0.90f)
        lineTo(cx + w * 0.11f, h * 0.80f)
        lineTo(cx + w * 0.02f, cy + h * 0.12f)
        close()
    }
    drawPath(leftTail, primary)
    drawPath(leftTail, stroke, style = Stroke(strokeW, join = StrokeJoin.Round))
    drawPath(rightTail, primary)
    drawPath(rightTail, stroke, style = Stroke(strokeW, join = StrokeJoin.Round))

    // Left ribbon loop
    val leftLoop = Path().apply {
        moveTo(cx, cy)
        cubicTo(cx - w * 0.18f, cy - h * 0.44f, w * 0.04f, cy - h * 0.34f, w * 0.06f, cy + h * 0.02f)
        cubicTo(w * 0.06f, cy + h * 0.30f, cx - w * 0.22f, cy + h * 0.32f, cx, cy)
        close()
    }
    // Right ribbon loop
    val rightLoop = Path().apply {
        moveTo(cx, cy)
        cubicTo(cx + w * 0.18f, cy - h * 0.44f, w * 0.96f, cy - h * 0.34f, w * 0.94f, cy + h * 0.02f)
        cubicTo(w * 0.94f, cy + h * 0.30f, cx + w * 0.22f, cy + h * 0.32f, cx, cy)
        close()
    }
    val loopBrush = Brush.verticalGradient(listOf(highlight, primary))
    drawPath(leftLoop, loopBrush)
    drawPath(leftLoop, stroke, style = Stroke(strokeW, join = StrokeJoin.Round))
    drawPath(rightLoop, loopBrush)
    drawPath(rightLoop, stroke, style = Stroke(strokeW, join = StrokeJoin.Round))

    // Inner crease highlights
    drawLine(stroke.copy(alpha = 0.55f), Offset(cx - w * 0.08f, cy), Offset(w * 0.24f, cy - h * 0.05f), strokeWidth = strokeW * 0.7f, cap = StrokeCap.Round)
    drawLine(stroke.copy(alpha = 0.55f), Offset(cx + w * 0.08f, cy), Offset(w * 0.76f, cy - h * 0.05f), strokeWidth = strokeW * 0.7f, cap = StrokeCap.Round)

    // Center knot
    val knotW = w * 0.20f
    val knotH = h * 0.26f
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.9f), primary)),
        topLeft = Offset(cx - knotW / 2f, cy - knotH / 2f),
        size = Size(knotW, knotH),
        cornerRadius = CornerRadius(knotW * 0.45f, knotW * 0.45f)
    )
    drawRoundRect(
        color = stroke,
        topLeft = Offset(cx - knotW / 2f, cy - knotH / 2f),
        size = Size(knotW, knotH),
        cornerRadius = CornerRadius(knotW * 0.45f, knotW * 0.45f),
        style = Stroke(strokeW)
    )
}

private fun DrawScope.drawSakuraBlossom() {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = minOf(size.width, size.height) * 0.27f
    val dist = r * 1.05f
    for (i in 0 until 5) {
        val angle = ((i * 72.0) - 90.0) * PI / 180.0
        val px = cx + (cos(angle) * dist).toFloat()
        val py = cy + (sin(angle) * dist).toFloat()
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFFFFF), Color(0xFFFFB7CE), Color(0xFFF48FB1)),
                center = Offset(px, py),
                radius = r
            ),
            radius = r,
            center = Offset(px, py)
        )
    }
    drawCircle(Color(0xFFFFE082), radius = r * 0.46f, center = Offset(cx, cy))
    drawCircle(Color(0xFFF06292).copy(alpha = 0.7f), radius = r * 0.24f, center = Offset(cx, cy))
}

private fun DrawScope.drawWaveCrest() {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(0f, h * 0.78f)
        cubicTo(w * 0.20f, h * 0.18f, w * 0.52f, h * 0.10f, w * 0.62f, h * 0.36f)
        cubicTo(w * 0.50f, h * 0.36f, w * 0.44f, h * 0.50f, w * 0.56f, h * 0.58f)
        cubicTo(w * 0.72f, h * 0.68f, w * 0.88f, h * 0.48f, w, h * 0.62f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(path, Brush.verticalGradient(listOf(Color(0xFFFAF3E0), Color(0xFF5D7A96), Color(0xFF1F3854))))
    drawPath(path, Color(0xFFFAF3E0).copy(alpha = 0.9f), style = Stroke(width = (minOf(w, h) * 0.06f).coerceAtLeast(1.2f), cap = StrokeCap.Round))
}

private fun DrawScope.drawSparkleStar() {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val star = Path().apply {
        moveTo(cx, h * 0.06f)
        quadraticTo(cx + w * 0.08f, cy - h * 0.08f, w * 0.94f, cy)
        quadraticTo(cx + w * 0.08f, cy + h * 0.08f, cx, h * 0.94f)
        quadraticTo(cx - w * 0.08f, cy + h * 0.08f, w * 0.06f, cy)
        quadraticTo(cx - w * 0.08f, cy - h * 0.08f, cx, h * 0.06f)
        close()
    }
    drawPath(star, Brush.radialGradient(listOf(Color.White, Color(0xFFE9D8FD), Color(0xFFF9A8D4)), center = Offset(cx, cy), radius = w * 0.5f))
    drawPath(star, Color(0xFF9F7AEA).copy(alpha = 0.6f), style = Stroke(width = (minOf(w, h) * 0.04f).coerceAtLeast(1f)))
}

private fun DrawScope.drawGlossyHeart() {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.5f, h * 0.88f)
        cubicTo(w * 0.12f, h * 0.64f, w * 0.06f, h * 0.24f, w * 0.30f, h * 0.16f)
        cubicTo(w * 0.44f, h * 0.12f, w * 0.50f, h * 0.28f, w * 0.50f, h * 0.34f)
        cubicTo(w * 0.50f, h * 0.28f, w * 0.56f, h * 0.12f, w * 0.70f, h * 0.16f)
        cubicTo(w * 0.94f, h * 0.24f, w * 0.88f, h * 0.64f, w * 0.5f, h * 0.88f)
        close()
    }
    drawPath(path, Brush.verticalGradient(listOf(Color(0xFFFFB3CE), Color(0xFFF472B6))))
    drawPath(path, Color(0xFF831843).copy(alpha = 0.65f), style = Stroke(width = (minOf(w, h) * 0.05f).coerceAtLeast(1f)))
    drawCircle(Color.White.copy(alpha = 0.75f), radius = minOf(w, h) * 0.08f, center = Offset(w * 0.32f, h * 0.34f))
}

private fun DrawScope.drawCrescentMoon() {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val r = minOf(w, h) * 0.38f
    drawCircle(Color(0xFFD8B4FE), radius = r, center = Offset(cx, cy))
    drawCircle(Color(0xFF1F1D26).copy(alpha = 0.92f), radius = r * 0.80f, center = Offset(cx + r * 0.34f, cy - r * 0.18f))
    drawCircle(Color(0xFFF9A8D4), radius = r * 0.16f, center = Offset(cx + r * 0.58f, cy - r * 0.38f))
}

private fun DrawScope.drawLaceTrim() {
    val w = size.width
    val h = size.height
    val count = 8
    val seg = w / count
    val r = seg * 0.52f
    for (i in 0 until count) {
        val cx = seg * i + seg / 2f
        drawCircle(
            color = Color(0xFFFFF8FA),
            radius = r,
            center = Offset(cx, h * 0.55f)
        )
        drawCircle(
            color = Color(0xFFF48FB1).copy(alpha = 0.65f),
            radius = r,
            center = Offset(cx, h * 0.55f),
            style = Stroke(width = 1.2f)
        )
        drawCircle(
            color = Color(0xFFF8BBD0).copy(alpha = 0.8f),
            radius = r * 0.25f,
            center = Offset(cx, h * 0.55f)
        )
    }
}

private fun DrawScope.drawCutePaw() {
    val w = size.width
    val h = size.height
    val padColor = Color(0xFFFBB6CE)
    val rim = Color(0xFF6B2D45).copy(alpha = 0.55f)
    // Main pad
    drawOval(padColor, topLeft = Offset(w * 0.24f, h * 0.44f), size = Size(w * 0.52f, h * 0.42f))
    drawOval(rim, topLeft = Offset(w * 0.24f, h * 0.44f), size = Size(w * 0.52f, h * 0.42f), style = Stroke(1.2f))
    // 4 toes
    val toes = listOf(0.20f to 0.36f, 0.39f to 0.22f, 0.61f to 0.22f, 0.80f to 0.36f)
    toes.forEach { (tx, ty) ->
        drawCircle(padColor, radius = minOf(w, h) * 0.12f, center = Offset(w * tx, h * ty))
        drawCircle(rim, radius = minOf(w, h) * 0.12f, center = Offset(w * tx, h * ty), style = Stroke(1.1f))
    }
}

private fun DrawScope.drawCharmGem() {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.5f, h * 0.08f)
        lineTo(w * 0.88f, h * 0.5f)
        lineTo(w * 0.5f, h * 0.92f)
        lineTo(w * 0.12f, h * 0.5f)
        close()
    }
    drawPath(path, Brush.linearGradient(listOf(Color(0xFFE9D8FD), Color(0xFFA78BFA), Color(0xFFF472B6))))
    drawPath(path, Color(0xFF2B213A), style = Stroke(width = (minOf(w, h) * 0.055f).coerceAtLeast(1.1f)))
    drawLine(Color.White.copy(alpha = 0.75f), Offset(w * 0.5f, h * 0.14f), Offset(w * 0.5f, h * 0.86f), strokeWidth = 1.2f)
}
