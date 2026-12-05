package io.nekohasekai.sagernet.fmt

import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet

enum class PluginEntry(
    val pluginId: String,
    val displayName: String,
    val packageName: String,
    val downloadSource: DownloadSource = DownloadSource(),
) {
    TrojanGo(
        "trojan-go-plugin",
        SagerNet.application.getString(R.string.action_trojan_go),
        "io.nekohasekai.sagernet.plugin.trojan_go",
    ),
    MieruProxy(
        "mieru-plugin",
        SagerNet.application.getString(R.string.action_mieru),
        "fr.husi.plugin.mieru",
        DownloadSource(
            playStore = false,
            fdroid = false,
            downloadLink = "https://github.com/xchacha20-poly1305/husi/releases?q=plugin-mieru",
        ),
    ),
    NaiveProxy(
        "naive-plugin",
        SagerNet.application.getString(R.string.action_naive),
        "io.nekohasekai.sagernet.plugin.naive",
        DownloadSource(
            playStore = false,
            fdroid = false,
            downloadLink = "https://github.com/klzgrad/naiveproxy/releases",
        ),
    ),
    Hysteria(
        "hysteria-plugin",
        SagerNet.application.getString(R.string.action_hysteria),
        "io.nekohasekai.sagernet.plugin.hysteria",
        DownloadSource(
            playStore = false,
            fdroid = false,
            downloadLink = "https://github.com/dyhkwong/Exclave/releases?q=hysteria-plugin-1",
        ),
    ),
    Hysteria2(
        "hysteria2-plugin",
        SagerNet.application.getString(R.string.action_hysteria) + " 2",
        "fr.husi.plugin.hysteria2",
        DownloadSource(
            playStore = false,
            fdroid = false,
            downloadLink = "https://github.com/xchacha20-poly1305/husi/releases?q=plugin-hysteria2",
        ),
    ),
    Juicity(
        "juicity-plugin",
        SagerNet.application.getString(R.string.action_juicity),
        "fr.husi.plugin.juicity",
        DownloadSource(
            playStore = false,
            fdroid = false,
            downloadLink = "https://github.com/xchacha20-poly1305/husi/releases?q=plugin-juicity",
        ),
    ),
    ShadowQUIC(
        "shadowquic-plugin",
        SagerNet.application.getString(R.string.action_shadowquic),
        "fr.husi.plugin.shadowquic",
        DownloadSource(
            playStore = false,
            fdroid = false,
            downloadLink = "https://github.com/xchacha20-poly1305/husi/releases?q=plugin-shadowquic",
        ),
    ),
    Xray(
        "xray-plugin",
        "Xray-core",
        "moe.meowbox.plugin.xray",
        DownloadSource(
            playStore = false,
            fdroid = false,
            downloadLink = "https://github.com/HatsuneMikuUwU/MeowBox/releases?q=plugin-xray",
        ),
    ),
    ;

    data class DownloadSource(
        val playStore: Boolean = true,
        val fdroid: Boolean = true,
        val downloadLink: String = "https://matsuridayo.github.io/",
    )

    companion object {
        fun find(name: String): PluginEntry? {
            for (pluginEntry in enumValues<PluginEntry>()) {
                if (name == pluginEntry.pluginId) {
                    return pluginEntry
                }
            }
            return null
        }
    }
}
