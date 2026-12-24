package com.phoesai.projectwaifu.ui.components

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoesai.projectwaifu.ui.theme.WaifuThemeTokens
import kotlin.math.PI
import kotlin.math.cos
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
 * Interactive Memory Tree / Graph View for Project Waifu — Mika Edition (Task 2B).
 *
 * Honesty & Zero-Fake-Data Guarantees:
 * - Renders ONLY the real [nodes] and [edges] passed in by the caller.
 * - If [nodes] is empty, renders a clean empty state (never draws fake/demo nodes).
 * - If 2 nodes exist with 1 edge, draws exactly those 2 nodes and 1 connection.
 * - Edges whose source or target node is not in the currently visible filtered set are omitted.
 *
 * Controls:
 * - Category filter chips (`ALL`, `PROJECTS`, `NOTES`, `DOCS`, `IDEAS`, `DECISIONS`)
 * - Pinch-to-zoom, pan gestures, and explicit `+` / `-` / `Reset` zoom controls (`0.5x` – `3.0x`)
 * - `+ NOTE` and `+ DECISION` quick-action buttons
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

    val visibleNodes = remember(nodes, selectedFilter) {
        if (selectedFilter == null) nodes else nodes.filter { it.type == selectedFilter }
    }
    val visibleNodeIds = remember(visibleNodes) { visibleNodes.map { it.id }.toSet() }
    val visibleEdges = remember(edges, visibleNodeIds) {
        edges.filter { it.fromId in visibleNodeIds && it.toId in visibleNodeIds }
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

        // Interactive Graph Viewport
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(WaifuThemeTokens.MidnightSurface)
                .border(1.dp, WaifuThemeTokens.MidnightGrid.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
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
                        text = "Real nodes and links will appear here once added.",
                        color = Color(0xFF64748B),
                        fontSize = 11.sp,
                    )
                }
            } else {
                // Graph Canvas (Zoom + Pan applied via graphicsLayer)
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
                    val radius = (size.minDimension * 0.34f).coerceAtLeast(60f)

                    // Subtle grid
                    val step = 28.dp.toPx()
                    val gridColor = WaifuThemeTokens.CyanPrimary.copy(alpha = 0.06f)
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

                    // Compute deterministic node positions (1 = center, 2 = horizontal pair, 3+ = circle)
                    val positions = mutableMapOf<String, Offset>()
                    when (visibleNodes.size) {
                        1 -> positions[visibleNodes[0].id] = Offset(cx, cy)
                        2 -> {
                            positions[visibleNodes[0].id] = Offset(cx - radius * 0.65f, cy)
                            positions[visibleNodes[1].id] = Offset(cx + radius * 0.65f, cy)
                        }
                        else -> {
                            visibleNodes.forEachIndexed { index, node ->
                                val angle = (2 * PI * index / visibleNodes.size) - (PI / 2)
                                positions[node.id] = Offset(
                                    x = cx + (cos(angle) * radius).toFloat(),
                                    y = cy + (sin(angle) * radius).toFloat(),
                                )
                            }
                        }
                    }

                    // Draw ONLY real existing edges
                    visibleEdges.forEach { edge ->
                        val start = positions[edge.fromId]
                        val end = positions[edge.toId]
                        if (start != null && end != null) {
                            drawLine(
                                color = WaifuThemeTokens.GoldHighlight.copy(alpha = 0.65f),
                                start = start,
                                end = end,
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f),
                            )
                        }
                    }

                    // Draw real nodes
                    visibleNodes.forEach { node ->
                        val pos = positions[node.id] ?: return@forEach
                        val nodeColor = node.type.color
                        drawCircle(
                            color = nodeColor.copy(alpha = 0.18f),
                            radius = 18.dp.toPx(),
                            center = pos,
                        )
                        drawCircle(
                            color = nodeColor,
                            radius = 18.dp.toPx(),
                            center = pos,
                            style = Stroke(width = 2.dp.toPx()),
                        )
                        drawCircle(
                            color = nodeColor,
                            radius = 5.dp.toPx(),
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
