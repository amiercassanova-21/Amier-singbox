package io.nekohasekai.sagernet.amier.proxy

/** Config kustom bisa mengganti outbound; `route.final` ke tag yang tidak ada membuat sing-box menolak menyala. */
fun dropMissingFinal(config: MutableMap<String, Any?>) {
    @Suppress("UNCHECKED_CAST")
    val route = config["route"] as? MutableMap<String, Any?> ?: return
    val tags = listOf("outbounds", "endpoints").flatMap { config[it] as? List<*> ?: emptyList<Any>() }.map { (it as? Map<*, *>)?.get("tag") }
    if (route["final"] !in tags) route.remove("final")
}
