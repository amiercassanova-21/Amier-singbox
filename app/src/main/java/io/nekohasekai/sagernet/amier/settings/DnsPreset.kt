package io.nekohasekai.sagernet.amier.settings

/** Kelompok tampilan pilihan DNS. */
enum class DnsCategory { PLAIN, MALWARE, ADS, FAMILY, CUSTOM }

/**
 * Pilihan DNS jarak jauh (DoH) untuk setelan `remoteDns`; CUSTOM = isian bebas.
 * Alamat diambil dari dokumentasi resmi tiap penyedia (Des 2026).
 */
enum class DnsPreset(val address: String, val brand: String, val category: DnsCategory) {
    CLOUDFLARE("https://cloudflare-dns.com/dns-query", "Cloudflare", DnsCategory.PLAIN),
    GOOGLE("https://dns.google/dns-query", "Google", DnsCategory.PLAIN),
    OPENDNS("https://doh.opendns.com/dns-query", "OpenDNS", DnsCategory.PLAIN),
    NEXTDNS("https://dns.nextdns.io", "NextDNS", DnsCategory.PLAIN),
    CONTROLD("https://freedns.controld.com/p0", "Control D", DnsCategory.PLAIN),
    ALIDNS("https://dns.alidns.com/dns-query", "AliDNS", DnsCategory.PLAIN),
    QUAD9("https://dns.quad9.net/dns-query", "Quad9", DnsCategory.MALWARE),
    CLOUDFLARE_SECURITY("https://security.cloudflare-dns.com/dns-query", "Cloudflare Security", DnsCategory.MALWARE),
    CONTROLD_MALWARE("https://freedns.controld.com/p1", "Control D Malware", DnsCategory.MALWARE),
    ADGUARD("https://dns.adguard-dns.com/dns-query", "AdGuard", DnsCategory.ADS),
    CONTROLD_ADS("https://freedns.controld.com/p2", "Control D Ads", DnsCategory.ADS),
    ADGUARD_FAMILY("https://family.adguard-dns.com/dns-query", "AdGuard Family", DnsCategory.FAMILY),
    CLOUDFLARE_FAMILY("https://family.cloudflare-dns.com/dns-query", "Cloudflare Family", DnsCategory.FAMILY),
    CLEANBROWSING_FAMILY("https://doh.cleanbrowsing.org/doh/family-filter/", "CleanBrowsing Family", DnsCategory.FAMILY),
    OPENDNS_FAMILY("https://doh.familyshield.opendns.com/dns-query", "OpenDNS FamilyShield", DnsCategory.FAMILY),
    CUSTOM("", "", DnsCategory.CUSTOM),
}

/** Preset yang cocok dengan alamat (spasi & garis miring akhir diabaikan), selain itu CUSTOM. */
fun dnsPresetOf(address: String): DnsPreset {
    val a = address.trim().trimEnd('/')
    return DnsPreset.entries.firstOrNull { it != DnsPreset.CUSTOM && it.address.trimEnd('/') == a } ?: DnsPreset.CUSTOM
}

/** Label kartu DNS di Beranda: nama penyedia untuk preset, selain itu nama host. */
fun dnsHomeLabel(address: String): String {
    val p = dnsPresetOf(address)
    if (p != DnsPreset.CUSTOM) return p.brand
    return address.trim().substringAfter("://").substringBefore("/").ifBlank { address.trim() }
}
