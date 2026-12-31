package io.nekohasekai.sagernet.amier.proxy

import io.nekohasekai.sagernet.database.ProxyEntity
import io.nekohasekai.sagernet.fmt.xray.XrayConfigBuilder
import io.nekohasekai.sagernet.plugin.PluginManager

/** Plugin yang dibutuhkan akun; pilihannya sama dengan `BoxInstance.init`. */
object PluginNeed {
    fun pluginOf(entity: ProxyEntity): String? = when {
        !entity.needExternal() -> null
        XrayConfigBuilder.shouldUseXrayPlugin(entity) -> XrayConfigBuilder.PLUGIN_ID
        else -> when (entity.type) {
            ProxyEntity.TYPE_TROJAN_GO -> "trojan-go-plugin"
            ProxyEntity.TYPE_MIERU -> "mieru-plugin"
            ProxyEntity.TYPE_SHADOWQUIC -> "shadowquic-plugin"
            ProxyEntity.TYPE_JUICITY -> "juicity-plugin"
            ProxyEntity.TYPE_NAIVE -> "naive-plugin"
            ProxyEntity.TYPE_HYSTERIA -> if (entity.hysteriaBean?.protocolVersion == 2) "hysteria2-plugin" else "hysteria-plugin"
            else -> null
        }
    }

    /** Pemeriksa untuk banyak akun sekaligus: tiap plugin hanya dicari sekali. */
    class Checker {
        private val found = HashMap<String, Boolean>()

        fun ready(entity: ProxyEntity): Boolean {
            entity.customPluginBean?.takeIf { entity.type == ProxyEntity.TYPE_CUSTOM_PLUGIN }?.let { bean ->
                return found.getOrPut("custom:${bean.pluginId}") {
                    runCatching { PluginManager.resolveCustomPluginExecutable(bean.pluginId) }.isSuccess
                }
            }
            val plugin = pluginOf(entity) ?: return true
            return found.getOrPut(plugin) { runCatching { PluginManager.init(plugin) != null }.getOrDefault(false) }
        }
    }
}
