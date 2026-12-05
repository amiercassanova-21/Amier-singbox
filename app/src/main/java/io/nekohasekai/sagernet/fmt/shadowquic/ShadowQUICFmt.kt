package io.nekohasekai.sagernet.fmt.shadowquic

import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.fmt.LOCALHOST
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ktx.blankAsNull
import io.nekohasekai.sagernet.ktx.linkBuilder
import io.nekohasekai.sagernet.ktx.toLink
import io.nekohasekai.sagernet.ktx.toStringPretty
import io.nekohasekai.sagernet.ktx.urlSafe
import io.nekohasekai.sagernet.ktx.wrapIPV6Host
import java.io.File
import moe.matsuri.nb4a.utils.listByLineOrComma
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.json.JSONArray
import org.json.JSONObject

private const val DEFAULT_SHARE_MTU = 1280

private fun parseDurationMs(raw: String): Long {
    val s = raw.trim()
    if (s.isEmpty()) return 0L
    s.toLongOrNull()?.let { return it }
    val regex = Regex("""(\d+(?:\.\d+)?)(ms|s|m|h)""")
    var total = 0.0
    for (match in regex.findAll(s)) {
        val value = match.groupValues[1].toDoubleOrNull() ?: continue
        total += when (match.groupValues[2]) {
            "ms" -> value
            "s" -> value * 1000.0
            "m" -> value * 60_000.0
            "h" -> value * 3_600_000.0
            else -> 0.0
        }
    }
    return total.toLong()
}

fun parseShadowQUIC(link: String): ShadowQUICBean {
    val normalized = when {
        link.startsWith("shadowquic://") -> link.replaceFirst("shadowquic://", "https://")
        link.startsWith("sq://") -> link.replaceFirst("sq://", "https://")
        else -> error("Invalid shadowquic link: $link")
    }
    val url = normalized.toHttpUrlOrNull() ?: error("Invalid shadowquic link: $link")
    return ShadowQUICBean().applyDefaultValues().apply {
        subProtocol = ShadowQUICBean.SUB_PROTOCOL_SHADOW_QUIC
        name = url.fragment.blankAsNull() ?: url.queryParameter("tag").orEmpty()
        username = url.username
        password = url.password
        serverAddress = url.host
        serverPort = url.port
        sni = url.queryParameter("sni").blankAsNull() ?: error("shadowquic sni is empty")
        val udpMode = url.queryParameter("udp_mode").blankAsNull()
            ?: url.queryParameter("udp_mod").blankAsNull()
        udpOverStream = when (udpMode) {
            "stream" -> true
            "datagram" -> false
            else -> true
        }
        url.queryParameter("congestion").blankAsNull()?.takeIf { it != "copa" }?.let {
            congestionControl = it
        }
        zeroRTT = url.queryParameter("zero_rtt").blankAsNull() != null
        val mtu = url.queryParameter("mtu").blankAsNull()?.toIntOrNull() ?: DEFAULT_SHARE_MTU
        initialMTU = mtu
        minimumMTU = mtu
        alpn = url.queryParameter("alpn").orEmpty()
        require(username.isNotBlank()) { "shadowquic username is empty" }
        require(password.isNotBlank()) { "shadowquic password is empty" }
        require(serverAddress.isNotBlank()) { "shadowquic server address is empty" }
    }
}

fun ShadowQUICBean.toUri(): String {
    if (subProtocol != ShadowQUICBean.SUB_PROTOCOL_SHADOW_QUIC) {
        error("SunnyQUIC does not support standard share links")
    }
    val builder = linkBuilder()
        .username(username)
        .password(password)
        .host(serverAddress)
        .port(serverPort)
        .addQueryParameter("sni", sni)
        .addQueryParameter("udp_mode", if (udpOverStream == true) "stream" else "datagram")
    if (zeroRTT == true) {
        builder.addQueryParameter("zero_rtt", "true")
    }
    congestionControl.blankAsNull()?.takeIf { it != ShadowQUICBean.CONGESTION_CONTROL_BRUTAL }?.let {
        builder.addQueryParameter("congestion", it)
    }
    if ((initialMTU ?: 0) > 0 && initialMTU == minimumMTU) {
        builder.addQueryParameter("mtu", initialMTU.toString())
    }
    alpn.blankAsNull()?.listByLineOrComma()?.takeIf { it.isNotEmpty() }?.let { alpns ->
        builder.addQueryParameter("alpn", alpns.joinToString(",") { it.trim() })
    }
    if (!name.isNullOrBlank()) {
        builder.encodedFragment(name.urlSafe())
    }
    return builder.toLink("sq", false)
}

fun ShadowQUICBean.buildShadowQUICConfig(
    port: Int,
    cacheFile: ((type: String) -> File)? = null,
): String {
    val isSunny = subProtocol == ShadowQUICBean.SUB_PROTOCOL_SUNNY_QUIC
    val paths = if (isSunny) {
        extraPaths.lines().map { it.trim() }.filter { it.isNotEmpty() }.takeIf { it.isNotEmpty() }
    } else {
        null
    }
    val certPath = if (isSunny) {
        cacheFile?.let { mkFile ->
            certificates.blankAsNull()?.let { certs ->
                val f = mkFile("cert.pem")
                f.writeText(certs)
                f.absolutePath
            }
        }
    } else {
        null
    }

    return JSONObject().apply {
        put(
            "inbound",
            JSONObject().apply {
                put("type", "socks")
                put("bind-addr", "$LOCALHOST:$port")
            },
        )
        put(
            "outbound",
            JSONObject().apply {
                put("type", if (isSunny) "sunnyquic" else "shadowquic")
                put("addr", "${finalAddress.wrapIPV6Host()}:$finalPort")
                if (!isSunny && !hopInterval.isNullOrBlank()) {
                    val intervalMs = parseDurationMs(hopInterval)
                    if (intervalMs > 0) {
                        put(
                            "port-hopping",
                            JSONObject().apply {
                                put("enable", true)
                                put("interval", intervalMs)
                                hopIntervalJitter.blankAsNull()?.let { j ->
                                    val jitterMs = parseDurationMs(j)
                                    if (jitterMs > 0) put("interval-jitter", jitterMs)
                                }
                            },
                        )
                    }
                }
                put("username", username)
                put("password", password)
                put("server-name", sni.blankAsNull() ?: serverAddress)
                alpn.blankAsNull()?.listByLineOrComma()?.takeIf { it.isNotEmpty() }?.let { alpns ->
                    put("alpn", JSONArray().apply { alpns.forEach { put(it) } })
                }
                if ((initialMTU ?: 0) > 0) put("initial-mtu", initialMTU)
                if ((minimumMTU ?: 0) > 0) put("min-mtu", minimumMTU)
                if (congestionControl == ShadowQUICBean.CONGESTION_CONTROL_BRUTAL) {
                    put(
                        "congestion-control",
                        JSONObject().apply {
                            put(
                                "brutal",
                                JSONObject().apply {
                                    val upMbps = DataStore.uploadSpeed
                                    if (upMbps > 0) put("bandwidth", upMbps.toLong() * 1_000_000L)
                                },
                            )
                        },
                    )
                } else {
                    congestionControl.blankAsNull()?.let { put("congestion-control", it) }
                }
                if ((keepAliveInterval ?: 0) > 0) put("keep-alive-interval", keepAliveInterval)
                paths?.let { list ->
                    put("extra-paths", JSONArray().apply { list.forEach { put(it) } })
                    val mp = (maxPaths ?: 0).coerceIn(0, list.size)
                    if (mp > 0) put("max-path-num", mp)
                }
                certPath?.let { put("cert-path", it) }
                if (zeroRTT == true) put("zero-rtt", true)
                if (udpOverStream == true) put("over-stream", true)
                if (mtuDiscovery == true) {
                    put("mtu-discovery", true)
                    if (!isSunny && blackholeDetection == true) {
                        put("blackhole-detection", true)
                    }
                }
                put("gso", gso == true)
                put("protect-path", "protect_path")
            },
        )
        put(
            "log-level",
            when (DataStore.logLevel) {
                0, 1, 2 -> "error"
                3 -> "warn"
                4 -> "info"
                5 -> "debug"
                else -> "trace"
            },
        )
    }.toStringPretty()
}
