package com.phoesai.projectwaifu.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object WaifuColors {
    val OledBackground = Color(0xFF05070D)
    val MidnightSurface = Color(0xCC0B1120)
    val GlassBorderLight = Color(0x33FFFFFF)

    // Character Theme Accents
    val AlicePrimary = Color(0xFFF59E0B)     // Golden Integrity
    val AliceSecondary = Color(0xFF06B6D4)   // Cyan
    val ZeroTwoPrimary = Color(0xFFF43F5E)   // Crimson Darling
    val ZeroTwoSecondary = Color(0xFF06B6D4) // Cyan
    val MikasaPrimary = Color(0xFF06B6D4)    // Cyan Steel
    val MikasaSecondary = Color(0xFF94A3B8)  // Slate
}

/**
 * Liquid Glass Card / Panel Modifier (OLED Dark + Specular 1.dp Border)
 */
fun Modifier.liquidGlass(
    accentColor: Color = WaifuColors.AliceSecondary,
    cornerRadius: Dp = 18.dp,
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .clip(shape)
        .background(
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xD90F172A),
                    WaifuColors.MidnightSurface,
                )
            )
        )
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.65f),
                    WaifuColors.GlassBorderLight,
                    accentColor.copy(alpha = 0.2f),
                )
            ),
            shape = shape
        )
}
