package io.nekohasekai.sagernet.ui.profile

import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.fmt.shadowquic.ShadowQUICBean
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ui.components.preferences.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class ShadowQUICSettingsActivity : ProfileSettingsActivity<ShadowQUICBean>() {

    override fun createEntity() = ShadowQUICBean().applyDefaultValues()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, Key.NAME))
    private val subProtocol = pbm.add(PreferenceBinding(Type.TextToInt, Key.SUB_PROTOCOL))
    private val serverAddress = pbm.add(PreferenceBinding(Type.Text, Key.SERVER_ADDRESS))
    private val serverPort = pbm.add(PreferenceBinding(Type.TextToInt, Key.SERVER_PORT))
    private val username = pbm.add(PreferenceBinding(Type.Text, Key.USERNAME))
    private val password = pbm.add(PreferenceBinding(Type.Text, Key.PASSWORD))
    private val sni = pbm.add(PreferenceBinding(Type.Text, Key.SNI))
    private val alpn = pbm.add(PreferenceBinding(Type.Text, Key.ALPN))
    private val initialMTU = pbm.add(PreferenceBinding(Type.TextToInt, Key.INITIAL_MTU))
    private val minimumMTU = pbm.add(PreferenceBinding(Type.TextToInt, Key.MINIMUM_MTU))
    private val congestionControl = pbm.add(PreferenceBinding(Type.Text, Key.CONGESTION_CONTROL))
    private val zeroRTT = pbm.add(PreferenceBinding(Type.Bool, Key.ZERO_RTT))
    private val udpOverStream = pbm.add(PreferenceBinding(Type.Bool, Key.UDP_OVER_STREAM))
    private val gso = pbm.add(PreferenceBinding(Type.Bool, Key.GSO))
    private val keepAliveInterval = pbm.add(PreferenceBinding(Type.TextToInt, Key.KEEP_ALIVE_INTERVAL))
    private val mtuDiscovery = pbm.add(PreferenceBinding(Type.Bool, Key.MTU_DISCOVERY))
    private val blackholeDetection = pbm.add(PreferenceBinding(Type.Bool, Key.BLACKHOLE_DETECTION))
    private val hopInterval = pbm.add(PreferenceBinding(Type.Text, Key.SERVER_HOP_INTERVAL))
    private val hopIntervalJitter = pbm.add(PreferenceBinding(Type.Text, Key.HOP_INTERVAL_JITTER))
    private val extraPaths = pbm.add(PreferenceBinding(Type.Text, Key.EXTRA_PATHS))
    private val maxPaths = pbm.add(PreferenceBinding(Type.TextToInt, Key.MAX_PATHS))
    private val certificates = pbm.add(PreferenceBinding(Type.Text, Key.CERTIFICATES))

    override fun ShadowQUICBean.init() {
        pbm.writeToCacheAll(this)
    }

    override fun ShadowQUICBean.serialize() {
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.ShadowQUIC
    override val passwordKeys: Set<String> = setOf("password")

    override fun isPreferenceVisible(key: String, store: ComposePreferenceStore): Boolean {
        val isSunny = (store.getString("subProtocol", "0").toIntOrNull() ?: 0) == ShadowQUICBean.SUB_PROTOCOL_SUNNY_QUIC
        return when (key) {
            "hopInterval" -> !isSunny
            "hopIntervalJitter" -> !isSunny && store.getString("hopInterval", "").isNotBlank()
            "blackholeDetection" -> !isSunny && store.getBoolean("mtuDiscovery", false)
            "extraPaths", "certificates" -> isSunny
            "maxPaths" -> isSunny && store.getString("extraPaths", "").isNotBlank()
            else -> true
        }
    }
}
