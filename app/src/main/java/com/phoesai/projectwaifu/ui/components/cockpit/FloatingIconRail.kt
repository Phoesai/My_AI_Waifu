package com.phoesai.projectwaifu.ui.components.cockpit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoesai.projectwaifu.ui.components.GlassBarMaterial
import com.phoesai.projectwaifu.ui.components.MikaGlass
import com.phoesai.projectwaifu.ui.theme.MikaTheme
import com.phoesai.projectwaifu.ui.theme.WaifuThemeTokens
import com.phoesai.projectwaifu.ui.theme.withProjectWaifuBurmeseTypography

/** Logical 5-section cockpit destinations aligned with Project Waifu's navigation architecture. */
enum class WaifuRailDestination(val label: String) {
    CHAT("Chat"),
    ASSISTANT("Assistant"),
    WORKSPACE("Workspace"),
    BRAIN("Brain"),
    CONTROL("Control"),
}

/**
 * Compact floating icon/pill rail using [MikaGlass] + [GlassBarMaterial] with an optional
 * expandable persona quick-switcher (Alice / Zero Two / Mikasa).
 */
@Composable
fun FloatingIconRail(
    selected: WaifuRailDestination,
    onSelect: (WaifuRailDestination) -> Unit,
    personaNames: List<String> = listOf("Alice", "Zero Two", "Mikasa"),
    activePersonaName: String = "Alice",
    onSelectPersona: ((String) -> Unit)? = null,
    accentColor: Color = WaifuThemeTokens.CyanPrimary,
    reduceMotion: Boolean = MikaTheme.reduceMotion,
    modifier: Modifier = Modifier,
) {
    var switcherOpen by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val showSwitcher = switcherOpen && onSelectPersona != null
        val panelContent: @Composable () -> Unit = {
            MikaGlass(
                shape = RoundedCornerShape(16.dp),
                material = GlassBarMaterial,
                accentColor = accentColor,
            ) {
                Row(
                    modifier = Modifier
                        .background(WaifuThemeTokens.MidnightSurface.copy(alpha = 0.94f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    personaNames.forEach { name ->
                        val isSelected = name.equals(activePersonaName, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) accentColor.copy(alpha = 0.22f) else Color.Transparent)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) accentColor else Color.White.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(10.dp),
                                )
                                .clickable {
                                    onSelectPersona?.invoke(name)
                                    switcherOpen = false
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = name,
                                style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    .withProjectWaifuBurmeseTypography(name),
                                color = if (isSelected) accentColor else Color(0xFFF1F5F9),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        if (reduceMotion) {
            if (showSwitcher) panelContent()
        } else {
            AnimatedVisibility(
                visible = showSwitcher,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                panelContent()
            }
        }

        MikaGlass(
            shape = RoundedCornerShape(24.dp),
            material = GlassBarMaterial,
            accentColor = accentColor,
        ) {
            Row(
                modifier = Modifier
                    .background(WaifuThemeTokens.MidnightSurface.copy(alpha = 0.94f))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WaifuRailDestination.entries.forEach { destination ->
                    val active = destination == selected
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (active) accentColor.copy(alpha = 0.20f) else Color.Transparent)
                            .clickable { onSelect(destination) }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                    ) {
                        Text(
                            text = destination.label,
                            style = TextStyle(
                                fontSize = 11.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            ).withProjectWaifuBurmeseTypography(destination.label),
                            color = if (active) accentColor else WaifuThemeTokens.MikasaSlate,
                            maxLines = 1,
                        )
                    }
                }

                if (onSelectPersona != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = 1.dp,
                                color = accentColor.copy(alpha = if (switcherOpen) 0.9f else 0.45f),
                                shape = RoundedCornerShape(16.dp),
                            )
                            .clickable { switcherOpen = !switcherOpen }
                            .padding(horizontal = 9.dp, vertical = 7.dp),
                    ) {
                        Text(
                            text = activePersonaName.take(1).uppercase(),
                            style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                            color = accentColor,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
