package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.proxy.StablePing
import io.nekohasekai.sagernet.amier.proxy.legacyTestMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Polish082Test {
    @Test
    fun legacyUrlTestOnLockedFallsBackToTcp() {
        assertEquals(1, legacyTestMode(2, locked = true))
        assertEquals(2, legacyTestMode(2, locked = false))
        assertEquals(0, legacyTestMode(0, locked = true))
    }

    @Test
    fun stableRoundDueUsesCurrentInterval() {
        // Interval diturunkan dari 30 ke 1 menit: putaran langsung jatuh tempo setelah 1 menit.
        assertTrue(StablePing.roundDue(elapsedMs = 61_000L, intervalMinutes = 1))
        assertFalse(StablePing.roundDue(elapsedMs = 59_000L, intervalMinutes = 1))
        assertFalse(StablePing.roundDue(elapsedMs = 10 * 60_000L, intervalMinutes = 30))
        assertTrue(StablePing.roundDue(elapsedMs = 31 * 60_000L, intervalMinutes = 99)) // dibatasi ke 30 menit
    }
}
