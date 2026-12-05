package io.nekohasekai.sagernet.fmt.wireguard

import io.nekohasekai.sagernet.ktx.blankAsNull
import io.nekohasekai.sagernet.ktx.isIpAddressV6
import io.nekohasekai.sagernet.ktx.linkBuilder
import io.nekohasekai.sagernet.ktx.toLink
import io.nekohasekai.sagernet.ktx.wrapIPV6Host
import moe.matsuri.nb4a.SingBoxOptions
import moe.matsuri.nb4a.utils.Util
import moe.matsuri.nb4a.utils.listByLineOrComma
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

private fun normalizeWireGuardAddress(value: String): String {
    if (value.isEmpty() || value.contains("/")) return value
    return if (value.isIpAddressV6()) "$value/128" else "$value/32"
}

internal fun normalizeWireGuardAddressList(value: String): List<String> = value
    .listByLineOrComma()
    .map(::normalizeWireGuardAddress)

internal fun parseReservedValues(value: String): List<Int>? {
    val reservedValues = value
        .removePrefix("[")
        .removeSuffix("]")
        .listByLineOrComma()
        .mapNotNull { it.trim().toIntOrNull() }
    return reservedValues.takeIf { it.size == 3 }
}

fun genReserved(anyStr: String): String {
    try {
        val list = anyStr.listByLineOrComma()
        val ba = ByteArray(3)
        if (list.size == 3) {
            list.forEachIndexed { index, s ->
                val i = s
                    .replace("[", "")
                    .replace("]", "")
                    .replace(" ", "")
                    .toIntOrNull() ?: return anyStr
                ba[index] = i.toByte()
            }
            return Util.b64EncodeOneLine(ba)
        } else {
            return anyStr
        }
    } catch (e: Exception) {
        return anyStr
    }
}

fun parseWireGuardUri(url: String): WireGuardBean {
    val link = url.replaceBefore("://", "https").toHttpUrlOrNull()
        ?: error("Invalid WireGuard link")
    val authority = url.substringAfter("://").substringBefore('/').substringBefore('?').substringBefore('#')
    val explicitPort = if (authority.startsWith('[')) {
        authority.substringAfter("]:", "").toIntOrNull()
    } else {
        authority.substringAfterLast(':', "").toIntOrNull()
    } ?: -1
    require(link.host.isNotBlank() && explicitPort > 0) { "Invalid WireGuard endpoint" }

    return WireGuardBean().apply {
        initializeDefaultValues()
        name = link.fragment.orEmpty()
        serverAddress = link.host
        serverPort = explicitPort
        privateKey = url.throneQueryParameter("private_key").orEmpty()
        localAddress = url.throneQueryParameter("local_address")
            ?.split('-')
            ?.joinToString("\n")
            .orEmpty()
        mtu = url.throneQueryParameter("mtu")?.toIntOrNull() ?: 1280
        peerPublicKey = url.throneQueryParameter("peer_public_key")
            ?: url.throneQueryParameter("public_key")
            ?: ""
        peerPreSharedKey = url.throneQueryParameter("pre_shared_key").orEmpty()
        persistentKeepaliveInterval = url.throneQueryParameter("persistent_keepalive_interval")
            ?.toIntOrNull()
            ?: 0
        reserved = url.throneQueryParameter("reserved")
            ?.split('-')
            ?.mapNotNull(String::toIntOrNull)
            ?.takeIf { it.size == 3 }
            ?.joinToString(",")
            .orEmpty()

        require(privateKey.isNotBlank()) { "Missing WireGuard private key" }
        require(peerPublicKey.isNotBlank()) { "Missing WireGuard peer public key" }
    }
}

internal fun String.throneQueryParameter(name: String): String? {
    val encodedValue = substringAfter('?', "")
        .substringBefore('#')
        .split('&')
        .firstOrNull { part -> part.substringBefore('=') == name }
        ?.substringAfter('=', "")
        ?: return null
    return HttpUrl.Builder()
        .scheme("https")
        .host("query.invalid")
        .addEncodedQueryParameter("value", encodedValue.replace("+", "%2B"))
        .build()
        .queryParameter("value")
}

fun WireGuardBean.buildWireGuardConfig(): String = buildString {
    append("[Interface]\n")
    normalizeWireGuardAddressList(localAddress).forEach {
        append("Address = ").append(it).append('\n')
    }
    append("PrivateKey = ").append(privateKey).append('\n')
    if (mtu > 0) append("MTU = ").append(mtu).append('\n')
    append('\n')
    append("[Peer]\n")
    append("PublicKey = ").append(peerPublicKey).append('\n')
    if (peerPreSharedKey.isNotBlank()) {
        append("PresharedKey = ").append(peerPreSharedKey).append('\n')
    }
    append("Endpoint = ").append(serverAddress.wrapIPV6Host()).append(':').append(serverPort).append('\n')
    append("AllowedIPs = 0.0.0.0/0, ::/0\n")
    if ((persistentKeepaliveInterval ?: 0) > 0) {
        append("PersistentKeepalive = ").append(persistentKeepaliveInterval).append('\n')
    }
    if (reserved.isNotBlank()) {
        append("Reserved = ").append(reserved).append('\n')
    }
}

fun buildSingBoxOutboundWireguardBean(bean: WireGuardBean): SingBoxOptions.Outbound_WireGuardOptions = SingBoxOptions.Outbound_WireGuardOptions().apply {
    type = "wireguard"
    server = bean.serverAddress
    server_port = bean.serverPort
    local_address = bean.localAddress.listByLineOrComma()
    private_key = bean.privateKey
    peer_public_key = bean.peerPublicKey
    pre_shared_key = bean.peerPreSharedKey
    mtu = bean.mtu
    if (bean.reserved.isNotBlank()) reserved = genReserved(bean.reserved)
    if ((bean.listenPort ?: 0) > 0) _hack_config_map["listen_port"] = bean.listenPort
    if ((bean.persistentKeepaliveInterval ?: 0) > 0) _hack_config_map["persistent_keepalive_interval"] = bean.persistentKeepaliveInterval
    bean.udpTimeout.blankAsNull()?.let { _hack_config_map["udp_timeout"] = it }
    bean.udpMapping.blankAsNull()?.let { _hack_config_map["udp_mapping"] = it }
    bean.udpFiltering.blankAsNull()?.let { _hack_config_map["udp_filtering"] = it }
    if ((bean.udpNatMax ?: 0) > 0) _hack_config_map["udp_nat_max"] = bean.udpNatMax
    if (bean.onDemand == true) _hack_config_map["on_demand"] = true
}
