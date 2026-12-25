package com.phoesai.projectwaifu.persona

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext
import java.io.File

enum class WaifuPersona(
    val id: String,
    val displayName: String,
) {
    ALICE("alice", "Alice"),
    ZERO_TWO("zero_two", "Zero Two"),
    MIKASA("mikasa", "Mikasa");

    companion object {
        fun fromId(id: String?): WaifuPersona =
            entries.firstOrNull { it.id == id } ?: ALICE
    }
}

/**
 * Persists the active Waifu persona (Alice / Zero Two / Mikasa) and each
 * character's custom uploaded avatar image path on local storage.
 */
class WaifuProfileStore(private val context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _activePersona = MutableStateFlow(
        WaifuPersona.fromId(prefs.getString(KEY_ACTIVE_PERSONA, WaifuPersona.ALICE.id))
    )
    val activePersona: StateFlow<WaifuPersona> = _activePersona.asStateFlow()

    private val _avatarPaths = MutableStateFlow(loadAllAvatarPaths())
    val avatarPaths: StateFlow<Map<WaifuPersona, String?>> = _avatarPaths.asStateFlow()

    fun setActivePersona(persona: WaifuPersona) {
        prefs.edit().putString(KEY_ACTIVE_PERSONA, persona.id).apply()
        _activePersona.value = persona
    }

    fun avatarPathFor(persona: WaifuPersona): String? = _avatarPaths.value[persona]

    /**
     * Copies the picked [uri] into app-internal storage under `files/waifu_avatars/`
     * so it remains accessible across restarts and inside the floating overlay.
     */
    suspend fun saveAvatarFromUri(persona: WaifuPersona, uri: Uri): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.filesDir, AVATAR_DIR).apply { mkdirs() }
                val dest = File(dir, "${persona.id}_avatar.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                } ?: return@runCatching null

                val path = dest.absolutePath
                prefs.edit().putString(avatarKey(persona), path).apply()
                _avatarPaths.value = loadAllAvatarPaths()
                path
            }.getOrNull()
        }

    fun clearAvatar(persona: WaifuPersona) {
        val existing = prefs.getString(avatarKey(persona), null)
        if (!existing.isNullOrBlank()) {
            runCatching { File(existing).delete() }
        }
        prefs.edit().remove(avatarKey(persona)).apply()
        _avatarPaths.value = loadAllAvatarPaths()
    }

    private fun loadAllAvatarPaths(): Map<WaifuPersona, String?> =
        WaifuPersona.entries.associateWith { persona ->
            val path = prefs.getString(avatarKey(persona), null)
            if (!path.isNullOrBlank() && File(path).exists()) path else null
        }

    private fun avatarKey(persona: WaifuPersona) = "avatar_path_${persona.id}"

    companion object {
        private const val PREFS_NAME = "waifu_profile_prefs"
        private const val KEY_ACTIVE_PERSONA = "active_persona"
        private const val AVATAR_DIR = "waifu_avatars"

        /** Synchronous read of the active persona for frame-1 theme initialization. */
        fun readActivePersona(context: Context): WaifuPersona {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return WaifuPersona.fromId(prefs.getString(KEY_ACTIVE_PERSONA, WaifuPersona.ALICE.id))
        }

        /**
         * Emits the current active persona and every subsequent change across any
         * [WaifuProfileStore] instance so the root theme switches live without recreating Activity.
         */
        fun observeActivePersona(context: Context): Flow<WaifuPersona> = callbackFlow {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
                if (key == null || key == KEY_ACTIVE_PERSONA) {
                    trySend(WaifuPersona.fromId(prefs.getString(KEY_ACTIVE_PERSONA, WaifuPersona.ALICE.id)))
                }
            }
            prefs.registerOnSharedPreferenceChangeListener(listener)
            send(WaifuPersona.fromId(prefs.getString(KEY_ACTIVE_PERSONA, WaifuPersona.ALICE.id)))
            awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
        }.distinctUntilChanged()
    }
}
