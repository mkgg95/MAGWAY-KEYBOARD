package com.magway.keyboard.engine

import android.view.inputmethod.InputConnection

/**
 * Provides safe, direct cursor movement and text editing operations via Android InputConnection.
 */
object CursorController {

    fun moveLeft(ic: InputConnection?) {
        ic ?: return
        val before = ic.getTextBeforeCursor(64, 0)?.toString().orEmpty()
        if (before.isEmpty()) return
        val currentCursor = getCursorPosition(ic)
        if (currentCursor != null && currentCursor > 0) {
            val step = stepBackwardSize(before)
            ic.setSelection((currentCursor - step).coerceAtLeast(0), (currentCursor - step).coerceAtLeast(0))
        } else {
            // Fallback using DPAD_LEFT key event when editor does not report ExtractedText
            ic.sendKeyEvent(
                android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_DPAD_LEFT)
            )
            ic.sendKeyEvent(
                android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, android.view.KeyEvent.KEYCODE_DPAD_LEFT)
            )
        }
    }

    fun moveRight(ic: InputConnection?) {
        ic ?: return
        val after = ic.getTextAfterCursor(64, 0)?.toString().orEmpty()
        if (after.isEmpty()) return
        val currentCursor = getCursorPosition(ic)
        if (currentCursor != null) {
            val step = stepForwardSize(after)
            ic.setSelection(currentCursor + step, currentCursor + step)
        } else {
            ic.sendKeyEvent(
                android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_DPAD_RIGHT)
            )
            ic.sendKeyEvent(
                android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, android.view.KeyEvent.KEYCODE_DPAD_RIGHT)
            )
        }
    }

    fun selectAll(ic: InputConnection?) {
        ic?.performContextMenuAction(android.R.id.selectAll)
    }

    fun copy(ic: InputConnection?) {
        ic?.performContextMenuAction(android.R.id.copy)
    }

    fun cut(ic: InputConnection?) {
        ic?.performContextMenuAction(android.R.id.cut)
    }

    fun paste(ic: InputConnection?) {
        ic?.performContextMenuAction(android.R.id.paste)
    }

    private fun getCursorPosition(ic: InputConnection): Int? {
        val extracted = ic.getExtractedText(android.view.inputmethod.ExtractedTextRequest(), 0)
        return extracted?.selectionEnd?.takeIf { it >= 0 }
    }

    private fun stepBackwardSize(before: String): Int {
        if (before.length >= 2 && Character.isLowSurrogate(before.last()) &&
            Character.isHighSurrogate(before[before.length - 2])
        ) {
            return 2
        }
        return 1
    }

    private fun stepForwardSize(after: String): Int {
        if (after.length >= 2 && Character.isHighSurrogate(after.first()) &&
            Character.isLowSurrogate(after[1])
        ) {
            return 2
        }
        return 1
    }
}
