package io.nekohasekai.sagernet.amier.ui.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.amier.tools.HostLookup
import io.nekohasekai.sagernet.amier.ui.theme.LocalAmierPalette
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ui.components.navigation.LocalBottomInset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

/** Alat Host to IP: banyak host sekaligus, pilihan sumber DNS, salin IP, riwayat. */
@Composable
fun AmierHostToIpScreen(onShowMessage: (String) -> Unit) {
    val palette = LocalAmierPalette.current
    val scope = rememberCoroutineScope()
    var input by rememberSaveable { mutableStateOf("") }
    var source by remember {
        mutableStateOf(HostLookup.Source.entries.firstOrNull { it.name == DataStore.amierHostSource } ?: HostLookup.Source.SYSTEM)
    }
    var history by remember { mutableStateOf(DataStore.amierHostHistory.lines().filter { it.isNotBlank() }) }
    var results by remember { mutableStateOf<List<HostLookup.Result>>(emptyList()) }
    var running by remember { mutableStateOf(false) }
    var job by remember { mutableStateOf<Job?>(null) }
    val emptyMsg = stringResource(R.string.amier_host_empty)
    val copiedMsg = stringResource(R.string.amier_copied)

    fun copy(text: String) {
        SagerNet.trySetPrimaryClip(text)
        onShowMessage(copiedMsg)
    }

    fun search(text: String) {
        val hosts = HostLookup.parseHosts(text)
        if (hosts.isEmpty()) {
            onShowMessage(emptyMsg)
            return
        }
        job?.cancel()
        history = HostLookup.pushHistory(history, hosts)
        DataStore.amierHostHistory = history.joinToString("\n")
        val src = source
        results = emptyList()
        running = true
        val sem = Semaphore(4)
        lateinit var self: Job
        self = scope.launch {
            try {
                // Maks. 4 host sekaligus; hasil tetap urut sesuai isian.
                val found = hosts.map { host ->
                    async(Dispatchers.IO) { sem.withPermit { HostLookup.lookup(host, src) } }
                }
                for (d in found) results = results + d.await()
            } finally {
                if (job === self) running = false
            }
        }
        job = self
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = LocalBottomInset.current + 16.dp),
    ) {
        Text(
            stringResource(R.string.amier_host_to_ip),
            color = palette.text,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(6.dp))
        Text(stringResource(R.string.amier_host_intro), color = palette.muted, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            modifier = Modifier.fillMaxWidth().heightIn(min = 110.dp),
            placeholder = { Text(stringResource(R.string.amier_host_input_hint)) },
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                HostLookup.Source.SYSTEM to R.string.amier_host_source_system,
                HostLookup.Source.CLOUDFLARE to R.string.amier_host_source_cloudflare,
                HostLookup.Source.GOOGLE to R.string.amier_host_source_google,
            ).forEach { (s, label) ->
                FilterChip(
                    selected = source == s,
                    onClick = {
                        source = s
                        DataStore.amierHostSource = s.name
                    },
                    label = { Text(stringResource(label)) },
                )
            }
        }
        if (source == HostLookup.Source.SYSTEM && DataStore.serviceState.canStop) {
            Spacer(Modifier.height(6.dp))
            Text(stringResource(R.string.amier_host_system_vpn_note), color = palette.warning, style = MaterialTheme.typography.labelMedium)
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.accent)
                .clickable(enabled = !running) { search(input) }
                .padding(14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (running) {
                CircularProgressIndicator(Modifier.size(16.dp), color = palette.onAccent, strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
            }
            Text(stringResource(R.string.amier_host_search), color = palette.onAccent, fontWeight = FontWeight.SemiBold)
        }

        if (history.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.amier_host_history), color = palette.muted, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                Text(
                    stringResource(R.string.amier_host_clear_history),
                    color = palette.accent,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.clickable {
                        history = emptyList()
                        DataStore.amierHostHistory = ""
                    }.padding(4.dp),
                )
            }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                history.forEach { h ->
                    SuggestionChip(onClick = {
                        input = h
                        search(h)
                    }, label = { Text(h) })
                }
            }
        }

        if (results.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.weight(1f))
                Text(
                    stringResource(R.string.amier_host_copy_all),
                    color = palette.accent,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.clickable {
                        copy(results.joinToString("\n") { r -> if (r.ips.isEmpty()) "${r.host} -" else "${r.host} ${r.ips.joinToString(" ")}" })
                    }.padding(4.dp),
                )
            }
            Spacer(Modifier.height(6.dp))
            results.forEach { r -> ResultCard(r, ::copy) }
        }
    }
}

@Composable
private fun ResultCard(r: HostLookup.Result, onCopy: (String) -> Unit) {
    val palette = LocalAmierPalette.current
    Column(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(palette.card)
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(r.host, color = palette.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text("${r.millis} ms", color = palette.muted, style = MaterialTheme.typography.labelSmall)
        }
        Spacer(Modifier.height(6.dp))
        when (r.failure) {
            HostLookup.Failure.NOT_FOUND -> Text(stringResource(R.string.amier_host_not_found), color = palette.danger, style = MaterialTheme.typography.bodySmall)
            HostLookup.Failure.NETWORK -> Text(stringResource(R.string.amier_host_network), color = palette.danger, style = MaterialTheme.typography.bodySmall)
            null -> r.ips.forEach { ip ->
                Row(
                    Modifier.fillMaxWidth().clickable { onCopy(ip) }.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(ip, color = palette.accent, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    if (HostLookup.isFakeIp(ip)) {
                        Text(stringResource(R.string.amier_host_fake), color = palette.warning, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
