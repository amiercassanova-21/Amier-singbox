package io.nekohasekai.sagernet.ui.profile

import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.fmt.plugin.CustomPluginBean
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ui.components.dialogs.parseApprovedPluginIds
import io.nekohasekai.sagernet.ui.components.preferences.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class CustomPluginSettingsActivity : ProfileSettingsActivity<CustomPluginBean>() {

    override fun createEntity() = CustomPluginBean().applyDefaultValues()

    private val pbm = PreferenceBindingManager()
    private val name = pbm.add(PreferenceBinding(Type.Text, Key.NAME))
    private val pluginId = pbm.add(PreferenceBinding(Type.Text, Key.PLUGIN_ID))
    private val commandArgs = pbm.add(PreferenceBinding(Type.Text, Key.COMMAND_ARGS))
    private val configFileName = pbm.add(PreferenceBinding(Type.Text, Key.CONFIG_FILE_NAME))
    private val config = pbm.add(PreferenceBinding(Type.Text, Key.CONFIG))
    private val environment = pbm.add(PreferenceBinding(Type.Text, Key.ENVIRONMENT))
    private val supportProtect = pbm.add(PreferenceBinding(Type.Bool, Key.SUPPORT_PROTECT))
    private val serverAddress = pbm.add(PreferenceBinding(Type.Text, Key.SERVER_ADDRESS))
    private val serverPort = pbm.add(PreferenceBinding(Type.TextToInt, Key.SERVER_PORT))

    override fun CustomPluginBean.init() {
        pbm.writeToCacheAll(this)
    }

    override fun CustomPluginBean.serialize() {
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.CustomPlugin

    override fun resolvePreferenceListOptions(
        key: String,
        store: ComposePreferenceStore,
    ): Pair<List<String>, List<String>>? {
        if (key != "pluginId") return null
        val approvedIds = parseApprovedPluginIds(DataStore.approvedCustomPluginIds).sorted()
        val current = store.getString("pluginId", "").trim()
        val entries = mutableListOf<String>()
        val values = mutableListOf<String>()
        if (current.isNotEmpty() && current !in approvedIds) {
            entries += getString(R.string.custom_plugin_not_approved_summary, current)
            values += current
        }
        for (id in approvedIds) {
            entries += id
            values += id
        }
        return entries to values
    }
}
