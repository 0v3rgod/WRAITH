package com.spook.kalilauncher.ui

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.spook.kalilauncher.R

// ── Tipografia SPOOK ──────────────────────────────────────────────────────
val SpookFont = FontFamily.Default

/** Monoespacada do SPOOK (terminal, pacotes, relógio). */
val MonoFont = FontFamily(
    Font(R.font.mono, FontWeight.Normal),
    Font(R.font.mono_bold, FontWeight.Bold),
)

/** Fonte pixelada do SPOOK (títulos curtos, letras da grade). */
val PixelFont = FontFamily(Font(R.font.press_start_2p, FontWeight.Normal))

val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = SpookFont,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = SpookFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = SpookFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    titleLarge = TextStyle(
        fontFamily = SpookFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = SpookFont,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    labelLarge = TextStyle(
        fontFamily = SpookFont,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp
    ),
    labelMedium = TextStyle(
        fontFamily = SpookFont,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp
    )
)
