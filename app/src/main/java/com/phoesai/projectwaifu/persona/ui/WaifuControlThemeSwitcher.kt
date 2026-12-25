package com.phoesai.projectwaifu.persona.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoesai.projectwaifu.persona.WaifuPersona
import com.phoesai.projectwaifu.persona.WaifuProfileStore
import com.phoesai.projectwaifu.settings.FeatureFlags
import com.phoesai.projectwaifu.settings.ThemeMode
import com.phoesai.projectwaifu.ui.theme.MikaIcons
import com.phoesai.projectwaifu.ui.theme.WaifuThemeTokens
import com.phoesai.projectwaifu.ui.theme.withProjectWaifuBurmeseTypography

private data class WaifuThemePreset(
    val persona: WaifuPersona,
    val title: String,
    val subtitle: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val surfaceTop: Color,
    val surfaceBottom: Color,
    val ringBaseColor: Color,
    val onBadgeColor: Color,
)

private val WAIFU_THEME_PRESETS = listOf(
    WaifuThemePreset(
        persona = WaifuPersona.ALICE,
        title = "Golden Integrity",
        subtitle = "Navy · Gold + Cyan",
        primaryColor = WaifuThemeTokens.GoldHighlight,
        secondaryColor = WaifuThemeTokens.CyanPrimary,
        surfaceTop = Color(0xFF1A1508),
        surfaceBottom = Color(0xFF0A0D14),
        ringBaseColor = Color(0xFF0B1120),
        onBadgeColor = Color(0xFF05070D),
    ),
    WaifuThemePreset(
        persona = WaifuPersona.ZERO_TWO,
        title = "Crimson Darling",
        subtitle = "Crimson · Rose + Cyan",
        primaryColor = WaifuThemeTokens.CrimsonPrimary,
        secondaryColor = WaifuThemeTokens.CyanPrimary,
        surfaceTop = Color(0xFF210A12),
        surfaceBottom = Color(0xFF0B070C),
        ringBaseColor = Color(0xFF1C0911),
        onBadgeColor = Color.White,
    ),
    WaifuThemePreset(
        persona = WaifuPersona.MIKASA,
        title = "Cyan Steel",
        subtitle = "OLED · Cyan + Slate",
        primaryColor = WaifuThemeTokens.CyanPrimary,
        secondaryColor = WaifuThemeTokens.MikasaSlate,
        surfaceTop = Color(0xFF081B24),
        surfaceBottom = Color(0xFF060B12),
        ringBaseColor = Color(0xFF08161F),
        onBadgeColor = Color(0xFF05070D),
    ),
)

/**
 * CONTROL panel theme switcher matching the Project Waifu OLED dark design language:
 * three full-width glowing dark cards (**Golden Integrity**, **Crimson Darling**, **Cyan Steel**)
 * wired directly to [WaifuProfileStore] and [FeatureFlags] for live theme switching.
 */
@Composable
fun WaifuControlThemeSwitcher(
    store: WaifuProfileStore,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val flags = remember(context) { FeatureFlags.get(context) }
    val activePersona by store.activePersona.collectAsState()
    val containerShape = RoundedCornerShape(20.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        WaifuThemeTokens.MidnightSurface,
                        WaifuThemeTokens.OledBackground,
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        WaifuThemeTokens.CyanBorder,
                        Color(0x26FFFFFF),
                        WaifuThemeTokens.CyanBorder.copy(alpha = 0.25f),
                    )
                ),
                shape = containerShape,
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(WaifuThemeTokens.GoldHighlight.copy(alpha = 0.14f))
                    .border(
                        width = 1.dp,
                        color = WaifuThemeTokens.GoldHighlight.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(10.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = MikaIcons.Spark,
                    contentDescription = null,
                    tint = WaifuThemeTokens.GoldHighlight,
                    modifier = Modifier.size(16.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "DYNAMIC UI THEME SWITCHER",
                    style = TextStyle(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp,
                    ).withProjectWaifuBurmeseTypography("DYNAMIC UI THEME SWITCHER"),
                    color = Color(0xFFF1F5F9),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "LIVE TOKENS ACTIVE",
                    style = TextStyle(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.9.sp,
                    ),
                    color = WaifuThemeTokens.CyanPrimary,
                    maxLines = 1,
                )
            }
        }

        Text(
            text = "Select visual aesthetics, neon glowing borders, and color schemes.",
            style = TextStyle(fontSize = 12.sp, lineHeight = 17.sp)
                .withProjectWaifuBurmeseTypography("Select visual aesthetics, neon glowing borders, and color schemes."),
            color = WaifuThemeTokens.MikasaSlate,
        )

        Spacer(Modifier.height(2.dp))

        WAIFU_THEME_PRESETS.forEach { preset ->
            val isActive = preset.persona == activePersona
            WaifuThemeGlowCard(
                preset = preset,
                isActive = isActive,
                onClick = {
                    store.setActivePersona(preset.persona)
                    if (flags.themeMode() != ThemeMode.Dark) {
                        flags.setThemeMode(ThemeMode.Dark)
                    }
                },
            )
        }
    }
}

@Composable
private fun WaifuThemeGlowCard(
    preset: WaifuThemePreset,
    isActive: Boolean,
    onClick: () -> Unit,
) {
    val cardShape = RoundedCornerShape(16.dp)
    val glowModifier = if (isActive) {
        Modifier.shadow(
            elevation = 14.dp,
            shape = cardShape,
            ambientColor = preset.primaryColor.copy(alpha = 0.55f),
            spotColor = preset.primaryColor.copy(alpha = 0.55f),
        )
    } else {
        Modifier
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(glowModifier)
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    colors = if (isActive) {
                        listOf(preset.surfaceTop, preset.surfaceBottom)
                    } else {
                        listOf(
                            preset.surfaceTop.copy(alpha = 0.7f),
                            WaifuThemeTokens.OledBackground,
                        )
                    }
                )
            )
            .border(
                width = if (isActive) 1.5.dp else 1.dp,
                color = if (isActive) {
                    preset.primaryColor.copy(alpha = 0.92f)
                } else {
                    preset.primaryColor.copy(alpha = 0.32f)
                },
                shape = cardShape,
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .testTag("waifu-theme-card-${preset.persona.id}")
            .padding(vertical = 18.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // 3-dot palette preview
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(preset.ringBaseColor)
                    .border(1.5.dp, preset.primaryColor.copy(alpha = 0.85f), CircleShape),
            )
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(preset.primaryColor),
            )
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(preset.secondaryColor),
            )
        }

        Text(
            text = preset.title,
            style = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.3.sp,
            ).withProjectWaifuBurmeseTypography(preset.title),
            color = if (isActive) preset.primaryColor else Color(0xFFF1F5F9),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Text(
            text = preset.subtitle,
            style = TextStyle(fontSize = 12.sp)
                .withProjectWaifuBurmeseTypography(preset.subtitle),
            color = if (isActive) Color(0xFFCBD5E1) else WaifuThemeTokens.MikasaSlate,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        if (isActive) {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(preset.primaryColor)
                    .padding(horizontal = 12.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "ACTIVE",
                    style = TextStyle(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                    ),
                    color = preset.onBadgeColor,
                    maxLines = 1,
                )
            }
        }
    }
}
