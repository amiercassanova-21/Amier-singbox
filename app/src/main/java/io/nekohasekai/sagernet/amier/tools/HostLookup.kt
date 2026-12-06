package io.nekohasekai.sagernet.amier.tools

object HostLookup {
    enum class Source { SYSTEM, CLOUDFLARE, GOOGLE }
    fun normalizeHost(raw: String): String? = "x"
    fun parseHosts(text: String): List<String> = emptyList()
    fun dohUrl(source: Source, host: String, type: Int): String = ""
    fun parseDohAnswer(json: String?, type: Int): List<String> = emptyList()
    fun dohStatus(json: String?): Int? = null
    fun pushHistory(history: List<String>, hosts: List<String>): List<String> = emptyList()
    fun isFakeIp(ip: String): Boolean = false
}
