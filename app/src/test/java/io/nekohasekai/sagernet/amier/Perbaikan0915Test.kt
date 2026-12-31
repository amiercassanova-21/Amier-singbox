package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.proxy.dockPing
import io.nekohasekai.sagernet.amier.proxy.pingBarTop
import io.nekohasekai.sagernet.amier.proxy.pingSortKey
import io.nekohasekai.sagernet.amier.usage.DailyUsage
import io.nekohasekai.sagernet.amier.usage.barAt
import io.nekohasekai.sagernet.amier.usage.mergeUsage
import io.nekohasekai.sagernet.amier.usage.usageSeries
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class Perbaikan0915Test {
    @Test fun batangPingPenuhMenurutPingTertinggi() {
        assertEquals(150, pingBarTop(listOf(68, 90, 105)))
        assertEquals(700, pingBarTop(listOf(68, 700, -1)))
        assertEquals(150, pingBarTop(emptyList()))
    }

    @Test fun urutMenurutPingYangTampil() {
        val shown = listOf(null, 300, -1, 90)
        assertEquals(listOf(90, 300), shown.sortedBy(::pingSortKey).take(2))
        assertEquals(pingSortKey(null), pingSortKey(-1))
    }

    @Test fun pingDockMengikutiPingOtomatisTerbaru() {
        // Tes manual berlaku sampai mode otomatis menguji lagi.
        assertEquals(120, dockPing(tested = 120, historyAtTest = "80,90", history = "80,90"))
        assertEquals(95, dockPing(tested = 120, historyAtTest = "80,90", history = "80,90,95"))
        assertEquals(90, dockPing(tested = null, historyAtTest = null, history = "80,90"))
        assertEquals(120, dockPing(tested = 120, historyAtTest = null, history = null)) // Manual / Load Balance
        assertNull(dockPing(tested = null, historyAtTest = null, history = "80,-1"))
        assertNull(dockPing(tested = null, historyAtTest = null, history = null))
    }

    @Test fun deretPemakaianMembawaUnduhDanUnggah() {
        val s = usageSeries(listOf(DailyUsage("2026-12-08", 100, 50)), LocalDate.of(2026, 12, 8), 2)
        assertEquals(100L to 50L, s[1].rx to s[1].tx)
        assertEquals(150L, s[1].total)
        assertEquals(0L, s[0].total)
    }

    @Test fun sentuhanMenunjukBatang() {
        assertEquals(0, barAt(x = -5f, width = 700f, count = 7))
        assertEquals(0, barAt(x = 99f, width = 700f, count = 7))
        assertEquals(3, barAt(x = 350f, width = 700f, count = 7))
        assertEquals(6, barAt(x = 900f, width = 700f, count = 7))
    }

    @Test fun cadanganPemakaianTidakMengurangiCatatanHp() {
        val merged = mergeUsage(
            current = listOf(DailyUsage("2026-12-08", 500, 0), DailyUsage("2026-12-09", 1, 1)),
            backup = listOf(DailyUsage("2026-12-07", 10, 5), DailyUsage("2026-12-08", 100, 50), DailyUsage("2026-12-09", 9, 9)),
        )
        assertEquals(listOf(DailyUsage("2026-12-07", 10, 5), DailyUsage("2026-12-09", 9, 9)), merged)
        assertTrue(mergeUsage(emptyList(), emptyList()).isEmpty())
    }
}
