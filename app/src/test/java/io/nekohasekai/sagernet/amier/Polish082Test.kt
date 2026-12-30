package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.proxy.legacyTestMode
import org.junit.Assert.assertEquals
import org.junit.Test

class Polish082Test {
    @Test
    fun legacyUrlTestOnLockedFallsBackToTcp() {
        assertEquals(1, legacyTestMode(2, locked = true))
        assertEquals(2, legacyTestMode(2, locked = false))
        assertEquals(0, legacyTestMode(0, locked = true))
    }
}
