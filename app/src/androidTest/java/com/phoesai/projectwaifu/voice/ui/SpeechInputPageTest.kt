package com.phoesai.projectwaifu.voice.ui

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.phoesai.projectwaifu.ChineseUi
import com.phoesai.projectwaifu.settings.Ability
import com.phoesai.projectwaifu.settings.Provider
import com.phoesai.projectwaifu.settings.ProviderConfig
import com.phoesai.projectwaifu.settings.ProviderPresets
import com.phoesai.projectwaifu.settings.ui.models.AddForm
import com.phoesai.projectwaifu.settings.ui.models.ModelSetupUi
import com.phoesai.projectwaifu.settings.ui.models.VendorDirectoryRequest
import com.phoesai.projectwaifu.ui.theme.MikaTheme
import com.phoesai.projectwaifu.voice.SpeechChoice
import com.phoesai.projectwaifu.voice.SystemCapability
import com.phoesai.projectwaifu.voice.model.SttBinding
import com.phoesai.projectwaifu.voice.model.SttProtocol
import com.phoesai.projectwaifu.voice.model.SttSelection
import com.phoesai.projectwaifu.voice.model.SttSelectionController
import com.phoesai.projectwaifu.voice.model.VoiceAccount
import com.phoesai.projectwaifu.voice.model.VoiceSelections
import com.phoesai.projectwaifu.voice.model.VoiceCatalogSnapshot
import com.phoesai.projectwaifu.voice.model.VoiceModel
import com.phoesai.projectwaifu.voice.model.VoiceModelRef
import com.phoesai.projectwaifu.voice.model.VoiceService
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * 语音输入页:「不用」在最上面,「这台手机」里是系统识别,服务商的模型一家一组,
 * 选中的那一行右边「说一句试试」,最下面「添加服务商」打开按语音筛好的目录。
 */
@RunWith(AndroidJUnit4::class)
class SpeechInputPageTest {
    @get:Rule(order = Int.MIN_VALUE) val chinese = ChineseUi()
    @get:Rule val compose = createComposeRule()

    private val openai = Provider("p1", "My OpenAI", ProviderConfig.Kind.OpenAiResponses, "https://api.openai.com/v1")

    private fun ui(stt: SttSelection) = ModelSetupUi(
        AddForm.of(ProviderPresets.all.first()), providers = listOf(openai),
        systemSpeech = SystemCapability(available = true, onDevice = false),
        sttCatalog = VoiceCatalogSnapshot(
            services = listOf(
                SttSelectionController.SYSTEM_STT_SERVICE,
                VoiceService("provider:p1", "p1", VoiceAccount.ExistingProvider("p1")),
                VoiceService("stt-doubao", "豆包语音", VoiceAccount.VoiceOwned("s")),
            ),
            models = listOf(
                SttSelectionController.SYSTEM_STT_MODEL,
                VoiceModel("provider:p1", "gpt-transcribe", "gpt-transcribe", stt = SttBinding(SttProtocol.AudioTranscriptions)),
                VoiceModel("stt-doubao", "doubao", "Doubao Streaming", stt = SttBinding(SttProtocol.DoubaoStreaming)),
            ),
            selections = VoiceSelections(stt = stt),
        ),
    )

    @Test fun providersAreGroupedAndAddProviderOpensTheVoiceDirectory() {
        val picked = mutableListOf<Any>()
        val asked = mutableListOf<VendorDirectoryRequest.Ask>()
        compose.setContent {
            MikaTheme {
                SpeechInputPage(
                    ui(SttSelection.Model(SttSelectionController.SYSTEM_STT_REF)),
                    SpeechPickActions(pick = { picked += it }, pickRef = { picked += it }),
                    onBack = {}, onOpenVoicePacks = null, onAsk = { asked += it },
                )
            }
        }
        compose.onNodeWithTag("speech-system").assertIsSelected()
        compose.onNodeWithTag("speech-try").assertExists()
        compose.onNodeWithText("这台手机").assertExists()
        compose.onNodeWithText("My OpenAI").performScrollTo()
        compose.onNodeWithText("豆包语音").performScrollTo()
        compose.onNodeWithText("说完再出字 · 按用量计费").assertExists()

        compose.onNodeWithTag("voice-choice-stt-doubao-doubao").performScrollTo().performClick()
        assertEquals(listOf<Any>(VoiceModelRef("stt-doubao", "doubao", com.phoesai.projectwaifu.voice.model.VoiceCapability.STT)), picked)

        compose.onNodeWithTag("speech-off").performClick()
        assertEquals(SpeechChoice.Off, picked.last())

        compose.onNodeWithTag("media-add-provider").performScrollTo().performClick()
        assertEquals(listOf(VendorDirectoryRequest.Ask(Ability.Listen)), asked)
    }
}
