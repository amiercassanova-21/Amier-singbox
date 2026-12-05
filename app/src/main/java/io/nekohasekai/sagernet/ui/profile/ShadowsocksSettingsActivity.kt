package io.nekohasekai.sagernet.ui.profile
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.fmt.shadowsocks.ShadowsocksBean
import io.nekohasekai.sagernet.ui.components.preferences.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class ShadowsocksSettingsActivity : ProfileSettingsActivity<ShadowsocksBean>() {

    override fun createEntity() = ShadowsocksBean()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, Key.NAME))
    private val serverAddress = pbm.add(PreferenceBinding(Type.Text, Key.SERVER_ADDRESS))
    private val serverPort = pbm.add(PreferenceBinding(Type.TextToInt, Key.SERVER_PORT))
    private val password = pbm.add(PreferenceBinding(Type.Text, Key.PASSWORD))
    private val method = pbm.add(PreferenceBinding(Type.Text, Key.METHOD))
    private val pluginName =
        pbm.add(PreferenceBinding(Type.Text, Key.PLUGIN_NAME).apply { disable = true })
    private val pluginConfig =
        pbm.add(PreferenceBinding(Type.Text, Key.PLUGIN_CONFIG).apply { disable = true })
    private val sUoT = pbm.add(PreferenceBinding(Type.Bool, Key.S_UO_T))
    private val enableMux = pbm.add(PreferenceBinding(Type.Bool, Key.ENABLE_MUX))
    private val muxType = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_TYPE))
    private val muxConcurrency = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_CONCURRENCY))
    private val muxMode = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_MODE))
    private val muxMaxConnections = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_MAX_CONNECTIONS))
    private val muxMinStreams = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_MIN_STREAMS))
    private val muxPadding = pbm.add(PreferenceBinding(Type.Bool, Key.MUX_PADDING))
    private val muxBrutal = pbm.add(PreferenceBinding(Type.Bool, Key.MUX_BRUTAL))
    private val muxBrutalUpMbps = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_BRUTAL_UP_MBPS))
    private val muxBrutalDownMbps = pbm.add(PreferenceBinding(Type.TextToInt, Key.MUX_BRUTAL_DOWN_MBPS))

    // Xray-core Transport & TLS/REALITY (v2rayNG parity)
    private val type = pbm.add(PreferenceBinding(Type.Text, Key.TYPE))
    private val headerType = pbm.add(PreferenceBinding(Type.Text, Key.HEADER_TYPE))
    private val host = pbm.add(PreferenceBinding(Type.Text, Key.HOST))
    private val path = pbm.add(PreferenceBinding(Type.Text, Key.PATH))
    private val xhttpMode = pbm.add(PreferenceBinding(Type.Text, Key.XHTTP_MODE))
    private val xhttpExtra = pbm.add(PreferenceBinding(Type.Text, Key.XHTTP_EXTRA))
    private val kcpMtu = pbm.add(PreferenceBinding(Type.TextToInt, Key.KCP_MTU))
    private val kcpTti = pbm.add(PreferenceBinding(Type.TextToInt, Key.KCP_TTI))
    private val grpcMode = pbm.add(PreferenceBinding(Type.Text, Key.GRPC_MODE))
    private val xdriveService = pbm.add(PreferenceBinding(Type.Text, Key.XDRIVE_SERVICE))
    private val xdriveSecrets = pbm.add(PreferenceBinding(Type.Text, Key.XDRIVE_SECRETS))
    private val xdriveExtra = pbm.add(PreferenceBinding(Type.Text, Key.XDRIVE_EXTRA))
    private val finalMask = pbm.add(PreferenceBinding(Type.Text, Key.FINAL_MASK))
    private val security = pbm.add(PreferenceBinding(Type.Text, Key.SECURITY))
    private val sni = pbm.add(PreferenceBinding(Type.Text, Key.SNI))
    private val alpn = pbm.add(PreferenceBinding(Type.Text, Key.ALPN))
    private val utlsFingerprint = pbm.add(PreferenceBinding(Type.Text, Key.UTLS_FINGERPRINT))
    private val allowInsecure = pbm.add(PreferenceBinding(Type.Bool, Key.ALLOW_INSECURE))
    private val echConfig = pbm.add(PreferenceBinding(Type.Text, Key.ECH_CONFIG))
    private val verifyPeerCertByName = pbm.add(PreferenceBinding(Type.Text, Key.VERIFY_PEER_CERT_BY_NAME))
    private val certificateSha256 = pbm.add(PreferenceBinding(Type.Text, Key.CERTIFICATE_SHA256))
    private val realityPubKey = pbm.add(PreferenceBinding(Type.Text, Key.REALITY_PUB_KEY))
    private val realityShortId = pbm.add(PreferenceBinding(Type.Text, Key.REALITY_SHORT_ID))
    private val realitySpiderX = pbm.add(PreferenceBinding(Type.Text, Key.REALITY_SPIDER_X))
    private val mldsa65Verify = pbm.add(PreferenceBinding(Type.Text, Key.MLDSA65_VERIFY))
    private val tlsFragment = pbm.add(PreferenceBinding(Type.Bool, Key.TLS_FRAGMENT))
    private val xrayFragmentPackets = pbm.add(PreferenceBinding(Type.Text, Key.XRAY_FRAGMENT_PACKETS))
    private val xrayFragmentLength = pbm.add(PreferenceBinding(Type.Text, Key.XRAY_FRAGMENT_LENGTH))
    private val xrayFragmentInterval = pbm.add(PreferenceBinding(Type.Text, Key.XRAY_FRAGMENT_INTERVAL))
    private val xrayFragmentMaxSplit = pbm.add(PreferenceBinding(Type.Text, Key.XRAY_FRAGMENT_MAXSPLIT))

    override fun ShadowsocksBean.init() {
        pbm.writeToCacheAll(this)

        DataStore.profileCacheStore.putString("pluginName", plugin.substringBefore(";"))
        DataStore.profileCacheStore.putString("pluginConfig", plugin.substringAfter(";"))
    }

    override fun ShadowsocksBean.serialize() {
        pbm.fromCacheAll(this)

        val pn = pluginName.readStringFromCache()
        val pc = pluginConfig.readStringFromCache()
        plugin = if (pn.isNotBlank()) "$pn;$pc" else ""
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.Shadowsocks
    override val passwordKeys: Set<String> = setOf("password")

    override fun isPreferenceVisible(key: String, store: ComposePreferenceStore): Boolean {
        val muxOn = store.getBoolean("enableMux", false)
        val muxMode = store.getString("muxMode", "0").toIntOrNull() ?: 0
        val muxBrutal = store.getBoolean("muxBrutal", false)
        val network = store.getString("type", "tcp")
        val sec = store.getString("security", "none")
        val isTls = sec == "tls" || sec == "reality"
        val fragOn = store.getBoolean(Key.TLS_FRAGMENT, false)
        return when (key) {
            "pluginConfig" -> store.getString("pluginName", "").isNotBlank()
            "muxType", "muxMode", "muxPadding", "muxBrutal" -> muxOn
            "muxConcurrency" -> muxOn && muxMode == 0
            "muxMaxConnections", "muxMinStreams" -> muxOn && muxMode != 0
            "muxBrutalUpMbps", "muxBrutalDownMbps" -> muxOn && muxBrutal
            "headerType" -> network in setOf("tcp", "kcp")
            "host" -> network in setOf("tcp", "http", "ws", "httpupgrade", "xhttp", "grpc", "kcp")
            "path" -> network in setOf("tcp", "http", "ws", "grpc", "httpupgrade", "xhttp", "kcp", "xdrive")
            "xhttpMode", "xhttpExtra" -> network == "xhttp"
            "kcpMtu", "kcpTti" -> network == "kcp"
            "grpcMode" -> network == "grpc"
            "xdriveService", "xdriveSecrets", "xdriveExtra" -> network == "xdrive"
            "serverSecurityCategory" -> isTls
            Key.XRAY_FRAGMENT_PACKETS, Key.XRAY_FRAGMENT_LENGTH, Key.XRAY_FRAGMENT_INTERVAL, Key.XRAY_FRAGMENT_MAXSPLIT -> isTls && fragOn
            "realityShortId", "realitySpiderX", "mldsa65Verify" -> isTls && (sec == "reality" || store.getString("realityPubKey", "").isNotBlank())
            else -> true
        }
    }

    override fun resolvePreferenceListOptions(key: String, store: ComposePreferenceStore): Pair<List<String>, List<String>>? {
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
