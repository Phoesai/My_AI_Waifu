package com.phoesai.projectwaifu.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoesai.projectwaifu.ui.theme.MikaTheme
import com.phoesai.projectwaifu.ui.theme.WaifuThemeTokens
import kotlin.math.PI
import kotlin.math.abs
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
 * 3D Quantum Hologram Card for Project Waifu.
 *
 * Features:
 * - Deep OLED midnight navy blueprint grid background
 * - Rotating isometric 3D Quantum cube reactive to [audioLevel] (`0f..1f`)
 * - Pulsing orbital core ring & dynamic frequency equalizer waveform bar
 * - Tap-to-talk trigger for Burmese (`my-MM`) voice input
 * - Respects [MikaTheme.reduceMotion] and omits fake telemetry
 */
@Composable
fun QuantumHologramCard(
    personaName: String,
    state: HologramState,
    accentColor: Color = WaifuThemeTokens.CyanPrimary,
    highlightColor: Color = WaifuThemeTokens.GoldHighlight,
    voicePrompt: String = "TAP CUBE FOR BURMESE VOICE",
    audioLevel: Float = 0f,
    onTapCube: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = MikaTheme.reduceMotion
    val targetLevel = audioLevel.coerceIn(0f, 1f)
    val smoothLevel by animateFloatAsState(
        targetValue = if (state == HologramState.STANDBY) 0f else targetLevel,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 110),
        label = "hologram_audio_level",
    )

    val angle: Float
    val pulse: Float
    if (reduceMotion) {
        angle = 0.55f
        pulse = 0.88f
    } else {
        val transition = rememberInfiniteTransition(label = "quantum_hologram")
        val rotDuration = when (state) {
            HologramState.STANDBY -> 14000
            HologramState.LISTENING -> 6500
            HologramState.THINKING -> 4200
            HologramState.SPEAKING -> 5200
        }
        val a by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = rotDuration, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "cube_rotation",
        )
        val p by transition.animateFloat(
            initialValue = 0.78f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (state == HologramState.STANDBY) 1800 else 580,
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "core_pulse",
        )
        angle = a
        pulse = p
    }

    val cardShape = RoundedCornerShape(18.dp)
    val borderColor = accentColor.copy(alpha = 0.45f + 0.35f * smoothLevel)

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
                    color = Color(0xFF94A3B8),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = FontFamily.Monospace,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Interactive 3D Isometric Cube Canvas (reactive to audioLevel)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(186.dp)
                    .clickable(onClick = onTapCube),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(180.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val center = Offset(cx, cy)
                    val baseR = size.minDimension * 0.27f
                    val r = baseR * (1f + 0.12f * smoothLevel)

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

                    // Volumetric reactive halo behind the cube
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.18f + 0.22f * smoothLevel),
                                highlightColor.copy(alpha = 0.06f + 0.12f * smoothLevel),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = r * 1.85f,
                        ),
                        radius = r * 1.85f,
                        center = center,
                    )

                    // Outer dashed orbital ring
                    drawCircle(
                        color = accentColor.copy(alpha = 0.30f + 0.35f * smoothLevel),
                        radius = baseR * 1.50f,
                        center = center,
                        style = Stroke(
                            width = (1.5f + smoothLevel).dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), angle * 12f),
                        ),
                    )

                    // Orbiting amber dot
                    val orbitX = cx + cos(angle) * (baseR * 1.50f)
                    val orbitY = cy + sin(angle) * (baseR * 1.50f)
                    drawCircle(
                        color = highlightColor,
                        radius = (3.5f + 2f * smoothLevel).dp.toPx(),
                        center = Offset(orbitX, orbitY),
                    )

                    // Rotating 3D cube vertices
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
                        val edgeColor = if (idx < 4) highlightColor.copy(alpha = 0.85f) else accentColor.copy(alpha = 0.92f)
                        drawLine(
                            color = edgeColor,
                            start = projected[a],
                            end = projected[b],
                            strokeWidth = (2.0f + 1.2f * smoothLevel).dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }

                    // Inner dashed core ring + pulsing energy dot
                    val coreScale = pulse + 0.25f * smoothLevel
                    drawCircle(
                        color = accentColor.copy(alpha = 0.78f),
                        radius = baseR * 0.42f * coreScale,
                        center = center,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), angle * 10f),
                        ),
                    )
                    drawCircle(
                        color = accentColor.copy(alpha = 0.92f),
                        radius = baseR * 0.16f * coreScale,
                        center = center,
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.85f),
                        radius = baseR * 0.07f * coreScale,
                        center = center,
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

            // Real-time audio-reactive waveform indicator bar
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, accentColor.copy(alpha = 0.28f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            ) {
                val count = 28
                val step = size.width / count
                val midY = size.height / 2f
                val maxBar = size.height * 0.9f
                for (i in 0 until count) {
                    val envelope = 0.45f + 0.55f * abs(sin(i * 0.55f + angle * 3.5f))
                    val amp = when {
                        state == HologramState.STANDBY -> 3.dp.toPx()
                        reduceMotion -> 4.dp.toPx() + (maxBar - 4.dp.toPx()) * smoothLevel * envelope
                        else -> {
                            val activeBase = 0.28f + 0.72f * smoothLevel
                            (3.dp.toPx() + (maxBar - 3.dp.toPx()) * activeBase * envelope).coerceAtMost(maxBar)
                        }
                    }
                    val barColor = if (i % 3 == 0) highlightColor.copy(alpha = 0.88f) else accentColor.copy(alpha = 0.9f)
                    drawLine(
                        color = barColor,
                        start = Offset(i * step + step * 0.5f, midY - amp / 2f),
                        end = Offset(i * step + step * 0.5f, midY + amp / 2f),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}
