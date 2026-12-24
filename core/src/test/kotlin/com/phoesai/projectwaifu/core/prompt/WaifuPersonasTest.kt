package com.phoesai.projectwaifu.core.prompt

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WaifuPersonasTest {

    @Test
    fun `contains Alice, Zero Two, and Mikasa with expected colors`() {
        assertEquals(3, WaifuPersonas.ALL.size)
        assertEquals("#06B6D4", WaifuPersonas.ALICE.accentHex)
        assertEquals("#F43F5E", WaifuPersonas.ZERO_TWO.accentHex)
        assertEquals("#CBD5E1", WaifuPersonas.MIKASA.accentHex)
    }

    @Test
    fun `byId resolves case-insensitively and falls back to Alice`() {
        assertEquals(WaifuPersonas.ZERO_TWO, WaifuPersonas.byId("ZERO_TWO"))
        assertEquals(WaifuPersonas.MIKASA, WaifuPersonas.byId("mikasa"))
        assertEquals(WaifuPersonas.ALICE, WaifuPersonas.byId("unknown"))
        assertEquals(WaifuPersonas.ALICE, WaifuPersonas.byId(null))
    }

    @Test
    fun `all presets define non-blank instructions`() {
        assertTrue(WaifuPersonas.ALL.all { it.defaultInstructions.isNotBlank() })
    }
}
