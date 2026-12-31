package io.nekohasekai.sagernet.amier.ui.shell

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.amier.ui.theme.LocalAmierPalette
import io.nekohasekai.sagernet.amier.ui.theme.RaisedLook
import io.nekohasekai.sagernet.amier.ui.theme.raised
import io.nekohasekai.sagernet.amier.ui.theme.raisedClick
import io.nekohasekai.sagernet.bg.BaseService

/** Aksi tombol kanan dock menurut keadaan VPN. */
enum class DockAction { CONNECT, CANCEL, DISCONNECT, BUSY }

fun dockAction(state: BaseService.State): DockAction = when (state) {
    BaseService.State.Connected -> DockAction.DISCONNECT
    BaseService.State.Connecting -> DockAction.CANCEL
    BaseService.State.Stopping -> DockAction.BUSY
    else -> DockAction.CONNECT
}

/**
 * Dock sambung Amier (Beranda & Proxy): protokol, nama akun yang dipakai, status
 * ([detail] · lama tersambung · ping), tombol Sambung / Batal / Putus. Ketuk bagian kiri = [onInfoClick].
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AmierDock(
    serverName: String,
    protocol: String,
    state: BaseService.State,
    pingMs: Int?,
    elapsed: String?,
    detail: String,
    onToggle: () -> Unit,
    onInfoClick: () -> Unit,
    modifier: Modifier = Modifier,
    testing: Boolean = false,
    infoClickEnabled: Boolean = true,
    onInfoLongClick: (() -> Unit)? = null,
    infoClickLabel: String? = null,
) {
    val palette = LocalAmierPalette.current
    val connected = state == BaseService.State.Connected
    val transitioning = state == BaseService.State.Connecting || state == BaseService.State.Stopping
    val action = dockAction(state)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .raised(RaisedLook.Dock)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .combinedClickable(
                    enabled = infoClickEnabled,
                    role = Role.Button,
                    onClickLabel = infoClickLabel,
                    onLongClick = onInfoLongClick,
                    onClick = onInfoClick,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .widthIn(min = 46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.background)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = protocol,
                    color = palette.accent,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = serverName,
                    color = palette.text,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                val dotColor = when {
                    connected -> palette.success
                    transitioning -> palette.warning
                    else -> palette.muted
                }
                val status = when (state) {
                    BaseService.State.Connected -> buildList {
                        add(detail)
                        if (!elapsed.isNullOrEmpty()) add(elapsed)
                        when {
                            testing -> add(stringResource(R.string.connection_test_testing))
                            pingMs != null -> add("$pingMs ms")
                        }
                    }.joinToString(" · ")
                    BaseService.State.Connecting -> stringResource(R.string.connecting)
                    BaseService.State.Stopping -> stringResource(R.string.stopping)
                    else -> stringResource(R.string.amier_tap_to_connect)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(dotColor),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = status,
                        color = when {
                            connected -> palette.success
                            transitioning -> palette.warning
                            else -> palette.muted
                        },
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Spacer(Modifier.width(10.dp))
        DockButton(action, onToggle)
    }
}

@Composable
private fun DockButton(action: DockAction, onClick: () -> Unit) {
    val palette = LocalAmierPalette.current
    val shape = RoundedCornerShape(14.dp)
    // Sambung = isi biru (ajakan); Batal/Putus = garis (hati-hati); sedang memutus = tak bisa diketuk.
    val (fg, filled) = when (action) {
        DockAction.CONNECT -> palette.onAccent to true
        DockAction.DISCONNECT -> palette.danger to false
        DockAction.CANCEL, DockAction.BUSY -> palette.text to false
    }
    val border = when (action) {
        DockAction.DISCONNECT -> palette.danger
        else -> palette.muted
    }
    Row(
        modifier = Modifier
            .then(
                if (filled) {
                    Modifier.raisedClick(RaisedLook.Primary, corner = 14.dp, onClick = onClick)
                } else {
                    Modifier
                        .clip(shape)
                        .border(1.5.dp, border, shape)
                        .clickable(enabled = action != DockAction.BUSY, role = Role.Button, onClick = onClick)
                },
            )
            // Lebar minimum tetap agar teks di kiri tidak bergeser saat label berganti.
            .widthIn(min = 104.dp)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        when (action) {
            DockAction.CONNECT -> Icon(Icons.Rounded.PlayArrow, null, tint = fg, modifier = Modifier.size(16.dp))
            DockAction.DISCONNECT -> Icon(Icons.Rounded.Stop, null, tint = fg, modifier = Modifier.size(16.dp))
            DockAction.CANCEL, DockAction.BUSY ->
                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = fg, strokeWidth = 2.dp)
        }
        Spacer(Modifier.width(6.dp))
        Text(
            text = stringResource(
                when (action) {
                    DockAction.CONNECT -> R.string.amier_connect
                    DockAction.CANCEL -> R.string.amier_cancel_connect
                    DockAction.DISCONNECT -> R.string.amier_disconnect
                    DockAction.BUSY -> R.string.amier_stopping_short
                },
            ),
            maxLines = 1,
            color = fg,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
