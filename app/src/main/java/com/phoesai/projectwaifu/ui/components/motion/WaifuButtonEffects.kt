package com.phoesai.projectwaifu.ui.components.motion

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.phoesai.projectwaifu.ui.theme.MikaTheme
import com.phoesai.projectwaifu.ui.theme.WaifuThemeTokens

/**
 * 03 Neon Glow — soft radial outer halo activated on press, focus, or active state.
 * Honors [reduceMotion] by snapping alpha immediately.
 */
fun Modifier.neonGlow(
    glowColor: Color = WaifuThemeTokens.CyanPrimary,
    isActive: Boolean = false,
    cornerRadius: Dp = 14.dp,
    reduceMotion: Boolean? = null,
): Modifier = composed {
    val still = reduceMotion ?: MikaTheme.reduceMotion
    val glowAlpha by animateFloatAsState(
        targetValue = if (isActive) 0.42f else 0f,
        animationSpec = if (still) snap() else tween(durationMillis = 220),
        label = "neon_glow_alpha",
    )
    drawBehind {
        if (glowAlpha <= 0.005f) return@drawBehind
        val spread = 6.dp.toPx()
        val r = cornerRadius.toPx() + spread * 0.5f
        drawRoundRect(
            color = glowColor.copy(alpha = glowAlpha),
            topLeft = Offset(-spread, -spread),
            size = Size(size.width + spread * 2f, size.height + spread * 2f),
            cornerRadius = CornerRadius(r, r),
        )
    }
}

/**
 * 07 Shimmer — sweeping linear highlight clipped to [shape].
 * Stops cleanly with zero infinite transition when [active] is false or [reduceMotion] is true.
 */
fun Modifier.shimmerSweep(
    highlightColor: Color = Color.White.copy(alpha = 0.24f),
    active: Boolean = true,
    shape: Shape,
    durationMs: Int = 1800,
    reduceMotion: Boolean? = null,
): Modifier = composed {
    val still = reduceMotion ?: MikaTheme.reduceMotion
    if (!active || still) return@composed this

    val transition = rememberInfiniteTransition(label = "shimmer_sweep")
    val progress by transition.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer_progress",
    )

    clip(shape).drawWithContent {
        drawContent()
        val bandWidth = size.width * 0.45f
        val startX = (size.width * progress) - bandWidth
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, highlightColor, Color.Transparent),
                start = Offset(startX, 0f),
                end = Offset(startX + bandWidth, size.height),
            ),
        )
    }
}

/**
 * 06 Border Draw — traces a rounded-rectangle perimeter from `0f..1f` using [PathMeasure].
 */
fun Modifier.borderDraw(
    borderColor: Color = WaifuThemeTokens.CyanPrimary,
    progress: Float = 1f,
    cornerRadius: Dp = 14.dp,
    strokeWidth: Dp = 1.5.dp,
): Modifier = drawWithContent {
    drawContent()
    val clamped = progress.coerceIn(0f, 1f)
    if (clamped <= 0f) return@drawWithContent

    val strokePx = strokeWidth.toPx()
    val halfStroke = strokePx / 2f
    val radiusPx = cornerRadius.toPx()
    val fullPath = Path().apply {
        addRoundRect(
            RoundRect(
                left = halfStroke,
                top = halfStroke,
                right = size.width - halfStroke,
                bottom = size.height - halfStroke,
                cornerRadius = CornerRadius(radiusPx, radiusPx),
            ),
        )
    }
    val measure = PathMeasure().apply { setPath(fullPath, forceClosed = true) }
    val segment = Path()
    measure.getSegment(0f, measure.length * clamped, segment, startWithMoveTo = true)
    drawPath(
        path = segment,
        color = borderColor,
        style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}

/**
 * 08 Morphing Arrow — smoothly interpolates a compact chevron into an extended directional arrow.
 */
@Composable
fun MorphingArrowIcon(
    color: Color = WaifuThemeTokens.CyanPrimary,
    expanded: Boolean = false,
    size: Dp = 20.dp,
    reduceMotion: Boolean = MikaTheme.reduceMotion,
    modifier: Modifier = Modifier,
) {
    val t by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 200),
        label = "morphing_arrow_t",
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokePx = 2.dp.toPx()
        val midY = h * 0.5f

        val shaftStartX = w * (0.35f - 0.17f * t)
        val tipX = w * (0.65f + 0.17f * t)
        val headBackX = w * (0.42f + 0.14f * t)
        val headSpan = h * 0.28f

        if (t > 0.05f) {
            drawLine(
                color = color.copy(alpha = t),
                start = Offset(shaftStartX, midY),
                end = Offset(tipX, midY),
                strokeWidth = strokePx,
                cap = StrokeCap.Round,
            )
        }

        drawLine(
            color = color,
            start = Offset(headBackX, midY - headSpan),
            end = Offset(tipX, midY),
            strokeWidth = strokePx,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(headBackX, midY + headSpan),
            end = Offset(tipX, midY),
            strokeWidth = strokePx,
            cap = StrokeCap.Round,
        )
    }
}
