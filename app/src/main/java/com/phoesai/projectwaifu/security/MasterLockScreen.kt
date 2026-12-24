package com.phoesai.projectwaifu.security

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoesai.projectwaifu.ui.theme.WaifuThemeTokens

/**
 * OLED Sci-Fi Master Passcode Gate for Project Waifu.
 *
 * Prompts: `"Master Min Thway Khaing ဖြစ်ကြောင်း သက်သေပြပါ"`
 * Supports:
 * - Typed passcode verification via [MasterLockStore.verifyPasscode]
 * - Optional voice unlock hook via [onVoiceUnlockRequest] (Burmese STT `"86"` / `"ရှစ်ဆယ့်ခြောက်"`)
 */
@Composable
fun MasterLockScreen(
    lockStore: MasterLockStore,
    onUnlocked: () -> Unit,
    onVoiceUnlockRequest: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var passcode by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    fun attemptUnlock() {
        if (lockStore.verifyPasscode(passcode)) {
            errorText = null
            passcode = ""
            onUnlocked()
        } else {
            errorText = "Passcode မှားနေပါတယ်။ ပြန်လည်ကြိုးစားပါ။"
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF0A1A2F),
                        WaifuThemeTokens.MidnightBg,
                    ),
                ),
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        val cardShape = RoundedCornerShape(20.dp)
        Column(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .clip(cardShape)
                .background(WaifuThemeTokens.MidnightSurface)
                .border(1.dp, WaifuThemeTokens.CyanBorder, cardShape)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Glowing badge ring
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(WaifuThemeTokens.CyanPrimary.copy(alpha = 0.14f))
                    .border(1.5.dp, WaifuThemeTokens.GoldHighlight.copy(alpha = 0.8f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "🔒",
                    fontSize = 22.sp,
                )
            }

            Text(
                text = "PROJECT WAIFU // SECURITY GATE",
                color = WaifuThemeTokens.CyanPrimary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
            )

            Text(
                text = MasterIdentity.PROMPT_TEXT,
                color = Color(0xFFF1F5F9),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp,
            )

            OutlinedTextField(
                value = passcode,
                onValueChange = {
                    passcode = it
                    errorText = null
                },
                label = { Text("Passcode", color = Color(0xFF94A3B8)) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.NumberPassword,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = { attemptUnlock() },
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color(0xFFF1F5F9),
                    unfocusedTextColor = Color(0xFFF1F5F9),
                    focusedBorderColor = WaifuThemeTokens.CyanPrimary,
                    unfocusedBorderColor = WaifuThemeTokens.CyanBorder.copy(alpha = 0.5f),
                    cursorColor = WaifuThemeTokens.GoldHighlight,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            errorText?.let { err ->
                Text(
                    text = err,
                    color = WaifuThemeTokens.CrimsonPrimary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (onVoiceUnlockRequest != null) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1E293B))
                            .border(1.dp, WaifuThemeTokens.GoldHighlight.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                            .clickable(onClick = onVoiceUnlockRequest)
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "🎙 အသံဖြင့်",
                            color = WaifuThemeTokens.GoldHighlight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(WaifuThemeTokens.CyanPrimary)
                        .clickable { attemptUnlock() }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "UNLOCK",
                        color = Color(0xFF041018),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "${MasterIdentity.FULL_NAME_MM} • ${MasterIdentity.NICKNAME}",
                color = Color(0xFF64748B),
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
            )
        }
    }
}
