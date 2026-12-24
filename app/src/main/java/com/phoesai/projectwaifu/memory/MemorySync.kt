package com.phoesai.projectwaifu.memory

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Honest connection/sync state for Turso (libSQL) memory sync (Task 3C).
 *
 * UI and diagnostics must only display [SYNCED] after an actual remote push/pull succeeds.
 * Local-only mode defaults to [OFFLINE] with no simulated telemetry.
 */
enum class SyncState {
    SYNCED,
    PENDING,
    OFFLINE,
    ERROR,
}

/**
 * Immutable snapshot of the current memory sync status.
 */
data class MemorySyncSnapshot(
    val state: SyncState = SyncState.OFFLINE,
    val lastSyncedAtMs: Long? = null,
    val lastError: String? = null,
    val pendingChanges: Int = 0,
)

/**
 * Optional remote Turso (libSQL) sync bridge plugged into [MemoryRuntime] and [FileProfileBackend].
 *
 * Implementations must report authentic failures by throwing or returning [Result.failure].
 */
interface TursoSyncBridge {
    val isConfigured: Boolean
    suspend fun push(payload: ByteArray, scope: String): Result<Long>
    suspend fun pull(scope: String): Result<ByteArray?>
}

/**
 * Coordinates honest [SyncState] transitions across local encrypted memory files
 * and an optional [TursoSyncBridge].
 */
class MemorySyncCoordinator(
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val _snapshot = MutableStateFlow(MemorySyncSnapshot())
    val snapshot: StateFlow<MemorySyncSnapshot> = _snapshot.asStateFlow()

    @Volatile
    private var bridge: TursoSyncBridge? = null

    fun attachBridge(syncBridge: TursoSyncBridge?) {
        bridge = syncBridge
        if (syncBridge == null || !syncBridge.isConfigured) {
            _snapshot.value = _snapshot.value.copy(
                state = SyncState.OFFLINE,
                lastError = null,
            )
        } else if (_snapshot.value.pendingChanges > 0) {
            _snapshot.value = _snapshot.value.copy(state = SyncState.PENDING)
        }
    }

    /**
     * Marks a local write as pending remote sync.
     * Stays [SyncState.OFFLINE] if no remote bridge is configured.
     */
    fun markLocalChange() {
        val current = _snapshot.value
        val activeBridge = bridge
        val nextState = if (activeBridge != null && activeBridge.isConfigured) {
            SyncState.PENDING
        } else {
            SyncState.OFFLINE
        }
        _snapshot.value = current.copy(
            state = nextState,
            pendingChanges = current.pendingChanges + 1,
        )
    }

    /**
     * Attempts to push [payload] for [scope] (e.g. `"profile"`, `"memory"`) to Turso.
     */
    suspend fun syncPush(payload: ByteArray, scope: String): Result<Unit> {
        val activeBridge = bridge
        if (activeBridge == null || !activeBridge.isConfigured) {
            _snapshot.value = _snapshot.value.copy(
                state = SyncState.OFFLINE,
                lastError = null,
            )
            return Result.success(Unit)
        }

        _snapshot.value = _snapshot.value.copy(state = SyncState.PENDING, lastError = null)
        return activeBridge.push(payload, scope).fold(
            onSuccess = { syncedAt ->
                _snapshot.value = MemorySyncSnapshot(
                    state = SyncState.SYNCED,
                    lastSyncedAtMs = syncedAt.takeIf { it > 0L } ?: clock(),
                    lastError = null,
                    pendingChanges = 0,
                )
                Result.success(Unit)
            },
            onFailure = { err ->
                _snapshot.value = _snapshot.value.copy(
                    state = SyncState.ERROR,
                    lastError = err.message ?: err::class.java.simpleName,
                )
                Result.failure(err)
            },
        )
    }

    fun resetOffline() {
        _snapshot.value = MemorySyncSnapshot(state = SyncState.OFFLINE)
    }
}
