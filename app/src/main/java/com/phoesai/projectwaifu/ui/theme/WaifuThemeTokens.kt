package com.phoesai.projectwaifu.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Project Waifu theme tokens inspired by Project_Waifu_Web:
 * - Golden Integrity: deep midnight navy grid, electric cyan (#06B6D4), amber/gold (#F59E0B) highlights.
 * - Crimson Darling: Zero Two rose/crimson (#F43F5E) neon variant.
 *
 * Designed to plug cleanly into Mika's [MikaColors] without breaking light/dark/accent support.
 */
object WaifuThemeTokens {

    // --- Shared Dark Cockpit Surfaces (no fake telemetry) ---
    val MidnightBg = Color(0xFF060B14)
    val MidnightSurface = Color(0xFF0B1324)
    val MidnightAnswer = Color(0xFF101C33)
    val MidnightGrid = Color(0x1A06B6D4)
    val MidnightGlass = Color(0xCC0B1324)

    // --- Golden Integrity (Default — Alice) ---
    val CyanPrimary = Color(0xFF06B6D4)
    val GoldHighlight = Color(0xFFF59E0B)
    val GoldBorder = Color(0x80F59E0B)
    val CyanBorder = Color(0x6606B6D4)

    // --- Crimson Darling (Zero Two) ---
    val CrimsonPrimary = Color(0xFFF43F5E)
    val CrimsonBorder = Color(0x80F43F5E)
    val CrimsonGrid = Color(0x1AF43F5E)

    // --- Mikasa (Guard / Slate) ---
    val MikasaSlate = Color(0xFFCBD5E1)

    /**
     * Golden Integrity dark palette mapped onto [MikaColors].
     */
    val GoldenIntegrityDarkColors: MikaColors = MikaColors(
        bg = MidnightBg,
        surface = MidnightSurface,
        fill = Color(0x1406B6D4),
        ink = Color(0xFFF1F5F9),
        ink2 = Color(0xFF94A3B8),
        ink3 = Color(0xFF64748B),
        inkSoft = Color(0xFFCBD5E1),
        hair = Color(0x1F06B6D4),
        edge = CyanBorder,
        accent = CyanPrimary,
        accentSoft = CyanPrimary.copy(alpha = 0x29 / 255f),
        onAccent = Color(0xFF041018),
        ok = Color(0xFF10B981),
        okSoft = Color(0x2410B981),
        warn = GoldHighlight,
        warnSolid = GoldHighlight,
        warnSoft = GoldHighlight.copy(alpha = 0x29 / 255f),
        bad = Color(0xFFF43F5E),
        badSoft = Color(0x24F43F5E),
        neutralSoft = Color(0x14FFFFFF),
        answer = MidnightAnswer,
        greySoft = Color(0x3864748B),
        glass = MidnightGlass,
        glassEdge = GoldBorder,
        cardShadow = Color.Transparent,
        floatShadow = Color(0xFF000000),
        thumb = Color(0xFFFFFFFF),
        series = listOf(CyanPrimary, GoldHighlight, Color(0xFF10B981)),
        seriesOther = Color(0xFF475569),
        grid = MidnightGrid,
        isDark = true,
    )

    /**
     * Crimson Darling dark palette (Zero Two variant) mapped onto [MikaColors].
     */
    val CrimsonDarlingDarkColors: MikaColors = GoldenIntegrityDarkColors.withAccent(
        accent = CrimsonPrimary,
        onAccent = Color(0xFFFFFFFF),
    )
}
