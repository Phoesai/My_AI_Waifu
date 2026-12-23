package com.wangzan101.mika.core.safety.guard

/**
 * Safety blocklist ported from Project_Waifu_Android for Task 1B.
 *
 * Blocks automated agent actions and screen reads against Myanmar banking/wallet apps
 * and sensitive HyperOS/MIUI system security packages.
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
     * Returns true if [packageName] matches a blocked HyperOS system package
     * or any Myanmar banking/wallet keyword (case-insensitive substring match).
     */
    fun isBlocked(packageName: String?): Boolean {
        if (packageName.isNullOrBlank()) return false
        val normalized = packageName.trim().lowercase()
        if (normalized in SYSTEM_PACKAGES) return true
        return MYANMAR_BANKING_KEYWORDS.any { keyword -> normalized.contains(keyword) }
    }
}
