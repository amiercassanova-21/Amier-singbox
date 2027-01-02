package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.proxy.AutoPick
import io.nekohasekai.sagernet.amier.proxy.PingHistory
import io.nekohasekai.sagernet.amier.proxy.PingLabel
import io.nekohasekai.sagernet.bg.proto.TrafficUpdater
import io.nekohasekai.sagernet.fmt.internal.ProxySetBean
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class AutoPickTest {
    private fun options(mode: String, max: Int = 10, byScore: Boolean = false) = AutoPick.options(
        mode = mode,
        members = listOf(7L to "a", 8L to "b", 9L to "a"),
        histories = mapOf(8L to "50,60"),
        current = "8",
        url = "http://tes",
        intervalMinutes = 3,
        switchPercent = 15,
        testCount = 10,
        balanceMax = max,
        balanceByScore = byScore,
        saver = 1,
    )

    @Test fun modeSesuaiJenisGrup() {
        assertEquals("lowest", AutoPick.mode(ProxySetBean.MANAGEMENT_URLTEST))
        assertEquals("balance", AutoPick.mode(ProxySetBean.MANAGEMENT_BALANCER))
        assertEquals("stable", AutoPick.mode(ProxySetBean.MANAGEMENT_SELECTOR))
    }

    // Inti menuntut outbounds, ids, dan histories sama panjang; tag kembar hanya sekali.
    @Test fun daftarSejajar() {
        val o = options("stable")
        assertEquals(listOf("a", "b"), o["outbounds"])
        assertEquals(listOf("7", "8"), o["ids"])
        assertEquals(listOf("", "50,60"), o["histories"])
    }

    @Test fun setelanPemilih() {
        val o = options("lowest")
        assertEquals("8", o["current"])
        assertEquals("3m", o["backup_interval"])
        assertEquals(15, o["switch_percent"])
        assertEquals(10, o["backup_count"])
        assertNull(o["strategy"])
    }

    @Test fun setelanLoadBalance() {
        assertEquals("equal", options("balance")["strategy"])
        assertEquals("score", options("balance", byScore = true)["strategy"])
        assertEquals(3, options("balance", max = 3)["max_members"])
        assertEquals(10, options("balance", max = 99)["max_members"])
        assertNull(options("balance")["current"])
    }

    @Test fun riwayatAwal() {
        assertEquals("50,60", AutoPick.startHistory("50,60", 70))
        assertEquals("70", AutoPick.startHistory(null, 70))
        assertEquals("", AutoPick.startHistory("", null))
    }

    // Trafik grup tampil di akun yang dipakai, tetapi total sesi tidak terhitung dua kali.
    @Test fun trafikGrupUntukAkunAktif() {
        val item = TrafficUpdater.TrafficLooperData(tag = "a", rx = 100, tx = 10, rxBase = 100, txBase = 10)
        item.creditFromSet(rx = 50, tx = 5)
        assertEquals(150L, item.rx)
        assertEquals(0L, item.rx - item.rxBase)
        assertEquals(0L, item.tx - item.txBase)
        assertTrue(item.hasTrafficDelta)
    }

    @Test fun akunAktif() {
        assertEquals(setOf(3L, 4L), AutoPick.activeIds("3,4"))
        assertEquals(emptySet<Long>(), AutoPick.activeIds(""))
    }

    @Test fun pingTerakhir() {
        assertEquals(60, PingHistory.last("50,60"))
        assertEquals(-1, PingHistory.last("-1"))
        assertNull(PingHistory.last(""))
    }

    // Semua gagal serentak = kemungkinan sinyal HP, bukan server.
    @Test fun gagalSerentakTidakDicatat() {
        assertFalse(PingHistory.worthRecording(listOf(-1, -1)))
        assertFalse(PingHistory.worthRecording(emptyList()))
        assertTrue(PingHistory.worthRecording(listOf(-1)))
        assertTrue(PingHistory.worthRecording(listOf(-1, 40)))
    }

    @Test fun label() {
        assertEquals(PingLabel.SHAKY, PingLabel.from("shaky"))
        assertEquals(PingLabel.UNKNOWN, PingLabel.from(null))
    }

    @Test fun jenisOutboundSamaDenganInti() =
        assertTrue(File("../libcore/plugin/autopick/autopick.go").readText().contains("Type = \"${AutoPick.TYPE}\""))
}
