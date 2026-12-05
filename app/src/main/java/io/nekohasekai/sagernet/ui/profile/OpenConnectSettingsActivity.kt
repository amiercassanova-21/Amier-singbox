package io.nekohasekai.sagernet.ui.profile

import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.fmt.openconnect.OpenConnectBean
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ui.components.preferences.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class OpenConnectSettingsActivity : ProfileSettingsActivity<OpenConnectBean>() {

    override fun createEntity() = OpenConnectBean().applyDefaultValues()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, Key.NAME))
    private val server = pbm.add(PreferenceBinding(Type.Text, Key.SERVER))
    private val flavor = pbm.add(PreferenceBinding(Type.Text, Key.FLAVOR))
    private val username = pbm.add(PreferenceBinding(Type.Text, Key.USERNAME))
    private val password = pbm.add(PreferenceBinding(Type.Text, Key.PASSWORD))
    private val authGroup = pbm.add(PreferenceBinding(Type.Text, Key.AUTH_GROUP))
    private val reportedOS = pbm.add(PreferenceBinding(Type.Text, Key.REPORTED_OS))
    private val userAgent = pbm.add(PreferenceBinding(Type.Text, Key.USER_AGENT))
    private val allowInsecureCrypto = pbm.add(PreferenceBinding(Type.Bool, Key.ALLOW_INSECURE_CRYPTO))
    private val tlsInsecure = pbm.add(PreferenceBinding(Type.Bool, Key.TLS_INSECURE))
    private val tlsServerName = pbm.add(PreferenceBinding(Type.Text, Key.TLS_SERVER_NAME))
    private val tlsPeerFingerprint = pbm.add(PreferenceBinding(Type.Text, Key.TLS_PEER_FINGERPRINT))
    private val certificateAuthority = pbm.add(PreferenceBinding(Type.Text, Key.CERTIFICATE_AUTHORITY))
    private val clientCertificate = pbm.add(PreferenceBinding(Type.Text, Key.CLIENT_CERTIFICATE))
    private val clientKey = pbm.add(PreferenceBinding(Type.Text, Key.CLIENT_KEY))
    private val clientKeyPassword = pbm.add(PreferenceBinding(Type.Text, Key.CLIENT_KEY_PASSWORD))
    private val localHostname = pbm.add(PreferenceBinding(Type.Text, Key.LOCAL_HOSTNAME))
    private val mcaCertificate = pbm.add(PreferenceBinding(Type.Text, Key.MCA_CERTIFICATE))
    private val mcaKey = pbm.add(PreferenceBinding(Type.Text, Key.MCA_KEY))
    private val mcaKeyPassword = pbm.add(PreferenceBinding(Type.Text, Key.MCA_KEY_PASSWORD))
    private val cookie = pbm.add(PreferenceBinding(Type.Text, Key.COOKIE))
    private val clientVersion = pbm.add(PreferenceBinding(Type.Text, Key.CLIENT_VERSION))
    private val tokenMode = pbm.add(PreferenceBinding(Type.Text, Key.TOKEN_MODE))
    private val tokenSecret = pbm.add(PreferenceBinding(Type.Text, Key.TOKEN_SECRET))
    private val tokenPin = pbm.add(PreferenceBinding(Type.Text, Key.TOKEN_PIN))
    private val tokenDeviceId = pbm.add(PreferenceBinding(Type.Text, Key.TOKEN_DEVICE_ID))
    private val mobilePlatformVersion = pbm.add(PreferenceBinding(Type.Text, Key.MOBILE_PLATFORM_VERSION))
    private val mobileDeviceType = pbm.add(PreferenceBinding(Type.Text, Key.MOBILE_DEVICE_TYPE))
    private val mobileDeviceUniqueId = pbm.add(PreferenceBinding(Type.Text, Key.MOBILE_DEVICE_UNIQUE_ID))
    private val csdWrapperPath = pbm.add(PreferenceBinding(Type.Text, Key.CSD_WRAPPER_PATH))
    private val hipWrapperPath = pbm.add(PreferenceBinding(Type.Text, Key.HIP_WRAPPER_PATH))
    private val tnccWrapperPath = pbm.add(PreferenceBinding(Type.Text, Key.TNCC_WRAPPER_PATH))
    private val fortinetHostCheck = pbm.add(PreferenceBinding(Type.Text, Key.FORTINET_HOST_CHECK))
    private val noUdp = pbm.add(PreferenceBinding(Type.Bool, Key.NO_UDP))
    private val dtlsLocalPort = pbm.add(PreferenceBinding(Type.TextToInt, Key.DTLS_LOCAL_PORT))
    private val compressionDisabled = pbm.add(PreferenceBinding(Type.Bool, Key.COMPRESSION_DISABLED))
    private val compressionMode = pbm.add(PreferenceBinding(Type.Text, Key.COMPRESSION_MODE))
    private val ipv6Disabled = pbm.add(PreferenceBinding(Type.Bool, Key.IPV6_DISABLED))
    private val httpKeepAliveDisabled = pbm.add(PreferenceBinding(Type.Bool, Key.HTTP_KEEP_ALIVE_DISABLED))
    private val xmlPostDisabled = pbm.add(PreferenceBinding(Type.Bool, Key.XML_POST_DISABLED))
    private val externalAuthDisabled = pbm.add(PreferenceBinding(Type.Bool, Key.EXTERNAL_AUTH_DISABLED))
    private val passwordAuthenticationDisabled = pbm.add(PreferenceBinding(Type.Bool, Key.PASSWORD_AUTHENTICATION_DISABLED))
    private val tcpKeepAliveEnabled = pbm.add(PreferenceBinding(Type.Bool, Key.TCP_KEEP_ALIVE_ENABLED))
    private val pfs = pbm.add(PreferenceBinding(Type.Bool, Key.PFS))
    private val mtu = pbm.add(PreferenceBinding(Type.TextToInt, Key.MTU))
    private val baseMtu = pbm.add(PreferenceBinding(Type.TextToInt, Key.BASE_MTU))
    private val dpdInterval = pbm.add(PreferenceBinding(Type.Text, Key.DPD_INTERVAL))
    private val reconnectTimeout = pbm.add(PreferenceBinding(Type.Text, Key.RECONNECT_TIMEOUT))
    private val trojanInterval = pbm.add(PreferenceBinding(Type.Text, Key.TROJAN_INTERVAL))
    private val queueLength = pbm.add(PreferenceBinding(Type.TextToInt, Key.QUEUE_LENGTH))
    private val udpTimeout = pbm.add(PreferenceBinding(Type.Text, Key.UDP_TIMEOUT))
    private val udpMapping = pbm.add(PreferenceBinding(Type.Text, Key.UDP_MAPPING))
    private val udpFiltering = pbm.add(PreferenceBinding(Type.Text, Key.UDP_FILTERING))
    private val udpNatMax = pbm.add(PreferenceBinding(Type.TextToInt, Key.UDP_NAT_MAX))
    private val onDemand = pbm.add(PreferenceBinding(Type.Bool, Key.ON_DEMAND))

    override fun OpenConnectBean.init() {
        pbm.writeToCacheAll(this)
    }

    override fun OpenConnectBean.serialize() {
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.OpenConnect
    override val passwordKeys: Set<String> = setOf(Key.PASSWORD, Key.CLIENT_KEY, Key.CLIENT_KEY_PASSWORD, Key.MCA_KEY, Key.MCA_KEY_PASSWORD, Key.COOKIE, Key.TOKEN_SECRET, Key.TOKEN_PIN)

    override fun isPreferenceVisible(key: String, store: ComposePreferenceStore): Boolean = when (key) {
        "clientKeyPassword" -> store.getString("clientKey", "").isNotBlank()
        "mcaKeyPassword" -> store.getString("mcaKey", "").isNotBlank()
        else -> true
    }
}
