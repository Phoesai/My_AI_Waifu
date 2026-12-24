package com.phoesai.projectwaifu.about

import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import com.phoesai.projectwaifu.BuildConfig
import com.phoesai.projectwaifu.MikaApp
import com.phoesai.projectwaifu.cap.phone.PhoneServices
import com.phoesai.projectwaifu.cap.phone.a11y.AppCopyReader
import com.phoesai.projectwaifu.cap.phone.a11y.launchableApps
import com.phoesai.projectwaifu.cap.phone.setup.DeveloperSettings
import com.phoesai.projectwaifu.cap.phone.setup.PairingChannel
import com.phoesai.projectwaifu.cap.phone.shell.ShellService
import com.phoesai.projectwaifu.cap.phone.shell.adb.AndroidAdb
import com.phoesai.projectwaifu.cap.sandbox.SandboxState
import com.phoesai.projectwaifu.core.cap.sandbox.SandboxStatus
import com.phoesai.projectwaifu.core.model.ModelRole
import com.phoesai.projectwaifu.core.device.shell.KeyInjection
import com.phoesai.projectwaifu.core.device.shell.PairingDiscovery
import com.phoesai.projectwaifu.core.device.shell.PermissionCommands
import com.phoesai.projectwaifu.core.device.shell.SetupInputs
import com.phoesai.projectwaifu.core.device.shell.SetupStep
import com.phoesai.projectwaifu.i18n.AppLanguage
import com.phoesai.projectwaifu.settings.AccessibilityState
import com.phoesai.projectwaifu.settings.SystemStatus
import com.phoesai.projectwaifu.settings.chatGptProvider
import com.phoesai.projectwaifu.settings.configFor
import com.phoesai.projectwaifu.settings.hasKey
import com.phoesai.projectwaifu.task.TaskService
import com.phoesai.projectwaifu.voice.SpeechChoice
import com.phoesai.projectwaifu.voice.SystemSpeech

/** 引导页的输入:由系统状态加上引导页自己记的几项(用户确认过的、跳过的、回头重做的)组成。引导页和诊断信息共用这一份。 */
fun SystemStatus.setupInputs(
    discovery: PairingDiscovery,
    repair: Boolean,
    accessibilitySkipped: Boolean = false,
    confirmed: Set<SetupStep> = emptySet(),
    revisit: SetupStep? = null,
    stalledMs: Long = 0L,
    usbAsked: Boolean = false,
) = SetupInputs(
    developerOptions = developerOptions, wirelessDebugging = wirelessDebugging,
    status = builtinShell, discovery = discovery, notificationsAllowed = notificationsAllowed,
    pairingChannel = pairingChannel, repair = repair,
    usbDebugging = usbDebugging, accessibility = accessibility == AccessibilityState.On,
    accessibilitySkipped = accessibilitySkipped, restrictedSettings = restrictedSettings,
    confirmed = confirmed, revisit = revisit,
    wirelessMissing = wirelessDebuggingMissing, stalledMs = stalledMs, usbAsked = usbAsked,
    restart = helperRestart, developerSettingsMissing = developerSettingsMissing,
)

/**
 * 从 App 里各处现成的状态收一份 [DiagnosticsSnapshot]:系统状态、内置助手、自动恢复、模型配置、运行记录、检查更新。
 * 要读盘(运行记录),在后台线程调。[setup] 是引导页此刻的输入;不在引导页时按系统状态现建一份(没有用户确认过的步骤)。
 */
object DiagnosticsCollector {
    private const val RECENT_RUNS = 3
    private const val RECENT_CRASHES = 5
    private const val RECENT_LOG = 20

    fun collect(context: Context, status: SystemStatus, setup: SetupInputs? = null): DiagnosticsSnapshot {
        val app = context.applicationContext as MikaApp
        val phone = PhoneServices.of(app)
        val inputs = setup ?: status.setupInputs(phone.shellControl.pairingDiscovery.value, phone.pairing.repairing.value)
        return DiagnosticsSnapshot(
            generatedAtMs = System.currentTimeMillis(),
            app = DiagnosticsSnapshot.App(BuildConfig.VERSION_NAME, BuildConfig.GIT_HASH, installer(app), language(app)),
            device = com.phoesai.projectwaifu.device.DeviceProfiles.identity.let { d -> DiagnosticsSnapshot.Device(
                d.manufacturer, d.model, d.androidRelease, d.sdk, d.abis,
                sandbox(SandboxState.get(app).status.value),
                rom = com.phoesai.projectwaifu.device.DeviceProfiles.current.rom,
            ) },
            setup = inputs,
            phone = DiagnosticsSnapshot.Phone(
                accessibility = status.accessibility,
                wirelessDebuggingSetting = runCatching {
                    Settings.Global.getString(app.contentResolver, DeveloperSettings.ADB_WIFI_ENABLED)?.let { it == "1" }
                }.getOrNull(),
                connect = phone.shellManager.lastConnectCandidates,
                pairingChannels = PairingChannel.IDS.mapNotNull { id -> channel(app, id)?.let { id to it } }.toMap(),
                attentionChannelImportance = channel(app, TaskService.CHANNEL_ATTENTION),
                wifiConnected = wifi(app),
                lastError = phone.shellManager.engine.lastError,
                appCopies = appCopies(app, phone),
                adbKey = adbKey(app),
                appsAfterTask = com.phoesai.projectwaifu.task.AppsAfterTaskEnd.lastLine,
                helperLaunchStage = phone.shellManager.lastHelperLaunchStage,
                helperHandoffRejection = phone.hub.lastHandoffRejection,
                keyInjection = KeyInjection.diagnostics(phone.hub.shell.value?.let { runCatching { it.keyInjectState() }.getOrNull() }),
            ),
            recovery = DiagnosticsSnapshot.Recovery(
                consent = phone.recoverySettings.consent.value,
                writeSecureSettings = app.checkSelfPermission(PermissionCommands.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED,
                ignoringBatteryOptimizations = runCatching {
                    app.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(app.packageName)
                }.getOrNull(),
                lastRestore = phone.recoverySettings.lastRestore.value?.name,
                helperRestores = phone.hub.restores.value,
                lastA11yLoss = phone.recoverySettings.lastA11yLoss.value,
                autoFailures = phone.recovery.permissions.autoFailed.value,
                lastRepair = phone.recovery.accessibilityRepair.last.value,
                autoOnBlocked = phone.shellManager.wirelessAutoOn.let { a ->
                    a.blocked.value?.let { b -> b.name + a.refusal?.let { " ($it)" }.orEmpty() }
                },
            ),
            models = models(app),
            runs = runs(app),
            update = app.updates.state.value.let { u ->
                DiagnosticsSnapshot.Update(u.status.name, u.latest?.version, u.update?.version)
            },
            speech = speech(app),
            crashes = crashes(app),
            crashLoop = com.phoesai.projectwaifu.diag.CrashGuard.crashLoop,
            // 收诊断的同时落一次盘,导出记录时带得上同一份
            recentLog = com.phoesai.projectwaifu.diag.MikaLog.recent().takeLast(RECENT_LOG).also { com.phoesai.projectwaifu.diag.MikaLog.flush() },
            startup = com.phoesai.projectwaifu.diag.StartupReport.last,
        )
    }

    /** 内置助手连着时问它每份别的用户的判定,再数能打开的另一份有几个(只数,不列包名);问不到为 null。 */
    private fun appCopies(app: MikaApp, phone: PhoneServices): String? = runCatching {
        val shell = phone.hub.shell.value ?: return null
        val summary = shell.appCopyUsers()?.getString(ShellService.KEY_COPY_SUMMARY) ?: return null
        val copies = AppCopyReader.read(shell, launchableApps(app.packageManager, app.packageName))
        "$summary; ${copies?.size ?: "?"} app copies"
    }.getOrNull()

    private fun installer(context: Context): String? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName
        } else {
            @Suppress("DEPRECATION") context.packageManager.getInstallerPackageName(context.packageName)
        }
    }.getOrNull()

    private fun language(context: Context): String {
        val shown = context.resources.configuration.locales.takeUnless { it.isEmpty }?.get(0)?.toLanguageTag() ?: "?"
        return "${AppLanguage.current(context).name} ($shown)"
    }

    private fun sandbox(s: SandboxStatus): String = when (s) {
        is SandboxStatus.Unsupported -> "Unsupported: ${s.reason}"
        is SandboxStatus.Installing -> "Installing ${s.percent}%"
        is SandboxStatus.Ready -> "Ready"
        is SandboxStatus.Broken -> "Broken: ${s.reason}"
        SandboxStatus.NotInstalled -> "NotInstalled"
    }

    private fun channel(context: Context, id: String): Int? =
        runCatching { context.getSystemService(NotificationManager::class.java).getNotificationChannel(id)?.importance }.getOrNull()

    /** 只看状况,不为了诊断去读钥匙。 */
    private fun adbKey(context: Context): String? = runCatching {
        val src = AndroidAdb.identities(context)
        src.state.name + (src.problem?.let { " ($it)" } ?: "")
    }.getOrNull()

    private fun wifi(context: Context): Boolean? = runCatching {
        val cm = context.getSystemService(ConnectivityManager::class.java)
        @Suppress("DEPRECATION")
        cm.allNetworks.any { cm.getNetworkCapabilities(it)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true }
    }.getOrNull()

    private fun models(app: MikaApp): DiagnosticsSnapshot.Models {
        val store = app.providers
        fun role(r: ModelRole) = store.configFor(r)?.let { DiagnosticsSnapshot.RoleModel(it.model, it.baseUrl) }
        val chatGpt = store.chatGptProvider()
        return DiagnosticsSnapshot.Models(
            providers = store.providers.value.map { DiagnosticsSnapshot.Provider(it.kind.name, it.baseUrl, it.models?.size) },
            main = role(ModelRole.Main),
            vision = role(ModelRole.Vision),
            light = role(ModelRole.Light),
            chatGptSignedIn = chatGpt != null && store.hasKey(chatGpt.id),
            chatGptLastFailure = app.chatGptSignIn.lastFailure,
            accountLastFailure = app.chatGptSignIn.lastAccountFailure,
        )
    }

    /** 语音转文字:选择、手机自带识别的能力和记号、手机上登记的识别服务(组件名、开不开放、要的权限)。 */
    private fun speech(app: MikaApp): DiagnosticsSnapshot.Speech? = runCatching {
        val settings = app.speech
        val cap = SystemSpeech.capability(app, settings.systemSilent.value)
        val choice = when (val c = settings.choice.value) {
            SpeechChoice.Auto -> "auto"
            SpeechChoice.System -> "system"
            SpeechChoice.Off -> "off"
            is SpeechChoice.Doubao -> "doubao-asr-2.0 / ${c.resourceId}"
            is SpeechChoice.FunAsr -> "funasr-ws @ ${Diagnostics.host(c.url)}"
            is SpeechChoice.Bailian -> "bailian-asr / ${c.model} / ${c.region.name}" + if (c.workspace.isNotEmpty()) " / workspace" else ""
            is SpeechChoice.Provider -> c.model + (app.providers.providers.value.firstOrNull { it.id == c.providerId }?.let { " @ ${Diagnostics.host(it.baseUrl)}" } ?: " (provider removed)")
        }
        DiagnosticsSnapshot.Speech(
            choice = choice,
            systemAvailable = cap.available,
            onDevice = cap.onDevice,
            silent = settings.systemSilent.value,
            remembered = settings.systemService,
            services = SystemSpeech.services(app).map { svc ->
                // 它所在的应用自己有没有录音权限:识别服务说没有权限时,缺的常常是这一个,不是 Mika 的
                val mic = when (com.phoesai.projectwaifu.voice.SpeechServiceMic.state(app, svc.component.substringBefore('/'))) {
                    com.phoesai.projectwaifu.voice.ServiceMic.Granted -> "granted"
                    com.phoesai.projectwaifu.voice.ServiceMic.Missing -> "NOT granted"
                    com.phoesai.projectwaifu.voice.ServiceMic.NotRequested -> "not requested"
                    com.phoesai.projectwaifu.voice.ServiceMic.Unknown -> "unknown"
                }
                svc.component + (if (svc.open) "" else " (not exported)") + (svc.permission?.let { " needs $it" } ?: "") + ", its own mic permission: $mic"
            },
            defaultService = com.phoesai.projectwaifu.voice.SpeechServiceMic.defaultService(app)?.flattenToShortString(),
        )
    }.getOrNull()

    /** 最近几次崩溃(只取标题,堆栈不进诊断信息)。 */
    private fun crashes(app: MikaApp): List<DiagnosticsSnapshot.Crash> = runCatching {
        com.phoesai.projectwaifu.diag.CrashGuard.records(app).list().take(RECENT_CRASHES).map {
            DiagnosticsSnapshot.Crash(it.atMs, it.kind.id, it.process, it.headline)
        }
    }.getOrDefault(emptyList())

    /** 最近几次运行:结局和步数取小结,模型取概要;目标、回答、失败原话都不取。 */
    private fun runs(app: MikaApp): List<DiagnosticsSnapshot.Run> = runCatching {
        val store = app.runRecords
        val models = store.list().take(RECENT_RUNS * 2).associate { it.id to it.model }
        store.metrics.recent(RECENT_RUNS).reversed().map { m ->
            DiagnosticsSnapshot.Run(m.startedAtMs, m.outcome, m.failKind, m.judged, m.steps, models[m.runId])
        }
    }.getOrDefault(emptyList())
}
