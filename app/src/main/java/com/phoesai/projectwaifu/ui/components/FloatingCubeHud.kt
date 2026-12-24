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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.phoesai.projectwaifu.ui.theme.WaifuThemeTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Compact draggable Floating 3D Cube HUD for Project Waifu — Mika Edition (Task 3A).
 *
 * Reuses the isometric rotating 3D Quantum Cube aesthetic from [QuantumHologramCard]
 * in a lightweight circular overlay (`56.dp`–`64.dp`) suitable for HyperOS devices.
 *
 * - Drag anywhere on screen to reposition.
 * - Rotation speed and inner core dot color reflect the honest [HologramState].
 * - Single tap triggers [onTap] (e.g. Burmese `my-MM` voice input or opening the main app).
 */
@Composable
fun FloatingCubeHud(
    state: HologramState,
    accentColor: Color = WaifuThemeTokens.CyanPrimary,
    highlightColor: Color = WaifuThemeTokens.GoldHighlight,
    size: Dp = 60.dp,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    val transition = rememberInfiniteTransition(label = "floating_cube_hud")
    val rotationDuration = when (state) {
        HologramState.STANDBY -> 12000
        HologramState.LISTENING -> 4500
        HologramState.THINKING -> 2800
        HologramState.SPEAKING -> 3800
    }
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = rotationDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "floating_cube_angle",
    )
    val pulse by transition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (state == HologramState.STANDBY) 1800 else 600,
                easing = LinearEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "floating_core_pulse",
    )

    val coreColor = when (state) {
        HologramState.STANDBY -> accentColor
        HologramState.LISTENING -> Color(0xFF10B981)
        HologramState.THINKING -> highlightColor
        HologramState.SPEAKING -> WaifuThemeTokens.CrimsonPrimary
    }

    Box(
        modifier = modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .size(size)
            .clip(CircleShape)
            .background(WaifuThemeTokens.MidnightBg.copy(alpha = 0.92f))
            .border(1.5.dp, coreColor.copy(alpha = 0.7f), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    offsetX += dragAmount.x
                    offsetY += dragAmount.y
                }
            }
            .clickable(onClick = onTap)
            .padding(6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val r = this.size.minDimension * 0.28f

            // Subtle outer dashed orbital ring
            drawCircle(
                color = coreColor.copy(alpha = 0.35f),
                radius = this.size.minDimension * 0.45f,
                center = Offset(cx, cy),
                style = Stroke(
                    width = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f),
                ),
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
            val tiltX = 0.48f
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
                val edgeColor = if (idx < 4) highlightColor.copy(alpha = 0.9f) else accentColor.copy(alpha = 0.95f)
                drawLine(
                    color = edgeColor,
                    start = projected[a],
                    end = projected[b],
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            // Pulsing center core dot reflecting honest state
            drawCircle(
                color = coreColor.copy(alpha = 0.95f),
                radius = r * 0.22f * pulse,
                center = Offset(cx, cy),
            )
        }
    }
}
