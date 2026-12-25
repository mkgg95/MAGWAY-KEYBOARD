package com.magway.keyboard.ui.theme

import android.graphics.Typeface
import androidx.compose.material3.Typography
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.magway.keyboard.R
import java.io.File

/**
 * Sleek modern Myanmar sans-serif (default) for razor-sharp UI and keycap legibility.
 */
val NotoMyanmarFontFamily = FontFamily(
    Font(R.font.noto_sans_myanmar, FontWeight.Normal),
    Font(R.font.noto_sans_myanmar, FontWeight.Medium),
    Font(R.font.noto_sans_myanmar, FontWeight.SemiBold),
    Font(R.font.noto_sans_myanmar, FontWeight.Bold)
)

/**
 * Refined calligraphic Myanmar serif for a luxurious, elevated editorial look.
 */
val NotoSerifMyanmarFontFamily = FontFamily(
    Font(R.font.noto_serif_myanmar, FontWeight.Normal),
    Font(R.font.noto_serif_myanmar, FontWeight.Medium),
    Font(R.font.noto_serif_myanmar, FontWeight.SemiBold),
    Font(R.font.noto_serif_myanmar, FontWeight.Bold)
)

/**
 * Optional rounded Myanmar font (legacy Padauk style).
 */
val PadaukFontFamily = FontFamily(
    Font(R.font.padauk, FontWeight.Normal),
    Font(R.font.padauk, FontWeight.Medium),
    Font(R.font.padauk, FontWeight.SemiBold),
    Font(R.font.padauk, FontWeight.Bold)
)

/**
 * Crisp geometric Latin display font for modern headings, numerals, and brand accents.
 */
val OutfitFontFamily = FontFamily(
    Font(R.font.outfit, FontWeight.Normal),
    Font(R.font.outfit, FontWeight.Medium),
    Font(R.font.outfit, FontWeight.SemiBold),
    Font(R.font.outfit, FontWeight.Bold)
)

val PlusJakartaFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

/**
 * Provides the active keyboard & UI Myanmar font family dynamically
 * (supports Noto Sans Myanmar, Noto Serif Myanmar, Padauk, or user-imported .ttf/.otf files).
 */
val LocalKeyboardFontFamily = compositionLocalOf<FontFamily> { NotoMyanmarFontFamily }

fun resolveKeyboardFontFamily(
    fontStyle: String,
    customFontPath: String?
): FontFamily {
    return when (fontStyle) {
        "NOTO_SERIF" -> NotoSerifMyanmarFontFamily
        "PADAUK" -> PadaukFontFamily
        "CUSTOM" -> {
            if (!customFontPath.isNullOrBlank()) {
                val file = File(customFontPath)
                if (file.exists() && file.canRead() && file.length() > 1024L) {
                    val tf = runCatching { Typeface.createFromFile(file) }.getOrNull()
                    if (tf != null) return FontFamily(tf)
                }
            }
            NotoMyanmarFontFamily
        }
        else -> NotoMyanmarFontFamily
    }
}

fun buildAppTypography(fontFamily: FontFamily): Typography = Typography(
    displaySmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 23.sp,
        lineHeight = 33.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 29.sp,
        letterSpacing = (-0.15).sp
    ),
    titleLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.5.sp,
        lineHeight = 23.sp
    ),
    titleSmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 21.sp
    ),
    bodySmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelSmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp
    )
)

val AppTypography = buildAppTypography(NotoMyanmarFontFamily)
