package com.phoesai.projectwaifu.core.model

/**
 * Honest connection status for per-key BYOK diagnostics (Task 2D).
 *
 * UI must never display CONNECTED unless a real network ping succeeded.
 */
enum class KeyConnectionState(val label: String) {
    NOT_SET("NOT SET"),
    SAVED("SAVED"),
    TESTING("TESTING..."),
    CONNECTED("CONNECTED"),
    FAILED("FAILED"),
}

/** Result of a standalone provider connectivity check. */
data class KeyTestResult(
    val providerId: String,
    val state: KeyConnectionState,
    val latencyMs: Long? = null,
    val httpCode: Int? = null,
    val message: String? = null,
)
