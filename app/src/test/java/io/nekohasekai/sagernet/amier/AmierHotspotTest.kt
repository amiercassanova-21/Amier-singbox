package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.hotspot.AmierHotspot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AmierHotspotTest {
    @Test fun pilihAp0() = assertEquals(
        "192.168.43.1",
        AmierHotspot.pickAddress(listOf("rmnet_data0" to "10.21.3.4", "wlan0" to "192.168.1.5", "ap0" to "192.168.43.1", "tun0" to "172.19.0.1")),
    )
    @Test fun usbTethering() = assertEquals("192.168.42.129", AmierHotspot.pickAddress(listOf("rndis0" to "192.168.42.129", "rmnet0" to "10.1.1.1")))
    @Test fun tanpaHotspot() = assertNull(AmierHotspot.pickAddress(listOf("rmnet_data0" to "10.21.3.4", "tun0" to "172.19.0.1")))
    @Test fun alamatPrivat() = assertEquals(true, AmierHotspot.isPrivate("172.20.1.1"))
    @Test fun alamatPublik() = assertEquals(false, AmierHotspot.isPrivate("8.8.8.8"))
    @Test fun portSalahPakaiBawaan() = assertEquals(9050, AmierHotspot.parsePort("70000", 9050))
    @Test fun portBenar() = assertEquals(1080, AmierHotspot.parsePort(" 1080 ", 9050))
    @Test fun inboundDua() = assertEquals(
        listOf("amier-hotspot-socks" to 9050, "amier-hotspot-http" to 9091),
        AmierHotspot.inbounds(socksPort = 9050, httpPort = 9091, usedPorts = setOf(2080)),
    )
    @Test fun inboundBentrokDilewati() = assertEquals(
        listOf("amier-hotspot-http" to 9091),
        AmierHotspot.inbounds(socksPort = 2080, httpPort = 9091, usedPorts = setOf(2080)),
    )
    @Test fun portSamaSatuSaja() = assertEquals(
        listOf("amier-hotspot-socks" to 9050),
        AmierHotspot.inbounds(socksPort = 9050, httpPort = 9050, usedPorts = setOf(2080)),
    )
    // Review: port 9090 dipakai Clash API → dilewati supaya VPN tetap bisa tersambung
    @Test fun bentrokClashApi() = assertEquals(
        listOf("amier-hotspot-socks" to 9050),
        AmierHotspot.inbounds(socksPort = 9050, httpPort = 9090, usedPorts = setOf(2080, 9090)),
    )
    @Test fun portBawaanHttpBukan9090() = assertEquals(9091, AmierHotspot.DEFAULT_HTTP_PORT)
    @Test fun portRendahDitolak() = assertEquals(false, AmierHotspot.isPortAllowed(80))
    @Test fun portTinggiBoleh() = assertEquals(true, AmierHotspot.isPortAllowed(9050))
    @Test fun aturanPengamanDua() = assertEquals(2, AmierHotspot.guardRules(listOf("amier-hotspot-socks")).size)
    @Test fun panduan() = assertEquals(
        listOf("SOCKS5: 192.168.43.1:9050", "HTTP: 192.168.43.1:9090", "socks://192.168.43.1:9050"),
        AmierHotspot.guide("192.168.43.1", 9050, 9090),
    )
}
