package io.nekohasekai.sagernet.ui.tools

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.SettingsCell
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.ui.background.screenContainerColor
import io.nekohasekai.sagernet.ui.components.ExpressiveGroupPosition
import io.nekohasekai.sagernet.ui.components.navigation.FloatingTopBar
import io.nekohasekai.sagernet.ui.components.navigation.blurBackdropSource
import io.nekohasekai.sagernet.ui.components.navigation.floatingTopBarSpace
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import io.nekohasekai.sagernet.ui.components.preferences.PrefActionRow
import io.nekohasekai.sagernet.ui.components.preferences.PrefCategory

@Composable
internal fun CellularNetworkScreen(
    onClose: () -> Unit,
    onRadioInfoModern: () -> Unit,
    onRadioInfoLegacy: () -> Unit,
    onTestingMenu: () -> Unit,
    onStandardSettings: () -> Unit,
) {
    val backdrop = rememberBlurBackdrop()
    val topSpace = floatingTopBarSpace()

    Scaffold(
        containerColor = screenContainerColor(),
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .blurBackdropSource(backdrop),
                contentPadding = PaddingValues(
                    top = topSpace + 12.dp,
                    bottom = padding.calculateBottomPadding() + 24.dp,
                ),
            ) {
                item {
                    PrefCategory(titleRes = R.string.cellular_network_title) {
                        PrefActionRow(
                            title = stringResource(R.string.cellular_network_radio_info_modern),
                            summary = stringResource(R.string.cellular_network_radio_info_modern_summary),
                            icon = Icons.Rounded.SignalCellularAlt,
                            position = ExpressiveGroupPosition.TOP,
                            onClick = onRadioInfoModern,
                        )
                        PrefActionRow(
                            title = stringResource(R.string.cellular_network_radio_info_legacy),
                            summary = stringResource(R.string.cellular_network_radio_info_legacy_summary),
                            icon = Icons.Rounded.CellTower,
                            onClick = onRadioInfoLegacy,
                        )
                        PrefActionRow(
                            title = stringResource(R.string.cellular_network_testing_menu),
                            summary = stringResource(R.string.cellular_network_testing_menu_summary),
                            icon = Icons.Rounded.DeveloperMode,
                            onClick = onTestingMenu,
                        )
                        PrefActionRow(
                            title = stringResource(R.string.cellular_network_standard_settings),
                            summary = stringResource(R.string.cellular_network_standard_settings_summary),
                            icon = Icons.Rounded.SettingsCell,
                            position = ExpressiveGroupPosition.BOTTOM,
                            onClick = onStandardSettings,
                        )
                    }
                }
            }

            FloatingTopBar(
                title = stringResource(R.string.cellular_network_title),
                onBack = onClose,
                backdrop = backdrop,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}
