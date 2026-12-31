package io.nekohasekai.sagernet.amier.ui.rules

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.amier.rules.AmierRules
import io.nekohasekai.sagernet.amier.rules.SiteRules
import io.nekohasekai.sagernet.amier.ui.theme.LocalAmierPalette
import io.nekohasekai.sagernet.amier.ui.theme.PrimaryButton
import io.nekohasekai.sagernet.amier.ui.theme.RaisedGroup
import io.nekohasekai.sagernet.amier.ui.theme.ScreenHeader
import io.nekohasekai.sagernet.amier.ui.theme.SectionLabel
import io.nekohasekai.sagernet.amier.ui.theme.amierSwitchColors
import io.nekohasekai.sagernet.amier.ui.theme.raisedClick
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ktx.onMainDispatcher
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.ui.components.dialogs.AppModalBottomSheet
import io.nekohasekai.sagernet.ui.components.navigation.LocalBottomInset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Layar Aturan: jalur internet, blokir, dan yang tidak lewat VPN. */
@Composable
fun RulesScreen(onShowMessage: (String) -> Unit, onOpenApps: () -> Unit, onOpenCustom: () -> Unit, onBack: () -> Unit) {
    val palette = LocalAmierPalette.current
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var all by remember { mutableStateOf(DataStore.globalMode) }
    var state by remember { mutableStateOf<AmierRules.State?>(null) }
    var directApps by remember { mutableIntStateOf(0) }
    var showSites by remember { mutableStateOf(false) }
    val sites = state?.sites.orEmpty()

    LaunchedEffect(Unit) {
        // Dimuat lagi sepulang dari Aplikasi VPN atau Aturan khusus.
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            withContext(Dispatchers.IO) {
                directApps = if (DataStore.proxyApps && DataStore.bypass) DataStore.individual.lines().count { it.isNotBlank() } else 0
                state = AmierRules.load()
            }
        }
    }

    /** Simpan, lalu terapkan ke VPN yang sedang berjalan. */
    fun change(save: suspend () -> Unit) {
        runOnDefaultDispatcher {
            save()
            val next = AmierRules.load()
            val running = DataStore.serviceState.canStop
            if (running) SagerNet.reloadService(full = true)
            onMainDispatcher {
                state = next
                if (running) onShowMessage(context.getString(R.string.amier_applied_reload))
            }
        }
    }

    fun setAll(on: Boolean) {
        if (on == all) return
        all = on
        change { DataStore.globalMode = on }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = LocalBottomInset.current + 16.dp),
    ) {
        ScreenHeader(stringResource(R.string.amier_rules), onBack)

        SectionLabel(stringResource(R.string.amier_rules_path))
        PathCard(stringResource(R.string.amier_rules_follow), stringResource(R.string.amier_rules_follow_desc), !all) { setAll(false) }
        Spacer(Modifier.height(12.dp))
        PathCard(stringResource(R.string.global_mode), stringResource(R.string.amier_rules_all_desc), all) { setAll(true) }

        val ready = state != null && !all
        val dim = Modifier.alpha(if (all) 0.45f else 1f)
        SectionLabel(stringResource(R.string.amier_rules_block), dim)
        RaisedGroup(dim) {
            SwitchRow(Icons.Rounded.Block, stringResource(R.string.route_opt_block_ads), stringResource(R.string.amier_rules_ads_desc), state?.blockAds == true, ready) { on ->
                state = state?.copy(blockAds = on)
                change { AmierRules.setBlockAds(on) }
            }
            HorizontalDivider(color = palette.border)
            SwitchRow(Icons.Rounded.Bolt, stringResource(R.string.route_opt_block_quic), stringResource(R.string.amier_rules_quic_desc), state?.blockQuic == true, ready) { on ->
                state = state?.copy(blockQuic = on)
                change { AmierRules.setBlockQuic(on) }
            }
        }

        SectionLabel(stringResource(R.string.amier_conn_direct))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.warning.copy(alpha = 0.14f))
                .padding(14.dp),
        ) {
            Icon(Icons.Rounded.Info, null, tint = palette.warning, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.amier_rules_quota_note), color = palette.text, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(12.dp))
        RaisedGroup {
            NavRow(Icons.Rounded.Apps, stringResource(R.string.amier_rules_apps), stringResource(R.string.amier_rules_apps_desc), directApps, onClick = onOpenApps)
            HorizontalDivider(color = palette.border)
            NavRow(
                Icons.Rounded.Language,
                stringResource(R.string.amier_rules_sites),
                if (sites.isEmpty()) stringResource(R.string.amier_rules_sites_desc) else sites.joinToString(", "),
                sites.size,
                dim,
                enabled = ready,
            ) { showSites = true }
        }

        if (DataStore.amierExpert) {
            SectionLabel(stringResource(R.string.amier_expert))
            RaisedGroup {
                NavRow(Icons.Rounded.AccountTree, stringResource(R.string.menu_route), stringResource(R.string.amier_route_desc), 0, onClick = onOpenCustom)
            }
        }
    }

    if (showSites) {
        SitesSheet(
            sites,
            onDismiss = { showSites = false },
            onAdd = { site -> change { AmierRules.addSite(site) } },
            onRemove = { site -> change { AmierRules.removeSite(site) } },
        )
    }
}

@Composable
private fun SitesSheet(sites: List<String>, onDismiss: () -> Unit, onAdd: (String) -> Unit, onRemove: (String) -> Unit) {
    val palette = LocalAmierPalette.current
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<Int?>(null) }
    fun submit() {
        val site = SiteRules.normalize(input)
        when {
            site == null -> error = R.string.amier_site_invalid
            SiteRules.covers(sites, site) -> error = R.string.amier_site_covered
            else -> {
                onAdd(site)
                input = ""
            }
        }
    }
    AppModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.amier_sites_rule), color = palette.text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = input,
                onValueChange = {
                    input = it
                    error = null
                },
                singleLine = true,
                isError = error != null,
                label = { Text(stringResource(R.string.amier_site_field)) },
                supportingText = { Text(stringResource(error ?: R.string.amier_site_hint)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier.fillMaxWidth(),
            )
            PrimaryButton(onClick = ::submit, enabled = input.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.amier_site_add))
            }
            if (sites.isNotEmpty()) {
                RaisedGroup {
                    sites.forEachIndexed { i, site ->
                        if (i > 0) HorizontalDivider(color = palette.border)
                        Row(Modifier.fillMaxWidth().padding(start = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f).padding(vertical = 10.dp)) {
                                Text(site, color = palette.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(stringResource(R.string.amier_site_below), color = palette.muted, style = MaterialTheme.typography.labelMedium)
                            }
                            Text(
                                stringResource(R.string.delete),
                                color = palette.danger,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.clickable(role = Role.Button) { onRemove(site) }.padding(horizontal = 14.dp, vertical = 16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PathCard(title: String, desc: String, selected: Boolean, onClick: () -> Unit) {
    val palette = LocalAmierPalette.current
    Row(
        Modifier.fillMaxWidth().raisedClick(outline = palette.accent.takeIf { selected }, role = Role.RadioButton, onClick = onClick).semantics { this.selected = selected }.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = palette.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(desc, color = palette.muted, style = MaterialTheme.typography.labelMedium)
        }
        if (selected) Box(Modifier.size(8.dp).clip(CircleShape).background(palette.accent))
    }
}

@Composable
private fun RowScaffold(icon: ImageVector, title: String, desc: String, modifier: Modifier, trailing: @Composable () -> Unit) {
    val palette = LocalAmierPalette.current
    Row(modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(palette.background), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = palette.accent, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = palette.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(desc, color = palette.muted, style = MaterialTheme.typography.labelMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(8.dp))
        trailing()
    }
}

@Composable
private fun SwitchRow(icon: ImageVector, title: String, desc: String, checked: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    RowScaffold(icon, title, desc, Modifier.clickable(enabled = enabled, role = Role.Switch) { onChange(!checked) }) {
        Switch(checked = checked, onCheckedChange = onChange, enabled = enabled, colors = amierSwitchColors())
    }
}

@Composable
private fun NavRow(icon: ImageVector, title: String, desc: String, count: Int, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    val palette = LocalAmierPalette.current
    RowScaffold(icon, title, desc, modifier.clickable(enabled = enabled, onClick = onClick)) {
        if (count > 0) Text(count.toString(), color = palette.accent, style = MaterialTheme.typography.labelLarge)
        Icon(Icons.Rounded.ChevronRight, null, tint = palette.muted)
    }
}
