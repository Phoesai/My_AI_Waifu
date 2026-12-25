package com.phoesai.projectwaifu.ui.theme

import androidx.compose.ui.graphics.Color
import com.phoesai.projectwaifu.persona.WaifuPersona

/**
 * Single source of truth for Project Waifu OLED dark theme tokens:
 * - OLED True Black base: `#05070D`
 * - Alice (Golden Integrity): `#F59E0B` gold / `#06B6D4` cyan
 * - Zero Two (Crimson Darling): `#F43F5E` crimson / `#06B6D4` cyan
 * - Mikasa (Cyan Steel): `#06B6D4` cyan / `#94A3B8` slate
 *
 * Designed to plug cleanly into Mika's [MikaColors] without breaking light/dark/accent support.
 */
object WaifuThemeTokens {

    // --- Shared OLED Dark Cockpit Surfaces (no fake telemetry) ---
    val OledBackground = Color(0xFF05070D)
    val MidnightBg = OledBackground
    val MidnightSurface = Color(0xFF0B1120)
    val MidnightSurfaceGlass = Color(0xCC0B1120)
    val MidnightSurfaceTop = Color(0xD90F172A)
    val MidnightAnswer = Color(0xFF101C33)
    val MidnightGrid = Color(0x1A06B6D4)
    val MidnightGlass = MidnightSurfaceGlass
    val GlassBorderLight = Color(0x33FFFFFF)

    // --- Shared Electric Accents ---
    val CyanPrimary = Color(0xFF06B6D4)
    val CyanBorder = Color(0x6606B6D4)

    // --- Alice (Golden Integrity: Gold / Cyan) ---
    val GoldHighlight = Color(0xFFF59E0B)
    val GoldBorder = Color(0x80F59E0B)

    // --- Zero Two (Crimson Darling: Crimson / Cyan) ---
    val CrimsonPrimary = Color(0xFFF43F5E)
    val CrimsonBorder = Color(0x80F43F5E)
    val CrimsonGrid = Color(0x1AF43F5E)

    // --- Mikasa (Cyan Steel: Cyan / Slate) ---
    val MikasaSlate = Color(0xFF94A3B8)
    val MikasaBorder = Color(0x8094A3B8)

    /**
     * Alice — Golden Integrity dark palette (`#F59E0B` gold / `#06B6D4` cyan) mapped onto [MikaColors].
     */
    val GoldenIntegrityDarkColors: MikaColors = MikaColors(
        bg = OledBackground,
        surface = MidnightSurface,
        fill = Color(0x1406B6D4),
        ink = Color(0xFFF1F5F9),
        ink2 = MikasaSlate,
        ink3 = Color(0xFF64748B),
        inkSoft = Color(0xFFCBD5E1),
        hair = Color(0x1F06B6D4),
        edge = CyanBorder,
        accent = GoldHighlight,
        accentSoft = GoldHighlight.copy(alpha = 0x29 / 255f),
        onAccent = Color(0xFF041018),
        ok = Color(0xFF10B981),
        okSoft = Color(0x2410B981),
        warn = GoldHighlight,
        warnSolid = GoldHighlight,
        warnSoft = GoldHighlight.copy(alpha = 0x29 / 255f),
        bad = CrimsonPrimary,
        badSoft = Color(0x24F43F5E),
        neutralSoft = Color(0x14FFFFFF),
        answer = MidnightAnswer,
        greySoft = Color(0x3864748B),
        glass = MidnightGlass,
        glassEdge = GoldBorder,
        cardShadow = Color.Transparent,
        floatShadow = Color(0xFF000000),
        thumb = Color(0xFFFFFFFF),
        series = listOf(GoldHighlight, CyanPrimary, Color(0xFF10B981)),
        seriesOther = Color(0xFF475569),
        grid = MidnightGrid,
        isDark = true,
    )

    /**
     * Zero Two — Crimson Darling dark palette (`#F43F5E` crimson / `#06B6D4` cyan) mapped onto [MikaColors].
     */
    val CrimsonDarlingDarkColors: MikaColors = MikaColors(
        bg = OledBackground,
        surface = MidnightSurface,
        fill = Color(0x1406B6D4),
        ink = Color(0xFFF1F5F9),
        ink2 = MikasaSlate,
        ink3 = Color(0xFF64748B),
        inkSoft = Color(0xFFCBD5E1),
        hair = Color(0x1F06B6D4),
        edge = CrimsonBorder,
        accent = CrimsonPrimary,
        accentSoft = CrimsonPrimary.copy(alpha = 0x29 / 255f),
        onAccent = Color(0xFFFFFFFF),
        ok = Color(0xFF10B981),
        okSoft = Color(0x2410B981),
        warn = GoldHighlight,
        warnSolid = GoldHighlight,
        warnSoft = GoldHighlight.copy(alpha = 0x29 / 255f),
        bad = CrimsonPrimary,
        badSoft = Color(0x24F43F5E),
        neutralSoft = Color(0x14FFFFFF),
        answer = MidnightAnswer,
        greySoft = Color(0x3864748B),
        glass = MidnightGlass,
        glassEdge = CrimsonBorder,
        cardShadow = Color.Transparent,
        floatShadow = Color(0xFF000000),
        thumb = Color(0xFFFFFFFF),
        series = listOf(CrimsonPrimary, CyanPrimary, Color(0xFF10B981)),
        seriesOther = Color(0xFF475569),
        grid = CrimsonGrid,
        isDark = true,
    )

    /**
     * Mikasa — Cyan Steel dark palette (`#06B6D4` cyan / `#94A3B8` slate) mapped onto [MikaColors].
     */
    val MikasaCyanSteelDarkColors: MikaColors = MikaColors(
        bg = OledBackground,
        surface = MidnightSurface,
        fill = Color(0x1406B6D4),
        ink = Color(0xFFF1F5F9),
        ink2 = MikasaSlate,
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
        bad = CrimsonPrimary,
        badSoft = Color(0x24F43F5E),
        neutralSoft = Color(0x14FFFFFF),
        answer = MidnightAnswer,
        greySoft = Color(0x3864748B),
        glass = MidnightGlass,
        glassEdge = MikasaBorder,
        cardShadow = Color.Transparent,
        floatShadow = Color(0xFF000000),
        thumb = Color(0xFFFFFFFF),
        series = listOf(CyanPrimary, MikasaSlate, Color(0xFF10B981)),
        seriesOther = Color(0xFF475569),
        grid = MidnightGrid,
        isDark = true,
    )

    /** Resolves the OLED dark [MikaColors] palette matching the active [WaifuPersona]. */
    fun forPersona(persona: WaifuPersona): MikaColors = when (persona) {
        WaifuPersona.ALICE -> GoldenIntegrityDarkColors
        WaifuPersona.ZERO_TWO -> CrimsonDarlingDarkColors
        WaifuPersona.MIKASA -> MikasaCyanSteelDarkColors
    }
}
