package moe.matsuri.nb4a.proxy.shadowtls

import android.os.Bundle
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.ui.components.preferences.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas
import io.nekohasekai.sagernet.ui.profile.ProfileSettingsActivity
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class ShadowTLSSettingsActivity : ProfileSettingsActivity<ShadowTLSBean>() {

    override fun createEntity() = ShadowTLSBean()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, Key.NAME))
    private val serverAddress = pbm.add(PreferenceBinding(Type.Text, Key.SERVER_ADDRESS))
    private val serverPort = pbm.add(PreferenceBinding(Type.TextToInt, Key.SERVER_PORT))
    private val password = pbm.add(PreferenceBinding(Type.Text, Key.PASSWORD))
    private val version = pbm.add(PreferenceBinding(Type.TextToInt, Key.VERSION))
    private val sni = pbm.add(PreferenceBinding(Type.Text, Key.SNI))
    private val alpn = pbm.add(PreferenceBinding(Type.Text, Key.ALPN))
    private val certificates = pbm.add(PreferenceBinding(Type.Text, Key.CERTIFICATES))
    private val allowInsecure = pbm.add(PreferenceBinding(Type.Bool, Key.ALLOW_INSECURE))
    private val utlsFingerprint = pbm.add(PreferenceBinding(Type.Text, Key.UTLS_FINGERPRINT))

    override fun ShadowTLSBean.init() {
        pbm.writeToCacheAll(this)
    }

    override fun ShadowTLSBean.serialize() {
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.ShadowTLS
    override val passwordKeys: Set<String> = setOf(Key.SERVER_PASSWORD)

    override fun isPreferenceVisible(key: String, store: ComposePreferenceStore): Boolean {
        if (key == "password") {
            return (store.getString("version", "3").toIntOrNull() ?: 3) >= 2
        }
        return true
    }
}
