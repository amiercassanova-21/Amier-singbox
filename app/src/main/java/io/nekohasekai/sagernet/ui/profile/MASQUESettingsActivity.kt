package io.nekohasekai.sagernet.ui.profile

import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.fmt.masque.MASQUEBean
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ui.components.preferences.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class MASQUESettingsActivity : ProfileSettingsActivity<MASQUEBean>() {

    override fun createEntity() = MASQUEBean().applyDefaultValues()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, Key.NAME))
    private val serverAddress = pbm.add(PreferenceBinding(Type.Text, Key.SERVER_ADDRESS))
    private val serverPort = pbm.add(PreferenceBinding(Type.TextToInt, Key.SERVER_PORT))
    private val username = pbm.add(PreferenceBinding(Type.Text, Key.USERNAME))
    private val password = pbm.add(PreferenceBinding(Type.Text, Key.PASSWORD))
    private val path = pbm.add(PreferenceBinding(Type.Text, Key.PATH))
    private val httpVersion = pbm.add(PreferenceBinding(Type.TextToInt, Key.HTTP_VERSION))
    private val disableVersionFallback = pbm.add(PreferenceBinding(Type.Bool, Key.DISABLE_VERSION_FALLBACK))
    private val mtu = pbm.add(PreferenceBinding(Type.TextToInt, Key.MTU))
    private val enableTLS = pbm.add(PreferenceBinding(Type.Bool, Key.ENABLE_TLS))
    private val sni = pbm.add(PreferenceBinding(Type.Text, Key.SNI))
    private val allowInsecure = pbm.add(PreferenceBinding(Type.Bool, Key.ALLOW_INSECURE))
    private val disableSNI = pbm.add(PreferenceBinding(Type.Bool, Key.DISABLE_SNI))
    private val alpn = pbm.add(PreferenceBinding(Type.Text, Key.ALPN))
    private val certificates = pbm.add(PreferenceBinding(Type.Text, Key.CERTIFICATES))
    private val utlsFingerprint = pbm.add(PreferenceBinding(Type.Text, Key.UTLS_FINGERPRINT))
    private val echConfig = pbm.add(PreferenceBinding(Type.Text, Key.ECH_CONFIG))
    private val headers = pbm.add(PreferenceBinding(Type.Text, Key.HEADERS))
    private val certPublicKeySha256 = pbm.add(PreferenceBinding(Type.Text, Key.CERT_PUBLIC_KEY_SHA256))
    private val clientCert = pbm.add(PreferenceBinding(Type.Text, Key.CLIENT_CERT))
    private val clientKey = pbm.add(PreferenceBinding(Type.Text, Key.CLIENT_KEY))
    private val enableECH = pbm.add(PreferenceBinding(Type.Bool, Key.ENABLE_ECH))
    private val echQueryServerName = pbm.add(PreferenceBinding(Type.Text, Key.ECH_QUERY_SERVER_NAME))
    private val tlsFragment = pbm.add(PreferenceBinding(Type.Bool, Key.TLS_FRAGMENT))
    private val tlsFragmentFallbackDelay = pbm.add(PreferenceBinding(Type.Text, Key.TLS_FRAGMENT_FALLBACK_DELAY))
    private val tlsRecordFragment = pbm.add(PreferenceBinding(Type.Bool, Key.TLS_RECORD_FRAGMENT))
    private val tlsSpoof = pbm.add(PreferenceBinding(Type.Text, Key.TLS_SPOOF))
    private val tlsSpoofMethod = pbm.add(PreferenceBinding(Type.Text, Key.TLS_SPOOF_METHOD))
    private val udpMapping = pbm.add(PreferenceBinding(Type.Text, Key.UDP_MAPPING))
    private val udpFiltering = pbm.add(PreferenceBinding(Type.Text, Key.UDP_FILTERING))
    private val udpNatMax = pbm.add(PreferenceBinding(Type.TextToInt, Key.UDP_NAT_MAX))
    private val onDemand = pbm.add(PreferenceBinding(Type.Bool, Key.ON_DEMAND))
    private val requestHost = pbm.add(PreferenceBinding(Type.Text, Key.REQUEST_HOST))
    private val remoteDNS = pbm.add(PreferenceBinding(Type.Text, Key.REMOTE_DNS_PROFILE))
    private val localAddress = pbm.add(PreferenceBinding(Type.Text, Key.LOCAL_ADDRESS))
    private val warpPrivateKey = pbm.add(PreferenceBinding(Type.Text, Key.WARP_PRIVATE_KEY))
    private val warpPublicKey = pbm.add(PreferenceBinding(Type.Text, Key.WARP_PUBLIC_KEY))
    private val finalMask = pbm.add(PreferenceBinding(Type.Text, Key.FINAL_MASK))
    private val certificateSha256 = pbm.add(PreferenceBinding(Type.Text, Key.CERTIFICATE_SHA256))
    private val verifyPeerCertByName = pbm.add(PreferenceBinding(Type.Text, Key.VERIFY_PEER_CERT_BY_NAME))

    override fun MASQUEBean.init() {
        pbm.writeToCacheAll(this)
    }

    override fun MASQUEBean.serialize() {
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.MASQUE
    override val passwordKeys: Set<String> = setOf("password", "clientKey")

    override fun isPreferenceVisible(key: String, store: ComposePreferenceStore): Boolean {
        val tlsOn = store.getBoolean("enableTLS", true)
        val disableSni = store.getBoolean("disableSNI", false)
        val fragOn = store.getBoolean("tlsFragment", false)
        val recFragOn = store.getBoolean("tlsRecordFragment", false)
        return when (key) {
            "sni" -> tlsOn && !disableSni

            "allowInsecure", "disableSNI", "alpn", "certificates",
            "clientCert", "clientKey", "certPublicKeySha256", "utlsFingerprint",
            "enableECH", "tlsSpoof",
            -> tlsOn

            "echConfig", "echQueryServerName" -> tlsOn && store.getBoolean("enableECH", false)

            "tlsFragment" -> tlsOn && !recFragOn

            "tlsFragmentFallbackDelay" -> tlsOn && fragOn

            "tlsRecordFragment" -> tlsOn && !fragOn

            "tlsSpoofMethod" -> tlsOn && store.getString("tlsSpoof", "").isNotBlank()

            else -> true
        }
    }
}
