package com.phoesai.projectwaifu.voice.model.adapters

import com.phoesai.projectwaifu.calls.CallRealtimeProvider
import com.phoesai.projectwaifu.calls.CallRealtimeSession
import com.phoesai.projectwaifu.calls.CallVoiceProfile
import com.phoesai.projectwaifu.calls.CallVoiceProtocol
import com.phoesai.projectwaifu.calls.OpenAiCallProtocol
import com.phoesai.projectwaifu.calls.ProfileRealtimeProvider
import com.phoesai.projectwaifu.calls.VolcRealtimeConfig
import com.phoesai.projectwaifu.calls.VolcRealtimeCredentials
import com.phoesai.projectwaifu.calls.VolcRealtimeEvent
import com.phoesai.projectwaifu.calls.VolcRealtimeProtocol
import com.phoesai.projectwaifu.voice.model.RealtimeBinding
import com.phoesai.projectwaifu.voice.model.RealtimeProtocol
import com.phoesai.projectwaifu.voice.model.ResolvedVoiceModel
import com.phoesai.projectwaifu.voice.model.VoiceCapability
import com.phoesai.projectwaifu.voice.model.VoiceModel
import com.phoesai.projectwaifu.voice.model.VoiceModelError
import com.phoesai.projectwaifu.voice.vendors.GeminiLiveProtocol
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

interface RealtimeAdapter {
    val protocol: RealtimeProtocol
    fun create(model: ResolvedVoiceModel): CallRealtimeProvider
}

class VolcDuplexRealtimeAdapter(
    private val delegate: CallRealtimeProvider = ProfileRealtimeProvider(),
) : RealtimeAdapter {
    override val protocol = RealtimeProtocol.VolcDuplex
    override fun create(model: ResolvedVoiceModel): CallRealtimeProvider =
        ConfiguredRealtimeProvider(model, model.realtimeBinding(protocol), delegate)
}

class OpenAiRealtimeAdapter(
    private val delegate: CallRealtimeProvider = ProfileRealtimeProvider(),
) : RealtimeAdapter {
    override val protocol = RealtimeProtocol.OpenAiRealtime
    override fun create(model: ResolvedVoiceModel): CallRealtimeProvider =
        ConfiguredRealtimeProvider(model, model.realtimeBinding(protocol), delegate)
}

private class CategorizedRealtimeSession(
    private val delegate: CallRealtimeSession,
) : CallRealtimeSession by delegate {
    override val events: Flow<VolcRealtimeEvent> = delegate.events.map { event ->
        if (event is VolcRealtimeEvent.Failed) throw VoiceModelError.from(event.error)
        event
    }.catch { error ->
        if (error is CancellationException) throw error
        throw VoiceModelError.from(error)
    }
}

internal fun RealtimeBinding.callProtocol(): CallVoiceProtocol = when (protocol) {
    RealtimeProtocol.VolcDuplex -> CallVoiceProtocol.VOLC_DUPLEX
    RealtimeProtocol.OpenAiRealtime -> CallVoiceProtocol.OPENAI_REALTIME
    RealtimeProtocol.GeminiLive -> CallVoiceProtocol.GEMINI_LIVE
}

internal fun RealtimeBinding.defaultEndpoint(): String = when (protocol) {
    RealtimeProtocol.VolcDuplex -> VolcRealtimeProtocol.ENDPOINT
    RealtimeProtocol.OpenAiRealtime -> OpenAiCallProtocol.ENDPOINT
    RealtimeProtocol.GeminiLive -> GeminiLiveProtocol.ENDPOINT
}

internal fun RealtimeBinding.defaultSpeaker(): String = when (protocol) {
    RealtimeProtocol.VolcDuplex -> VolcRealtimeConfig.DEFAULT_SPEAKER
    RealtimeProtocol.OpenAiRealtime -> OpenAiCallProtocol.VOICE
    RealtimeProtocol.GeminiLive -> GeminiLiveProtocol.DEFAULT_VOICE
}

/** The display/connection profile for a Realtime model; secrets never pass through it. */
internal fun VoiceModel.realtimeProfile(
    credentialsConfigured: Boolean,
    connectionTested: Boolean = false,
): CallVoiceProfile {
    val binding = realtime ?: throw VoiceModelError.Unsupported(VoiceCapability.REALTIME)
    return CallVoiceProfile(
        id = id,
        name = displayName,
        protocol = binding.callProtocol(),
        endpoint = binding.endpoint.ifBlank { binding.defaultEndpoint() },
        model = id,
        speaker = binding.speaker.ifBlank { binding.defaultSpeaker() },
        credentialsConfigured = credentialsConfigured,
        connectionTested = connectionTested,
    )
}

internal class ConfiguredRealtimeProvider(
    private val resolved: ResolvedVoiceModel,
    private val binding: RealtimeBinding,
    private val delegate: CallRealtimeProvider,
) : CallRealtimeProvider {
    private val profile = resolved.model.realtimeProfile(credentialsConfigured = true)
    private val credentials = resolved.account.credentials.let {
        VolcRealtimeCredentials(it.apiKey, it.appId, it.accessKey, resolved.providerHeaders)
    }

    init {
        val keyOnly = binding.protocol == RealtimeProtocol.OpenAiRealtime || binding.protocol == RealtimeProtocol.GeminiLive
        if (!credentials.valid || (keyOnly && resolved.account.credentials.apiKey.isBlank())) {
            throw VoiceModelError.MissingCredentials()
        }
    }

    override fun validate(profile: CallVoiceProfile, systemPrompt: String, enablePhoneDtmf: Boolean) {
        try {
            delegate.validate(this.profile, systemPrompt, enablePhoneDtmf)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Throwable) {
            throw VoiceModelError.from(error)
        }
    }

    override suspend fun connect(
        profile: CallVoiceProfile,
        credentials: VolcRealtimeCredentials,
        systemPrompt: String,
        enablePhoneDtmf: Boolean,
        languageTag: String?,
    ): CallRealtimeSession = try {
        CategorizedRealtimeSession(delegate.connect(this.profile, this.credentials, systemPrompt, enablePhoneDtmf, languageTag))
    } catch (error: CancellationException) {
        throw error
    } catch (error: Throwable) {
        throw VoiceModelError.from(error)
    }
}

internal fun ResolvedVoiceModel.realtimeBinding(protocol: RealtimeProtocol): RealtimeBinding {
    val binding = model.realtime ?: throw VoiceModelError.Unsupported(VoiceCapability.REALTIME)
    if (binding.protocol != protocol) throw VoiceModelError.Unsupported(VoiceCapability.REALTIME, binding.protocol.name)
    return binding
}
