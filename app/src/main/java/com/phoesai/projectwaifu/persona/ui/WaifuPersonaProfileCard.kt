package com.phoesai.projectwaifu.persona.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoesai.projectwaifu.persona.WaifuPersona
import com.phoesai.projectwaifu.persona.WaifuProfileStore
import com.phoesai.projectwaifu.ui.components.FloatingWaifuAvatarHud
import com.phoesai.projectwaifu.ui.theme.MikaIcons
import com.phoesai.projectwaifu.ui.theme.WaifuColors
import com.phoesai.projectwaifu.ui.theme.WaifuThemeTokens
import com.phoesai.projectwaifu.ui.theme.liquidGlass
import com.phoesai.projectwaifu.ui.theme.withProjectWaifuBurmeseTypography
import kotlinx.coroutines.launch

@Composable
fun WaifuPersonaProfileCard(
    store: WaifuProfileStore,
    modifier: Modifier = Modifier,
    showPersonaChips: Boolean = true,
) {
    val activePersona by store.activePersona.collectAsState()
    val avatarPaths by store.avatarPaths.collectAsState()
    val scope = rememberCoroutineScope()

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                store.saveAvatarFromUri(activePersona, uri)
            }
        }
    }

    val (primary, secondary) = personaColors(activePersona)
    val currentAvatarPath = avatarPaths[activePersona]

    Column(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlass(accentColor = primary, cornerRadius = 20.dp)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = MikaIcons.Shield,
                    contentDescription = null,
                    tint = secondary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "MASTER IDENTITY & AVATAR",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                    ).withProjectWaifuBurmeseTypography("MASTER IDENTITY & AVATAR"),
                    color = Color(0xFFF1F5F9),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF0E2A22))
                    .border(1.dp, Color(0xFF10B981).copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    text = "LOCAL STORAGE",
                    style = TextStyle(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp,
                    ),
                    color = Color(0xFF34D399),
                    maxLines = 1,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            FloatingWaifuAvatarHud(
                characterName = activePersona.displayName,
                primaryColor = primary,
                secondaryColor = secondary,
                avatarFilePath = currentAvatarPath,
                isActive = true,
                size = 76.dp,
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activePersona.displayName.uppercase(),
                    color = primary,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Active Companion · Project Waifu",
                    color = WaifuThemeTokens.MikasaSlate,
                    style = TextStyle(fontSize = 11.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = primary),
                    ) {
                        Text(
                            text = "Upload Avatar",
                            color = WaifuColors.OledBackground,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    if (currentAvatarPath != null) {
                        OutlinedButton(onClick = { store.clearAvatar(activePersona) }) {
                            Text(text = "Reset", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        if (showPersonaChips) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                WaifuPersona.entries.forEach { persona ->
                    val isSelected = persona == activePersona
                    val (pPrimary, _) = personaColors(persona)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .liquidGlass(
                                accentColor = if (isSelected) pPrimary else WaifuColors.GlassBorderLight,
                                cornerRadius = 12.dp,
                            )
                            .clickable { store.setActivePersona(persona) }
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = persona.displayName,
                            color = if (isSelected) pPrimary else Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        )
                    }
                }
            }
        }
    }
}

private fun personaColors(persona: WaifuPersona): Pair<Color, Color> = when (persona) {
    WaifuPersona.ALICE -> WaifuColors.AlicePrimary to WaifuColors.AliceSecondary
    WaifuPersona.ZERO_TWO -> WaifuColors.ZeroTwoPrimary to WaifuColors.ZeroTwoSecondary
    WaifuPersona.MIKASA -> WaifuColors.MikasaPrimary to WaifuColors.MikasaSecondary
}
