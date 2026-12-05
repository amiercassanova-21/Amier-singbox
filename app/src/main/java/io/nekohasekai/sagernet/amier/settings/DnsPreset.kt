package io.nekohasekai.sagernet.amier.settings

enum class DnsPreset(val address: String) {
    GOOGLE(""), CLOUDFLARE(""), ADGUARD(""), QUAD9(""), CUSTOM(""),
}

fun dnsPresetOf(address: String): DnsPreset = DnsPreset.GOOGLE
