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
    val fontWeight: ThemeFontWeight = ThemeFontWeight.NORMAL,
    val backgroundOpacity: Float = 0.96f,
    val keyOpacity: Float = 0.88f,
    val cornerRadiusDp: Float = 12f,
    val keySizeScale: Float = 1.0f,
    val keyWidthScale: Float = 1.0f,
    val keyHeightScale: Float = 1.0f,
    val keyDepth3dDp: Float = 2.6f,
    val keyGlossIntensity: Float = 0.18f,
    val keyBackgroundImagePath: String? = null,
    val keyBgBlendMode: Boolean = false,
    val spacebarBgColor: Long? = null,
    val perKeyOverrides: Map<String, KeyDesignOverride> = emptyMap(),
    val decorations: List<ThemeDecoration> = emptyList(),
    val textEffect: TextEffectConfig = TextEffectConfig(),
    val keyboardHeightDp: Float = 256f,
    val fontSizeSp: Float = 19f,
    val shadowIntensity: Float = 0.45f,
    val keySpacingDp: Float = 4.5f,
    val isGlassEnabled: Boolean = true,
    val backdropStyle: ThemeBackdropStyle = ThemeBackdropStyle.LINEAR_GRADIENT,
    val pressAnimation: KeyPressAnimationStyle = KeyPressAnimationStyle.SCALE_SPRING,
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
        // 1. Japanese Ocean Theme (Reference: Ukiyo-e deep indigo great wave & 3D keycaps)
        KeyboardTheme(
            id = "japanese_ocean",
            name = "Japanese Ocean",
            nameMy = "ဂျပန်ပင်လယ်လှိုင်း",
            category = ThemeCategory.NATURE_CALM,
            backgroundColor = 0xFF1F2D3A,
            backgroundSecondaryColor = 0xFF111B24,
            backgroundDrawableName = "img_theme_japanese_ocean_1797855814993",
            backgroundBlurDp = 0f,
            backgroundDimAlpha = 0.14f,
            keyColor = 0xFF334A5E,
            keySecondaryColor = 0xFF1F3142,
            keyBorderColor = 0x88FAF3E0,
            keyBorderWidthDp = 1.0f,
            specialKeyColor = 0xFF202B36,
            toolbarColor = 0xFF1C2733,
            keyTextColor = 0xFFFFF8EC,
            secondaryLabelColor = 0xFFD6E4F0,
            accentColor = 0xFF6684F0,
            pressedKeyColor = 0xFF4A6FB8,
            pressedScale = 0.92f,
            keyShape = KeyShapeStyle.TACTILE_BEVEL,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 1.0f,
            keyOpacity = 0.62f,
            cornerRadiusDp = 11f,
            keyDepth3dDp = 4.6f,
            keyGlossIntensity = 0.44f,
            keyBgBlendMode = true,
            spacebarBgColor = 0xE6F6EFE2,
            perKeyOverrides = mapOf(
                "SPACE" to KeyDesignOverride(
                    backgroundColor = 0xE6F6EFE2,
                    secondaryColor = 0xDDE5DAC5,
                    borderColor = 0xFF3B526B,
                    textColor = 0xFF1E2D3D,
                    glossIntensity = 0.30f
                ),
                "ENTER" to KeyDesignOverride(
                    backgroundColor = 0xFF6684F0,
                    secondaryColor = 0xFF4665D9,
                    borderColor = 0xFFBDD0FF,
                    glossIntensity = 0.42f
                )
            ),
            decorations = listOf(
                ThemeDecoration(
                    id = "jo_wave_space",
                    stickerKey = BuiltInSticker.OCEAN_WAVE.key,
                    layer = DecorationLayer.SPACEBAR,
                    xNorm = 0.16f,
                    yNorm = 0.62f,
                    scale = 0.85f,
                    opacity = 0.72f,
                    zOrder = 1
                ),
                ThemeDecoration(
                    id = "jo_wave_corner",
                    stickerKey = BuiltInSticker.OCEAN_WAVE.key,
                    layer = DecorationLayer.BACKGROUND,
                    xNorm = 0.88f,
                    yNorm = 0.86f,
                    scale = 1.15f,
                    opacity = 0.30f,
                    zOrder = 0
                )
            ),
            textEffect = TextEffectConfig(shadowRadiusDp = 3.2f, shadowAlpha = 0.85f, outlineWidthDp = 0.55f, outlineColor = 0xCC0D1824),
            shadowIntensity = 0.86f,
            keySpacingDp = 4.4f,
            isGlassEnabled = true,
            backdropStyle = ThemeBackdropStyle.OCEAN_WAVE,
            pressAnimation = KeyPressAnimationStyle.BOUNCE_3D,
            isFeatured = true,
            isPopular = true,
            isNew = true
        ),

        // 2. Pink Cute Theme (Reference: Plush blush pink, cream 3D keycaps, bows & lace — NO copyrighted characters)
        KeyboardTheme(
            id = "pink_cute_ribbon",
            name = "Pink Cute",
            nameMy = "ပန်းရောင်ချစ်စရာ",
            category = ThemeCategory.CUTE_PLAYFUL,
            backgroundColor = 0xFFFADAE6,
            backgroundSecondaryColor = 0xFFF4C0D4,
            backgroundDrawableName = "img_theme_pink_cute_1797855811102",
            backgroundBlurDp = 0f,
            backgroundDimAlpha = 0.0f,
            keyColor = 0xFFFFFAF7,
            keySecondaryColor = 0xFFFCEEEF,
            keyBorderColor = 0xCCF4A8C2,
            keyBorderWidthDp = 1.0f,
            specialKeyColor = 0xFFF7B8CE,
            toolbarColor = 0xFFFBD5E3,
            keyTextColor = 0xFF7A3550,
            secondaryLabelColor = 0xFFB55E7F,
            accentColor = 0xFFF06D9D,
            pressedKeyColor = 0xFFF9B8CF,
            pressedScale = 0.92f,
            keyShape = KeyShapeStyle.CUTE_CLOUD,
            fontWeight = ThemeFontWeight.MEDIUM,
            backgroundOpacity = 1.0f,
            keyOpacity = 0.97f,
            cornerRadiusDp = 15f,
            keyDepth3dDp = 4.0f,
            keyGlossIntensity = 0.42f,
            spacebarBgColor = 0xFFFFF1F6,
            perKeyOverrides = mapOf(
                "SPACE" to KeyDesignOverride(
                    backgroundColor = 0xFFFFF0F5,
                    secondaryColor = 0xFFFAD4E2,
                    borderColor = 0xFFF08FB3,
                    textColor = 0xFF7A3550,
                    glossIntensity = 0.30f
                ),
                "ENTER" to KeyDesignOverride(
                    backgroundColor = 0xFFF06D9D,
                    secondaryColor = 0xFFDE4E83,
                    borderColor = 0xFFFFD6E5
                )
            ),
            decorations = listOf(
                ThemeDecoration(id = "pc_bow_1", stickerKey = BuiltInSticker.PINK_BOW.key, layer = DecorationLayer.OVER_KEYS, xNorm = 0.19f, yNorm = 0.07f, scale = 0.72f, zOrder = 2),
                ThemeDecoration(id = "pc_bow_2", stickerKey = BuiltInSticker.PINK_BOW.key, layer = DecorationLayer.OVER_KEYS, xNorm = 0.50f, yNorm = 0.07f, scale = 0.72f, zOrder = 3),
                ThemeDecoration(id = "pc_bow_3", stickerKey = BuiltInSticker.PINK_BOW.key, layer = DecorationLayer.OVER_KEYS, xNorm = 0.81f, yNorm = 0.07f, scale = 0.72f, zOrder = 4),
                ThemeDecoration(id = "pc_lace", stickerKey = BuiltInSticker.LACE_TRIM.key, layer = DecorationLayer.SPACEBAR, xNorm = 0.50f, yNorm = 0.16f, scale = 1.95f, opacity = 0.92f, zOrder = 1),
                ThemeDecoration(id = "pc_paw_l", stickerKey = BuiltInSticker.CUTE_PAW.key, layer = DecorationLayer.OVER_KEYS, xNorm = 0.06f, yNorm = 0.62f, scale = 0.62f, rotationDeg = -10f, zOrder = 5),
                ThemeDecoration(id = "pc_sakura_r", stickerKey = BuiltInSticker.SAKURA_BLOSSOM.key, layer = DecorationLayer.OVER_KEYS, xNorm = 0.94f, yNorm = 0.62f, scale = 0.62f, zOrder = 6)
            ),
            textEffect = TextEffectConfig(shadowRadiusDp = 0.8f, shadowAlpha = 0.18f),
            shadowIntensity = 0.68f,
            keySpacingDp = 4.8f,
            isGlassEnabled = false,
            backdropStyle = ThemeBackdropStyle.CUTE_PASTEL,
            pressAnimation = KeyPressAnimationStyle.BOUNCE_3D,
            isFeatured = true,
            isPopular = true,
            isNew = true
        ),

        // 3. Kuromi-inspired Cute Theme (Reference: Matte charcoal, dark slate keys, lavender/pink bows & charms — 100% original!)
        KeyboardTheme(
            id = "kuromi_inspired_cute",
            name = "Midnight Ribbon Cute",
            nameMy = "ခရမ်းနက်ချစ်စရာ",
            category = ThemeCategory.CUTE_PLAYFUL,
            backgroundColor = 0xFF19191E,
            backgroundSecondaryColor = 0xFF101014,
            backgroundDrawableName = "img_theme_kuromi_inspired_1797855814452",
            backgroundBlurDp = 0f,
            backgroundDimAlpha = 0.05f,
            keyColor = 0xFF47474F,
            keySecondaryColor = 0xFF36363D,
            keyBorderColor = 0x77C4B5FD,
            keyBorderWidthDp = 0.9f,
            specialKeyColor = 0xFF28282E,
            toolbarColor = 0xFF16161B,
            keyTextColor = 0xFFF8F4FF,
            secondaryLabelColor = 0xFFD8B4FE,
            accentColor = 0xFFA78BFA,
            pressedKeyColor = 0xFF7C3AED,
            pressedScale = 0.92f,
            keyShape = KeyShapeStyle.SQUIRCLE,
            fontWeight = ThemeFontWeight.MEDIUM,
            backgroundOpacity = 1.0f,
            keyOpacity = 0.96f,
            cornerRadiusDp = 13f,
            keyDepth3dDp = 4.0f,
            keyGlossIntensity = 0.36f,
            perKeyOverrides = mapOf(
                "SPACE" to KeyDesignOverride(
                    backgroundColor = 0xFF4A4754,
                    secondaryColor = 0xFF35323E,
                    borderColor = 0xAAF9A8D4,
                    glossIntensity = 0.24f
                ),
                "ENTER" to KeyDesignOverride(
                    backgroundColor = 0xFFA78BFA,
                    secondaryColor = 0xFF7C3AED,
                    borderColor = 0xFFF9A8D4
                )
            ),
            decorations = listOf(
                ThemeDecoration(id = "km_bow_space", stickerKey = BuiltInSticker.PINK_BOW.key, layer = DecorationLayer.SPACEBAR, xNorm = 0.50f, yNorm = 0.50f, scale = 0.95f, opacity = 0.90f, zOrder = 2),
                ThemeDecoration(id = "km_bow_top", stickerKey = BuiltInSticker.LAVENDER_BOW.key, layer = DecorationLayer.OVER_KEYS, xNorm = 0.91f, yNorm = 0.08f, scale = 0.72f, rotationDeg = 12f, zOrder = 3),
                ThemeDecoration(id = "km_moon", stickerKey = BuiltInSticker.CRESCENT_MOON.key, layer = DecorationLayer.OVER_KEYS, xNorm = 0.07f, yNorm = 0.10f, scale = 0.66f, rotationDeg = -14f, zOrder = 4),
                ThemeDecoration(id = "km_star_1", stickerKey = BuiltInSticker.SPARKLE_STAR.key, layer = DecorationLayer.OVER_KEYS, xNorm = 0.28f, yNorm = 0.42f, scale = 0.48f, zOrder = 5),
                ThemeDecoration(id = "km_heart_r", stickerKey = BuiltInSticker.PASTEL_HEART.key, layer = DecorationLayer.OVER_KEYS, xNorm = 0.72f, yNorm = 0.40f, scale = 0.50f, rotationDeg = 10f, zOrder = 6),
                ThemeDecoration(id = "km_gem_l", stickerKey = BuiltInSticker.GOTHIC_DIAMOND.key, layer = DecorationLayer.OVER_KEYS, xNorm = 0.06f, yNorm = 0.64f, scale = 0.56f, zOrder = 7),
                ThemeDecoration(id = "km_bow_r", stickerKey = BuiltInSticker.LAVENDER_BOW.key, layer = DecorationLayer.OVER_KEYS, xNorm = 0.94f, yNorm = 0.64f, scale = 0.58f, rotationDeg = -8f, zOrder = 8)
            ),
            textEffect = TextEffectConfig(shadowRadiusDp = 1.6f, shadowAlpha = 0.55f),
            shadowIntensity = 0.78f,
            keySpacingDp = 4.8f,
            isGlassEnabled = false,
            backdropStyle = ThemeBackdropStyle.GALAXY_STARS,
            pressAnimation = KeyPressAnimationStyle.NEON_PULSE,
            isFeatured = true,
            isPopular = true,
            isNew = true
        ),

        // 4. Pink 3D Theme (Reference: Glossy radial blush-pink glowing keycaps, rose top/bottom rows, bows)
        KeyboardTheme(
            id = "pink_3d_gloss",
            name = "Pink 3D",
            nameMy = "ပန်းရောင် ၃D",
            category = ThemeCategory.TACTILE_3D,
            backgroundColor = 0xFFFFE5EE,
            backgroundSecondaryColor = 0xFFF9C5D7,
            backgroundDrawableName = "img_theme_pink_3d_1797855814873",
            backgroundBlurDp = 0f,
            backgroundDimAlpha = 0.02f,
            keyColor = 0xFFFFF7FA,
            keySecondaryColor = 0xFFFFC9DC,
            keyBorderColor = 0xFF6B3A47,
            keyBorderWidthDp = 1.25f,
            specialKeyColor = 0xFFF48FB1,
            toolbarColor = 0xFFFCD6E3,
            keyTextColor = 0xFF542333,
            secondaryLabelColor = 0xFF9C4B65,
            accentColor = 0xFFEC5B8E,
            pressedKeyColor = 0xFFF8A5C2,
            pressedScale = 0.90f,
            keyShape = KeyShapeStyle.TACTILE_BEVEL,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 1.0f,
            keyOpacity = 0.99f,
            cornerRadiusDp = 14f,
            keyDepth3dDp = 4.8f,
            keyGlossIntensity = 0.68f,
            perKeyOverrides = mapOf(
                "SPACE" to KeyDesignOverride(
                    backgroundColor = 0xFFF797B8,
                    secondaryColor = 0xFFEC729C,
                    borderColor = 0xFF6B3A47,
                    borderWidthDp = 1.3f,
                    glossIntensity = 0.50f
                ),
                "ENTER" to KeyDesignOverride(
                    backgroundColor = 0xFFEC5B8E,
                    secondaryColor = 0xFFD93F77,
                    borderColor = 0xFF6B3A47,
                    borderWidthDp = 1.3f,
                    glossIntensity = 0.55f
                ),
                "SHIFT" to KeyDesignOverride(
                    backgroundColor = 0xFFFFF0F5,
                    secondaryColor = 0xFFFFD1E0,
                    borderColor = 0xFF6B3A47
                ),
                "BACKSPACE" to KeyDesignOverride(
                    backgroundColor = 0xFFFFF0F5,
                    secondaryColor = 0xFFFFD1E0,
                    borderColor = 0xFF6B3A47
                )
            ),
            decorations = listOf(
                ThemeDecoration(id = "p3d_bow_l", stickerKey = BuiltInSticker.PINK_BOW.key, layer = DecorationLayer.OVER_KEYS, xNorm = 0.10f, yNorm = 0.19f, scale = 0.54f, zOrder = 1),
                ThemeDecoration(id = "p3d_bow_c", stickerKey = BuiltInSticker.PINK_BOW.key, layer = DecorationLayer.OVER_KEYS, xNorm = 0.50f, yNorm = 0.19f, scale = 0.54f, zOrder = 2),
                ThemeDecoration(id = "p3d_bow_r", stickerKey = BuiltInSticker.PINK_BOW.key, layer = DecorationLayer.OVER_KEYS, xNorm = 0.90f, yNorm = 0.19f, scale = 0.54f, zOrder = 3),
                ThemeDecoration(id = "p3d_sp_1", stickerKey = BuiltInSticker.PINK_BOW.key, layer = DecorationLayer.SPACEBAR, xNorm = 0.14f, yNorm = 0.14f, scale = 0.55f, zOrder = 4),
                ThemeDecoration(id = "p3d_sp_2", stickerKey = BuiltInSticker.PINK_BOW.key, layer = DecorationLayer.SPACEBAR, xNorm = 0.86f, yNorm = 0.86f, scale = 0.55f, zOrder = 5),
                ThemeDecoration(id = "p3d_heart_l", stickerKey = BuiltInSticker.PASTEL_HEART.key, layer = DecorationLayer.OVER_KEYS, xNorm = 0.06f, yNorm = 0.64f, scale = 0.50f, zOrder = 6),
                ThemeDecoration(id = "p3d_star_r", stickerKey = BuiltInSticker.SPARKLE_STAR.key, layer = DecorationLayer.OVER_KEYS, xNorm = 0.94f, yNorm = 0.64f, scale = 0.50f, zOrder = 7)
            ),
            textEffect = TextEffectConfig(shadowRadiusDp = 1.0f, shadowAlpha = 0.22f),
            shadowIntensity = 0.88f,
            keySpacingDp = 4.8f,
            isGlassEnabled = true,
            backdropStyle = ThemeBackdropStyle.LIQUID_GLASS_3D,
            pressAnimation = KeyPressAnimationStyle.BOUNCE_3D,
            isFeatured = true,
            isPopular = true,
            isNew = true
        ),

        // 5. Ice Cloud 3D (Reference: Puffy frost-blue embossed 3D jelly keycaps with luminous press glow)
        KeyboardTheme(
            id = "liquid_3d_glass",
            name = "Ice Cloud 3D",
            nameMy = "မိုးပြာ ၃D ဖောင်းကြွ",
            category = ThemeCategory.GLASS_CRYSTAL,
            backgroundColor = 0xFFDAE8FF,
            backgroundSecondaryColor = 0xFFC2D7FF,
            keyColor = 0xFFF5F9FF,
            keySecondaryColor = 0xFFCBDDFE,
            keyBorderColor = 0xCC90B2F5,
            keyBorderWidthDp = 1.25f,
            specialKeyColor = 0xFFD9E6FF,
            toolbarColor = 0xFFE6F0FF,
            keyTextColor = 0xFF1E3158,
            secondaryLabelColor = 0xFF5673AD,
            accentColor = 0xFF4F8DF9,
            pressedKeyColor = 0xFF7CE8FF,
            pressedScale = 0.90f,
            keyShape = KeyShapeStyle.CUTE_CLOUD,
            fontWeight = ThemeFontWeight.SEMIBOLD,
            backgroundOpacity = 0.98f,
            keyOpacity = 0.96f,
            cornerRadiusDp = 15f,
            keyDepth3dDp = 4.8f,
            keyGlossIntensity = 0.68f,
            perKeyOverrides = mapOf(
                "SPACE" to KeyDesignOverride(
                    backgroundColor = 0xFFD7E5FF,
                    secondaryColor = 0xFFAAC4FB,
                    borderColor = 0xFF8AAEF2,
                    textColor = 0xFF1E3158,
                    glossIntensity = 0.62f
                ),
                "ENTER" to KeyDesignOverride(
                    backgroundColor = 0xFF78ACFF,
                    secondaryColor = 0xFF4B82EA,
                    borderColor = 0xFFD6E7FF,
                    textColor = 0xFFFFFFFF,
                    glossIntensity = 0.70f
                ),
                "SHIFT" to KeyDesignOverride(
                    backgroundColor = 0xFFE8F4FF,
                    secondaryColor = 0xFFBFE0FF,
                    borderColor = 0xFF9AC5F8
                ),
                "BACKSPACE" to KeyDesignOverride(
                    backgroundColor = 0xFFEBF6FF,
                    secondaryColor = 0xFFC6E2FF,
                    borderColor = 0xFF9FC8FA
                )
            ),
            textEffect = TextEffectConfig(shadowRadiusDp = 1.0f, shadowAlpha = 0.16f),
            shadowIntensity = 0.86f,
            keySpacingDp = 4.8f,
            isGlassEnabled = true,
            backdropStyle = ThemeBackdropStyle.LIQUID_GLASS_3D,
            pressAnimation = KeyPressAnimationStyle.GLOW_FLASH,
            isFeatured = true,
            isPopular = true,
            isNew = true
        ),

        // 6. Minimal White (Default fallback ID preserved!)
        KeyboardTheme(
            id = "minimal_white",
            name = "Minimal White",
            nameMy = "အဖြူရောင်ရိုးရှင်း",
            category = ThemeCategory.MINIMAL_CLEAN,
            backgroundColor = 0xFFF1F5F9,
            backgroundSecondaryColor = 0xFFE2E8F0,
            keyColor = 0xFFFFFFFF,
            keySecondaryColor = 0xFFF8FAFC,
            keyBorderColor = 0xFFCBD5E1,
            keyBorderWidthDp = 0.8f,
            specialKeyColor = 0xFFE2E8F0,
            toolbarColor = 0xFFF8FAFC,
            keyTextColor = 0xFF0F172A,
            secondaryLabelColor = 0xFF64748B,
            accentColor = 0xFF2563EB,
            pressedKeyColor = 0xFFDBEAFE,
            keyShape = KeyShapeStyle.ROUNDED,
            backgroundOpacity = 1.0f,
            keyOpacity = 1.0f,
            cornerRadiusDp = 10f,
            keyDepth3dDp = 3.4f,
            keyGlossIntensity = 0.34f,
            shadowIntensity = 0.56f,
            keySpacingDp = 4.5f,
            isGlassEnabled = false,
            backdropStyle = ThemeBackdropStyle.SOLID,
            isPopular = true
        ),

        // 7. Classic Gray
        KeyboardTheme(
            id = "classic_gray",
            name = "Classic Gray",
            nameMy = "မီးခိုးရောင်ရိုးရာ",
            category = ThemeCategory.MINIMAL_CLEAN,
            backgroundColor = 0xFFD4DBE4,
            backgroundSecondaryColor = 0xFFC1C9D6,
            keyColor = 0xFFFAFAFC,
            keySecondaryColor = 0xFFEEF1F5,
            keyBorderColor = 0xFFA7B3C4,
            keyBorderWidthDp = 0.9f,
            specialKeyColor = 0xFFB0BAC9,
            toolbarColor = 0xFFCCD4DF,
            keyTextColor = 0xFF1F2937,
            secondaryLabelColor = 0xFF4B5563,
            accentColor = 0xFF0F766E,
            pressedKeyColor = 0xFFCCFBF1,
            keyShape = KeyShapeStyle.SHARP,
            fontWeight = ThemeFontWeight.NORMAL,
            backgroundOpacity = 1.0f,
            keyOpacity = 1.0f,
            cornerRadiusDp = 8f,
            keyDepth3dDp = 3.4f,
            keyGlossIntensity = 0.28f,
            shadowIntensity = 0.56f,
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

        // 9. Premium Obsidian
        KeyboardTheme(
            id = "premium_dark",
            name = "Premium Obsidian",
            nameMy = "Obsidian အနက်ရင့်",
            category = ThemeCategory.PREMIUM_DARK,
            backgroundColor = 0xFF141821,
            backgroundSecondaryColor = 0xFF1E2433,
            keyColor = 0xFF283145,
            keySecondaryColor = 0xFF1F2737,
            keyBorderColor = 0x3394A3B8,
            keyBorderWidthDp = 0.9f,
            specialKeyColor = 0xFF1B2230,
            toolbarColor = 0xFF171C27,
            keyTextColor = 0xFFF8FAFC,
            secondaryLabelColor = 0xFF94A3B8,
            accentColor = 0xFF3B82F6,
            pressedKeyColor = 0xFF3B82F6,
            keyShape = KeyShapeStyle.ROUNDED,
            backgroundOpacity = 1.0f,
            keyOpacity = 0.98f,
            cornerRadiusDp = 11f,
            keyDepth3dDp = 3.8f,
            keyGlossIntensity = 0.34f,
            shadowIntensity = 0.72f,
            keySpacingDp = 4.5f,
            isGlassEnabled = false,
            backdropStyle = ThemeBackdropStyle.LINEAR_GRADIENT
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
            keyShape = KeyShapeStyle.PILL,
            fontWeight = ThemeFontWeight.MEDIUM,
            backgroundOpacity = 0.98f,
            keyOpacity = 0.88f,
            cornerRadiusDp = 16f,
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

        // 16. Sunset Orange
        KeyboardTheme(
            id = "mango_sunset_grad",
            name = "Sunset Orange",
            nameMy = "နေဝင်ဆည်းဆာလိမ္မော်",
            category = ThemeCategory.GRADIENT,
            backgroundColor = 0xFF451A03,
            backgroundSecondaryColor = 0xFF9A3412,
            keyColor = 0xFF7C2D12,
            keySecondaryColor = 0xFF5C1E0B,
            keyBorderColor = 0x66FDBA74,
            keyBorderWidthDp = 0.9f,
            specialKeyColor = 0xFF571C0B,
            toolbarColor = 0xFF431407,
            keyTextColor = 0xFFFFF7ED,
            secondaryLabelColor = 0xFFFED7AA,
            accentColor = 0xFFF97316,
            pressedKeyColor = 0xFFEA580C,
            keyShape = KeyShapeStyle.ROUNDED,
            backgroundOpacity = 0.98f,
            keyOpacity = 0.92f,
            cornerRadiusDp = 13f,
            keyDepth3dDp = 3.6f,
            keyGlossIntensity = 0.38f,
            shadowIntensity = 0.68f,
            keySpacingDp = 4.5f,
            isGlassEnabled = false,
            backdropStyle = ThemeBackdropStyle.LINEAR_GRADIENT
        ),

        // 17. Green Forest
        KeyboardTheme(
            id = "irrawaddy_jade",
            name = "Green Forest",
            nameMy = "သစ်တောစိမ်း",
            category = ThemeCategory.NATURE_CALM,
            backgroundColor = 0xFF0A261E,
            backgroundSecondaryColor = 0xFF144234,
            keyColor = 0xFF1E5242,
            keySecondaryColor = 0xFF153D31,
            keyBorderColor = 0x556EE7B7,
            keyBorderWidthDp = 0.9f,
            specialKeyColor = 0xFF123329,
            toolbarColor = 0xFF0D2E24,
            keyTextColor = 0xFFECFDF5,
            secondaryLabelColor = 0xFF6EE7B7,
            accentColor = 0xFF10B981,
            pressedKeyColor = 0xFF059669,
            keyShape = KeyShapeStyle.ROUNDED,
            backgroundOpacity = 0.98f,
            keyOpacity = 0.92f,
            cornerRadiusDp = 12f,
            keyDepth3dDp = 3.6f,
            keyGlossIntensity = 0.36f,
            shadowIntensity = 0.66f,
            keySpacingDp = 4.6f,
            isGlassEnabled = false,
            backdropStyle = ThemeBackdropStyle.NATURE_BOTANICAL
        ),

        // 18. Soft Mint
        KeyboardTheme(
            id = "soft_mint",
            name = "Soft Mint",
            nameMy = "ပူရှိန်းစိမ်းနု",
            category = ThemeCategory.SOFT_PASTEL,
            backgroundColor = 0xFFDFFAF0,
            backgroundSecondaryColor = 0xFFC2F5E3,
            keyColor = 0xFFFFFFFF,
            keySecondaryColor = 0xFFECFCF6,
            keyBorderColor = 0x8834D399,
            keyBorderWidthDp = 0.9f,
            specialKeyColor = 0xFFA7F3D0,
            toolbarColor = 0xFFD1FAE5,
            keyTextColor = 0xFF064E3B,
            secondaryLabelColor = 0xFF059669,
            accentColor = 0xFF10B981,
            pressedKeyColor = 0xFF6EE7B7,
            keyShape = KeyShapeStyle.ROUNDED,
            fontWeight = ThemeFontWeight.MEDIUM,
            backgroundOpacity = 0.98f,
            keyOpacity = 0.96f,
            cornerRadiusDp = 14f,
            keyDepth3dDp = 3.8f,
            keyGlossIntensity = 0.42f,
            shadowIntensity = 0.58f,
            keySpacingDp = 4.5f,
            isGlassEnabled = false,
            backdropStyle = ThemeBackdropStyle.NATURE_BOTANICAL,
            pressAnimation = KeyPressAnimationStyle.SCALE_SPRING
        ),

        // 19. Pink Dream (kept for existing preference IDs & tests)
        KeyboardTheme(
            id = "pastel_pink",
            name = "Pink Dream",
            nameMy = "ပန်းနုအိပ်မက်",
            category = ThemeCategory.SOFT_PASTEL,
            backgroundColor = 0xFFFCE7F3,
            backgroundSecondaryColor = 0xFFEDE9FE,
            keyColor = 0xFFFFFFFF,
            keySecondaryColor = 0xFFFFF5FA,
            keyBorderColor = 0x88F472B6,
            keyBorderWidthDp = 0.9f,
            specialKeyColor = 0xFFF5D0FE,
            toolbarColor = 0xFFFDF2F8,
            keyTextColor = 0xFF701A75,
            secondaryLabelColor = 0xFFDB2777,
            accentColor = 0xFFEC4899,
            pressedKeyColor = 0xFFF9A8D4,
            keyShape = KeyShapeStyle.PILL,
            fontWeight = ThemeFontWeight.MEDIUM,
            backgroundOpacity = 0.98f,
            keyOpacity = 0.95f,
            cornerRadiusDp = 16f,
            keyDepth3dDp = 3.8f,
            keyGlossIntensity = 0.44f,
            shadowIntensity = 0.58f,
            keySpacingDp = 4.6f,
            isGlassEnabled = false,
            backdropStyle = ThemeBackdropStyle.FLORAL_GARDEN,
            pressAnimation = KeyPressAnimationStyle.SCALE_SPRING
        ),

        // 20. Myanmar Traditional Kanote
        KeyboardTheme(
            id = "myanmar_traditional_kanote",
            name = "Myanmar Traditional Kanote",
            nameMy = "မြန်မာ့ရိုးရာကနုတ်ပန်း",
            category = ThemeCategory.MYANMAR_TRADITIONAL,
            backgroundColor = 0xFF3A0A12,
            backgroundSecondaryColor = 0xFF1F050A,
            keyColor = 0xFF52121D,
            keySecondaryColor = 0xFF3D0C14,
            keyBorderColor = 0xAAFBBF24,
            keyBorderWidthDp = 1.0f,
            specialKeyColor = 0xFF2E080F,
            toolbarColor = 0xFF2B070D,
            keyTextColor = 0xFFFEF3C7,
            secondaryLabelColor = 0xFFFBBF24,
            accentColor = 0xFFD97706,
            pressedKeyColor = 0xFF92400E,
            keyShape = KeyShapeStyle.SQUIRCLE,
            fontWeight = ThemeFontWeight.MEDIUM,
            backgroundOpacity = 0.99f,
            keyOpacity = 0.94f,
            cornerRadiusDp = 12f,
            keyDepth3dDp = 3.8f,
            keyGlossIntensity = 0.40f,
            shadowIntensity = 0.72f,
            keySpacingDp = 4.5f,
            isGlassEnabled = false,
            backdropStyle = ThemeBackdropStyle.MYANMAR_KANOTE,
            isFeatured = true,
            isPremiumPack = true
        ),

        // 21. Luxury Royal Gold
        KeyboardTheme(
            id = "black_gold",
            name = "Luxury Royal Gold",
            nameMy = "ရွှေနက်ခမ်းနား",
            category = ThemeCategory.ELEGANT_LUXURY,
            backgroundColor = 0xFF0E0C08,
            backgroundSecondaryColor = 0xFF1E1910,
            keyColor = 0xFF241E14,
            keySecondaryColor = 0xFF19140C,
            keyBorderColor = 0x99F59E0B,
            keyBorderWidthDp = 0.95f,
            specialKeyColor = 0xFF1C170F,
            toolbarColor = 0xFF120F0A,
            keyTextColor = 0xFFFEF3C7,
            secondaryLabelColor = 0xFFF59E0B,
            accentColor = 0xFFF59E0B,
            pressedKeyColor = 0xFFB45309,
            keyShape = KeyShapeStyle.ROUNDED,
            fontWeight = ThemeFontWeight.MEDIUM,
            backgroundOpacity = 0.99f,
            keyOpacity = 0.96f,
            cornerRadiusDp = 11f,
            keyDepth3dDp = 4.0f,
            keyGlossIntensity = 0.44f,
            shadowIntensity = 0.76f,
            keySpacingDp = 4.5f,
            isGlassEnabled = true,
            backdropStyle = ThemeBackdropStyle.LUXURY_GOLD,
            isPremiumPack = true
        ),

        // 22. Rose Gold
        KeyboardTheme(
            id = "rose_gold",
            name = "Rose Gold",
            nameMy = "နှင်းဆီရွှေရောင်",
            category = ThemeCategory.ELEGANT_LUXURY,
            backgroundColor = 0xFF3B1F26,
            backgroundSecondaryColor = 0xFF5C2E38,
            keyColor = 0xFFFFF5F6,
            keySecondaryColor = 0xFFFCE7EA,
            keyBorderColor = 0xCCE5A99C,
            keyBorderWidthDp = 1.0f,
            specialKeyColor = 0xFFF4D0D5,
            toolbarColor = 0xFF4A252E,
            keyTextColor = 0xFF4A1C26,
            secondaryLabelColor = 0xFFB76E79,
            accentColor = 0xFFD9778A,
            pressedKeyColor = 0xFFE5A99C,
            keyShape = KeyShapeStyle.SQUIRCLE,
            fontWeight = ThemeFontWeight.MEDIUM,
            backgroundOpacity = 0.98f,
            keyOpacity = 0.96f,
            cornerRadiusDp = 13f,
            keyDepth3dDp = 4.0f,
            keyGlossIntensity = 0.48f,
            shadowIntensity = 0.68f,
            keySpacingDp = 4.5f,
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
            backgroundSecondaryColor = 0xFF2B1230,
            keyColor = 0xFF231836,
            keySecondaryColor = 0xFF1A1129,
            keyBorderColor = 0x88FB7185,
            keyBorderWidthDp = 0.95f,
            specialKeyColor = 0xFF191026,
            toolbarColor = 0xFF120D1F,
            keyTextColor = 0xFFFFF1F2,
            secondaryLabelColor = 0xFFFDA4AF,
            accentColor = 0xFFFB7185,
            pressedKeyColor = 0xFFE11D48,
            keyShape = KeyShapeStyle.ROUNDED,
            fontWeight = ThemeFontWeight.MEDIUM,
            backgroundOpacity = 0.98f,
            keyOpacity = 0.90f,
            cornerRadiusDp = 12f,
            keyDepth3dDp = 3.8f,
            keyGlossIntensity = 0.40f,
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
