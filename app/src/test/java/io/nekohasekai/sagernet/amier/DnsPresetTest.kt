package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.settings.DnsPreset
import io.nekohasekai.sagernet.amier.settings.dnsPresetOf
import org.junit.Assert.assertEquals
import org.junit.Test

class DnsPresetTest {
    @Test fun google() = assertEquals(DnsPreset.GOOGLE, dnsPresetOf("https://dns.google/dns-query"))
    @Test fun cloudflareSpasiGarisMiring() = assertEquals(DnsPreset.CLOUDFLARE, dnsPresetOf(" https://cloudflare-dns.com/dns-query/ "))
    @Test fun adguard() = assertEquals(DnsPreset.ADGUARD, dnsPresetOf("https://dns.adguard-dns.com/dns-query"))
    @Test fun quad9() = assertEquals(DnsPreset.QUAD9, dnsPresetOf("https://dns.quad9.net/dns-query"))
    @Test fun lainnyaKustom() = assertEquals(DnsPreset.CUSTOM, dnsPresetOf("tls://1.1.1.1"))
    @Test fun alamatPreset() = assertEquals("https://dns.quad9.net/dns-query", DnsPreset.QUAD9.address)
}
