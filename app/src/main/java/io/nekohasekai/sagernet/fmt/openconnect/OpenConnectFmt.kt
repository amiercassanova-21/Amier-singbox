package io.nekohasekai.sagernet.fmt.openconnect

import io.nekohasekai.sagernet.ktx.blankAsNull
import moe.matsuri.nb4a.SingBoxOptions
import moe.matsuri.nb4a.utils.listByLineOrComma

fun buildSingBoxEndpointOpenConnectBean(bean: OpenConnectBean): SingBoxOptions.SingBoxOption = SingBoxOptions.SingBoxOption().apply {
    _hack_config_map["type"] = "openconnect"
    val srv = bean.server.blankAsNull() ?: bean.serverAddress
    _hack_config_map["server"] = srv
    bean.flavor.blankAsNull()?.let { _hack_config_map["flavor"] = it }
    bean.username.blankAsNull()?.let { _hack_config_map["username"] = it }
    bean.password.blankAsNull()?.let { _hack_config_map["password"] = it }
    bean.authGroup.blankAsNull()?.let { _hack_config_map["auth_group"] = it }
    bean.reportedOS.blankAsNull()?.let { _hack_config_map["reported_os"] = it }
    bean.userAgent.blankAsNull()?.let { _hack_config_map["user_agent"] = it }
    bean.localHostname.blankAsNull()?.let { _hack_config_map["local_hostname"] = it }
    if (bean.allowInsecureCrypto == true) _hack_config_map["allow_insecure_crypto"] = true

    val tlsMap = mutableMapOf<String, Any>()
    if (bean.tlsInsecure == true) tlsMap["insecure"] = true
    bean.tlsServerName.blankAsNull()?.let { tlsMap["server_name"] = it }
    bean.tlsPeerFingerprint.blankAsNull()?.listByLineOrComma()?.takeIf { it.isNotEmpty() }?.let {
        tlsMap["peer_fingerprint"] = it
    }
    bean.certificateAuthority.blankAsNull()?.listByLineOrComma()?.takeIf { it.isNotEmpty() }?.let {
        tlsMap["certificate_authority"] = it
    }
    bean.clientCertificate.blankAsNull()?.let { tlsMap["client_certificate"] = listOf(it) }
    bean.clientKey.blankAsNull()?.let { tlsMap["client_key"] = listOf(it) }
    bean.clientKeyPassword.blankAsNull()?.let { tlsMap["client_key_password"] = it }
    bean.mcaCertificate.blankAsNull()?.let { tlsMap["mca_certificate"] = listOf(it) }
    bean.mcaKey.blankAsNull()?.let { tlsMap["mca_key"] = listOf(it) }
    bean.mcaKeyPassword.blankAsNull()?.let { tlsMap["mca_key_password"] = it }
    if (tlsMap.isNotEmpty()) {
        _hack_config_map["tls"] = tlsMap
    }
    bean.cookie.blankAsNull()?.let { _hack_config_map["cookie"] = it }
    bean.clientVersion.blankAsNull()?.let { _hack_config_map["version"] = it }
    if (!bean.tokenMode.isNullOrBlank() || !bean.tokenSecret.isNullOrBlank()) {
        val tokenMap = mutableMapOf<String, Any>()
        bean.tokenMode.blankAsNull()?.let { tokenMap["mode"] = it }
        bean.tokenSecret.blankAsNull()?.let { tokenMap["secret"] = it }
        bean.tokenPin.blankAsNull()?.let { tokenMap["pin"] = it }
        bean.tokenDeviceId.blankAsNull()?.let { tokenMap["device_id"] = it }
        if (tokenMap.isNotEmpty()) _hack_config_map["token"] = tokenMap
    }
    if (!bean.mobilePlatformVersion.isNullOrBlank() || !bean.mobileDeviceType.isNullOrBlank() || !bean.mobileDeviceUniqueId.isNullOrBlank()) {
        val mob = mutableMapOf<String, Any>()
        bean.mobilePlatformVersion.blankAsNull()?.let { mob["platform_version"] = it }
        bean.mobileDeviceType.blankAsNull()?.let { mob["device_type"] = it }
        bean.mobileDeviceUniqueId.blankAsNull()?.let { mob["device_unique_id"] = it }
        if (mob.isNotEmpty()) _hack_config_map["mobile"] = mob
    }
    bean.csdWrapperPath.blankAsNull()?.let { _hack_config_map["csd"] = mapOf("wrapper_path" to it) }
    bean.hipWrapperPath.blankAsNull()?.let { _hack_config_map["hip"] = mapOf("wrapper_path" to it) }
    bean.tnccWrapperPath.blankAsNull()?.let { _hack_config_map["tncc"] = mapOf("wrapper_path" to it) }
    bean.fortinetHostCheck.blankAsNull()?.let { _hack_config_map["fortinet_host_check"] = mapOf("hostcheck" to it) }
    if (bean.noUdp == true) _hack_config_map["no_udp"] = true
    if ((bean.dtlsLocalPort ?: 0) > 0) _hack_config_map["dtls_local_port"] = bean.dtlsLocalPort
    if (bean.compressionDisabled == true) _hack_config_map["compression_disabled"] = true
    bean.compressionMode.blankAsNull()?.let { _hack_config_map["compression_mode"] = it }
    if (bean.ipv6Disabled == true) _hack_config_map["ipv6_disabled"] = true
    if (bean.httpKeepAliveDisabled == true) _hack_config_map["http_keepalive_disabled"] = true
    if (bean.xmlPostDisabled == true) _hack_config_map["xml_post_disabled"] = true
    if (bean.externalAuthDisabled == true) _hack_config_map["external_auth_disabled"] = true
    if (bean.passwordAuthenticationDisabled == true) _hack_config_map["password_authentication_disabled"] = true
    if (bean.tcpKeepAliveEnabled == true) _hack_config_map["tcp_keep_alive_enabled"] = true
    if (bean.pfs == true) _hack_config_map["pfs"] = true
    if ((bean.mtu ?: 0) > 0) _hack_config_map["mtu"] = bean.mtu
    if ((bean.baseMtu ?: 0) > 0) _hack_config_map["base_mtu"] = bean.baseMtu
    bean.dpdInterval.blankAsNull()?.let { _hack_config_map["dpd_interval"] = it }
    bean.reconnectTimeout.blankAsNull()?.let { _hack_config_map["reconnect_timeout"] = it }
    bean.trojanInterval.blankAsNull()?.let { _hack_config_map["trojan_interval"] = it }
    if ((bean.queueLength ?: 0) > 0) _hack_config_map["queue_length"] = bean.queueLength
    bean.udpTimeout.blankAsNull()?.let { _hack_config_map["udp_timeout"] = it }
    bean.udpMapping.blankAsNull()?.let { _hack_config_map["udp_mapping"] = it }
    bean.udpFiltering.blankAsNull()?.let { _hack_config_map["udp_filtering"] = it }
    if ((bean.udpNatMax ?: 0) > 0) _hack_config_map["udp_nat_max"] = bean.udpNatMax
    if (bean.onDemand == true) _hack_config_map["on_demand"] = true
}
