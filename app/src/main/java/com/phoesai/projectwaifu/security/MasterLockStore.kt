package com.phoesai.projectwaifu.security

import android.content.Context
import android.provider.Settings
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Immutable owner identity constants for Project Waifu.
 */
object MasterIdentity {
    const val FULL_NAME_EN = "Min Thway Khaing"
    const val FULL_NAME_MM = "မင်းသွေးခိုင်"
    const val NICKNAME = "phoe sai"
    const val PROMPT_TEXT = "Master Min Thway Khaing ဖြစ်ကြောင်း သက်သေပြပါ"

    val BIOGRAPHY_SUMMARY: String =
        "Master identity: $FULL_NAME_EN (Burmese: $FULL_NAME_MM, nickname: $NICKNAME)."
}

/**
 * Device-bound Master Passcode store using salted SHA-256 hashing.
 *
 * - Never stores the passcode in plaintext.
 * - Binds the stored salt/hash to the current device's `ANDROID_ID` so copying the APK
 *   or preferences to another device will not bypass the lock.
 * - Supports both typed passcode verification and Burmese/English voice phrase matching.
 */
class MasterLockStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val deviceId: String =
        Settings.Secure.getString(appContext.contentResolver, Settings.Secure.ANDROID_ID)
            ?.takeIf { it.isNotBlank() } ?: "unknown-device"

    init {
        ensureDefaultHashInitialized()
    }

    /** Returns true when the lock gate is enabled (defaults to true). */
    fun isLockEnabled(): Boolean = prefs.getBoolean(KEY_LOCK_ENABLED, true)

    fun setLockEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LOCK_ENABLED, enabled).apply()
    }

    /** Verifies a typed passcode against the device-bound salted SHA-256 hash. */
    fun verifyPasscode(input: String): Boolean {
        val normalized = normalizeDigits(input.trim())
        if (normalized.isEmpty()) return false
        val salt = prefs.getString(KEY_SALT, null) ?: return false
        val storedHash = prefs.getString(KEY_HASH, null) ?: return false
        val candidateHash = sha256Hex("$salt:$deviceId:$normalized")
        return constantTimeEquals(storedHash, candidateHash)
    }

    /**
     * Verifies a spoken Burmese or English phrase (e.g. `"86"`, `"၈၆"`, `"ရှစ်ဆယ့်ခြောက်"`,
     * `"eighty six"`, `"eighty-six"`).
     */
    fun verifyVoicePhrase(transcript: String): Boolean {
        val cleaned = transcript.trim().lowercase()
        if (cleaned.isEmpty()) return false
        if (verifyPasscode(cleaned)) return true
        val voiceMatch = VOICE_PHRASE_CANDIDATES.any { phrase ->
            cleaned.contains(phrase)
        }
        return voiceMatch && verifyPasscode(DEFAULT_PASSCODE)
    }

    /** Updates the passcode to a new device-bound salted SHA-256 hash. */
    fun updatePasscode(newPasscode: String): Boolean {
        val normalized = normalizeDigits(newPasscode.trim())
        if (normalized.isEmpty()) return false
        val newSalt = generateSalt()
        val newHash = sha256Hex("$newSalt:$deviceId:$normalized")
        prefs.edit()
            .putString(KEY_SALT, newSalt)
            .putString(KEY_HASH, newHash)
            .apply()
        return true
    }

    private fun ensureDefaultHashInitialized() {
        val existingHash = prefs.getString(KEY_HASH, null)
        val existingSalt = prefs.getString(KEY_SALT, null)
        if (!existingHash.isNullOrBlank() && !existingSalt.isNullOrBlank()) return
        val salt = generateSalt()
        val hash = sha256Hex("$salt:$deviceId:$DEFAULT_PASSCODE")
        prefs.edit()
            .putString(KEY_SALT, salt)
            .putString(KEY_HASH, hash)
            .putBoolean(KEY_LOCK_ENABLED, true)
            .apply()
    }

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun sha256Hex(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var diff = 0
        for (i in a.indices) {
            diff = diff or (a[i].code xor b[i].code)
        }
        return diff == 0
    }

    private fun normalizeDigits(raw: String): String = buildString(raw.length) {
        for (ch in raw) {
            append(
                when (ch) {
                    in '၀'..'၉' -> ('0'.code + (ch.code - '၀'.code)).toChar()
                    else -> ch
                },
            )
        }
    }

    companion object {
        private const val PREFS_NAME = "project_waifu_master_lock"
        private const val KEY_LOCK_ENABLED = "lock_enabled"
        private const val KEY_SALT = "passcode_salt"
        private const val KEY_HASH = "passcode_hash"
        private const val DEFAULT_PASSCODE = "86"

        private val VOICE_PHRASE_CANDIDATES = listOf(
            "86",
            "၈၆",
            "ရှစ်ဆယ့်ခြောက်",
            "ရှစ်ဆယ်ခြောက်",
            "eighty six",
            "eighty-six",
        )
    }
}
