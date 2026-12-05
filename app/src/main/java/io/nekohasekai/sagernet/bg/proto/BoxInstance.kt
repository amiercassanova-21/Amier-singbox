package io.nekohasekai.sagernet.bg.proto

import android.os.SystemClock
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.bg.AbstractInstance
import io.nekohasekai.sagernet.bg.GuardedProcessPool
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.ProxyEntity
import io.nekohasekai.sagernet.fmt.ConfigBuildResult
import io.nekohasekai.sagernet.fmt.buildConfig
import io.nekohasekai.sagernet.fmt.xray.XrayConfigBuilder
import io.nekohasekai.sagernet.fmt.hysteria.HysteriaBean
import io.nekohasekai.sagernet.fmt.hysteria.buildHysteria1Config
import io.nekohasekai.sagernet.fmt.hysteria.buildHysteria2Config
import io.nekohasekai.sagernet.fmt.juicity.JuicityBean
import io.nekohasekai.sagernet.fmt.juicity.buildJuicityConfig
import io.nekohasekai.sagernet.fmt.mieru.MieruBean
import io.nekohasekai.sagernet.fmt.mieru.buildMieruConfig
import io.nekohasekai.sagernet.fmt.naive.NaiveBean
import io.nekohasekai.sagernet.fmt.naive.buildNaiveConfig
import io.nekohasekai.sagernet.fmt.plugin.CustomPluginBean
import io.nekohasekai.sagernet.fmt.plugin.CustomPluginRenderContext
import io.nekohasekai.sagernet.fmt.plugin.buildCustomPluginConfig
import io.nekohasekai.sagernet.fmt.plugin.renderCommandArgs
import io.nekohasekai.sagernet.fmt.plugin.renderEnvironment
import io.nekohasekai.sagernet.fmt.plugin.sanitizedConfigFileName
import io.nekohasekai.sagernet.fmt.shadowquic.ShadowQUICBean
import io.nekohasekai.sagernet.fmt.shadowquic.buildShadowQUICConfig
import io.nekohasekai.sagernet.fmt.trojan_go.TrojanGoBean
import io.nekohasekai.sagernet.fmt.trojan_go.buildTrojanGoConfig
import io.nekohasekai.sagernet.ktx.*
import io.nekohasekai.sagernet.plugin.PluginManager
import java.io.File
import kotlinx.coroutines.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import libcore.BoxInstance
import libcore.Libcore
import libcore.OverrideOptions
import moe.matsuri.nb4a.net.LocalResolverImpl

abstract class BoxInstance(
    val profile: ProxyEntity,
) : AbstractInstance {

    lateinit var config: ConfigBuildResult
    lateinit var box: BoxInstance

    val pluginPath = hashMapOf<String, PluginManager.InitResult>()
    val pluginConfigs = hashMapOf<Int, Pair<Int, String>>()
    val externalInstances = hashMapOf<Int, AbstractInstance>()
    open lateinit var processes: GuardedProcessPool
    private var cacheFiles = ArrayList<File>()
    fun isInitialized(): Boolean = ::config.isInitialized && ::box.isInitialized

    protected fun initPlugin(name: String): PluginManager.InitResult = pluginPath.getOrPut(name) { PluginManager.init(name)!! }

    protected open fun buildConfig() {
        config = buildConfig(profile)
        DataStore.mixedInboundAuthed = DataStore.mixedInboundHasAuth
    }

    protected open suspend fun loadConfig() {
        box = withContext(Dispatchers.IO) {
            Libcore.newSingBoxInstanceWithOverride(
                config.config,
                LocalResolverImpl,
                OverrideOptions().apply {
                    autoRedirect = DataStore.autoRedirect
                },
            )
        }
    }

    open suspend fun init() {
        buildConfig()
        for ((chain) in config.externalIndex) {
            chain.entries.forEachIndexed { index, (port, profile) ->
                val bean = profile.requireBean()
                if (XrayConfigBuilder.shouldUseXrayPlugin(profile)) {
                    initPlugin(XrayConfigBuilder.PLUGIN_ID)
                    pluginConfigs[port] = profile.type to XrayConfigBuilder.buildConfig(bean, port)
                    return@forEachIndexed
                }
                when (bean) {
                    is TrojanGoBean -> {
                        initPlugin("trojan-go-plugin")
                        pluginConfigs[port] = profile.type to bean.buildTrojanGoConfig(port)
                    }

                    is MieruBean -> {
                        initPlugin("mieru-plugin")
                        pluginConfigs[port] = profile.type to bean.buildMieruConfig(port)
                    }

                    is ShadowQUICBean -> {
                        initPlugin("shadowquic-plugin")
                        pluginConfigs[port] = profile.type to bean.buildShadowQUICConfig(port) { ext ->
                            File(
                                app.cacheDir,
                                "shadowquic_" + SystemClock.elapsedRealtime() + "." + ext,
                            ).apply {
                                parentFile?.mkdirs()
                                cacheFiles.add(this)
                            }
                        }
                    }

                    is NaiveBean -> {
                        initPlugin("naive-plugin")
                        pluginConfigs[port] = profile.type to bean.buildNaiveConfig(port)
                    }

                    is JuicityBean -> {
                        initPlugin("juicity-plugin")
                        pluginConfigs[port] = profile.type to bean.buildJuicityConfig(port)
                    }

                    is CustomPluginBean -> {
                        val res = PluginManager.resolveCustomPluginExecutable(bean.pluginId)
                        pluginPath[bean.pluginId.trim()] = res
                        pluginConfigs[port] = profile.type to bean.buildCustomPluginConfig(
                            port = port,
                            cacheDir = app.cacheDir.absolutePath,
                        )
                    }

                    is HysteriaBean -> {
                        if (bean.protocolVersion == 2) {
                            initPlugin("hysteria2-plugin")
                            pluginConfigs[port] = profile.type to bean.buildHysteria2Config(port) { ext ->
                                File(
                                    app.cacheDir,
                                    "hysteria2_" + SystemClock.elapsedRealtime() + "." + ext,
                                ).apply {
                                    parentFile?.mkdirs()
                                    cacheFiles.add(this)
                                }
                            }
                        } else {
                            initPlugin("hysteria-plugin")
                            pluginConfigs[port] = profile.type to bean.buildHysteria1Config(port) {
                                File(
                                    app.cacheDir,
                                    "hysteria_" + SystemClock.elapsedRealtime() + ".ca",
                                ).apply {
                                    parentFile?.mkdirs()
                                    cacheFiles.add(this)
                                }
                            }
                        }
                    }
                }
            }
        }
        loadConfig()
    }

    override fun launch() {
        // TODO move, this is not box
        val cacheDir = File(SagerNet.application.cacheDir, "tmpcfg")
        cacheDir.mkdirs()

        for ((chain) in config.externalIndex) {
            chain.entries.forEachIndexed { index, (port, profile) ->
                val bean = profile.requireBean()
                val needChain = index != chain.size - 1
                val (profileType, config) = pluginConfigs[port] ?: (0 to "")

                when {
                    externalInstances.containsKey(port) -> {
                        externalInstances[port]!!.launch()
                    }

                    XrayConfigBuilder.shouldUseXrayPlugin(profile) -> {
                        val configFile = File(
                            cacheDir,
                            "xray_" + SystemClock.elapsedRealtime() + ".json",
                        )
                        configFile.parentFile?.mkdirs()
                        configFile.writeText(config)
                        cacheFiles.add(configFile)

                        val assetDir = SagerNet.application.getExternalFilesDir(null)?.absolutePath
                            ?: SagerNet.application.filesDir.absolutePath
                        val envMap = mutableMapOf(
                            "XRAY_LOCATION_ASSET" to assetDir,
                            "XRAY_LOCATION_CERT" to assetDir,
                        )
                        val commands = mutableListOf(
                            initPlugin(XrayConfigBuilder.PLUGIN_ID).path,
                            "run",
                            "-c",
                            configFile.absolutePath,
                        )
                        processes.start(commands, envMap)
                    }

                    bean is TrojanGoBean -> {
                        val configFile = File(
                            cacheDir,
                            "trojan_go_" + SystemClock.elapsedRealtime() + ".json",
                        )
                        configFile.parentFile?.mkdirs()
                        configFile.writeText(config)
                        cacheFiles.add(configFile)

                        val commands = mutableListOf(
                            initPlugin("trojan-go-plugin").path,
                            "-config",
                            configFile.absolutePath,
                        )

                        processes.start(commands)
                    }

                    bean is MieruBean -> {
                        val configFile = File(
                            cacheDir,
                            "mieru_" + SystemClock.elapsedRealtime() + ".json",
                        )

                        configFile.parentFile?.mkdirs()
                        configFile.writeText(config)
                        cacheFiles.add(configFile)

                        val envMap = mutableMapOf<String, String>()
                        envMap["MIERU_CONFIG_JSON_FILE"] = configFile.absolutePath
                        envMap["MIERU_PROTECT_PATH"] = "protect_path"

                        val commands = mutableListOf(
                            initPlugin("mieru-plugin").path,
                            "run",
                        )

                        processes.start(commands, envMap)
                    }

                    bean is ShadowQUICBean -> {
                        val configFile = File(
                            cacheDir,
                            "shadowquic_" + SystemClock.elapsedRealtime() + ".json",
                        )

                        configFile.parentFile?.mkdirs()
                        configFile.writeText(config)
                        cacheFiles.add(configFile)

                        val commands = mutableListOf(
                            initPlugin("shadowquic-plugin").path,
                            "-c",
                            configFile.absolutePath,
                        )

                        processes.start(commands)
                    }

                    bean is NaiveBean -> {
                        val configFile = File(
                            cacheDir,
                            "naive_" + SystemClock.elapsedRealtime() + ".json",
                        )

                        configFile.parentFile?.mkdirs()
                        configFile.writeText(config)
                        cacheFiles.add(configFile)

                        val envMap = mutableMapOf<String, String>()

                        if (bean.certificates.isNotBlank()) {
                            val certFile = File(
                                cacheDir,
                                "naive_" + SystemClock.elapsedRealtime() + ".crt",
                            )

                            certFile.parentFile?.mkdirs()
                            certFile.writeText(bean.certificates)
                            cacheFiles.add(certFile)

                            envMap["SSL_CERT_FILE"] = certFile.absolutePath
                        }

                        val commands = mutableListOf(
                            initPlugin("naive-plugin").path,
                            configFile.absolutePath,
                        )

                        processes.start(commands, envMap)
                    }

                    bean is JuicityBean -> {
                        val configFile = File(
                            cacheDir,
                            "juicity_" + SystemClock.elapsedRealtime() + ".json",
                        )

                        configFile.parentFile?.mkdirs()
                        configFile.writeText(config)
                        cacheFiles.add(configFile)

                        val commands = mutableListOf(
                            initPlugin("juicity-plugin").path,
                            "run",
                            "-c",
                            configFile.absolutePath,
                        )

                        processes.start(commands)
                    }

                    bean is CustomPluginBean -> {
                        var configPath = ""
                        if (config.isNotEmpty()) {
                            val configFile = File(cacheDir, bean.sanitizedConfigFileName(port))
                            configFile.parentFile?.mkdirs()
                            configFile.writeText(config)
                            cacheFiles.add(configFile)
                            configPath = configFile.absolutePath
                        }
                        val ctx = CustomPluginRenderContext(
                            port = port,
                            shouldProtect = bean.supportProtect == true,
                            logLevel = DataStore.logLevel,
                            cacheDir = cacheDir.absolutePath,
                            configFileToken = configPath,
                        )
                        val exePath = pluginPath[bean.pluginId.trim()]?.path
                            ?: PluginManager.resolveCustomPluginExecutable(bean.pluginId).path
                        val commands = mutableListOf(exePath).apply {
                            addAll(bean.renderCommandArgs(ctx))
                        }
                        val envMap = bean.renderEnvironment(ctx).toMutableMap()
                        processes.start(commands, envMap)
                    }

                    bean is HysteriaBean -> {
                        val configFile = File(
                            cacheDir,
                            "hysteria_" + SystemClock.elapsedRealtime() + ".json",
                        )

                        configFile.parentFile?.mkdirs()
                        configFile.writeText(config)
                        cacheFiles.add(configFile)

                        val envMap = mutableMapOf("HYSTERIA_DISABLE_UPDATE_CHECK" to "1")
                        val commands = if (bean.protocolVersion == 2) {
                            mutableListOf(
                                initPlugin("hysteria2-plugin").path,
                                "client",
                                "-c",
                                configFile.absolutePath,
                            )
                        } else {
                            mutableListOf(
                                initPlugin("hysteria-plugin").path,
                                "--no-check",
                                "--config",
                                configFile.absolutePath,
                                "--log-level",
                                when {
                                    DataStore.logLevel >= 6 -> "trace"
                                    DataStore.logLevel == 5 -> "debug"
                                    DataStore.logLevel == 4 -> "info"
                                    else -> "warn"
                                },
                                "client",
                            )
                        }

                        if (bean.protocolVersion != 2 && bean.protocol == HysteriaBean.PROTOCOL_FAKETCP) {
                            commands.addAll(0, listOf("su", "-c"))
                        }

                        processes.start(commands, envMap)
                    }
                }
            }
        }

        box.start()
    }

    @Suppress("EXPERIMENTAL_API_USAGE")
    override fun close() {
        for (instance in externalInstances.values) {
            runCatching {
                instance.close()
            }
        }

        cacheFiles.removeAll {
            it.delete()
            true
        }

        if (::processes.isInitialized) processes.close(GlobalScope + Dispatchers.IO)

        if (::box.isInitialized) {
            box.close()
        }
    }
}
