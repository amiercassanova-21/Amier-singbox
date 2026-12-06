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

/** Isian DNS kustom: satu server per baris; spasi & baris kosong dibuang. */
fun normalizeDnsList(text: String): String =
    text.lines().map { it.trim() }.filter { it.isNotEmpty() }.joinToString("\n")

/** Label singkat untuk Beranda: host server pertama, ditambah "+N" bila ada server lain. */
fun dnsShortLabel(text: String): String {
    val list = normalizeDnsList(text).lines().filter { it.isNotEmpty() }
    val first = list.firstOrNull() ?: return ""
    val host = (if ("://" in first) first.substringAfter("://") else first).substringBefore("/").ifBlank { first }
    return if (list.size > 1) "$host +${list.size - 1}" else host
}
