package com.phoesai.projectwaifu

import com.phoesai.projectwaifu.core.action.ActionExecutor
import com.phoesai.projectwaifu.core.action.ActionRecorder
import com.phoesai.projectwaifu.core.action.Origin
import com.phoesai.projectwaifu.core.action.execution
import com.phoesai.projectwaifu.core.safety.guard.OperationGuards
import com.phoesai.projectwaifu.core.model.Part
import com.phoesai.projectwaifu.core.run.record.RunSink
import com.phoesai.projectwaifu.core.tool.ToolDispatcher
import com.phoesai.projectwaifu.core.tool.ToolExecution

/** 设备测试里直接做一个工具调用:和产品一样经执行入口(不配确认关卡,不等锁屏)。 */
suspend fun ToolDispatcher.runAction(call: Part.ToolCall): ToolExecution =
    ActionExecutor(this, OperationGuards(), null, gate = {}, recorder = ActionRecorder(RunSink.NONE)).run(call, Origin.Model(0)).execution()
