package com.magway.keyboard.keyboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.util.SparseArray
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View

/**
 * High-speed, multi-touch rollover keyboard View matching Gboard Myanmar (Unicode)
 * with a clean, minimalist bright-white & light-blue/cyan Material You design.
 *
 * Features:
 * - Clean Material You palette: `#F2F6FA` surface, `#FFFFFF` pill keys, `#DCE6F1` utility keys,
 *   and `#00A3FF` Enter/Send pill button with subtle bottom bevel shadow.
 * - Multi-touch pointer ID tracking (`SparseArray<TouchKey>`) for true rollover (fast two-thumb
 *   typing never drops keystrokes).
 * - Long-press (`280ms`) slide-to-select floating pill popup menu for alternate characters.
 * - Spacebar horizontal swipe cursor control (`16dp` step = 1 cursor move left/right).
 * - Backspace hold-to-repeat (`380ms` initial delay, `55ms` continuous interval).
 * - Floating teardrop/pill key-press preview bubble directly above the pressed key on ACTION_DOWN.
 * - Instant non-blocking `HapticFeedbackConstants.KEYBOARD_TAP` feedback.
 */
class KeyboardTouchView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class TouchKey(
        val id: String,
        val label: String,
        val output: String,
        val type: KeyType = KeyType.CHARACTER,
        val longPressOptions: List<String> = emptyList(),
        val bounds: RectF = RectF()
    )

    companion object {
        const val LONG_PRESS_DELAY_MS = 280L
        const val BACKSPACE_INITIAL_DELAY_MS = 380L
        const val BACKSPACE_REPEAT_INTERVAL_MS = 55L
        const val SPACE_CURSOR_STEP_DP = 16f
    }

    private val density = context.resources.displayMetrics.density
    private val spaceStepPx = (SPACE_CURSOR_STEP_DP * density).coerceAtLeast(30f)
    private val keyRadiusPx = 9f * density
    private val bevelHeightPx = 1.6f * density
    private val popupItemWidthPx = 42f * density
    private val popupItemGapPx = 4f * density
    private val popupPadPx = 6f * density
    private val popupHeightPx = 48f * density

    private val keys = ArrayList<TouchKey>(48)
    private val activePointers = SparseArray<TouchKey>(8)

    private val gestureHandler = Handler(Looper.getMainLooper())
    private var backspacePointerId: Int = MotionEvent.INVALID_POINTER_ID
    private var longPressPointerId: Int = MotionEvent.INVALID_POINTER_ID
    private var activeAltKey: TouchKey? = null
    private var highlightedAltIndex: Int = 0
    private var spacePointerId: Int = MotionEvent.INVALID_POINTER_ID
    private var spaceLastStepX: Float = 0f
    private var spaceCursorMoved: Boolean = false
    private var pendingAltKey: TouchKey? = null

    var onKeyCommit: ((TouchKey) -> Unit)? = null
    var onAltCommit: ((String) -> Unit)? = null
    var onBackspace: ((isRepeat: Boolean) -> Unit)? = null
    var onActionKey: ((KeyType) -> Unit)? = null
    var onCursorMove: ((deltaSteps: Int) -> Unit)? = null
    var hapticEnabled: Boolean = true

    // Clean bright-white & light-blue/cyan Material You paints
    private val bgPaint = Paint().apply { color = 0xFFF2F6FA.toInt() }
    private val keyWhitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() }
    private val keyUtilityPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFDCE6F1.toInt() }
    private val keyEnterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF00A3FF.toInt() }
    private val keyPressedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFCFE8FF.toInt() }
    private val keyBevelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x14000000 }
    private val keyBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x1A0F172A
        style = Paint.Style.STROKE
        strokeWidth = 0.7f * density
    }
    private val hintDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x7064748B }
    private val keyTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF0F172A.toInt()
        textAlign = Paint.Align.CENTER
        textSize = 19f * context.resources.displayMetrics.scaledDensity
    }
    private val keyEnterTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt()
        textAlign = Paint.Align.CENTER
        textSize = 16f * context.resources.displayMetrics.scaledDensity
    }
    private val popupBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt()
        setShadowLayer(8f * density, 0f, 2f * density, 0x260F172A)
    }
    private val popupHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF00A3FF.toInt() }
    private val popupItemBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x80DCE6F1.toInt() }
    private val popupTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF0F172A.toInt()
        textAlign = Paint.Align.CENTER
        textSize = 21f * context.resources.displayMetrics.scaledDensity
    }
    private val popupHighlightTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt()
        textAlign = Paint.Align.CENTER
        textSize = 21f * context.resources.displayMetrics.scaledDensity
    }
    private val tempRect = RectF()
    private val teardropPath = Path()

    private val backspaceRepeater = object : Runnable {
        override fun run() {
            if (backspacePointerId == MotionEvent.INVALID_POINTER_ID) return
            onBackspace?.invoke(true)
            gestureHandler.postDelayed(this, BACKSPACE_REPEAT_INTERVAL_MS)
        }
    }

    private val longPressTrigger = Runnable {
        val key = pendingAltKey ?: return@Runnable
        if (key.longPressOptions.isEmpty() || longPressPointerId == MotionEvent.INVALID_POINTER_ID) return@Runnable
        activeAltKey = key
        highlightedAltIndex = 0
        triggerHaptic(HapticFeedbackConstants.LONG_PRESS)
        invalidate()
    }

    init {
        isClickable = true
        isFocusable = false
        isHapticFeedbackEnabled = true
        setLayerType(LAYER_TYPE_SOFTWARE, null) // crisp drop shadow on floating teardrop & popup pills
    }

    /**
     * Replaces the rendered key grid and recalculates layout bounds.
     */
    fun setKeyRows(rows: List<List<TouchKey>>) {
        keys.clear()
        for (row in rows) {
            keys.addAll(row)
        }
        requestLayout()
        invalidate()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN,
            MotionEvent.ACTION_POINTER_DOWN -> {
                val actionIndex = event.actionIndex
                val pointerId = event.getPointerId(actionIndex)
                val x = event.getX(actionIndex)
                val y = event.getY(actionIndex)

                val hitKey = findKeyAt(x, y) ?: return true

                // Multi-touch rollover: commit previously held character key immediately
                if (activePointers.size() > 0 && hitKey.type == KeyType.CHARACTER && activeAltKey == null) {
                    flushPendingCharacterKeys()
                }

                activePointers.put(pointerId, hitKey)
                triggerHaptic(HapticFeedbackConstants.KEYBOARD_TAP)

                when (hitKey.type) {
                    KeyType.BACKSPACE -> {
                        onBackspace?.invoke(false)
                        startBackspaceRepeat(pointerId)
                    }
                    KeyType.SPACE -> {
                        spacePointerId = pointerId
                        spaceLastStepX = x
                        spaceCursorMoved = false
                    }
                    KeyType.CHARACTER -> {
                        if (hitKey.longPressOptions.isNotEmpty()) {
                            scheduleLongPress(pointerId, hitKey)
                        }
                    }
                    else -> Unit
                }
                invalidate()
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                var visualChanged = false
                for (i in 0 until event.pointerCount) {
                    val pointerId = event.getPointerId(i)
                    val x = event.getX(i)
                    val y = event.getY(i)

                    // Slide-to-select inside long-press alternate pill popup
                    val altKey = activeAltKey
                    if (altKey != null && pointerId == longPressPointerId && altKey.longPressOptions.isNotEmpty()) {
                        val popupLeft = computePopupLeft(altKey)
                        val rawIdx = ((x - popupLeft - popupPadPx) / (popupItemWidthPx + popupItemGapPx)).toInt()
                        val clamped = rawIdx.coerceIn(0, altKey.longPressOptions.lastIndex)
                        if (clamped != highlightedAltIndex) {
                            highlightedAltIndex = clamped
                            triggerHaptic(HapticFeedbackConstants.CLOCK_TICK)
                            visualChanged = true
                        }
                        continue
                    }

                    // Spacebar horizontal drag cursor control (16dp step = 1 cursor move)
                    if (pointerId == spacePointerId) {
                        val dx = x - spaceLastStepX
                        if (kotlin.math.abs(dx) >= spaceStepPx) {
                            val steps = (dx / spaceStepPx).toInt().coerceIn(-4, 4)
                            if (steps != 0) {
                                spaceCursorMoved = true
                                spaceLastStepX += steps * spaceStepPx
                                onCursorMove?.invoke(steps)
                                triggerHaptic(HapticFeedbackConstants.CLOCK_TICK)
                            }
                        }
                        continue
                    }

                    val previous = activePointers.get(pointerId) ?: continue
                    if (previous.type == KeyType.BACKSPACE) continue
                    val hit = findKeyAt(x, y)
                    if (hit != null && hit.id != previous.id) {
                        if (pointerId == longPressPointerId) cancelLongPress()
                        activePointers.put(pointerId, hit)
                        visualChanged = true
                    }
                }
                if (visualChanged) invalidate()
                return true
            }

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_POINTER_UP -> {
                val actionIndex = event.actionIndex
                val pointerId = event.getPointerId(actionIndex)
                val key = activePointers.get(pointerId)
                activePointers.remove(pointerId)

                if (pointerId == backspacePointerId) {
                    stopBackspaceRepeat()
                }
                if (pointerId == longPressPointerId) {
                    val altKey = activeAltKey
                    if (altKey != null && altKey.longPressOptions.isNotEmpty()) {
                        val chosen = altKey.longPressOptions.getOrNull(highlightedAltIndex)
                        cancelLongPress()
                        if (!chosen.isNullOrEmpty()) {
                            onAltCommit?.invoke(chosen)
                        }
                        invalidate()
                        return true
                    }
                    cancelLongPress()
                }
                if (pointerId == spacePointerId) {
                    val moved = spaceCursorMoved
                    spacePointerId = MotionEvent.INVALID_POINTER_ID
                    spaceCursorMoved = false
                    if (moved) {
                        invalidate()
                        return true
                    }
                }

                if (key != null && key.type != KeyType.BACKSPACE) {
                    dispatchKeyCommit(key)
                }
                invalidate()
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                stopBackspaceRepeat()
                cancelLongPress()
                spacePointerId = MotionEvent.INVALID_POINTER_ID
                spaceCursorMoved = false
                activePointers.clear()
                invalidate()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun onDetachedFromWindow() {
        stopBackspaceRepeat()
        cancelLongPress()
        activePointers.clear()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val charMetrics = keyTextPaint.fontMetrics
        val charBaseline = -(charMetrics.ascent + charMetrics.descent) * 0.5f
        val enterMetrics = keyEnterTextPaint.fontMetrics
        val enterBaseline = -(enterMetrics.ascent + enterMetrics.descent) * 0.5f

        var previewKey: TouchKey? = null

        for (i in 0 until keys.size) {
            val key = keys[i]
            val isPressed = isKeyPressed(key.id)
            val isUtility = key.type == KeyType.SHIFT ||
                key.type == KeyType.BACKSPACE ||
                key.type == KeyType.MODE_SWITCH ||
                key.label == "," ||
                key.label == "."
            val isEnter = key.type == KeyType.ENTER

            // Subtle bottom bevel elevation (0 1px 2px rgba(0,0,0,0.08))
            if (!isPressed) {
                tempRect.set(key.bounds.left, key.bounds.top + bevelHeightPx, key.bounds.right, key.bounds.bottom + bevelHeightPx)
                canvas.drawRoundRect(tempRect, keyRadiusPx, keyRadiusPx, keyBevelPaint)
            }

            val faceTopOffset = if (isPressed) bevelHeightPx * 0.7f else 0f
            tempRect.set(key.bounds.left, key.bounds.top + faceTopOffset, key.bounds.right, key.bounds.bottom + faceTopOffset)

            val fill = when {
                isPressed && !isEnter -> keyPressedPaint
                isEnter -> keyEnterPaint
                isUtility -> keyUtilityPaint
                else -> keyWhitePaint
            }
            canvas.drawRoundRect(tempRect, keyRadiusPx, keyRadiusPx, fill)
            if (!isEnter) {
                canvas.drawRoundRect(tempRect, keyRadiusPx, keyRadiusPx, keyBorderPaint)
            }

            // Small muted hint dot on keys that have long-press alternates
            if (key.type == KeyType.CHARACTER && key.longPressOptions.isNotEmpty()) {
                canvas.drawCircle(
                    tempRect.right - 5f * density,
                    tempRect.top + 5f * density,
                    1.8f * density,
                    hintDotPaint
                )
            }

            val displayText = KeyboardLayout.formatKeyDisplayLabel(key.label)
            if (isEnter) {
                canvas.drawText(displayText, tempRect.centerX(), tempRect.centerY() + enterBaseline, keyEnterTextPaint)
            } else {
                canvas.drawText(displayText, tempRect.centerX(), tempRect.centerY() + charBaseline, keyTextPaint)
            }

            if (isPressed && key.type == KeyType.CHARACTER && activeAltKey == null) {
                previewKey = key
            }
        }

        // Draw floating teardrop/pill key-press preview bubble above pressed key
        previewKey?.let { drawTeardropPreview(canvas, it, charBaseline) }

        // Draw floating slide-to-select alternate pill menu
        activeAltKey?.let { drawAlternatesPopup(canvas, it) }
    }

    private fun drawTeardropPreview(canvas: Canvas, key: TouchKey, charBaseline: Float) {
        val bubbleW = (key.bounds.width() * 1.38f).coerceAtLeast(44f * density)
        val bubbleH = 56f * density
        val left = (key.bounds.centerX() - bubbleW * 0.5f).coerceIn(2f * density, (width - bubbleW - 2f * density).coerceAtLeast(2f * density))
        val bottom = key.bounds.top - 4f * density
        val top = (bottom - bubbleH).coerceAtLeast(2f * density)
        val neckH = bubbleH * 0.22f
        val bodyBottom = bottom - neckH
        val r = (bubbleW * 0.36f).coerceAtMost((bodyBottom - top) * 0.45f)
        val cx = key.bounds.centerX().coerceIn(left + r * 0.5f, left + bubbleW - r * 0.5f)
        val stemHalf = bubbleW * 0.20f

        teardropPath.reset()
        teardropPath.moveTo(left + r, top)
        teardropPath.lineTo(left + bubbleW - r, top)
        teardropPath.quadTo(left + bubbleW, top, left + bubbleW, top + r)
        teardropPath.lineTo(left + bubbleW, bodyBottom - r * 0.6f)
        teardropPath.quadTo(left + bubbleW, bodyBottom, cx + stemHalf, bodyBottom + neckH * 0.3f)
        teardropPath.quadTo(cx + stemHalf * 0.6f, bottom, cx, bottom)
        teardropPath.quadTo(cx - stemHalf * 0.6f, bottom, cx - stemHalf, bodyBottom + neckH * 0.3f)
        teardropPath.quadTo(left, bodyBottom, left, bodyBottom - r * 0.6f)
        teardropPath.lineTo(left, top + r)
        teardropPath.quadTo(left, top, left + r, top)
        teardropPath.close()

        canvas.drawPath(teardropPath, popupBgPaint)
        canvas.drawText(
            KeyboardLayout.formatKeyDisplayLabel(key.label),
            left + bubbleW * 0.5f,
            (top + bodyBottom) * 0.5f + charBaseline,
            popupTextPaint
        )
    }

    private fun computePopupLeft(key: TouchKey): Float {
        val count = key.longPressOptions.size
        val totalW = count * popupItemWidthPx + (count - 1).coerceAtLeast(0) * popupItemGapPx + popupPadPx * 2f
        val desired = key.bounds.centerX() - totalW * 0.5f
        return desired.coerceIn(4f * density, (width - totalW - 4f * density).coerceAtLeast(4f * density))
    }

    private fun drawAlternatesPopup(canvas: Canvas, key: TouchKey) {
        val options = key.longPressOptions
        if (options.isEmpty()) return
        val totalW = options.size * popupItemWidthPx + (options.size - 1).coerceAtLeast(0) * popupItemGapPx + popupPadPx * 2f
        val left = computePopupLeft(key)
        val bottom = key.bounds.top - 8f * density
        val top = (bottom - popupHeightPx).coerceAtLeast(2f * density)

        tempRect.set(left, top, left + totalW, top + popupHeightPx)
        canvas.drawRoundRect(tempRect, 14f * density, 14f * density, popupBgPaint)

        val metrics = popupTextPaint.fontMetrics
        val baseline = -(metrics.ascent + metrics.descent) * 0.5f
        var x = left + popupPadPx
        for (i in options.indices) {
            val isHighlighted = i == highlightedAltIndex
            tempRect.set(x, top + popupPadPx, x + popupItemWidthPx, top + popupHeightPx - popupPadPx)
            canvas.drawRoundRect(
                tempRect,
                10f * density,
                10f * density,
                if (isHighlighted) popupHighlightPaint else popupItemBgPaint
            )
            canvas.drawText(
                KeyboardLayout.formatKeyDisplayLabel(options[i]),
                tempRect.centerX(),
                tempRect.centerY() + baseline,
                if (isHighlighted) popupHighlightTextPaint else popupTextPaint
            )
            x += popupItemWidthPx + popupItemGapPx
        }
    }

    private fun findKeyAt(x: Float, y: Float): TouchKey? {
        for (i in 0 until keys.size) {
            val k = keys[i]
            if (k.bounds.contains(x, y)) return k
        }
        return null
    }

    private fun flushPendingCharacterKeys() {
        var i = activePointers.size() - 1
        while (i >= 0) {
            val pointerId = activePointers.keyAt(i)
            val key = activePointers.valueAt(i)
            if (key.type == KeyType.CHARACTER) {
                activePointers.remove(pointerId)
                dispatchKeyCommit(key)
            }
            i--
        }
    }

    private fun dispatchKeyCommit(key: TouchKey) {
        when (key.type) {
            KeyType.CHARACTER -> onKeyCommit?.invoke(key)
            else -> onActionKey?.invoke(key.type)
        }
    }

    private fun triggerHaptic(constant: Int) {
        if (!hapticEnabled) return
        performHapticFeedback(constant, HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING)
    }

    private fun scheduleLongPress(pointerId: Int, key: TouchKey) {
        cancelLongPress()
        longPressPointerId = pointerId
        pendingAltKey = key
        gestureHandler.postDelayed(longPressTrigger, LONG_PRESS_DELAY_MS)
    }

    override fun cancelLongPress() {
        super.cancelLongPress()
        gestureHandler.removeCallbacks(longPressTrigger)
        longPressPointerId = MotionEvent.INVALID_POINTER_ID
        pendingAltKey = null
        activeAltKey = null
        highlightedAltIndex = 0
    }

    private fun startBackspaceRepeat(pointerId: Int) {
        stopBackspaceRepeat()
        backspacePointerId = pointerId
        gestureHandler.postDelayed(backspaceRepeater, BACKSPACE_INITIAL_DELAY_MS)
    }

    private fun stopBackspaceRepeat() {
        backspacePointerId = MotionEvent.INVALID_POINTER_ID
        gestureHandler.removeCallbacks(backspaceRepeater)
    }

    private fun isKeyPressed(keyId: String): Boolean {
        for (i in 0 until activePointers.size()) {
            if (activePointers.valueAt(i).id == keyId) return true
        }
        return false
    }
}
