package com.phoesai.projectwaifu.ui.components.cockpit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoesai.projectwaifu.ui.components.FloatingWaifuAvatarHud
import com.phoesai.projectwaifu.ui.components.GlassPanelMaterial
import com.phoesai.projectwaifu.ui.components.MikaGlass
import com.phoesai.projectwaifu.ui.components.chamferedCornerShape
import com.phoesai.projectwaifu.ui.components.chamferedPanelShape
import com.phoesai.projectwaifu.ui.components.hudSchematicGrid
import com.phoesai.projectwaifu.ui.theme.MikaTheme
import com.phoesai.projectwaifu.ui.theme.WaifuThemeTokens
import com.phoesai.projectwaifu.ui.theme.withProjectWaifuBurmeseTypography

/**
 * Real-state-only telemetry snapshot for [WaifuBentoDashboard].
 * Every metric is optional (`null` renders an honest "—" placeholder with 0% arc — never fake telemetry).
 */
@Immutable
data class WaifuTelemetrySnapshot(
    val statusHeadline: String = "READY",
    val voiceStateLabel: String = "STANDBY",
    val activeModelLabel: String? = null,
    val activeToolLabel: String? = null,
    val latencyMs: Int? = null,
    val heapUsedMb: Int? = null,
    val heapTotalMb: Int? = null,
    val audioAmplitude: Float = 0f,
    val isActive: Boolean = false,
) {
    val heapFraction: Float?
        get() = if (heapUsedMb != null && heapTotalMb != null && heapTotalMb > 0) {
            (heapUsedMb.toFloat() / heapTotalMb.toFloat()).coerceIn(0f, 1f)
        } else {
            null
        }

    /** Normalized latency bar ratio (`0f..1f` mapped against a 1500 ms ceiling). */
    val latencyFraction: Float?
        get() = latencyMs?.takeIf { it >= 0 }?.let { (it / 1500f).coerceIn(0f, 1f) }
}

/**
 * Project Waifu Bento Grid cockpit dashboard featuring:
 * - Giant Type hero tile wired to [FloatingWaifuAvatarHud]
 * - 4-column arc gauge row (real runtime values only)
 * - 12-segment stepped bars for real heap memory & latency bus
 * - Native chamfered Liquid Glass over the OLED `#05070D` dual-scale grid backdrop
 */
@Composable
fun WaifuBentoDashboard(
    characterName: String,
    avatarFilePath: String?,
    primaryColor: Color = WaifuThemeTokens.CyanPrimary,
    secondaryColor: Color = WaifuThemeTokens.GoldHighlight,
    telemetry: WaifuTelemetrySnapshot = WaifuTelemetrySnapshot(),
    reduceMotion: Boolean = MikaTheme.reduceMotion,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .hudSchematicGrid(accentColor = primaryColor, backgroundColor = WaifuThemeTokens.OledBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. Giant Type Hero Tile
        MikaGlass(
            shape = chamferedPanelShape(16.dp),
            material = GlassPanelMaterial,
            accentColor = primaryColor,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WaifuThemeTokens.MidnightSurface.copy(alpha = 0.92f))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                FloatingWaifuAvatarHud(
                    characterName = characterName,
                    primaryColor = primaryColor,
                    secondaryColor = secondaryColor,
                    avatarFilePath = avatarFilePath,
                    isActive = telemetry.isActive,
                    audioAmplitude = telemetry.audioAmplitude,
                    reduceMotion = reduceMotion,
                    size = 76.dp,
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = characterName.ifBlank { "Project Waifu" },
                        style = TextStyle(
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                        ).withProjectWaifuBurmeseTypography(characterName),
                        color = Color(0xFFF1F5F9),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = telemetry.statusHeadline,
                        style = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.2.sp,
                        ).withProjectWaifuBurmeseTypography(telemetry.statusHeadline),
                        color = primaryColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val subtitle = telemetry.activeToolLabel?.takeIf { it.isNotBlank() }
                        ?: telemetry.activeModelLabel?.takeIf { it.isNotBlank() }
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = TextStyle(fontSize = 11.sp).withProjectWaifuBurmeseTypography(subtitle),
                            color = WaifuThemeTokens.MikasaSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // 2. 4-Column Arc Gauges (real telemetry only; null -> "—")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TelemetryArcTile(
                title = "VOICE",
                valueLabel = telemetry.voiceStateLabel,
                fraction = if (telemetry.isActive) telemetry.audioAmplitude.coerceIn(0.15f, 1f) else 0f,
                accentColor = primaryColor,
                modifier = Modifier.weight(1f),
            )
            TelemetryArcTile(
                title = "MODEL",
                valueLabel = telemetry.activeModelLabel?.take(6) ?: "—",
                fraction = if (!telemetry.activeModelLabel.isNullOrBlank()) 1f else 0f,
                accentColor = secondaryColor,
                modifier = Modifier.weight(1f),
            )
            TelemetryArcTile(
                title = "HEAP",
                valueLabel = telemetry.heapUsedMb?.let { "${it}M" } ?: "—",
                fraction = telemetry.heapFraction ?: 0f,
                accentColor = primaryColor,
                modifier = Modifier.weight(1f),
            )
            TelemetryArcTile(
                title = "RTT",
                valueLabel = telemetry.latencyMs?.let { "${it}ms" } ?: "—",
                fraction = telemetry.latencyFraction ?: 0f,
                accentColor = secondaryColor,
                modifier = Modifier.weight(1f),
            )
        }

        // 3. 12-Segment Stepped Telemetry Bars
        MikaGlass(
            shape = chamferedCornerShape(14.dp),
            material = GlassPanelMaterial,
            accentColor = secondaryColor,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WaifuThemeTokens.MidnightSurface.copy(alpha = 0.92f))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SegmentedTelemetryBar(
                    label = "HEAP LOAD",
                    valueText = telemetry.heapFraction?.let { "${(it * 100).toInt()}%" } ?: "—",
                    fraction = telemetry.heapFraction ?: 0f,
                    activeColor = primaryColor,
                    modifier = Modifier.weight(1f),
                )
                SegmentedTelemetryBar(
                    label = "LATENCY BUS",
                    valueText = telemetry.latencyMs?.let { "$it ms" } ?: "—",
                    fraction = telemetry.latencyFraction ?: 0f,
                    activeColor = secondaryColor,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun TelemetryArcTile(
    title: String,
    valueLabel: String,
    fraction: Float,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val clamped = fraction.coerceIn(0f, 1f)
    MikaGlass(
        shape = RoundedCornerShape(12.dp),
        material = GlassPanelMaterial,
        accentColor = accentColor.copy(alpha = 0.7f),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(WaifuThemeTokens.MidnightSurface.copy(alpha = 0.92f))
                .padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = TextStyle(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                ),
                color = WaifuThemeTokens.MikasaSlate,
                maxLines = 1,
            )
            Box(
                modifier = Modifier.size(44.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 3.5.dp.toPx()
                    val topLeft = Offset(strokePx / 2f, strokePx / 2f)
                    val arcSize = Size(size.width - strokePx, size.height - strokePx)
                    drawArc(
                        color = accentColor.copy(alpha = 0.16f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx),
                    )
                    if (clamped > 0f) {
                        drawArc(
                            color = accentColor,
                            startAngle = -90f,
                            sweepAngle = 360f * clamped,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round),
                        )
                    }
                }
                Text(
                    text = valueLabel,
                    style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        .withProjectWaifuBurmeseTypography(valueLabel),
                    color = if (clamped > 0f) Color(0xFFF1F5F9) else WaifuThemeTokens.MikasaSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * 12-segment stepped telemetry bar driven strictly by real [fraction] (`0f..1f`).
 */
@Composable
fun SegmentedTelemetryBar(
    label: String,
    valueText: String,
    fraction: Float,
    activeColor: Color = WaifuThemeTokens.CyanPrimary,
    segments: Int = 12,
    modifier: Modifier = Modifier,
) {
    val activeCount = if (fraction <= 0f) 0 else (fraction.coerceIn(0f, 1f) * segments).toInt().coerceIn(1, segments)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
                color = WaifuThemeTokens.MikasaSlate,
                maxLines = 1,
            )
            Text(
                text = valueText,
                style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    .withProjectWaifuBurmeseTypography(valueText),
                color = if (activeCount > 0) activeColor else WaifuThemeTokens.MikasaSlate,
                maxLines = 1,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            repeat(segments) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (index < activeCount) activeColor else activeColor.copy(alpha = 0.14f),
                        ),
                )
            }
        }
    }
}
