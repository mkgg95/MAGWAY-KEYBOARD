package com.magway.keyboard.keyboard

enum class KeyboardMode {
    MYANMAR,
    ENGLISH,
    THAI,
    MALAY,
    INDONESIAN,
    CHINESE_PINYIN,
    JAPANESE,
    KOREAN,
    HINDI,
    ARABIC,
    MON,
    SHAN,
    FRENCH,
    SPANISH,
    GERMAN,
    PORTUGUESE,
    RUSSIAN,
    SYMBOLS_1,
    SYMBOLS_2,
    NUMBER_PAD
}

enum class KeyboardLanguage(
    val code: String,
    val nativeName: String,
    val scriptLabel: String,
    val mode: KeyboardMode,
    val enabledByDefault: Boolean,
    val flag: String,
    val isRtl: Boolean = false
) {
    MYANMAR("my", "မြန်မာ", "Myanmar Unicode (UTN #11)", KeyboardMode.MYANMAR, true, "🇲🇲"),
    ENGLISH("en", "English", "QWERTY", KeyboardMode.ENGLISH, true, "🇺🇸"),
    THAI("th", "ไทย", "Thai Kedmanee Unicode", KeyboardMode.THAI, false, "🇹🇭"),
    MALAY("ms", "Bahasa Melayu", "Malay QWERTY", KeyboardMode.MALAY, false, "🇲🇾"),
    INDONESIAN("id", "Bahasa Indonesia", "Indonesian QWERTY", KeyboardMode.INDONESIAN, false, "🇮🇩"),
    CHINESE_PINYIN("zh", "中文 (拼音)", "Chinese Pinyin (Offline Lexicon)", KeyboardMode.CHINESE_PINYIN, false, "🇨🇳"),
    JAPANESE("ja", "日本語", "Romaji → かな / カナ", KeyboardMode.JAPANESE, false, "🇯🇵"),
    KOREAN("ko", "한국어", "Korean Hangul (2-Set)", KeyboardMode.KOREAN, false, "🇰🇷"),
    HINDI("hi", "हिन्दी", "Devanagari Unicode", KeyboardMode.HINDI, false, "🇮🇳"),
    ARABIC("ar", "العربية", "Arabic RTL Unicode", KeyboardMode.ARABIC, false, "🇸🇦", isRtl = true),
    MON("mnw", "မွန် (Mon)", "Mon Unicode", KeyboardMode.MON, false, "🇲🇲"),
    SHAN("shn", "တႆး (Shan)", "Shan Unicode", KeyboardMode.SHAN, false, "🇲🇲"),
    FRENCH("fr", "Français", "French AZERTY + Accents", KeyboardMode.FRENCH, false, "🇫🇷"),
    SPANISH("es", "Español", "Spanish QWERTY + Ñ", KeyboardMode.SPANISH, false, "🇪🇸"),
    GERMAN("de", "Deutsch", "German QWERTZ + Umlauts", KeyboardMode.GERMAN, false, "🇩🇪"),
    PORTUGUESE("pt", "Português", "Portuguese QWERTY + Ç", KeyboardMode.PORTUGUESE, false, "🇵🇹"),
    RUSSIAN("ru", "Русский", "Russian ЙЦУКЕН Cyrillic", KeyboardMode.RUSSIAN, false, "🇷🇺");

    companion object {
        fun fromCode(code: String): KeyboardLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MYANMAR

        fun fromMode(mode: KeyboardMode): KeyboardLanguage? =
            entries.firstOrNull { it.mode == mode }

        val defaultEnabledCodes: List<String> =
            entries.filter { it.enabledByDefault }.map { it.code }
    }
}
