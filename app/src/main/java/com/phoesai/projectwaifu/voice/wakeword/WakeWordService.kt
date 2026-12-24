package com.phoesai.projectwaifu.voice.wakeword

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Optional foreground service scaffold for hands-free wake-word detection
 * (`Alice` / `Zero Two` / `Mikasa`).
 *
 * - Strictly OFF by default via [WakeWordPreferences].
 * - Always displays a transparent foreground notification when running.
 * - Uses [WakeWordEngine] so Sherpa-ONNX KWS or Porcupine can be plugged in later.
 */
class WakeWordService : Service() {
    private val engine: WakeWordEngine = NoOpWakeWordEngine()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP || !WakeWordPreferences(this).isEnabled()) {
            stopListeningAndSelf()
            return START_NOT_STICKY
        }

        ensureNotificationChannel(this)
        val notification = buildNotification(
            text = if (engine.isAvailable()) {
                "Listening for Alice, Zero Two, or Mikasa"
            } else {
                "Wake-word scaffold active (no offline model bundled)"
            },
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
                } else {
                    0
                },
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        _state.value = WakeWordState.Listening
        engine.start(
            keywords = WakeWord.entries.toSet(),
            onDetected = { keyword ->
                _state.value = WakeWordState.Triggered(keyword, System.currentTimeMillis())
                broadcastTriggered(keyword)
            },
            onError = { reason ->
                _state.value = WakeWordState.Unavailable(reason)
            },
        )
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        engine.stop()
        _state.value = WakeWordState.Disabled
        super.onDestroy()
    }

    private fun stopListeningAndSelf() {
        engine.stop()
        _state.value = WakeWordState.Disabled
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun broadcastTriggered(keyword: WakeWord) {
        sendBroadcast(
            Intent(ACTION_WAKEWORD_TRIGGERED).apply {
                setPackage(packageName)
                putExtra(EXTRA_WAKEWORD, keyword.phrase)
            },
        )
    }

    private fun buildNotification(text: String): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setContentTitle("Project Waifu")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "waifu_wakeword_channel"
        const val NOTIFICATION_ID = 4401
        const val ACTION_START = "com.phoesai.projectwaifu.action.WAKEWORD_START"
        const val ACTION_STOP = "com.phoesai.projectwaifu.action.WAKEWORD_STOP"
        const val ACTION_WAKEWORD_TRIGGERED = "com.phoesai.projectwaifu.action.WAKEWORD_TRIGGERED"
        const val EXTRA_WAKEWORD = "extra_wakeword"

        private val _state = MutableStateFlow<WakeWordState>(WakeWordState.Disabled)
        val state: StateFlow<WakeWordState> = _state.asStateFlow()

        fun ensureNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) != null) return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Hands-Free Wake Word",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "Shown while Project Waifu listens locally for Alice, Zero Two, or Mikasa."
                setShowBadge(false)
            }
            manager.createNotificationChannel(channel)
        }
    }
}
