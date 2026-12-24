package com.phoesai.projectwaifu.core.safety.guard

import com.phoesai.projectwaifu.core.action.ApprovalSettings
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockedPackagesTest {

    @Test
    fun `autonomous mode default ASK is off`() {
        assertFalse(ApprovalSettings.ASK.autonomous())
    }

    @Test
    fun `HyperOS system packages require confirmation instead of hard block`() {
        assertFalse(BlockedPackages.isBlocked("com.miui.securitycenter"))
        assertFalse(BlockedPackages.isBlocked("com.lbe.security.miui"))
        assertTrue(BlockedPackages.requiresUserConfirmation("com.miui.securitycenter"))
        assertTrue(BlockedPackages.requiresUserConfirmation("com.lbe.security.miui"))
    }

    @Test
    fun `hard-blocks Myanmar banking and wallet keywords`() {
        assertTrue(BlockedPackages.isBlocked("com.kbzbank.kpaycustomer"))
        assertTrue(BlockedPackages.isBlocked("com.kbzpay.app"))
        assertTrue(BlockedPackages.isBlocked("mm.com.wavemoney.wavepay"))
        assertTrue(BlockedPackages.isBlocked("com.ayabank.ayapay"))
        assertTrue(BlockedPackages.isBlocked("com.cbbank.cbpay"))
        assertTrue(BlockedPackages.isBlocked("com.onepay.wallet"))
        assertTrue(BlockedPackages.isBlocked("com.uab.uabpay"))
        assertTrue(BlockedPackages.isBlocked("com.okdollar.app"))
        assertTrue(BlockedPackages.isBlocked("com.digitalkyat.wallet"))
    }

    @Test
    fun `allows normal packages and handles blank input`() {
        assertFalse(BlockedPackages.isBlocked("com.android.chrome"))
        assertFalse(BlockedPackages.isBlocked("org.telegram.messenger"))
        assertFalse(BlockedPackages.requiresUserConfirmation("com.android.chrome"))
        assertFalse(BlockedPackages.isBlocked(""))
        assertFalse(BlockedPackages.isBlocked(null))
        assertFalse(BlockedPackages.requiresUserConfirmation(""))
        assertFalse(BlockedPackages.requiresUserConfirmation(null))
    }
}
