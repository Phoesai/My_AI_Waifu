package com.phoesai.projectwaifu.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.phoesai.projectwaifu.R
import com.phoesai.projectwaifu.settings.FeatureFlags
import com.phoesai.projectwaifu.ui.theme.LogoImage
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Project Waifu brand logo. Uses the user's custom uploaded logo when configured,
 * falling back to the Quantum Cube vector drawable (`R.drawable.mika_launcher_foreground`).
 */
@Composable
fun WaifuLogo(
    size: Dp,
    modifier: Modifier = Modifier,
    corner: Dp = size * 0.28f,
    shape: Shape = RoundedCornerShape(corner),
) {
    Image(
        rememberWaifuLogoPainter(),
        contentDescription = "Project Waifu",
        modifier.size(size).clip(shape),
        contentScale = ContentScale.Crop,
    )
}

/**
 * Active Project Waifu logo painter: returns the custom uploaded logo if set,
 * otherwise falls back to the Quantum Cube vector artwork.
 */
@Composable
fun rememberWaifuLogoPainter(): Painter {
    val context = LocalContext.current
    val flags = remember(context) { FeatureFlags.get(context) }
    val version by remember(flags) { flags.logoVersionChanges() }.collectAsState(flags.logoVersion())
    val image by produceState(LogoImage.cachedFor(version), version) {
        value = withContext(Dispatchers.IO) { LogoImage.load(context, version) }
    }
    val fallback = painterResource(R.drawable.mika_launcher_foreground)
    val custom = image ?: return fallback
    return remember(custom) { BitmapPainter(custom) }
}

/** Backward-compatible alias for [WaifuLogo]. */
@Composable
fun MikaLogo(size: Dp, modifier: Modifier = Modifier, corner: Dp = size * 0.28f, shape: Shape = RoundedCornerShape(corner)) =
    WaifuLogo(size = size, modifier = modifier, corner = corner, shape = shape)

/** Backward-compatible alias for [rememberWaifuLogoPainter]. */
@Composable
fun rememberMikaLogoPainter(): Painter = rememberWaifuLogoPainter()

/**
 * 超椭圆(|x|^5 + |y|^5 = 1):曲率连续变化,角比普通圆角饱满、边更挺,和系统图标一个语言。
 * 侧栏刊头的 logo 用它;用户换成自己的图也裁成这个形状。
 */
object SquircleShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = Path()
        val rx = size.width / 2
        val ry = size.height / 2
        val steps = 96
        for (i in 0 until steps) {
            val t = 2 * Math.PI * i / steps
            val c = cos(t)
            val s = sin(t)
            val x = rx + rx * sign(c) * abs(c).pow(2.0 / 5)
            val y = ry + ry * sign(s) * abs(s).pow(2.0 / 5)
            if (i == 0) path.moveTo(x.toFloat(), y.toFloat()) else path.lineTo(x.toFloat(), y.toFloat())
        }
        path.close()
        return Outline.Generic(path)
    }
}
