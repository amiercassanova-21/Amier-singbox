package io.nekohasekai.sagernet.ui.profile

import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.fmt.wireguard.AmneziaWGBean
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class AmneziaWGSettingsActivity : ProfileSettingsActivity<AmneziaWGBean>() {

    override fun createEntity() = AmneziaWGBean()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, Key.NAME))
    private val serverAddress = pbm.add(PreferenceBinding(Type.Text, Key.SERVER_ADDRESS))
    private val serverPort = pbm.add(PreferenceBinding(Type.TextToInt, Key.SERVER_PORT))
    private val localAddress = pbm.add(PreferenceBinding(Type.Text, Key.LOCAL_ADDRESS))
    private val privateKey = pbm.add(PreferenceBinding(Type.Text, Key.PRIVATE_KEY))
    private val peerPublicKey = pbm.add(PreferenceBinding(Type.Text, Key.PEER_PUBLIC_KEY))
    private val peerPreSharedKey = pbm.add(PreferenceBinding(Type.Text, Key.PEER_PRE_SHARED_KEY))
    private val peerPersistentKeepalive = pbm.add(PreferenceBinding(Type.Text, Key.PEER_PERSISTENT_KEEPALIVE))
    private val mtu = pbm.add(PreferenceBinding(Type.TextToInt, Key.MTU))
    private val reserved = pbm.add(PreferenceBinding(Type.Text, Key.RESERVED))
    private val jc = pbm.add(PreferenceBinding(Type.TextToInt, Key.JC))
    private val jmin = pbm.add(PreferenceBinding(Type.TextToInt, Key.JMIN))
    private val jmax = pbm.add(PreferenceBinding(Type.TextToInt, Key.JMAX))
    private val s1 = pbm.add(PreferenceBinding(Type.TextToInt, Key.S1))
    private val s2 = pbm.add(PreferenceBinding(Type.TextToInt, Key.S2))
    private val h1 = pbm.add(PreferenceBinding(Type.Text, Key.H1))
    private val h2 = pbm.add(PreferenceBinding(Type.Text, Key.H2))
    private val s3 = pbm.add(PreferenceBinding(Type.TextToInt, Key.S3))
    private val s4 = pbm.add(PreferenceBinding(Type.TextToInt, Key.S4))
    private val h3 = pbm.add(PreferenceBinding(Type.Text, Key.H3))
    private val h4 = pbm.add(PreferenceBinding(Type.Text, Key.H4))
    private val i1 = pbm.add(PreferenceBinding(Type.Text, Key.I1))
    private val i2 = pbm.add(PreferenceBinding(Type.Text, Key.I2))
    private val i3 = pbm.add(PreferenceBinding(Type.Text, Key.I3))
    private val i4 = pbm.add(PreferenceBinding(Type.Text, Key.I4))
    private val i5 = pbm.add(PreferenceBinding(Type.Text, Key.I5))
    private val headerProtectionKey = pbm.add(PreferenceBinding(Type.Text, Key.HEADER_PROTECTION_KEY))
    private val contentPaddingAddition = pbm.add(PreferenceBinding(Type.Text, Key.CONTENT_PADDING_ADDITION))
    private val rekeyAfterTime = pbm.add(PreferenceBinding(Type.Text, Key.REKEY_AFTER_TIME))
    private val rekeyTimeout = pbm.add(PreferenceBinding(Type.Text, Key.REKEY_TIMEOUT))
    private val rejectAfterTime = pbm.add(PreferenceBinding(Type.Text, Key.REJECT_AFTER_TIME))
    private val keepaliveTimeout = pbm.add(PreferenceBinding(Type.Text, Key.KEEPALIVE_TIMEOUT))
    private val maxHandshakeAttempts = pbm.add(PreferenceBinding(Type.Text, Key.MAX_HANDSHAKE_ATTEMPTS))
    private val randomTrailers = pbm.add(PreferenceBinding(Type.Bool, Key.RANDOM_TRAILERS))
    private val disableCookies = pbm.add(PreferenceBinding(Type.Bool, Key.DISABLE_COOKIES))

    override fun AmneziaWGBean.init() {
        pbm.writeToCacheAll(this)
    }

    override fun AmneziaWGBean.serialize() {
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.AmneziaWG
    override val passwordKeys: Set<String> = setOf("privateKey", "peerPreSharedKey", "headerProtectionKey")
}
