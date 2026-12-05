package io.nekohasekai.sagernet.ui.profile
import android.os.Bundle
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.fmt.snell.SnellBean
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ui.components.preferences.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class SnellSettingsActivity : ProfileSettingsActivity<SnellBean>() {

    override fun createEntity() = SnellBean().applyDefaultValues()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, Key.NAME))
    private val serverAddress = pbm.add(PreferenceBinding(Type.Text, Key.SERVER_ADDRESS))
    private val serverPort = pbm.add(PreferenceBinding(Type.TextToInt, Key.SERVER_PORT))
    private val psk = pbm.add(PreferenceBinding(Type.Text, Key.PSK))
    private val userKey = pbm.add(PreferenceBinding(Type.Text, Key.USER_KEY))
    private val version = pbm.add(PreferenceBinding(Type.TextToInt, Key.VERSION))
    private val network = pbm.add(PreferenceBinding(Type.Text, Key.NETWORK))
    private val obfsMode = pbm.add(PreferenceBinding(Type.Text, Key.OBFS_MODE))
    private val obfsHost = pbm.add(PreferenceBinding(Type.Text, Key.OBFS_HOST))
    private val mode = pbm.add(PreferenceBinding(Type.Text, Key.MODE))
    private val reuse = pbm.add(PreferenceBinding(Type.Bool, Key.REUSE))

    override fun SnellBean.init() {
        pbm.writeToCacheAll(this)
    }

    override fun SnellBean.serialize() {
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.Snell
    override val passwordKeys: Set<String> = setOf("psk", "userKey")

    override fun isPreferenceVisible(key: String, store: ComposePreferenceStore): Boolean {
        val isV6 = (store.getString("version", "4").toIntOrNull() ?: 4) == 6
        val obfsMode = store.getString("obfsMode", "")
        return when (key) {
            "mode" -> isV6

            "obfsMode" -> !isV6

            "obfsHost" -> !isV6 && obfsMode.isNotBlank() &&
                !obfsMode.equals("none", ignoreCase = true) &&
                !obfsMode.equals("off", ignoreCase = true)

            else -> true
        }
    }
}
