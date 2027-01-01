package io.nekohasekai.sagernet.amier.proxy

private val detourKeys = setOf("detour", "download_detour", "external_ui_download_detour")

/**
 * Buang semua akun dari config sing-box: yang tersisa hanya jalur langsung. Dipakai saat "Jeda di WiFi",
 * supaya tidak ada akun yang bisa dipakai, dites ping-nya, atau disambungkan di latar belakang.
 */
@Suppress("UNCHECKED_CAST")
fun removeAccounts(config: MutableMap<String, Any?>) {
    val direct = (config["outbounds"] as? List<*>).orEmpty().filterIsInstance<Map<String, Any?>>()
        .filter { it["type"] == "direct" && "detour" !in it }
        .let { kept -> if (kept.any { it["tag"] == "direct" }) kept else kept + mapOf("type" to "direct", "tag" to "direct") }
    val tags = direct.map { it["tag"] }
    config["outbounds"] = direct
    config.remove("endpoints")

    val route = config["route"] as? MutableMap<String, Any?> ?: linkedMapOf<String, Any?>().also { config["route"] = it }
    route["final"] = "direct"
    (route["rules"] as? List<*>)?.let { rules ->
        // Menjadi langsung, bukan dihapus: urutan aturan tetap berarti (mis. situs yang dikecualikan dari blokir).
        route["rules"] = rules.map { rule ->
            val outbound = (rule as? Map<String, Any?>)?.get("outbound")
            if (outbound == null || outbound in tags) rule else rule + ("outbound" to "direct")
        }
    }

    // DNS, unduhan daftar aturan, dan NTP yang tadinya lewat akun ikut jalur langsung.
    fun dropDetours(node: Any?) {
        when (node) {
            is MutableMap<*, *> -> {
                detourKeys.forEach { key -> if (key in node && node[key] !in tags) node.remove(key) }
                node.values.forEach(::dropDetours)
            }
            is List<*> -> node.forEach(::dropDetours)
        }
    }
    config.forEach { (key, value) -> if (key != "inbounds") dropDetours(value) }
}

/**
 * Domain yang tidak kena aturan DNS lain, atau diarahkan aturan ke [server], memakai [server]; bila ia tidak menjawab atau menolak (WiFi yang
 * memblokir DNS luar), memakai [fallback].
 */
@Suppress("UNCHECKED_CAST")
fun useDnsWithFallback(config: Map<String, Any?>, server: String, fallback: String) {
    val dns = config["dns"] as? MutableMap<String, Any?> ?: return
    val tags = (dns["servers"] as? List<*>).orEmpty().map { (it as? Map<*, *>)?.get("tag") }
    if (server !in tags || fallback !in tags) return
    val evaluate = mapOf("action" to "evaluate", "server" to server, "timeout" to "3s")
    // NXDOMAIN juga jawaban sah: DNS pemblokir iklan memakainya.
    val respond = listOf("NOERROR", "NXDOMAIN").map { mapOf("match_response" to true, "response_rcode" to it, "action" to "respond") }
    dns["rules"] = (dns["rules"] as? List<*>).orEmpty().flatMap { rule ->
        val r = rule as? Map<String, Any?>
        if (r == null || r["server"] != server || (r["action"] ?: "route") != "route") {
            listOf(rule)
        } else {
            listOf(r + evaluate) + respond + listOf(r + ("server" to fallback))
        }
    } + evaluate + respond
    dns["final"] = fallback
}
