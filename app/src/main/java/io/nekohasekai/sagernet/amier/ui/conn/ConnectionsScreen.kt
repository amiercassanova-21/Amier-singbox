package io.nekohasekai.sagernet.amier.ui.conn

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.amier.conn.AppConns
import io.nekohasekai.sagernet.amier.conn.Conn
import io.nekohasekai.sagernet.amier.conn.ConnFilter
import io.nekohasekai.sagernet.amier.conn.ConnList
import io.nekohasekai.sagernet.amier.conn.SiteConns
import io.nekohasekai.sagernet.amier.conn.groupByApp
import io.nekohasekai.sagernet.amier.conn.parseConnections
import io.nekohasekai.sagernet.amier.format.formatAmount
import io.nekohasekai.sagernet.amier.format.formatRate
import io.nekohasekai.sagernet.amier.rules.AmierRules
import io.nekohasekai.sagernet.amier.rules.SiteRules
import io.nekohasekai.sagernet.amier.ui.theme.HeaderButton
import io.nekohasekai.sagernet.amier.ui.theme.LocalAmierPalette
import io.nekohasekai.sagernet.amier.ui.theme.RaisedGroup
import io.nekohasekai.sagernet.amier.ui.theme.ScreenHeader
import io.nekohasekai.sagernet.amier.ui.theme.raised
import io.nekohasekai.sagernet.amier.ui.theme.raisedClick
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ktx.onMainDispatcher
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.ui.components.dialogs.AppModalBottomSheet
import io.nekohasekai.sagernet.ui.components.navigation.LocalBottomInset
import io.nekohasekai.sagernet.utils.PackageCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private fun amount(bytes: Long) = formatAmount(bytes).let { "${it.first} ${it.second}" }

@Composable
private fun duration(seconds: Long): String = when {
    seconds < 60 -> stringResource(R.string.amier_duration_seconds, seconds.toInt())
    seconds < 3600 -> stringResource(R.string.amier_duration_minutes, (seconds / 60).toInt())
    else -> stringResource(R.string.amier_duration_hours, (seconds / 3600).toInt(), (seconds % 3600 / 60).toInt())
}

/**
 * Layar Koneksi: siapa sedang membuka situs apa. [load] mengambil daftar dari proses VPN (null = tidak bisa ditanya),
 * [close] memutus koneksi menurut nomornya (kosong = semua).
 */
@Composable
fun ConnectionsScreen(
    connected: Boolean,
    rxRate: Long,
    txRate: Long,
    load: (closed: Boolean) -> String?,
    close: (ids: List<String>) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
) {
    val palette = LocalAmierPalette.current
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var filter by remember { mutableStateOf(ConnFilter.ALL) }
    var list by remember { mutableStateOf(ConnList(0, emptyList())) }
    var openCount by remember { mutableStateOf(0) }
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var openApp by remember { mutableStateOf<String?>(null) }
    var openSite by remember { mutableStateOf<String?>(null) }
    var refresh by remember { mutableStateOf(0) }
    val history = filter == ConnFilter.CLOSED
    val systemName = stringResource(R.string.amier_conn_system)
    fun label(packageName: String) = if (packageName.isEmpty()) systemName else PackageCache.loadLabel(packageName)

    LaunchedEffect(connected, history, refresh) {
        if (!connected) {
            list = ConnList(0, emptyList())
            openCount = 0
            return@LaunchedEffect
        }
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                withContext(Dispatchers.IO) {
                    PackageCache.awaitLoadSync()
                    runCatching { load(history)?.let(::parseConnections) }.getOrNull()
                }?.let {
                    list = it
                    if (!history) openCount = it.total
                }
                delay(2_000)
            }
        }
    }
    val apps = remember(list, filter, query) { groupByApp(list.items, filter, query, ::label) }

    fun cut(ids: List<String>) {
        close(ids)
        openSite = null
        onShowMessage(context.getString(R.string.amier_conn_closed))
        refresh++
    }

    fun skipVpn(site: String) {
        openSite = null
        openApp = null
        runOnDefaultDispatcher {
            val added = AmierRules.addSite(site)
            if (added && !DataStore.globalMode && DataStore.serviceState.canStop) SagerNet.reloadService()
            onMainDispatcher { onShowMessage(context.getString(if (added) R.string.amier_site_added else R.string.amier_site_exists, site)) }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .imePadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = LocalBottomInset.current + 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ScreenHeader(stringResource(R.string.amier_connections), onBack) {
                HeaderButton(onClick = {
                    searching = !searching
                    query = ""
                }) {
                    Icon(if (searching) Icons.Rounded.Close else Icons.Rounded.Search, stringResource(R.string.search), tint = palette.accent)
                }
            }
        }
        if (searching) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.amier_conn_search)) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        item {
            Row(Modifier.fillMaxWidth().raised().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.amier_conn_open), color = palette.muted, style = MaterialTheme.typography.labelMedium)
                    Text(
                        stringResource(R.string.amier_conn_count, openCount),
                        color = palette.text,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(stringResource(R.string.amier_conn_now), color = palette.muted, style = MaterialTheme.typography.labelMedium)
                    Text("↓ " + formatRate(rxRate), color = palette.accent, style = MaterialTheme.typography.labelLarge)
                    Text("↑ " + formatRate(txRate), color = palette.success, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    ConnFilter.ALL to R.string.amier_conn_all,
                    ConnFilter.VPN to R.string.amier_conn_vpn,
                    ConnFilter.DIRECT to R.string.amier_conn_direct,
                    ConnFilter.CLOSED to R.string.amier_conn_history,
                ).forEach { (value, text) ->
                    Chip(stringResource(text), filter == value) {
                        if ((value == ConnFilter.CLOSED) != history) list = ConnList(0, emptyList())
                        filter = value
                    }
                }
            }
        }
        if (apps.isEmpty()) {
            item {
                Text(
                    stringResource(
                        when {
                            !connected -> R.string.amier_conn_disconnected
                            query.isNotBlank() -> R.string.amier_conn_not_found
                            else -> R.string.amier_conn_empty
                        },
                    ),
                    color = palette.muted,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                )
            }
        }
        items(apps, key = { it.packageName }) { app ->
            Row(
                Modifier.fillMaxWidth().raisedClick { openApp = app.packageName }.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppIcon(app.packageName)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(label(app.packageName), color = palette.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(stringResource(R.string.amier_conn_sites, app.sites.size, amount(app.bytes)), color = palette.muted, style = MaterialTheme.typography.labelMedium)
                }
                Spacer(Modifier.width(8.dp))
                RouteChip(app.conns)
                Icon(Icons.Rounded.ChevronRight, null, tint = palette.muted)
            }
        }
        if (!history && list.items.isNotEmpty()) {
            item {
                DangerRow(stringResource(R.string.amier_conn_close_all)) { cut(emptyList()) }
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.amier_conn_close_note), color = palette.muted, style = MaterialTheme.typography.bodySmall)
            }
        }
    }

    openApp?.let { packageName ->
        // Tetap memakai data terbaru; bila semua koneksinya sudah tertutup, lembar ini menutup sendiri.
        val app = remember(list) { groupByApp(list.items, ConnFilter.ALL, "") { "" }.firstOrNull { it.packageName == packageName } }
        if (app == null) {
            LaunchedEffect(Unit) {
                openApp = null
                openSite = null
            }
            return@let
        }
        val site = app.sites.firstOrNull { it.host == openSite }
        AppModalBottomSheet(onDismissRequest = {
            openApp = null
            openSite = null
        }) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (site == null) {
                    AppSheet(app, label(packageName), history, onSite = { openSite = it }, onClose = {
                        openApp = null
                        cut(app.conns.map { it.id })
                    })
                } else {
                    SiteSheet(site, label(packageName), history, onBack = { openSite = null }, onClose = { cut(site.conns.map { it.id }) }, onSkipVpn = ::skipVpn)
                }
            }
        }
    }
}

@Composable
private fun AppSheet(app: AppConns, name: String, history: Boolean, onSite: (String) -> Unit, onClose: () -> Unit) {
    val palette = LocalAmierPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        AppIcon(app.packageName)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(name, color = palette.text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(amount(app.bytes), color = palette.muted, style = MaterialTheme.typography.bodySmall)
        }
    }
    RaisedGroup {
        app.sites.forEachIndexed { i, site ->
            if (i > 0) HorizontalDivider(color = palette.border)
            Row(
                Modifier.fillMaxWidth().clickable { onSite(site.host) }.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(site.host, color = palette.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        listOf(routeName(site.conns), duration(site.seconds), amount(site.bytes)).joinToString(" · "),
                        color = palette.muted,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                Icon(Icons.Rounded.ChevronRight, null, tint = palette.muted)
            }
        }
    }
    if (!history) DangerRow(stringResource(R.string.amier_conn_close_app, name), onClose)
}

@Composable
private fun SiteSheet(site: SiteConns, appName: String, history: Boolean, onBack: () -> Unit, onClose: () -> Unit, onSkipVpn: (String) -> Unit) {
    val palette = LocalAmierPalette.current
    ScreenHeader(site.host, onBack)
    val newest = site.conns.first()
    RaisedGroup {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Detail(stringResource(R.string.amier_conn_app), appName)
            Detail(stringResource(R.string.amier_conn_via), routeName(site.conns))
            Detail(
                stringResource(R.string.amier_conn_rule),
                stringResource(if (newest.rule.isEmpty()) R.string.amier_conn_rule_default else R.string.amier_conn_rule_matched),
            )
            Detail(stringResource(R.string.amier_conn_duration), duration(site.seconds))
            Detail(stringResource(R.string.amier_conn_data), "↓ ${amount(site.conns.sumOf { it.down })}  ↑ ${amount(site.conns.sumOf { it.up })}")
        }
    }
    if (DataStore.amierExpert) {
        RaisedGroup {
            SelectionContainer {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Detail(stringResource(R.string.amier_conn_protocol), listOf(newest.network.uppercase(), newest.protocol).filter { it.isNotEmpty() }.joinToString(" · "))
                    Detail(stringResource(R.string.amier_conn_address), newest.address)
                    Detail(stringResource(R.string.amier_conn_chain), newest.chain.joinToString(" → "))
                    if (newest.rule.isNotEmpty()) Detail(stringResource(R.string.amier_conn_rule), newest.rule)
                }
            }
        }
    }
    if (history) return
    val name = SiteRules.normalize(site.host)
    RaisedGroup {
        ActionRow(Icons.Rounded.Block, stringResource(R.string.amier_conn_close_one), stringResource(R.string.amier_conn_close_one_desc), onClose)
        if (name != null && site.conns.any { !it.direct }) {
            HorizontalDivider(color = palette.border)
            ActionRow(Icons.Rounded.AccountTree, stringResource(R.string.amier_conn_skip_vpn), stringResource(R.string.amier_conn_skip_vpn_desc)) { onSkipVpn(name) }
        }
    }
}

@Composable
private fun routeName(conns: List<Conn>): String {
    val direct = stringResource(R.string.amier_conn_direct)
    val names = conns.map { if (it.direct) direct else it.account }.distinct()
    return names.singleOrNull() ?: stringResource(R.string.amier_conn_routes, names.first(), names.size - 1)
}

@Composable
private fun RouteChip(conns: List<Conn>) {
    val palette = LocalAmierPalette.current
    val color = if (conns.all { it.direct }) palette.warning else palette.accent
    Text(
        routeName(conns),
        color = color,
        style = MaterialTheme.typography.labelSmall,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

@Composable
private fun Chip(text: String, selected: Boolean, onClick: () -> Unit) {
    val palette = LocalAmierPalette.current
    Text(
        text,
        color = if (selected) palette.onAccent else palette.text,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) palette.accent else palette.card)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    )
}

@Composable
private fun DangerRow(text: String, onClick: () -> Unit) {
    Text(
        text,
        color = LocalAmierPalette.current.danger,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().raisedClick(onClick = onClick).padding(14.dp),
    )
}

@Composable
private fun Detail(name: String, value: String) {
    val palette = LocalAmierPalette.current
    Row {
        Text(name, color = palette.muted, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.width(16.dp))
        Text(value, color = palette.text, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ActionRow(icon: ImageVector, title: String, desc: String, onClick: () -> Unit) {
    val palette = LocalAmierPalette.current
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 56.dp).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = palette.accent)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = palette.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(desc, color = palette.muted, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun AppIcon(packageName: String) {
    val palette = LocalAmierPalette.current
    val manager = LocalContext.current.packageManager
    val icon by produceState<ImageBitmap?>(null, packageName) {
        if (packageName.isNotEmpty()) {
            value = withContext(Dispatchers.IO) {
                runCatching {
                    val drawable: Drawable = manager.getApplicationIcon(packageName)
                    drawable.toBitmap(96, 96).asImageBitmap()
                }.getOrNull()
            }
        }
    }
    Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(palette.background), contentAlignment = Alignment.Center) {
        val bitmap = icon
        if (bitmap != null) Image(bitmap, null, Modifier.size(40.dp)) else Icon(Icons.Rounded.Android, null, tint = palette.accent)
    }
}
