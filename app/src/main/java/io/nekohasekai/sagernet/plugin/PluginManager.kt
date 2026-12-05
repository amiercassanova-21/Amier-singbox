package io.nekohasekai.sagernet.plugin

import android.content.pm.ComponentInfo
import android.content.pm.ProviderInfo
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.bg.BaseService
import io.nekohasekai.sagernet.ktx.Logs
import java.io.File
import java.io.FileNotFoundException
import moe.matsuri.nb4a.plugin.Plugins

object PluginManager {

    class PluginNotFoundException(val plugin: String) :
        FileNotFoundException(plugin),
        BaseService.ExpectedException {
        override fun getLocalizedMessage() = SagerNet.application.getString(R.string.plugin_unknown, plugin)
    }

    class CustomPluginNotApprovedException(val pluginId: String) :
        IllegalStateException("Custom plugin not approved: $pluginId"),
        BaseService.ExpectedException {
        override fun getLocalizedMessage() = "Custom plugin '$pluginId' is not in Approved Custom Plugin IDs"
    }

    fun resolveCustomPluginExecutable(pluginId: String): InitResult {
        val normalizedId = pluginId.trim()
        require(normalizedId.isNotEmpty()) { "Custom plugin ID is blank" }
        val approved = io.nekohasekai.sagernet.database.DataStore.approvedCustomPluginIds
            .lines()
            .flatMap { it.split(",") }
            .map { it.trim() }
            .filterTo(HashSet()) { it.isNotEmpty() }
        if (normalizedId !in approved) {
            throw CustomPluginNotApprovedException(normalizedId)
        }
        return init(normalizedId) ?: throw PluginNotFoundException(normalizedId)
    }

    data class InitResult(
        val path: String,
        val info: ProviderInfo,
    )

    @Throws(Throwable::class)
    fun init(pluginId: String): InitResult? {
        if (pluginId.isEmpty()) return null
        var throwable: Throwable? = null

        try {
            val result = initNative(pluginId)
            if (result != null) return result
        } catch (t: Throwable) {
            throwable = t
            Logs.w(t)
        }

        throw throwable ?: PluginNotFoundException(pluginId)
    }

    private fun initNative(pluginId: String): InitResult? {
        val info = Plugins.getPlugin(pluginId) ?: return null

        // internal so
        if (info.applicationInfo == null) {
            try {
                initNativeInternal(pluginId)?.let { return InitResult(it, info) }
            } catch (t: Throwable) {
                Logs.w("initNativeInternal failed", t)
            }
            return null
        }

        try {
            initNativeFaster(info)?.let { return InitResult(it, info) }
        } catch (t: Throwable) {
            Logs.w("initNativeFaster failed", t)
        }

        Logs.w("Init native returns empty result")
        return null
    }

    private fun initNativeInternal(pluginId: String): String? {
        fun soIfExist(soName: String): String? {
            val f = File(SagerNet.application.applicationInfo.nativeLibraryDir, soName)
            if (f.canExecute()) {
                return f.absolutePath
            }
            return null
        }
        return when (pluginId) {
            "hysteria-plugin" -> soIfExist("libhysteria.so")
            "hysteria2-plugin" -> soIfExist("libhysteria2.so")
            "juicity-plugin" -> soIfExist("libjuicity.so")
            "naive-plugin" -> soIfExist("libnaive.so")
            "mieru-plugin" -> soIfExist("libmieru.so")
            "shadowquic-plugin" -> soIfExist("libshadowquic.so")
            "xray-plugin" -> soIfExist("libxray.so")
            else -> null
        }
    }

    private fun initNativeFaster(provider: ProviderInfo): String? = provider.loadString(Plugins.METADATA_KEY_EXECUTABLE_PATH)
        ?.let { relativePath ->
            File(provider.applicationInfo.nativeLibraryDir).resolve(relativePath).apply {
                check(canExecute())
            }.absolutePath
        }

    @Suppress("DEPRECATION")
    fun ComponentInfo.loadString(key: String) = when (val value = metaData.get(key)) {
        is String -> value

        is Int -> SagerNet.application.packageManager.getResourcesForApplication(applicationInfo)
            .getString(value)

        null -> null

        else -> error("meta-data $key has invalid type ${value.javaClass}")
    }
}
