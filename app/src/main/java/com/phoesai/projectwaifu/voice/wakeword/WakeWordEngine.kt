package com.phoesai.projectwaifu.voice.wakeword

/**
 * Wake-word keywords supported by Project Waifu.
 */
enum class WakeWord(val phrase: String) {
    ALICE("Alice"),
    ZERO_TWO("Zero Two"),
    MIKASA("Mikasa"),
}

/**
 * Honest runtime status of the optional offline wake-word engine.
 */
sealed interface WakeWordState {
    data object Disabled : WakeWordState
    data object Listening : WakeWordState
    data class Triggered(val wakeWord: WakeWord, val timestampMs: Long) : WakeWordState
    data class Unavailable(val reason: String) : WakeWordState
}

/**
 * Pluggable interface for an on-device keyword spotter (e.g. Sherpa-ONNX KWS or Porcupine).
 * Implementations must process audio locally without streaming continuous audio to the cloud.
 */
interface WakeWordEngine {
    val name: String

    fun isAvailable(): Boolean

    fun start(
        keywords: Set<WakeWord>,
        onDetected: (WakeWord) -> Unit,
        onError: (String) -> Unit,
    )

    fun stop()
}

/**
 * Default scaffold engine used until an offline KWS binary/model pack is bundled.
 * Reports honestly that no offline model is loaded rather than simulating detections.
 */
class NoOpWakeWordEngine : WakeWordEngine {
    override val name: String = "Offline KWS (Not Bundled)"

    override fun isAvailable(): Boolean = false

    override fun start(
        keywords: Set<WakeWord>,
        onDetected: (WakeWord) -> Unit,
        onError: (String) -> Unit,
    ) {
        onError("No offline wake-word model is bundled yet. Use Floating Overlay Tap-to-Ask.")
    }

    override fun stop() = Unit
}
