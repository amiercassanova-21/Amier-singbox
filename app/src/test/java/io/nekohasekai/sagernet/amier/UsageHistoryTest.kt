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

    @Test fun sisaHariMenurutTanggalKalender() {
        val zone = java.time.ZoneOffset.UTC
        val now = java.time.LocalDateTime.of(2026, 12, 8, 22, 0).toInstant(zone).toEpochMilli()
        val besokPagi = java.time.LocalDateTime.of(2026, 12, 9, 10, 0).toEpochSecond(zone)
        assertEquals(1L, ExpiryReminder.daysLeft(besokPagi, now, zone))
        val nantiMalam = java.time.LocalDateTime.of(2026, 12, 8, 23, 0).toEpochSecond(zone)
        assertEquals(0L, ExpiryReminder.daysLeft(nantiMalam, now, zone))
    }

    @Test fun expireMilidetikDanDesimal() {
        assertEquals(1765000000L, ExpiryReminder.parseExpire("expire=1765000000000"))
        assertEquals(1765000000L, ExpiryReminder.parseExpire("expire=1765000000.0"))
    }

    @Test fun rataRataHanyaSejakHariPertamaTercatat() {
        val rows = listOf(DailyUsage("2026-12-07", 100, 0), DailyUsage("2026-12-08", 100, 0))
        val s = usageSeries(rows, LocalDate.of(2026, 12, 8), 30)
        assertEquals(2, io.nekohasekai.sagernet.amier.usage.activeDays(s))
        assertEquals(1, io.nekohasekai.sagernet.amier.usage.activeDays(usageSeries(emptyList(), LocalDate.of(2026, 12, 8), 7)))
    }

    @Test fun kunciLamaPerGrupDibuang() {
        val kept = ExpiryReminder.pruneKeys(setOf("7:100", "7:200", "9:50"), currentExpire = mapOf(7L to 200L))
        assertEquals(setOf("7:200"), kept)
    }

    @Test fun ingatkanSekaliDalamTigaHari() {
        val now = 1_765_000_000_000L
        val exp = 1_765_000_000L + 2 * 86400
        val due = ExpiryReminder.due(listOf(Triple(7L, "Admin", "expire=$exp")), now, notified = emptySet(), zone = java.time.ZoneOffset.UTC)
        assertEquals(1, due.size)
        assertEquals(2L, due[0].daysLeft)
        assertEquals(emptyList<Any>(), ExpiryReminder.due(listOf(Triple(7L, "Admin", "expire=$exp")), now, notified = setOf(due[0].key), zone = java.time.ZoneOffset.UTC))
        val far = 1_765_000_000L + 10 * 86400
        assertEquals(emptyList<Any>(), ExpiryReminder.due(listOf(Triple(7L, "Admin", "expire=$far")), now, emptySet(), java.time.ZoneOffset.UTC))
        val past = 1_765_000_000L - 86400
        assertEquals(emptyList<Any>(), ExpiryReminder.due(listOf(Triple(7L, "Admin", "expire=$past")), now, emptySet(), java.time.ZoneOffset.UTC))
    }
}
