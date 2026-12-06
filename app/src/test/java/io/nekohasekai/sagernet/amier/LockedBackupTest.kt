package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.lock.LockedBackup
import io.nekohasekai.sagernet.amier.lock.LockedProfile
import org.junit.Assert.assertEquals
import org.junit.Test

class LockedBackupTest {
    private val a = LockedProfile(1L, "bodyA", "vless:a.com:443")
    private val b = LockedProfile(2L, "bodyB", "vmess:b.com:80")

    @Test
    fun exportDropsRowsWithoutProfile() {
        assertEquals(listOf(a), LockedBackup.rowsFor(listOf(a, b), setOf(1L, 3L)))
    }

    @Test
    fun restoreKeepsOnlyRowsOfRestoredProfiles() {
        assertEquals(listOf(b), LockedBackup.rowsFor(listOf(a, b), setOf(2L)))
    }

    @Test
    fun oldBackupWithoutLockedSectionRestoresNothing() {
        assertEquals(emptyList<LockedProfile>(), LockedBackup.rowsFor(null, setOf(1L, 2L)))
    }
}
