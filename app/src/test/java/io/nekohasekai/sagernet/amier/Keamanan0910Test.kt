package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.hotspot.AmierHotspot
import io.nekohasekai.sagernet.amier.hotspot.AmierHotspot.LocalAddress
import io.nekohasekai.sagernet.amier.tools.dashboardUrl
import moe.matsuri.nb4a.utils.Util
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Keamanan0910Test {
    private val main = File("src/main/java/io/nekohasekai/sagernet")
    private val manifest = File("src/main/AndroidManifest.xml").readText()

    // ---------- hotspot: hanya perangkat di jaringan hotspot HP ini ----------
    private val alamat = listOf(
        LocalAddress("wlan0", "192.168.1.5", 24),
        LocalAddress("ap0", "192.168.43.1", 24),
        LocalAddress("rmnet_data0", "10.21.3.4", 30),
        LocalAddress("tun0", "172.19.0.1", 30),
    )
    private val hulu = setOf("wlan0", "rmnet_data0", "tun0")

    @Test fun klienHotspotDiizinkan() = assertTrue(AmierHotspot.isHotspotClient("192.168.43.20", alamat, hulu))
    @Test fun wifiBersamaDitolak() = assertFalse(AmierHotspot.isHotspotClient("192.168.1.77", alamat, hulu))
    @Test fun operatorDitolak() = assertFalse(AmierHotspot.isHotspotClient("10.21.3.5", alamat, hulu))
    @Test fun aplikasiHpIniDitolak() = assertFalse(AmierHotspot.isHotspotClient("127.0.0.1", alamat, hulu))
    @Test fun alamatHpSendiriDitolak() = assertFalse(AmierHotspot.isHotspotClient("192.168.43.1", alamat, hulu))
    @Test fun alamatRusakDitolak() = assertFalse(AmierHotspot.isHotspotClient("bukan-ip", alamat, hulu))
    @Test fun hotspotDiWlan0() = assertTrue(
        AmierHotspot.isHotspotClient("192.168.43.9", listOf(LocalAddress("wlan0", "192.168.43.1", 24)), setOf("rmnet0")),
    )
    // Jaringan tumpang tindih: awalan lebih panjang (lebih spesifik) yang menentukan.
    @Test fun jaringanTumpangTindih() = assertFalse(
        AmierHotspot.isHotspotClient(
            "10.0.5.9",
            listOf(LocalAddress("ap0", "10.0.0.1", 16), LocalAddress("wlan0", "10.0.5.2", 24)),
            setOf("wlan0"),
        ),
    )
    // Panjang awalan sama di dua antarmuka: tidak bisa dipastikan → tolak.
    @Test fun jaringanKembarDitolak() = assertFalse(
        AmierHotspot.isHotspotClient(
            "192.168.1.9",
            listOf(LocalAddress("ap0", "192.168.1.1", 24), LocalAddress("wlan0", "192.168.1.2", 24)),
            setOf("wlan0"),
        ),
    )

    // ---------- dasbor ----------
    @Test fun dasborLokalMembawaKunci() = assertEquals(
        "http://127.0.0.1:9090/ui/#/setup?hostname=127.0.0.1&port=9090&secret=abc&http=1",
        dashboardUrl("http://127.0.0.1:9090/ui", "abc"),
    )
    @Test fun dasborLokalGarisMiring() = assertEquals(
        "http://localhost:9090/ui/#/setup?hostname=localhost&port=9090&secret=abc&http=1",
        dashboardUrl("http://localhost:9090/ui/", "abc"),
    )
    @Test fun dasborLuarTidakMendapatKunci() = listOf(
        "https://metacubex.github.io/metacubexd",
        "http://127.0.0.1:9090.jahat.com/ui",
        "http://127.0.0.1:9090@jahat.com/ui",
        "http://127.0.0.1:9090/ui/#/proxies",
    ).forEach { assertEquals(it, dashboardUrl(it, "abc")) }

    // ---------- WebDAV ----------
    @Test fun webDavHttpPublikDitolak() {
        assertTrue(WebDavFolder.leaksPassword("http://dav.contoh.com/dav"))
        assertTrue(WebDavFolder.leaksPassword("HTTP://8.8.8.8:5005"))
        assertTrue(WebDavFolder.leaksPassword("http://192.168.1.2.jahat.com/"))
        assertTrue(WebDavFolder.leaksPassword("http://192.168.1.2@jahat.com/"))
        assertTrue(WebDavFolder.leaksPassword("http://[2001:db8::1]/dav"))
    }
    @Test fun webDavAmanDiterima() {
        assertFalse(WebDavFolder.leaksPassword("https://dav.contoh.com/dav"))
        listOf("http://192.168.1.2:5005/dav", "http://10.0.0.3", "http://localhost:80", "http://127.0.0.1/", "http://nas.local/dav", "http://nas/dav", "http://nas.lan:5005", "http://100.101.1.2/dav", "http://[fd00::5]:80/dav", "http://[::1]/")
            .forEach { assertFalse(it, WebDavFolder.leaksPassword(it)) }
    }

    // ---------- link terkompresi ----------
    @Test fun dekompresiBiasa() {
        val data = "amier".repeat(1000).toByteArray()
        assertArrayEquals(data, Util.zlibDecompress(Util.zlibCompress(data, 9)))
    }
    @Test fun bomKompresiDitolak() {
        val bomb = Util.zlibCompress(ByteArray(Util.MAX_DECOMPRESSED + 1), 9)
        assertThrows(IllegalStateException::class.java) { Util.zlibDecompress(bomb) }
    }

    // ---------- manifest & kode ----------
    @Test fun skemaLinkTerdaftar() {
        listOf("socks4a", "socks5", "vless", "hysteria2", "hy2", "tuic", "anytls", "juicity", "snell").forEach {
            assertTrue(it, manifest.contains("android:scheme=\"$it\""))
        }
        assertFalse(manifest.contains("\"socksa\"") || manifest.contains("\"sock5\""))
    }

    // Penjaga hotspot harus bekerja sebelum aturan rute & DNS, jadi dipasang di inbound, bukan pencatat koneksi.
    @Test fun hotspotDijagaSebelumRute() {
        assertTrue(File("../libcore/hotspot_inbound.go").readText().contains("\"${AmierHotspot.INBOUND_TYPE}\""))
        assertTrue(File(main, "fmt/ConfigBuilder.kt").readText().contains("type = AmierHotspot.INBOUND_TYPE"))
    }

    private fun komponen(nama: String): String =
        Regex("<(activity|service)\\b[^>]*android:name=\"$nama\"[^>]*>").find(manifest)!!.value

    @Test fun sakelarVpnTidakUntukAplikasiLain() {
        assertTrue(komponen("\\.QuickToggleShortcut").contains("android:exported=\"@bool/amier_legacy_shortcuts\""))
        assertTrue(File("src/main/res/values-v26/bools.xml").readText().contains(">false<"))
        assertTrue(komponen("\\.CreateToggleShortcut").contains("android:exported=\"true\""))
    }

    @Test fun modeProxyDanRootTidakButuhIzinVpn() {
        listOf("ProxyService", "RootService").forEach {
            assertTrue(it, komponen("io.nekohasekai.sagernet.bg.$it").contains("\"specialUse\""))
        }
        assertTrue(komponen("io.nekohasekai.sagernet.bg.VpnService").contains("\"systemExempted\""))
        assertTrue(manifest.contains("android.permission.FOREGROUND_SERVICE_SPECIAL_USE"))
    }

    @Test fun cadanganAwanHanyaTerenkripsi() {
        assertTrue(File("src/main/res/xml/backup_rules.xml").readText().contains("disableIfNoEncryptionCapabilities=\"true\""))
        val v28 = File("src/main/res/xml-v28/backup_descriptor.xml").readText()
        assertEquals(Regex("<include").findAll(v28).count(), Regex("android:requireFlags|requireFlags=").findAll(v28).count())
        assertFalse(File("src/main/res/xml/backup_descriptor.xml").readText().contains(".db"))
    }

    @Test fun logTidakMemuatRahasia() {
        val formats = File(main, "ktx/Formats.kt").readText()
        assertFalse(formats.contains("link: \$this") || formats.contains("Logs.w(it)"))
        listOf("group/RawUpdater.kt", "group/GroupUpdater.kt").forEach { assertFalse(it, File(main, it).readText().contains("Logs.w(e)")) }
        val proxy = File(main, "bg/proto/ProxyInstance.kt").readLines()
        proxy.filter { it.contains("Logs.d(") }.forEach { assertTrue(it, it.contains("BuildConfig.DEBUG")) }
        assertFalse(File("../libcore/plugin/awg/endpoint.go").readText().contains("AWG IPC config"))
    }

    @Test fun batalMenghentikanSambungan() =
        assertTrue(File(main, "bg/BaseService.kt").readText().contains("data.connectingJob = runOnMainDispatcher"))

    @Test fun dataServerTidakDihapusSaatMigrasiGagal() {
        val db = File(main, "database/SagerDatabase.kt").readText()
        assertNull(Regex("fallbackToDestructiveMigration\\(").find(db))
    }
}
