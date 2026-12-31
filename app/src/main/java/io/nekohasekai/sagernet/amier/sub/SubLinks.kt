package io.nekohasekai.sagernet.amier.sub

import io.nekohasekai.sagernet.amier.usage.ExpiryReminder

/** Beberapa link dalam satu langganan: satu link per baris. */
object SubLinks {
    private val separator = Regex("[\\r\\n]+|\\s+(?=(?:https?|content)://)", RegexOption.IGNORE_CASE)

    fun split(text: String?): List<String> =
        text.orEmpty().split(separator).map { it.trim() }.filter { it.isNotEmpty() }.distinct()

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

    /** Info kuota yang ditampilkan: milik link dengan masa aktif terdekat. */
    fun nearest(userinfos: List<String>): String =
        userinfos.filter { ExpiryReminder.parseExpire(it) != null }.minByOrNull { ExpiryReminder.parseExpire(it)!! }
            ?: userinfos.firstOrNull { it.isNotBlank() }.orEmpty()

    /** Isi terakhir yang berhasil diambil: baris pertama info kuota, sisanya isi langganan. */
    fun pack(userinfo: String, content: String) = userinfo.replace('\n', ' ') + "\n" + content

    fun unpack(saved: String): Pair<String, String> = saved.substringBefore('\n') to saved.substringAfter('\n')
}
