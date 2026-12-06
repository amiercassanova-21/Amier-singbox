package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.tools.HostLookup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HostLookupTest {
    @Test fun normalisasiUrlLengkap() = assertEquals("sub.example.com", HostLookup.normalizeHost("https://user@Sub.Example.com:443/path?q=1"))
    @Test fun normalisasiIpv6() = assertEquals("2001:db8::1", HostLookup.normalizeHost("[2001:db8::1]:443"))
    @Test fun komentarDiabaikan() = assertNull(HostLookup.normalizeHost("# catatan"))
    @Test fun banyakHostTanpaDuplikat() = assertEquals(
        listOf("a.com", "b.com", "c.com"),
        HostLookup.parseHosts("a.com, b.com\nA.com;c.com"),
    )
    @Test fun maksimal20() = assertEquals(20, HostLookup.parseHosts((1..30).joinToString("\n") { "h$it.com" }).size)
    @Test fun urlCloudflare() = assertEquals(
        "https://cloudflare-dns.com/dns-query?name=a.com&type=1",
        HostLookup.dohUrl(HostLookup.Source.CLOUDFLARE, "a.com", 1),
    )
    @Test fun urlGoogle() = assertEquals(
        "https://dns.google/resolve?name=a.com&type=28",
        HostLookup.dohUrl(HostLookup.Source.GOOGLE, "a.com", 28),
    )
    @Test fun jawabanDohLewatiCname() = assertEquals(
        listOf("1.2.3.4"),
        HostLookup.parseDohAnswer("""{"Status":0,"Answer":[{"type":5,"data":"x.com."},{"type":1,"data":"1.2.3.4"}]}""", 1),
    )
    @Test fun statusNxdomain() = assertEquals(3, HostLookup.dohStatus("""{"Status":3}"""))
    @Test fun riwayatTerbaruDulu() = assertEquals(listOf("c", "a", "b"), HostLookup.pushHistory(listOf("a", "b"), listOf("c", "a")))
    @Test fun ipPalsuFakeDns() = assertEquals(true, HostLookup.isFakeIp("198.18.0.5"))
    @Test fun ipAsli() = assertEquals(false, HostLookup.isFakeIp("104.16.1.1"))
}
