package io.nekohasekai.sagernet.ui.profile
import android.os.Bundle
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.fmt.http.HttpBean
import io.nekohasekai.sagernet.fmt.trojan.TrojanBean
import io.nekohasekai.sagernet.fmt.v2ray.StandardV2RayBean
import io.nekohasekai.sagernet.fmt.v2ray.VMessBean
import io.nekohasekai.sagernet.ui.components.preferences.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

abstract class StandardV2RaySettingsActivity : ProfileSettingsActivity<StandardV2RayBean>() {

    var tmpBean: StandardV2RayBean? = null

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, Key.NAME))
    private val serverAddress = pbm.add(PreferenceBinding(Type.Text, Key.SERVER_ADDRESS))
    private val serverPort = pbm.add(PreferenceBinding(Type.TextToInt, Key.SERVER_PORT))
    private val uuid = pbm.add(PreferenceBinding(Type.Text, Key.UUID))
    private val username = pbm.add(PreferenceBinding(Type.Text, Key.USERNAME))
    private val password = pbm.add(PreferenceBinding(Type.Text, Key.PASSWORD))
    private val alterId = pbm.add(PreferenceBinding(Type.TextToInt, Key.ALTER_ID))
    private val encryption = pbm.add(PreferenceBinding(Type.Text, Key.ENCRYPTION))
    private val type = pbm.add(PreferenceBinding(Type.Text, Key.TYPE))
    private val host = pbm.add(PreferenceBinding(Type.Text, Key.HOST))
    private val path = pbm.add(PreferenceBinding(Type.Text, Key.PATH))
    private val packetEncoding = pbm.add(PreferenceBinding(Type.TextToInt, Key.PACKET_ENCODING))
    private val wsMaxEarlyData = pbm.add(PreferenceBinding(Type.TextToInt, Key.WS_MAX_EARLY_DATA))
    private val earlyDataHeaderName = pbm.add(PreferenceBinding(Type.Text, Key.EARLY_DATA_HEADER_NAME))
    private val security = pbm.add(PreferenceBinding(Type.Text, Key.SECURITY))
    private val sni = pbm.add(PreferenceBinding(Type.Text, Key.SNI))
    private val alpn = pbm.add(PreferenceBinding(Type.Text, Key.ALPN))
    private val certificates = pbm.add(PreferenceBinding(Type.Text, Key.CERTIFICATES))
    private val allowInsecure = pbm.add(PreferenceBinding(Type.Bool, Key.ALLOW_INSECURE))
    private val utlsFingerprint = pbm.add(PreferenceBinding(Type.Text, Key.UTLS_FINGERPRINT))
    private val realityPubKey = pbm.add(PreferenceBinding(Type.Text, Key.REALITY_PUB_KEY))
    private val realityShortId = pbm.add(PreferenceBinding(Type.Text, Key.REALITY_SHORT_ID))
    private val realitySpiderX = pbm.add(PreferenceBinding(Type.Text, Key.REALITY_SPIDER_X))
    private val vlessEncryption = pbm.add(PreferenceBinding(Type.Text, Key.VLESS_ENCRYPTION))
    private val xhttpMode = pbm.add(PreferenceBinding(Type.Text, Key.XHTTP_MODE))
    private val xhttpExtra = pbm.add(PreferenceBinding(Type.Text, Key.XHTTP_EXTRA))
    private val finalMask = pbm.add(PreferenceBinding(Type.Text, Key.FINAL_MASK))
    private val headerType = pbm.add(PreferenceBinding(Type.Text, Key.HEADER_TYPE))
    private val kcpMtu = pbm.add(PreferenceBinding(Type.TextToInt, Key.KCP_MTU))
    private val kcpTti = pbm.add(PreferenceBinding(Type.TextToInt, Key.KCP_TTI))
    private val grpcMode = pbm.add(PreferenceBinding(Type.Text, Key.GRPC_MODE))
    private val xdriveService = pbm.add(PreferenceBinding(Type.Text, Key.XDRIVE_SERVICE))
    private val xdriveSecrets = pbm.add(PreferenceBinding(Type.Text, Key.XDRIVE_SECRETS))
    private val xdriveExtra = pbm.add(PreferenceBinding(Type.Text, Key.XDRIVE_EXTRA))
    private val verifyPeerCertByName = pbm.add(PreferenceBinding(Type.Text, Key.VERIFY_PEER_CERT_BY_NAME))
    private val mldsa65Verify = pbm.add(PreferenceBinding(Type.Text, Key.MLDSA65_VERIFY))
    private val xrayMuxXudpConcurrency = pbm.add(PreferenceBinding(Type.TextToInt, Key.XRAY_MUX_XUDP_CONCURRENCY))
    private val xrayMuxXudpQuic = pbm.add(PreferenceBinding(Type.Text, Key.XRAY_MUX_XUDP_QUIC))
    private val xrayFragmentPackets = pbm.add(PreferenceBinding(Type.Text, Key.XRAY_FRAGMENT_PACKETS))
    private val xrayFragmentLength = pbm.add(PreferenceBinding(Type.Text, Key.XRAY_FRAGMENT_LENGTH))
    private val xrayFragmentInterval = pbm.add(PreferenceBinding(Type.Text, Key.XRAY_FRAGMENT_INTERVAL))
    private val xrayFragmentMaxSplit = pbm.add(PreferenceBinding(Type.Text, Key.XRAY_FRAGMENT_MAXSPLIT))

    private val enableECH = pbm.add(PreferenceBinding(Type.Bool, Key.ENABLE_ECH))
    private val echConfig = pbm.add(PreferenceBinding(Type.Text, Key.ECH_CONFIG))
    private val echQueryServerName = pbm.add(PreferenceBinding(Type.Text, Key.ECH_QUERY_SERVER_NAME))
    private val disableSNI = pbm.add(PreferenceBinding(Type.Bool, Key.DISABLE_SNI))
    private val clientCert = pbm.add(PreferenceBinding(Type.Text, Key.CLIENT_CERT))
    private val clientKey = pbm.add(PreferenceBinding(Type.Text, Key.CLIENT_KEY))
    private val certPublicKeySha256 = pbm.add(PreferenceBinding(Type.Text, Key.CERT_PUBLIC_KEY_SHA256))
    private val certificateSha256 = pbm.add(PreferenceBinding(Type.Text, Key.CERTIFICATE_SHA256))
    private val tlsFragment = pbm.add(PreferenceBinding(Type.Bool, Key.TLS_FRAGMENT))
    private val tlsFragmentFallbackDelay = pbm.add(PreferenceBinding(Type.Text, Key.TLS_FRAGMENT_FALLBACK_DELAY))
    private val tlsRecordFragment = pbm.add(PreferenceBinding(Type.Bool, Key.TLS_RECORD_FRAGMENT))
    private val tlsSpoof = pbm.add(PreferenceBinding(Type.Text, Key.TLS_SPOOF))
    private val tlsSpoofMethod = pbm.add(PreferenceBinding(Type.Text, Key.TLS_SPOOF_METHOD))
    private val authenticatedLength = pbm.add(PreferenceBinding(Type.Bool, Key.AUTHENTICATED_LENGTH))
    private val httpVersion = pbm.add(PreferenceBinding(Type.TextToInt, Key.HTTP_VERSION))
    private val disableVersionFallback = pbm.add(PreferenceBinding(Type.Bool, Key.DISABLE_VERSION_FALLBACK))

    private val enableMux = pbm.add(PreferenceBinding(Type.Bool, Key.ENABLE_MUX))
    private val muxPadding = pbm.add(PreferenceBinding(Type.Bool, Key.MUX_PADDING))
    private val muxType = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_TYPE))
    private val muxConcurrency = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_CONCURRENCY))
    private val muxMode = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_MODE))
    private val muxMaxConnections = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_MAX_CONNECTIONS))
    private val muxMinStreams = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_MIN_STREAMS))
    private val muxBrutal = pbm.add(PreferenceBinding(Type.Bool, Key.MUX_BRUTAL))
    private val muxBrutalUpMbps = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_BRUTAL_UP_MBPS))
    private val muxBrutalDownMbps = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_BRUTAL_DOWN_MBPS))

    override fun StandardV2RayBean.init() {
        if (this is TrojanBean) {
            this@StandardV2RaySettingsActivity.uuid.fieldName = "password"
            this@StandardV2RaySettingsActivity.password.disable = true
        }

        tmpBean = this // copy bean
        pbm.writeToCacheAll(this)
    }

    override fun StandardV2RayBean.serialize() {
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.StandardV2Ray
    override val passwordKeys: Set<String> = setOf("uuid", "password")

    override fun isPreferenceVisible(key: String, store: ComposePreferenceStore): Boolean {
        val isHttp = tmpBean is HttpBean
        val isVmess = tmpBean is VMessBean && !(tmpBean as VMessBean).isVLESS
        val isVless = tmpBean is VMessBean && (tmpBean as VMessBean).isVLESS
        val network = store.getString("type", "tcp")
        val security = store.getString("security", "")
        val isTls = "tls" in security || security == "reality"
        val isTrojan = tmpBean is TrojanBean
        val disableSni = store.getBoolean("disableSNI", false)
        val fragOn = store.getBoolean("tlsFragment", false)
        val recFragOn = store.getBoolean("tlsRecordFragment", false)
        val echOn = store.getBoolean("enableECH", false)
        val muxOn = store.getBoolean("enableMux", false)
        val muxMode = store.getString("muxMode", "0").toIntOrNull() ?: 0
        val muxBrutal = store.getBoolean("muxBrutal", false)
        return when (key) {
            "type", "uuid" -> !isHttp
            "packetEncoding" -> isVmess || isVless
            "alterId", "authenticatedLength" -> isVmess
            "encryption" -> isVmess || isVless || isTrojan
            "vlessEncryption" -> isVless
            "username", "password", "httpVersion", "disableVersionFallback" -> isHttp
            "host" -> !isHttp && network in setOf("tcp", "http", "ws", "httpupgrade", "xhttp", "grpc", "kcp")
            "path" -> !isHttp && network in setOf("tcp", "http", "ws", "grpc", "httpupgrade", "xhttp", "kcp", "xdrive")
            "headerType" -> !isHttp && network in setOf("tcp", "kcp")
            "kcpMtu", "kcpTti" -> !isHttp && network == "kcp"
            "grpcMode" -> !isHttp && network == "grpc"
            "xdriveService", "xdriveSecrets", "xdriveExtra" -> !isHttp && network == "xdrive"
            "xhttpMode", "xhttpExtra" -> !isHttp && network == "xhttp"
            "finalMask" -> !isHttp
            "serverWsCategory" -> !isHttp && network == "ws"
            "serverSecurityCategory", "serverTlsCamouflageCategory", "serverECHCategory" -> isTls
            "sni" -> isTls && !disableSni
            "realityShortId", "realitySpiderX", "mldsa65Verify" -> isTls && store.getString("realityPubKey", "").isNotBlank()
            "tlsFragment" -> isTls && !recFragOn
            "tlsFragmentFallbackDelay", Key.XRAY_FRAGMENT_PACKETS, Key.XRAY_FRAGMENT_LENGTH, Key.XRAY_FRAGMENT_INTERVAL, Key.XRAY_FRAGMENT_MAXSPLIT -> isTls && fragOn
            "tlsRecordFragment" -> isTls && !fragOn
            "tlsSpoofMethod" -> isTls && store.getString("tlsSpoof", "").isNotBlank()
            "echConfig", "echQueryServerName" -> isTls && echOn
            "muxType", "muxMode", "muxPadding", "muxBrutal" -> muxOn
            "muxConcurrency" -> muxOn && muxMode == 0
            "muxMaxConnections", "muxMinStreams" -> muxOn && muxMode != 0
            "muxBrutalUpMbps", "muxBrutalDownMbps" -> muxOn && muxBrutal
            Key.XRAY_MUX_XUDP_CONCURRENCY -> muxOn && (isVmess || isVless)
            Key.XRAY_MUX_XUDP_QUIC -> muxOn && (isVmess || isVless) && (store.getString(Key.XRAY_MUX_XUDP_CONCURRENCY, "8").toIntOrNull() ?: 8) >= 0
            else -> true
        }
    }

    override fun resolvePreferenceTitleRes(key: String, store: ComposePreferenceStore): Int? {
        val isVless = tmpBean is VMessBean && (tmpBean as VMessBean).isVLESS
        val network = store.getString("type", "tcp")
        return when (key) {
            "uuid" -> if (tmpBean is TrojanBean) R.string.password else null

            "encryption" -> if (isVless || tmpBean is TrojanBean) R.string.xtls_flow else null

            "host" -> when (network) {
                "ws" -> R.string.ws_host
                "httpupgrade" -> R.string.http_upgrade_host
                "xhttp" -> R.string.xhttp_host
                "grpc" -> R.string.grpc_authority
                "kcp" -> R.string.kcp_header_type
                else -> R.string.http_host
            }

            "path" -> when (network) {
                "ws" -> R.string.ws_path
                "grpc" -> R.string.grpc_service_name
                "httpupgrade" -> R.string.http_upgrade_path
                "xhttp" -> R.string.xhttp_path
                "kcp" -> R.string.kcp_seed
                "xdrive" -> R.string.xdrive_remote_folder
                else -> R.string.http_path
            }

            else -> null
        }
    }

    override fun resolvePreferenceListOptions(key: String, store: ComposePreferenceStore): Pair<List<String>, List<String>>? {
        val isVless = tmpBean is VMessBean && (tmpBean as VMessBean).isVLESS
        if (key == "encryption" && (isVless || tmpBean is TrojanBean)) {
            val arr = resources.getStringArray(R.array.xtls_flow_value).toList()
            return arr to arr
        }
        if (key == "headerType") {
            val network = store.getString("type", "tcp")
            val arr = resources.getStringArray(
                if (network == "kcp") R.array.header_type_kcp_value else R.array.header_type_tcp_value,
            ).toList()
            return arr to arr
        }
        return null
    }
}
