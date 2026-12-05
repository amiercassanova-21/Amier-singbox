package io.nekohasekai.sagernet.fmt.trusttunnel

import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ktx.blankAsNull
import moe.matsuri.nb4a.SingBoxOptions
import moe.matsuri.nb4a.utils.listByLineOrComma
import okio.ByteString

fun parseTrustTunnel(link: String): TrustTunnelBean {
    val url = TrustTunnelLink.parse(link)
    val (host, port) = checkNotNull(splitHostPort(url.addresses.first()))
    return TrustTunnelBean().applyDefaultValues().apply {
        serverAddress = host
        serverPort = port
        serverName = url.customSni
        username = url.username
        password = url.password
        allowInsecure = url.skipVerification
        certificates = if (url.certificate.size > 0) certificateChainToPem(url.certificate) else ""
        quic = url.http3
        utlsFingerprint = url.tlsProfile.toUtlsFingerprint()
        name = url.name
    }
}

fun TrustTunnelBean.toUri(): String = TrustTunnelLink(
    hostname = serverName.ifEmpty { serverAddress },
    addresses = listOf(joinHostPort(serverAddress, serverPort)),
    customSni = serverName,
    username = username,
    password = password,
    skipVerification = allowInsecure == true,
    certificate = certificates.blankAsNull()?.let(::pemToCertificateChain) ?: ByteString.EMPTY,
    http3 = quic == true,
    tlsProfile = utlsFingerprint.toTlsProfile(),
    name = name ?: "",
).build()

fun buildSingBoxOutboundTrustTunnelBean(bean: TrustTunnelBean): SingBoxOptions.Outbound = SingBoxOptions.Outbound().apply {
    type = "trusttunnel"
    _hack_config_map["server"] = bean.serverAddress
    _hack_config_map["server_port"] = bean.serverPort
    _hack_config_map["username"] = bean.username
    _hack_config_map["password"] = bean.password
    if (bean.healthCheck == true) _hack_config_map["health_check"] = true
    if (bean.quic == true) {
        _hack_config_map["quic"] = true
        bean.quicCongestionControl.blankAsNull()?.let { _hack_config_map["quic_congestion_control"] = it }
    }

    val tlsMap = mutableMapOf<String, Any>("enabled" to true)
    bean.serverName.blankAsNull()?.let { tlsMap["server_name"] = it }
    if (bean.allowInsecure == true) tlsMap["insecure"] = true
    bean.alpn.blankAsNull()?.listByLineOrComma()?.takeIf { it.isNotEmpty() }?.let {
        tlsMap["alpn"] = it
    }
    bean.certificates.blankAsNull()?.let { tlsMap["certificate"] = it.lines() }
    bean.certificateSha256.blankAsNull()?.listByLineOrComma()?.takeIf { it.isNotEmpty() }?.let {
        tlsMap["certificate_sha256"] = it
    }
    bean.certPublicKeySha256.blankAsNull()?.listByLineOrComma()?.takeIf { it.isNotEmpty() }?.let {
        tlsMap["certificate_public_key_sha256"] = it
    }
    bean.clientCert.blankAsNull()?.listByLineOrComma()?.takeIf { it.isNotEmpty() }?.let {
        tlsMap["client_certificate"] = it
    }
    bean.clientKey.blankAsNull()?.listByLineOrComma()?.takeIf { it.isNotEmpty() }?.let {
        tlsMap["client_key"] = it
    }
    if (bean.quic != true) {
        if (bean.tlsFragment == true) {
            tlsMap["fragment"] = true
            bean.tlsFragmentFallbackDelay.blankAsNull()?.let { tlsMap["fragment_fallback_delay"] = it }
        } else if (bean.tlsRecordFragment == true) {
            tlsMap["record_fragment"] = true
        }
        bean.tlsSpoof.blankAsNull()?.let {
            tlsMap["spoof"] = it
            bean.tlsSpoofMethod.blankAsNull()?.let { m -> tlsMap["spoof_method"] = m }
        }
        bean.utlsFingerprint.blankAsNull()?.let {
            tlsMap["utls"] = mapOf("enabled" to true, "fingerprint" to it)
        }
    }
    if (bean.ech == true) {
        val echMap = mutableMapOf<String, Any>("enabled" to true)
        bean.echConfig.blankAsNull()?.let {
            echMap["config"] = if (it.contains("BEGIN ECH CONFIGS")) {
                it.lines()
            } else {
                listOf("-----BEGIN ECH CONFIGS-----", it.trim(), "-----END ECH CONFIGS-----")
            }
        }
        bean.echQueryServerName.blankAsNull()?.let { echMap["query_server_name"] = it }
        tlsMap["ech"] = echMap
    }
    _hack_config_map["tls"] = tlsMap
}

private fun TrustTunnelTlsProfile?.toUtlsFingerprint(): String = when (this) {
    TrustTunnelTlsProfile.CHROME, TrustTunnelTlsProfile.CHROME_CANARY -> "chrome"
    TrustTunnelTlsProfile.SAFARI -> "safari"
    TrustTunnelTlsProfile.FIREFOX -> "firefox"
    TrustTunnelTlsProfile.OKHTTP -> "android"
    TrustTunnelTlsProfile.OPENSSL, TrustTunnelTlsProfile.BORINGSSL, null -> ""
}

private fun String?.toTlsProfile(): TrustTunnelTlsProfile? = when (this) {
    "chrome" -> TrustTunnelTlsProfile.CHROME
    "safari" -> TrustTunnelTlsProfile.SAFARI
    "firefox" -> TrustTunnelTlsProfile.FIREFOX
    "android" -> TrustTunnelTlsProfile.OKHTTP
    else -> null
}
