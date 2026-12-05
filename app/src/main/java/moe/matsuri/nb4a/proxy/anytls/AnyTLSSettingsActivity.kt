package moe.matsuri.nb4a.proxy.anytls

import android.os.Bundle
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ui.components.preferences.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas
import io.nekohasekai.sagernet.ui.profile.ProfileSettingsActivity
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class AnyTLSSettingsActivity : ProfileSettingsActivity<AnyTLSBean>() {
    override fun createEntity() = AnyTLSBean().applyDefaultValues()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, Key.NAME))
    private val serverAddress = pbm.add(PreferenceBinding(Type.Text, Key.SERVER_ADDRESS))
    private val serverPort = pbm.add(PreferenceBinding(Type.TextToInt, Key.SERVER_PORT))
    private val password = pbm.add(PreferenceBinding(Type.Text, Key.PASSWORD))
    private val sni = pbm.add(PreferenceBinding(Type.Text, Key.SNI))
    private val alpn = pbm.add(PreferenceBinding(Type.Text, Key.ALPN))
    private val certificates = pbm.add(PreferenceBinding(Type.Text, Key.CERTIFICATES))
    private val allowInsecure = pbm.add(PreferenceBinding(Type.Bool, Key.ALLOW_INSECURE))
    private val utlsFingerprint = pbm.add(PreferenceBinding(Type.Text, Key.UTLS_FINGERPRINT))
    private val realityPubKey = pbm.add(PreferenceBinding(Type.Text, Key.REALITY_PUB_KEY))
    private val realityShortId = pbm.add(PreferenceBinding(Type.Text, Key.REALITY_SHORT_ID))
    private val echConfig = pbm.add(PreferenceBinding(Type.Text, Key.ECH_CONFIG))
    private val echQueryServerName = pbm.add(PreferenceBinding(Type.Text, Key.ECH_QUERY_SERVER_NAME))
    private val idleSessionCheckInterval = pbm.add(PreferenceBinding(Type.Text, Key.IDLE_SESSION_CHECK_INTERVAL))
    private val idleSessionTimeout = pbm.add(PreferenceBinding(Type.Text, Key.IDLE_SESSION_TIMEOUT))
    private val minIdleSession = pbm.add(PreferenceBinding(Type.TextToInt, Key.MIN_IDLE_SESSION))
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
    private val clientMetadata = pbm.add(PreferenceBinding(Type.Text, Key.CLIENT_METADATA))

    override fun AnyTLSBean.init() {
        pbm.writeToCacheAll(this)
    }

    override fun AnyTLSBean.serialize() {
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.AnyTLS
    override val passwordKeys: Set<String> = setOf(Key.SERVER_PASSWORD)

    override fun isPreferenceVisible(key: String, store: ComposePreferenceStore): Boolean {
        val disableSni = store.getBoolean("disableSNI", false)
        val fragOn = store.getBoolean("tlsFragment", false)
        val recFragOn = store.getBoolean("tlsRecordFragment", false)
        return when (key) {
            "sni" -> !disableSni
            "realityShortId" -> store.getString("realityPubKey", "").isNotBlank()
            "tlsFragment" -> !recFragOn
            "tlsFragmentFallbackDelay" -> fragOn
            "tlsRecordFragment" -> !fragOn
            "tlsSpoofMethod" -> store.getString("tlsSpoof", "").isNotBlank()
            else -> true
        }
    }
}
