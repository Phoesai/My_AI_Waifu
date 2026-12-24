package com.phoesai.projectwaifu.ui.components

import android.graphics.BitmapFactory
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FloatingWaifuAvatarHud(
    characterName: String,
    primaryColor: Color,
    secondaryColor: Color,
    avatarFilePath: String?,
    isActive: Boolean = false,
    size: Dp = 68.dp,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sci_fi_hud")

    val outerDuration = if (isActive) 3200 else 9000
    val innerDuration = if (isActive) 2200 else 6500

    val outerAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = outerDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "outer_ring",
    )

    val innerAngle by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = innerDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "inner_ring",
    )

    val avatarBitmap = remember(avatarFilePath) {
        if (!avatarFilePath.isNullOrBlank()) {
            val file = File(avatarFilePath)
            if (file.exists()) {
                BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
            } else null
        } else null
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeOuter = 2.dp.toPx()
            val strokeInner = 1.6.dp.toPx()
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val outerRadius = this.size.minDimension / 2f - strokeOuter
            val innerRadius = outerRadius - 5.dp.toPx()

            drawCircle(
                color = Color(0xCC05070D),
                radius = outerRadius + 1.dp.toPx(),
                center = center,
            )

            rotate(degrees = outerAngle, pivot = center) {
                drawCircle(
                    color = secondaryColor.copy(alpha = 0.55f),
                    radius = outerRadius,
                    center = center,
                    style = Stroke(
                        width = strokeOuter,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f),
                        cap = StrokeCap.Round,
                    ),
                )
                val dotRad = -PI / 4.0
                val dotOffset = Offset(
                    x = center.x + (outerRadius * cos(dotRad)).toFloat(),
                    y = center.y + (outerRadius * sin(dotRad)).toFloat(),
                )
                drawCircle(color = primaryColor, radius = 3.dp.toPx(), center = dotOffset)
            }

            rotate(degrees = innerAngle, pivot = center) {
                val topLeft = Offset(center.x - innerRadius, center.y - innerRadius)
                val arcSize = Size(innerRadius * 2f, innerRadius * 2f)
                val arcStroke = Stroke(width = strokeInner, cap = StrokeCap.Round)

                drawArc(
                    color = primaryColor,
                    startAngle = 0f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = arcStroke,
                )
                drawArc(
                    color = secondaryColor,
                    startAngle = 120f,
                    sweepAngle = 80f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = arcStroke,
                )
                drawArc(
                    color = primaryColor.copy(alpha = 0.8f),
                    startAngle = 240f,
                    sweepAngle = 65f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = arcStroke,
                )
            }
        }

        Box(
            modifier = Modifier
                .size(size * 0.70f)
                .clip(CircleShape)
                .background(Color(0xFF0B1120)),
            contentAlignment = Alignment.Center,
        ) {
            if (avatarBitmap != null) {
                Image(
                    bitmap = avatarBitmap,
                    contentDescription = "$characterName avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text(
                    text = characterName.take(1).uppercase(),
                    color = primaryColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
