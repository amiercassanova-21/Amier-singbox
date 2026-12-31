package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.proxy.recentPings
import io.nekohasekai.sagernet.amier.proxy.shownPing
import io.nekohasekai.sagernet.amier.ui.home.IpInfo
import io.nekohasekai.sagernet.amier.ui.shell.protocolBadge
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DockInfoTest {
    @Test fun satuProtokolDisingkat() {
        assertEquals("VLESS", protocolBadge(listOf("VLESS")))
        assertEquals("HY2", protocolBadge(listOf("Hysteria2", "Hysteria2")))
        assertEquals("TROJ", protocolBadge(listOf("Trojan")))
        assertEquals("AWG", protocolBadge(listOf("AmneziaWG 3.1")))
        assertEquals("SS", protocolBadge(listOf("Shadowsocks")))
        assertEquals("SNELL", protocolBadge(listOf("Snell")))
    }

    @Test fun beberapaProtokol() = assertEquals("MIX", protocolBadge(listOf("VLESS", "Hysteria2")))

    @Test fun belumAdaAkunAktif() = assertEquals("AUTO", protocolBadge(emptyList()))

    @Test fun infoIpLengkap() {
        val i = IpInfo.parse("SG\n143.198.90.246\nSingapore\nCentral\nDigitalOcean, LLC\nAS14061\nAsia/Singapore")!!
        assertEquals("\uD83C\uDDF8\uD83C\uDDEC 143.198.90.246", i.label)
        assertEquals("Singapore, Central", i.place)
        assertEquals("DigitalOcean, LLC · AS14061", i.network)
        assertEquals("Singapura", i.country(Locale("in")))
    }

    @Test fun infoIpSeadanya() {
        val i = IpInfo.parse("\n1.2.3.4\n\n\n\n\n")!!
        assertEquals("1.2.3.4", i.label)
        assertEquals("", i.place + i.network + i.country(Locale.ENGLISH))
        assertNull(i.localTime())
        assertNull(IpInfo.parse(""))
    }

    @Test fun kotaSamaDenganWilayahTidakDiulang() =
        assertEquals("Singapore", IpInfo.parse("SG\n1.1.1.1\nSingapore\nSingapore\n\n\n")!!.place)

    @Test fun riwayatPingTerbaru() {
        assertEquals(listOf(3, -1, 5), recentPings("1,2,3,-1,5", 3))
        assertEquals(emptyList<Int>(), recentPings("", 12))
    }

    @Test fun angkaKartuDariHasilTerbaru() {
        // Ping otomatis mengisi riwayat: hasil lama di akun tidak dipakai.
        assertEquals(250, shownPing(1, 900, "900,250", null))
        assertEquals(-1, shownPing(1, 900, "900,-1", null))
        // Tes manual tanpa riwayat baru (TCP, atau semua gagal): hasil tes itu yang tampil.
        assertEquals(40, shownPing(1, 40, "900,250", "900,250"))
        assertEquals(-1, shownPing(3, 0, "900,250", "900,250"))
        // Riwayat bertambah sesudah tes manual.
        assertEquals(300, shownPing(3, 0, "900,250,300", "900,250"))
        // Belum punya riwayat.
        assertEquals(-1, shownPing(2, 0, "", null))
        assertNull(shownPing(0, 0, "", null))
    }
}
