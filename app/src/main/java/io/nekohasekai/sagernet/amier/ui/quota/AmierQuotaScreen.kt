package io.nekohasekai.sagernet.amier.ui.quota

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.amier.format.formatAmount
import io.nekohasekai.sagernet.amier.ui.theme.LocalAmierPalette
import io.nekohasekai.sagernet.amier.usage.currentQuotaPeriod
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogConfirmButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogDestructiveButton
import io.nekohasekai.sagernet.ui.components.navigation.LocalBottomInset

private const val GB = 1024L * 1024L * 1024L

/** Teks GB untuk isian ("3", "0.5"); kosong = tanpa batas. */
private fun gbText(bytes: Long): String {
    if (bytes <= 0L) return ""
    val gb = bytes.toDouble() / GB
    return if (gb == Math.floor(gb)) gb.toLong().toString() else "%.2f".format(java.util.Locale.US, gb).trimEnd('0')
}

/** null = isian tidak sah; 0 = tanpa batas. Menerima koma atau titik desimal. */
private fun parseGb(text: String): Long? {
    val t = text.trim().replace(',', '.')
    if (t.isEmpty()) return 0L
    val v = t.toDoubleOrNull() ?: return null
    if (v < 0 || v > 100_000) return null
    return (v * GB).toLong()
}

/** Layar "Kuota & reset": batas harian/bulanan, tanggal reset, peringatan, reset manual. */
@Composable
fun AmierQuotaScreen(onShowMessage: (String) -> Unit) {
    val palette = LocalAmierPalette.current
    var dailyLimit by remember { mutableLongStateOf(DataStore.amierQuotaDailyLimit) }
    var monthlyLimit by remember { mutableLongStateOf(DataStore.amierQuotaMonthlyLimit) }
    var resetDay by remember { mutableIntStateOf(DataStore.amierQuotaResetDay) }
    var notify by remember { mutableStateOf(DataStore.amierQuotaNotify) }
    var autoStop by remember { mutableStateOf(DataStore.amierQuotaAutoStop) }
    var editLimit by remember { mutableStateOf<Boolean?>(null) } // true = bulanan, false = harian
    var editDay by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }
    val noLimit = stringResource(R.string.amier_quota_none)
    fun limitLabel(bytes: Long) = if (bytes <= 0L) noLimit else formatAmount(bytes).let { "${it.first} ${it.second}" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = LocalBottomInset.current + 16.dp),
    ) {
        Text(
            stringResource(R.string.amier_quota_title),
            color = palette.text,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(6.dp))
        Text(stringResource(R.string.amier_quota_intro), color = palette.muted, style = MaterialTheme.typography.bodySmall)

        SectionLabel(stringResource(R.string.amier_quota_limits))
        Group {
            ValueRow(stringResource(R.string.amier_quota_daily_limit), stringResource(R.string.amier_quota_daily_limit_desc), limitLabel(dailyLimit)) {
                editLimit = false
            }
            HorizontalDivider(color = palette.border)
            ValueRow(stringResource(R.string.amier_quota_monthly_limit), stringResource(R.string.amier_quota_monthly_limit_desc), limitLabel(monthlyLimit)) {
                editLimit = true
            }
        }

        SectionLabel(stringResource(R.string.amier_quota_auto_reset))
        Group {
            ValueRow(
                stringResource(R.string.amier_quota_reset_daily),
                stringResource(R.string.amier_quota_reset_daily_desc),
                stringResource(R.string.amier_quota_automatic),
                accent = false,
                onClick = null,
            )
            HorizontalDivider(color = palette.border)
            ValueRow(stringResource(R.string.amier_quota_reset_day), stringResource(R.string.amier_quota_reset_day_desc), resetDay.toString()) {
                editDay = true
            }
        }

        SectionLabel(stringResource(R.string.amier_quota_alerts))
        Group {
            SwitchRow(stringResource(R.string.amier_quota_notify), stringResource(R.string.amier_quota_notify_desc), notify) {
                notify = it
                DataStore.amierQuotaNotify = it
            }
            HorizontalDivider(color = palette.border)
            SwitchRow(stringResource(R.string.amier_quota_autostop), stringResource(R.string.amier_quota_autostop_desc), autoStop) {
                autoStop = it
                DataStore.amierQuotaAutoStop = it
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(R.string.amier_quota_reset_now),
            color = palette.danger,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, palette.dockBorder, RoundedCornerShape(14.dp))
                .clickable { confirmReset = true }
                .padding(14.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }

    editLimit?.let { monthly ->
        var text by remember(monthly) { mutableStateOf(gbText(if (monthly) monthlyLimit else dailyLimit)) }
        var error by remember(monthly) { mutableStateOf(false) }
        AppDialog(
            title = stringResource(if (monthly) R.string.amier_quota_monthly_limit else R.string.amier_quota_daily_limit),
            onDismiss = { editLimit = null },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = {
                        text = it
                        error = false
                    },
                    singleLine = true,
                    isError = error,
                    placeholder = { Text(stringResource(R.string.amier_quota_limit_hint)) },
                    supportingText = { if (error) Text(stringResource(R.string.amier_quota_invalid)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            },
            confirmButton = {
                DialogConfirmButton(label = stringResource(R.string.amier_save)) {
                    val bytes = parseGb(text)
                    if (bytes == null) {
                        error = true
                    } else {
                        if (monthly) {
                            monthlyLimit = bytes
                            DataStore.amierQuotaMonthlyLimit = bytes
                            DataStore.amierQuotaNotifiedMonthly = ""
                        } else {
                            dailyLimit = bytes
                            DataStore.amierQuotaDailyLimit = bytes
                            DataStore.amierQuotaNotifiedDaily = ""
                        }
                        editLimit = null
                    }
                }
            },
            dismissButton = { DialogCancelButton(label = stringResource(android.R.string.cancel)) { editLimit = null } },
        )
    }

    if (editDay) {
        var text by remember { mutableStateOf(resetDay.toString()) }
        var error by remember { mutableStateOf(false) }
        AppDialog(
            title = stringResource(R.string.amier_quota_reset_day),
            onDismiss = { editDay = false },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = {
                        text = it
                        error = false
                    },
                    singleLine = true,
                    isError = error,
                    supportingText = { if (error) Text(stringResource(R.string.amier_quota_day_invalid)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            },
            confirmButton = {
                DialogConfirmButton(label = stringResource(R.string.amier_save)) {
                    val day = text.trim().toIntOrNull()
                    if (day == null || day !in 1..31) {
                        error = true
                    } else {
                        resetDay = day
                        DataStore.amierQuotaResetDay = day
                        DataStore.amierQuotaNotifiedMonthly = ""
                        editDay = false
                    }
                }
            },
            dismissButton = { DialogCancelButton(label = stringResource(android.R.string.cancel)) { editDay = false } },
        )
    }

    if (confirmReset) {
        val done = stringResource(R.string.amier_quota_reset_now)
        AppDialog(
            icon = Icons.Rounded.RestartAlt,
            title = stringResource(R.string.amier_quota_reset_now),
            onDismiss = { confirmReset = false },
            text = { Text(stringResource(R.string.amier_quota_reset_confirm)) },
            confirmButton = {
                DialogDestructiveButton(label = stringResource(R.string.yes)) {
                    confirmReset = false
                    runOnDefaultDispatcher {
                        val p = currentQuotaPeriod()
                        val today = SagerDatabase.dailyUsageDao.getDay(p.todayKey)
                        DataStore.amierQuotaBaseBytes = today?.let { it.rx + it.tx } ?: 0L
                        DataStore.amierQuotaBaseDay = p.todayKey
                        DataStore.amierQuotaNotifiedDaily = ""
                        DataStore.amierQuotaNotifiedMonthly = ""
                    }
                    onShowMessage(done)
                }
            },
            dismissButton = { DialogCancelButton(label = stringResource(R.string.no)) { confirmReset = false } },
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        color = LocalAmierPalette.current.muted,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.padding(start = 4.dp, top = 18.dp, bottom = 8.dp),
    )
}

@Composable
private fun Group(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(LocalAmierPalette.current.card),
    ) { content() }
}

@Composable
private fun ValueRow(title: String, desc: String, value: String, accent: Boolean = true, onClick: (() -> Unit)?) {
    val palette = LocalAmierPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = palette.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(desc, color = palette.muted, style = MaterialTheme.typography.labelMedium)
        }
        Spacer(Modifier.width(8.dp))
        Text(
            if (onClick != null) "$value ›" else value,
            color = if (accent) palette.accent else palette.muted,
            style = MaterialTheme.typography.titleSmall,
        )
    }
}

@Composable
private fun SwitchRow(title: String, desc: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val palette = LocalAmierPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = palette.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(desc, color = palette.muted, style = MaterialTheme.typography.labelMedium)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
