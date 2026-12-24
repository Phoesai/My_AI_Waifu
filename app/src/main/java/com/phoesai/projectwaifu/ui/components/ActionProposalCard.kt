package com.phoesai.projectwaifu.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoesai.projectwaifu.ui.theme.MikaTheme
import com.phoesai.projectwaifu.ui.theme.WaifuThemeTokens

/** Stepper stages for Project Waifu action proposals. */
enum class ActionProposalStage(val stepIndex: Int, val label: String) {
    READ(0, "READ"),
    SUGGEST(1, "SUGGEST"),
    ASK(2, "ASK"),
    EXECUTE(3, "EXECUTE"),
}

/**
 * Single-flight state guard for [ActionProposalCard].
 *
 * Fixes the two web workflow bugs:
 * - **Cancel bug:** once cancelled, [tryExecute] always returns false.
 * - **Double-execution bug:** [tryExecute] is guarded by an atomic-style flag so rapid taps
 *   cannot fire the same action twice.
 */
@Stable
class ActionProposalController(
    initialStage: ActionProposalStage = ActionProposalStage.ASK,
) {
    var stage by mutableStateOf(initialStage)
        private set
    var isExecuting by mutableStateOf(false)
        private set
    var isCancelled by mutableStateOf(false)
        private set
    var isCompleted by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun canExecute(): Boolean =
        stage == ActionProposalStage.ASK && !isExecuting && !isCancelled && !isCompleted

    fun canCancel(): Boolean = !isExecuting && !isCancelled && !isCompleted

    /**
     * Attempts to enter the EXECUTE stage exactly once.
     * Returns `true` only for the winning caller; subsequent or post-cancel calls return `false`.
     */
    fun tryExecute(block: () -> Unit): Boolean {
        if (!canExecute()) return false
        isExecuting = true
        stage = ActionProposalStage.EXECUTE
        errorMessage = null
        return try {
            block()
            isCompleted = true
            true
        } catch (e: Exception) {
            errorMessage = e.message ?: "Execution failed"
            false
        } finally {
            isExecuting = false
        }
    }

    /** Cancels the proposal cleanly without triggering execution. */
    fun cancel() {
        if (!canCancel()) return
        isCancelled = true
        errorMessage = null
    }
}

/**
 * Native Jetpack Compose Action Proposal stepper card (`READ -> SUGGEST -> ASK -> EXECUTE`).
 *
 * Designed to plug cleanly into existing `ApprovalControl` / `ApprovalStore` flows while
 * preventing cancel and double-execution race conditions via [ActionProposalController].
 */
@Composable
fun ActionProposalCard(
    title: String,
    summary: String,
    controller: ActionProposalController,
    accentColor: Color = WaifuThemeTokens.CyanPrimary,
    highlightColor: Color = WaifuThemeTokens.GoldHighlight,
    executeLabel: String = "EXECUTE",
    cancelLabel: String = "CANCEL",
    onExecute: () -> Unit,
    onCancel: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val reduceMotion = MikaTheme.reduceMotion
    val cardShape = RoundedCornerShape(16.dp)
    val borderColor = when {
        controller.isCancelled -> WaifuThemeTokens.CrimsonPrimary.copy(alpha = 0.55f)
        controller.isCompleted -> Color(0xFF10B981).copy(alpha = 0.65f)
        else -> accentColor.copy(alpha = 0.45f)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(WaifuThemeTokens.MidnightSurface)
            .border(1.dp, borderColor, cardShape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Stepper header: READ -> SUGGEST -> ASK -> EXECUTE
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            ActionProposalStage.entries.forEachIndexed { idx, step ->
                val isReached = !controller.isCancelled && step.stepIndex <= controller.stage.stepIndex
                val isCurrent = !controller.isCancelled && step == controller.stage
                val chipColor by animateColorAsState(
                    targetValue = when {
                        controller.isCancelled -> Color(0xFF475569)
                        controller.isCompleted && step == ActionProposalStage.EXECUTE -> Color(0xFF10B981)
                        isCurrent -> highlightColor
                        isReached -> accentColor
                        else -> Color(0xFF334155)
                    },
                    animationSpec = if (reduceMotion) snap() else tween(180),
                    label = "proposal_step_color",
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(chipColor),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = step.label,
                        color = if (isReached) Color(0xFFF1F5F9) else Color(0xFF64748B),
                        fontSize = 10.sp,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                        fontFamily = FontFamily.Monospace,
                    )
                }

                if (idx < ActionProposalStage.entries.lastIndex) {
                    Text(
                        text = "→",
                        color = Color(0xFF475569),
                        fontSize = 10.sp,
                    )
                }
            }
        }

        // Proposal content
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                color = Color(0xFFF1F5F9),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = summary,
                color = Color(0xFF94A3B8),
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
        }

        controller.errorMessage?.let { err ->
            Text(
                text = err,
                color = WaifuThemeTokens.CrimsonPrimary,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
            )
        }

        // Status / Single-flight action buttons
        when {
            controller.isCancelled -> {
                StatusPill(label = "CANCELLED", color = WaifuThemeTokens.CrimsonPrimary)
            }
            controller.isCompleted -> {
                StatusPill(label = "COMPLETED", color = Color(0xFF10B981))
            }
            controller.isExecuting -> {
                StatusPill(label = "EXECUTING...", color = highlightColor)
            }
            else -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF1E293B))
                            .border(1.dp, Color(0xFF475569), RoundedCornerShape(10.dp))
                            .clickable(enabled = controller.canCancel()) {
                                controller.cancel()
                                onCancel()
                            }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = cancelLabel,
                            color = Color(0xFFE2E8F0),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (controller.canExecute()) accentColor else Color(0xFF334155))
                            .clickable(enabled = controller.canExecute()) {
                                controller.tryExecute(onExecute)
                            }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = executeLabel,
                            color = Color(0xFF041018),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusPill(label: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.65f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 5.dp),
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
        )
    }
}
