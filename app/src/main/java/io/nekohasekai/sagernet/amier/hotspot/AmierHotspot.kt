package io.nekohasekai.sagernet.amier.hotspot

object AmierHotspot {
    fun pickAddress(candidates: List<Pair<String, String>>): String? = null
    fun isPrivate(ip: String): Boolean = false
    fun parsePort(value: String?, default: Int): Int = 0
    fun inbounds(socksPort: Int, httpPort: Int, mixedPort: Int): List<Pair<String, Int>> = emptyList()
    fun guide(ip: String, socksPort: Int, httpPort: Int): List<String> = emptyList()
}
