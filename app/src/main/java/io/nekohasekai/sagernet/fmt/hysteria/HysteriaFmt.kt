package io.nekohasekai.sagernet.fmt.hysteria

import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.fmt.LOCALHOST
import io.nekohasekai.sagernet.ktx.*
import java.io.File
import moe.matsuri.nb4a.SingBoxOptions
import moe.matsuri.nb4a.utils.listByLineOrComma
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.json.JSONObject

// hysteria://host:port?auth=123456&peer=sni.domain&insecure=1|0&upmbps=100&downmbps=100&alpn=hysteria&obfs=xplus&obfsParam=123456#remarks
fun parseHysteria1(url: String): HysteriaBean {
    val link = url.replace("hysteria://", "https://").toHttpUrlOrNull() ?: error(
        "invalid hysteria link $url",
    )
    return HysteriaBean().apply {
        protocolVersion = 1
        serverAddress = link.host
        serverPorts = link.port.toString()
        name = link.fragment

        link.queryParameter("mport")?.also {
            serverPorts = it
        }
        link.queryParameter("peer")?.also {
            sni = it
        }
        link.queryParameter("auth")?.takeIf { it.isNotBlank() }?.also {
            authPayloadType = HysteriaBean.TYPE_STRING
            authPayload = it
        }
        link.queryParameter("insecure")?.also {
            allowInsecure = it == "1" || it == "true"
        }
        link.queryParameter("upmbps")?.also {
            uploadMbps = it.toIntOrNull() ?: uploadMbps
        }
        link.queryParameter("downmbps")?.also {
            downloadMbps = it.toIntOrNull() ?: downloadMbps
        }
        link.queryParameter("alpn")?.also {
            if (it != "none") alpn = it
        }
        link.queryParameter("obfsParam")?.also {
            obfuscation = it
        }
        link.queryParameter("protocol")?.also {
            when (it) {
                "faketcp" -> {
                    protocol = HysteriaBean.PROTOCOL_FAKETCP
                }

                "wechat-video" -> {
                    protocol = HysteriaBean.PROTOCOL_WECHAT_VIDEO
                }
            }
        }
    }
}

// hysteria2://[auth@]hostname[:port]/?[key=value]&[key=value]...
fun parseHysteria2(url: String): HysteriaBean {
    val link = url
        .replace("hysteria2://", "https://")
        .replace("hy2://", "https://")
        .toHttpUrlOrNull() ?: error("invalid hysteria link $url")
    return HysteriaBean().apply {
        protocolVersion = 2
        serverAddress = link.host
        serverPorts = link.port.toString()
        authPayload = if (link.password.isNotBlank()) {
            link.username + ":" + link.password
        } else {
            link.username
        }
        name = link.fragment

        link.queryParameter("mport")?.also {
            serverPorts = it
        }
        link.queryParameter("sni")?.also {
            sni = it
        }
        link.queryParameter("insecure")?.also {
            allowInsecure = it == "1" || it == "true"
        }
//        link.queryParameter("upmbps")?.also {
//            uploadMbps = it.toIntOrNull() ?: uploadMbps
//        }
//        link.queryParameter("downmbps")?.also {
//            downloadMbps = it.toIntOrNull() ?: downloadMbps
//        }
        link.queryParameter("obfs-password")?.also {
            obfuscation = it
        }
//        link.queryParameter("pinSHA256")?.also {
//            // TODO your box do not support it
//        }
    }
}

fun HysteriaBean.toUri(): String {
    var un = ""
    var pw = ""
    if (protocolVersion == 2) {
        if (authPayload.contains(":")) {
            un = authPayload.substringBefore(":")
            pw = authPayload.substringAfter(":")
        } else {
            un = authPayload
        }
    }
    //
    val builder = linkBuilder()
        .host(serverAddress)
        .port(getFirstPort(serverPorts))
        .username(un)
        .password(pw)
    if (isMultiPort(displayAddress())) {
        builder.addQueryParameter("mport", serverPorts)
    }
    if (name.isNotBlank()) {
        builder.encodedFragment(name.urlSafe())
    }
    if (allowInsecure) {
        builder.addQueryParameter("insecure", "1")
    }
    if (protocolVersion == 1) {
        if (sni.isNotBlank()) {
            builder.addQueryParameter("peer", sni)
        }
        if (authPayload.isNotBlank()) {
            builder.addQueryParameter("auth", authPayload)
        }
        builder.addQueryParameter("upmbps", "$uploadMbps")
        builder.addQueryParameter("downmbps", "$downloadMbps")
        if (alpn.isNotBlank()) {
            builder.addQueryParameter("alpn", alpn)
        }
        if (obfuscation.isNotBlank()) {
            builder.addQueryParameter("obfs", "xplus")
            builder.addQueryParameter("obfsParam", obfuscation)
        }
        when (protocol) {
            HysteriaBean.PROTOCOL_FAKETCP -> {
                builder.addQueryParameter("protocol", "faketcp")
            }

            HysteriaBean.PROTOCOL_WECHAT_VIDEO -> {
                builder.addQueryParameter("protocol", "wechat-video")
            }
        }
    } else {
        if (sni.isNotBlank()) {
            builder.addQueryParameter("sni", sni)
        }
        if (obfuscation.isNotBlank()) {
            builder.addQueryParameter("obfs", "salamander")
            builder.addQueryParameter("obfs-password", obfuscation)
        }
    }
    return builder.toLink(if (protocolVersion == 2) "hy2" else "hysteria")
}

fun JSONObject.parseHysteria1Json(): HysteriaBean {
    // TODO parse HY2 JSON+YAML
    return HysteriaBean().apply {
        protocolVersion = 1
        serverAddress = optString("server").substringBeforeLast(":")
        serverPorts = optString("server").substringAfterLast(":")
        uploadMbps = getIntNya("up_mbps")
        downloadMbps = getIntNya("down_mbps")
        obfuscation = getStr("obfs")
        getStr("auth")?.also {
            authPayloadType = HysteriaBean.TYPE_BASE64
            authPayload = it
        }
        getStr("auth_str")?.also {
            authPayloadType = HysteriaBean.TYPE_STRING
            authPayload = it
        }
        getStr("protocol")?.also {
            when (it) {
                "faketcp" -> {
                    protocol = HysteriaBean.PROTOCOL_FAKETCP
                }

                "wechat-video" -> {
                    protocol = HysteriaBean.PROTOCOL_WECHAT_VIDEO
                }
            }
        }
        sni = getStr("server_name")
        getStr("alpn")?.also { if (it != "none") alpn = it }
        allowInsecure = getBool("insecure")

        streamReceiveWindow = getIntNya("recv_window_conn")
        connectionReceiveWindow = getIntNya("recv_window")
        disableMtuDiscovery = getBool("disable_mtu_discovery")
    }
}

fun HysteriaBean.buildHysteria1Config(port: Int, cacheFile: (() -> File)?): String {
    if (protocolVersion != 1) {
        throw Exception("error version: $protocolVersion")
    }
    return JSONObject().apply {
        put("server", displayAddress())
        when (protocol) {
            HysteriaBean.PROTOCOL_FAKETCP -> {
                put("protocol", "faketcp")
            }

            HysteriaBean.PROTOCOL_WECHAT_VIDEO -> {
                put("protocol", "wechat-video")
            }
        }
        put("up_mbps", uploadMbps)
        put("down_mbps", downloadMbps)
        put(
            "socks5",
            JSONObject(
                mapOf(
                    "listen" to "$LOCALHOST:$port",
                ),
            ),
        )
        put("retry", 5)
        put("fast_open", true)
        put("lazy_start", true)
        put("obfs", obfuscation)
        when (authPayloadType) {
            HysteriaBean.TYPE_BASE64 -> put("auth", authPayload)
            HysteriaBean.TYPE_STRING -> put("auth_str", authPayload)
        }
        if (sni.isBlank() && finalAddress == LOCALHOST && !serverAddress.isIpAddress()) {
            sni = serverAddress
        }
        if (sni.isNotBlank()) {
            put("server_name", sni)
        }
        if (alpn.isNotBlank()) put("alpn", alpn)
        if (caText.isNotBlank() && cacheFile != null) {
            val caFile = cacheFile()
            caFile.writeText(caText)
            put("ca", caFile.absolutePath)
        }

        if (allowInsecure) put("insecure", true)
        if (streamReceiveWindow > 0) put("recv_window_conn", streamReceiveWindow)
        if (connectionReceiveWindow > 0) put("recv_window", connectionReceiveWindow)
        if (disableMtuDiscovery) put("disable_mtu_discovery", true)

        put("hop_interval", hopInterval)
    }.toStringPretty()
}

fun isMultiPort(hyAddr: String): Boolean {
    if (!hyAddr.contains(":")) return false
    val p = hyAddr.substringAfterLast(":")
    if (p.contains("-") || p.contains(",")) return true
    return false
}

fun getFirstPort(portStr: String): Int = portStr.substringBefore(":").substringBefore(",").toIntOrNull() ?: 443

fun HysteriaBean.canUseSingBox(): Boolean {
    if (protocolVersion == 2 && io.nekohasekai.sagernet.database.DataStore.providerHysteria2 == 1) return false
    if (protocol != HysteriaBean.PROTOCOL_UDP) return false
    return true
}

fun buildSingBoxOutboundHysteriaBean(bean: HysteriaBean): SingBoxOptions.SingBoxOption = when (bean.protocolVersion) {
    1 -> SingBoxOptions.Outbound_HysteriaOptions().apply {
        type = "hysteria"
        server = bean.serverAddress
        val port = bean.serverPorts.toIntOrNull()
        if (port != null) {
            server_port = port
        } else {
            server_ports = hopPortsToSingboxList(bean.serverPorts)
        }
        hop_interval = "${bean.hopInterval}s"
        up_mbps = bean.uploadMbps
        down_mbps = bean.downloadMbps
        obfs = bean.obfuscation
        if (bean.disableMtuDiscovery) {
            _hack_config_map["disable_path_mtu_discovery"] = true
        }
        when (bean.authPayloadType) {
            HysteriaBean.TYPE_BASE64 -> auth = bean.authPayload
            HysteriaBean.TYPE_STRING -> auth_str = bean.authPayload
        }
        if (bean.streamReceiveWindow > 0) {
            _hack_config_map["stream_receive_window"] = bean.streamReceiveWindow.toLong()
        }
        if (bean.connectionReceiveWindow > 0) {
            _hack_config_map["connection_receive_window"] = bean.connectionReceiveWindow.toLong()
        }
        tls = SingBoxOptions.OutboundTLSOptions().apply {
            if (bean.sni.isNotBlank()) {
                server_name = bean.sni
            }
            if (bean.alpn.isNotBlank()) {
                alpn = bean.alpn.listByLineOrComma()
            }
            if (bean.caText.isNotBlank()) {
                certificate = bean.caText
            }
            insecure = bean.allowInsecure || DataStore.globalAllowInsecure
            enabled = true
        }
    }

    2 -> SingBoxOptions.Outbound_Hysteria2Options().apply {
        type = "hysteria2"
        server = bean.serverAddress
        val port = bean.serverPorts.toIntOrNull()
        if (port != null) {
            server_port = port
        } else {
            server_ports = hopPortsToSingboxList(bean.serverPorts)
        }
        hop_interval = "${bean.hopInterval}s"
        up_mbps = bean.uploadMbps
        down_mbps = bean.downloadMbps
        val resolvedObfsType = bean.obfsType?.trim()?.takeIf { it.isNotEmpty() } ?: "salamander"
        if (bean.obfuscation.isNotBlank() || resolvedObfsType == "gecko") {
            obfs = SingBoxOptions.Hysteria2Obfs().apply {
                type = resolvedObfsType
                if (bean.obfuscation.isNotBlank()) {
                    password = bean.obfuscation
                }
                if (resolvedObfsType == "gecko") {
                    if ((bean.obfsMinPacketSize ?: 0) > 0) {
                        _hack_config_map["min_packet_size"] = bean.obfsMinPacketSize
                    }
                    if ((bean.obfsMaxPacketSize ?: 0) > 0) {
                        _hack_config_map["max_packet_size"] = bean.obfsMaxPacketSize
                    }
                }
            }
        }
//            disable_mtu_discovery = bean.disableMtuDiscovery
        password = bean.authPayload
        if (!bean.realmServerUrl.isNullOrBlank() || !bean.realmId.isNullOrBlank()) {
            realm = SingBoxOptions.Hysteria2Realm().apply {
                if (!bean.realmServerUrl.isNullOrBlank()) server_url = bean.realmServerUrl.trim()
                if (!bean.realmToken.isNullOrBlank()) token = bean.realmToken.trim()
                if (!bean.realmId.isNullOrBlank()) realm_id = bean.realmId.trim()
                val stuns = bean.realmStunServers.orEmpty().listByLineOrComma()
                if (stuns.isNotEmpty()) stun_servers = stuns
                if ((bean.realmIpVersion ?: 0) > 0) ip_version = bean.realmIpVersion
            }
        }
        bean.bbrProfile?.takeIf { it.isNotBlank() }?.let { bbr_profile = it }
        bean.hopIntervalMax?.trim()?.takeIf { it.isNotEmpty() }?.let { hop_interval_max = it }
        if (bean.disableChromeParrot == true) disable_chrome_parrot = true
        bean.idleTimeout?.takeIf { it.isNotBlank() }?.let { idle_timeout = it }
        bean.keepAlivePeriod?.takeIf { it.isNotBlank() }?.let { keep_alive_period = it }
        if ((bean.initialPacketSize ?: 0) > 0) initial_packet_size = bean.initialPacketSize
        if ((bean.maxConcurrentStreams ?: 0) > 0) max_concurrent_streams = bean.maxConcurrentStreams
        if (bean.disableMtuDiscovery == true) disable_path_mtu_discovery = true
        if ((bean.streamReceiveWindow ?: 0) > 0) stream_receive_window = bean.streamReceiveWindow.toLong()
        if ((bean.connectionReceiveWindow ?: 0) > 0) connection_receive_window = bean.connectionReceiveWindow.toLong()
        tls = SingBoxOptions.OutboundTLSOptions().apply {
            if (bean.sni.isNotBlank()) {
                server_name = bean.sni
            }
            alpn = if (bean.alpn.isNotBlank()) bean.alpn.listByLineOrComma() else listOf("h3")
            if (bean.caText.isNotBlank()) {
                certificate = bean.caText
            }
            if (bean.disableSNI == true) disable_sni = true
            bean.clientCert?.takeIf { it.isNotBlank() }?.let { client_certificate = it.lines() }
            bean.clientKey?.takeIf { it.isNotBlank() }?.let { client_key = it.lines() }
            bean.certPublicKeySha256?.takeIf { it.isNotBlank() }?.let { certificate_public_key_sha256 = it.listByLineOrComma() }
            bean.certificateSha256?.takeIf { it.isNotBlank() }?.let { certificate_sha256 = it.listByLineOrComma() }
            if (bean.enableECH == true) {
                ech = SingBoxOptions.OutboundECHOptions().apply {
                    enabled = true
                    if (!bean.echConfig.isNullOrBlank()) {
                        config = if (bean.echConfig.contains("BEGIN ECH CONFIGS")) {
                            bean.echConfig.lines()
                        } else {
                            listOf("-----BEGIN ECH CONFIGS-----", bean.echConfig.trim(), "-----END ECH CONFIGS-----")
                        }
                    }
                    bean.echQueryServerName?.takeIf { it.isNotBlank() }?.let { query_server_name = it }
                }
            }
            insecure = bean.allowInsecure || DataStore.globalAllowInsecure
            enabled = true
        }
    }

    else -> error("error_version $bean.protocolVersion")
}

fun hopPortsToSingboxList(s: String): List<String> = s.split(",").mapNotNull {
    val pRange = it.replace("-", ":")
    if (pRange.split(":").size == 2) {
        pRange
    } else {
        null
    }
}

fun HysteriaBean.buildHysteria2Config(
    port: Int,
    cacheFile: ((type: String) -> File)? = null,
): String {
    val up = if (uploadMbps > 0) uploadMbps else DataStore.uploadSpeed
    val down = if (downloadMbps > 0) downloadMbps else DataStore.downloadSpeed
    val srvPort = serverPorts.takeIf { it.isNotBlank() } ?: serverPort.toString()
    val address = "${finalAddress.wrapIPV6Host()}:$srvPort"

    var caPath: String? = null
    var certPath: String? = null
    var keyPath: String? = null
    if (cacheFile != null) {
        if (caText.isNotBlank()) {
            val f = cacheFile("ca")
            f.writeText(caText)
            caPath = f.absolutePath
        }
        if (!clientCert.isNullOrBlank() && !clientKey.isNullOrBlank()) {
            val cf = cacheFile("mtls_cert")
            cf.writeText(clientCert)
            certPath = cf.absolutePath
            val kf = cacheFile("mtls_key")
            kf.writeText(clientKey)
            keyPath = kf.absolutePath
        }
    }

    return JSONObject().apply {
        put("server", address)
        put("auth", authPayload)
        put("fastOpen", true)
        put("lazy", true)
        if (obfuscation.isNotBlank()) {
            put(
                "obfs",
                JSONObject().apply {
                    put("type", "salamander")
                    put(
                        "salamander",
                        JSONObject().apply {
                            put("password", obfuscation)
                        },
                    )
                },
            )
        }
        val quicObj = JSONObject().apply {
            if (streamReceiveWindow > 0) put("initStreamReceiveWindow", streamReceiveWindow)
            if (connectionReceiveWindow > 0) put("initConnReceiveWindow", connectionReceiveWindow)
            if (disableMtuDiscovery) put("disablePathMTUDiscovery", true)
            put(
                "sockopts",
                JSONObject().apply {
                    put("fdControlUnixSocket", "protect_path")
                },
            )
        }
        put("quic", quicObj)
        put(
            "socks5",
            JSONObject().apply {
                put("listen", "$LOCALHOST:$port")
            },
        )
        put(
            "tls",
            JSONObject().apply {
                if (sni.isNotBlank()) put("sni", sni)
                if (allowInsecure) put("insecure", true)
                caPath?.let { put("ca", it) }
                certPath?.let { put("clientCert", it) }
                keyPath?.let { put("clientKey", it) }
                if (!certificateSha256.isNullOrBlank()) {
                    put("pinSHA256", certificateSha256.trim())
                }
            },
        )
        if (up > 0 || down > 0) {
            put(
                "bandwidth",
                JSONObject().apply {
                    if (up > 0) put("up", "$up mbps")
                    if (down > 0) put("down", "$down mbps")
                },
            )
        }
        if ((hopInterval ?: 0) > 0) {
            put(
                "transport",
                JSONObject().apply {
                    put("type", "udp")
                    put(
                        "udp",
                        JSONObject().apply {
                            put("hopInterval", "${hopInterval}s")
                        },
                    )
                },
            )
        }
    }.toStringPretty()
}
