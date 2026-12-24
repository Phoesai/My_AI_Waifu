package com.phoesai.projectwaifu.core.safety.guard

/**
 * Safety policy for Project Waifu — Mika Edition.
 *
 * - Myanmar banking & wallet apps are hard-blocked (`isBlocked = true`).
 * - HyperOS/MIUI system security packages are NOT hard-blocked so Mika's guided
 *   permission/setup flow continues to work; instead they require explicit user
 *   confirmation (`requiresUserConfirmation = true`).
 */
object BlockedPackages {

    /** Exact package names for HyperOS/MIUI system security packages. */
    val SYSTEM_PACKAGES: Set<String> = setOf(
        "com.miui.securitycenter",
        "com.lbe.security.miui",
    )

    /** Package/app-name keywords for Myanmar banking & wallet apps. */
    val MYANMAR_BANKING_KEYWORDS: Set<String> = setOf(
        "kpay",
        "kbzpay",
        "wavepay",
        "ayapay",
        "cbpay",
        "onepay",
        "uabpay",
        "okdollar",
        "digitalkyat",
    )

    /**
     * Returns true ONLY if [packageName] matches a hard-blocked Myanmar banking/wallet keyword.
     * HyperOS system packages are intentionally allowed through with confirmation so onboarding
     * and guided permission setup remain functional.
     */
    fun isBlocked(packageName: String?): Boolean {
        if (packageName.isNullOrBlank()) return false
        val normalized = packageName.trim().lowercase()
        return MYANMAR_BANKING_KEYWORDS.any { keyword -> normalized.contains(keyword) }
    }

    /**
     * Returns true if interacting with [packageName] should prompt the user for explicit
     * confirmation rather than being hard-blocked (e.g. HyperOS security & permission settings).
     */
    fun requiresUserConfirmation(packageName: String?): Boolean {
        if (packageName.isNullOrBlank()) return false
        val normalized = packageName.trim().lowercase()
        return normalized in SYSTEM_PACKAGES
    }
}
