package com.phoesai.projectwaifu.settings

/** Default appearance is OLED Dark (#05070D) for Project Waifu cockpit consistency. */
enum class ThemeMode {
    System, Light, Dark;

    companion object {
        fun parse(s: String?): ThemeMode = entries.firstOrNull { it.name == s } ?: Dark
    }
}
