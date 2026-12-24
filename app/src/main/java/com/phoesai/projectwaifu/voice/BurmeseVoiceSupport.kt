package com.phoesai.projectwaifu.voice

import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Honest Burmese (`my-MM`) STT helper with CJK hallucination guard (Task 2C).
 *
 * Many Android / Whisper / cloud STT engines occasionally hallucinate Chinese/Japanese/Korean
 * characters when listening to Burmese speech or silence. [BurmeseSttHelper] detects those
 * hallucinations cleanly and provides a ready-to-use `my-MM` [RecognizerIntent].
 */
object BurmeseSttHelper {

    const val LOCALE_MY_MM = "my-MM"
    const val LOCALE_EN_US = "en-US"

    /**
     * Builds a foreground push-to-talk [Intent] explicitly tuned for Burmese (`my-MM`)
     * speech recognition with partial results enabled for responsive feedback.
     */
    fun createRecognizerIntent(
        languageTag: String = LOCALE_MY_MM,
        prompt: String = "မြန်မာလို ပြောပါ (Speak in Burmese)",
    ): Intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageTag)
        putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
    }

    /** Result of inspecting an STT transcript for unexpected CJK characters. */
    data class GuardResult(
        val text: String,
        val hasCjkHallucination: Boolean,
        val warning: String? = null,
    )

    /**
     * Checks [transcript] for unexpected CJK characters while in `my-MM` mode.
     * Never silently replaces or fabricates words — surfaces an honest warning instead.
     */
    fun inspectTranscript(
        transcript: String,
        activeLanguageTag: String = LOCALE_MY_MM,
    ): GuardResult {
        val cleaned = transcript.trim()
        if (cleaned.isEmpty() || !activeLanguageTag.startsWith("my", ignoreCase = true)) {
            return GuardResult(text = cleaned, hasCjkHallucination = false)
        }
        val hasCjk = cleaned.any { ch ->
            ch in '\u4E00'..'\u9FFF' || // CJK Unified Ideographs
                ch in '\u3040'..'\u30FF' || // Hiragana & Katakana
                ch in '\uAC00'..'\uD7AF' // Hangul Syllables
        }
        return if (hasCjk) {
            GuardResult(
                text = cleaned,
                hasCjkHallucination = true,
                warning = "Unexpected CJK characters detected in my-MM transcript. Please retry or check voice language.",
            )
        } else {
            GuardResult(text = cleaned, hasCjkHallucination = false)
        }
    }
}

/** Honest local Android TTS availability status for `my-MM`. */
enum class LocalTtsStatus(val label: String) {
    READY("LOCAL VOICE READY"),
    MISSING_VOICE_DATA("MISSING VOICE DATA"),
    UNSUPPORTED("LANGUAGE NOT SUPPORTED"),
    UNKNOWN("NOT CHECKED"),
}

/**
 * Honest local TTS checker that calls [TextToSpeech.setLanguage] / [TextToSpeech.isLanguageAvailable]
 * instead of faking a ready state.
 */
object LocalBurmeseTtsCheck {

    val MYANMAR_LOCALE: Locale = Locale("my", "MM")

    fun checkAvailability(tts: TextToSpeech?): LocalTtsStatus {
        if (tts == null) return LocalTtsStatus.UNKNOWN
        return when (tts.isLanguageAvailable(MYANMAR_LOCALE)) {
            TextToSpeech.LANG_AVAILABLE,
            TextToSpeech.LANG_COUNTRY_AVAILABLE,
            TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE,
            -> LocalTtsStatus.READY

            TextToSpeech.LANG_MISSING_DATA -> LocalTtsStatus.MISSING_VOICE_DATA
            else -> LocalTtsStatus.UNSUPPORTED
        }
    }

    /** Launches the system TTS voice data installer so the user can install `my-MM` locally. */
    fun openInstallVoiceData(context: Context): Boolean = runCatching {
        val intent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}
