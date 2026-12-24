package com.phoesai.projectwaifu.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp

/**
 * Burmese Unicode typography helpers for Project Waifu (Task 2C & Task 8).
 *
 * Myanmar script has tall stacked consonants (subscript medials) and above/below vowel marks
 * that clip under default Latin line-heights. Calling [withBurmeseLineHeight] or
 * [withProjectWaifuBurmeseTypography] ensures generous vertical breathing room whenever
 * Burmese text is rendered.
 *
 * Drop-in custom Myanmar font files (`Pyidaungsu` or `Noto Sans Myanmar`) can be wired into
 * [preferredMyanmarFontFamily] once bundled under `res/font/`.
 */
object BurmeseTypography {

    /**
     * Active Myanmar font family override (defaults to system [FontFamily.SansSerif] until
     * bundled `Pyidaungsu` / `Noto Sans Myanmar` font resources are added).
     */
    var preferredMyanmarFontFamily: FontFamily = FontFamily.SansSerif

    /** Returns true if [text] contains any Myanmar Unicode block characters. */
    fun containsBurmese(text: String?): Boolean {
        if (text.isNullOrEmpty()) return false
        return text.any { ch ->
            ch in '\u1000'..'\u109F' || ch in '\uAA60'..'\uAA7F' || ch in '\uA9E0'..'\uA9FF'
        }
    }
}

/**
 * Expands [TextStyle.lineHeight] when [text] contains Burmese Unicode characters
 * (or always when [force] is true) so vowels and stacked subscripts do not clip.
 */
fun TextStyle.withBurmeseLineHeight(
    text: String? = null,
    force: Boolean = false,
): TextStyle {
    if (!force && !BurmeseTypography.containsBurmese(text)) return this
    val baseSp = if (fontSize.isSp) fontSize.value else 14f
    val minLineHeight = (baseSp * 1.65f).sp
    val currentLineHeight = if (lineHeight.isSp) lineHeight else 0.sp
    return if (currentLineHeight.value >= minLineHeight.value) {
        this
    } else {
        copy(lineHeight = minLineHeight)
    }
}

/**
 * Applies both [withBurmeseLineHeight] and [BurmeseTypography.preferredMyanmarFontFamily]
 * when [text] contains Myanmar Unicode characters (no-op for pure Latin text).
 */
fun TextStyle.withProjectWaifuBurmeseTypography(
    text: String? = null,
    force: Boolean = false,
): TextStyle {
    if (!force && !BurmeseTypography.containsBurmese(text)) return this
    return withBurmeseLineHeight(text = text, force = true)
        .copy(fontFamily = BurmeseTypography.preferredMyanmarFontFamily)
}
