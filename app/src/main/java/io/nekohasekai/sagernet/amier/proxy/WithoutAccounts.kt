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
        route["rules"] = rules.filter { rule -> (rule as? Map<*, *>)?.get("outbound")?.let { it in tags } ?: true }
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
