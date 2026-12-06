package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.settings.DnsPreset
import io.nekohasekai.sagernet.amier.settings.dnsPresetOf
import io.nekohasekai.sagernet.amier.settings.dnsShortLabel
import io.nekohasekai.sagernet.amier.settings.normalizeDnsList
import org.junit.Assert.assertEquals
import org.junit.Test

class DnsListTest {
    @Test fun barisKosongDanSpasiDibuang() =
        assertEquals("https://a.com/dns-query\ntls://1.1.1.1", normalizeDnsList("  https://a.com/dns-query \n\n tls://1.1.1.1\n"))

    @Test fun satuBarisTetap() = assertEquals("8.8.8.8", normalizeDnsList("8.8.8.8"))

    @Test fun labelDoH() = assertEquals("a.com", dnsShortLabel("https://a.com/dns-query"))

    @Test fun labelIpPolosBarisPertama() = assertEquals("8.8.8.8 +1", dnsShortLabel("8.8.8.8\n1.1.1.1"))

    @Test fun labelDoHBanyakDitandai() = assertEquals("a.com +2", dnsShortLabel("https://a.com/dns-query\ntls://1.1.1.1\n9.9.9.9"))

    @Test fun banyakServerTetapKustom() = assertEquals(DnsPreset.CUSTOM, dnsPresetOf("https://dns.google/dns-query\n1.1.1.1"))
}
