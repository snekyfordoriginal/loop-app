package com.codeclub.loop.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Písma aplikace. Výchozí hodnoty bere Material 3, my jen upravujeme pár stylů.
 * Tip: Vlastní font (např. z Google Fonts) přidáš do res/font a použiješ FontFamily(Font(R.font.xyz)).
 */
private val defaultTypography = Typography()

val LoopTypography = Typography(
    // Logo „Loop“ v horní liště.
    titleLarge = defaultTypography.titleLarge.copy(
        fontWeight = FontWeight.Black,
        letterSpacing = (-0.5).sp,
    ),
    // Přezdívka autora v příspěvku.
    titleSmall = defaultTypography.titleSmall.copy(
        fontWeight = FontWeight.Bold,
    ),
    // Popisek memu.
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp,
    ),
)
