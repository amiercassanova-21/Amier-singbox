package io.nekohasekai.sagernet.fmt.masque

import io.nekohasekai.sagernet.ktx.blankAsNull
import moe.matsuri.nb4a.SingBoxOptions
import moe.matsuri.nb4a.utils.listByLineOrComma

fun buildSingBoxEndpointMASQUEBean(bean: MASQUEBean): SingBoxOptions.SingBoxOption = SingBoxOptions.SingBoxOption().apply {
    _hack_config_map["type"] = "masque-client"
    _hack_config_map["server"] = bean.serverAddress
    _hack_config_map["server_port"] = bean.serverPort
    bean.username.blankAsNull()?.let { _hack_config_map["username"] = it }
    bean.password.blankAsNull()?.let { _hack_config_map["password"] = it }
    bean.path.blankAsNull()?.let { _hack_config_map["path"] = it }
    if ((bean.httpVersion ?: 0) in 1..3) _hack_config_map["version"] = bean.httpVersion
    if (bean.disableVersionFallback == true) _hack_config_map["disable_version_fallback"] = true
    if ((bean.mtu ?: 0) > 0) _hack_config_map["mtu"] = bean.mtu
    bean.headers.blankAsNull()?.let { raw ->
        val headerMap = linkedMapOf<String, MutableList<String>>()
        for (line in raw.lines()) {
            val idx = line.indexOf(':')
            if (idx > 0) {
                val k = line.substring(0, idx).trim()
                val v = line.substring(idx + 1).trim()
                if (k.isNotEmpty()) {
                    headerMap.getOrPut(k) { mutableListOf() }.add(v)
                }
            }
        }
        if (headerMap.isNotEmpty()) _hack_config_map["headers"] = headerMap
    }
    if (bean.enableTLS != false) {
        val tlsMap = mutableMapOf<String, Any>("enabled" to true)
        bean.sni.blankAsNull()?.let { tlsMap["server_name"] = it }
        if (bean.allowInsecure == true) tlsMap["insecure"] = true
        if (bean.disableSNI == true) tlsMap["disable_sni"] = true
        bean.alpn.blankAsNull()?.listByLineOrComma()?.takeIf { it.isNotEmpty() }?.let {
            tlsMap["alpn"] = it
        }
        bean.certificates.blankAsNull()?.let { tlsMap["certificate"] = it }
        bean.clientCert.blankAsNull()?.let { tlsMap["client_certificate"] = it.lines() }
        bean.clientKey.blankAsNull()?.let { tlsMap["client_key"] = it.lines() }
        bean.certPublicKeySha256.blankAsNull()?.listByLineOrComma()?.takeIf { it.isNotEmpty() }?.let {
            tlsMap["certificate_public_key_sha256"] = it
        }
        bean.utlsFingerprint.blankAsNull()?.let {
            tlsMap["utls"] = mapOf("enabled" to true, "fingerprint" to it)
        }
        if (bean.enableECH == true || !bean.echConfig.isNullOrBlank() || !bean.echQueryServerName.isNullOrBlank()) {
            val echMap = mutableMapOf<String, Any>("enabled" to true)
            bean.echConfig.blankAsNull()?.let {
                val cfg = if (it.contains("BEGIN ECH CONFIGS")) {
                    listOf(it)
                } else {
                    listOf("-----BEGIN ECH CONFIGS-----", it.trim(), "-----END ECH CONFIGS-----")
                }
                echMap["config"] = cfg
            }
            bean.echQueryServerName.blankAsNull()?.let { echMap["query_server_name"] = it }
            tlsMap["ech"] = echMap
        }
        if (bean.tlsFragment == true) {
            tlsMap["fragment"] = true
            bean.tlsFragmentFallbackDelay.blankAsNull()?.let { tlsMap["fragment_fallback_delay"] = it }
        }
        if (bean.tlsRecordFragment == true) tlsMap["record_fragment"] = true
        bean.tlsSpoof.blankAsNull()?.let {
            tlsMap["spoof"] = it
            bean.tlsSpoofMethod.blankAsNull()?.let { m -> tlsMap["spoof_method"] = m }
        }
        _hack_config_map["tls"] = tlsMap
    }
    bean.udpMapping.blankAsNull()?.let { _hack_config_map["udp_mapping"] = it }
    bean.udpFiltering.blankAsNull()?.let { _hack_config_map["udp_filtering"] = it }
    if ((bean.udpNatMax ?: 0) > 0) _hack_config_map["udp_nat_max"] = bean.udpNatMax
    if (bean.onDemand == true) _hack_config_map["on_demand"] = true
}
