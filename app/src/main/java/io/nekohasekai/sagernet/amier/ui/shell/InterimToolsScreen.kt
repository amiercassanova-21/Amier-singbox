package io.nekohasekai.sagernet.amier.ui.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.amier.ui.theme.LocalAmierPalette
import io.nekohasekai.sagernet.ui.MainDestination
import io.nekohasekai.sagernet.ui.components.navigation.LocalBottomInset

/**
 * Isi sementara tab Alat sampai layar Alat lengkap (Fase 1 Task 7) selesai:
 * pintu ke semua layar lama MeowBox + Tampilan, supaya tidak ada fitur yang hilang.
 */
@Composable
fun InterimToolsScreen(
    onOpen: (MainDestination) -> Unit,
    onOpenAppearance: () -> Unit,
) {
    val palette = LocalAmierPalette.current
    val legacy = listOf(
        MainDestination.CONFIGURATION,
        MainDestination.GROUP,
        MainDestination.ROUTE,
        MainDestination.SETTINGS,
        MainDestination.TOOLS,
        MainDestination.TRAFFIC,
        MainDestination.LOGCAT,
        MainDestination.ABOUT,
    )
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = LocalBottomInset.current + 16.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.amier_tab_tools),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = palette.text,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.amier_tools_advanced),
                style = MaterialTheme.typography.labelLarge,
                color = palette.muted,
            )
            Spacer(Modifier.height(8.dp))
        }
        items(legacy) { dest ->
            ToolRow(dest.icon, stringResource(dest.titleRes)) { onOpen(dest) }
        }
        item {
            ToolRow(Icons.Rounded.Palette, stringResource(R.string.amier_appearance), onOpenAppearance)
        }
    }
}

@Composable
private fun ToolRow(icon: ImageVector, title: String, onClick: () -> Unit) {
    val palette = LocalAmierPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(palette.card)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = palette.text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}
