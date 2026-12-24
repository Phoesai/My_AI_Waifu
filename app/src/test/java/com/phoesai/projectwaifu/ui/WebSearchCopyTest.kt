package com.phoesai.projectwaifu.ui

import com.phoesai.projectwaifu.core.search.WebSearchProvider
import com.phoesai.projectwaifu.i18n.ChineseTexts
import com.phoesai.projectwaifu.i18n.ResFileTexts
import com.phoesai.projectwaifu.i18n.UiText
import com.phoesai.projectwaifu.settings.GroundingStatus
import com.phoesai.projectwaifu.settings.WebSearchConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import com.phoesai.projectwaifu.settings.ui.WebSearchCopy

class WebSearchCopyTest {
    @get:Rule val texts = ChineseTexts()

    @Test fun googleSearchCopyReflectsGroundingAvailability() {
        val prev = UiText.source
        UiText.source = ResFileTexts.english
        try {
            assertEquals("Google Search", WebSearchCopy.name(WebSearchProvider.Google))
            val note = WebSearchCopy.note(WebSearchProvider.Google)
            assertTrue(note.contains("Gemini"))

            val withProvider = GroundingStatus(available = false, providerName = "LM Studio")
            assertTrue(
                WebSearchCopy.problem(
                    WebSearchProvider.Google,
                    WebSearchProvider.Problem.UnsupportedProvider,
                    withProvider,
                ).contains("LM Studio"),
            )

            val noModel = GroundingStatus(available = false, providerName = null)
            assertTrue(
                WebSearchCopy.problem(
                    WebSearchProvider.Google,
                    WebSearchProvider.Problem.UnsupportedProvider,
                    noModel,
                ).contains("Settings"),
            )

            assertEquals(
                "Unavailable",
                WebSearchCopy.value(
                    WebSearchConfig(
                        enabled = true,
                        provider = WebSearchProvider.Google,
                        grounding = withProvider,
                    ),
                ),
            )
            assertEquals(
                "Google Search",
                WebSearchCopy.value(
                    WebSearchConfig(
                        enabled = true,
                        provider = WebSearchProvider.Google,
                        grounding = GroundingStatus(available = true, providerName = "Gemini"),
                    ),
                ),
            )
        } finally {
            UiText.source = prev
        }
    }
}
