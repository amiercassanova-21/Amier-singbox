package io.nekohasekai.sagernet.amier.tools

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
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
    fun lookup(context: Context, host: String, source: Source): Result {
        val start = System.nanoTime()
        fun elapsed() = (System.nanoTime() - start) / 1_000_000
        if (isIpLiteral(host)) return Result(host, listOf(host), 0, null)
        return try {
            val ascii = IDN.toASCII(host)
            val ips = when (source) {
                Source.SYSTEM -> resolveSystem(context, ascii)
                else -> resolveDoh(ascii, source)
            }
            Result(host, ips, elapsed(), if (ips.isEmpty()) Failure.NOT_FOUND else null)
        } catch (_: UnknownHostException) {
            Result(host, emptyList(), elapsed(), Failure.NOT_FOUND)
        } catch (_: Exception) {
            Result(host, emptyList(), elapsed(), Failure.NETWORK)
        }
    }

    /** DNS jaringan fisik (non-VPN) bila ada, supaya FakeDNS sing-box tidak ikut menjawab. */
    @Suppress("DEPRECATION")
    private fun resolveSystem(context: Context, host: String): List<String> {
        val cm = context.getSystemService(ConnectivityManager::class.java)
        val physical = cm?.allNetworks?.firstOrNull { n ->
            cm.getNetworkCapabilities(n)?.let {
                it.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    it.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
            } == true
        }
        val addresses = physical?.getAllByName(host) ?: InetAddress.getAllByName(host)
        return addresses.sortedBy { it is Inet6Address }.mapNotNull { it.hostAddress }.distinct()
    }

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

    private fun isIpLiteral(s: String): Boolean =
        Regex("""^\d{1,3}(\.\d{1,3}){3}$""").matches(s) || (s.contains(':') && s.all { it.isLetterOrDigit() || it == ':' || it == '.' })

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

    /** IP rentang FakeDNS sing-box (198.18.0.0/15) — bukan IP asli server. */
    fun isFakeIp(ip: String): Boolean {
        val p = ip.split('.')
        if (p.size != 4) return false
        return p[0] == "198" && (p[1] == "18" || p[1] == "19")
    }
}
