package moe.matsuri.nb4a.proxy.byedpi

import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas
import io.nekohasekai.sagernet.ui.profile.ProfileSettingsActivity
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class ByeDPISettingsActivity : ProfileSettingsActivity<ByeDPIBean>() {

    override fun createEntity() = ByeDPIBean()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, Key.NAME))
    private val cliStrategy = pbm.add(PreferenceBinding(Type.Text, Key.CLI_STRATEGY))

    override fun ByeDPIBean.init() {
        pbm.writeToCacheAll(this)
    }

    override fun ByeDPIBean.serialize() {
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.ByeDPI
}
