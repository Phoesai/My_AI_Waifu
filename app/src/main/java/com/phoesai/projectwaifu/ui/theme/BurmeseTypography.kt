package com.phoesai.projectwaifu.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp

/**
 * Burmese Unicode typography helpers for Project Waifu — Mika Edition (Task 2C).
 *
 * Myanmar script has tall stacked consonants (subscript medials) and above/below vowel marks
 * that clip under default Latin line-heights. Calling [withBurmeseLineHeight] ensures generous
 * vertical breathing room whenever Burmese text is rendered.
 */
object BurmeseTypography {

    /** Returns true if [text] contains any Myanmar Unicode block characters (U+1000..U+109F). */
    fun containsBurmese(text: String?): Boolean {
        if (text.isNullOrEmpty()) return false
        return text.any { ch -> ch in '\u1000'..'\u109F' || ch in '\uAA60'..'\uAA7F' || ch in '\uA9E0'..'\uA9FF' }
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
