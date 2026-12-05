package io.nekohasekai.sagernet.ui.profile
import android.os.Bundle
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.fmt.wireguard.WireGuardBean
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class WireGuardSettingsActivity : ProfileSettingsActivity<WireGuardBean>() {

    override fun createEntity() = WireGuardBean()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, Key.NAME))
    private val serverAddress = pbm.add(PreferenceBinding(Type.Text, Key.SERVER_ADDRESS))
    private val serverPort = pbm.add(PreferenceBinding(Type.TextToInt, Key.SERVER_PORT))
    private val localAddress = pbm.add(PreferenceBinding(Type.Text, Key.LOCAL_ADDRESS))
    private val privateKey = pbm.add(PreferenceBinding(Type.Text, Key.PRIVATE_KEY))
    private val peerPublicKey = pbm.add(PreferenceBinding(Type.Text, Key.PEER_PUBLIC_KEY))
    private val peerPreSharedKey = pbm.add(PreferenceBinding(Type.Text, Key.PEER_PRE_SHARED_KEY))
    private val mtu = pbm.add(PreferenceBinding(Type.TextToInt, Key.MTU))
    private val reserved = pbm.add(PreferenceBinding(Type.Text, Key.RESERVED))
    private val listenPort = pbm.add(PreferenceBinding(Type.TextToInt, Key.LISTEN_PORT))
    private val persistentKeepaliveInterval = pbm.add(PreferenceBinding(Type.TextToInt, Key.PERSISTENT_KEEPALIVE_INTERVAL))
    private val udpTimeout = pbm.add(PreferenceBinding(Type.Text, Key.UDP_TIMEOUT))
    private val udpMapping = pbm.add(PreferenceBinding(Type.Text, Key.UDP_MAPPING))
    private val udpFiltering = pbm.add(PreferenceBinding(Type.Text, Key.UDP_FILTERING))
    private val udpNatMax = pbm.add(PreferenceBinding(Type.TextToInt, Key.UDP_NAT_MAX))
    private val onDemand = pbm.add(PreferenceBinding(Type.Bool, Key.ON_DEMAND))
    private val remoteDNS = pbm.add(PreferenceBinding(Type.Text, Key.REMOTE_DNS_PROFILE))
    private val finalMask = pbm.add(PreferenceBinding(Type.Text, Key.FINAL_MASK))

    override fun WireGuardBean.init() {
        pbm.writeToCacheAll(this)
    }

    override fun WireGuardBean.serialize() {
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.WireGuard
    override val passwordKeys: Set<String> = setOf(Key.SERVER_PRIVATE_KEY)
}
