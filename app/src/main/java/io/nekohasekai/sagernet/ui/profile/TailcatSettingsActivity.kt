package io.nekohasekai.sagernet.ui.profile

import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.fmt.tailscale.TailcatBean
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class TailcatSettingsActivity : ProfileSettingsActivity<TailcatBean>() {

    override fun createEntity() = TailcatBean().applyDefaultValues()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, Key.NAME))
    private val privateKey = pbm.add(PreferenceBinding(Type.Text, Key.PRIVATE_KEY))
    private val serverPublicKey = pbm.add(PreferenceBinding(Type.Text, Key.SERVER_PUBLIC_KEY))
    private val serverDiscoKey = pbm.add(PreferenceBinding(Type.Text, Key.SERVER_DISCO_KEY))
    private val preSharedKey = pbm.add(PreferenceBinding(Type.Text, Key.PRE_SHARED_KEY))
    private val derpMapURL = pbm.add(PreferenceBinding(Type.Text, Key.DERP_MAP_URL))
    private val derpRegion = pbm.add(PreferenceBinding(Type.TextToInt, Key.DERP_REGION))
    private val derpServers = pbm.add(PreferenceBinding(Type.Text, Key.DERP_SERVERS))

    override fun TailcatBean.init() {
        pbm.writeToCacheAll(this)
    }

    override fun TailcatBean.serialize() {
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.Tailcat
    override val passwordKeys: Set<String> = setOf("privateKey", "preSharedKey")
}
