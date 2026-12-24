package com.wangzan101.mika.core.safety.guard

import com.wangzan101.mika.core.action.ApprovalSettings
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockedPackagesTest {

    @Test
    fun `autonomous mode default ASK is off`() {
        assertFalse(ApprovalSettings.ASK.autonomous())
    }

    @Test
    fun `blocks HyperOS system security packages`() {
        assertTrue(BlockedPackages.isBlocked("com.miui.securitycenter"))
        assertTrue(BlockedPackages.isBlocked("com.lbe.security.miui"))
    }

    @Test
    fun `blocks Myanmar banking and wallet keywords`() {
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
        assertFalse(BlockedPackages.isBlocked(""))
        assertFalse(BlockedPackages.isBlocked(null))
    }
}
