package com.phoesai.projectwaifu.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoesai.projectwaifu.ui.theme.WaifuThemeTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Honest runtime state for the Quantum Hologram voice core (no fake telemetry). */
enum class HologramState(val label: String) {
    STANDBY("STANDBY MODE"),
    LISTENING("LISTENING..."),
    THINKING("THINKING..."),
    SPEAKING("SPEAKING..."),
}

/**
 * 3D Quantum Hologram Card for Project Waifu — Mika Edition (Task 2A).
 *
 * Matches the Golden Integrity / Crimson Darling visual identity:
 * - Deep midnight navy blueprint grid background
 * - Rotating isometric 3D Quantum cube with glowing cyan & amber/gold edges
 * - Pulsing orbital core ring & dashed waveform bar
 * - Tap-to-talk trigger for Burmese (`my-MM`) voice input
 *
 * Intentionally excludes fake telemetry (`LAT/LNG`, `CORE_TEMP`, simulated `SYS ACTIVE`).
 */
@Composable
fun QuantumHologramCard(
    personaName: String,
    state: HologramState,
    accentColor: Color = WaifuThemeTokens.CyanPrimary,
    highlightColor: Color = WaifuThemeTokens.GoldHighlight,
    voicePrompt: String = "TAP CUBE FOR BURMESE VOICE",
    onTapCube: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "quantum_hologram")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "cube_rotation",
    )
    val pulse by transition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (state == HologramState.STANDBY) 1800 else 650,
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "core_pulse",
    )

    val cardShape = RoundedCornerShape(18.dp)
    val borderColor = accentColor.copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(WaifuThemeTokens.MidnightSurface)
            .border(1.dp, borderColor, cardShape)
            .padding(14.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Clean header bar (real persona + honest state)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(accentColor.copy(alpha = 0.16f))
                        .border(1.dp, accentColor.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = "${personaName.uppercase()} CORE",
                        color = accentColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                    )
                }
                Text(
                    text = "3D QUANTUM HOLOGRAM",
                    color = WaifuThemeTokens.MidnightGrid.copy(alpha = 0f).let { Color(0xFF94A3B8) },
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = FontFamily.Monospace,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Interactive 3D Isometric Cube Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clickable(onClick = onTapCube),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(180.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val r = size.minDimension * 0.28f

                    // Subtle blueprint grid lines
                    val gridStep = 24.dp.toPx()
                    val gridColor = accentColor.copy(alpha = 0.08f)
                    var gx = 0f
                    while (gx <= size.width) {
                        drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                        gx += gridStep
                    }
                    var gy = 0f
                    while (gy <= size.height) {
                        drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                        gy += gridStep
                    }

                    // Outer dashed orbital ring
                    drawCircle(
                        color = accentColor.copy(alpha = 0.28f),
                        radius = r * 1.48f,
                        center = Offset(cx, cy),
                        style = Stroke(
                            width = 1.5f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f),
                        ),
                    )

                    // Orbiting amber dot
                    val orbitX = cx + cos(angle) * (r * 1.48f)
                    val orbitY = cy + sin(angle) * (r * 1.48f)
                    drawCircle(color = highlightColor, radius = 4.dp.toPx(), center = Offset(orbitX, orbitY))

                    // Project simple rotating 3D cube vertices
                    val vertices = arrayOf(
                        floatArrayOf(-1f, -1f, -1f),
                        floatArrayOf(1f, -1f, -1f),
                        floatArrayOf(1f, 1f, -1f),
                        floatArrayOf(-1f, 1f, -1f),
                        floatArrayOf(-1f, -1f, 1f),
                        floatArrayOf(1f, -1f, 1f),
                        floatArrayOf(1f, 1f, 1f),
                        floatArrayOf(-1f, 1f, 1f),
                    )
                    val tiltX = 0.45f
                    val projected = vertices.map { v ->
                        val x1 = v[0] * cos(angle) - v[2] * sin(angle)
                        val z1 = v[0] * sin(angle) + v[2] * cos(angle)
                        val y1 = v[1] * cos(tiltX) - z1 * sin(tiltX)
                        Offset(cx + x1 * r, cy + y1 * r)
                    }

                    // Cube edges
                    val edges = listOf(
                        0 to 1, 1 to 2, 2 to 3, 3 to 0,
                        4 to 5, 5 to 6, 6 to 7, 7 to 4,
                        0 to 4, 1 to 5, 2 to 6, 3 to 7,
                    )
                    edges.forEachIndexed { idx, (a, b) ->
                        val edgeColor = if (idx < 4) highlightColor.copy(alpha = 0.85f) else accentColor.copy(alpha = 0.9f)
                        drawLine(
                            color = edgeColor,
                            start = projected[a],
                            end = projected[b],
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }

                    // Inner dashed core ring + pulsing dot
                    drawCircle(
                        color = accentColor.copy(alpha = 0.75f),
                        radius = r * 0.42f * pulse,
                        center = Offset(cx, cy),
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), angle * 10f),
                        ),
                    )
                    drawCircle(
                        color = accentColor.copy(alpha = 0.9f),
                        radius = r * 0.16f * pulse,
                        center = Offset(cx, cy),
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Tap-to-talk pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(accentColor.copy(alpha = 0.12f))
                    .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(50))
                    .clickable(onClick = onTapCube)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(accentColor),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = voicePrompt,
                        color = Color(0xFFF1F5F9),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Status LED row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(accentColor))
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(highlightColor))
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (state == HologramState.STANDBY) Color(0xFF475569) else Color(0xFF10B981)),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = state.label,
                    color = accentColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Dashed waveform indicator bar
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            ) {
                val count = 28
                val step = size.width / count
                val midY = size.height / 2f
                for (i in 0 until count) {
                    val amp = if (state == HologramState.STANDBY) 2f else (2f + 6f * ((sin(angle * 4f + i * 0.6f) + 1f) / 2f))
                    val barColor = if (i % 3 == 0) highlightColor.copy(alpha = 0.8f) else accentColor.copy(alpha = 0.85f)
                    drawLine(
                        color = barColor,
                        start = Offset(i * step, midY - amp / 2f),
                        end = Offset(i * step, midY + amp / 2f),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}
