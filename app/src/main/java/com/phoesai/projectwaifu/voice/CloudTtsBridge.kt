package com.phoesai.projectwaifu.voice

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

/**
 * Pluggable TTS provider bridge for Project Waifu.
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
        const val DEFAULT_FISH_AUDIO_ENDPOINT = "https://api.fish.audio/v1/tts"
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
 * Real-time speaking state & amplitude bridge so `QuantumHologramCard`
 * can react cleanly to AI TTS output (`SPEAKING` state + `audioLevel` 0f..1f).
 */
data class TtsPlaybackState(
    val isSpeaking: Boolean = false,
    val isLoading: Boolean = false,
    val audioLevel: Float = 0f,
    val activeProvider: VoiceProviderKind = VoiceProviderKind.LOCAL_ANDROID,
)

object TtsPlaybackStateHolder {
    private val _state = MutableStateFlow(TtsPlaybackState())
    val state: StateFlow<TtsPlaybackState> = _state.asStateFlow()

    fun setLoading(provider: VoiceProviderKind) {
        _state.value = TtsPlaybackState(
            isSpeaking = false,
            isLoading = true,
            audioLevel = 0f,
            activeProvider = provider,
        )
    }

    fun setSpeaking(level: Float, provider: VoiceProviderKind) {
        _state.value = TtsPlaybackState(
            isSpeaking = true,
            isLoading = false,
            audioLevel = level.coerceIn(0f, 1f),
            activeProvider = provider,
        )
    }

    fun setIdle() {
        _state.value = TtsPlaybackState()
    }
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
 * HTTP bridge for an Edge TTS compatible server endpoint (defaults to `my-MM-NilarNeural`).
 * Expects POST JSON `{ "text": "...", "voice": "my-MM-NilarNeural" }` returning audio bytes.
 */
class EdgeTtsHttpBridge(
    private val config: VoiceCloneConfig,
    private val connectTimeoutMs: Int = 8_000,
    private val readTimeoutMs: Int = 20_000,
) : CloudTtsBridge {
    override val provider: VoiceProviderKind = VoiceProviderKind.EDGE_TTS

    override fun isConfigured(): Boolean =
        config.enabled && config.endpointUrl.isNotBlank()

    override suspend fun synthesize(text: String, voiceId: String): VoiceSynthesisResult =
        withContext(Dispatchers.IO) {
            if (!isConfigured()) {
                return@withContext VoiceSynthesisResult.Unavailable(
                    provider = provider,
                    reason = "Edge TTS endpoint URL is not configured.",
                )
            }
            val effectiveVoice = voiceId.ifBlank {
                config.voiceId.ifBlank { VoiceCloneConfig.DEFAULT_EDGE_MYANMAR_VOICE }
            }
            val payload = """{"text":${jsonEscape(text)},"voice":${jsonEscape(effectiveVoice)}}"""
            postAudioRequest(
                urlStr = config.endpointUrl.trim(),
                jsonBody = payload,
                apiKey = config.apiKey,
                provider = provider,
                connectTimeoutMs = connectTimeoutMs,
                readTimeoutMs = readTimeoutMs,
            )
        }
}

/**
 * HTTP bridge for Fish Audio TTS API (`https://api.fish.audio/v1/tts`).
 * Uses `reference_id` for persona voice cloning (Alice / Zero Two / Mikasa).
 */
class FishAudioHttpBridge(
    private val config: VoiceCloneConfig,
    private val connectTimeoutMs: Int = 8_000,
    private val readTimeoutMs: Int = 25_000,
) : CloudTtsBridge {
    override val provider: VoiceProviderKind = VoiceProviderKind.FISH_AUDIO

    override fun isConfigured(): Boolean =
        config.enabled && config.apiKey.isNotBlank()

    override suspend fun synthesize(text: String, voiceId: String): VoiceSynthesisResult =
        withContext(Dispatchers.IO) {
            if (!isConfigured()) {
                return@withContext VoiceSynthesisResult.Unavailable(
                    provider = provider,
                    reason = "Fish Audio API key is not configured.",
                )
            }
            val url = config.endpointUrl.trim().ifBlank { VoiceCloneConfig.DEFAULT_FISH_AUDIO_ENDPOINT }
            val refId = voiceId.ifBlank { config.voiceId }
            val refPart = if (refId.isNotBlank()) ""","reference_id":${jsonEscape(refId)}""" else ""
            val payload = """{"text":${jsonEscape(text)},"format":"mp3"$refPart}"""
            postAudioRequest(
                urlStr = url,
                jsonBody = payload,
                apiKey = config.apiKey,
                provider = provider,
                connectTimeoutMs = connectTimeoutMs,
                readTimeoutMs = readTimeoutMs,
            )
        }
}

/**
 * HTTP bridge for a custom local / LAN / self-hosted Burmese voice-cloning app endpoint.
 * Expects POST JSON `{ "text": "...", "voice_id": "...", "lang": "my-MM" }` returning audio bytes.
 */
class CustomCloneHttpBridge(
    private val config: VoiceCloneConfig,
    private val languageTag: String = "my-MM",
    private val connectTimeoutMs: Int = 5_000,
    private val readTimeoutMs: Int = 30_000,
) : CloudTtsBridge {
    override val provider: VoiceProviderKind = VoiceProviderKind.CUSTOM_CLONE_ENDPOINT

    override fun isConfigured(): Boolean =
        config.enabled && config.endpointUrl.isNotBlank()

    override suspend fun synthesize(text: String, voiceId: String): VoiceSynthesisResult =
        withContext(Dispatchers.IO) {
            if (!isConfigured()) {
                return@withContext VoiceSynthesisResult.Unavailable(
                    provider = provider,
                    reason = "Custom voice clone endpoint URL is not configured.",
                )
            }
            val effectiveVoice = voiceId.ifBlank { config.voiceId }
            val payload =
                """{"text":${jsonEscape(text)},"voice_id":${jsonEscape(effectiveVoice)},"lang":${jsonEscape(languageTag)}}"""
            postAudioRequest(
                urlStr = config.endpointUrl.trim(),
                jsonBody = payload,
                apiKey = config.apiKey,
                provider = provider,
                connectTimeoutMs = connectTimeoutMs,
                readTimeoutMs = readTimeoutMs,
            )
        }
}

private fun postAudioRequest(
    urlStr: String,
    jsonBody: String,
    apiKey: String,
    provider: VoiceProviderKind,
    connectTimeoutMs: Int,
    readTimeoutMs: Int,
): VoiceSynthesisResult {
    var conn: HttpURLConnection? = null
    return try {
        conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "audio/mpeg, audio/wav, audio/*")
            if (apiKey.isNotBlank()) {
                setRequestProperty("Authorization", "Bearer ${apiKey.trim()}")
            }
        }
        OutputStreamWriter(conn.outputStream, StandardCharsets.UTF_8).use { writer ->
            writer.write(jsonBody)
            writer.flush()
        }
        val code = conn.responseCode
        if (code in 200..299) {
            val bytes = conn.inputStream.use { it.readBytes() }
            if (bytes.isEmpty()) {
                VoiceSynthesisResult.Unavailable(
                    provider = provider,
                    reason = "Server returned empty audio payload.",
                )
            } else {
                val mime = conn.contentType?.substringBefore(';')?.trim()
                    .takeUnless { it.isNullOrBlank() } ?: "audio/mpeg"
                VoiceSynthesisResult.AudioBytes(
                    bytes = bytes,
                    mimeType = mime,
                    provider = provider,
                )
            }
        } else {
            val err = conn.errorStream?.bufferedReader()?.use { it.readText() }?.take(200).orEmpty()
            VoiceSynthesisResult.Unavailable(
                provider = provider,
                reason = "HTTP $code${if (err.isNotBlank()) ": $err" else ""}",
            )
        }
    } catch (e: Exception) {
        VoiceSynthesisResult.Unavailable(
            provider = provider,
            reason = e.message ?: "Network error during TTS synthesis.",
        )
    } finally {
        conn?.disconnect()
    }
}

private fun jsonEscape(raw: String): String = buildString(raw.length + 2) {
    append('"')
    for (ch in raw) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> append(ch)
        }
    }
    append('"')
}

/**
 * Default router that picks the first configured external voice bridge
 * in priority order (Custom Clone -> Fish Audio -> Edge TTS) and updates
 * [TtsPlaybackStateHolder] so `QuantumHologramCard` reflects real state.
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
        TtsPlaybackStateHolder.setLoading(active.provider)
        val result = active.synthesize(trimmed, voiceId)
        if (result is VoiceSynthesisResult.Unavailable) {
            TtsPlaybackStateHolder.setIdle()
        }
        return result
    }
}
