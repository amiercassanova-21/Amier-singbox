package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.proxy.removeAccounts
import io.nekohasekai.sagernet.amier.proxy.useDnsWithFallback
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class WithoutAccountsTest {
    private fun m(vararg p: Pair<String, Any?>): MutableMap<String, Any?> = linkedMapOf(*p)

    private fun config() = m(
        "inbounds" to mutableListOf(m("tag" to "a-in", "detour" to "b-in"), m("tag" to "b-in")),
        "outbounds" to mutableListOf(
            m("tag" to "Admin 01", "type" to "vless", "server" to "s1.contoh.id"),
            m("tag" to "Admin 02", "type" to "socks", "server" to "127.0.0.1"),
            m("tag" to "proxy", "type" to "amier-auto", "outbounds" to listOf("Admin 01", "Admin 02")),
            m("tag" to "lewat akun", "type" to "direct", "detour" to "Admin 01"),
            m("tag" to "direct", "type" to "direct"),
            m("tag" to "bypass", "type" to "direct"),
        ),
        "endpoints" to mutableListOf(m("tag" to "wg", "type" to "wireguard")),
        "http_clients" to mutableListOf(m("tag" to "default-http-client", "detour" to "proxy")),
        "dns" to m("servers" to mutableListOf(m("tag" to "dns-remote", "detour" to "proxy"), m("tag" to "dns-direct", "detour" to "direct"))),
        "route" to m(
            "final" to "proxy",
            "rules" to mutableListOf(
                m("port" to listOf(53), "action" to "hijack-dns"),
                m("network" to listOf("tcp", "udp"), "outbound" to "direct"),
                m("domain" to listOf("x.id"), "outbound" to "Admin 02"),
                m("ip_is_private" to true, "outbound" to "bypass"),
                m("protocol" to "stun", "outbound" to "wg"),
            ),
            "rule_set" to mutableListOf(m("tag" to "iklan", "download_detour" to "proxy")),
        ),
    )

    @Test fun tidakAdaAkunTersisaDiMana() {
        val c = config()
        removeAccounts(c)
        assertEquals(listOf("direct", "bypass"), (c["outbounds"] as List<*>).map { (it as Map<*, *>)["tag"] })
        val text = c.toString()
        listOf("Admin", "s1.contoh.id", "amier-auto", "=proxy", "wg", "lewat akun").forEach { assertFalse(it, text.contains(it)) }
    }

    @Test fun sisanyaLangsungDanTetapSah() {
        val c = config()
        removeAccounts(c)
        val route = c["route"] as Map<*, *>
        assertEquals("direct", route["final"])
        // Aturan ke akun menjadi langsung, bukan dihapus: situsnya tidak boleh jatuh ke aturan blokir di bawahnya.
        assertEquals(listOf(null, "direct", "direct", "bypass", "direct"), (route["rules"] as List<*>).map { (it as Map<*, *>)["outbound"] })
        val dns = ((c["dns"] as Map<*, *>)["servers"] as List<*>).map { (it as Map<*, *>)["detour"] }
        assertEquals(listOf(null, "direct"), dns)
        // `detour` pada inbound menunjuk inbound lain, bukan akun.
        assertEquals("b-in", ((c["inbounds"] as List<*>)[0] as Map<*, *>)["detour"])
    }

    @Test fun dnsPilihanDicobaDuluLaluDnsWifi() {
        val blok = m("rule_set" to listOf("iklan"), "server" to "dns-block")
        val c = m("dns" to m("servers" to listOf(m("tag" to "dns-remote"), m("tag" to "dns-direct")), "rules" to mutableListOf(blok), "final" to "dns-remote"))
        useDnsWithFallback(c, "dns-remote", "dns-direct")
        val dns = c["dns"] as Map<*, *>
        assertEquals(
            listOf(
                blok,
                mapOf("action" to "evaluate", "server" to "dns-remote", "timeout" to "3s"),
                mapOf("match_response" to true, "response_rcode" to "NOERROR", "action" to "respond"),
                mapOf("match_response" to true, "response_rcode" to "NXDOMAIN", "action" to "respond"),
            ),
            dns["rules"],
        )
        assertEquals("dns-direct", dns["final"])
    }

    @Test fun aturanKeDnsPilihanJugaPunyaCadangan() {
        val aturan = m("domain_suffix" to listOf("contoh.com"), "server" to "dns-remote")
        val c = m("dns" to m("servers" to listOf(m("tag" to "dns-remote"), m("tag" to "dns-direct")), "rules" to mutableListOf(aturan), "final" to "dns-remote"))
        useDnsWithFallback(c, "dns-remote", "dns-direct")
        val rules = ((c["dns"] as Map<*, *>)["rules"] as List<*>).map { it as Map<*, *> }
        assertEquals(mapOf("domain_suffix" to listOf("contoh.com"), "server" to "dns-remote", "action" to "evaluate", "timeout" to "3s"), rules[0])
        assertEquals(listOf("respond", "respond"), rules.subList(1, 3).map { it["action"] })
        assertEquals(mapOf("domain_suffix" to listOf("contoh.com"), "server" to "dns-direct"), rules[3])
        assertEquals(7, rules.size)
    }

    @Test fun dnsKustomTanpaServerBawaanTidakDiubah() {
        val c = m("dns" to m("servers" to listOf(m("tag" to "punyaku")), "final" to "punyaku"))
        useDnsWithFallback(c, "dns-remote", "dns-direct")
        assertEquals(m("servers" to listOf(m("tag" to "punyaku")), "final" to "punyaku"), c["dns"])
    }

    @Test fun configLengkapTanpaDirectDiberiDirect() {
        val c = m("outbounds" to mutableListOf(m("tag" to "direct", "type" to "trojan")))
        removeAccounts(c)
        assertEquals(listOf(mapOf("type" to "direct", "tag" to "direct")), c["outbounds"])
        assertEquals("direct", (c["route"] as Map<*, *>)["final"])
    }
}
