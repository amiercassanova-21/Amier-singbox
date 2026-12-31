package io.nekohasekai.sagernet.ui.tools

import io.nekohasekai.sagernet.amier.ui.theme.raised
import androidx.compose.ui.graphics.Color
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.ui.background.screenContainerColor
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.ExpressiveSurfaceItem
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.navigation.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.navigation.blurBackdropSource
import io.nekohasekai.sagernet.ui.components.navigation.floatingTopBarSpace
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import io.nekohasekai.sagernet.utils.network.HotspotKind
import io.nekohasekai.sagernet.utils.network.InterfaceKind
import io.nekohasekai.sagernet.utils.network.NetworkInterfaceInfo
import io.nekohasekai.sagernet.utils.network.NetworkInterfacesPolicy
import io.nekohasekai.sagernet.utils.network.NetworkInterfacesSnapshot
import io.nekohasekai.sagernet.utils.network.ProxyListenerInfo
import io.nekohasekai.sagernet.utils.network.SharingWarning
import androidx.compose.material3.LinearWavyProgressIndicator
import io.nekohasekai.sagernet.ui.components.ExpressiveSwitch
import io.nekohasekai.sagernet.ui.components.navigation.FloatingBulletinHost
import androidx.compose.material3.IconButtonDefaults

@Composable
internal fun NetworkInterfacesScreen(
    snapshot: NetworkInterfacesSnapshot,
    listeners: List<ProxyListenerInfo>,
    loading: Boolean,
    connected: Boolean,
    localNetworkAllowed: Boolean,
    sharingChecked: Boolean,
    sharingEnabled: Boolean,
    sharingBusy: Boolean,
    warnings: List<SharingWarning>,
    @StringRes status: Int?,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onSharingChanged: (Boolean) -> Unit,
    onCopy: (String) -> Unit,
) {
    val backdrop = rememberBlurBackdrop()
    val topSpace = floatingTopBarSpace()

    Scaffold(
        containerColor = screenContainerColor(),
        snackbarHost = { FloatingBulletinHost(snackbar, backdrop = backdrop) },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .blurBackdropSource(backdrop),
                contentPadding = PaddingValues(
                    top = topSpace + 16.dp,
                    bottom = padding.calculateBottomPadding() + 24.dp,
                    start = 16.dp,
                    end = 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (loading || sharingBusy) {
                    item(key = "progress") {
                        LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }

                item(key = "sharing_card") {
                    Surface(
                        modifier = Modifier.fillMaxWidth().raised(),
                        color = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                    Column {
                                        Text(
                                            text = stringResource(R.string.network_interfaces_sharing_title),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = stringResource(R.string.network_interfaces_sharing_summary),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                ExpressiveSwitch(
                                    checked = sharingChecked,
                                    onCheckedChange = onSharingChanged,
                                    enabled = sharingEnabled,
                                )
                            }

                            if (status != null) {
                                Text(
                                    text = stringResource(status),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }

                            warnings.forEach { warning ->
                                Text(
                                    text = warningText(warning),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }

                if (snapshot.partial) {
                    item(key = "partial_banner") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = stringResource(R.string.network_interfaces_partial),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(14.dp),
                            )
                        }
                    }
                }

                if (connected && listeners.isNotEmpty()) {
                    item(key = "listeners_header") {
                        Text(
                            text = stringResource(R.string.network_interfaces_listeners),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    itemsIndexed(listeners, key = { idx, l -> "listener_${idx}_${l.listen}_${l.port}" }) { index, listener ->
                        val endpoint = NetworkInterfacesPolicy.endpoint(listener.listen, listener.port)
                        val pos = when {
                            listeners.size == 1 -> ExpressiveGroupPosition.SINGLE
                            index == 0 -> ExpressiveGroupPosition.TOP
                            index == listeners.lastIndex -> ExpressiveGroupPosition.BOTTOM
                            else -> ExpressiveGroupPosition.MIDDLE
                        }
                        ExpressiveSurfaceItem(
                            position = pos,
                            onClick = { onCopy(endpoint) },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = endpoint,
                                        fontFamily = FontFamily.Monospace,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    val meta = buildList {
                                        add(listener.type.uppercase())
                                        if (listener.tag.isNotBlank()) add(listener.tag)
                                        if (listener.authentication) add("Auth")
                                        if (listener.tls) add("TLS")
                                    }.joinToString(" • ")
                                    Text(
                                        text = meta,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = stringResource(android.R.string.copy),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }

                item(key = "interfaces_header") {
                    Text(
                        text = stringResource(R.string.network_interfaces_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }

                if (!loading && snapshot.interfaces.isEmpty()) {
                    item(key = "empty_interfaces") {
                        Text(
                            text = stringResource(R.string.network_interfaces_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    itemsIndexed(snapshot.interfaces, key = { _, info -> info.name }) { index, info ->
                        val pos = when {
                            snapshot.interfaces.size == 1 -> ExpressiveGroupPosition.SINGLE
                            index == 0 -> ExpressiveGroupPosition.TOP
                            index == snapshot.interfaces.lastIndex -> ExpressiveGroupPosition.BOTTOM
                            else -> ExpressiveGroupPosition.MIDDLE
                        }
                        InterfaceCard(
                            info = info,
                            listeners = listeners,
                            localNetworkAllowed = localNetworkAllowed,
                            position = pos,
                            onCopy = onCopy,
                        )
                    }
                }
            }

            FloatingTopBar(
                title = stringResource(R.string.network_interfaces_title),
                onBack = onBack,
                backdrop = backdrop,
                modifier = Modifier.align(Alignment.TopCenter),
                actions = {
                    IconButton(onClick = hapticClick { onRefresh() }, shapes = IconButtonDefaults.shapes()) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.network_interfaces_refresh),
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun InterfaceCard(
    info: NetworkInterfaceInfo,
    listeners: List<ProxyListenerInfo>,
    localNetworkAllowed: Boolean,
    position: ExpressiveGroupPosition,
    onCopy: (String) -> Unit,
) {
    ExpressiveSurfaceItem(position = position) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = info.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                val tags = buildList {
                    when (info.hotspot) {
                        HotspotKind.CONFIRMED -> add(stringResource(R.string.network_interfaces_hotspot))
                        HotspotKind.POSSIBLE -> add(stringResource(R.string.network_interfaces_hotspot_possible))
                        HotspotKind.NONE -> Unit
                    }
                    add(
                        when (info.kind) {
                            InterfaceKind.WIFI -> "Wi-Fi"
                            InterfaceKind.ETHERNET -> "Ethernet"
                            InterfaceKind.CELLULAR -> "Cellular"
                            InterfaceKind.VPN -> "VPN"
                            InterfaceKind.OTHER -> if (info.loopback) "Loopback" else "Other"
                        },
                    )
                    if (info.up == true) {
                        add("UP")
                    } else if (info.up == false) {
                        add("DOWN")
                    }
                }.joinToString(" • ")
                Text(
                    text = tags,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (info.up == true) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            val metaParts = buildList {
                info.mtu?.let { add("MTU $it") }
                info.mac?.let { add("MAC $it") }
            }
            if (metaParts.isNotEmpty()) {
                Text(
                    text = metaParts.joinToString(" • "),
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            info.addresses.forEach { ip ->
                val cidr = ip.prefixLength?.let { "${ip.address}/$it" } ?: ip.address
                val matchingEndpoints = if (localNetworkAllowed && NetworkInterfacesPolicy.canShare(info, ip)) {
                    listeners.filter { NetworkInterfacesPolicy.matches(it, info, ip) }
                        .map { NetworkInterfacesPolicy.endpoint(ip.address, it.port) }
                        .distinct()
                } else {
                    emptyList()
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = hapticClick { onCopy(ip.address) })
                        .padding(vertical = 3.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = cidr,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(android.R.string.copy),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )
                }

                matchingEndpoints.forEach { endpoint ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = hapticClick { onCopy(endpoint) })
                            .padding(start = 12.dp, top = 2.dp, bottom = 2.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Proxy → $endpoint",
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(android.R.string.copy),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }

            if (info.dns.isNotEmpty()) {
                Text(
                    text = "DNS: ${info.dns.joinToString()}",
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun warningText(warning: SharingWarning): String = stringResource(
    when (warning) {
        SharingWarning.LAN_DISABLED -> R.string.network_interfaces_warning_lan_disabled
        SharingWarning.PERMISSION -> R.string.network_interfaces_warning_permission
        SharingWarning.CUSTOM_CONFIG -> R.string.network_interfaces_warning_custom_config
        SharingWarning.NOT_APPLIED -> R.string.network_interfaces_warning_not_applied
    },
)
