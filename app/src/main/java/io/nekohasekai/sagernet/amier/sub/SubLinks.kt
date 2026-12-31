package io.nekohasekai.sagernet.amier.sub

import io.nekohasekai.sagernet.amier.usage.ExpiryReminder
import java.net.URLDecoder
import java.net.URLEncoder

/**
 * Beberapa link dalam satu langganan: satu link per baris. Awalan nama buatan pengguna disimpan di belakang `#`,
 * yang tidak pernah dikirim ke server: tanpa `#` = otomatis, `#` saja = nama asli.
 */
object SubLinks {
    const val MAX_PREFIX = 10

    private val separator = Regex("[\\r\\n]+|\\s+(?=(?:https?|content)://)", RegexOption.IGNORE_CASE)
    private val ip = Regex("[\\d.]+|\\[.*")

    data class Link(val url: String, val custom: String?)

    fun parse(text: String?): List<Link> = text.orEmpty().split(separator).map { it.trim() }.filter { it.isNotEmpty() }
        .map { Link(it.substringBefore('#'), if ('#' in it) decode(it.substringAfter('#')) else null) }
        .distinctBy { it.url }

    fun split(text: String?): List<String> = parse(text).map { it.url }

    /** Awalan nama akun tiap link; kosong = nama asli. Satu link selalu memakai nama asli. */
    fun prefixes(links: List<Link>): List<String> {
        if (links.size <= 1) return links.map { "" }
        return links.zip(autoPrefixes(links)) { link, auto -> (link.custom ?: auto).trim().take(MAX_PREFIX).trim() }
    }

    private fun autoPrefixes(links: List<Link>): List<String> {
        val hosts = links.map { link ->
            val host = label(link.url)
            if (!link.url.startsWith("http", ignoreCase = true) || host.substringBefore(':').matches(ip) || host.startsWith("[")) {
                ""
            } else {
                host.substringBefore(':').substringBefore('.').take(MAX_PREFIX).uppercase()
            }
        }
        return hosts.mapIndexed { i, host -> if (host.isEmpty() || hosts.count { it == host } > 1) "Link ${i + 1}" else host }
    }

    /** Tulis kembali link beserta awalan pilihan pengguna. */
    fun join(links: List<Link>, prefixes: List<String>): String {
        val auto = autoPrefixes(links)
        return links.indices.joinToString("\n") { i ->
            val prefix = prefixes[i].trim()
            links[i].url + if (prefix == auto[i]) "" else "#" + URLEncoder.encode(prefix, "UTF-8").replace("+", "%20")
        }
    }

    private fun decode(fragment: String) =
        runCatching { URLDecoder.decode(fragment.replace("+", "%2B"), "UTF-8") }.getOrDefault(fragment)

    /** Nama link untuk pesan: hanya host, tanpa token langganan. */
    fun label(link: String): String = when {
        link.startsWith("content://") -> "content"
        "://" !in link -> "?"
        else -> link.substringAfter("://").takeWhile { it !in "/?#" }.substringAfterLast('@')
    }

    /** Kunci unik tiap akun untuk mencocokkan yang lama dengan yang baru; nama yang tampil tetap nama asli. */
    fun keys(names: List<String>): List<String> {
        val used = HashSet<String>()
        return names.map { name ->
            var key = name
            var index = 0
            while (!used.add(key)) key = "$name (${++index})"
            key
        }
    }

    /** [content] = isi akun tanpa nama. */
    data class Account(val name: String, val content: Any)

    /**
     * Pasangan akun baru → akun lama (indeks): nama dan isi sama dulu, lalu isi sama (hanya berganti nama), terakhir
     * nama sama (isinya diperbarui server). [byName] = false bila akun lama bisa jadi milik link yang sedang gagal.
     */
    fun match(old: List<Account>, new: List<Account>, byName: Boolean = true): Map<Int, Int> {
        val pairs = LinkedHashMap<Int, Int>()
        val used = HashSet<Int>()
        fun pass(oldKeys: List<Any>, newKeys: List<Any>) {
            val free = HashMap<Any, ArrayDeque<Int>>()
            oldKeys.forEachIndexed { i, key -> if (i !in used) free.getOrPut(key) { ArrayDeque() }.add(i) }
            newKeys.forEachIndexed { i, key ->
                if (i !in pairs) free[key]?.removeFirstOrNull()?.let { pairs[i] = it; used.add(it) }
            }
        }
        pass(old, new)
        pass(old.map { it.content }, new.map { it.content })
        if (byName) pass(keys(old.map { it.name }), keys(new.map { it.name }))
        return pairs
    }

    /** Info kuota yang ditampilkan: milik link dengan masa aktif terdekat. */
    fun nearest(userinfos: List<String>): String =
        userinfos.filter { ExpiryReminder.parseExpire(it) != null }.minByOrNull { ExpiryReminder.parseExpire(it)!! }
            ?: userinfos.firstOrNull { it.isNotBlank() }.orEmpty()

    /** Isi terakhir yang berhasil diambil: baris pertama info kuota, sisanya isi langganan. */
    fun pack(userinfo: String, content: String) = userinfo.replace('\n', ' ') + "\n" + content

    fun unpack(saved: String): Pair<String, String> = saved.substringBefore('\n') to saved.substringAfter('\n')
}
