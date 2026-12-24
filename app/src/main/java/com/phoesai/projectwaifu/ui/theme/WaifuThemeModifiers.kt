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

/**
 * Backwards-compatible aliases pointing to [WaifuThemeTokens] as the single source of truth.
 */
object WaifuColors {
    val OledBackground = WaifuThemeTokens.OledBackground
    val MidnightSurface = WaifuThemeTokens.MidnightSurfaceGlass
    val GlassBorderLight = WaifuThemeTokens.GlassBorderLight

    // Character Theme Accents
    val AlicePrimary = WaifuThemeTokens.GoldHighlight     // Golden Integrity
    val AliceSecondary = WaifuThemeTokens.CyanPrimary     // Cyan
    val ZeroTwoPrimary = WaifuThemeTokens.CrimsonPrimary  // Crimson Darling
    val ZeroTwoSecondary = WaifuThemeTokens.CyanPrimary   // Cyan
    val MikasaPrimary = WaifuThemeTokens.CyanPrimary      // Cyan Steel
    val MikasaSecondary = WaifuThemeTokens.MikasaSlate    // Slate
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
                    WaifuThemeTokens.MidnightSurfaceTop,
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
