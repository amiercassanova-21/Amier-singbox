package io.nekohasekai.sagernet.ui.profile

import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.fmt.openvpn.OpenVPNBean
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ui.components.preferences.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class OpenVPNSettingsActivity : ProfileSettingsActivity<OpenVPNBean>() {

    override fun createEntity() = OpenVPNBean().applyDefaultValues()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, Key.NAME))
    private val serverAddress = pbm.add(PreferenceBinding(Type.Text, Key.SERVER_ADDRESS))
    private val serverPort = pbm.add(PreferenceBinding(Type.TextToInt, Key.SERVER_PORT))
    private val network = pbm.add(PreferenceBinding(Type.Text, Key.NETWORK))
    private val username = pbm.add(PreferenceBinding(Type.Text, Key.USERNAME))
    private val password = pbm.add(PreferenceBinding(Type.Text, Key.PASSWORD))
    private val cipher = pbm.add(PreferenceBinding(Type.Text, Key.CIPHER))
    private val dataCiphers = pbm.add(PreferenceBinding(Type.Text, Key.DATA_CIPHERS))
    private val auth = pbm.add(PreferenceBinding(Type.Text, Key.AUTH))
    private val compression = pbm.add(PreferenceBinding(Type.Text, Key.COMPRESSION))
    private val redirectGateway = pbm.add(PreferenceBinding(Type.Bool, Key.REDIRECT_GATEWAY))
    private val mtu = pbm.add(PreferenceBinding(Type.TextToInt, Key.MTU))
    private val serverName = pbm.add(PreferenceBinding(Type.Text, Key.SERVER_NAME))
    private val certificate = pbm.add(PreferenceBinding(Type.Text, Key.CERTIFICATE))
    private val clientCertificate = pbm.add(PreferenceBinding(Type.Text, Key.CLIENT_CERTIFICATE))
    private val clientKey = pbm.add(PreferenceBinding(Type.Text, Key.CLIENT_KEY))
    private val peerFingerprint = pbm.add(PreferenceBinding(Type.Text, Key.PEER_FINGERPRINT))
    private val controlWrapType = pbm.add(PreferenceBinding(Type.Text, Key.CONTROL_WRAP_TYPE))
    private val controlWrapKey = pbm.add(PreferenceBinding(Type.Text, Key.CONTROL_WRAP_KEY))
    private val controlWrapDirection = pbm.add(PreferenceBinding(Type.Text, Key.CONTROL_WRAP_DIRECTION))
    private val serverNameType = pbm.add(PreferenceBinding(Type.Text, Key.SERVER_NAME_TYPE))
    private val remoteCertificateKU = pbm.add(PreferenceBinding(Type.Text, Key.REMOTE_CERTIFICATE_KU))
    private val remoteCertificateEKU = pbm.add(PreferenceBinding(Type.Text, Key.REMOTE_CERTIFICATE_EKU))
    private val udpMapping = pbm.add(PreferenceBinding(Type.Text, Key.UDP_MAPPING))
    private val udpFiltering = pbm.add(PreferenceBinding(Type.Text, Key.UDP_FILTERING))
    private val udpNatMax = pbm.add(PreferenceBinding(Type.TextToInt, Key.UDP_NAT_MAX))
    private val onDemand = pbm.add(PreferenceBinding(Type.Bool, Key.ON_DEMAND))

    override fun OpenVPNBean.init() {
        pbm.writeToCacheAll(this)
    }

    override fun OpenVPNBean.serialize() {
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.OpenVPN
    override val passwordKeys: Set<String> = setOf("password", "clientKey", "controlWrapKey")

    override fun isPreferenceVisible(key: String, store: ComposePreferenceStore): Boolean = when (key) {
        "serverNameType" -> store.getString("serverName", "").isNotBlank()
        "controlWrapKey", "controlWrapDirection" -> store.getString("controlWrapType", "").isNotBlank()
        else -> true
    }
}
