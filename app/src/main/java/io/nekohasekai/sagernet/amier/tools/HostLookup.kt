package io.nekohasekai.sagernet.amier.tools

import com.google.gson.JsonParser
import java.net.HttpURLConnection
import java.net.IDN
import java.net.Inet6Address
import java.net.InetAddress
import java.net.URL
import java.net.URLEncoder
import java.net.UnknownHostException

/**
 * Alat "Host to IP" (meniru Amier VPN): cari IP lewat DNS operator (jaringan fisik HP, bukan
 * VPN) atau lewat Cloudflare / Google DNS-over-HTTPS.
 */
object HostLookup {
    const val MAX_HOSTS = 20
    const val HISTORY_SIZE = 10
    private const val TIMEOUT_MS = 6000
    const val TYPE_A = 1
    const val TYPE_AAAA = 28
    private const val DOH_NXDOMAIN = 3

    enum class Source { SYSTEM, CLOUDFLARE, GOOGLE }

    enum class Failure { NOT_FOUND, NETWORK }

    data class Result(val host: String, val ips: List<String>, val millis: Long, val failure: Failure?)

    /** Memblokir; panggil di luar thread utama. */
    fun lookup(host: String, source: Source): Result {
        val start = System.nanoTime()
        fun elapsed() = (System.nanoTime() - start) / 1_000_000
        if (isIpLiteral(host)) return Result(host, listOf(host), 0, null)
        return try {
            val ascii = try {
                IDN.toASCII(host)
            } catch (_: IllegalArgumentException) {
                return Result(host, emptyList(), elapsed(), Failure.NOT_FOUND)
            }
            val ips = when (source) {
                Source.SYSTEM -> resolveSystem(ascii)
                else -> resolveDoh(ascii, source)
            }
            Result(host, ips, elapsed(), if (ips.isEmpty()) Failure.NOT_FOUND else null)
        } catch (_: UnknownHostException) {
            Result(host, emptyList(), elapsed(), Failure.NOT_FOUND)
        } catch (_: Exception) {
            Result(host, emptyList(), elapsed(), Failure.NETWORK)
        }
    }

    /**
     * DNS bawaan HP. Saat VPN tersambung, aplikasi ini ikut lewat VPN sehingga jawabannya dari
     * sing-box (bisa IP FakeDNS); layar memberi catatan dan menyarankan Cloudflare/Google.
     */
    private fun resolveSystem(host: String): List<String> =
        InetAddress.getAllByName(host).sortedBy { it is Inet6Address }.mapNotNull { it.hostAddress }.distinct()

    private fun resolveDoh(host: String, source: Source): List<String> {
        var nxdomain = false
        val ips = listOf(TYPE_A, TYPE_AAAA).flatMap { type ->
            val conn = URL(dohUrl(source, host, type)).openConnection() as HttpURLConnection
            val body = try {
                conn.connectTimeout = TIMEOUT_MS
                conn.readTimeout = TIMEOUT_MS
                conn.setRequestProperty("accept", "application/dns-json")
                conn.inputStream.bufferedReader().use { it.readText() }
            } finally {
                conn.disconnect()
            }
            if (dohStatus(body) == DOH_NXDOMAIN) nxdomain = true
            parseDohAnswer(body, type)
        }
        if (ips.isEmpty() && nxdomain) throw UnknownHostException(host)
        return ips.distinct()
    }

    /** IPv4 (tiap oktet 0–255) atau IPv6 (heksa, ':' dan '.'). */
    fun isIpLiteral(s: String): Boolean {
        val v4 = s.split('.')
        if (v4.size == 4 && v4.all { p -> p.isNotEmpty() && p.length <= 3 && p.all { it.isDigit() } && p.toInt() <= 255 }) return true
        if (!s.contains(':') || s.count { it == ':' } < 2) return false
        if (!s.all { it in '0'..'9' || it.lowercaseChar() in 'a'..'f' || it == ':' || it == '.' }) return false
        val groups = s.split(':')
        if (groups.any { it.length > 4 && !it.contains('.') }) return false
        // Tanpa "::" alamat IPv6 harus lengkap 8 kelompok (7 bila diakhiri IPv4).
        return s.contains("::") || groups.size == 8 || (groups.size == 7 && groups.last().contains('.'))
    }

    // ---------- fungsi murni (diuji) ----------

    /** Host dari teks bebas: per baris (koma/spasi/titik koma juga memisah), tanpa duplikat, maks. [MAX_HOSTS]. */
    fun parseHosts(text: String): List<String> =
        text.split('\n', ',', ' ', '\t', ';').mapNotNull { normalizeHost(it) }.distinct().take(MAX_HOSTS)

    /** "https://user@Sub.Example.com:443/path?q" → "sub.example.com"; null bila tidak terpakai. */
    fun normalizeHost(raw: String): String? {
        var s = raw.trim()
        if (s.isEmpty() || s.startsWith("#")) return null
        s = s.substringAfter("://")
        s = s.substringBefore('/').substringBefore('?').substringBefore('#')
        s = s.substringAfterLast('@')
        s = when {
            s.startsWith("[") -> s.substringAfter('[').substringBefore(']')
            s.count { it == ':' } == 1 -> s.substringBefore(':')
            else -> s
        }
        s = s.trimEnd('.').lowercase()
        if (s.isEmpty() || s.any { it.isWhitespace() || it == '"' || it == '<' || it == '>' }) return null
        return s
    }

    fun dohUrl(source: Source, host: String, type: Int): String {
        val name = URLEncoder.encode(host, "UTF-8")
        return when (source) {
            Source.GOOGLE -> "https://dns.google/resolve?name=$name&type=$type"
            else -> "https://cloudflare-dns.com/dns-query?name=$name&type=$type"
        }
    }

    fun dohStatus(json: String?): Int? = try {
        JsonParser.parseString(json.orEmpty()).asJsonObject.get("Status")?.asInt
    } catch (_: Exception) {
        null
    }

    /** Alamat bertipe [type] dari jawaban DNS JSON; CNAME dan rekaman lain dilewati. */
    fun parseDohAnswer(json: String?, type: Int): List<String> = try {
        JsonParser.parseString(json.orEmpty()).asJsonObject.getAsJsonArray("Answer")
            ?.mapNotNull { e ->
                val r = e.asJsonObject
                if (r.get("type")?.asInt == type) r.get("data")?.asString?.trim() else null
            }.orEmpty()
    } catch (_: Exception) {
        emptyList()
    }

    /** Pencarian terbaru dulu, tanpa duplikat, maks. [HISTORY_SIZE]. */
    fun pushHistory(history: List<String>, hosts: List<String>): List<String> =
        (hosts + history).distinct().take(HISTORY_SIZE)

    /** IP rentang FakeDNS sing-box (198.18.0.0/15 dan fc00::/18) — bukan IP asli server. */
    fun isFakeIp(ip: String): Boolean {
        if (ip.contains(':')) {
            val h = ip.lowercase().split(':')
            val second = h.getOrNull(1)?.ifEmpty { "0" }?.toIntOrNull(16) ?: return false
            return h[0] == "fc00" && second < 0x4000
        }
        val p = ip.split('.')
        if (p.size != 4) return false
        return p[0] == "198" && (p[1] == "18" || p[1] == "19")
    }
}
