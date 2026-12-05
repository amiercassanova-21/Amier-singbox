package io.nekohasekai.sagernet.amier.settings

/** Pilihan DNS jarak jauh (DoH) untuk setelan `remoteDns`; CUSTOM = isian bebas. */
enum class DnsPreset(val address: String) {
    GOOGLE("https://dns.google/dns-query"),
    CLOUDFLARE("https://cloudflare-dns.com/dns-query"),
    ADGUARD("https://dns.adguard-dns.com/dns-query"),
    QUAD9("https://dns.quad9.net/dns-query"),
    CUSTOM(""),
}

/** Preset yang cocok dengan alamat (spasi & garis miring akhir diabaikan), selain itu CUSTOM. */
fun dnsPresetOf(address: String): DnsPreset {
    val a = address.trim().trimEnd('/')
    return DnsPreset.entries.firstOrNull { it != DnsPreset.CUSTOM && it.address == a } ?: DnsPreset.CUSTOM
}
