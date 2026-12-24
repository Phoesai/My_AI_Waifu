package com.phoesai.projectwaifu.core.cap.video

import com.phoesai.projectwaifu.core.tool.AgentTool

internal object VideoGroup {
    val tools: List<AgentTool> = listOf(VideoFrames, VideoInfoTool, VideoSave, VideoGenerate)
}
