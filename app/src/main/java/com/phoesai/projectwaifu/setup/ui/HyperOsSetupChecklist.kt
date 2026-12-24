package com.phoesai.projectwaifu.setup.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoesai.projectwaifu.ui.theme.WaifuThemeTokens

/**
 * Single step in the compact HyperOS guided setup checklist (Task 3D).
 */
data class HyperOsChecklistStep(
    val id: String,
    val title: String,
    val subtitle: String,
    val isCompleted: Boolean = false,
    val requiresUserConfirmation: Boolean = true,
)

/**
 * Default checklist steps tailored for Xiaomi HyperOS devices (e.g. Xiaomi Civi 2).
 */
fun defaultHyperOsChecklistSteps(
    accessibilityEnabled: Boolean = false,
    developerOptionsEnabled: Boolean = false,
    wirelessDebuggingEnabled: Boolean = false,
    overlayPermissionGranted: Boolean = false,
): List<HyperOsChecklistStep> = listOf(
    HyperOsChecklistStep(
        id = "accessibility",
        title = "Accessibility Service",
        subtitle = "Enable Project Waifu in Installed Services (ask-first control).",
        isCompleted = accessibilityEnabled,
        requiresUserConfirmation = true,
    ),
    HyperOsChecklistStep(
        id = "developer_options",
        title = "Developer Options",
        subtitle = "Unlock Developer options in About phone -> OS version.",
        isCompleted = developerOptionsEnabled,
        requiresUserConfirmation = true,
    ),
    HyperOsChecklistStep(
        id = "wireless_debugging",
        title = "USB / Wireless Debugging",
        subtitle = "Pair with ADB debugging for shell actions (user confirmation required).",
        isCompleted = wirelessDebuggingEnabled,
        requiresUserConfirmation = true,
    ),
    HyperOsChecklistStep(
        id = "overlay",
        title = "Display Over Other Apps",
        subtitle = "Allow the compact floating 3D cube HUD overlay.",
        isCompleted = overlayPermissionGranted,
        requiresUserConfirmation = true,
    ),
)

/**
 * Compact dark-grid HyperOS Setup Checklist UI (Task 3D).
 *
 * Designed to plug into the existing [setup/ui] onboarding flow without blocking
 * system security packages — instead marking sensitive steps with ask-first confirmation.
 */
@Composable
fun HyperOsSetupChecklist(
    steps: List<HyperOsChecklistStep>,
    onStepClick: (HyperOsChecklistStep) -> Unit,
    accentColor: Color = WaifuThemeTokens.CyanPrimary,
    highlightColor: Color = WaifuThemeTokens.GoldHighlight,
    modifier: Modifier = Modifier,
) {
    val completedCount = steps.count { it.isCompleted }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(WaifuThemeTokens.MidnightBg)
            .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "HyperOS Setup Checklist",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "$completedCount / ${steps.size}",
                color = if (completedCount == steps.size) Color(0xFF10B981) else highlightColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
        }

        steps.forEach { step ->
            val borderColor = if (step.isCompleted) {
                Color(0xFF10B981).copy(alpha = 0.55f)
            } else {
                accentColor.copy(alpha = 0.25f)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                    .clickable { onStepClick(step) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(
                            if (step.isCompleted) Color(0xFF10B981) else Color.Transparent,
                        )
                        .border(
                            1.5.dp,
                            if (step.isCompleted) Color(0xFF10B981) else highlightColor.copy(alpha = 0.7f),
                            CircleShape,
                        ),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = step.title,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = step.subtitle,
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                    )
                }
            }
        }
    }
}
