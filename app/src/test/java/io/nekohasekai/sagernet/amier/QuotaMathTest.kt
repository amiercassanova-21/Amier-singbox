package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.usage.QuotaLevel
import io.nekohasekai.sagernet.amier.usage.QuotaOver
import io.nekohasekai.sagernet.amier.usage.ResetBase
import io.nekohasekai.sagernet.amier.usage.effectivePeriod
import io.nekohasekai.sagernet.amier.usage.effectivePeriodStart
import io.nekohasekai.sagernet.amier.usage.effectiveToday
import io.nekohasekai.sagernet.amier.usage.gbInputText
import io.nekohasekai.sagernet.amier.usage.isCalendarMonth
import io.nekohasekai.sagernet.amier.usage.nextReset
import io.nekohasekai.sagernet.amier.usage.periodStart
import io.nekohasekai.sagernet.amier.usage.quotaLevel
import io.nekohasekai.sagernet.amier.usage.quotaAllowKey
import io.nekohasekai.sagernet.amier.usage.quotaOver
import io.nekohasekai.sagernet.amier.usage.quotaPercent
import io.nekohasekai.sagernet.amier.usage.thresholdToNotify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class QuotaMathTest {
    private fun d(s: String) = LocalDate.parse(s)

    @Test fun periodeSebelumTanggalReset() = assertEquals(d("2026-11-15"), periodStart(d("2026-12-06"), 15))
    @Test fun periodePadaTanggalReset() = assertEquals(d("2026-12-06"), periodStart(d("2026-12-06"), 6))
    @Test fun tanggal1() = assertEquals(d("2026-12-01"), periodStart(d("2026-12-06"), 1))
    @Test fun tanggal31DiFebruari() = assertEquals(d("2027-02-28"), periodStart(d("2027-02-28"), 31))
    @Test fun tanggal31AwalMaret() = assertEquals(d("2027-02-28"), periodStart(d("2027-03-01"), 31))
    @Test fun tanggal30DiNovember() = assertEquals(d("2026-11-30"), periodStart(d("2026-12-15"), 30))
    @Test fun resetBerikutnya() = assertEquals(d("2026-12-15"), nextReset(d("2026-12-06"), 15))
    @Test fun resetBerikutnyaFebruari() = assertEquals(d("2027-02-28"), nextReset(d("2027-01-31"), 31))

    @Test fun tanpaBatas() = assertEquals(QuotaLevel.NONE, quotaLevel(5_000L, 0L))
    @Test fun normal() = assertEquals(QuotaLevel.NORMAL, quotaLevel(79L, 100L))
    @Test fun peringatan() = assertEquals(QuotaLevel.WARN, quotaLevel(80L, 100L))
    @Test fun penuh() = assertEquals(QuotaLevel.FULL, quotaLevel(100L, 100L))
    @Test fun persen() = assertEquals(81, quotaPercent(81L, 100L))

    @Test fun notif80() = assertEquals(80, thresholdToNotify(85, notified = 0))
    @Test fun notif80SudahTidakUlang() = assertNull(thresholdToNotify(90, notified = 80))
    @Test fun notif100SetelahPeringatan() = assertEquals(100, thresholdToNotify(100, notified = 80))
    @Test fun notif100Langsung() = assertEquals(100, thresholdToNotify(120, notified = 0))
    @Test fun belumPerlu() = assertNull(thresholdToNotify(50, notified = 0))

    private val base = ResetBase("2026-12-06", 700L)

    @Test fun hariIniDikurangiDasar() = assertEquals(300L, effectiveToday("2026-12-06", 1_000L, base))
    @Test fun hariBaruTidakDikurangi() = assertEquals(1_000L, effectiveToday("2026-12-07", 1_000L, base))
    @Test fun awalEfektifSetelahReset() = assertEquals("2026-12-06", effectivePeriodStart("2026-11-15", base))
    @Test fun resetLamaDiabaikan() = assertEquals("2026-12-15", effectivePeriodStart("2026-12-15", base))
    @Test fun periodeDikurangiDasar() = assertEquals(2_300L, effectivePeriod(3_000L, "2026-12-06", base))
    @Test fun periodeTanpaReset() = assertEquals(3_000L, effectivePeriod(3_000L, "2026-11-15", null))

    // Review: label kembali "Bulan ini" setelah reset manual lama terlewati
    @Test fun labelBulanIniSetelahResetLama() = assertEquals(true, isCalendarMonth(1, "2026-12-01", "2026-12-01"))
    @Test fun labelPeriodeSaatResetBulanIni() = assertEquals(false, isCalendarMonth(1, "2026-12-01", "2026-12-06"))
    @Test fun labelPeriodeTanggalLain() = assertEquals(false, isCalendarMonth(15, "2026-11-15", "2026-11-15"))

    // Review: isian GB tidak tampil "2."
    @Test fun gbBulat() = assertEquals("2", gbInputText(2L * 1024 * 1024 * 1024 - 1))
    @Test fun gbDesimal() = assertEquals("0.5", gbInputText(512L * 1024 * 1024))
    @Test fun gbKosong() = assertEquals("", gbInputText(0L))

    @Test fun izinTetapSambungHanyaUntukPeriodeBatasDanResetItu() {
        val k = quotaAllowKey("2027-01-02", 10, null)
        assertEquals(k, quotaAllowKey("2027-01-02", 10, null))
        assertEquals(4, setOf(k, quotaAllowKey("2027-01-03", 10, null), quotaAllowKey("2027-01-02", 20, null), quotaAllowKey("2027-01-02", 10, ResetBase("2027-01-02", 5))).size)
    }

    @Test fun batasHabisSebelumMenyambung() {
        assertNull(quotaOver(today = 10, dailyLimit = 0, period = 10, monthlyLimit = 0))
        assertNull(quotaOver(today = 9, dailyLimit = 10, period = 9, monthlyLimit = 100))
        assertEquals(QuotaOver(false, 10, 10), quotaOver(today = 10, dailyLimit = 10, period = 200, monthlyLimit = 100))
        assertEquals(QuotaOver(true, 200, 100), quotaOver(today = 1, dailyLimit = 10, period = 200, monthlyLimit = 100))
    }
}
