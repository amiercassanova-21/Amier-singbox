package io.nekohasekai.sagernet.fmt.xray

import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import io.nekohasekai.sagernet.IPv6Mode
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.ProxyEntity
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.LOCALHOST
import io.nekohasekai.sagernet.fmt.direct.DirectBean
import io.nekohasekai.sagernet.fmt.http.HttpBean
import io.nekohasekai.sagernet.fmt.hysteria.HysteriaBean
import io.nekohasekai.sagernet.fmt.masque.MASQUEBean
import io.nekohasekai.sagernet.fmt.shadowsocks.ShadowsocksBean
import io.nekohasekai.sagernet.fmt.socks.SOCKSBean
import io.nekohasekai.sagernet.fmt.trojan.TrojanBean
import io.nekohasekai.sagernet.fmt.v2ray.StandardV2RayBean
import io.nekohasekai.sagernet.fmt.v2ray.VMessBean
import io.nekohasekai.sagernet.fmt.wireguard.WireGuardBean
import io.nekohasekai.sagernet.ktx.isIpAddress
import io.nekohasekai.sagernet.ktx.wrapIPV6Host
import moe.matsuri.nb4a.plugin.Plugins

/**
 * Xray-core JSON configuration builder mirroring v2rayNG (CoreOutboundBuilder + CoreConfigManager)
 * so all supported MeowBox protocols can run via the bundled/external Xray-core plugin (`libxray.so`).
 */
object XrayConfigBuilder {

    const val PLUGIN_ID = "xray-plugin"

    private val prettyGson = GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create()

    fun isXrayPluginInstalled(): Boolean = runCatching {
        Plugins.getPluginExternal(PLUGIN_ID) != null
    }.getOrDefault(false)

    fun isAnyProtocolUsingXray(): Boolean =
        DataStore.providerVless == 1 ||
            DataStore.providerVmess == 1 ||
            DataStore.providerTrojan == 1 ||
            DataStore.providerShadowsocks == 1 ||
            DataStore.providerSocks == 1 ||
            DataStore.providerHttp == 1 ||
            DataStore.providerWireguard == 1 ||
            DataStore.providerHysteria2 == 2 ||
            DataStore.providerMasque == 1

    fun isBeanProtocolUsingXray(bean: AbstractBean): Boolean = when (bean) {
        is VMessBean -> if (bean.isVLESS) DataStore.providerVless == 1 else DataStore.providerVmess == 1
        is TrojanBean -> DataStore.providerTrojan == 1
        is ShadowsocksBean -> DataStore.providerShadowsocks == 1
        is SOCKSBean -> DataStore.providerSocks == 1
        is HttpBean -> DataStore.providerHttp == 1
        is WireGuardBean -> DataStore.providerWireguard == 1
        is HysteriaBean -> bean.protocolVersion == 2 && DataStore.providerHysteria2 == 2
        is MASQUEBean -> DataStore.providerMasque == 1
        else -> false
    }

    /**
     * Protocols natively supported by Xray-core (matching v2rayNG's CoreOutboundBuilder).
     */
    fun isProtocolSupported(entity: ProxyEntity): Boolean = when (entity.type) {
        ProxyEntity.TYPE_VMESS,
        ProxyEntity.TYPE_TROJAN,
        ProxyEntity.TYPE_SS,
        ProxyEntity.TYPE_SOCKS,
        ProxyEntity.TYPE_HTTP,
        ProxyEntity.TYPE_WG,
        ProxyEntity.TYPE_MASQUE,
        ProxyEntity.TYPE_DIRECT,
        -> true

        ProxyEntity.TYPE_HYSTERIA -> entity.hysteriaBean?.protocolVersion == 2
        else -> false
    }

    /**
     * Returns true when this profile requires Xray-core because of Xray-exclusive features
     * (e.g. XHTTP/SplitHTTP, mKCP, VLESS ML-KEM encryption, or custom finalMask).
     */
    fun requiresXrayPlugin(entity: ProxyEntity): Boolean {
        val bean = runCatching { entity.requireBean() }.getOrNull() ?: return false
        if (bean is StandardV2RayBean) {
            val t = bean.type?.lowercase().orEmpty()
            if (t == "xhttp" || t == "splithttp" || t == "kcp" || t == "xdrive") return true
            if (bean.isVLESS && !bean.vlessEncryption.isNullOrBlank() && bean.vlessEncryption != "none") return true
            if (!bean.finalMask.isNullOrBlank()) return true
        }
        return false
    }

    /**
     * Determines whether a ProxyEntity should be routed through the Xray plugin.
     */
    fun shouldUseXrayPlugin(entity: ProxyEntity): Boolean {
        if (!isProtocolSupported(entity)) return false
        if (requiresXrayPlugin(entity)) return true
        return when (entity.type) {
            ProxyEntity.TYPE_VMESS -> if (entity.vmessBean?.isVLESS == true) {
                DataStore.providerVless == 1
            } else {
                DataStore.providerVmess == 1
            }
            ProxyEntity.TYPE_TROJAN -> DataStore.providerTrojan == 1
            ProxyEntity.TYPE_SS -> DataStore.providerShadowsocks == 1
            ProxyEntity.TYPE_SOCKS -> DataStore.providerSocks == 1
            ProxyEntity.TYPE_HTTP -> DataStore.providerHttp == 1
            ProxyEntity.TYPE_WG -> DataStore.providerWireguard == 1
            ProxyEntity.TYPE_HYSTERIA -> entity.hysteriaBean?.protocolVersion == 2 && DataStore.providerHysteria2 == 2
            ProxyEntity.TYPE_MASQUE -> DataStore.providerMasque == 1
            else -> false
        }
    }

    fun protocolKeyOf(entity: ProxyEntity): String? = when (entity.type) {
        ProxyEntity.TYPE_VMESS -> if (entity.vmessBean?.isVLESS == true) "vless" else "vmess"
        ProxyEntity.TYPE_TROJAN -> "trojan"
        ProxyEntity.TYPE_SS -> "shadowsocks"
        ProxyEntity.TYPE_SOCKS -> "socks"
        ProxyEntity.TYPE_HTTP -> "http"
        ProxyEntity.TYPE_WG -> "wireguard"
        ProxyEntity.TYPE_HYSTERIA -> if (entity.hysteriaBean?.protocolVersion == 2) "hysteria2" else null
        ProxyEntity.TYPE_MASQUE -> "masque"
        ProxyEntity.TYPE_DIRECT -> "direct"
        else -> null
    }

    /**
     * Builds a complete Xray-core JSON configuration with a local SOCKS5 inbound on [localPort]
     * bridged from sing-box and an outbound built from [bean].
     */
    fun buildConfig(bean: AbstractBean, localPort: Int): String {
        val root = JsonObject()

        // 1. Log (matching v2rayNG PREF_LOGLEVEL)
        root.add(
            "log",
            JsonObject().apply {
                addProperty(
                    "loglevel",
                    when (DataStore.logLevel) {
                        0, 1 -> "none"
                        2 -> "error"
                        3, 4 -> "warning"
                        else -> "debug"
                    },
                )
            },
        )

        // 1b. Policy (matching v2rayNG v2ray_config.json to prevent premature UDP/TCP idle closes)
        root.add(
            "policy",
            JsonObject().apply {
                add(
                    "levels",
                    JsonObject().apply {
                        add(
                            "8",
                            JsonObject().apply {
                                addProperty("handshake", 4)
                                addProperty("connIdle", 300)
                                addProperty("uplinkOnly", 1)
                                addProperty("downlinkOnly", 1)
                            },
                        )
                    },
                )
            },
        )

        // 2. Local SOCKS5 inbound bridged from sing-box
        val inbounds = JsonArray()
        val socksInbound = JsonObject().apply {
            addProperty("tag", "socks-in")
            addProperty("listen", LOCALHOST)
            addProperty("port", localPort)
            addProperty("protocol", "socks")
            add(
                "settings",
                JsonObject().apply {
                    addProperty("auth", "noauth")
                    addProperty("udp", true)
                    addProperty("userLevel", 8)
                },
            )
            add(
                "sniffing",
                JsonObject().apply {
                    addProperty("enabled", DataStore.trafficSniffing > 0)
                    add(
                        "destOverride",
                        JsonArray().apply {
                            add("http")
                            add("tls")
                            add("quic")
                        },
                    )
                    addProperty("routeOnly", DataStore.trafficSniffing == 1)
                },
            )
        }
        inbounds.add(socksInbound)
        root.add("inbounds", inbounds)

        // 3. Outbounds
        val outbounds = JsonArray()
        val proxyOutbound = buildOutbound(bean)
        outbounds.add(proxyOutbound)
        outbounds.add(
            JsonObject().apply {
                addProperty("tag", "direct")
                addProperty("protocol", "freedom")
            },
        )
        root.add("outbounds", outbounds)

        // 4. Routing (matching v2rayNG domainStrategy)
        val domainStrategy = if (DataStore.resolveDestination) "IPIfNonMatch" else "AsIs"
        root.add(
            "routing",
            JsonObject().apply {
                addProperty("domainStrategy", domainStrategy)
            },
        )

        return prettyGson.toJson(root)
    }

    /**
     * Exports a standalone v2rayNG-compatible Xray-core JSON configuration using the real
     * serverAddress/serverPort (no sing-box localhost mapping).
     */
    fun exportV2rayNGConfig(entity: ProxyEntity): String {
        val bean = entity.requireBean().clone()
        bean.finalAddress = bean.serverAddress
        bean.finalPort = bean.serverPort ?: 443

        val root = JsonObject()
        root.addProperty("remarks", entity.displayName())
        root.add(
            "log",
            JsonObject().apply {
                addProperty(
                    "loglevel",
                    when (DataStore.logLevel) {
                        0, 1 -> "none"
                        2 -> "error"
                        3, 4 -> "warning"
                        else -> "debug"
                    },
                )
            },
        )
        root.add("stats", JsonObject())
        root.add(
            "policy",
            JsonObject().apply {
                add(
                    "levels",
                    JsonObject().apply {
                        add(
                            "8",
                            JsonObject().apply {
                                addProperty("handshake", 4)
                                addProperty("connIdle", 300)
                                addProperty("uplinkOnly", 1)
                                addProperty("downlinkOnly", 1)
                            },
                        )
                    },
                )
                add(
                    "system",
                    JsonObject().apply {
                        addProperty("statsOutboundUplink", true)
                        addProperty("statsOutboundDownlink", true)
                    },
                )
            },
        )
        root.add(
            "inbounds",
            JsonArray().apply {
                add(
                    JsonObject().apply {
                        addProperty("tag", "socks")
                        addProperty("listen", LOCALHOST)
                        addProperty("port", 10808)
                        addProperty("protocol", "socks")
                        add(
                            "settings",
                            JsonObject().apply {
                                addProperty("auth", "noauth")
                                addProperty("udp", true)
                                addProperty("userLevel", 8)
                            },
                        )
                        add(
                            "sniffing",
                            JsonObject().apply {
                                addProperty("enabled", DataStore.trafficSniffing > 0)
                                add("destOverride", JsonArray().apply { add("http"); add("tls"); add("quic") })
                                addProperty("routeOnly", DataStore.trafficSniffing == 1)
                            },
                        )
                    },
                )
            },
        )
        root.add(
            "outbounds",
            JsonArray().apply {
                add(buildOutbound(bean))
                add(
                    JsonObject().apply {
                        addProperty("tag", "direct")
                        addProperty("protocol", "freedom")
                    },
                )
                add(
                    JsonObject().apply {
                        addProperty("tag", "block")
                        addProperty("protocol", "blackhole")
                    },
                )
            },
        )
        root.add(
            "routing",
            JsonObject().apply {
                addProperty("domainStrategy", if (DataStore.resolveDestination) "IPIfNonMatch" else "AsIs")
                add("rules", JsonArray())
            },
        )
        return prettyGson.toJson(root)
    }

    private fun targetAddress(bean: AbstractBean): String = bean.finalAddress?.takeIf { it.isNotBlank() } ?: bean.serverAddress.orEmpty()

    private fun targetPort(bean: AbstractBean): Int = if (bean.finalPort > 0) bean.finalPort else (bean.serverPort ?: 443)

    private fun buildOutbound(bean: AbstractBean): JsonObject {
        val outbound = when (bean) {
            is VMessBean -> if (bean.isVLESS) buildVlessOutbound(bean) else buildVmessOutbound(bean)
            is TrojanBean -> buildTrojanOutbound(bean)
            is ShadowsocksBean -> buildShadowsocksOutbound(bean)
            is SOCKSBean -> buildSocksOutbound(bean)
            is HttpBean -> buildHttpOutbound(bean)
            is WireGuardBean -> buildWireGuardOutbound(bean)
            is HysteriaBean -> buildHysteria2Outbound(bean)
            is MASQUEBean -> buildMasqueOutbound(bean)
            is DirectBean -> JsonObject().apply {
                addProperty("protocol", "freedom")
            }

            else -> throw IllegalArgumentException("Unsupported Xray protocol: ${bean.javaClass.simpleName}")
        }
        outbound.addProperty("tag", "proxy")
        applyGlobalMuxSettings(outbound, bean)
        applySockoptDomainStrategy(outbound)
        return outbound
    }

    private fun buildVmessOutbound(bean: VMessBean): JsonObject {
        val out = JsonObject()
        out.addProperty("protocol", "vmess")
        val settings = JsonObject().apply {
            addProperty("address", targetAddress(bean))
            addProperty("port", targetPort(bean))
            addProperty("id", bean.uuid.orEmpty())
            addProperty("security", bean.encryption?.takeIf { it.isNotBlank() } ?: "auto")
            addProperty("level", 8)
        }
        out.add("settings", settings)
        val stream = JsonObject()
        val sniExt = populateStandardTransport(stream, bean)
        populateStandardTls(stream, bean, sniExt)
        out.add("streamSettings", stream)
        return out
    }

    private fun buildVlessOutbound(bean: VMessBean): JsonObject {
        val out = JsonObject()
        out.addProperty("protocol", "vless")
        val vlessEnc = bean.vlessEncryption?.trim()?.takeIf { it.isNotEmpty() } ?: "none"
        val flow = bean.encryption?.trim()?.takeIf { it.isNotEmpty() && it != "none" }
        val settings = JsonObject().apply {
            addProperty("address", targetAddress(bean))
            addProperty("port", targetPort(bean))
            addProperty("id", bean.uuid.orEmpty())
            addProperty("encryption", vlessEnc)
            if (!flow.isNullOrEmpty()) {
                addProperty("flow", flow)
            }
            addProperty("level", 8)
        }
        out.add("settings", settings)
        val stream = JsonObject()
        val sniExt = populateStandardTransport(stream, bean)
        populateStandardTls(stream, bean, sniExt)
        out.add("streamSettings", stream)
        return out
    }

    private fun buildTrojanOutbound(bean: TrojanBean): JsonObject {
        val out = JsonObject()
        out.addProperty("protocol", "trojan")
        val settings = JsonObject().apply {
            addProperty("address", targetAddress(bean))
            addProperty("port", targetPort(bean))
            addProperty("password", bean.password.orEmpty())
            addProperty("level", 8)
        }
        out.add("settings", settings)
        val stream = JsonObject()
        val sniExt = populateStandardTransport(stream, bean)
        populateStandardTls(stream, bean, sniExt)
        out.add("streamSettings", stream)
        return out
    }

    private fun buildShadowsocksOutbound(bean: ShadowsocksBean): JsonObject {
        val out = JsonObject()
        out.addProperty("protocol", "shadowsocks")
        val settings = JsonObject().apply {
            addProperty("address", targetAddress(bean))
            addProperty("port", targetPort(bean))
            addProperty("password", bean.password.orEmpty())
            addProperty("method", bean.method?.takeIf { it.isNotBlank() } ?: "aes-256-gcm")
            addProperty("level", 8)
        }
        out.add("settings", settings)
        val stream = JsonObject()
        val adapter = VMessBean().apply {
            serverAddress = bean.serverAddress
            serverPort = bean.serverPort
            type = bean.type?.takeIf { it.isNotBlank() } ?: "tcp"
            headerType = bean.headerType.orEmpty()
            host = bean.host.orEmpty()
            path = bean.path.orEmpty()
            xhttpMode = bean.xhttpMode.orEmpty()
            xhttpExtra = bean.xhttpExtra.orEmpty()
            kcpMtu = bean.kcpMtu ?: 0
            kcpTti = bean.kcpTti ?: 0
            grpcMode = bean.grpcMode.orEmpty()
            xdriveService = bean.xdriveService.orEmpty()
            xdriveSecrets = bean.xdriveSecrets.orEmpty()
            xdriveExtra = bean.xdriveExtra.orEmpty()
            finalMask = bean.finalMask.orEmpty()
            security = bean.security?.takeIf { it.isNotBlank() } ?: "none"
            sni = bean.sni.orEmpty()
            alpn = bean.alpn.orEmpty()
            utlsFingerprint = bean.utlsFingerprint.orEmpty()
            allowInsecure = bean.allowInsecure == true
            enableECH = !bean.echConfig.isNullOrBlank()
            echConfig = bean.echConfig.orEmpty()
            verifyPeerCertByName = bean.verifyPeerCertByName.orEmpty()
            certificateSha256 = bean.certificateSha256.orEmpty()
            realityPubKey = bean.realityPubKey.orEmpty()
            realityShortId = bean.realityShortId.orEmpty()
            realitySpiderX = bean.realitySpiderX.orEmpty()
            mldsa65Verify = bean.mldsa65Verify.orEmpty()
            tlsFragment = bean.tlsFragment == true
            xrayFragmentPackets = bean.xrayFragmentPackets.orEmpty()
            xrayFragmentLength = bean.xrayFragmentLength.orEmpty()
            xrayFragmentInterval = bean.xrayFragmentInterval.orEmpty()
            xrayFragmentMaxSplit = bean.xrayFragmentMaxSplit.orEmpty()
        }
        val sniExt = populateStandardTransport(stream, adapter)
        populateStandardTls(stream, adapter, sniExt)
        out.add("streamSettings", stream)
        return out
    }

    private fun buildSocksOutbound(bean: SOCKSBean): JsonObject {
        val out = JsonObject()
        out.addProperty("protocol", "socks")
        val settings = JsonObject().apply {
            addProperty("address", targetAddress(bean))
            addProperty("port", targetPort(bean))
            addProperty("level", 8)
            if (!bean.username.isNullOrBlank()) {
                addProperty("user", bean.username)
                addProperty("pass", bean.password.orEmpty())
            }
        }
        out.add("settings", settings)
        return out
    }

    private fun buildHttpOutbound(bean: HttpBean): JsonObject {
        val out = JsonObject()
        out.addProperty("protocol", "http")
        val settings = JsonObject().apply {
            addProperty("address", targetAddress(bean))
            addProperty("port", targetPort(bean))
            addProperty("level", 8)
            if (!bean.username.isNullOrBlank()) {
                addProperty("user", bean.username)
                addProperty("pass", bean.password.orEmpty())
            }
        }
        out.add("settings", settings)
        if (bean.security == "tls") {
            val stream = JsonObject().apply {
                addProperty("network", "tcp")
            }
            populateStandardTls(stream, bean, null)
            out.add("streamSettings", stream)
        }
        return out
    }

    private fun buildWireGuardOutbound(bean: WireGuardBean): JsonObject {
        val out = JsonObject()
        out.addProperty("protocol", "wireguard")

        val ipv6Enabled = DataStore.ipv6Mode != IPv6Mode.DISABLE
        val rawAddresses = bean.localAddress
            ?.split("\n", ",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.ifEmpty { null }
            ?: listOf("172.16.0.2/32", "2606:4700:110:8f81:d551:a0:532e:a2b3/128")
        val addresses = if (ipv6Enabled) {
            rawAddresses
        } else {
            rawAddresses.filter { !it.contains(":") }.ifEmpty { listOf("172.16.0.2/32") }
        }

        val endpointHost = targetAddress(bean).wrapIPV6Host()
        val peer = JsonObject().apply {
            addProperty("publicKey", bean.peerPublicKey.orEmpty())
            bean.peerPreSharedKey?.takeIf { it.isNotBlank() }?.let {
                addProperty("preSharedKey", it)
            }
            addProperty("endpoint", "$endpointHost:${targetPort(bean)}")
            bean.persistentKeepaliveInterval?.takeIf { it > 0 }?.let {
                addProperty("keepAlive", it)
            }
        }

        val settings = JsonObject().apply {
            addProperty("secretKey", bean.privateKey.orEmpty())
            add("address", JsonArray().apply { addresses.forEach { add(it) } })
            add("peers", JsonArray().apply { add(peer) })
            addProperty("mtu", bean.mtu?.takeIf { it > 0 } ?: 1420)
            val reserved = bean.reserved
                ?.split(",")
                ?.mapNotNull { it.trim().toIntOrNull() }
                ?.takeIf { it.isNotEmpty() }
            if (reserved != null) {
                add("reserved", JsonArray().apply { reserved.forEach { add(it) } })
            }
            val defaultDns = listOf("1.1.1.1", "1.0.0.1", "2606:4700:4700::1111", "2606:4700:4700::1001")
            val rawDns = bean.remoteDNS?.split(",", "\n")?.map { it.trim() }?.filter { it.isNotEmpty() }?.ifEmpty { null } ?: defaultDns
            val remoteDns = if (ipv6Enabled) rawDns else rawDns.filter { !it.contains(":") }.ifEmpty { listOf("1.1.1.1", "1.0.0.1") }
            add("remoteDNS", JsonArray().apply { remoteDns.forEach { add(it) } })
        }
        out.add("settings", settings)
        bean.finalMask?.trim()?.takeIf { it.isNotEmpty() }?.let { rawMask ->
            parseJsonElementSafe(rawMask)?.let { parsed ->
                out.add("streamSettings", JsonObject().apply { add("finalmask", parsed) })
            }
        }
        return out
    }

    private fun buildHysteria2Outbound(bean: HysteriaBean): JsonObject {
        val out = JsonObject()
        out.addProperty("protocol", "hysteria")
        val settings = JsonObject().apply {
            addProperty("version", 2)
            addProperty("address", targetAddress(bean))
            addProperty("port", targetPort(bean))
        }
        out.add("settings", settings)

        val stream = JsonObject().apply {
            addProperty("network", "hysteria")
            add(
                "hysteriaSettings",
                JsonObject().apply {
                    addProperty("version", 2)
                    addProperty("auth", bean.authPayload.orEmpty())
                },
            )
            addProperty("security", "tls")
            val sni = bean.sni?.takeIf { it.isNotBlank() }
                ?: bean.serverAddress?.takeIf { !it.isIpAddress() }
            val alpnList = bean.alpn
                ?.split("\n", ",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.ifEmpty { null }
                ?: listOf("h3")
            val pinnedSha = bean.certificateSha256?.takeIf { it.isNotBlank() }
            val allowInsecure = (bean.allowInsecure == true || DataStore.globalAllowInsecure) && pinnedSha.isNullOrBlank()
            add(
                "tlsSettings",
                JsonObject().apply {
                    addProperty("allowInsecure", allowInsecure)
                    if (!sni.isNullOrBlank()) addProperty("serverName", sni)
                    add("alpn", JsonArray().apply { alpnList.forEach { add(it) } })
                    if (bean.enableECH == true && !bean.echConfig.isNullOrBlank()) {
                        addProperty("echConfigList", bean.echConfig)
                    }
                    if (!pinnedSha.isNullOrBlank()) {
                        addProperty("pinnedPeerCertSha256", pinnedSha)
                    }
                },
            )

            // FinalMask: quicParams + salamander obfs + udphop port hopping (matching v2rayNG)
            val udpMasks = JsonArray()
            if (!bean.obfuscation.isNullOrBlank() && !bean.obfsType.equals("none", ignoreCase = true)) {
                udpMasks.add(
                    JsonObject().apply {
                        addProperty("type", "salamander")
                        add(
                            "settings",
                            JsonObject().apply {
                                addProperty("password", bean.obfuscation)
                                if (bean.obfsType.equals("gecko", ignoreCase = true) ||
                                    (bean.obfsMinPacketSize ?: 0) > 0 || (bean.obfsMaxPacketSize ?: 0) > 0
                                ) {
                                    val minP = bean.obfsMinPacketSize?.takeIf { it > 0 } ?: 512
                                    val maxP = bean.obfsMaxPacketSize?.takeIf { it > 0 } ?: 1200
                                    addProperty("packetSize", "$minP-$maxP")
                                }
                            },
                        )
                    },
                )
            }
            val portHopping = bean.serverPorts?.trim()?.takeIf { it.contains("-") || it.contains(",") }
            if (!portHopping.isNullOrBlank()) {
                val rawInterval = bean.hopInterval?.takeIf { it >= 5 }?.toString() ?: "30"
                udpMasks.add(
                    JsonObject().apply {
                        addProperty("type", "udphop")
                        add(
                            "settings",
                            JsonObject().apply {
                                addProperty("mode", "intervallocal,intervalremote")
                                addProperty("interval", rawInterval)
                                addProperty("remotePorts", portHopping)
                            },
                        )
                    },
                )
            }

            val upMbps = bean.uploadMbps?.takeIf { it > 0 } ?: DataStore.uploadSpeed.takeIf { it > 0 }
            val downMbps = bean.downloadMbps?.takeIf { it > 0 } ?: DataStore.downloadSpeed.takeIf { it > 0 }
            val quicParams = JsonObject().apply {
                if (upMbps != null) addProperty("brutalUp", "${upMbps}mbps")
                if (downMbps != null) addProperty("brutalDown", "${downMbps}mbps")
                if (upMbps != null || downMbps != null) addProperty("congestion", "brutal")
            }

            val finalMask = JsonObject().apply {
                if (udpMasks.size() > 0) add("udp", udpMasks)
                if (quicParams.size() > 0) add("quicParams", quicParams)
            }
            if (finalMask.size() > 0) {
                add("finalmask", finalMask)
            }
            bean.finalMask?.trim()?.takeIf { it.isNotEmpty() }?.let { rawMask ->
                parseJsonElementSafe(rawMask)?.let { add("finalmask", it) }
            }
        }
        out.add("streamSettings", stream)
        return out
    }

    private fun buildMasqueOutbound(bean: MASQUEBean): JsonObject {
        val out = JsonObject()
        out.addProperty("protocol", "masque")
        val ipv6Enabled = DataStore.ipv6Mode != IPv6Mode.DISABLE
        val defaultDns = listOf("1.1.1.1", "1.0.0.1", "2606:4700:4700::1111", "2606:4700:4700::1001")
        val rawDns = bean.remoteDNS?.split(",", "\n")?.map { it.trim() }?.filter { it.isNotEmpty() }?.ifEmpty { null } ?: defaultDns
        val remoteDns = if (ipv6Enabled) rawDns else rawDns.filter { !it.contains(":") }.ifEmpty { listOf("1.1.1.1", "1.0.0.1") }

        val settings = JsonObject().apply {
            addProperty("address", targetAddress(bean))
            addProperty("port", targetPort(bean))
            bean.mtu?.takeIf { it > 0 }?.let { addProperty("mtu", it) }
            bean.password?.trim()?.takeIf { it.isNotEmpty() }?.let { addProperty("pass", it) }
            add("remoteDNS", JsonArray().apply { remoteDns.forEach { add(it) } })
        }
        out.add("settings", settings)

        val stream = JsonObject().apply {
            addProperty("network", "masque")
            val reqHost = bean.requestHost?.trim()?.takeIf { it.isNotEmpty() }
                ?: bean.sni?.trim()?.takeIf { it.isNotEmpty() }
            val masqueSettings = JsonObject().apply {
                if (!reqHost.isNullOrBlank()) addProperty("host", reqHost)
                bean.path?.takeIf { it.isNotBlank() }?.let { addProperty("path", it) }
                if (!bean.headers.isNullOrBlank()) {
                    parseJsonObjectSafe(bean.headers)?.let { add("headers", it) }
                }
                if (!bean.warpPrivateKey.isNullOrBlank() || !bean.warpPublicKey.isNullOrBlank()) {
                    val rawAddrs = bean.localAddress?.split(",", "\n")?.map { it.trim() }?.filter { it.isNotEmpty() }?.ifEmpty { null }
                        ?: listOf("172.16.0.2/32", "2606:4700:110:8a36::2/128")
                    val addrs = if (ipv6Enabled) rawAddrs else rawAddrs.filter { !it.contains(":") }.ifEmpty { listOf("172.16.0.2/32") }
                    add(
                        "warp",
                        JsonObject().apply {
                            addProperty("privateKey", bean.warpPrivateKey.orEmpty())
                            addProperty("publicKey", bean.warpPublicKey.orEmpty())
                            add("address", JsonArray().apply { addrs.forEach { add(it) } })
                        },
                    )
                }
            }
            add("masqueSettings", masqueSettings)
            addProperty("security", "tls")
            val sni = bean.sni?.takeIf { it.isNotBlank() }
                ?: bean.serverAddress?.takeIf { !it.isIpAddress() }
            val alpnList = bean.alpn
                ?.split("\n", ",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.ifEmpty { null }
                ?: listOf("h3")
            add(
                "tlsSettings",
                JsonObject().apply {
                    val pinnedSha = bean.certificateSha256?.trim()?.takeIf { it.isNotEmpty() }
                    addProperty("allowInsecure", (bean.allowInsecure == true || DataStore.globalAllowInsecure) && pinnedSha.isNullOrEmpty())
                    if (!sni.isNullOrBlank()) addProperty("serverName", sni)
                    add("alpn", JsonArray().apply { alpnList.forEach { add(it) } })
                    bean.verifyPeerCertByName?.trim()?.takeIf { it.isNotEmpty() }?.let {
                        addProperty("verifyPeerCertByName", it)
                    }
                    if (!pinnedSha.isNullOrBlank()) {
                        addProperty("pinnedPeerCertSha256", pinnedSha)
                    }
                },
            )
            bean.finalMask?.trim()?.takeIf { it.isNotEmpty() }?.let { rawMask ->
                parseJsonElementSafe(rawMask)?.let { add("finalmask", it) }
            }
        }
        out.add("streamSettings", stream)
        return out
    }

    private fun populateStandardTransport(stream: JsonObject, bean: StandardV2RayBean): String? {
        val rawType = bean.type?.lowercase()?.trim().orEmpty().ifEmpty { "tcp" }
        val network = when (rawType) {
            "splithttp" -> "xhttp"
            "http" -> "h2"
            else -> rawType
        }
        stream.addProperty("network", network)

        val host = bean.host?.trim().orEmpty()
        val path = bean.path?.trim().orEmpty()
        var sniExt: String? = null

        when (network) {
            "tcp" -> {
                val headerType = bean.headerType?.trim()?.lowercase().orEmpty()
                val headerObj = JsonObject().apply {
                    if (headerType == "http") {
                        addProperty("type", "http")
                        val hosts = host.split(",", "\n").map { it.trim() }.filter { it.isNotEmpty() }
                        val paths = path.split(",", "\n").map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { listOf("/") }
                        add(
                            "request",
                            JsonObject().apply {
                                addProperty("version", "1.1")
                                addProperty("method", "GET")
                                add("path", JsonArray().apply { paths.forEach { add(it) } })
                                add(
                                    "headers",
                                    JsonObject().apply {
                                        if (hosts.isNotEmpty()) {
                                            add("Host", JsonArray().apply { hosts.forEach { add(it) } })
                                        }
                                        add("Connection", JsonArray().apply { add("keep-alive") })
                                        addProperty("Pragma", "no-cache")
                                    },
                                )
                            },
                        )
                        sniExt = hosts.firstOrNull()
                    } else {
                        addProperty("type", "none")
                        sniExt = host.takeIf { it.isNotEmpty() }
                    }
                }
                stream.add("tcpSettings", JsonObject().apply { add("header", headerObj) })
            }

            "ws" -> {
                val wsSettings = JsonObject().apply {
                    if (host.isNotEmpty()) addProperty("host", host)
                    addProperty("path", path.ifEmpty { "/" })
                }
                sniExt = host.takeIf { it.isNotEmpty() }
                stream.add("wsSettings", wsSettings)
            }

            "httpupgrade" -> {
                val huSettings = JsonObject().apply {
                    if (host.isNotEmpty()) addProperty("host", host)
                    addProperty("path", path.ifEmpty { "/" })
                }
                sniExt = host.takeIf { it.isNotEmpty() }
                stream.add("httpupgradeSettings", huSettings)
            }

            "xhttp" -> {
                val xhttpSettings = JsonObject().apply {
                    if (host.isNotEmpty()) addProperty("host", host)
                    addProperty("path", path.ifEmpty { "/" })
                    bean.xhttpMode?.trim()?.takeIf { it.isNotEmpty() }?.let {
                        addProperty("mode", it)
                    }
                    bean.xhttpExtra?.trim()?.takeIf { it.isNotEmpty() }?.let { extra ->
                        parseJsonElementSafe(extra)?.let { add("extra", it) }
                    }
                }
                sniExt = host.takeIf { it.isNotEmpty() }
                stream.add("xhttpSettings", xhttpSettings)
            }

            "h2" -> {
                val hosts = host.split("\n", ",").map { it.trim() }.filter { it.isNotEmpty() }
                val httpSettings = JsonObject().apply {
                    if (hosts.isNotEmpty()) {
                        add("host", JsonArray().apply { hosts.forEach { add(it) } })
                    }
                    addProperty("path", path.ifEmpty { "/" })
                }
                sniExt = hosts.firstOrNull()
                stream.add("httpSettings", httpSettings)
            }

            "grpc" -> {
                val grpcSettings = JsonObject().apply {
                    addProperty("serviceName", path)
                    if (host.isNotEmpty()) addProperty("authority", host)
                    addProperty("multiMode", bean.grpcMode.equals("multi", ignoreCase = true))
                    addProperty("idle_timeout", 60)
                    addProperty("health_check_timeout", 20)
                }
                sniExt = host.takeIf { it.isNotEmpty() }
                stream.add("grpcSettings", grpcSettings)
            }

            "kcp" -> {
                val kcpSettings = JsonObject().apply {
                    bean.kcpMtu?.takeIf { it > 0 }?.let { addProperty("mtu", it) }
                    bean.kcpTti?.takeIf { it > 0 }?.let { addProperty("tti", it) }
                }
                stream.add("kcpSettings", kcpSettings)
                val udpMasks = JsonArray().apply {
                    add(
                        JsonObject().apply {
                            addProperty("type", "mkcp-legacy")
                            if (path.isNotEmpty()) {
                                add("settings", JsonObject().apply { addProperty("value", path) })
                            }
                        },
                    )
                    val kcpHeader = bean.headerType?.trim()?.takeIf { it.isNotEmpty() && it != "none" }
                    if (kcpHeader != null) {
                        add(
                            JsonObject().apply {
                                addProperty("type", "mkcp-legacy")
                                add(
                                    "settings",
                                    JsonObject().apply {
                                        addProperty("header", if (kcpHeader == "wechat-video") "wechat" else kcpHeader)
                                        if (kcpHeader == "dns" && host.isNotEmpty()) addProperty("value", host)
                                    },
                                )
                            },
                        )
                    }
                }
                stream.add("finalmask", JsonObject().apply { add("udp", udpMasks) })
            }

            "xdrive" -> {
                val xdriveSettings = bean.xdriveExtra?.trim()?.takeIf { it.isNotEmpty() }
                    ?.let { parseJsonObjectSafe(it) } ?: JsonObject()
                val svc = bean.xdriveService?.trim()?.takeIf { it.isNotEmpty() } ?: "google-drive"
                xdriveSettings.addProperty("service", if (svc == "Google Drive") "google-drive" else svc)
                if (path.isNotEmpty()) xdriveSettings.addProperty("remoteFolder", path)
                val secrets = bean.xdriveSecrets?.split(",", "\n")?.map { it.trim() }?.filter { it.isNotEmpty() }
                if (!secrets.isNullOrEmpty()) {
                    xdriveSettings.add("secrets", JsonArray().apply { secrets.forEach { add(it) } })
                }
                stream.add("xdriveSettings", xdriveSettings)
            }
        }

        // Custom per-profile finalMask JSON overrides generated finalmask (matching v2rayNG)
        bean.finalMask?.trim()?.takeIf { it.isNotEmpty() }?.let { rawFinalMask ->
            parseJsonElementSafe(rawFinalMask)?.let {
                stream.add("finalmask", it)
            }
        }

        return sniExt
    }

    private fun populateStandardTls(stream: JsonObject, bean: StandardV2RayBean, sniExt: String?) {
        val isReality = bean.security == "reality" || !bean.realityPubKey.isNullOrBlank()
        val security = when {
            isReality -> "reality"
            bean.security == "tls" -> "tls"
            else -> return
        }

        stream.addProperty("security", security)

        val sni = bean.sni?.trim()?.takeIf { it.isNotEmpty() }
            ?: sniExt?.takeIf { it.isNotBlank() && !it.isIpAddress() }
            ?: bean.serverAddress?.takeIf { it.isNotBlank() && !it.isIpAddress() }

        val pinnedSha = bean.certificateSha256?.trim()?.takeIf { it.isNotEmpty() }
        val allowInsecure = (bean.allowInsecure == true || DataStore.globalAllowInsecure) && pinnedSha.isNullOrEmpty()
        val fp = bean.utlsFingerprint?.trim()?.takeIf { it.isNotEmpty() }
        val alpnList = bean.alpn
            ?.split("\n", ",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.takeIf { it.isNotEmpty() }

        if (security == "reality") {
            val realitySettings = JsonObject().apply {
                addProperty("show", false)
                if (!sni.isNullOrBlank()) addProperty("serverName", sni)
                addProperty("fingerprint", fp ?: "chrome")
                addProperty("publicKey", bean.realityPubKey.trim())
                if (!bean.realityShortId.isNullOrBlank()) {
                    addProperty("shortId", bean.realityShortId.trim())
                }
                bean.realitySpiderX?.trim()?.takeIf { it.isNotEmpty() }?.let {
                    addProperty("spiderX", it)
                }
                bean.mldsa65Verify?.trim()?.takeIf { it.isNotEmpty() }?.let {
                    addProperty("mldsa65Verify", it)
                }
            }
            stream.add("realitySettings", realitySettings)
        } else {
            val tlsSettings = JsonObject().apply {
                addProperty("allowInsecure", allowInsecure)
                if (!sni.isNullOrBlank() && bean.disableSNI != true) {
                    addProperty("serverName", sni)
                }
                if (!fp.isNullOrBlank()) {
                    addProperty("fingerprint", fp)
                }
                if (alpnList != null) {
                    add("alpn", JsonArray().apply { alpnList.forEach { add(it) } })
                }
                if (bean.enableECH == true && !bean.echConfig.isNullOrBlank()) {
                    addProperty("echConfigList", bean.echConfig.trim())
                }
                bean.verifyPeerCertByName?.trim()?.takeIf { it.isNotEmpty() }?.let {
                    addProperty("verifyPeerCertByName", it)
                }
                if (!pinnedSha.isNullOrBlank()) {
                    addProperty("pinnedPeerCertSha256", pinnedSha)
                }
            }
            stream.add("tlsSettings", tlsSettings)
        }

        // Apply global Fragment + UDP Noise finalmask when enabled (exact match to v2rayNG CoreOutboundBuilder)
        if (bean.finalMask.isNullOrBlank()) {
            applyOutboundFragment(stream, security, bean)
        }
    }

    private fun applyOutboundFragment(stream: JsonObject, security: String, bean: StandardV2RayBean) {
        if (bean.tlsFragment != true) return
        if (security != "tls" && security != "reality") return

        var packets = bean.xrayFragmentPackets?.trim()?.takeIf { it.isNotEmpty() } ?: "tlshello"
        if (security == "reality" && packets == "tlshello") {
            packets = "1-3"
        }
        val length = bean.xrayFragmentLength?.trim()?.takeIf { it.isNotEmpty() } ?: "50-100"
        val delay = bean.xrayFragmentInterval?.trim()?.takeIf { it.isNotEmpty() } ?: "10-20"
        val maxSplit = bean.xrayFragmentMaxSplit?.trim()?.takeIf { it.isNotEmpty() } ?: "10"

        val fragmentMask = JsonObject().apply {
            addProperty("type", "fragment")
            add(
                "settings",
                JsonObject().apply {
                    addProperty("packets", packets)
                    addProperty("length", length)
                    addProperty("delay", delay)
                    addProperty("maxSplit", maxSplit)
                },
            )
        }

        val noiseMask = JsonObject().apply {
            addProperty("type", "noise")
            add(
                "settings",
                JsonObject().apply {
                    add(
                        "noise",
                        JsonArray().apply {
                            add(
                                JsonObject().apply {
                                    addProperty("rand", "10-20")
                                    addProperty("delay", "10-16")
                                },
                            )
                        },
                    )
                },
            )
        }

        val finalMaskObj = stream.get("finalmask")?.takeIf { it.isJsonObject }?.asJsonObject ?: JsonObject()
        fun appendIfEmpty(scope: String, mask: JsonObject) {
            val current = finalMaskObj.get(scope)
            if (current != null && current.isJsonArray && current.asJsonArray.size() > 0) return
            finalMaskObj.add(scope, JsonArray().apply { add(mask) })
        }
        appendIfEmpty("tcp", fragmentMask)
        appendIfEmpty("udp", noiseMask)
        stream.add("finalmask", finalMaskObj)
    }

    private fun applyGlobalMuxSettings(outbound: JsonObject, bean: AbstractBean) {
        val protocol = outbound.get("protocol")?.asString.orEmpty().lowercase()
        val network = outbound.getAsJsonObject("streamSettings")?.get("network")?.asString.orEmpty().lowercase()
        val v2Bean = bean as? StandardV2RayBean

        var muxEnabled = (v2Bean?.enableMux == true) || network == "xdrive"
        if (protocol in setOf("shadowsocks", "socks", "http", "trojan", "wireguard", "hysteria", "masque", "freedom") ||
            network == "xhttp"
        ) {
            muxEnabled = false
        }

        val mux = JsonObject()
        if (muxEnabled) {
            var concurrency = v2Bean?.muxConcurrency?.takeIf { it != 0 } ?: 8
            val xudpConcurrency = v2Bean?.xrayMuxXudpConcurrency ?: 8
            var xudpQuic = v2Bean?.xrayMuxXudpQuic?.trim()?.takeIf { it.isNotEmpty() } ?: "skip"
            if (network == "xdrive" && xudpQuic == "skip") {
                xudpQuic = "allow"
            }
            if (network == "xdrive" && concurrency <= 0) {
                concurrency = 8
            }
            if (network != "xdrive" && protocol == "vless" && bean is VMessBean && !bean.encryption.isNullOrBlank() && bean.encryption != "none") {
                concurrency = -1
            }
            mux.addProperty("enabled", true)
            mux.addProperty("concurrency", concurrency)
            mux.addProperty("xudpConcurrency", xudpConcurrency)
            mux.addProperty("xudpProxyUDP443", xudpQuic)
        } else {
            mux.addProperty("enabled", false)
            mux.addProperty("concurrency", -1)
        }
        outbound.add("mux", mux)
    }

    private fun applySockoptDomainStrategy(outbound: JsonObject) {
        val strategy = when (DataStore.ipv6Mode) {
            IPv6Mode.DISABLE -> "UseIPv4"
            IPv6Mode.ONLY -> "UseIPv6"
            IPv6Mode.PREFER -> "UseIP"
            else -> "AsIs"
        }
        if (strategy == "AsIs") return
        val stream = outbound.getAsJsonObject("streamSettings") ?: JsonObject().also {
            outbound.add("streamSettings", it)
        }
        val sockopt = stream.getAsJsonObject("sockopt") ?: JsonObject().also {
            stream.add("sockopt", it)
        }
        sockopt.addProperty("domainStrategy", strategy)
    }

    private fun parseJsonElementSafe(raw: String): JsonElement? = runCatching {
        JsonParser.parseString(raw)
    }.getOrNull()

    private fun parseJsonObjectSafe(raw: String): JsonObject? = parseJsonElementSafe(raw)?.takeIf { it.isJsonObject }?.asJsonObject
}
