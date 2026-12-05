package io.nekohasekai.sagernet.fmt.naive

import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.fmt.LOCALHOST
import io.nekohasekai.sagernet.ktx.*
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.json.JSONObject

fun parseNaive(link: String): NaiveBean {
    val proto = link.substringAfter("+").substringBefore(":")
    val url = ("https://" + link.substringAfter("://")).toHttpUrlOrNull()
        ?: error("Invalid naive link: $link")
    return NaiveBean().also {
        it.proto = proto
    }.apply {
        serverAddress = url.host
        serverPort = url.port
        username = url.username
        password = url.password
        sni = url.queryParameter("sni")
        certificates = url.queryParameter("cert")
        extraHeaders = url.queryParameter("extra-headers")?.unUrlSafe()?.replace("\r\n", "\n")
        insecureConcurrency = url.queryParameter("insecure-concurrency")?.toIntOrNull()
        name = url.fragment
        initializeDefaultValues()
    }
}

fun NaiveBean.toUri(proxyOnly: Boolean = false): String {
    val builder = linkBuilder().host(finalAddress).port(finalPort)
    if (username.isNotBlank()) {
        builder.username(username)
        if (password.isNotBlank()) {
            builder.password(password)
        }
    }
    if (!proxyOnly) {
        if (sni.isNotBlank()) {
            builder.addQueryParameter("sni", sni)
        }
        if (certificates.isNotBlank()) {
            builder.addQueryParameter("cert", certificates)
        }
        if (extraHeaders.isNotBlank()) {
            builder.addQueryParameter("extra-headers", extraHeaders)
        }
        if (name.isNotBlank()) {
            builder.encodedFragment(name.urlSafe())
        }
        if (insecureConcurrency > 0) {
            builder.addQueryParameter("insecure-concurrency", "$insecureConcurrency")
        }
    }
    return builder.toLink(if (proxyOnly) proto else "naive+$proto", false)
}

fun NaiveBean.buildNaiveConfig(port: Int): String = JSONObject().apply {
    // process ipv6
    finalAddress = finalAddress.wrapIPV6Host()
    serverAddress = serverAddress.wrapIPV6Host()

    // process sni
    if (sni.isNotBlank()) {
        put("host-resolver-rules", "MAP $sni $finalAddress")
        finalAddress = sni
    } else {
        if (serverAddress.isIpAddress()) {
            // for naive, using IP as SNI name hardly happens
            // and host-resolver-rules cannot resolve the SNI problem
            // so do nothing
        } else {
            put("host-resolver-rules", "MAP $serverAddress $finalAddress")
            finalAddress = serverAddress
        }
    }

    put("listen", "socks://$LOCALHOST:$port")
    put("proxy", toUri(true))
    if (extraHeaders.isNotBlank()) {
        put("extra-headers", extraHeaders.split("\n").joinToString("\r\n"))
    }
    if (DataStore.logLevel > 0) {
        put("log", "")
    }
    if (insecureConcurrency > 0) {
        put("insecure-concurrency", insecureConcurrency)
    }
    if (noPostQuantum == true) {
        put("no-post-quantum", true)
    }
    if ((idleTimeout ?: 0) > 0) {
        put("idle-timeout", idleTimeout)
    }
    if ((tunnelTimeout ?: 0) > 0) {
        put("tunnel-timeout", tunnelTimeout)
    }
}.toStringPretty()

fun buildSingBoxOutboundNaiveBean(bean: NaiveBean): moe.matsuri.nb4a.SingBoxOptions.Outbound = moe.matsuri.nb4a.SingBoxOptions.Outbound().apply {
    type = "naive"
    _hack_config_map["server"] = bean.serverAddress
    _hack_config_map["server_port"] = bean.serverPort
    bean.username.blankAsNull()?.let { _hack_config_map["username"] = it }
    bean.password.blankAsNull()?.let { _hack_config_map["password"] = it }
    if (bean.proto == "quic") {
        _hack_config_map["quic"] = true
        bean.quicCongestionControl.blankAsNull()?.let { _hack_config_map["quic_congestion_control"] = it }
        bean.quicSessionReceiveWindow.blankAsNull()?.let { _hack_config_map["quic_session_receive_window"] = it }
    }
    bean.streamReceiveWindow.blankAsNull()?.let { _hack_config_map["stream_receive_window"] = it }
    if (bean.insecureConcurrency > 0) _hack_config_map["insecure_concurrency"] = bean.insecureConcurrency
    if (bean.sUoT == true) _hack_config_map["udp_over_tcp"] = true
    bean.extraHeaders.blankAsNull()?.let { raw ->
        val headers = linkedMapOf<String, String>()
        for (line in raw.lines()) {
            val idx = line.indexOf(':')
            if (idx > 0) {
                val k = line.substring(0, idx).trim()
                val v = line.substring(idx + 1).trim()
                if (k.isNotEmpty()) headers[k] = v
            }
        }
        if (headers.isNotEmpty()) _hack_config_map["extra_headers"] = headers
    }
    val tlsMap = mutableMapOf<String, Any>("enabled" to true)
    bean.sni.blankAsNull()?.let { tlsMap["server_name"] = it }
    bean.certificates.blankAsNull()?.let { tlsMap["certificate"] = it.lines() }
    _hack_config_map["tls"] = tlsMap
}
