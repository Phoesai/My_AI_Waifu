package com.phoesai.projectwaifu.ui.components.cockpit

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoesai.projectwaifu.ui.components.MemoryGraphEdge
import com.phoesai.projectwaifu.ui.components.MemoryGraphNode
import com.phoesai.projectwaifu.ui.components.MemoryGraphView
import com.phoesai.projectwaifu.ui.components.MemoryNodeType
import com.phoesai.projectwaifu.ui.components.hudSchematicGrid
import com.phoesai.projectwaifu.ui.theme.WaifuThemeTokens
import com.phoesai.projectwaifu.ui.theme.withProjectWaifuBurmeseTypography
import org.json.JSONArray
import org.json.JSONObject

private const val BRAIN_PREFS = "project_waifu_brain_nodes"
private const val KEY_NODES = "nodes_json"

private enum class BrainViewMode { GRAPH, MATRIX }

/**
 * Full-screen OLED `#05070D` Brain & Memory Graph cockpit overlay (PR C).
 *
 * Wraps the existing [MemoryGraphView] with:
 * - Real `GRAPH` / `MATRIX` view toggle
 * - Automatic inclusion of real user [projectNames] as `PROJECT` nodes
 * - Locally persisted `NOTE` / `DECISION` entries created via `+ NOTE` / `+ DECISION`
 * - Honest empty state (zero mock/demo nodes)
 */
@Composable
fun WaifuBrainOverlay(
    projectNames: List<String>,
    accentColor: Color = WaifuThemeTokens.CyanPrimary,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var viewMode by remember { mutableStateOf(BrainViewMode.GRAPH) }
    var searchQuery by remember { mutableStateOf("") }
    var savedNodes by remember(context) { mutableStateOf(loadSavedBrainNodes(context)) }
    var selectedNode by remember { mutableStateOf<MemoryGraphNode?>(null) }
    var pendingAddType by remember { mutableStateOf<MemoryNodeType?>(null) }
    var draftTitle by remember { mutableStateOf("") }
    var draftDetail by remember { mutableStateOf("") }

    val projectNodes = remember(projectNames) {
        projectNames.distinct().mapIndexed { idx, name ->
            MemoryGraphNode(
                id = "proj_$idx",
                title = name,
                type = MemoryNodeType.PROJECT,
                detail = "Active workspace project",
            )
        }
    }
    val allNodes = remember(projectNodes, savedNodes) { projectNodes + savedNodes }
    val filteredNodes = remember(allNodes, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) allNodes else allNodes.filter {
            it.title.contains(q, ignoreCase = true) || it.detail.contains(q, ignoreCase = true)
        }
    }
    val edges = remember(filteredNodes) {
        buildList {
            val projects = filteredNodes.filter { it.type == MemoryNodeType.PROJECT }
            val others = filteredNodes.filter { it.type != MemoryNodeType.PROJECT }
            if (projects.isNotEmpty()) {
                val hub = projects.first()
                others.forEach { node -> add(MemoryGraphEdge(hub.id, node.id)) }
                projects.drop(1).forEach { node -> add(MemoryGraphEdge(hub.id, node.id)) }
            } else if (filteredNodes.size >= 2) {
                for (i in 0 until filteredNodes.lastIndex) {
                    add(MemoryGraphEdge(filteredNodes[i].id, filteredNodes[i + 1].id))
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .hudSchematicGrid(accentColor = accentColor, backgroundColor = WaifuThemeTokens.OledBackground)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Header + GRAPH / MATRIX Toggle + Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "BRAIN",
                        color = accentColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.2.sp,
                    )
                    Text(
                        text = "${allNodes.size} NODES",
                        color = WaifuThemeTokens.MikasaSlate,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    BrainModePill("GRAPH", viewMode == BrainViewMode.GRAPH, accentColor) { viewMode = BrainViewMode.GRAPH }
                    BrainModePill("MATRIX", viewMode == BrainViewMode.MATRIX, accentColor) { viewMode = BrainViewMode.MATRIX }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(WaifuThemeTokens.MidnightSurface)
                            .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .clickable(onClick = onClose)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text("✕", color = Color(0xFFF1F5F9), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search nodes & projects…", color = WaifuThemeTokens.MikasaSlate, fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            if (viewMode == BrainViewMode.GRAPH) {
                MemoryGraphView(
                    nodes = filteredNodes,
                    edges = edges,
                    onNodeClick = { selectedNode = it },
                    onAddNote = {
                        draftTitle = ""
                        draftDetail = ""
                        pendingAddType = MemoryNodeType.NOTE
                    },
                    onAddDecision = {
                        draftTitle = ""
                        draftDetail = ""
                        pendingAddType = MemoryNodeType.DECISION
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                // MATRIX list view
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (filteredNodes.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(WaifuThemeTokens.MidnightSurface)
                                    .border(1.dp, accentColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                    .padding(20.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "No memory nodes yet. Tap + NOTE or + DECISION to add one.",
                                    color = WaifuThemeTokens.MikasaSlate,
                                    fontSize = 12.sp,
                                )
                            }
                        }
                    } else {
                        items(filteredNodes, key = { it.id }) { node ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(WaifuThemeTokens.MidnightSurface)
                                    .border(1.dp, node.type.color.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                    .clickable { selectedNode = node }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(Modifier.size(10.dp).clip(CircleShape).background(node.type.color))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = node.title,
                                        color = Color(0xFFF1F5F9),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (node.detail.isNotBlank()) {
                                        Text(
                                            text = node.detail,
                                            color = WaifuThemeTokens.MikasaSlate,
                                            fontSize = 11.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                Text(
                                    text = node.type.label,
                                    color = node.type.color,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(WaifuThemeTokens.CyanPrimary)
                            .clickable {
                                draftTitle = ""
                                draftDetail = ""
                                pendingAddType = MemoryNodeType.NOTE
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text("+ NOTE", color = Color(0xFF041018), fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(WaifuThemeTokens.CrimsonPrimary)
                            .clickable {
                                draftTitle = ""
                                draftDetail = ""
                                pendingAddType = MemoryNodeType.DECISION
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text("+ DECISION", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }

    pendingAddType?.let { nodeType ->
        AlertDialog(
            onDismissRequest = { pendingAddType = null },
            title = { Text("Add ${nodeType.name}", color = nodeType.color) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = draftTitle,
                        onValueChange = { draftTitle = it },
                        label = { Text("Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = draftDetail,
                        onValueChange = { draftDetail = it },
                        label = { Text("Details (optional)") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = draftTitle.isNotBlank(),
                    onClick = {
                        val created = MemoryGraphNode(
                            id = "mem_${System.currentTimeMillis()}",
                            title = draftTitle.trim(),
                            type = nodeType,
                            detail = draftDetail.trim(),
                        )
                        val updated = savedNodes + created
                        savedNodes = updated
                        persistBrainNodes(context, updated)
                        pendingAddType = null
                    },
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { pendingAddType = null }) { Text("Cancel") }
            },
        )
    }

    selectedNode?.let { node ->
        AlertDialog(
            onDismissRequest = { selectedNode = null },
            title = { Text(node.title, color = node.type.color) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(node.type.label, color = node.type.color, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = node.detail.ifBlank { "No additional details." },
                        color = Color(0xFFE2E8F0),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedNode = null }) { Text("Close") }
            },
        )
    }
}

@Composable
private fun BrainModePill(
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

private fun loadSavedBrainNodes(context: Context): List<MemoryGraphNode> = runCatching {
    val raw = context.getSharedPreferences(BRAIN_PREFS, Context.MODE_PRIVATE)
        .getString(KEY_NODES, null) ?: return emptyList()
    val array = JSONArray(raw)
    buildList {
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val type = runCatching { MemoryNodeType.valueOf(obj.optString("type")) }
                .getOrDefault(MemoryNodeType.NOTE)
            add(
                MemoryGraphNode(
                    id = obj.optString("id"),
                    title = obj.optString("title"),
                    type = type,
                    detail = obj.optString("detail"),
                ),
            )
        }
    }
}.getOrDefault(emptyList())

private fun persistBrainNodes(context: Context, nodes: List<MemoryGraphNode>) {
    val array = JSONArray()
    nodes.forEach { node ->
        array.put(
            JSONObject()
                .put("id", node.id)
                .put("title", node.title)
                .put("type", node.type.name)
                .put("detail", node.detail),
        )
    }
    context.getSharedPreferences(BRAIN_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_NODES, array.toString())
        .apply()
}
