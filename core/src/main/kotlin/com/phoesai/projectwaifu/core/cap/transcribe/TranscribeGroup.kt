package com.phoesai.projectwaifu.core.cap.transcribe

import com.phoesai.projectwaifu.core.tool.AgentTool

internal object TranscribeGroup {
    val tools: List<AgentTool> = listOf(AudioTranscribe)
}
