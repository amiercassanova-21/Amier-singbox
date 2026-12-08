package io.nekohasekai.sagernet.amier.settings

import moe.matsuri.nb4a.SingBoxOptions.DNSRule_DefaultOptions
import moe.matsuri.nb4a.SingBoxOptions.Rule_DefaultOptions

/** "Jeda di WiFi": saat HP memakai WiFi, lalu lintas & DNS langsung (tanpa server); di data seluler tetap lewat VPN. */
object WifiPause {
    fun rules(directTag: String, directDns: String): Pair<Rule_DefaultOptions, DNSRule_DefaultOptions> {
        val route = Rule_DefaultOptions().apply {
            _hack_config_map["network_type"] = listOf("wifi")
            outbound = directTag
        }
        val dns = DNSRule_DefaultOptions().apply {
            _hack_config_map["network_type"] = listOf("wifi")
            server = directDns
        }
        return route to dns
    }
}
