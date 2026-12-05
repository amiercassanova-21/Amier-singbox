package io.nekohasekai.sagernet.ui.profile

import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.fmt.tailscale.TailscaleBean
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ui.components.preferences.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class TailscaleSettingsActivity : ProfileSettingsActivity<TailscaleBean>() {

    override fun createEntity() = TailscaleBean().applyDefaultValues()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, Key.NAME))
    private val stateDirectory = pbm.add(PreferenceBinding(Type.Text, Key.STATE_DIRECTORY))
    private val authKey = pbm.add(PreferenceBinding(Type.Text, Key.AUTH_KEY))
    private val controlURL = pbm.add(PreferenceBinding(Type.Text, Key.CONTROL_URL))
    private val ephemeral = pbm.add(PreferenceBinding(Type.Bool, Key.EPHEMERAL))
    private val hostname = pbm.add(PreferenceBinding(Type.Text, Key.HOSTNAME))
    private val acceptRoutes = pbm.add(PreferenceBinding(Type.Bool, Key.ACCEPT_ROUTES))
    private val exitNode = pbm.add(PreferenceBinding(Type.Text, Key.EXIT_NODE))
    private val exitNodeAllowLANAccess = pbm.add(PreferenceBinding(Type.Bool, Key.EXIT_NODE_ALLOW_LAN_ACCESS))
    private val advertiseRoutes = pbm.add(PreferenceBinding(Type.Text, Key.ADVERTISE_ROUTES))
    private val advertiseExitNode = pbm.add(PreferenceBinding(Type.Bool, Key.ADVERTISE_EXIT_NODE))
    private val advertiseTags = pbm.add(PreferenceBinding(Type.Text, Key.ADVERTISE_TAGS))
    private val listenPort = pbm.add(PreferenceBinding(Type.TextToInt, Key.LISTEN_PORT))
    private val taildropDirectory = pbm.add(PreferenceBinding(Type.Text, Key.TAILDROP_DIRECTORY))
    private val sshServer = pbm.add(PreferenceBinding(Type.Bool, Key.SSH_SERVER))
    private val relayServerPort = pbm.add(PreferenceBinding(Type.TextToInt, Key.RELAY_SERVER_PORT))
    private val relayServerStaticEndpoints = pbm.add(PreferenceBinding(Type.Text, Key.RELAY_SERVER_STATIC_ENDPOINTS))
    private val onDemand = pbm.add(PreferenceBinding(Type.Bool, Key.ON_DEMAND))

    override fun TailscaleBean.init() {
        pbm.writeToCacheAll(this)
    }

    override fun TailscaleBean.serialize() {
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.Tailscale
    override val passwordKeys: Set<String> = setOf("authKey")

    override fun isPreferenceVisible(key: String, store: ComposePreferenceStore): Boolean = when (key) {
        "exitNodeAllowLANAccess" -> store.getString("exitNode", "").isNotBlank()
        else -> true
    }
}
