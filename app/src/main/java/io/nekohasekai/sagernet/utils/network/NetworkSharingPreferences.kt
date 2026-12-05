package io.nekohasekai.sagernet.utils.network

import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.database.DataStore

internal object NetworkSharingPreferences {
    fun load() = NetworkSharingSettings(
        mode = when (DataStore.serviceMode) {
            Key.MODE_ROOT -> SharingMode.ROOT
            Key.MODE_PROXY -> SharingMode.PROXY
            else -> SharingMode.VPN
        },
        allowAccess = DataStore.allowAccess,
    )

    fun save(enabled: Boolean) {
        val changed = NetworkSharingPolicy.change(load(), enabled)
        DataStore.allowAccess = changed.allowAccess
    }
}
