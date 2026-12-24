package com.phoesai.projectwaifu.memory.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoesai.projectwaifu.core.learn.memory.MemoryKind
import com.phoesai.projectwaifu.ui.theme.WaifuThemeTokens

/**
 * 6-tier memory filter taxonomy backed by local `EncryptedMemoryFile` / `MemoryStore`.
 *
 * Keeps local encrypted storage as the single source of truth — no cloud duplication.
 */
enum class MemoryTierChip(
    val label: String,
    val accent: Color,
    val mappedKind: MemoryKind? = null,
) {
    ALL("ALL", WaifuThemeTokens.CyanPrimary, null),
    FACT("FACT", WaifuThemeTokens.CyanPrimary, MemoryKind.fact),
    PREFERENCE("PREFERENCE", WaifuThemeTokens.GoldHighlight, MemoryKind.preference),
    PROCEDURE("PROCEDURE", Color(0xFF10B981), MemoryKind.procedure),
    PROJECT("PROJECT", Color(0xFFA78BFA), MemoryKind.fact),
    DECISION("DECISION", WaifuThemeTokens.CrimsonPrimary, MemoryKind.preference),
}

/** Scrollable 6-tier filter chip row for `MemoryScreen` and `MemoryGraphView`. */
@Composable
fun MemoryTierChipRow(
    selected: MemoryTierChip,
    onSelect: (MemoryTierChip) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MemoryTierChip.entries.forEach { tier ->
            val isSelected = tier == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) tier.accent else WaifuThemeTokens.MidnightSurface)
                    .border(
                        width = 1.dp,
                        color = tier.accent.copy(alpha = if (isSelected) 1f else 0.4f),
                        shape = RoundedCornerShape(8.dp),
                    )
                    .clickable { onSelect(tier) }
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    text = tier.label,
                    color = if (isSelected) Color(0xFF041018) else Color(0xFFCBD5E1),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                )
            }
        }
    }
}
