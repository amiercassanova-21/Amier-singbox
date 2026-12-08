package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.usage.DailyUsage
import io.nekohasekai.sagernet.amier.usage.ExpiryReminder
import io.nekohasekai.sagernet.amier.usage.usageSeries
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class UsageHistoryTest {
    @Test fun hariKosongDiisiNol() {
        val rows = listOf(DailyUsage("2026-12-06", 100, 50), DailyUsage("2026-12-08", 10, 0))
        val s = usageSeries(rows, LocalDate.of(2026, 12, 8), 3)
        assertEquals(listOf(LocalDate.of(2026, 12, 6), LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 8)), s.map { it.first })
        assertEquals(listOf(150L, 0L, 10L), s.map { it.second })
    }

    @Test fun barisDiLuarRentangDiabaikan() {
        val s = usageSeries(listOf(DailyUsage("2026-11-01", 999, 0)), LocalDate.of(2026, 12, 8), 7)
        assertEquals(7, s.size)
        assertEquals(0L, s.sumOf { it.second })
    }

    @Test fun bacaExpire() {
        assertEquals(1765000000L, ExpiryReminder.parseExpire("upload=1; download=2; total=3; expire=1765000000"))
        assertNull(ExpiryReminder.parseExpire("upload=1; download=2; total=3"))
        assertNull(ExpiryReminder.parseExpire("expire=0"))
    }

    @Test fun sisaHari() {
        val now = 1_765_000_000_000L
        assertEquals(3L, ExpiryReminder.daysLeft(1_765_000_000L + 3 * 86400 + 100, now))
        assertEquals(0L, ExpiryReminder.daysLeft(1_765_000_000L + 3600, now))
    }

    @Test fun ingatkanSekaliDalamTigaHari() {
        val now = 1_765_000_000_000L
        val exp = 1_765_000_000L + 2 * 86400
        val due = ExpiryReminder.due(listOf(Triple(7L, "Admin", "expire=$exp")), now, notified = emptySet())
        assertEquals(1, due.size)
        assertEquals(2L, due[0].daysLeft)
        assertEquals(emptyList<Any>(), ExpiryReminder.due(listOf(Triple(7L, "Admin", "expire=$exp")), now, notified = setOf(due[0].key)))
        val far = 1_765_000_000L + 10 * 86400
        assertEquals(emptyList<Any>(), ExpiryReminder.due(listOf(Triple(7L, "Admin", "expire=$far")), now, emptySet()))
        val past = 1_765_000_000L - 86400
        assertEquals(emptyList<Any>(), ExpiryReminder.due(listOf(Triple(7L, "Admin", "expire=$past")), now, emptySet()))
    }
}
