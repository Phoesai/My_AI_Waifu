package com.phoesai.projectwaifu.voice

/**
 * Pluggable TTS provider bridge for Project Waifu — Mika Edition (Task 2D).
 *
 * Supports falling back from local Android TTS to cloud or external voice-cloning
 * endpoints such as Edge TTS (`my-MM-NilarNeural`), Fish Audio, or any custom
 * OpenAI-compatible / HTTP voice-cloning app endpoint.
 */
enum class VoiceProviderKind(val label: String) {
    LOCAL_ANDROID("Local Android TTS"),
    EDGE_TTS("Edge TTS (my-MM-NilarNeural)"),
    FISH_AUDIO("Fish Audio (Anime Clones)"),
    CUSTOM_CLONE_ENDPOINT("Custom Voice Cloning HTTP"),
}

/** Configuration for a voice-cloning or cloud TTS synthesis target. */
data class VoiceCloneConfig(
    val provider: VoiceProviderKind = VoiceProviderKind.LOCAL_ANDROID,
    val endpointUrl: String = "",
    val apiKey: String = "",
    val voiceId: String = DEFAULT_EDGE_MYANMAR_VOICE,
    val enabled: Boolean = false,
) {
    companion object {
        const val DEFAULT_EDGE_MYANMAR_VOICE = "my-MM-NilarNeural"
    }
}

/** Honest result from a TTS synthesis attempt. */
sealed interface VoiceSynthesisResult {
    data class AudioBytes(
        val bytes: ByteArray,
        val mimeType: String = "audio/mpeg",
        val provider: VoiceProviderKind,
    ) : VoiceSynthesisResult

    data class Unavailable(
        val provider: VoiceProviderKind,
        val reason: String,
    ) : VoiceSynthesisResult
}

/**
 * Common interface for cloud TTS and external voice-cloning integrations.
 */
interface CloudTtsBridge {
    val provider: VoiceProviderKind

    /** Returns true only when required endpoint / key fields are actually configured. */
    fun isConfigured(): Boolean

    /** Synthesizes [text] into audio bytes without faking success. */
    suspend fun synthesize(text: String, voiceId: String): VoiceSynthesisResult
}

/**
 * Default router that picks the first configured external voice bridge
 * in priority order (Custom Clone -> Fish Audio -> Edge TTS).
 */
class VoiceBridgeRouter(
    private val bridges: List<CloudTtsBridge>,
) {
    fun firstConfigured(): CloudTtsBridge? = bridges.firstOrNull { it.isConfigured() }

    suspend fun synthesizeWithFallback(text: String, voiceId: String): VoiceSynthesisResult {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            return VoiceSynthesisResult.Unavailable(
                provider = VoiceProviderKind.LOCAL_ANDROID,
                reason = "Empty text",
            )
        }
        val active = firstConfigured()
            ?: return VoiceSynthesisResult.Unavailable(
                provider = VoiceProviderKind.LOCAL_ANDROID,
                reason = "No external TTS or voice-cloning provider is configured.",
            )
        return active.synthesize(trimmed, voiceId)
    }
}
