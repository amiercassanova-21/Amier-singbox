package io.nekohasekai.sagernet.amier.ui.shell

private val SHORT = mapOf(
    "Shadowsocks" to "SS",
    "Trojan" to "TROJ",
    "Trojan-Go" to "TRGO",
    "Hysteria1" to "HY1",
    "Hysteria2" to "HY2",
    "WireGuard" to "WG",
    "AmneziaWG" to "AWG",
    "MasterDnsVPN" to "DNS",
    "ByeDPI" to "DPI",
    "ShadowTLS" to "STLS",
    "OpenVPN" to "OVPN",
    "OpenConnect" to "OC",
    "Tailscale" to "TS",
)

/** Isi kotak kecil di bar bawah: protokol akun yang sedang dipakai ([types] = `displayType` akun aktif). */
fun protocolBadge(types: List<String>): String {
    val names = types.distinct()
    if (names.size > 1) return "MIX"
    val name = names.firstOrNull()?.substringBefore(' ') ?: return "AUTO"
    return SHORT[name] ?: name.take(5).uppercase()
}
