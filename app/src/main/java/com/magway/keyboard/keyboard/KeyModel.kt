package com.magway.keyboard.keyboard

enum class ActivePanel {
    KEYS,
    VOICE,
    EMOJI,
    GIF_STICKERS,
    TRANSLATE,
    CLIPBOARD,
    CURSOR_TOOLS,
    LANGUAGE_PICKER,
    MORE_TOOLS
}

enum class KeyType {
    CHARACTER,
    SHIFT,
    BACKSPACE,
    SPACE,
    ENTER,
    LANGUAGE_SWITCH,
    MODE_SWITCH,
    KANA_TOGGLE
}

data class KeyModel(
    val label: String,
    val output: String = label,
    val type: KeyType = KeyType.CHARACTER,
    val weight: Float = 1f,
    val longPressOptions: List<String> = emptyList(),
    val hintLabel: String? = longPressOptions.firstOrNull(),
    val targetMode: KeyboardMode? = null
)
