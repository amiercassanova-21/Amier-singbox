package io.nekohasekai.sagernet.amier.ui.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.amier.ui.theme.LocalAmierPalette
import io.nekohasekai.sagernet.bg.BaseService

/**
 * Dock sambung Amier (Beranda & Proxy): kotak bendera, nama server, status
 * (lama tersambung · ping), tombol Sambung/Putus. Ketuk bagian kiri = tes koneksi.
 */
@Composable
fun AmierDock(
    serverName: String,
    flag: String,
    state: BaseService.State,
    pingMs: Int?,
    elapsed: String?,
    onToggle: () -> Unit,
    onTest: () -> Unit,
    modifier: Modifier = Modifier,
    testing: Boolean = false,
) {
    val palette = LocalAmierPalette.current
    val connected = state == BaseService.State.Connected
    val transitioning = state == BaseService.State.Connecting || state == BaseService.State.Stopping
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.dock)
            .border(1.dp, palette.dockBorder, shape)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable(enabled = connected && !testing, onClick = onTest),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.background),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = flag,
                    color = palette.accent,
                    style = MaterialTheme.typography.labelLarge,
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
                        add(stringResource(R.string.amier_state_connected))
                        if (!elapsed.isNullOrEmpty()) add(elapsed)
                        when {
                            testing -> add(stringResource(R.string.connection_test_testing))
                            pingMs != null -> add("$pingMs ms")
                        }
                    }.joinToString(" · ")
                    BaseService.State.Connecting -> stringResource(R.string.connecting)
                    BaseService.State.Stopping -> stringResource(R.string.stopping)
                    else -> stringResource(R.string.not_connected)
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
                        color = if (connected) palette.success else palette.muted,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Spacer(Modifier.width(10.dp))
        val buttonShape = RoundedCornerShape(14.dp)
        val buttonBg = if (connected || transitioning) palette.dockBorder else palette.accent
        val buttonFg = if (connected || transitioning) palette.text else palette.onAccent
        Row(
            modifier = Modifier
                .clip(buttonShape)
                .background(buttonBg)
                .clickable(onClick = onToggle)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (transitioning) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = buttonFg,
                    strokeWidth = 2.dp,
                )
            } else {
                Icon(
                    imageVector = if (connected) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = buttonFg,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(if (connected || transitioning) R.string.amier_disconnect else R.string.amier_connect),
                color = buttonFg,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
