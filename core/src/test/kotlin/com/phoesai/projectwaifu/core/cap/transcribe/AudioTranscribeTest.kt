package com.phoesai.projectwaifu.core.cap.transcribe

import com.phoesai.projectwaifu.core.model.ModelError
import com.phoesai.projectwaifu.core.screen.visual.Shots
import com.phoesai.projectwaifu.core.tool.Args
import com.phoesai.projectwaifu.core.tool.EvidenceLog
import com.phoesai.projectwaifu.core.tool.ToolConfig
import com.phoesai.projectwaifu.core.tool.ToolContext
import com.phoesai.projectwaifu.core.tool.ToolIndex
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Test

class AudioTranscribeTest {
    private fun ctx(port: TranscribePort): ToolContext {
        val capability = TranscribeCapability(fixedPort = port)
        val ctx = ToolContext(ToolConfig(false, null, false, null, false, false, null, null, null, null, null), EvidenceLog(), ToolIndex(capability.tools()), null, Shots())
        capability.onTaskStart(ctx)
        return ctx
    }

    @Test fun rejectedKeyPointsToThePageWhereTheModelIsChosen() = runTest {
        val ctx = ctx(object : TranscribePort {
            override suspend fun transcribe(path: String, language: String?): Transcript = throw ModelError.Auth()
        })
        val r = AudioTranscribe.execute(Args(AudioTranscribe.def, buildJsonObject { put("path", "/workspace/inbox/voice.m4a") }), ctx)
        assertEquals("transcribe_auth_failed", r.content["error"]!!.jsonPrimitive.content)
        // 「语音转文字」页 12-02 起叫「语音输入」，和界面资源里的同一句一致
        assertEquals("The transcription service rejected the API key. Check Settings › Model › Voice input.", r.content["message"]!!.jsonPrimitive.content)
    }
}
