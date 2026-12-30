package io.nekohasekai.sagernet.ui

import libcore.HTTPClient
import android.os.Bundle
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.BackupManager
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ktx.onMainDispatcher
import io.nekohasekai.sagernet.ktx.readableMessage
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.ui.background.screenContainerColor
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.navigation.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.navigation.blurBackdropSource
import io.nekohasekai.sagernet.ui.components.navigation.floatingTopBarSpace
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import io.nekohasekai.sagernet.ui.components.preferences.PrefActionRow
import io.nekohasekai.sagernet.ui.components.preferences.PrefCategory
import io.nekohasekai.sagernet.ui.components.preferences.StoreEditTextPref
import io.nekohasekai.sagernet.ui.components.preferences.rememberComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.navigation.FloatingBulletinHost

class WebDAVSettingsActivity : ThemedActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setComposeContent {
            val store = rememberComposePreferenceStore(DataStore.configurationStore)

            val backdrop = rememberBlurBackdrop()
            val topSpace = floatingTopBarSpace()
            Scaffold(
                containerColor = screenContainerColor(),
                snackbarHost = { FloatingBulletinHost(composeSnackbarHostState) },
            ) { padding ->
                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .blurBackdropSource(backdrop),
                        contentPadding = PaddingValues(
                            top = topSpace + 6.dp,
                            bottom = padding.calculateBottomPadding() + 8.dp,
                        ),
                    ) {
                        item {
                            PrefCategory(titleRes = R.string.webdav_settings) {
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.WEBDAV_SERVER,
                                    titleRes = R.string.webdav_server,
                                    icon = Icons.Rounded.CloudQueue,
                                    position = ExpressiveGroupPosition.TOP,
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.WEBDAV_USERNAME,
                                    titleRes = R.string.webdav_username,
                                    icon = Icons.Rounded.Person,
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.WEBDAV_PASSWORD,
                                    titleRes = R.string.webdav_password,
                                    icon = Icons.Rounded.Password,
                                    isPassword = true,
                                )
                                StoreEditTextPref(
                                    store = store,
                                    key = Key.WEBDAV_PATH,
                                    titleRes = R.string.webdav_path,
                                    defaultValue = "AmierSingbox",
                                    icon = Icons.Rounded.FolderOpen,
                                )
                                PrefActionRow(
                                    title = stringResource(R.string.webdav_test),
                                    icon = Icons.Rounded.NetworkCheck,
                                    position = ExpressiveGroupPosition.BOTTOM,
                                    onClick = {
                                        val server = store.getString(Key.WEBDAV_SERVER).trim()
                                        val user = store.getString(Key.WEBDAV_USERNAME)
                                        val pass = store.getString(Key.WEBDAV_PASSWORD)
                                        if (server.isBlank()) {
                                            showComposeSnackbar("WebDAV server URL is empty")
                                            return@PrefActionRow
                                        }
                                        runOnDefaultDispatcher {
                                            var client: HTTPClient? = null
                                            try {
                                                client = BackupManager.newWebDavClient(server)
                                                val auth = BackupManager.webDavAuthHeader(user, pass)
                                                val resp = client.newRequest().apply {
                                                    if (DataStore.allowInsecureOnRequest) allowInsecure()
                                                    setURL(server)
                                                    setMethod("OPTIONS")
                                                    setUserAgent("AmierSingbox")
                                                    if (auth != null) setHeader("Authorization", auth)
                                                }.executeRaw()
                                                runCatching { resp.content }
                                                onMainDispatcher {
                                                    showComposeSnackbar("HTTP ${resp.status}")
                                                }
                                            } catch (e: Exception) {
                                                onMainDispatcher {
                                                    showComposeSnackbar(e.readableMessage)
                                                }
                                            } finally {
                                                client?.close()
                                            }
                                        }
                                    },
                                )
                            }
                        }
                    }
                    FloatingTopBar(
                        title = stringResource(R.string.webdav_settings),
                        onBack = { finish() },
                        backdrop = backdrop,
                        modifier = Modifier.align(Alignment.TopCenter),
                    )
                }
            }
        }
    }
}
