package io.nekohasekai.sagernet.ui.profile

import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.fmt.trusttunnel.TrustTunnelBean
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ui.components.preferences.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class TrustTunnelSettingsActivity : ProfileSettingsActivity<TrustTunnelBean>() {

    override fun createEntity() = TrustTunnelBean().applyDefaultValues()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, Key.NAME))
    private val serverAddress = pbm.add(PreferenceBinding(Type.Text, Key.SERVER_ADDRESS))
    private val serverPort = pbm.add(PreferenceBinding(Type.TextToInt, Key.SERVER_PORT))
    private val username = pbm.add(PreferenceBinding(Type.Text, Key.USERNAME))
    private val password = pbm.add(PreferenceBinding(Type.Text, Key.PASSWORD))
    private val healthCheck = pbm.add(PreferenceBinding(Type.Bool, Key.HEALTH_CHECK))
    private val quic = pbm.add(PreferenceBinding(Type.Bool, Key.QUIC))
    private val quicCongestionControl = pbm.add(PreferenceBinding(Type.Text, Key.QUIC_CONGESTION_CONTROL))
    private val serverName = pbm.add(PreferenceBinding(Type.Text, Key.SERVER_NAME))
    private val allowInsecure = pbm.add(PreferenceBinding(Type.Bool, Key.ALLOW_INSECURE))
    private val alpn = pbm.add(PreferenceBinding(Type.Text, Key.ALPN))
    private val certificates = pbm.add(PreferenceBinding(Type.Text, Key.CERTIFICATES))
    private val certificateSha256 = pbm.add(PreferenceBinding(Type.Text, Key.CERTIFICATE_SHA256))
    private val certPublicKeySha256 = pbm.add(PreferenceBinding(Type.Text, Key.CERT_PUBLIC_KEY_SHA256))
    private val utlsFingerprint = pbm.add(PreferenceBinding(Type.Text, Key.UTLS_FINGERPRINT))
    private val tlsFragment = pbm.add(PreferenceBinding(Type.Bool, Key.TLS_FRAGMENT))
    private val tlsFragmentFallbackDelay = pbm.add(PreferenceBinding(Type.Text, Key.TLS_FRAGMENT_FALLBACK_DELAY))
    private val tlsRecordFragment = pbm.add(PreferenceBinding(Type.Bool, Key.TLS_RECORD_FRAGMENT))
    private val tlsSpoof = pbm.add(PreferenceBinding(Type.Text, Key.TLS_SPOOF))
    private val tlsSpoofMethod = pbm.add(PreferenceBinding(Type.Text, Key.TLS_SPOOF_METHOD))
    private val ech = pbm.add(PreferenceBinding(Type.Bool, Key.ECH))
    private val echConfig = pbm.add(PreferenceBinding(Type.Text, Key.ECH_CONFIG))
    private val echQueryServerName = pbm.add(PreferenceBinding(Type.Text, Key.ECH_QUERY_SERVER_NAME))
    private val clientCert = pbm.add(PreferenceBinding(Type.Text, Key.CLIENT_CERT))
    private val clientKey = pbm.add(PreferenceBinding(Type.Text, Key.CLIENT_KEY))

    override fun TrustTunnelBean.init() {
        pbm.writeToCacheAll(this)
    }

    override fun TrustTunnelBean.serialize() {
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.TrustTunnel
    override val passwordKeys: Set<String> = setOf("password", "clientKey")

    override fun isPreferenceVisible(key: String, store: ComposePreferenceStore): Boolean {
        val quicOn = store.getBoolean("quic", false)
        val fragOn = store.getBoolean("tlsFragment", false)
        val recFragOn = store.getBoolean("tlsRecordFragment", false)
        val echOn = store.getBoolean("ech", false)
        return when (key) {
            "quicCongestionControl" -> quicOn
            "utlsFingerprint", "tlsSpoof" -> !quicOn
            "tlsSpoofMethod" -> !quicOn && store.getString("tlsSpoof", "").isNotBlank()
            "tlsFragment" -> !quicOn && !recFragOn
            "tlsFragmentFallbackDelay" -> !quicOn && fragOn
            "tlsRecordFragment" -> !quicOn && !fragOn
            "echConfig", "echQueryServerName" -> echOn
            else -> true
        }
    }
}
