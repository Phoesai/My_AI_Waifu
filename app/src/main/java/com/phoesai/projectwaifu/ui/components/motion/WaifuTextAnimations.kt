package com.phoesai.projectwaifu.ui.components.motion

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import com.phoesai.projectwaifu.ui.theme.BurmeseTypography
import com.phoesai.projectwaifu.ui.theme.MikaTheme
import com.phoesai.projectwaifu.ui.theme.withBurmeseLineHeight
import kotlinx.coroutines.delay

private const val SCRAMBLE_GLYPHS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789#$%*"

/**
 * Scramble Decode text reveal for Latin labels and status tags.
 * Automatically skips glyph scrambling for Myanmar Unicode (uses clean fade-in instead so
 * stacked consonants and vowel conjuncts never break) and honors [reduceMotion].
 */
@Composable
fun ScrambleDecodeText(
    text: String,
    style: TextStyle,
    color: Color,
    triggerKey: Any = text,
    durationMs: Int = 420,
    reduceMotion: Boolean = MikaTheme.reduceMotion,
    modifier: Modifier = Modifier,
) {
    val isBurmese = remember(text) { BurmeseTypography.containsBurmese(text) }
    var displayed by remember(text, triggerKey) {
        mutableStateOf(if (reduceMotion || isBurmese) text else "")
    }
    var visible by remember(text, triggerKey) { mutableStateOf(reduceMotion || !isBurmese) }

    LaunchedEffect(text, triggerKey, reduceMotion, isBurmese) {
        if (reduceMotion || text.isEmpty()) {
            displayed = text
            visible = true
            return@LaunchedEffect
        }
        if (isBurmese) {
            displayed = text
            visible = true
            return@LaunchedEffect
        }
        val steps = maxOf(6, text.length)
        val stepDelay = (durationMs / steps).toLong().coerceAtLeast(16L)
        for (step in 1..steps) {
            val revealedCount = (text.length * step) / steps
            displayed = buildString(text.length) {
                for (i in text.indices) {
                    val ch = text[i]
                    when {
                        ch.isWhitespace() || i < revealedCount -> append(ch)
                        else -> append(SCRAMBLE_GLYPHS[(i + step) % SCRAMBLE_GLYPHS.length])
                    }
                }
            }
            delay(stepDelay)
        }
        displayed = text
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = durationMs),
        label = "scramble_alpha",
    )

    Text(
        text = displayed,
        style = style.withBurmeseLineHeight(text),
        color = color,
        modifier = modifier.graphicsLayer { this.alpha = if (isBurmese) alpha else 1f },
    )
}

/**
 * Typewriter / Word Stagger reveal synced to real text entrance.
 * For Myanmar Unicode, reveals by space-separated words instead of slicing mid-syllable.
 */
@Composable
fun TypewriterRevealText(
    text: String,
    style: TextStyle,
    color: Color,
    triggerKey: Any = text,
    stepDelayMs: Long = 28L,
    reduceMotion: Boolean = MikaTheme.reduceMotion,
    modifier: Modifier = Modifier,
) {
    val isBurmese = remember(text) { BurmeseTypography.containsBurmese(text) }
    var displayed by remember(text, triggerKey) { mutableStateOf(if (reduceMotion) text else "") }

    LaunchedEffect(text, triggerKey, reduceMotion, isBurmese) {
        if (reduceMotion || text.isEmpty()) {
            displayed = text
            return@LaunchedEffect
        }
        if (isBurmese) {
            val words = text.split(' ')
            val builder = StringBuilder()
            for (i in words.indices) {
                if (i > 0) builder.append(' ')
                builder.append(words[i])
                displayed = builder.toString()
                delay((stepDelayMs * 3L).coerceAtLeast(40L))
            }
        } else {
            for (i in 1..text.length) {
                displayed = text.substring(0, i)
                delay(stepDelayMs)
            }
        }
        displayed = text
    }

    Text(
        text = displayed,
        style = style.withBurmeseLineHeight(text),
        color = color,
        modifier = modifier,
    )
}

/**
 * Blur In text transition using AGSL/RenderEffect blur on Android 12+ (API 31+)
 * with alpha-only fallback below API 31 and instant snap when [reduceMotion] is true.
 */
@Composable
fun BlurInText(
    text: String,
    style: TextStyle,
    color: Color,
    visible: Boolean = true,
    durationMs: Int = 360,
    reduceMotion: Boolean = MikaTheme.reduceMotion,
    modifier: Modifier = Modifier,
) {
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = durationMs),
        label = "blur_in_progress",
    )

    Text(
        text = text,
        style = style.withBurmeseLineHeight(text),
        color = color,
        modifier = modifier.graphicsLayer {
            alpha = progress
            val blurRadius = (1f - progress) * 14f
            if (!reduceMotion && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadius > 0.5f) {
                renderEffect = RenderEffect.createBlurEffect(
                    blurRadius,
                    blurRadius,
                    Shader.TileMode.CLAMP,
                ).asComposeRenderEffect()
            } else {
                renderEffect = null
            }
        },
    )
}

/**
 * CountUp numeric text tween for real measured telemetry (e.g., latency ms, counts).
 */
@Composable
fun CountUpText(
    targetValue: Int,
    suffix: String = "",
    style: TextStyle,
    color: Color,
    durationMs: Int = 450,
    reduceMotion: Boolean = MikaTheme.reduceMotion,
    modifier: Modifier = Modifier,
) {
    val animatedValue by animateIntAsState(
        targetValue = targetValue,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = durationMs),
        label = "count_up_value",
    )

    Text(
        text = "$animatedValue$suffix",
        style = style,
        color = color,
        modifier = modifier,
    )
}
