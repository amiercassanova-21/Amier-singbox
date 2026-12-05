package io.nekohasekai.sagernet.ui

import android.content.Intent
import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.fmt.xray.XrayConfigBuilder
import io.nekohasekai.sagernet.ui.background.screenContainerColor
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.navigation.FloatingBulletinHost
import io.nekohasekai.sagernet.ui.components.navigation.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.navigation.blurBackdropSource
import io.nekohasekai.sagernet.ui.components.navigation.floatingTopBarSpace
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import io.nekohasekai.sagernet.ui.components.preferences.PrefCategory
import io.nekohasekai.sagernet.ui.components.preferences.StoreListPref
import io.nekohasekai.sagernet.ui.components.preferences.rememberComposePreferenceStore

class ProtocolProviderActivity : ThemedActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setComposeContent {
            val context = LocalContext.current
            val store = rememberComposePreferenceStore(DataStore.configurationStore)
            val backdrop = rememberBlurBackdrop()
            val topSpace = floatingTopBarSpace()
            val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

            fun notifyNeedReload() {
                if (DataStore.serviceState.canStop) {
                    showComposeSnackbar(
                        message = context.getString(R.string.need_reload),
                        actionLabel = context.getString(R.string.apply),
                        onAction = { SagerNet.reloadService() },
                    )
                }
            }

            fun notifyXrayProviderSelected(selectedValue: String, xrayValue: String = "1") {
                if (selectedValue == xrayValue && !XrayConfigBuilder.isXrayPluginInstalled()) {
                    showComposeSnackbar(
                        message = context.getString(R.string.xray_plugin_not_installed_bulletin),
                        actionLabel = context.getString(R.string.plugin),
                        onAction = {
                            context.startActivity(Intent(context, PluginManagerActivity::class.java))
                        },
                    )
                } else {
                    notifyNeedReload()
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(screenContainerColor()),
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .blurBackdropSource(backdrop),
                    contentPadding = PaddingValues(
                        top = topSpace + 6.dp,
                        bottom = navBottom + 24.dp,
                    ),
                ) {
                    item(key = "sec_protocol_providers") {
                        PrefCategory(titleRes = R.string.protocol_providers) {
                            StoreListPref(
                                store = store,
                                key = Key.PROVIDER_VLESS,
                                icon = Icons.Rounded.Extension,
                                titleRes = R.string.provider_vless,
                                entriesRes = R.array.xray_provider_entry,
                                entryValuesRes = R.array.xray_provider_value,
                                defaultValue = "0",
                                position = ExpressiveGroupPosition.TOP,
                                onChanged = { notifyXrayProviderSelected(it, "1") },
                            )
                            StoreListPref(
                                store = store,
                                key = Key.PROVIDER_VMESS,
                                icon = Icons.Rounded.Extension,
                                titleRes = R.string.provider_vmess,
                                entriesRes = R.array.xray_provider_entry,
                                entryValuesRes = R.array.xray_provider_value,
                                defaultValue = "0",
                                onChanged = { notifyXrayProviderSelected(it, "1") },
                            )
                            StoreListPref(
                                store = store,
                                key = Key.PROVIDER_TROJAN,
                                icon = Icons.Rounded.Extension,
                                titleRes = R.string.provider_trojan,
                                entriesRes = R.array.xray_provider_entry,
                                entryValuesRes = R.array.xray_provider_value,
                                defaultValue = "0",
                                onChanged = { notifyXrayProviderSelected(it, "1") },
                            )
                            StoreListPref(
                                store = store,
                                key = Key.PROVIDER_SHADOWSOCKS,
                                icon = Icons.Rounded.Extension,
                                titleRes = R.string.provider_shadowsocks,
                                entriesRes = R.array.xray_provider_entry,
                                entryValuesRes = R.array.xray_provider_value,
                                defaultValue = "0",
                                onChanged = { notifyXrayProviderSelected(it, "1") },
                            )
                            StoreListPref(
                                store = store,
                                key = Key.PROVIDER_SOCKS,
                                icon = Icons.Rounded.Extension,
                                titleRes = R.string.provider_socks,
                                entriesRes = R.array.xray_provider_entry,
                                entryValuesRes = R.array.xray_provider_value,
                                defaultValue = "0",
                                onChanged = { notifyXrayProviderSelected(it, "1") },
                            )
                            StoreListPref(
                                store = store,
                                key = Key.PROVIDER_HTTP,
                                icon = Icons.Rounded.Extension,
                                titleRes = R.string.provider_http,
                                entriesRes = R.array.xray_provider_entry,
                                entryValuesRes = R.array.xray_provider_value,
                                defaultValue = "0",
                                onChanged = { notifyXrayProviderSelected(it, "1") },
                            )
                            StoreListPref(
                                store = store,
                                key = Key.PROVIDER_WIREGUARD,
                                icon = Icons.Rounded.Extension,
                                titleRes = R.string.provider_wireguard,
                                entriesRes = R.array.xray_provider_entry,
                                entryValuesRes = R.array.xray_provider_value,
                                defaultValue = "0",
                                onChanged = { notifyXrayProviderSelected(it, "1") },
                            )
                            StoreListPref(
                                store = store,
                                key = Key.PROVIDER_HYSTERIA2,
                                icon = Icons.Rounded.Extension,
                                titleRes = R.string.provider_hysteria2,
                                entriesRes = R.array.hysteria2_provider_entry,
                                entryValuesRes = R.array.hysteria2_provider_value,
                                defaultValue = "0",
                                onChanged = { notifyXrayProviderSelected(it, "2") },
                            )
                            StoreListPref(
                                store = store,
                                key = Key.PROVIDER_MASQUE,
                                icon = Icons.Rounded.Extension,
                                titleRes = R.string.provider_masque,
                                entriesRes = R.array.xray_provider_entry,
                                entryValuesRes = R.array.xray_provider_value,
                                defaultValue = "0",
                                onChanged = { notifyXrayProviderSelected(it, "1") },
                            )
                            StoreListPref(
                                store = store,
                                key = Key.PROVIDER_JUICITY,
                                icon = Icons.Rounded.Extension,
                                titleRes = R.string.provider_juicity,
                                entriesRes = R.array.plugin_provider_entry,
                                entryValuesRes = R.array.plugin_provider_value,
                                defaultValue = "0",
                                onChanged = { notifyNeedReload() },
                            )
                            StoreListPref(
                                store = store,
                                key = Key.PROVIDER_NAIVE,
                                icon = Icons.Rounded.Extension,
                                titleRes = R.string.provider_naive,
                                entriesRes = R.array.plugin_provider_entry,
                                entryValuesRes = R.array.plugin_provider_value,
                                defaultValue = "0",
                                position = ExpressiveGroupPosition.BOTTOM,
                                onChanged = { notifyNeedReload() },
                            )
                        }
                    }
                }

                FloatingTopBar(
                    backdrop = backdrop,
                    title = stringResource(R.string.protocol_providers),
                    onBack = ::finish,
                    modifier = Modifier.align(Alignment.TopCenter),
                )

                FloatingBulletinHost(
                    hostState = composeSnackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 16.dp),
                )
            }
        }
    }
}
