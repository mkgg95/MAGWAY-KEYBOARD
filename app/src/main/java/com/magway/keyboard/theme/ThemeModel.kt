package com.magway.keyboard.theme

enum class ThemeCategory(val labelEn: String, val labelMy: String) {
    ALL("All", "အားလုံး"),
    FEATURED("Featured", "အထူးရွေးချယ်"),
    POPULAR("Popular", "လူကြိုက်များ"),
    NEW("New", "အသစ်များ"),
    FREE("Free", "အခမဲ့"),
    PREMIUM("Premium", "ပရီမီယံ"),
    TACTILE_3D("Premium 3D", "ပရီမီယံ 3D"),
    GLASS_CRYSTAL("Glass & Crystal", "ဖန်သားကြည်"),
    CUTE_PLAYFUL("Cute", "ချစ်စရာ"),
    ANIME("Anime", "Anime"),
    NATURE_CALM("Nature", "သဘာဝ"),
    MINIMAL_CLEAN("Minimal & Clean", "ရိုးရှင်းသန့်ရှင်း"),
    PREMIUM_DARK("Dark & Black", "အနက်ရောင်"),
    AMOLED_BLACK("AMOLED", "AMOLED"),
    GRADIENT("Gradient", "Gradient"),
    GAMING_RGB("Gaming", "Gaming RGB"),
    NEON_CYBER("Colorful", "ရောင်စုံ"),
    MYANMAR_TRADITIONAL("Myanmar Art", "မြန်မာ့ရိုးရာ"),
    SOFT_PASTEL("Pastel & Soft", "ပန်းနုပျော့"),
    ELEGANT_LUXURY("Elegant", "ခမ်းနားလှပ"),
    PROFESSIONAL("Pro", "လုပ်ငန်းသုံး"),
    FAVORITES("Favorites", "အနှစ်သက်ဆုံး"),
    RECENTLY_USED("Recent", "မကြာခဏသုံး"),
    CUSTOM("Custom Themes", "ကိုယ်ပိုင် Theme");

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelMy

    companion object {
        val storeFilterTabs: List<ThemeCategory> = listOf(
            ALL,
            FEATURED,
            CUTE_PLAYFUL,
            TACTILE_3D,
            GLASS_CRYSTAL,
            MINIMAL_CLEAN,
            PREMIUM_DARK,
            GRADIENT,
            SOFT_PASTEL,
            NATURE_CALM,
            NEON_CYBER,
            GAMING_RGB,
            MYANMAR_TRADITIONAL,
            ELEGANT_LUXURY,
            ANIME,
            POPULAR,
            NEW,
            FREE,
            PREMIUM,
            FAVORITES,
            RECENTLY_USED,
            CUSTOM
        )

        val designCategories: List<ThemeCategory> = listOf(
            MINIMAL_CLEAN,
            PREMIUM_DARK,
            AMOLED_BLACK,
            SOFT_PASTEL,
            NATURE_CALM,
            NEON_CYBER,
            GAMING_RGB,
            GRADIENT,
            GLASS_CRYSTAL,
            TACTILE_3D,
            ELEGANT_LUXURY,
            CUTE_PLAYFUL,
            ANIME,
            MYANMAR_TRADITIONAL,
            PROFESSIONAL
        )
    }
}

enum class KeyShapeStyle(val label: String) {
    ROUNDED("Rounded"),
    PILL("Pill"),
    SQUIRCLE("Squircle"),
    SHARP("Crisp Sharp"),
    TACTILE_BEVEL("3D Bevel"),
    HEX_GAMING("Hex Gaming"),
    CUTE_CLOUD("Cute Puff");

    companion object {
        fun fromName(name: String): KeyShapeStyle =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: ROUNDED
    }
}

enum class ThemeFontWeight(val label: String) {
    NORMAL("Regular"),
    MEDIUM("Medium"),
    SEMIBOLD("SemiBold");

    companion object {
        fun fromName(name: String): ThemeFontWeight =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: NORMAL
    }
}

enum class ThemeBackdropStyle(val labelEn: String, val labelMy: String) {
    SOLID("Solid", "တစ်ရောင်တည်း"),
    LINEAR_GRADIENT("Gradient", "အရောင်စပ်"),
    LIQUID_GLASS_3D("3D Liquid Glass", "3D ဖန်သားရည်"),
    NEON_RGB("Gaming RGB", "RGB မီးရောင်"),
    RAINBOW_GLOW("Rainbow Neon", "သက်တံ့နီယွန်"),
    GALAXY_STARS("Purple Galaxy", "ကြယ်စုဂလက်ဆီ"),
    ANIME_NIGHT("Anime Moon", "Anime လရောင်"),
    CARTOON_POP("Cartoon Pop", "ကာတွန်းဒီဇိုင်း"),
    FLORAL_GARDEN("Floral Petals", "ပန်းဥယျာဉ်"),
    NATURE_BOTANICAL("Nature Leaves", "သဘာဝသစ်ရွက်"),
    OCEAN_WAVE("Ocean Waves", "ပင်လယ်လှိုင်း"),
    HOLOGRAPHIC("Holographic", "Holographic"),
    CYBERPUNK_GRID("Cyber Grid", "Cyberpunk Grid"),
    LUXURY_GOLD("Luxury Gold", "ရွှေကနုတ်"),
    MYANMAR_KANOTE("Myanmar Kanote", "မြန်မာ့ကနုတ်ပန်း"),
    CUTE_PASTEL("Cute Hearts", "ချစ်စရာပုံစံ");

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelMy

    companion object {
        fun fromName(name: String): ThemeBackdropStyle =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: LINEAR_GRADIENT
    }
}

enum class KeyPressAnimationStyle(val labelEn: String, val labelMy: String) {
    SCALE_SPRING("Spring Press", "Spring နှိပ်ချက်"),
    NEON_PULSE("Neon Glow", "နီယွန်တောက်ပ"),
    GLOW_FLASH("Flash Ripple", "အလင်းလက်"),
    BOUNCE_3D("3D Bounce", "3D ခုန်တက်"),
    NONE("Instant", "ချက်ချင်း");

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelMy

    companion object {
        fun fromName(name: String): KeyPressAnimationStyle =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: SCALE_SPRING
    }
}

data class KeyboardTheme(
    val id: String,
    val name: String,
    val nameMy: String,
    val isBuiltIn: Boolean = true,
    val category: ThemeCategory = ThemeCategory.PREMIUM_DARK,
    val backgroundColor: Long,
    val backgroundSecondaryColor: Long,
    val backgroundPhotoPath: String? = null,
    val backgroundDrawableName: String? = null,
    val backgroundBlurDp: Float = 0f,
    val backgroundDimAlpha: Float = 0.35f,
    val backgroundCropCenter: Boolean = true,
    val backgroundAdjustments: BackgroundAdjustments = BackgroundAdjustments(),
    val keyColor: Long,
    val keySecondaryColor: Long = keyColor,
    val keyBorderColor: Long = 0x26FFFFFF,
    val keyBorderWidthDp: Float = 0.8f,
    val specialKeyColor: Long,
    val toolbarColor: Long = backgroundColor,
    val keyTextColor: Long,
    val secondaryLabelColor: Long = keyTextColor,
    val accentColor: Long,
    val pressedKeyColor: Long = accentColor,
    val pressedScale: Float = 0.94f,
    val keyShape: KeyShapeStyle = KeyShapeStyle.ROUNDED,
    val fontWeight: ThemeFontWeight = ThemeFontWeight.SEMIBOLD,
    val backgroundOpacity: Float = 0.96f,
    val keyOpacity: Float = 0.88f,
    val cornerRadiusDp: Float = 12f,
    val keySizeScale: Float = 1.0f,
    val keyWidthScale: Float = 1.0f,
    val keyHeightScale: Float = 1.0f,
    val keyDepth3dDp: Float = 2.8f,
    val keyGlossIntensity: Float = 0.24f,
    val keyBackgroundImagePath: String? = null,
    val keyBgBlendMode: Boolean = false,
    val spacebarBgColor: Long? = null,
    val perKeyOverrides: Map<String, KeyDesignOverride> = emptyMap(),
    val decorations: List<ThemeDecoration> = emptyList(),
    val textEffect: TextEffectConfig = TextEffectConfig(),
    val keyboardHeightDp: Float = 256f,
    val fontSizeSp: Float = 21f,
    val shadowIntensity: Float = 0.45f,
    val keySpacingDp: Float = 4.5f,
    val isGlassEnabled: Boolean = true,
    val backdropStyle: ThemeBackdropStyle = ThemeBackdropStyle.LINEAR_GRADIENT,
    val pressAnimation: KeyPressAnimationStyle = KeyPressAnimationStyle.SCALE_SPRING,
    val topRowKeyColor: Long? = null,
    val topRowKeySecondaryColor: Long? = null,
    val topRowTextColor: Long? = null,
    val cornerBowOnModifiers: Boolean = false,
    val isCrystalAcrylic: Boolean = false,
    val backgroundTintColor: Long? = null,
    val isFeatured: Boolean = false,
    val isPopular: Boolean = false,
    val isNew: Boolean = false,
    val isPremiumPack: Boolean = false
)

object ThemePresets {

    /**
     * Curated, deduplicated Theme Store catalog.
     * The 4 reference-inspired signature themes sit at the top with original artwork
     * and copyright-safe vector sticker decorations.
     */
    val all: List<KeyboardTheme> = listOf(
        // 1. Japanese Ocean Theme (Refined Ukiyo-e deep indigo wave & crisp sculpted ivory legends)
        KeyboardTheme(
            id = "japanese_ocean",
            name = "Japanese Ocean",
            nameMy = "ဂျပန်ပင်လယ်လှိုင်း",
            category = ThemeCategory.NATURE_CALM,
            backgroundColor = 0xFF172432,
            backgroundSecondaryColor = 0xFF0D1721,
            backgroundDrawableName = "img_theme_japanese_ocean_1797855814993",
            backgroundBlurDp = 0f,
            backgroundDimAlpha = 0.20f,
            keyColor = 0xFF283E54,
            keySecondaryColor = 0xFF1B2B3B,
            keyBorderColor = 0x99F3E9D8,
            keyBorderWidthDp = 0.9f,
            specialKeyColor = 0xFF1A2633,
            toolbarColor = 0xFF141F2B,
            keyTextColor = 0xFFFFFBF2,
            secondaryLabelColor = 0xFFD9E6F2,
            accentColor = 0xFF5B7CF6,
            pressedKeyColor = 0xFF4263D6,
            pressedScale = 0.92f,
            keyShape = KeyShapeStyle.TACTILE_BEVEL,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 1.0f,
            keyOpacity = 0.72f,
            cornerRadiusDp = 11f,
            keyDepth3dDp = 4.2f,
            keyGlossIntensity = 0.42f,
            keyBgBlendMode = true,
            spacebarBgColor = 0xF0F6F0E6,
            perKeyOverrides = mapOf(
                "SPACE" to KeyDesignOverride(
                    backgroundColor = 0xF0F6F0E6,
                    secondaryColor = 0xE6E7DCC8,
                    borderColor = 0xFF445D78,
                    textColor = 0xFF182534,
                    glossIntensity = 0.28f
                ),
                "ENTER" to KeyDesignOverride(
                    backgroundColor = 0xFF5B7CF6,
                    secondaryColor = 0xFF3E5ED4,
                    borderColor = 0xFFC5D5FF,
                    glossIntensity = 0.38f
                )
            ),
            decorations = listOf(
                ThemeDecoration(
                    id = "jo_wave_space",
                    stickerKey = BuiltInSticker.OCEAN_WAVE.key,
                    layer = DecorationLayer.SPACEBAR,
                    xNorm = 0.14f,
                    yNorm = 0.62f,
                    scale = 0.78f,
                    opacity = 0.62f,
                    zOrder = 1
                )
            ),
            textEffect = TextEffectConfig(shadowRadiusDp = 2.6f, shadowAlpha = 0.78f),
            shadowIntensity = 0.80f,
            keySpacingDp = 4.4f,
            isGlassEnabled = true,
            backdropStyle = ThemeBackdropStyle.OCEAN_WAVE,
            pressAnimation = KeyPressAnimationStyle.BOUNCE_3D,
            isFeatured = true,
            isPopular = true,
            isNew = true
        ),

        // 2. Pink Bow Plush 3D (Exact match to Image 2: pastel blush tray, rosy pink top row & 4 corner modifiers with perched 3D pink satin bows, creamy marshmallow-white 3D keys)
        KeyboardTheme(
            id = "pink_cute_ribbon",
            name = "Pink Bow Plush",
            nameMy = "ပန်းရောင် ဖဲပြား 3D",
            category = ThemeCategory.CUTE_PLAYFUL,
            backgroundColor = 0xFFFCDDE7,
            backgroundSecondaryColor = 0xFFF7CEDC,
            backgroundDrawableName = "img_theme_pink_cute_1797855811102",
            backgroundBlurDp = 0f,
            backgroundDimAlpha = 0.0f,
            backgroundTintColor = 0xC8FCDDE7,
            keyColor = 0xFFFFFFFF,
            keySecondaryColor = 0xFFF8F1F4,
            keyBorderColor = 0x66E4BAC8,
            keyBorderWidthDp = 0.7f,
            specialKeyColor = 0xFFFF98BF,
            toolbarColor = 0xFFFBD7E4,
            keyTextColor = 0xFF6B2F48,
            secondaryLabelColor = 0xFFA95C7B,
            accentColor = 0xFFFF79AD,
            pressedKeyColor = 0xFFFFB2D0,
            pressedScale = 0.91f,
            keyShape = KeyShapeStyle.SQUIRCLE,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 1.0f,
            keyOpacity = 1.0f,
            cornerRadiusDp = 10f,
            keyDepth3dDp = 4.6f,
            keyGlossIntensity = 0.42f,
            spacebarBgColor = 0xFFFFFFFF,
            topRowKeyColor = 0xFFFFA0C4,
            topRowKeySecondaryColor = 0xFFFF77AA,
            topRowTextColor = 0xFFFFFFFF,
            cornerBowOnModifiers = true,
            perKeyOverrides = mapOf(
                "SPACE" to KeyDesignOverride(
                    backgroundColor = 0xFFFFFFFF,
                    secondaryColor = 0xFFF6EDF1,
                    borderColor = 0xFFE6C8D3,
                    borderWidthDp = 0.75f,
                    textColor = 0xFF6B2F48,
                    glossIntensity = 0.36f
                ),
                "GLOBE" to KeyDesignOverride(
                    backgroundColor = 0xFFFFFFFF,
                    secondaryColor = 0xFFF6EDF1,
                    borderColor = 0xFFE6C8D3,
                    borderWidthDp = 0.75f,
                    textColor = 0xFF6B2F48,
                    glossIntensity = 0.34f
                ),
                "SHIFT" to KeyDesignOverride(
                    backgroundColor = 0xFFFFA0C4,
                    secondaryColor = 0xFFFF77AA,
                    borderColor = 0xFFE85C92,
                    borderWidthDp = 0.8f,
                    textColor = 0xFFFFFFFF,
                    glossIntensity = 0.44f
                ),
                "BACKSPACE" to KeyDesignOverride(
                    backgroundColor = 0xFFFFA0C4,
                    secondaryColor = 0xFFFF77AA,
                    borderColor = 0xFFE85C92,
                    borderWidthDp = 0.8f,
                    textColor = 0xFFFFFFFF,
                    glossIntensity = 0.44f
                ),
                "MODE" to KeyDesignOverride(
                    backgroundColor = 0xFFFFA0C4,
                    secondaryColor = 0xFFFF77AA,
                    borderColor = 0xFFE85C92,
                    borderWidthDp = 0.8f,
                    textColor = 0xFFFFFFFF,
                    glossIntensity = 0.44f
                ),
                "ENTER" to KeyDesignOverride(
                    backgroundColor = 0xFFFFA0C4,
                    secondaryColor = 0xFFFF77AA,
                    borderColor = 0xFFE85C92,
                    borderWidthDp = 0.8f,
                    textColor = 0xFFFFFFFF,
                    glossIntensity = 0.44f
                )
            ),
            decorations = emptyList(),
            textEffect = TextEffectConfig(shadowRadiusDp = 0.6f, shadowAlpha = 0.14f),
            shadowIntensity = 0.76f,
            keySpacingDp = 4.5f,
            isGlassEnabled = false,
            backdropStyle = ThemeBackdropStyle.SOLID,
            pressAnimation = KeyPressAnimationStyle.BOUNCE_3D,
            isFeatured = true,
            isPopular = true,
            isNew = true
        ),

        // 3. Midnight Ribbon Cute (Refined matte charcoal, crisp ivory legends, uncluttered lavender charms)
        KeyboardTheme(
            id = "kuromi_inspired_cute",
            name = "Midnight Ribbon Cute",
            nameMy = "ခရမ်းနက်ချစ်စရာ",
            category = ThemeCategory.CUTE_PLAYFUL,
            backgroundColor = 0xFF15151C,
            backgroundSecondaryColor = 0xFF0D0D12,
            backgroundDrawableName = "img_theme_kuromi_inspired_1797855814452",
            backgroundBlurDp = 0f,
            backgroundDimAlpha = 0.08f,
            keyColor = 0xFF33313D,
            keySecondaryColor = 0xFF25242E,
            keyBorderColor = 0x66C4B5FD,
            keyBorderWidthDp = 0.85f,
            specialKeyColor = 0xFF21202A,
            toolbarColor = 0xFF131319,
            keyTextColor = 0xFFFAF7FF,
            secondaryLabelColor = 0xFFD8B4FE,
            accentColor = 0xFFA78BFA,
            pressedKeyColor = 0xFF7C3AED,
            pressedScale = 0.92f,
            keyShape = KeyShapeStyle.SQUIRCLE,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 1.0f,
            keyOpacity = 0.96f,
            cornerRadiusDp = 9.0f,
            keyDepth3dDp = 3.8f,
            keyGlossIntensity = 0.34f,
            perKeyOverrides = mapOf(
                "SPACE" to KeyDesignOverride(
                    backgroundColor = 0xFF3B3847,
                    secondaryColor = 0xFF2B2834,
                    borderColor = 0x99F9A8D4,
                    glossIntensity = 0.24f
                ),
                "ENTER" to KeyDesignOverride(
                    backgroundColor = 0xFFA78BFA,
                    secondaryColor = 0xFF7C3AED,
                    borderColor = 0xFFF5D0FE
                )
            ),
            decorations = listOf(
                ThemeDecoration(id = "km_bow_space", stickerKey = BuiltInSticker.LAVENDER_BOW.key, layer = DecorationLayer.SPACEBAR, xNorm = 0.14f, yNorm = 0.50f, scale = 0.68f, opacity = 0.88f, zOrder = 2),
                ThemeDecoration(id = "km_moon", stickerKey = BuiltInSticker.CRESCENT_MOON.key, layer = DecorationLayer.BACKGROUND, xNorm = 0.90f, yNorm = 0.16f, scale = 0.72f, opacity = 0.45f, zOrder = 1)
            ),
            textEffect = TextEffectConfig(shadowRadiusDp = 1.8f, shadowAlpha = 0.55f),
            shadowIntensity = 0.74f,
            keySpacingDp = 4.6f,
            isGlassEnabled = false,
            backdropStyle = ThemeBackdropStyle.GALAXY_STARS,
            pressAnimation = KeyPressAnimationStyle.NEON_PULSE,
            isFeatured = true,
            isPopular = true,
            isNew = true
        ),

        // 4. Crystal Pink Bow (Exact match to Image 1: clear 3D acrylic glass keycaps over pastel baby-pink, rose-quartz tinted accents & original bow/flower/heart/cupcake charms)
        KeyboardTheme(
            id = "pink_3d_gloss",
            name = "Crystal Pink Bow",
            nameMy = "ဖန်ကြည် ပန်းရောင် ဖဲပြား",
            category = ThemeCategory.TACTILE_3D,
            backgroundColor = 0xFFFCE0EB,
            backgroundSecondaryColor = 0xFFF7CBD9,
            backgroundDrawableName = "img_theme_pink_3d_1797855814873",
            backgroundBlurDp = 0f,
            backgroundDimAlpha = 0.0f,
            backgroundTintColor = 0xBAFCE0EB,
            keyColor = 0xC8FFFFFF,
            keySecondaryColor = 0x9AECE4EA,
            keyBorderColor = 0xE6C6BAC4,
            keyBorderWidthDp = 0.9f,
            specialKeyColor = 0xD8F9C3D6,
            toolbarColor = 0xFFFBD8E6,
            keyTextColor = 0xFF5A3735,
            secondaryLabelColor = 0xFF8C5D63,
            accentColor = 0xFFF28CB2,
            pressedKeyColor = 0xFFFAC0D6,
            pressedScale = 0.90f,
            keyShape = KeyShapeStyle.SQUIRCLE,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 1.0f,
            keyOpacity = 0.78f,
            cornerRadiusDp = 10f,
            keyDepth3dDp = 4.6f,
            keyGlossIntensity = 0.88f,
            isCrystalAcrylic = true,
            perKeyOverrides = mapOf(
                "SPACE" to KeyDesignOverride(
                    backgroundColor = 0xE0F9B9D1,
                    secondaryColor = 0xC4F19DBC,
                    borderColor = 0xFFE38DAE,
                    borderWidthDp = 0.95f,
                    textColor = 0xFF5A3735,
                    glossIntensity = 0.88f
                ),
                "MODE" to KeyDesignOverride(
                    backgroundColor = 0xE0F9B9D1,
                    secondaryColor = 0xC4F19DBC,
                    borderColor = 0xFFE38DAE,
                    borderWidthDp = 0.95f,
                    textColor = 0xFF5A3735,
                    glossIntensity = 0.86f
                ),
                "ENTER" to KeyDesignOverride(
                    backgroundColor = 0xE6F79FC0,
                    secondaryColor = 0xD0EC84AC,
                    borderColor = 0xFFD9729B,
                    borderWidthDp = 0.95f,
                    textColor = 0xFF5A3735,
                    glossIntensity = 0.88f
                ),
                "H" to KeyDesignOverride(
                    backgroundColor = 0xCCF9C2D6,
                    secondaryColor = 0xB2F2A8C4,
                    borderColor = 0xFFE49DB7,
                    textColor = 0xFF5A3735,
                    glossIntensity = 0.86f
                ),
                "J" to KeyDesignOverride(
                    backgroundColor = 0xCCF9C2D6,
                    secondaryColor = 0xB2F2A8C4,
                    borderColor = 0xFFE49DB7,
                    textColor = 0xFF5A3735,
                    glossIntensity = 0.86f
                ),
                "့" to KeyDesignOverride(
                    backgroundColor = 0xCCF9C2D6,
                    secondaryColor = 0xB2F2A8C4,
                    borderColor = 0xFFE49DB7,
                    textColor = 0xFF5A3735,
                    glossIntensity = 0.86f
                ),
                "ြ" to KeyDesignOverride(
                    backgroundColor = 0xCCF9C2D6,
                    secondaryColor = 0xB2F2A8C4,
                    borderColor = 0xFFE49DB7,
                    textColor = 0xFF5A3735,
                    glossIntensity = 0.86f
                ),
                "SHIFT" to KeyDesignOverride(
                    backgroundColor = 0xCCFDF7FA,
                    secondaryColor = 0xA8EADFE6,
                    borderColor = 0xE0C8B8C4,
                    textColor = 0xFF5A3735,
                    glossIntensity = 0.86f
                ),
                "BACKSPACE" to KeyDesignOverride(
                    backgroundColor = 0xCCFDF7FA,
                    secondaryColor = 0xA8EADFE6,
                    borderColor = 0xE0C8B8C4,
                    textColor = 0xFF5A3735,
                    glossIntensity = 0.86f
                )
            ),
            decorations = listOf(
                ThemeDecoration(id = "cpb_sp_bow", stickerKey = BuiltInSticker.PINK_BOW.key, layer = DecorationLayer.SPACEBAR, xNorm = 0.14f, yNorm = 0.50f, scale = 0.68f, opacity = 0.96f, zOrder = 3),
                ThemeDecoration(id = "cpb_bg_bow", stickerKey = BuiltInSticker.PINK_BOW.key, layer = DecorationLayer.BACKGROUND, xNorm = 0.91f, yNorm = 0.14f, scale = 0.72f, opacity = 0.88f, zOrder = 2),
                ThemeDecoration(id = "cpb_bg_sakura", stickerKey = BuiltInSticker.SAKURA_BLOSSOM.key, layer = DecorationLayer.BACKGROUND, xNorm = 0.08f, yNorm = 0.82f, scale = 0.62f, opacity = 0.85f, zOrder = 1),
                ThemeDecoration(id = "cpb_bg_heart", stickerKey = BuiltInSticker.PASTEL_HEART.key, layer = DecorationLayer.BACKGROUND, xNorm = 0.74f, yNorm = 0.84f, scale = 0.56f, opacity = 0.84f, zOrder = 1),
                ThemeDecoration(id = "cpb_bg_cupcake", stickerKey = BuiltInSticker.MINI_CUPCAKE.key, layer = DecorationLayer.BACKGROUND, xNorm = 0.86f, yNorm = 0.86f, scale = 0.60f, opacity = 0.86f, zOrder = 2)
            ),
            textEffect = TextEffectConfig(shadowRadiusDp = 0.7f, shadowAlpha = 0.14f),
            shadowIntensity = 0.78f,
            keySpacingDp = 4.6f,
            isGlassEnabled = true,
            backdropStyle = ThemeBackdropStyle.LIQUID_GLASS_3D,
            pressAnimation = KeyPressAnimationStyle.BOUNCE_3D,
            isFeatured = true,
            isPopular = true,
            isNew = true
        ),

        // 5. Ice Cloud 3D (Crisp frost-porcelain 3D jelly keycaps with deep navy ink)
        KeyboardTheme(
            id = "liquid_3d_glass",
            name = "Ice Cloud 3D",
            nameMy = "မိုးပြာ ၃D ဖောင်းကြွ",
            category = ThemeCategory.GLASS_CRYSTAL,
            backgroundColor = 0xFFDCEAFF,
            backgroundSecondaryColor = 0xFFC5DCFF,
            keyColor = 0xFFF8FBFF,
            keySecondaryColor = 0xFFD4E4FF,
            keyBorderColor = 0xBB8EB4F5,
            keyBorderWidthDp = 0.95f,
            specialKeyColor = 0xFFD4E4FF,
            toolbarColor = 0xFFEAF2FF,
            keyTextColor = 0xFF10244A,
            secondaryLabelColor = 0xFF4263A3,
            accentColor = 0xFF3B82F6,
            pressedKeyColor = 0xFF7CE8FF,
            pressedScale = 0.90f,
            keyShape = KeyShapeStyle.TACTILE_BEVEL,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 0.99f,
            keyOpacity = 0.98f,
            cornerRadiusDp = 9.5f,
            keyDepth3dDp = 4.4f,
            keyGlossIntensity = 0.62f,
            perKeyOverrides = mapOf(
                "SPACE" to KeyDesignOverride(
                    backgroundColor = 0xFFD7E6FF,
                    secondaryColor = 0xFFACC7FC,
                    borderColor = 0xFF8AAFF2,
                    textColor = 0xFF10244A,
                    glossIntensity = 0.56f
                ),
                "ENTER" to KeyDesignOverride(
                    backgroundColor = 0xFF5A97FF,
                    secondaryColor = 0xFF3874E5,
                    borderColor = 0xFFD9EAFF,
                    textColor = 0xFFFFFFFF,
                    glossIntensity = 0.62f
                ),
                "SHIFT" to KeyDesignOverride(
                    backgroundColor = 0xFFEAF4FF,
                    secondaryColor = 0xFFC4E1FF,
                    borderColor = 0xFF9AC5F8
                ),
                "BACKSPACE" to KeyDesignOverride(
                    backgroundColor = 0xFFEBF5FF,
                    secondaryColor = 0xFFC8E3FF,
                    borderColor = 0xFF9FC8FA
                )
            ),
            textEffect = TextEffectConfig(shadowRadiusDp = 0.9f, shadowAlpha = 0.14f),
            shadowIntensity = 0.78f,
            keySpacingDp = 4.6f,
            isGlassEnabled = true,
            backdropStyle = ThemeBackdropStyle.LIQUID_GLASS_3D,
            pressAnimation = KeyPressAnimationStyle.GLOW_FLASH,
            isFeatured = true,
            isPopular = true,
            isNew = true
        ),

        // 6. Minimal White (Default Gboard Myanmar Material You bright-white & light-blue/cyan theme)
        KeyboardTheme(
            id = "minimal_white",
            name = "Minimal White",
            nameMy = "အဖြူရောင်ရိုးရှင်း",
            category = ThemeCategory.MINIMAL_CLEAN,
            backgroundColor = 0xFFF2F6FA,
            backgroundSecondaryColor = 0xFFE9F0F6,
            keyColor = 0xFFFFFFFF,
            keySecondaryColor = 0xFFFFFFFF,
            keyBorderColor = 0x1A0F172A,
            keyBorderWidthDp = 0.6f,
            specialKeyColor = 0xFFDCE6F1,
            toolbarColor = 0xFFF2F6FA,
            keyTextColor = 0xFF0F172A,
            secondaryLabelColor = 0xFF64748B,
            accentColor = 0xFF00A3FF,
            pressedKeyColor = 0xFFCFE8FF,
            pressedScale = 0.94f,
            keyShape = KeyShapeStyle.ROUNDED,
            fontWeight = ThemeFontWeight.MEDIUM,
            backgroundOpacity = 1.0f,
            keyOpacity = 1.0f,
            cornerRadiusDp = 9f,
            keyDepth3dDp = 1.4f,
            keyGlossIntensity = 0.06f,
            spacebarBgColor = 0xFFFFFFFF,
            perKeyOverrides = mapOf(
                "," to KeyDesignOverride(
                    backgroundColor = 0xFFDCE6F1,
                    secondaryColor = 0xFFDCE6F1,
                    borderColor = 0x140F172A,
                    borderWidthDp = 0.5f,
                    textColor = 0xFF0F172A,
                    glossIntensity = 0.04f
                ),
                "၊" to KeyDesignOverride(
                    backgroundColor = 0xFFDCE6F1,
                    secondaryColor = 0xFFDCE6F1,
                    borderColor = 0x140F172A,
                    borderWidthDp = 0.5f,
                    textColor = 0xFF0F172A,
                    glossIntensity = 0.04f
                ),
                "." to KeyDesignOverride(
                    backgroundColor = 0xFFDCE6F1,
                    secondaryColor = 0xFFDCE6F1,
                    borderColor = 0x140F172A,
                    borderWidthDp = 0.5f,
                    textColor = 0xFF0F172A,
                    glossIntensity = 0.04f
                ),
                "။" to KeyDesignOverride(
                    backgroundColor = 0xFFDCE6F1,
                    secondaryColor = 0xFFDCE6F1,
                    borderColor = 0x140F172A,
                    borderWidthDp = 0.5f,
                    textColor = 0xFF0F172A,
                    glossIntensity = 0.04f
                ),
                "ENTER" to KeyDesignOverride(
                    backgroundColor = 0xFF00A3FF,
                    secondaryColor = 0xFF0091E6,
                    borderColor = 0x00FFFFFF,
                    borderWidthDp = 0f,
                    textColor = 0xFFFFFFFF,
                    glossIntensity = 0.08f
                )
            ),
            textEffect = TextEffectConfig(shadowRadiusDp = 0f, shadowAlpha = 0f),
            shadowIntensity = 0.22f,
            keySpacingDp = 4.2f,
            isGlassEnabled = false,
            backdropStyle = ThemeBackdropStyle.SOLID,
            pressAnimation = KeyPressAnimationStyle.SCALE_SPRING,
            isPopular = true
        ),

        // 7. Classic Gray (Refined cool slate porcelain)
        KeyboardTheme(
            id = "classic_gray",
            name = "Classic Gray",
            nameMy = "မီးခိုးရောင်ရိုးရာ",
            category = ThemeCategory.MINIMAL_CLEAN,
            backgroundColor = 0xFFD9E0E8,
            backgroundSecondaryColor = 0xFFC7D0DC,
            keyColor = 0xFFFCFDFF,
            keySecondaryColor = 0xFFF0F3F8,
            keyBorderColor = 0xFFAAB6C6,
            keyBorderWidthDp = 0.8f,
            specialKeyColor = 0xFFB8C3D2,
            toolbarColor = 0xFFD2DAE4,
            keyTextColor = 0xFF111827,
            secondaryLabelColor = 0xFF4B5563,
            accentColor = 0xFF0D9488,
            pressedKeyColor = 0xFFCCFBF1,
            keyShape = KeyShapeStyle.ROUNDED,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 1.0f,
            keyOpacity = 1.0f,
            cornerRadiusDp = 9f,
            keyDepth3dDp = 3.4f,
            keyGlossIntensity = 0.28f,
            shadowIntensity = 0.54f,
            keySpacingDp = 4.5f,
            isGlassEnabled = false,
            backdropStyle = ThemeBackdropStyle.SOLID
        ),

        // 8. Dark AMOLED
        KeyboardTheme(
            id = "minimal_black",
            name = "Dark AMOLED",
            nameMy = "AMOLED အနက်ရောင်",
            category = ThemeCategory.AMOLED_BLACK,
            backgroundColor = 0xFF000000,
            backgroundSecondaryColor = 0xFF000000,
            keyColor = 0xFF121418,
            keySecondaryColor = 0xFF0B0C0F,
            keyBorderColor = 0x2EFFFFFF,
            keyBorderWidthDp = 0.7f,
            specialKeyColor = 0xFF08090B,
            toolbarColor = 0xFF000000,
            keyTextColor = 0xFFF8FAFC,
            secondaryLabelColor = 0xFF94A3B8,
            accentColor = 0xFF10B981,
            pressedKeyColor = 0xFF1E293B,
            keyShape = KeyShapeStyle.SHARP,
            backgroundOpacity = 1.0f,
            keyOpacity = 1.0f,
            cornerRadiusDp = 9f,
            keyDepth3dDp = 2.8f,
            keyGlossIntensity = 0.22f,
            shadowIntensity = 0.46f,
            keySpacingDp = 4.5f,
            isGlassEnabled = false,
            backdropStyle = ThemeBackdropStyle.SOLID,
            isPopular = true
        ),

        // 9. Premium Obsidian (Dark 3D Glassmorphic Slate matching sample screenshot)
        KeyboardTheme(
            id = "premium_dark",
            name = "Dark Glass 3D",
            nameMy = "နက်မှောင် မက်တ် 3D",
            category = ThemeCategory.PREMIUM_DARK,
            backgroundColor = 0xFF141C2E,
            backgroundSecondaryColor = 0xFF0E1525,
            keyColor = 0xFF2D3E5C,
            keySecondaryColor = 0xFF1F2C44,
            keyBorderColor = 0x557DD3FC,
            keyBorderWidthDp = 0.9f,
            specialKeyColor = 0xFF22314C,
            toolbarColor = 0xFF141C2E,
            keyTextColor = 0xFFF4F7FF,
            secondaryLabelColor = 0xFF9FB0CC,
            accentColor = 0xFF3B82F6,
            pressedKeyColor = 0xFF60A5FA,
            keyShape = KeyShapeStyle.ROUNDED,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 0.98f,
            keyOpacity = 0.96f,
            cornerRadiusDp = 10f,
            keyDepth3dDp = 3.6f,
            keyGlossIntensity = 0.44f,
            perKeyOverrides = mapOf(
                "ENTER" to KeyDesignOverride(
                    backgroundColor = 0xFF3B82F6,
                    secondaryColor = 0xFF2563EB,
                    borderColor = 0x9993C5FD,
                    textColor = 0xFFFFFFFF,
                    glossIntensity = 0.56f
                ),
                "SHIFT" to KeyDesignOverride(
                    backgroundColor = 0xFF2563EB,
                    secondaryColor = 0xFF1D4ED8,
                    borderColor = 0x8893C5FD,
                    textColor = 0xFFFFFFFF,
                    glossIntensity = 0.50f
                )
            ),
            shadowIntensity = 0.78f,
            keySpacingDp = 4.5f,
            isGlassEnabled = true,
            backdropStyle = ThemeBackdropStyle.LINEAR_GRADIENT,
            isFeatured = true,
            isPopular = true
        ),

        // 10. 3D Retro Mechanical
        KeyboardTheme(
            id = "tactile_mech_retro",
            name = "3D Retro Mechanical",
            nameMy = "၃D စက်ခလုတ် Retro",
            category = ThemeCategory.TACTILE_3D,
            backgroundColor = 0xFF332F2B,
            backgroundSecondaryColor = 0xFF24201D,
            keyColor = 0xFFF3EFE6,
            keySecondaryColor = 0xFFD9D0BF,
            keyBorderColor = 0xFF9E9484,
            keyBorderWidthDp = 1.4f,
            specialKeyColor = 0xFFC5BAAA,
            toolbarColor = 0xFF2B2724,
            keyTextColor = 0xFF1F1B17,
            secondaryLabelColor = 0xFF78716C,
            accentColor = 0xFFEA580C,
            pressedKeyColor = 0xFFE7E0D3,
            pressedScale = 0.90f,
            keyShape = KeyShapeStyle.TACTILE_BEVEL,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 1.0f,
            keyOpacity = 1.0f,
            cornerRadiusDp = 10f,
            keyDepth3dDp = 5.0f,
            keyGlossIntensity = 0.36f,
            shadowIntensity = 0.90f,
            keySpacingDp = 5.2f,
            isGlassEnabled = false,
            backdropStyle = ThemeBackdropStyle.SOLID,
            pressAnimation = KeyPressAnimationStyle.BOUNCE_3D,
            isPopular = true
        ),

        // 11. Transparent Frosted Glass
        KeyboardTheme(
            id = "transparent_frosted_glass",
            name = "Transparent Glass",
            nameMy = "ဖန်သားကြည်အလင်းဖောက်",
            category = ThemeCategory.GLASS_CRYSTAL,
            backgroundColor = 0xFF1E293B,
            backgroundSecondaryColor = 0xFF334155,
            keyColor = 0xFFFFFFFF,
            keySecondaryColor = 0xFFE2E8F0,
            keyBorderColor = 0x66FFFFFF,
            keyBorderWidthDp = 0.9f,
            specialKeyColor = 0xFF94A3B8,
            toolbarColor = 0xFF1E293B,
            keyTextColor = 0xFFFFFFFF,
            secondaryLabelColor = 0xFFE2E8F0,
            accentColor = 0xFF38BDF8,
            pressedKeyColor = 0xFF0EA5E9,
            keyShape = KeyShapeStyle.ROUNDED,
            backgroundOpacity = 0.44f,
            keyOpacity = 0.24f,
            cornerRadiusDp = 13f,
            keyDepth3dDp = 3.0f,
            keyGlossIntensity = 0.52f,
            textEffect = TextEffectConfig(shadowRadiusDp = 2.4f, shadowAlpha = 0.7f),
            shadowIntensity = 0.48f,
            keySpacingDp = 4.8f,
            isGlassEnabled = true,
            backdropStyle = ThemeBackdropStyle.LIQUID_GLASS_3D
        ),

        // 12. Neon Blue
        KeyboardTheme(
            id = "neon_blue",
            name = "Neon Blue",
            nameMy = "နီယွန်အပြာ",
            category = ThemeCategory.NEON_CYBER,
            backgroundColor = 0xFF06122B,
            backgroundSecondaryColor = 0xFF0C2A5A,
            keyColor = 0xFF0D2149,
            keySecondaryColor = 0xFF091733,
            keyBorderColor = 0xCC38BDF8,
            keyBorderWidthDp = 1.25f,
            specialKeyColor = 0xFF0B1A3B,
            toolbarColor = 0xFF071530,
            keyTextColor = 0xFFF0F9FF,
            secondaryLabelColor = 0xFF7DD3FC,
            accentColor = 0xFF0EA5E9,
            pressedKeyColor = 0xFF0284C7,
            keyShape = KeyShapeStyle.ROUNDED,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 0.98f,
            keyOpacity = 0.92f,
            cornerRadiusDp = 11f,
            keyDepth3dDp = 3.8f,
            keyGlossIntensity = 0.44f,
            shadowIntensity = 0.78f,
            keySpacingDp = 4.5f,
            isGlassEnabled = true,
            backdropStyle = ThemeBackdropStyle.NEON_RGB,
            pressAnimation = KeyPressAnimationStyle.NEON_PULSE,
            isFeatured = true,
            isPopular = true
        ),

        // 13. Rainbow Gradient
        KeyboardTheme(
            id = "rainbow_neon",
            name = "Rainbow Gradient",
            nameMy = "သက်တံ့နီယွန်",
            category = ThemeCategory.NEON_CYBER,
            backgroundColor = 0xFF1A0933,
            backgroundSecondaryColor = 0xFF0E2A47,
            keyColor = 0xFF281748,
            keySecondaryColor = 0xFF1A2A4F,
            keyBorderColor = 0xAAF472B6,
            keyBorderWidthDp = 1.0f,
            specialKeyColor = 0xFF20103D,
            toolbarColor = 0xFF160B2B,
            keyTextColor = 0xFFFFFFFF,
            secondaryLabelColor = 0xFFF9A8D4,
            accentColor = 0xFFEC4899,
            pressedKeyColor = 0xFF8B5CF6,
            keyShape = KeyShapeStyle.SQUIRCLE,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 0.98f,
            keyOpacity = 0.90f,
            cornerRadiusDp = 9.5f,
            keyDepth3dDp = 3.6f,
            keyGlossIntensity = 0.46f,
            shadowIntensity = 0.70f,
            keySpacingDp = 4.8f,
            isGlassEnabled = true,
            backdropStyle = ThemeBackdropStyle.RAINBOW_GLOW,
            pressAnimation = KeyPressAnimationStyle.GLOW_FLASH
        ),

        // 14. Black Gaming RGB
        KeyboardTheme(
            id = "black_gaming_rgb",
            name = "Black Gaming RGB",
            nameMy = "Gaming RGB အနက်",
            category = ThemeCategory.GAMING_RGB,
            backgroundColor = 0xFF08090C,
            backgroundSecondaryColor = 0xFF14111D,
            keyColor = 0xFF171A22,
            keySecondaryColor = 0xFF101218,
            keyBorderColor = 0xBBFF006E,
            keyBorderWidthDp = 1.2f,
            specialKeyColor = 0xFF13151C,
            toolbarColor = 0xFF0B0C10,
            keyTextColor = 0xFFFFFFFF,
            secondaryLabelColor = 0xFF00F5D4,
            accentColor = 0xFFFF006E,
            pressedKeyColor = 0xFF8338EC,
            keyShape = KeyShapeStyle.HEX_GAMING,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 1.0f,
            keyOpacity = 0.95f,
            cornerRadiusDp = 9f,
            keyDepth3dDp = 4.2f,
            keyGlossIntensity = 0.40f,
            shadowIntensity = 0.82f,
            keySpacingDp = 4.6f,
            isGlassEnabled = false,
            backdropStyle = ThemeBackdropStyle.CYBERPUNK_GRID,
            pressAnimation = KeyPressAnimationStyle.NEON_PULSE,
            isPopular = true
        ),

        // 15. Purple Galaxy
        KeyboardTheme(
            id = "purple_galaxy",
            name = "Purple Galaxy",
            nameMy = "ခရမ်းရောင်ဂလက်ဆီ",
            category = ThemeCategory.GRADIENT,
            backgroundColor = 0xFF160830,
            backgroundSecondaryColor = 0xFF3B136B,
            keyColor = 0xFF311B61,
            keySecondaryColor = 0xFF211145,
            keyBorderColor = 0x66C084FC,
            keyBorderWidthDp = 0.9f,
            specialKeyColor = 0xFF25124D,
            toolbarColor = 0xFF1A0A3A,
            keyTextColor = 0xFFFAF5FF,
            secondaryLabelColor = 0xFFD8B4FE,
            accentColor = 0xFFC084FC,
            pressedKeyColor = 0xFF9333EA,
            keyShape = KeyShapeStyle.SQUIRCLE,
            backgroundOpacity = 0.98f,
            keyOpacity = 0.88f,
            cornerRadiusDp = 13f,
            keyDepth3dDp = 3.6f,
            keyGlossIntensity = 0.40f,
            shadowIntensity = 0.70f,
            keySpacingDp = 4.6f,
            isGlassEnabled = true,
            backdropStyle = ThemeBackdropStyle.GALAXY_STARS
        ),

        // 16. Sunset Amber (Refined warm terracotta & crisp cream legends)
        KeyboardTheme(
            id = "mango_sunset_grad",
            name = "Sunset Amber",
            nameMy = "နေဝင်ဆည်းဆာလိမ္မော်",
            category = ThemeCategory.GRADIENT,
            backgroundColor = 0xFF2B130B,
            backgroundSecondaryColor = 0xFF5C2111,
            keyColor = 0xFF4A1F14,
            keySecondaryColor = 0xFF36160E,
            keyBorderColor = 0x55FDBA74,
            keyBorderWidthDp = 0.85f,
            specialKeyColor = 0xFF36140C,
            toolbarColor = 0xFF271009,
            keyTextColor = 0xFFFFFBF5,
            secondaryLabelColor = 0xFFFED7AA,
            accentColor = 0xFFF97316,
            pressedKeyColor = 0xFFEA580C,
            keyShape = KeyShapeStyle.ROUNDED,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 0.99f,
            keyOpacity = 0.94f,
            cornerRadiusDp = 12f,
            keyDepth3dDp = 3.6f,
            keyGlossIntensity = 0.36f,
            shadowIntensity = 0.68f,
            keySpacingDp = 4.5f,
            isGlassEnabled = false,
            backdropStyle = ThemeBackdropStyle.LINEAR_GRADIENT
        ),

        // 17. Green Forest (Deep botanical emerald)
        KeyboardTheme(
            id = "irrawaddy_jade",
            name = "Emerald Forest",
            nameMy = "သစ်တောစိမ်း",
            category = ThemeCategory.NATURE_CALM,
            backgroundColor = 0xFF0A211B,
            backgroundSecondaryColor = 0xFF12362C,
            keyColor = 0xFF194538,
            keySecondaryColor = 0xFF12332A,
            keyBorderColor = 0x4D6EE7B7,
            keyBorderWidthDp = 0.85f,
            specialKeyColor = 0xFF102D25,
            toolbarColor = 0xFF0B241E,
            keyTextColor = 0xFFF2FFF9,
            secondaryLabelColor = 0xFF6EE7B7,
            accentColor = 0xFF10B981,
            pressedKeyColor = 0xFF059669,
            keyShape = KeyShapeStyle.ROUNDED,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 0.99f,
            keyOpacity = 0.95f,
            cornerRadiusDp = 12f,
            keyDepth3dDp = 3.6f,
            keyGlossIntensity = 0.34f,
            shadowIntensity = 0.66f,
            keySpacingDp = 4.5f,
            isGlassEnabled = false,
            backdropStyle = ThemeBackdropStyle.NATURE_BOTANICAL
        ),

        // 18. Soft Mint (Fresh ceramic sage-mint)
        KeyboardTheme(
            id = "soft_mint",
            name = "Soft Mint",
            nameMy = "ပူရှိန်းစိမ်းနု",
            category = ThemeCategory.SOFT_PASTEL,
            backgroundColor = 0xFFE3F7F0,
            backgroundSecondaryColor = 0xFFCBEEDF,
            keyColor = 0xFFFFFFFF,
            keySecondaryColor = 0xFFF0FBF7,
            keyBorderColor = 0x7734D399,
            keyBorderWidthDp = 0.85f,
            specialKeyColor = 0xFFB8ECDA,
            toolbarColor = 0xFFD9F4EA,
            keyTextColor = 0xFF053F31,
            secondaryLabelColor = 0xFF047857,
            accentColor = 0xFF059669,
            pressedKeyColor = 0xFF6EE7B7,
            keyShape = KeyShapeStyle.ROUNDED,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 0.99f,
            keyOpacity = 0.98f,
            cornerRadiusDp = 13f,
            keyDepth3dDp = 3.6f,
            keyGlossIntensity = 0.38f,
            shadowIntensity = 0.56f,
            keySpacingDp = 4.5f,
            isGlassEnabled = false,
            backdropStyle = ThemeBackdropStyle.NATURE_BOTANICAL,
            pressAnimation = KeyPressAnimationStyle.SCALE_SPRING
        ),

        // 19. Pink Dream (Refined pearl-blush pastel)
        KeyboardTheme(
            id = "pastel_pink",
            name = "Pink Dream",
            nameMy = "ပန်းနုအိပ်မက်",
            category = ThemeCategory.SOFT_PASTEL,
            backgroundColor = 0xFFFBEEF5,
            backgroundSecondaryColor = 0xFFEEE8FB,
            keyColor = 0xFFFFFFFF,
            keySecondaryColor = 0xFFFFF6FA,
            keyBorderColor = 0x77E879B9,
            keyBorderWidthDp = 0.85f,
            specialKeyColor = 0xFFF1D8F7,
            toolbarColor = 0xFFFDF3F8,
            keyTextColor = 0xFF56165C,
            secondaryLabelColor = 0xFFBE185D,
            accentColor = 0xFFDB2777,
            pressedKeyColor = 0xFFF9A8D4,
            keyShape = KeyShapeStyle.SQUIRCLE,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 0.99f,
            keyOpacity = 0.97f,
            cornerRadiusDp = 9.5f,
            keyDepth3dDp = 3.6f,
            keyGlossIntensity = 0.40f,
            shadowIntensity = 0.56f,
            keySpacingDp = 4.5f,
            isGlassEnabled = false,
            backdropStyle = ThemeBackdropStyle.FLORAL_GARDEN,
            pressAnimation = KeyPressAnimationStyle.SCALE_SPRING
        ),

        // 20. Myanmar Traditional Kanote (Velvet burgundy & burnished champagne gold)
        KeyboardTheme(
            id = "myanmar_traditional_kanote",
            name = "Myanmar Kanote",
            nameMy = "မြန်မာ့ရိုးရာကနုတ်ပန်း",
            category = ThemeCategory.MYANMAR_TRADITIONAL,
            backgroundColor = 0xFF2E0810,
            backgroundSecondaryColor = 0xFF190408,
            keyColor = 0xFF47101B,
            keySecondaryColor = 0xFF340A13,
            keyBorderColor = 0x88E5B34A,
            keyBorderWidthDp = 0.9f,
            specialKeyColor = 0xFF26070D,
            toolbarColor = 0xFF24060C,
            keyTextColor = 0xFFFFF8E1,
            secondaryLabelColor = 0xFFFCD34D,
            accentColor = 0xFFD97706,
            pressedKeyColor = 0xFF92400E,
            keyShape = KeyShapeStyle.SQUIRCLE,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 0.99f,
            keyOpacity = 0.96f,
            cornerRadiusDp = 12f,
            keyDepth3dDp = 3.8f,
            keyGlossIntensity = 0.38f,
            shadowIntensity = 0.72f,
            keySpacingDp = 4.5f,
            isGlassEnabled = false,
            backdropStyle = ThemeBackdropStyle.MYANMAR_KANOTE,
            isFeatured = true,
            isPremiumPack = true
        ),

        // 21. Luxury Royal Gold (Velvet obsidian & brushed gold hairline)
        KeyboardTheme(
            id = "black_gold",
            name = "Luxury Royal Gold",
            nameMy = "ရွှေနက်ခမ်းနား",
            category = ThemeCategory.ELEGANT_LUXURY,
            backgroundColor = 0xFF0C0A07,
            backgroundSecondaryColor = 0xFF1A160E,
            keyColor = 0xFF211C13,
            keySecondaryColor = 0xFF17130C,
            keyBorderColor = 0x88EAB308,
            keyBorderWidthDp = 0.9f,
            specialKeyColor = 0xFF17130C,
            toolbarColor = 0xFF100E09,
            keyTextColor = 0xFFFFF8DC,
            secondaryLabelColor = 0xFFFBBF24,
            accentColor = 0xFFEAB308,
            pressedKeyColor = 0xFFB45309,
            keyShape = KeyShapeStyle.ROUNDED,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 0.99f,
            keyOpacity = 0.98f,
            cornerRadiusDp = 11f,
            keyDepth3dDp = 3.8f,
            keyGlossIntensity = 0.42f,
            shadowIntensity = 0.74f,
            keySpacingDp = 4.5f,
            isGlassEnabled = true,
            backdropStyle = ThemeBackdropStyle.LUXURY_GOLD,
            isPremiumPack = true
        ),

        // 22. Rose Gold (Harmonious satin champagne-blush tray, sculpted pearl-rose keys, rich plum legends)
        KeyboardTheme(
            id = "rose_gold",
            name = "Rose Gold",
            nameMy = "နှင်းဆီရွှေရောင်",
            category = ThemeCategory.ELEGANT_LUXURY,
            backgroundColor = 0xFFEDD2D8,
            backgroundSecondaryColor = 0xFFDCBAC3,
            keyColor = 0xFFFFF6F8,
            keySecondaryColor = 0xFFF4DFE5,
            keyBorderColor = 0xBBD1939F,
            keyBorderWidthDp = 0.85f,
            specialKeyColor = 0xFFE5BEC8,
            toolbarColor = 0xFFE8CAD2,
            keyTextColor = 0xFF421826,
            secondaryLabelColor = 0xFF8C485B,
            accentColor = 0xFFC85B77,
            pressedKeyColor = 0xFFF2BBC8,
            keyShape = KeyShapeStyle.SQUIRCLE,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 0.99f,
            keyOpacity = 0.98f,
            cornerRadiusDp = 9.5f,
            keyDepth3dDp = 3.6f,
            keyGlossIntensity = 0.44f,
            shadowIntensity = 0.62f,
            keySpacingDp = 4.2f,
            isGlassEnabled = true,
            backdropStyle = ThemeBackdropStyle.LUXURY_GOLD,
            pressAnimation = KeyPressAnimationStyle.GLOW_FLASH,
            isPremiumPack = true
        ),

        // 23. Anime Moonlight Blade
        KeyboardTheme(
            id = "anime_crimson_moon",
            name = "Anime Moonlight",
            nameMy = "Anime လရောင်",
            category = ThemeCategory.ANIME,
            backgroundColor = 0xFF0E0B1A,
            backgroundSecondaryColor = 0xFF28122E,
            keyColor = 0xFF211734,
            keySecondaryColor = 0xFF171026,
            keyBorderColor = 0x77FB7185,
            keyBorderWidthDp = 0.9f,
            specialKeyColor = 0xFF180F25,
            toolbarColor = 0xFF110D1E,
            keyTextColor = 0xFFFFF5F6,
            secondaryLabelColor = 0xFFFDA4AF,
            accentColor = 0xFFFB7185,
            pressedKeyColor = 0xFFE11D48,
            keyShape = KeyShapeStyle.ROUNDED,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 0.99f,
            keyOpacity = 0.94f,
            cornerRadiusDp = 12f,
            keyDepth3dDp = 3.8f,
            keyGlossIntensity = 0.38f,
            shadowIntensity = 0.72f,
            keySpacingDp = 4.5f,
            isGlassEnabled = true,
            backdropStyle = ThemeBackdropStyle.ANIME_NIGHT
        ),

        // 24. Night High Contrast (Accessibility / Pro)
        KeyboardTheme(
            id = "pro_high_contrast_night",
            name = "High Contrast Pro",
            nameMy = "ပြတ်သားမှုမြင့် Pro",
            category = ThemeCategory.PROFESSIONAL,
            backgroundColor = 0xFF020617,
            backgroundSecondaryColor = 0xFF0F172A,
            keyColor = 0xFF1E293B,
            keySecondaryColor = 0xFF1E293B,
            keyBorderColor = 0xFFFFFFFF,
            keyBorderWidthDp = 1.25f,
            specialKeyColor = 0xFF0F172A,
            toolbarColor = 0xFF020617,
            keyTextColor = 0xFFFFFFFF,
            secondaryLabelColor = 0xFFFDE047,
            accentColor = 0xFFFACC15,
            pressedKeyColor = 0xFF334155,
            keyShape = KeyShapeStyle.SHARP,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 1.0f,
            keyOpacity = 1.0f,
            cornerRadiusDp = 8f,
            keyDepth3dDp = 3.0f,
            keyGlossIntensity = 0.16f,
            shadowIntensity = 0.45f,
            keySpacingDp = 4.5f,
            isGlassEnabled = false,
            backdropStyle = ThemeBackdropStyle.SOLID
        )
    )

    fun matchesStoreTab(theme: KeyboardTheme, tab: ThemeCategory, favoriteIds: List<String>, recentIds: List<String>): Boolean =
        when (tab) {
            ThemeCategory.ALL -> true
            ThemeCategory.FEATURED -> theme.isFeatured
            ThemeCategory.POPULAR -> theme.isPopular
            ThemeCategory.NEW -> theme.isNew
            ThemeCategory.FREE -> !theme.isPremiumPack
            ThemeCategory.PREMIUM -> theme.isPremiumPack
            ThemeCategory.FAVORITES -> favoriteIds.contains(theme.id)
            ThemeCategory.RECENTLY_USED -> recentIds.contains(theme.id)
            ThemeCategory.CUSTOM -> !theme.isBuiltIn || !theme.backgroundPhotoPath.isNullOrBlank()
            ThemeCategory.TACTILE_3D -> theme.category == ThemeCategory.TACTILE_3D ||
                theme.keyShape == KeyShapeStyle.TACTILE_BEVEL ||
                theme.keyDepth3dDp >= 3.2f
            ThemeCategory.GLASS_CRYSTAL -> theme.category == ThemeCategory.GLASS_CRYSTAL || theme.isGlassEnabled
            ThemeCategory.CUTE_PLAYFUL -> theme.category == ThemeCategory.CUTE_PLAYFUL || theme.category == ThemeCategory.SOFT_PASTEL
            ThemeCategory.PREMIUM_DARK -> theme.category == ThemeCategory.PREMIUM_DARK || theme.category == ThemeCategory.AMOLED_BLACK
            ThemeCategory.GAMING_RGB -> theme.category == ThemeCategory.GAMING_RGB || theme.category == ThemeCategory.NEON_CYBER
            ThemeCategory.NEON_CYBER -> theme.category == ThemeCategory.NEON_CYBER ||
                theme.category == ThemeCategory.GAMING_RGB ||
                theme.backdropStyle == ThemeBackdropStyle.RAINBOW_GLOW
            ThemeCategory.ELEGANT_LUXURY -> theme.category == ThemeCategory.ELEGANT_LUXURY ||
                theme.category == ThemeCategory.PROFESSIONAL ||
                theme.backdropStyle == ThemeBackdropStyle.LUXURY_GOLD
            else -> theme.category == tab
        }

    fun findById(id: String): KeyboardTheme =
        all.firstOrNull { it.id == id }
            ?: all.firstOrNull { it.id == "minimal_white" }
            ?: all.first()
}
