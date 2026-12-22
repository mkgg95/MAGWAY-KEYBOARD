package com.magway.keyboard.keyboard

object KeyboardLayout {

    fun rowsFor(
        mode: KeyboardMode,
        shifted: Boolean,
        useMyanmarDigits: Boolean = false,
        showLanguageSwitch: Boolean = true,
        japaneseKatakana: Boolean = false,
        activeLanguageLabel: String = "မြန်မာ",
        numberRowEnabled: Boolean = false
    ): List<List<KeyModel>> {
        val baseRows = when (mode) {
            KeyboardMode.MYANMAR -> if (shifted) myanmarShiftedRows(showLanguageSwitch) else myanmarUnshiftedRows(showLanguageSwitch)
            KeyboardMode.ENGLISH -> latinRows(shifted, "MAGWAY • EN", ",", ".", listOf(";", ":"), listOf("?", "!", "/"), showLanguageSwitch)
            KeyboardMode.MALAY -> latinRows(shifted, "Bahasa Melayu", ",", ".", listOf(";", ":"), listOf("?", "!", "/"), showLanguageSwitch)
            KeyboardMode.INDONESIAN -> latinRows(shifted, "Bahasa Indonesia", ",", ".", listOf(";", ":"), listOf("?", "!", "/"), showLanguageSwitch)
            KeyboardMode.CHINESE_PINYIN -> latinRows(false, "中文 (拼音)", "，", "。", listOf(",", "、"), listOf(".", "？", "！"), showLanguageSwitch)
            KeyboardMode.THAI -> if (shifted) thaiShiftedRows(showLanguageSwitch) else thaiUnshiftedRows(showLanguageSwitch)
            KeyboardMode.KOREAN -> koreanRows(shifted, showLanguageSwitch)
            KeyboardMode.JAPANESE -> japaneseRows(shifted, japaneseKatakana, showLanguageSwitch)
            KeyboardMode.HINDI -> if (shifted) hindiShiftedRows(showLanguageSwitch) else hindiUnshiftedRows(showLanguageSwitch)
            KeyboardMode.ARABIC -> if (shifted) arabicShiftedRows(showLanguageSwitch) else arabicUnshiftedRows(showLanguageSwitch)
            KeyboardMode.MON -> if (shifted) monShiftedRows(showLanguageSwitch) else monUnshiftedRows(showLanguageSwitch)
            KeyboardMode.SHAN -> if (shifted) shanShiftedRows(showLanguageSwitch) else shanUnshiftedRows(showLanguageSwitch)
            KeyboardMode.FRENCH -> frenchAzertyRows(shifted, showLanguageSwitch)
            KeyboardMode.SPANISH -> spanishQwertyRows(shifted, showLanguageSwitch)
            KeyboardMode.GERMAN -> germanQwertzRows(shifted, showLanguageSwitch)
            KeyboardMode.PORTUGUESE -> portugueseQwertyRows(shifted, showLanguageSwitch)
            KeyboardMode.RUSSIAN -> russianJcukenRows(shifted, showLanguageSwitch)
            KeyboardMode.SYMBOLS_1 -> symbolsPage1Rows(useMyanmarDigits, showLanguageSwitch, activeLanguageLabel)
            KeyboardMode.SYMBOLS_2 -> symbolsPage2Rows(showLanguageSwitch, activeLanguageLabel)
            KeyboardMode.NUMBER_PAD -> numberPadRows(useMyanmarDigits, activeLanguageLabel)
        }
        val isLetterMode = mode != KeyboardMode.SYMBOLS_1 &&
            mode != KeyboardMode.SYMBOLS_2 &&
            mode != KeyboardMode.NUMBER_PAD
        if (!numberRowEnabled || !isLetterMode) return baseRows

        val digits = if ((mode == KeyboardMode.MYANMAR || mode == KeyboardMode.MON || mode == KeyboardMode.SHAN) && useMyanmarDigits) {
            listOf("၁", "၂", "၃", "၄", "၅", "၆", "၇", "၈", "၉", "၀")
        } else {
            listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
        }
        val numberRow = digits.map { d -> KeyModel(d, output = d) }
        return listOf(numberRow) + baseRows
    }

    /**
     * Formats standalone Myanmar combining marks with a visual dotted circle (◌, U+25CC)
     * matching Gboard keycaps. Never alters `key.output`, so typed text stays pure Unicode.
     */
    fun formatKeyDisplayLabel(rawLabel: String): String = when (rawLabel) {
        "ေ" -> "\u1031\u25CC"
        "ော" -> "\u1031\u25CC\u102C"
        "ုံ" -> "\u25CC\u102F\u1036"
        "ျ", "ိ", "်", "ါ", "့", "ြ", "ု", "ူ", "း", "ာ",
        "ှ", "ီ", "္", "ွ", "ံ", "ဲ" -> "\u25CC$rawLabel"
        else -> rawLabel
    }

    private fun myanmarUnshiftedRows(showLangSwitch: Boolean): List<List<KeyModel>> {
        val row1 = listOf(
            KeyModel("ဈ", output = "ဈ", hintLabel = "1", longPressOptions = listOf("၁", "1", "ၐ")),
            KeyModel("ဝ", output = "ဝ", hintLabel = "2", longPressOptions = listOf("၂", "2")),
            KeyModel("ဋ", output = "ဋ", hintLabel = "3", longPressOptions = listOf("၃", "3", "ဋ္ဌ")),
            KeyModel("ုံ", output = "ုံ", hintLabel = "4", longPressOptions = listOf("၄", "4", "ံ့")),
            KeyModel("ော", output = "ော", hintLabel = "5", longPressOptions = listOf("၅", "5", "ော်", "ေါ")),
            KeyModel("ဪ", output = "ဪ", hintLabel = "6", longPressOptions = listOf("၆", "6", "ဩ")),
            KeyModel("ရ", output = "ရ", hintLabel = "7", longPressOptions = listOf("၇", "7", "ၒ", "ၓ")),
            KeyModel("ဂ", output = "ဂ", hintLabel = "8", longPressOptions = listOf("၈", "8", "ဃ")),
            KeyModel("ဟ", output = "ဟ", hintLabel = "9", longPressOptions = listOf("၉", "9", "ှ")),
            KeyModel("၏", output = "၏", hintLabel = "0", longPressOptions = listOf("၀", "0"))
        )

        val row2 = listOf(
            KeyModel("ဆ", longPressOptions = listOf("ဈ", "ၐ")),
            KeyModel("တ", longPressOptions = listOf("ဋ", "ဒ")),
            KeyModel("န", longPressOptions = listOf("ဏ", "ဉ")),
            KeyModel("မ", longPressOptions = listOf("ံ")),
            KeyModel("အ", longPressOptions = listOf("ဣ", "ဤ", "ဥ", "ဦ", "ဧ", "ဩ", "ဪ")),
            KeyModel("ပ", longPressOptions = listOf("ဗ", "ဖ")),
            KeyModel("က", longPressOptions = listOf("ခ", "ဂ")),
            KeyModel("င", longPressOptions = listOf("င်္")),
            KeyModel("သ", longPressOptions = listOf("ဿ", "ၑ")),
            KeyModel("စ", longPressOptions = listOf("ဇ", "ဈ"))
        )

        val row3 = listOf(
            KeyModel("ေ", longPressOptions = listOf("ဲ", "ဧ")),
            KeyModel("ျ", longPressOptions = listOf("ျွ", "ျှ")),
            KeyModel("ိ", longPressOptions = listOf("ီ", "ို", "ဣ")),
            KeyModel("်", longPressOptions = listOf("္", "့်", "င်္")),
            KeyModel("ါ", longPressOptions = listOf("ာ", "ါ်")),
            KeyModel("့", longPressOptions = listOf("ံ", "ံ့")),
            KeyModel("ြ", longPressOptions = listOf("ြွ", "ြှ")),
            KeyModel("ု", longPressOptions = listOf("ူ", "ဥ")),
            KeyModel("ူ", longPressOptions = listOf("ု", "ဦ")),
            KeyModel("း", longPressOptions = listOf("။", "၊"))
        )

        val row4 = listOf(
            KeyModel("Shift", output = "", type = KeyType.SHIFT, weight = 1.45f),
            KeyModel("ဖ", longPressOptions = listOf("ဗ")),
            KeyModel("ထ", longPressOptions = listOf("ဌ", "ဓ", "ဎ")),
            KeyModel("ခ", longPressOptions = listOf("ဃ")),
            KeyModel("လ", longPressOptions = listOf("ဠ", "ၔ", "ၕ")),
            KeyModel("ဘ", longPressOptions = listOf("ဗ")),
            KeyModel("ည", longPressOptions = listOf("ဉ")),
            KeyModel("ာ", longPressOptions = listOf("ါ", "ော်", "ဩ")),
            KeyModel("ယ", longPressOptions = listOf("ျ")),
            KeyModel("Del", output = "", type = KeyType.BACKSPACE, weight = 1.45f)
        )

        val row5 = buildBottomRow(
            modeSwitchLabel = "?၁၂၃",
            targetMode = KeyboardMode.SYMBOLS_1,
            spaceLabel = "မြန်မာ",
            commaChar = "၊",
            commaAlts = listOf(",", "၍", "၌"),
            periodChar = "။",
            periodAlts = listOf(".", "?", "!", "၏"),
            showLangSwitch = showLangSwitch
        )
        return listOf(row1, row2, row3, row4, row5)
    }

    private fun myanmarShiftedRows(showLangSwitch: Boolean): List<List<KeyModel>> {
        val row1 = listOf(
            KeyModel("၁", output = "၁", hintLabel = "1", longPressOptions = listOf("1")),
            KeyModel("၂", output = "၂", hintLabel = "2", longPressOptions = listOf("2")),
            KeyModel("၃", output = "၃", hintLabel = "3", longPressOptions = listOf("3")),
            KeyModel("၄", output = "၄", hintLabel = "4", longPressOptions = listOf("4")),
            KeyModel("၅", output = "၅", hintLabel = "5", longPressOptions = listOf("5")),
            KeyModel("၆", output = "၆", hintLabel = "6", longPressOptions = listOf("6")),
            KeyModel("၇", output = "၇", hintLabel = "7", longPressOptions = listOf("7")),
            KeyModel("၈", output = "၈", hintLabel = "8", longPressOptions = listOf("8")),
            KeyModel("၉", output = "၉", hintLabel = "9", longPressOptions = listOf("9")),
            KeyModel("၀", output = "၀", hintLabel = "0", longPressOptions = listOf("0"))
        )
        val row2 = listOf(
            KeyModel("ဍ", longPressOptions = listOf("ဎ")),
            KeyModel("ဏ္ဍ", output = "ဏ္ဍ", longPressOptions = listOf("ဏ")),
            KeyModel("ဣ", longPressOptions = listOf("ဤ")),
            KeyModel("၎င်း", output = "၎င်း", longPressOptions = listOf("၎")),
            KeyModel("ဤ", longPressOptions = listOf("ဣ")),
            KeyModel("၌", longPressOptions = listOf("၎")),
            KeyModel("ဥ", longPressOptions = listOf("ဦ")),
            KeyModel("၍", longPressOptions = listOf("၏")),
            KeyModel("ဿ", longPressOptions = listOf("သ", "ၑ")),
            KeyModel("ဏ", longPressOptions = listOf("န"))
        )
        val row3 = listOf(
            KeyModel("ဗ", longPressOptions = listOf("ဘ")),
            KeyModel("ှ", longPressOptions = listOf("ျှ", "ြှ", "ွှ")),
            KeyModel("ီ", longPressOptions = listOf("ိ")),
            KeyModel("္", longPressOptions = listOf("င်္")),
            KeyModel("ွ", longPressOptions = listOf("ွှ")),
            KeyModel("ံ", longPressOptions = listOf("ံ့")),
            KeyModel("ဲ", longPressOptions = listOf("ေ")),
            KeyModel("ဒ", longPressOptions = listOf("ဓ")),
            KeyModel("ဓ", longPressOptions = listOf("ဒ")),
            KeyModel("ဋ္ဌ", output = "ဋ္ဌ", longPressOptions = listOf("ဋ", "ဌ", "ဂ", "ဩ"))
        )
        val row4 = listOf(
            KeyModel("Shift", output = "", type = KeyType.SHIFT, weight = 1.55f),
            KeyModel("ဇ", longPressOptions = listOf("ဈ")),
            KeyModel("ဌ", longPressOptions = listOf("ဋ")),
            KeyModel("ဃ", longPressOptions = listOf("ဂ")),
            KeyModel("ဠ", longPressOptions = listOf("လ")),
            KeyModel("ဉ", longPressOptions = listOf("ည")),
            KeyModel("ဦ", longPressOptions = listOf("ဥ")),
            KeyModel("ဧ", longPressOptions = listOf("ဩ", "ဪ")),
            KeyModel("Del", output = "", type = KeyType.BACKSPACE, weight = 1.55f)
        )
        val row5 = buildBottomRow(
            modeSwitchLabel = "?၁၂၃",
            targetMode = KeyboardMode.SYMBOLS_1,
            spaceLabel = "မြန်မာ",
            commaChar = "၊",
            commaAlts = listOf(",", "၎", "၌"),
            periodChar = "။",
            periodAlts = listOf(".", "?", "!", "၏"),
            showLangSwitch = showLangSwitch
        )
        return listOf(row1, row2, row3, row4, row5)
    }

    private fun monUnshiftedRows(showLangSwitch: Boolean): List<List<KeyModel>> {
        val base = myanmarUnshiftedRows(showLangSwitch)
        val row1 = base[1] + KeyModel("ၚ", longPressOptions = listOf("ဟ"))
        val row2 = base[2]
        val row3 = listOf(
            KeyModel("Shift", output = "", type = KeyType.SHIFT, weight = 1.3f),
            KeyModel("ၜ"), KeyModel("ၝ"), KeyModel("ၞ"), KeyModel("ၟ"),
            KeyModel("ၠ"), KeyModel("လ"), KeyModel("ဝ"), KeyModel("ရ"),
            KeyModel("Del", output = "", type = KeyType.BACKSPACE, weight = 1.4f)
        )
        val row4 = buildBottomRow("?၁၂၃", KeyboardMode.SYMBOLS_1, "မွန် (Mon Unicode)", "၊", listOf(","), "။", listOf("."), showLangSwitch)
        return listOf(row1, row2, row3, row4)
    }

    private fun monShiftedRows(showLangSwitch: Boolean): List<List<KeyModel>> {
        val base = myanmarShiftedRows(showLangSwitch)
        val row4 = buildBottomRow("?၁၂၃", KeyboardMode.SYMBOLS_1, "မွန် (Mon Unicode)", "၊", listOf(","), "။", listOf("."), showLangSwitch)
        return listOf(base[1], base[2], base[3], row4)
    }

    private fun shanUnshiftedRows(showLangSwitch: Boolean): List<List<KeyModel>> {
        val row1 = listOf(
            KeyModel("ၵ"), KeyModel("ၶ"), KeyModel("င"), KeyModel("ၸ"), KeyModel("သ"),
            KeyModel("ၺ"), KeyModel("တ"), KeyModel("ထ"), KeyModel("ၼ"), KeyModel("ပ")
        )
        val row2 = listOf(
            KeyModel("ၽ"), KeyModel("ၾ"), KeyModel("မ"), KeyModel("ယ"), KeyModel("ရ"),
            KeyModel("လ"), KeyModel("ဝ"), KeyModel("ႁ"), KeyModel("ဢ"), KeyModel("ႂ")
        )
        val row3 = listOf(
            KeyModel("Shift", output = "", type = KeyType.SHIFT, weight = 1.35f),
            KeyModel("ႃ"), KeyModel("ိ"), KeyModel("ီ"), KeyModel("ု"),
            KeyModel("ူ"), KeyModel("ေ"), KeyModel("ႄ"), KeyModel("ႆ"),
            KeyModel("Del", output = "", type = KeyType.BACKSPACE, weight = 1.45f)
        )
        val row4 = buildBottomRow("?၁၂၃", KeyboardMode.SYMBOLS_1, "တႆး (Shan Unicode)", "၊", listOf(","), "။", listOf("."), showLangSwitch)
        return listOf(row1, row2, row3, row4)
    }

    private fun shanShiftedRows(showLangSwitch: Boolean): List<List<KeyModel>> {
        val row1 = listOf(
            KeyModel("ၷ"), KeyModel("ၹ"), KeyModel("ၻ"), KeyModel("ၿ"), KeyModel("ႀ"),
            KeyModel("ႎ"), KeyModel("ျ"), KeyModel("ြ"), KeyModel("်"), KeyModel("ံ")
        )
        val row2 = listOf(
            KeyModel("ႅ"), KeyModel("ွ"), KeyModel("ႈ"), KeyModel("ႆ"),
            KeyModel("ႉ"), KeyModel("ႊ"), KeyModel("ႇ"), KeyModel("း"),
            KeyModel("႐"), KeyModel("႑")
        )
        val row3 = listOf(
            KeyModel("Shift", output = "", type = KeyType.SHIFT, weight = 1.35f),
            KeyModel("႒"), KeyModel("႓"), KeyModel("႔"), KeyModel("႕"),
            KeyModel("႖"), KeyModel("႗"), KeyModel("႘"), KeyModel("႙"),
            KeyModel("Del", output = "", type = KeyType.BACKSPACE, weight = 1.45f)
        )
        val row4 = buildBottomRow("?၁၂၃", KeyboardMode.SYMBOLS_1, "တႆး (Shan Unicode)", "၊", listOf(","), "။", listOf("."), showLangSwitch)
        return listOf(row1, row2, row3, row4)
    }

    private fun latinRows(
        shifted: Boolean,
        spaceLabel: String,
        comma: String,
        period: String,
        commaAlts: List<String>,
        periodAlts: List<String>,
        showLangSwitch: Boolean
    ): List<List<KeyModel>> {
        fun ch(lower: String, alts: List<String> = emptyList(), hint: String? = null): KeyModel {
            val l = if (shifted) lower.uppercase() else lower
            val formattedAlts = if (shifted) alts.map { it.uppercase() } else alts
            return KeyModel(l, output = l, hintLabel = hint, longPressOptions = formattedAlts)
        }
        val row1 = listOf(
            ch("q", listOf("1"), hint = "1"), ch("w", listOf("2"), hint = "2"), ch("e", listOf("3", "é"), hint = "3"),
            ch("r", listOf("4"), hint = "4"), ch("t", listOf("5"), hint = "5"), ch("y", listOf("6"), hint = "6"),
            ch("u", listOf("7"), hint = "7"), ch("i", listOf("8"), hint = "8"), ch("o", listOf("9"), hint = "9"), ch("p", listOf("0"), hint = "0")
        )
        val row2 = listOf(
            ch("a", listOf("@")), ch("s", listOf("#")), ch("d", listOf("$")),
            ch("f", listOf("_")), ch("g", listOf("&")), ch("h", listOf("-")),
            ch("j", listOf("+")), ch("k", listOf("(")), ch("l", listOf(")"))
        )
        val row3 = listOf(
            KeyModel("Shift", output = "", type = KeyType.SHIFT, weight = 1.45f),
            ch("z", listOf("*")), ch("x", listOf("\"")), ch("c", listOf("'")),
            ch("v", listOf(":")), ch("b", listOf(";")), ch("n", listOf("!")), ch("m", listOf("?")),
            KeyModel("Del", output = "", type = KeyType.BACKSPACE, weight = 1.45f)
        )
        val row4 = buildBottomRow("?123", KeyboardMode.SYMBOLS_1, spaceLabel, comma, commaAlts, period, periodAlts, showLangSwitch)
        return listOf(row1, row2, row3, row4)
    }

    private fun frenchAzertyRows(shifted: Boolean, showLangSwitch: Boolean): List<List<KeyModel>> {
        fun ch(lower: String, alts: List<String> = emptyList()): KeyModel {
            val l = if (shifted) lower.uppercase() else lower
            val mappedAlts = if (shifted) alts.map { it.uppercase() } else alts
            return KeyModel(l, output = l, longPressOptions = mappedAlts)
        }
        val row1 = listOf(
            ch("a", listOf("à", "â", "æ", "1")),
            ch("z", listOf("2")),
            ch("e", listOf("é", "è", "ê", "ë", "3")),
            ch("r", listOf("4")),
            ch("t", listOf("5")),
            ch("y", listOf("ÿ", "6")),
            ch("u", listOf("ù", "û", "ü", "7")),
            ch("i", listOf("î", "ï", "8")),
            ch("o", listOf("ô", "œ", "9")),
            ch("p", listOf("0"))
        )
        val row2 = listOf(
            ch("q"), ch("s"), ch("d"), ch("f"), ch("g"),
            ch("h"), ch("j"), ch("k"), ch("l"), ch("m")
        )
        val row3 = listOf(
            KeyModel("Shift", output = "", type = KeyType.SHIFT, weight = 1.4f),
            ch("w"), ch("x"), ch("c", listOf("ç")), ch("v"), ch("b"), ch("n"),
            KeyModel(if (shifted) "É" else "'", output = if (shifted) "É" else "'", longPressOptions = listOf("é", "è", "\"")),
            KeyModel("Del", output = "", type = KeyType.BACKSPACE, weight = 1.4f)
        )
        val row4 = buildBottomRow("?123", KeyboardMode.SYMBOLS_1, "Français (AZERTY)", ",", listOf(";", ":"), ".", listOf("!", "?", "«", "»"), showLangSwitch)
        return listOf(row1, row2, row3, row4)
    }

    private fun spanishQwertyRows(shifted: Boolean, showLangSwitch: Boolean): List<List<KeyModel>> {
        fun ch(lower: String, alts: List<String> = emptyList()): KeyModel {
            val l = if (shifted) lower.uppercase() else lower
            val mappedAlts = if (shifted) alts.map { it.uppercase() } else alts
            return KeyModel(l, output = l, longPressOptions = mappedAlts)
        }
        val row1 = listOf(
            ch("q", listOf("1")), ch("w", listOf("2")), ch("e", listOf("é", "3")),
            ch("r", listOf("4")), ch("t", listOf("5")), ch("y", listOf("6")),
            ch("u", listOf("ú", "ü", "7")), ch("i", listOf("í", "8")),
            ch("o", listOf("ó", "9")), ch("p", listOf("0"))
        )
        val row2 = listOf(
            ch("a", listOf("á")), ch("s"), ch("d"), ch("f"), ch("g"),
            ch("h"), ch("j"), ch("k"), ch("l"), ch("ñ")
        )
        val row3 = listOf(
            KeyModel("Shift", output = "", type = KeyType.SHIFT, weight = 1.45f),
            ch("z"), ch("x"), ch("c"), ch("v"), ch("b"), ch("n", listOf("ñ")), ch("m"),
            KeyModel("Del", output = "", type = KeyType.BACKSPACE, weight = 1.45f)
        )
        val row4 = buildBottomRow("?123", KeyboardMode.SYMBOLS_1, "Español", ",", listOf("¿", "¡"), ".", listOf("?", "!", ";"), showLangSwitch)
        return listOf(row1, row2, row3, row4)
    }

    private fun germanQwertzRows(shifted: Boolean, showLangSwitch: Boolean): List<List<KeyModel>> {
        fun ch(lower: String, alts: List<String> = emptyList()): KeyModel {
            val l = if (shifted) lower.uppercase() else lower
            val mappedAlts = if (shifted) alts.map { it.uppercase() } else alts
            return KeyModel(l, output = l, longPressOptions = mappedAlts)
        }
        val row1 = listOf(
            ch("q", listOf("1")), ch("w", listOf("2")), ch("e", listOf("3", "€")),
            ch("r", listOf("4")), ch("t", listOf("5")), ch("z", listOf("6")),
            ch("u", listOf("ü", "7")), ch("i", listOf("8")), ch("o", listOf("ö", "9")),
            ch("p", listOf("0")), ch("ü")
        )
        val row2 = listOf(
            ch("a", listOf("ä")), ch("s", listOf("ß")), ch("d"), ch("f"), ch("g"),
            ch("h"), ch("j"), ch("k"), ch("l"), ch("ö"), ch("ä")
        )
        val row3 = listOf(
            KeyModel("Shift", output = "", type = KeyType.SHIFT, weight = 1.35f),
            ch("y"), ch("x"), ch("c"), ch("v"), ch("b"), ch("n"), ch("m"),
            KeyModel("ß", output = if (shifted) "ẞ" else "ß"),
            KeyModel("Del", output = "", type = KeyType.BACKSPACE, weight = 1.45f)
        )
        val row4 = buildBottomRow("?123", KeyboardMode.SYMBOLS_1, "Deutsch (QWERTZ)", ",", listOf("„", "“"), ".", listOf("!", "?", "-"), showLangSwitch)
        return listOf(row1, row2, row3, row4)
    }

    private fun portugueseQwertyRows(shifted: Boolean, showLangSwitch: Boolean): List<List<KeyModel>> {
        fun ch(lower: String, alts: List<String> = emptyList()): KeyModel {
            val l = if (shifted) lower.uppercase() else lower
            val mappedAlts = if (shifted) alts.map { it.uppercase() } else alts
            return KeyModel(l, output = l, longPressOptions = mappedAlts)
        }
        val row1 = listOf(
            ch("q", listOf("1")), ch("w", listOf("2")), ch("e", listOf("é", "ê", "3")),
            ch("r", listOf("4")), ch("t", listOf("5")), ch("y", listOf("6")),
            ch("u", listOf("ú", "7")), ch("i", listOf("í", "8")),
            ch("o", listOf("ó", "ô", "õ", "9")), ch("p", listOf("0"))
        )
        val row2 = listOf(
            ch("a", listOf("á", "à", "â", "ã")), ch("s"), ch("d"), ch("f"), ch("g"),
            ch("h"), ch("j"), ch("k"), ch("l"), ch("ç")
        )
        val row3 = listOf(
            KeyModel("Shift", output = "", type = KeyType.SHIFT, weight = 1.45f),
            ch("z"), ch("x"), ch("c", listOf("ç")), ch("v"), ch("b"), ch("n"), ch("m"),
            KeyModel("Del", output = "", type = KeyType.BACKSPACE, weight = 1.45f)
        )
        val row4 = buildBottomRow("?123", KeyboardMode.SYMBOLS_1, "Português", ",", listOf(";", ":"), ".", listOf("!", "?", "/"), showLangSwitch)
        return listOf(row1, row2, row3, row4)
    }

    private fun russianJcukenRows(shifted: Boolean, showLangSwitch: Boolean): List<List<KeyModel>> {
        fun ch(lower: String, alts: List<String> = emptyList()): KeyModel {
            val l = if (shifted) lower.uppercase() else lower
            val mappedAlts = if (shifted) alts.map { it.uppercase() } else alts
            return KeyModel(l, output = l, longPressOptions = mappedAlts)
        }
        val row1 = listOf(
            ch("й"), ch("ц"), ch("у"), ch("к"), ch("е", listOf("ё")),
            ch("н"), ch("г"), ch("ш"), ch("щ"), ch("з"), ch("х")
        )
        val row2 = listOf(
            ch("ф"), ch("ы"), ch("в"), ch("а"), ch("п"),
            ch("р"), ch("о"), ch("л"), ch("д"), ch("ж"), ch("э")
        )
        val row3 = listOf(
            KeyModel("Shift", output = "", type = KeyType.SHIFT, weight = 1.3f),
            ch("я"), ch("ч"), ch("с"), ch("м"), ch("и"),
            ch("т"), ch("ь", listOf("ъ")), ch("б"), ch("ю"),
            KeyModel("Del", output = "", type = KeyType.BACKSPACE, weight = 1.35f)
        )
        val row4 = buildBottomRow("?123", KeyboardMode.SYMBOLS_1, "Русский", ",", listOf(";", ":"), ".", listOf("!", "?", "—"), showLangSwitch)
        return listOf(row1, row2, row3, row4)
    }

    private fun thaiUnshiftedRows(showLangSwitch: Boolean): List<List<KeyModel>> {
        val row1 = listOf(
            KeyModel("ๆ", longPressOptions = listOf("๑")),
            KeyModel("ไ", longPressOptions = listOf("๒")),
            KeyModel("ำ", longPressOptions = listOf("๓")),
            KeyModel("พ", longPressOptions = listOf("ภ")),
            KeyModel("ะ", longPressOptions = listOf("๔")),
            KeyModel("ั", longPressOptions = listOf("ึ")),
            KeyModel("ี", longPressOptions = listOf("ื")),
            KeyModel("ร", longPressOptions = listOf("ณ")),
            KeyModel("น", longPressOptions = listOf("ฯ")),
            KeyModel("ย", longPressOptions = listOf("ญ")),
            KeyModel("บ", longPressOptions = listOf("ฐ"))
        )
        val row2 = listOf(
            KeyModel("ฟ", longPressOptions = listOf("ฤ")),
            KeyModel("ห", longPressOptions = listOf("ฆ")),
            KeyModel("ก", longPressOptions = listOf("ฏ")),
            KeyModel("ด", longPressOptions = listOf("โ")),
            KeyModel("เ", longPressOptions = listOf("ฌ")),
            KeyModel("้", longPressOptions = listOf("็")),
            KeyModel("่", longPressOptions = listOf("๋")),
            KeyModel("า", longPressOptions = listOf("ษ")),
            KeyModel("ส", longPressOptions = listOf("ศ")),
            KeyModel("ว", longPressOptions = listOf("ซ")),
            KeyModel("ง", longPressOptions = listOf("ล"))
        )
        val row3 = listOf(
            KeyModel("Shift", output = "", type = KeyType.SHIFT, weight = 1.3f),
            KeyModel("ผ", longPressOptions = listOf("ฝ")),
            KeyModel("ป", longPressOptions = listOf("ฉ")),
            KeyModel("แ", longPressOptions = listOf("ฮ")),
            KeyModel("อ", longPressOptions = listOf("ฮ")),
            KeyModel("ิ", longPressOptions = listOf("์")),
            KeyModel("ท", longPressOptions = listOf("ฒ")),
            KeyModel("ม", longPressOptions = listOf("ฒ")),
            KeyModel("ใ", longPressOptions = listOf("ฬ")),
            KeyModel("Del", output = "", type = KeyType.BACKSPACE, weight = 1.35f)
        )
        val row4 = buildBottomRow("?123", KeyboardMode.SYMBOLS_1, "ไทย (Thai)", "ุ", listOf("ู", ","), "จ", listOf("ช", "ข", "."), showLangSwitch)
        return listOf(row1, row2, row3, row4)
    }

    private fun thaiShiftedRows(showLangSwitch: Boolean): List<List<KeyModel>> {
        val row1 = listOf(
            KeyModel("๐"), KeyModel("ฎ"), KeyModel("ฑ"), KeyModel("ธ"),
            KeyModel("ํ"), KeyModel("๊"), KeyModel("ณ"), KeyModel("ฯ"),
            KeyModel("ญ"), KeyModel("ฐ"), KeyModel("ข")
        )
        val row2 = listOf(
            KeyModel("ฤ"), KeyModel("ฆ"), KeyModel("ฏ"), KeyModel("โ"),
            KeyModel("ฌ"), KeyModel("็"), KeyModel("๋"), KeyModel("ษ"),
            KeyModel("ศ"), KeyModel("ซ"), KeyModel("ล")
        )
        val row3 = listOf(
            KeyModel("Shift", output = "", type = KeyType.SHIFT, weight = 1.3f),
            KeyModel("ฉ"), KeyModel("ฮ"), KeyModel("์"), KeyModel("ฒ"),
            KeyModel("ฬ"), KeyModel("ฝ"), KeyModel("ถ"), KeyModel("ต"),
            KeyModel("Del", output = "", type = KeyType.BACKSPACE, weight = 1.35f)
        )
        val row4 = buildBottomRow("?123", KeyboardMode.SYMBOLS_1, "ไทย (Thai)", "ู", listOf("ุ", ","), "ค", listOf("ภ", "จ", "."), showLangSwitch)
        return listOf(row1, row2, row3, row4)
    }

    private fun koreanRows(shifted: Boolean, showLangSwitch: Boolean): List<List<KeyModel>> {
        val row1 = if (shifted) {
            listOf("ㅃ", "ㅉ", "ㄸ", "ㄲ", "ㅆ", "ㅛ", "ㅕ", "ㅑ", "ㅒ", "ㅖ")
        } else {
            listOf("ㅂ", "ㅈ", "ㄷ", "ㄱ", "ㅅ", "ㅛ", "ㅕ", "ㅑ", "ㅐ", "ㅔ")
        }.map { KeyModel(it) }

        val row2 = listOf("ㅁ", "ㄴ", "ㅇ", "ㄹ", "ㅎ", "ㅗ", "ㅓ", "ㅏ", "ㅣ").map { KeyModel(it) }

        val row3 = listOf(
            KeyModel("Shift", output = "", type = KeyType.SHIFT, weight = 1.45f),
            KeyModel("ㅋ"), KeyModel("ㅌ"), KeyModel("ㅊ"), KeyModel("ㅍ"),
            KeyModel("ㅠ"), KeyModel("ㅜ"), KeyModel("ㅡ"),
            KeyModel("Del", output = "", type = KeyType.BACKSPACE, weight = 1.45f)
        )

        val row4 = buildBottomRow("?123", KeyboardMode.SYMBOLS_1, "한국어 (Hangul)", ",", listOf(";"), ".", listOf("?", "!"), showLangSwitch)
        return listOf(row1, row2, row3, row4)
    }

    private fun japaneseRows(shifted: Boolean, katakana: Boolean, showLangSwitch: Boolean): List<List<KeyModel>> {
        val base = latinRows(
            shifted = shifted,
            spaceLabel = if (katakana) "日本語 (カナ)" else "日本語 (かな)",
            comma = "、",
            period = "。",
            commaAlts = listOf(",", "「"),
            periodAlts = listOf(".", "」", "ー", "？", "！"),
            showLangSwitch = showLangSwitch
        )
        val row3 = listOf(
            KeyModel(if (katakana) "カナ" else "かな", output = "", type = KeyType.KANA_TOGGLE, weight = 1.45f),
            KeyModel(if (shifted) "Z" else "z"),
            KeyModel(if (shifted) "X" else "x"),
            KeyModel(if (shifted) "C" else "c"),
            KeyModel(if (shifted) "V" else "v"),
            KeyModel(if (shifted) "B" else "b"),
            KeyModel(if (shifted) "N" else "n"),
            KeyModel(if (shifted) "M" else "m"),
            KeyModel("Del", output = "", type = KeyType.BACKSPACE, weight = 1.45f)
        )
        return listOf(base[0], base[1], row3, base[3])
    }

    private fun hindiUnshiftedRows(showLangSwitch: Boolean): List<List<KeyModel>> {
        val row1 = listOf(
            KeyModel("ौ", longPressOptions = listOf("औ")),
            KeyModel("ै", longPressOptions = listOf("ऐ")),
            KeyModel("ा", longPressOptions = listOf("आ")),
            KeyModel("ी", longPressOptions = listOf("ई")),
            KeyModel("ू", longPressOptions = listOf("ऊ")),
            KeyModel("ब", longPressOptions = listOf("भ")),
            KeyModel("ह", longPressOptions = listOf("ः")),
            KeyModel("ग", longPressOptions = listOf("घ")),
            KeyModel("द", longPressOptions = listOf("ध")),
            KeyModel("ज", longPressOptions = listOf("झ")),
            KeyModel("ड", longPressOptions = listOf("ढ"))
        )
        val row2 = listOf(
            KeyModel("ो", longPressOptions = listOf("ओ")),
            KeyModel("े", longPressOptions = listOf("ए")),
            KeyModel("्", longPressOptions = listOf("अ")),
            KeyModel("ि", longPressOptions = listOf("इ")),
            KeyModel("ु", longPressOptions = listOf("उ")),
            KeyModel("प", longPressOptions = listOf("फ")),
            KeyModel("र", longPressOptions = listOf("ऋ")),
            KeyModel("क", longPressOptions = listOf("ख")),
            KeyModel("त", longPressOptions = listOf("थ")),
            KeyModel("च", longPressOptions = listOf("छ")),
            KeyModel("ट", longPressOptions = listOf("ठ"))
        )
        val row3 = listOf(
            KeyModel("Shift", output = "", type = KeyType.SHIFT, weight = 1.35f),
            KeyModel("ं", longPressOptions = listOf("ँ")),
            KeyModel("म"), KeyModel("न", longPressOptions = listOf("ण")),
            KeyModel("व"), KeyModel("ल"), KeyModel("स", longPressOptions = listOf("श", "ष")),
            KeyModel("य"),
            KeyModel("Del", output = "", type = KeyType.BACKSPACE, weight = 1.45f)
        )
        val row4 = buildBottomRow("?123", KeyboardMode.SYMBOLS_1, "हिन्दी (Hindi)", ",", listOf(";"), "।", listOf(".", "?"), showLangSwitch)
        return listOf(row1, row2, row3, row4)
    }

    private fun hindiShiftedRows(showLangSwitch: Boolean): List<List<KeyModel>> {
        val row1 = listOf(
            KeyModel("औ"), KeyModel("ऐ"), KeyModel("आ"), KeyModel("ई"),
            KeyModel("ऊ"), KeyModel("भ"), KeyModel("ङ"), KeyModel("घ"),
            KeyModel("ध"), KeyModel("झ"), KeyModel("ढ")
        )
        val row2 = listOf(
            KeyModel("ओ"), KeyModel("ए"), KeyModel("अ"), KeyModel("इ"),
            KeyModel("उ"), KeyModel("फ"), KeyModel("ऋ"), KeyModel("ख"),
            KeyModel("थ"), KeyModel("छ"), KeyModel("ठ")
        )
        val row3 = listOf(
            KeyModel("Shift", output = "", type = KeyType.SHIFT, weight = 1.35f),
            KeyModel("ँ"), KeyModel("ण"), KeyModel("श"), KeyModel("ष"),
            KeyModel("ञ"), KeyModel("ः"), KeyModel("ऑ"),
            KeyModel("Del", output = "", type = KeyType.BACKSPACE, weight = 1.45f)
        )
        val row4 = buildBottomRow("?123", KeyboardMode.SYMBOLS_1, "हिन्दी (Hindi)", ",", listOf(";"), "।", listOf(".", "?"), showLangSwitch)
        return listOf(row1, row2, row3, row4)
    }

    private fun arabicUnshiftedRows(showLangSwitch: Boolean): List<List<KeyModel>> {
        val row1 = listOf(
            KeyModel("ض"), KeyModel("ص"), KeyModel("ث"), KeyModel("ق"), KeyModel("ف"),
            KeyModel("غ"), KeyModel("ع"), KeyModel("ه"), KeyModel("خ"), KeyModel("ح"), KeyModel("ج")
        )
        val row2 = listOf(
            KeyModel("ش"), KeyModel("س"), KeyModel("ي"), KeyModel("ب"), KeyModel("ل"),
            KeyModel("ا", longPressOptions = listOf("أ", "إ", "آ")),
            KeyModel("ت"), KeyModel("ن"), KeyModel("م"), KeyModel("ك"), KeyModel("ط")
        )
        val row3 = listOf(
            KeyModel("Shift", output = "", type = KeyType.SHIFT, weight = 1.3f),
            KeyModel("ئ"), KeyModel("ء"), KeyModel("ؤ"), KeyModel("ر"),
            KeyModel("لا"), KeyModel("ى"), KeyModel("ة"), KeyModel("و"), KeyModel("ز"),
            KeyModel("Del", output = "", type = KeyType.BACKSPACE, weight = 1.35f)
        )
        val row4 = buildBottomRow("?١٢٣", KeyboardMode.SYMBOLS_1, "العربية (Arabic)", "،", listOf("ذ", "د"), ".", listOf("؟", "!"), showLangSwitch)
        return listOf(row1, row2, row3, row4)
    }

    private fun arabicShiftedRows(showLangSwitch: Boolean): List<List<KeyModel>> {
        val row1 = listOf(
            KeyModel("َ"), KeyModel("ً"), KeyModel("ُ"), KeyModel("ٌ"), KeyModel("لإ"),
            KeyModel("إ"), KeyModel("‘"), KeyModel("÷"), KeyModel("×"), KeyModel("؛"), KeyModel("د")
        )
        val row2 = listOf(
            KeyModel("ِ"), KeyModel("ٍ"), KeyModel("ّ"), KeyModel("ْ"), KeyModel("لأ"),
            KeyModel("أ"), KeyModel("آ"), KeyModel("ـ"), KeyModel("٫"), KeyModel("ظ"), KeyModel("ذ")
        )
        val row3 = listOf(
            KeyModel("Shift", output = "", type = KeyType.SHIFT, weight = 1.3f),
            KeyModel("~"), KeyModel("ٰ"), KeyModel("}"), KeyModel("{"),
            KeyModel("لآ"), KeyModel("«"), KeyModel("»"), KeyModel(","), KeyModel("٬"),
            KeyModel("Del", output = "", type = KeyType.BACKSPACE, weight = 1.35f)
        )
        val row4 = buildBottomRow("?١٢٣", KeyboardMode.SYMBOLS_1, "العربية (Arabic)", "،", listOf(";"), ".", listOf("؟", "!"), showLangSwitch)
        return listOf(row1, row2, row3, row4)
    }

    private fun symbolsPage1Rows(
        useMyanmarDigits: Boolean,
        showLangSwitch: Boolean,
        activeLangLabel: String
    ): List<List<KeyModel>> {
        val digits = if (useMyanmarDigits) {
            listOf("၁", "၂", "၃", "၄", "၅", "၆", "၇", "၈", "၉", "၀")
        } else {
            listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
        }
        val altDigits = if (useMyanmarDigits) {
            listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
        } else {
            listOf("၁", "၂", "၃", "၄", "၅", "၆", "၇", "၈", "၉", "၀")
        }
        val row1 = digits.mapIndexed { idx, d -> KeyModel(d, output = d, longPressOptions = listOf(altDigits[idx])) }
        val row2 = listOf("@", "#", "$", "%", "&", "-", "+", "(", ")", "/").map { KeyModel(it) }
        val row3 = listOf(
            KeyModel("=\\<", output = "", type = KeyType.MODE_SWITCH, weight = 1.4f, targetMode = KeyboardMode.SYMBOLS_2),
            KeyModel("*"), KeyModel("\""), KeyModel("'"), KeyModel(":"),
            KeyModel(";"), KeyModel("!"), KeyModel("?"),
            KeyModel("Del", output = "", type = KeyType.BACKSPACE, weight = 1.4f)
        )
        val returnLabel = if (useMyanmarDigits || activeLangLabel.contains("မြန်")) "ကခ" else activeLangLabel.take(3)
        val row4 = buildBottomRow(returnLabel, KeyboardMode.MYANMAR, if (useMyanmarDigits) "မြန်မာ ၁၂၃" else "123 • Symbols", ",", listOf("၊"), ".", listOf("။"), showLangSwitch)
        return listOf(row1, row2, row3, row4)
    }

    private fun symbolsPage2Rows(showLangSwitch: Boolean, activeLangLabel: String): List<List<KeyModel>> {
        val row1 = listOf("~", "`", "|", "•", "√", "π", "÷", "×", "§", "∆").map { KeyModel(it) }
        val row2 = listOf("£", "€", "¥", "¢", "^", "°", "=", "{", "}", "\\").map { KeyModel(it) }
        val row3 = listOf(
            KeyModel("?123", output = "", type = KeyType.MODE_SWITCH, weight = 1.45f, targetMode = KeyboardMode.SYMBOLS_1),
            KeyModel("["), KeyModel("]"), KeyModel("<"), KeyModel(">"),
            KeyModel("«"), KeyModel("»"),
            KeyModel("Del", output = "", type = KeyType.BACKSPACE, weight = 1.45f)
        )
        val returnLabel = if (activeLangLabel.contains("မြန်")) "ကခ" else activeLangLabel.take(3)
        val row4 = buildBottomRow(returnLabel, KeyboardMode.MYANMAR, "Symbols", "“", listOf("‘"), "”", listOf("’"), showLangSwitch)
        return listOf(row1, row2, row3, row4)
    }

    private fun numberPadRows(
        useMyanmarDigits: Boolean,
        activeLangLabel: String
    ): List<List<KeyModel>> {
        val d = if (useMyanmarDigits) {
            listOf("၀", "၁", "၂", "၃", "၄", "၅", "၆", "၇", "၈", "၉")
        } else {
            listOf("0", "1", "2", "3", "4", "5", "6", "7", "8", "9")
        }
        val alt = if (useMyanmarDigits) {
            listOf("0", "1", "2", "3", "4", "5", "6", "7", "8", "9")
        } else {
            listOf("၀", "၁", "၂", "၃", "၄", "၅", "၆", "၇", "၈", "၉")
        }
        val returnLabel = if (useMyanmarDigits || activeLangLabel.contains("မြန်")) "ကခ" else "ABC"
        val row1 = listOf(
            KeyModel("+", output = "+", weight = 0.78f, longPressOptions = listOf("±", "=")),
            KeyModel(d[1], output = d[1], weight = 1.15f, longPressOptions = listOf(alt[1])),
            KeyModel(d[2], output = d[2], weight = 1.15f, longPressOptions = listOf(alt[2])),
            KeyModel(d[3], output = d[3], weight = 1.15f, longPressOptions = listOf(alt[3])),
            KeyModel("%", output = "%", weight = 0.92f, longPressOptions = listOf("‰", "#"))
        )
        val row2 = listOf(
            KeyModel("-", output = "-", weight = 0.78f, longPressOptions = listOf("—", "_")),
            KeyModel(d[4], output = d[4], weight = 1.15f, longPressOptions = listOf(alt[4])),
            KeyModel(d[5], output = d[5], weight = 1.15f, longPressOptions = listOf(alt[5])),
            KeyModel(d[6], output = d[6], weight = 1.15f, longPressOptions = listOf(alt[6])),
            KeyModel(" ", output = " ", type = KeyType.SPACE, weight = 0.92f)
        )
        val row3 = listOf(
            KeyModel("*", output = "*", weight = 0.78f, longPressOptions = listOf("×", "^")),
            KeyModel(d[7], output = d[7], weight = 1.15f, longPressOptions = listOf(alt[7])),
            KeyModel(d[8], output = d[8], weight = 1.15f, longPressOptions = listOf(alt[8])),
            KeyModel(d[9], output = d[9], weight = 1.15f, longPressOptions = listOf(alt[9])),
            KeyModel("Del", output = "", type = KeyType.BACKSPACE, weight = 0.92f)
        )
        val row4 = listOf(
            KeyModel(returnLabel, output = "", type = KeyType.MODE_SWITCH, weight = 0.78f, targetMode = KeyboardMode.MYANMAR),
            KeyModel("!?#", output = "", type = KeyType.MODE_SWITCH, weight = 0.78f, targetMode = KeyboardMode.SYMBOLS_1),
            KeyModel(d[0], output = d[0], weight = 1.15f, longPressOptions = listOf(alt[0], "+")),
            KeyModel("/", output = "/", weight = 0.52f, longPressOptions = listOf("÷", ",")),
            KeyModel("=", output = "=", weight = 0.50f, longPressOptions = listOf("(", ")")),
            KeyModel(".", output = ".", weight = 0.50f, longPressOptions = listOf(",", "၊", "။")),
            KeyModel("Enter", output = "\n", type = KeyType.ENTER, weight = 0.92f)
        )
        return listOf(row1, row2, row3, row4)
    }

    private fun buildBottomRow(
        modeSwitchLabel: String,
        targetMode: KeyboardMode,
        spaceLabel: String,
        commaChar: String,
        commaAlts: List<String>,
        periodChar: String,
        periodAlts: List<String>,
        showLangSwitch: Boolean
    ): List<KeyModel> {
        val keys = mutableListOf(
            KeyModel(modeSwitchLabel, output = "", type = KeyType.MODE_SWITCH, weight = 1.35f, targetMode = targetMode)
        )
        if (showLangSwitch) {
            keys.add(KeyModel("Lang", output = "", type = KeyType.LANGUAGE_SWITCH, weight = 1.05f))
        }
        keys.add(KeyModel(commaChar, output = commaChar, weight = 0.9f, longPressOptions = commaAlts))
        keys.add(KeyModel(spaceLabel, output = " ", type = KeyType.SPACE, weight = if (showLangSwitch) 3.8f else 4.8f))
        keys.add(KeyModel(periodChar, output = periodChar, weight = 0.9f, longPressOptions = periodAlts))
        keys.add(KeyModel("Enter", output = "\n", type = KeyType.ENTER, weight = 1.45f))
        return keys
    }
}
