package com.phoesai.projectwaifu.persona.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoesai.projectwaifu.persona.WaifuPersona
import com.phoesai.projectwaifu.persona.WaifuProfileStore
import com.phoesai.projectwaifu.ui.components.FloatingWaifuAvatarHud
import com.phoesai.projectwaifu.ui.theme.WaifuColors
import com.phoesai.projectwaifu.ui.theme.liquidGlass
import kotlinx.coroutines.launch

@Composable
fun WaifuPersonaProfileCard(
    store: WaifuProfileStore,
    modifier: Modifier = Modifier,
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
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Active Persona: ${activePersona.displayName}",
            color = primary,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )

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
                    text = activePersona.displayName,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = primary),
                    ) {
                        Text(text = "Upload Photo", color = WaifuColors.OledBackground)
                    }
                    if (currentAvatarPath != null) {
                        OutlinedButton(onClick = { store.clearAvatar(activePersona) }) {
                            Text(text = "Reset", color = Color.White)
                        }
                    }
                }
            }
        }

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

private fun personaColors(persona: WaifuPersona): Pair<Color, Color> = when (persona) {
    WaifuPersona.ALICE -> WaifuColors.AlicePrimary to WaifuColors.AliceSecondary
    WaifuPersona.ZERO_TWO -> WaifuColors.ZeroTwoPrimary to WaifuColors.ZeroTwoSecondary
    WaifuPersona.MIKASA -> WaifuColors.MikasaPrimary to WaifuColors.MikasaSecondary
}
