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
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoesai.projectwaifu.ui.theme.MikaTheme
import com.phoesai.projectwaifu.ui.theme.WaifuThemeTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/** Real node categories matching the Memory Graph UI. */
enum class MemoryNodeType(val label: String, val color: Color) {
    PROJECT("PROJECTS", WaifuThemeTokens.GoldHighlight),
    NOTE("NOTES", WaifuThemeTokens.CyanPrimary),
    DOC("DOCS", Color(0xFF10B981)),
    IDEA("IDEAS", Color(0xFFA78BFA)),
    DECISION("DECISIONS", WaifuThemeTokens.CrimsonPrimary),
}

/** A real memory node backed by persisted data (no mock/seed nodes). */
data class MemoryGraphNode(
    val id: String,
    val title: String,
    val type: MemoryNodeType,
    val detail: String = "",
)

/** A real link connecting two existing [MemoryGraphNode]s by ID. */
data class MemoryGraphEdge(
    val fromId: String,
    val toId: String,
)

/**
 * Interactive Sci-Fi Holographic Neural Node Graph for Project Waifu.
 *
 * Visual Language (inspired by Plexus constellation nodes & geometric wireframe orbs):
 * - Deep OLED midnight navy space with subtle volumetric cyan/gold ambient glow
 * - Dynamic triangular plexus mesh connecting nearby real nodes
 * - Animated data-pulse orbs travelling along active neural links (respects [MikaTheme.reduceMotion])
 * - Multi-layered glowing node spheres (radial core bloom + crisp specular center + orbiting ring)
 * - Outer holographic wireframe orbital rings rotating gently behind the cluster
 *
 * Honesty & Zero-Fake-Data Guarantees:
 * - Renders ONLY the real [nodes] and [edges] passed in by the caller.
 * - If [nodes] is empty, renders a clean empty state (never draws fake/demo nodes).
 * - Edges whose source or target node is not in the currently visible filtered set are omitted.
 */
@Composable
fun MemoryGraphView(
    nodes: List<MemoryGraphNode>,
    edges: List<MemoryGraphEdge>,
    onNodeClick: (MemoryGraphNode) -> Unit = {},
    onAddNote: () -> Unit = {},
    onAddDecision: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var selectedFilter by remember { mutableStateOf<MemoryNodeType?>(null) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val reduceMotion = MikaTheme.reduceMotion

    val visibleNodes = remember(nodes, selectedFilter) {
        if (selectedFilter == null) nodes else nodes.filter { it.type == selectedFilter }
    }
    val visibleNodeIds = remember(visibleNodes) { visibleNodes.map { it.id }.toSet() }
    val visibleEdges = remember(edges, visibleNodeIds) {
        edges.filter { it.fromId in visibleNodeIds && it.toId in visibleNodeIds }
    }

    // Gentle orbital rotation & pulse progression (disabled when reduceMotion is active)
    val pulseProgress: Float
    val ringAngle: Float
    if (reduceMotion) {
        pulseProgress = 0.5f
        ringAngle = 0f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "scifi_memory_graph")
        val p by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "data_pulse",
        )
        val r by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 28000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "orbital_ring",
        )
        pulseProgress = p
        ringAngle = r
    }

    val cardShape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(WaifuThemeTokens.MidnightBg)
            .border(1.dp, WaifuThemeTokens.CyanBorder, cardShape)
            .padding(12.dp),
    ) {
        // Filter Chips Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChipItem(
                label = "ALL (${nodes.size})",
                selected = selectedFilter == null,
                accentColor = WaifuThemeTokens.CyanPrimary,
                onClick = { selectedFilter = null },
            )
            MemoryNodeType.entries.forEach { type ->
                val count = nodes.count { it.type == type }
                FilterChipItem(
                    label = "${type.label} ($count)",
                    selected = selectedFilter == type,
                    accentColor = type.color,
                    onClick = { selectedFilter = if (selectedFilter == type) null else type },
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Interactive Sci-Fi Graph Viewport
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF0A1A2F),
                            WaifuThemeTokens.MidnightBg,
                        ),
                    )
                )
                .border(1.dp, WaifuThemeTokens.CyanBorder.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(0.5f, 3.0f)
                        offset += pan
                    }
                },
        ) {
            if (visibleNodes.isEmpty()) {
                // Honest empty state — zero mock/fake nodes or edges
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = if (nodes.isEmpty()) "No memories yet" else "No items in this filter",
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.Monospace,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Real nodes and neural links will appear here once added.",
                        color = Color(0xFF64748B),
                        fontSize = 11.sp,
                    )
                }
            } else {
                // Sci-Fi Holographic Canvas (Zoom + Pan applied via graphicsLayer)
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offset.x,
                            translationY = offset.y,
                        ),
                ) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val center = Offset(cx, cy)
                    val radius = (size.minDimension * 0.34f).coerceAtLeast(64f)

                    // 1. Volumetric center glow bloom (Cyan / Gold subtle nebula)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                WaifuThemeTokens.CyanPrimary.copy(alpha = 0.14f),
                                WaifuThemeTokens.GoldHighlight.copy(alpha = 0.04f),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = radius * 1.45f,
                        ),
                        radius = radius * 1.45f,
                        center = center,
                    )

                    // 2. Subtle deep-space coordinate grid
                    val step = 30.dp.toPx()
                    val gridColor = WaifuThemeTokens.CyanPrimary.copy(alpha = 0.045f)
                    var gx = 0f
                    while (gx <= size.width) {
                        drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                        gx += step
                    }
                    var gy = 0f
                    while (gy <= size.height) {
                        drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                        gy += step
                    }

                    // 3. Rotating holographic orbital wireframe rings
                    rotate(degrees = ringAngle, pivot = center) {
                        drawCircle(
                            color = WaifuThemeTokens.CyanPrimary.copy(alpha = 0.22f),
                            radius = radius * 1.12f,
                            center = center,
                            style = Stroke(
                                width = 1.2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 14f), 0f),
                            ),
                        )
                    }
                    rotate(degrees = -ringAngle * 0.7f, pivot = center) {
                        drawCircle(
                            color = WaifuThemeTokens.GoldHighlight.copy(alpha = 0.18f),
                            radius = radius * 0.72f,
                            center = center,
                            style = Stroke(
                                width = 1.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 18f), 0f),
                            ),
                        )
                    }

                    // 4. Deterministic real node positions (layered orbital distribution)
                    val positions = mutableMapOf<String, Offset>()
                    when (visibleNodes.size) {
                        1 -> positions[visibleNodes[0].id] = center
                        2 -> {
                            positions[visibleNodes[0].id] = Offset(cx - radius * 0.65f, cy)
                            positions[visibleNodes[1].id] = Offset(cx + radius * 0.65f, cy)
                        }
                        else -> {
                            visibleNodes.forEachIndexed { index, node ->
                                val ringFactor = if (visibleNodes.size > 6 && index % 2 == 1) 0.68f else 1.0f
                                val angle = (2 * PI * index / visibleNodes.size) - (PI / 2)
                                positions[node.id] = Offset(
                                    x = cx + (cos(angle) * radius * ringFactor).toFloat(),
                                    y = cy + (sin(angle) * radius * ringFactor).toFloat(),
                                )
                            }
                        }
                    }

                    // 5. Subtle translucent plexus triangles connecting nearby real nodes
                    if (visibleNodes.size >= 3) {
                        val posList = visibleNodes.mapNotNull { positions[it.id] }
                        val maxDist = radius * 1.25f
                        for (i in posList.indices) {
                            for (j in i + 1 until posList.size) {
                                val d12 = hypot(posList[i].x - posList[j].x, posList[i].y - posList[j].y)
                                if (d12 > maxDist) continue
                                // Soft constellation filament
                                drawLine(
                                    color = WaifuThemeTokens.CyanPrimary.copy(alpha = 0.12f),
                                    start = posList[i],
                                    end = posList[j],
                                    strokeWidth = 0.8.dp.toPx(),
                                )
                                for (k in j + 1 until posList.size) {
                                    val d23 = hypot(posList[j].x - posList[k].x, posList[j].y - posList[k].y)
                                    val d13 = hypot(posList[i].x - posList[k].x, posList[i].y - posList[k].y)
                                    if (d23 <= maxDist && d13 <= maxDist) {
                                        val triangle = Path().apply {
                                            moveTo(posList[i].x, posList[i].y)
                                            lineTo(posList[j].x, posList[j].y)
                                            lineTo(posList[k].x, posList[k].y)
                                            close()
                                        }
                                        drawPath(
                                            path = triangle,
                                            color = WaifuThemeTokens.CyanPrimary.copy(alpha = 0.035f),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 6. Real persisted edges + animated glowing data-pulse orb
                    visibleEdges.forEachIndexed { idx, edge ->
                        val start = positions[edge.fromId]
                        val end = positions[edge.toId]
                        if (start != null && end != null) {
                            // Outer glow beam
                            drawLine(
                                color = WaifuThemeTokens.GoldHighlight.copy(alpha = 0.25f),
                                start = start,
                                end = end,
                                strokeWidth = 4.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                            // Crisp core beam
                            drawLine(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        WaifuThemeTokens.CyanPrimary.copy(alpha = 0.85f),
                                        WaifuThemeTokens.GoldHighlight.copy(alpha = 0.9f),
                                    ),
                                    start = start,
                                    end = end,
                                ),
                                start = start,
                                end = end,
                                strokeWidth = 1.6.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                            // Travelling energy pulse particle along the edge
                            val t = (pulseProgress + idx * 0.27f) % 1f
                            val pulsePos = Offset(
                                x = start.x + (end.x - start.x) * t,
                                y = start.y + (end.y - start.y) * t,
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.9f),
                                radius = 2.6.dp.toPx(),
                                center = pulsePos,
                            )
                            drawCircle(
                                color = WaifuThemeTokens.GoldHighlight.copy(alpha = 0.45f),
                                radius = 6.dp.toPx(),
                                center = pulsePos,
                            )
                        }
                    }

                    // 7. Multi-layered glowing Sci-Fi nodes
                    visibleNodes.forEachIndexed { index, node ->
                        val pos = positions[node.id] ?: return@forEachIndexed
                        val nodeColor = node.type.color
                        val outerBloomRadius = 28.dp.toPx()
                        val ringRadius = 17.dp.toPx()

                        // Outer radial bloom
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    nodeColor.copy(alpha = 0.42f),
                                    nodeColor.copy(alpha = 0.08f),
                                    Color.Transparent,
                                ),
                                center = pos,
                                radius = outerBloomRadius,
                            ),
                            radius = outerBloomRadius,
                            center = pos,
                        )

                        // Dark core backing
                        drawCircle(
                            color = WaifuThemeTokens.MidnightBg.copy(alpha = 0.85f),
                            radius = ringRadius,
                            center = pos,
                        )

                        // Segmented rotating HUD ring around each node
                        rotate(
                            degrees = ringAngle * (if (index % 2 == 0) 2.5f else -2.5f),
                            pivot = pos,
                        ) {
                            drawCircle(
                                color = nodeColor.copy(alpha = 0.85f),
                                radius = ringRadius,
                                center = pos,
                                style = Stroke(
                                    width = 1.6.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f), 0f),
                                    cap = StrokeCap.Round,
                                ),
                            )
                        }

                        // Glowing inner ring
                        drawCircle(
                            color = nodeColor.copy(alpha = 0.45f),
                            radius = 10.dp.toPx(),
                            center = pos,
                            style = Stroke(width = 1.dp.toPx()),
                        )

                        // Specular white-hot energy core
                        drawCircle(
                            color = nodeColor,
                            radius = 5.5.dp.toPx(),
                            center = pos,
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.92f),
                            radius = 2.4.dp.toPx(),
                            center = pos,
                        )
                    }
                }

                // Compact node legend pills at bottom-left for tap interaction & readability
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    visibleNodes.forEach { node ->
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(WaifuThemeTokens.MidnightBg.copy(alpha = 0.88f))
                                .border(1.dp, node.type.color.copy(alpha = 0.6f), RoundedCornerShape(50))
                                .clickable { onNodeClick(node) }
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(node.type.color),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = node.title,
                                color = Color(0xFFF1F5F9),
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Zoom Controls (+ / - / Reset / %)
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(WaifuThemeTokens.MidnightBg.copy(alpha = 0.88f))
                    .border(1.dp, WaifuThemeTokens.CyanBorder, RoundedCornerShape(10.dp))
                    .padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ZoomButton("+") { scale = (scale + 0.25f).coerceAtMost(3.0f) }
                ZoomButton("−") { scale = (scale - 0.25f).coerceAtLeast(0.5f) }
                ZoomButton("↺") {
                    scale = 1f
                    offset = Offset.Zero
                }
                Text(
                    text = "${(scale * 100).roundToInt()}%",
                    color = WaifuThemeTokens.CyanPrimary,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick Actions Row (+ NOTE / + DECISION)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(WaifuThemeTokens.CyanPrimary)
                    .clickable(onClick = onAddNote)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "+ NOTE",
                    color = Color(0xFF041018),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(WaifuThemeTokens.CrimsonPrimary)
                    .clickable(onClick = onAddDecision)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "+ DECISION",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                )
            }
        }
    }
}

@Composable
private fun FilterChipItem(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) accentColor else WaifuThemeTokens.MidnightSurface)
            .border(1.dp, accentColor.copy(alpha = if (selected) 1f else 0.4f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            text = label,
            color = if (selected) Color(0xFF041018) else Color(0xFFCBD5E1),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
        )
    }
}

@Composable
private fun ZoomButton(symbol: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(WaifuThemeTokens.MidnightSurface)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = symbol,
            color = Color(0xFFF1F5F9),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}
