package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.settings.DnsCategory
import io.nekohasekai.sagernet.amier.settings.DnsPreset
import io.nekohasekai.sagernet.amier.settings.dnsHomeLabel
import io.nekohasekai.sagernet.amier.settings.dnsPresetOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DnsPresetListTest {
    @Test fun limabelasPresetPlusKustom() = assertEquals(16, DnsPreset.entries.size)

    @Test fun alamatUnik() {
        val a = DnsPreset.entries.filter { it != DnsPreset.CUSTOM }.map { it.address }
        assertEquals(a.size, a.toSet().size)
    }

    @Test fun semuaDoHHttps() = assertTrue(
        DnsPreset.entries.filter { it != DnsPreset.CUSTOM }.all { it.address.startsWith("https://") },
    )

    @Test fun controldIklan() = assertEquals(DnsPreset.CONTROLD_ADS, dnsPresetOf("https://freedns.controld.com/p2"))

    @Test fun cleanBrowsingTanpaGarisMiringAkhir() =
        assertEquals(DnsPreset.CLEANBROWSING_FAMILY, dnsPresetOf("https://doh.cleanbrowsing.org/doh/family-filter"))

    @Test fun kategori() {
        assertEquals(DnsCategory.MALWARE, DnsPreset.QUAD9.category)
        assertEquals(DnsCategory.ADS, DnsPreset.ADGUARD.category)
        assertEquals(DnsCategory.FAMILY, DnsPreset.OPENDNS_FAMILY.category)
    }

    @Test fun labelBerandaPreset() = assertEquals("Control D Ads", dnsHomeLabel("https://freedns.controld.com/p2"))

    @Test fun labelBerandaKustom() = assertEquals("dns.example.com", dnsHomeLabel("https://dns.example.com/dns-query"))
}
