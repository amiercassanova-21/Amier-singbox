package io.nekohasekai.sagernet.amier.rules

/** Fungsi murni untuk layar Aturan. Aturan disimpan di tabel aturan biasa, jadi juga tampil di Aturan khusus. */
object SiteRules {
    const val ADS = "geosite:category-ads-all"
    private const val PREFIX = "domain:"
    private val NAME = Regex("""(?=.{4,253}$)([a-z0-9_]([a-z0-9_-]{0,61}[a-z0-9_])?\.)+(?!\d+$)[a-z0-9-]{2,63}""")

    /** Nama situs dari tulisan pengguna (boleh berupa tautan); null bila bukan nama situs. */
    fun normalize(input: String): String? {
        val host = input.trim().lowercase().substringAfter("://").substringBefore('/').substringBefore('?').substringAfterLast('@')
            .substringBefore(':').removePrefix("*.").trim('.').removePrefix("www.")
        val ascii = runCatching { java.net.IDN.toASCII(host) }.getOrNull() ?: return null
        return ascii.takeIf { NAME.matches(it) }
    }

    /** Daftar buatan layar Aturan: tiap baris satu `domain:situs`. */
    fun isPlain(domains: String): Boolean = domains.isNotBlank() && domains.lines().all { it.startsWith(PREFIX) && normalize(it.removePrefix(PREFIX)) != null }

    fun parse(domains: String): List<String> = domains.lines().map { it.trim().removePrefix(PREFIX) }.filter { it.isNotEmpty() }

    fun join(sites: List<String>): String = sites.joinToString("\n") { PREFIX + it }

    /** Situs sudah tercakup bila ia atau domain di atasnya ada di daftar. */
    fun covers(sites: List<String>, site: String): Boolean = sites.any { site == it || site.endsWith(".$it") }
}
