package com.phoesai.projectwaifu.setup.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.phoesai.projectwaifu.R
import com.phoesai.projectwaifu.i18n.tr
import com.phoesai.projectwaifu.ui.components.GroupCard
import com.phoesai.projectwaifu.ui.components.Hairline
import com.phoesai.projectwaifu.ui.components.IconTile
import com.phoesai.projectwaifu.ui.components.MikaButton
import com.phoesai.projectwaifu.ui.components.PageBackground
import com.phoesai.projectwaifu.ui.components.ProgressDots
import com.phoesai.projectwaifu.ui.components.hudSchematicGrid
import com.phoesai.projectwaifu.ui.components.rememberWaifuLogoPainter
import com.phoesai.projectwaifu.ui.theme.MikaIcons
import com.phoesai.projectwaifu.ui.theme.MikaRadius
import com.phoesai.projectwaifu.ui.theme.MikaTheme
import com.phoesai.projectwaifu.ui.theme.MikaType
import com.phoesai.projectwaifu.ui.theme.WaifuThemeTokens

/** Onboarding step 1: Project Waifu overview + live clickable HyperOS setup checklist. */
@Composable
fun WelcomeScreen(
    onStart: () -> Unit,
    hyperOsSteps: List<HyperOsChecklistStep>? = null,
    onHyperOsStepClick: ((HyperOsChecklistStep) -> Unit)? = null,
) {
    val c = MikaTheme.colors
    val context = LocalContext.current
    val resolvedSteps = hyperOsSteps ?: remember(context) { readLiveHyperOsSteps(context) }
    val handleStepClick: (HyperOsChecklistStep) -> Unit = onHyperOsStepClick ?: { step ->
        openHyperOsChecklistStep(context, step)
    }

    PageBackground {
        Column(
            Modifier
                .fillMaxSize()
                .hudSchematicGrid(accentColor = WaifuThemeTokens.CyanPrimary, backgroundColor = WaifuThemeTokens.OledBackground)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
                Column(
                    Modifier.fillMaxWidth().padding(top = 36.dp, start = 8.dp, end = 8.dp, bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(LogoShape)
                            .background(WaifuThemeTokens.OledBackground)
                            .border(
                                width = 1.5.dp,
                                brush = Brush.linearGradient(
                                    listOf(WaifuThemeTokens.CyanPrimary, WaifuThemeTokens.GoldHighlight),
                                ),
                                shape = LogoShape,
                            )
                            .padding(6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            rememberWaifuLogoPainter(),
                            contentDescription = "Project Waifu",
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(MikaRadius.Bubble - 4.dp)),
                            contentScale = ContentScale.Crop,
                        )
                    }
                    Text(WelcomeCopy.TITLE, Modifier.padding(top = 20.dp), style = MikaType.LargeTitle, color = c.ink, textAlign = TextAlign.Center)
                    Text(
                        WelcomeCopy.LEAD,
                        Modifier.padding(top = 8.dp),
                        style = MikaType.Value,
                        color = c.ink2,
                        textAlign = TextAlign.Center,
                    )
                }
                GroupCard(Modifier.padding(top = 24.dp)) {
                    WelcomeCopy.FEATURES.forEachIndexed { i, f -> Feature(f.icon, f.title, f.body, first = i == 0) }
                }
                if (resolvedSteps.isNotEmpty()) {
                    HyperOsSetupChecklist(
                        steps = resolvedSteps,
                        onStepClick = handleStepClick,
                        modifier = Modifier.padding(top = 20.dp, bottom = 12.dp),
                    )
                }
            }
            Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp)) {
                ProgressDots(Onboarding.DOTS, Onboarding.dot(OnboardingStep.Welcome), Modifier.padding(top = 4.dp))
                Text(
                    WelcomeCopy.NOTE,
                    Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 12.dp, start = 16.dp, end = 16.dp),
                    style = MikaType.Hint,
                    color = c.ink3,
                    textAlign = TextAlign.Center,
                )
                MikaButton(WelcomeCopy.START, onStart, Modifier.fillMaxWidth().testTag("welcome-start"))
            }
        }
    }
}

private fun readLiveHyperOsSteps(context: Context): List<HyperOsChecklistStep> {
    val accessibilityEnabled = runCatching {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ).orEmpty()
        enabled.contains(context.packageName, ignoreCase = true)
    }.getOrDefault(false)
    val devEnabled = runCatching {
        Settings.Global.getInt(context.contentResolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1
    }.getOrDefault(false)
    val adbEnabled = runCatching {
        Settings.Global.getInt(context.contentResolver, Settings.Global.ADB_ENABLED, 0) == 1
    }.getOrDefault(false)
    val overlayGranted = runCatching { Settings.canDrawOverlays(context) }.getOrDefault(false)

    return defaultHyperOsChecklistSteps(
        accessibilityEnabled = accessibilityEnabled,
        developerOptionsEnabled = devEnabled,
        wirelessDebuggingEnabled = adbEnabled,
        overlayPermissionGranted = overlayGranted,
    )
}

private fun openHyperOsChecklistStep(context: Context, step: HyperOsChecklistStep) {
    val candidates: List<Intent> = when (step.id) {
        "accessibility" -> listOf(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        "developer_options" -> listOf(
            Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS),
            Intent(Settings.ACTION_DEVICE_INFO_SETTINGS),
        )
        "wireless_debugging" -> listOf(
            Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS),
            Intent(Settings.ACTION_SETTINGS),
        )
        "overlay" -> listOf(
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")),
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")),
        )
        else -> listOf(Intent(Settings.ACTION_SETTINGS))
    }
    for (intent in candidates) {
        val launched = runCatching {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }.isSuccess
        if (launched) return
    }
}

@Composable
private fun Feature(icon: ImageVector, title: String, body: String, first: Boolean) {
    val c = MikaTheme.colors
    Column {
        if (!first) Hairline(start = 0.dp)
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            IconTile(icon)
            Column(Modifier.weight(1f)) {
                Text(title, style = MikaType.Value.copy(fontWeight = FontWeight.SemiBold), color = c.ink)
                Text(body, Modifier.padding(top = 2.dp), style = MikaType.Caption, color = c.ink2)
            }
        }
    }
}

private val LogoShape = RoundedCornerShape(MikaRadius.Bubble)

/** Welcome screen copy. */
object WelcomeCopy {
    val TITLE: String get() = tr(R.string.welcome_title)
    val LEAD: String get() = tr(R.string.welcome_lead)
    val NOTE: String get() = tr(R.string.welcome_note)
    val START: String get() = tr(R.string.welcome_start)

    data class Item(val icon: ImageVector, val title: String, val body: String)

    val FEATURES get() = listOf(
        Item(MikaIcons.Apps, tr(R.string.welcome_apps), tr(R.string.welcome_apps_body)),
        Item(MikaIcons.Globe, tr(R.string.welcome_web), tr(R.string.welcome_web_body)),
        Item(MikaIcons.Doc, tr(R.string.welcome_files), tr(R.string.welcome_files_body)),
        Item(MikaIcons.Clock, tr(R.string.welcome_schedule), tr(R.string.welcome_schedule_body)),
    )
}
