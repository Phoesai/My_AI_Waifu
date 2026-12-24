package com.phoesai.projectwaifu.ui.components.ai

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoesai.projectwaifu.ui.theme.MikaTheme
import com.phoesai.projectwaifu.ui.theme.WaifuThemeTokens
import com.phoesai.projectwaifu.ui.theme.withBurmeseLineHeight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Real runtime states for Project Waifu AI state visuals. */
enum class AiOrbState {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING,
    TOOL_CALL,
}

/**
 * Unified AI State Orb HUD for Project Waifu.
 * Displays [ThinkingOrb], [ListeningSphere], or [SpeakingParticleMesh] based on real [state],
 * honors [reduceMotion], and shows [LatencyAndToolCallBadge] only when real values are provided.
 */
@Composable
fun AiStateOrbHud(
    state: AiOrbState,
    primaryColor: Color = WaifuThemeTokens.CyanPrimary,
    secondaryColor: Color = WaifuThemeTokens.GoldHighlight,
    audioAmplitude: Float = 0f,
    latencyMs: Int? = null,
    activeToolLabel: String? = null,
    size: Dp = 112.dp,
    reduceMotion: Boolean = MikaTheme.reduceMotion,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when (state) {
            AiOrbState.THINKING, AiOrbState.TOOL_CALL -> ThinkingOrb(
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                size = size,
                isToolCall = state == AiOrbState.TOOL_CALL,
                reduceMotion = reduceMotion,
            )

            AiOrbState.LISTENING -> ListeningSphere(
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                audioAmplitude = audioAmplitude,
                size = size,
                reduceMotion = reduceMotion,
            )

            AiOrbState.SPEAKING -> SpeakingParticleMesh(
                primaryColor = primaryColor,
                secondaryColor = secondaryColor,
                audioAmplitude = audioAmplitude,
                size = size,
                reduceMotion = reduceMotion,
            )

            AiOrbState.IDLE -> ListeningSphere(
                primaryColor = primaryColor.copy(alpha = 0.7f),
                secondaryColor = secondaryColor.copy(alpha = 0.55f),
                audioAmplitude = 0f,
                size = size,
                reduceMotion = true,
            )
        }

        if (latencyMs != null || !activeToolLabel.isNullOrBlank()) {
            Spacer(Modifier.height(10.dp))
            LatencyAndToolCallBadge(
                latencyMs = latencyMs,
                activeToolLabel = activeToolLabel,
                primaryColor = primaryColor,
                reduceMotion = reduceMotion,
            )
        }
    }
}

/**
 * Layered rotating sweep halo and counter-rotating arcs for active thinking / tool-call states.
 */
@Composable
fun ThinkingOrb(
    primaryColor: Color = WaifuThemeTokens.CyanPrimary,
    secondaryColor: Color = WaifuThemeTokens.GoldHighlight,
    size: Dp = 112.dp,
    isToolCall: Boolean = false,
    reduceMotion: Boolean = MikaTheme.reduceMotion,
    modifier: Modifier = Modifier,
) {
    val outerAngle: Float
    val innerAngle: Float
    if (reduceMotion) {
        outerAngle = 0f
        innerAngle = 0f
    } else {
        val transition = rememberInfiniteTransition(label = "thinking_orb")
        outerAngle = transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (isToolCall) 1800 else 3000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "thinking_outer",
        ).value
        innerAngle = transition.animateFloat(
            initialValue = 360f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = if (isToolCall) 1300 else 2200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "thinking_inner",
        ).value
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val maxR = this.size.minDimension / 2f - 4.dp.toPx()
            val innerR = maxR * 0.70f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primaryColor.copy(alpha = 0.22f), Color.Transparent),
                    center = center,
                    radius = maxR,
                ),
                radius = maxR,
                center = center,
            )

            rotate(degrees = outerAngle, pivot = center) {
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(Color.Transparent, primaryColor, secondaryColor, Color.Transparent),
                        center = center,
                    ),
                    radius = maxR,
                    center = center,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            rotate(degrees = innerAngle, pivot = center) {
                val topLeft = Offset(center.x - innerR, center.y - innerR)
                val arcSize = Size(innerR * 2f, innerR * 2f)
                val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = secondaryColor,
                    startAngle = 20f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = stroke,
                )
                drawArc(
                    color = primaryColor.copy(alpha = 0.85f),
                    startAngle = 200f,
                    sweepAngle = 100f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = stroke,
                )
            }

            drawCircle(
                color = WaifuThemeTokens.MidnightSurface,
                radius = maxR * 0.44f,
                center = center,
            )
            drawCircle(
                color = if (isToolCall) secondaryColor else primaryColor,
                radius = maxR * 0.16f,
                center = center,
            )
        }
    }
}

/**
 * Concentric sphere driven strictly by real microphone RMS [audioAmplitude] (`0f..1f`).
 * Stays calm and flat at rest when [audioAmplitude] is `0f`.
 */
@Composable
fun ListeningSphere(
    primaryColor: Color = WaifuThemeTokens.CyanPrimary,
    secondaryColor: Color = WaifuThemeTokens.GoldHighlight,
    audioAmplitude: Float = 0f,
    size: Dp = 112.dp,
    reduceMotion: Boolean = MikaTheme.reduceMotion,
    modifier: Modifier = Modifier,
) {
    val level by animateFloatAsState(
        targetValue = audioAmplitude.coerceIn(0f, 1f),
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 110),
        label = "listening_level",
    )

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val baseR = this.size.minDimension * 0.28f
            val maxExtra = this.size.minDimension * 0.20f

            // Outer ripple ring expands strictly from real RMS amplitude.
            if (level > 0.01f) {
                drawCircle(
                    color = primaryColor.copy(alpha = 0.12f + (0.28f * level)),
                    radius = baseR + (maxExtra * level),
                    center = center,
                    style = Stroke(width = 2.dp.toPx()),
                )
                drawCircle(
                    color = secondaryColor.copy(alpha = 0.10f + (0.20f * level)),
                    radius = baseR + (maxExtra * 0.55f * level),
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx()),
                )
            }

            drawCircle(
                color = WaifuThemeTokens.MidnightSurface,
                radius = baseR,
                center = center,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primaryColor.copy(alpha = 0.45f + 0.35f * level), Color.Transparent),
                    center = center,
                    radius = baseR,
                ),
                radius = baseR,
                center = center,
            )
            drawCircle(
                color = primaryColor,
                radius = baseR,
                center = center,
                style = Stroke(width = 2.dp.toPx()),
            )
        }
    }
}

/**
 * Radial particle ring driven by real TTS playback [audioAmplitude] (`0f..1f`).
 */
@Composable
fun SpeakingParticleMesh(
    primaryColor: Color = WaifuThemeTokens.CyanPrimary,
    secondaryColor: Color = WaifuThemeTokens.GoldHighlight,
    audioAmplitude: Float = 0f,
    size: Dp = 112.dp,
    reduceMotion: Boolean = MikaTheme.reduceMotion,
    modifier: Modifier = Modifier,
) {
    val level by animateFloatAsState(
        targetValue = audioAmplitude.coerceIn(0f, 1f),
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 100),
        label = "speaking_level",
    )

    val phase: Float = if (reduceMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "speaking_mesh")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 6000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "speaking_phase",
        ).value
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val baseR = this.size.minDimension * 0.30f
            val ampOffset = this.size.minDimension * 0.14f * level
            val particleCount = 24

            drawCircle(
                color = WaifuThemeTokens.MidnightSurface,
                radius = baseR * 0.72f,
                center = center,
            )

            rotate(degrees = phase, pivot = center) {
                for (i in 0 until particleCount) {
                    val angle = (2.0 * PI * i) / particleCount
                    val waveMod = if (i % 2 == 0) 1f else 0.55f
                    val r = baseR + (ampOffset * waveMod)
                    val px = center.x + (r * cos(angle)).toFloat()
                    val py = center.y + (r * sin(angle)).toFloat()
                    val dotColor = if (i % 3 == 0) secondaryColor else primaryColor
                    drawCircle(
                        color = dotColor.copy(alpha = 0.55f + 0.45f * level),
                        radius = (1.8.dp.toPx()) + (1.4.dp.toPx() * level * waveMod),
                        center = Offset(px, py),
                    )
                }
            }
        }
    }
}

/**
 * Compact badge rendering real measured latency (ms) and/or an active tool-call pulse.
 * Never fabricates placeholder telemetry when values are null/blank.
 */
@Composable
fun LatencyAndToolCallBadge(
    latencyMs: Int? = null,
    activeToolLabel: String? = null,
    primaryColor: Color = WaifuThemeTokens.CyanPrimary,
    reduceMotion: Boolean = MikaTheme.reduceMotion,
    modifier: Modifier = Modifier,
) {
    val hasTool = !activeToolLabel.isNullOrBlank()
    val pulseAlpha: Float = if (hasTool && !reduceMotion) {
        val transition = rememberInfiniteTransition(label = "tool_pulse")
        transition.animateFloat(
            initialValue = 0.4f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 700, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "tool_pulse_alpha",
        ).value
    } else {
        0.85f
    }

    val shape = RoundedCornerShape(999.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(WaifuThemeTokens.MidnightSurfaceGlass)
            .border(
                width = 1.dp,
                color = primaryColor.copy(alpha = if (hasTool) pulseAlpha else 0.4f),
                shape = shape,
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (hasTool) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(primaryColor.copy(alpha = pulseAlpha)),
            )
            Text(
                text = activeToolLabel.orEmpty(),
                style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    .withBurmeseLineHeight(activeToolLabel),
                color = Color(0xFFF1F5F9),
                maxLines = 1,
            )
        }
        if (latencyMs != null && latencyMs >= 0) {
            Text(
                text = "$latencyMs ms",
                style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                color = primaryColor,
                maxLines = 1,
            )
        }
    }
}
