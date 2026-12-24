package com.phoesai.projectwaifu.core.cap.phone.skydive

import com.phoesai.projectwaifu.core.capability.Capability
import com.phoesai.projectwaifu.core.capability.CapabilityKey
import com.phoesai.projectwaifu.core.capability.CapabilityStatus
import com.phoesai.projectwaifu.core.capability.PromptEnv
import com.phoesai.projectwaifu.core.prompt.Prompts
import com.phoesai.projectwaifu.core.screen.uistate.ScreenPort
import com.phoesai.projectwaifu.core.tool.AgentTool
import com.phoesai.projectwaifu.core.tool.ToolContext

/** 把手机屏上的一段操作整段交给 ChatGPT Skydive 做(用户登录了 Skydive 才装)。 */
const val SKYDIVE = "skydive"

internal class SkydiveCapability(val port: SkydivePort, val screen: ScreenPort) : Capability {
    override val id = SKYDIVE

    override fun status(): CapabilityStatus = CapabilityStatus.Available

    override fun tools(): List<AgentTool> = SkydiveGroup.tools

    override fun sections(env: PromptEnv): List<String> =
        if (env.isOpen(id) && tools().any { it.name in env.offered }) listOf(env.gate(Prompts.capability(SKYDIVE))) else emptyList()

    override fun onTaskStart(ctx: ToolContext) {
        ctx[KEY] = this
    }

    companion object {
        val KEY = CapabilityKey<SkydiveCapability>(SKYDIVE)
    }
}

internal object SkydiveGroup {
    val tools: List<AgentTool> = listOf(SkydiveOperate)
}
