package com.phoesai.projectwaifu.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoesai.projectwaifu.persona.WaifuPersona
import com.phoesai.projectwaifu.ui.theme.WaifuColors
import com.phoesai.projectwaifu.ui.theme.WaifuThemeTokens

/**
 * Persona handoff card (`Alice` / `Zero Two` / `Mikasa`) wired directly to [WaifuPersona]
 * and [WaifuColors] without duplicating backend persona stores.
 */
@Composable
fun WaifuDelegationCard(
    fromPersona: WaifuPersona,
    toPersona: WaifuPersona,
    reason: String,
    onAcceptHandoff: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val (fromPrimary, _) = personaAccentPair(fromPersona)
    val (toPrimary, toSecondary) = personaAccentPair(toPersona)
    val cardShape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(WaifuThemeTokens.MidnightSurface)
            .border(1.dp, toPrimary.copy(alpha = 0.55f), cardShape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PersonaBadge(label = fromPersona.displayName, color = fromPrimary)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "→",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.width(6.dp))
                PersonaBadge(label = toPersona.displayName, color = toPrimary)
            }
            Text(
                text = "HANDOFF",
                color = toSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
            )
        }

        if (reason.isNotBlank()) {
            Text(
                text = reason,
                color = Color(0xFFCBD5E1),
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(toPrimary.copy(alpha = 0.16f))
                .border(1.dp, toPrimary.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                .clickable(onClick = onAcceptHandoff)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Text(
                text = "Switch to ${toPersona.displayName}",
                color = toPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
            )
        }
    }
}

@Composable
private fun PersonaBadge(label: String, color: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.55f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

private fun personaAccentPair(persona: WaifuPersona): Pair<Color, Color> = when (persona) {
    WaifuPersona.ALICE -> WaifuColors.AlicePrimary to WaifuColors.AliceSecondary
    WaifuPersona.ZERO_TWO -> WaifuColors.ZeroTwoPrimary to WaifuColors.ZeroTwoSecondary
    WaifuPersona.MIKASA -> WaifuColors.MikasaPrimary to WaifuColors.MikasaSecondary
}
