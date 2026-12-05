@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class,
)

package io.nekohasekai.sagernet.ui.settings

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CallToAction
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Interests
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ui.background.BackgroundType
import io.nekohasekai.sagernet.ui.background.SeasonalEvent
import io.nekohasekai.sagernet.ui.background.presets.RandomInterval
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogConfirmButton
import io.nekohasekai.sagernet.ui.components.preferences.rememberComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.rememberStableHapticAction
import io.nekohasekai.sagernet.ui.theme.AppFontFamily
import io.nekohasekai.sagernet.ui.theme.Appearance
import io.nekohasekai.sagernet.ui.theme.ArrowIconStyle
import io.nekohasekai.sagernet.ui.theme.BarEffect
import io.nekohasekai.sagernet.ui.theme.CustomFontStorage
import io.nekohasekai.sagernet.ui.theme.DynamicColorSupported
import io.nekohasekai.sagernet.ui.theme.FONT_SCALE_MAX
import io.nekohasekai.sagernet.ui.theme.FONT_SCALE_MIN
import io.nekohasekai.sagernet.ui.theme.FONT_SCALE_STEP
import io.nekohasekai.sagernet.ui.theme.Icon
import io.nekohasekai.sagernet.ui.theme.IconStyle
import io.nekohasekai.sagernet.ui.theme.NavigationBarStyle
import io.nekohasekai.sagernet.ui.theme.PaletteStyle
import io.nekohasekai.sagernet.ui.theme.SchemePlatform
import io.nekohasekai.sagernet.ui.theme.ThemeMode
import io.nekohasekai.sagernet.ui.theme.UI_SCALE_MAX
import io.nekohasekai.sagernet.ui.theme.UI_SCALE_MIN
import io.nekohasekai.sagernet.ui.theme.UI_SCALE_STEP
import io.nekohasekai.sagernet.ui.theme.coerceToFontScale
import io.nekohasekai.sagernet.ui.theme.coerceToUiScale
import io.nekohasekai.sagernet.ui.theme.contrastLabel
import io.nekohasekai.sagernet.ui.theme.effectiveSpec
import io.nekohasekai.sagernet.ui.theme.seedColor
import io.nekohasekai.sagernet.ui.theme.toHexString
import io.nekohasekai.sagernet.ui.theme.toImageVector
import io.nekohasekai.sagernet.ui.theme.toUiScalePercent
import io.nekohasekai.sagernet.utils.AppLocale
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun ColorsGroup(initiallyExpanded: Boolean = false) {
    val ctx = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val settings by Appearance.settings.collectAsStateWithLifecycle()
    val dynamicActive = settings.dynamicColor && DynamicColorSupported
    val runningSpec = effectiveSpec(settings.paletteStyle, settings.colorSpec)
    val offeredSpecs = settings.paletteStyle.offeredSpecs
    var showAccentSheet by rememberSaveable { mutableStateOf(false) }
    var showStyleDialog by rememberSaveable { mutableStateOf(false) }
    var showSpecDialog by rememberSaveable { mutableStateOf(false) }
    var showPlatformDialog by rememberSaveable { mutableStateOf(false) }
    var showCustomColorSheet by rememberSaveable { mutableStateOf(false) }
    var showContrastDialog by rememberSaveable { mutableStateOf(false) }
    var showRoleSheet by rememberSaveable { mutableStateOf(false) }
    var showColorAnimDialog by rememberSaveable { mutableStateOf(false) }
    val itemCount = 11

    SettingGroup(
        icon = Icons.Filled.Palette,
        title = stringResource(R.string.ui_group_colors),
        initiallyExpanded = initiallyExpanded,
    ) {
        PrefItem(
            icon = Icons.Filled.Palette,
            title = stringResource(R.string.ui_color_scheme),
            subtitle = stringResource(R.string.ui_color_scheme_desc),
            shape = itemShape(0, itemCount),
            container = itemContainer(),
            content = cs.onSurface,
            enabled = !dynamicActive,
            onDisabledClick = {
                Toast.makeText(ctx, R.string.ui_color_scheme_disable_dynamic_toast, Toast.LENGTH_SHORT).show()
            },
            onClick = { showAccentSheet = true },
            badge = cs.primary,
            badgeTint = cs.onPrimary,
            end = { ColorSchemePreview() },
        )
        PrefItem(
            icon = Icons.Filled.Colorize,
            title = stringResource(R.string.ui_custom_color),
            subtitle =
                if (settings.customSeed != 0) {
                    stringResource(R.string.ui_custom_color_active, settings.seedColor.toHexString())
                } else {
                    stringResource(R.string.ui_custom_color_desc)
                },
            shape = itemShape(1, itemCount),
            container = itemContainer(),
            content = cs.onSurface,
            enabled = !dynamicActive,
            onDisabledClick = {
                Toast.makeText(ctx, R.string.ui_custom_color_disable_dynamic_toast, Toast.LENGTH_SHORT).show()
            },
            onClick = { showCustomColorSheet = true },
            badge = cs.primary,
            badgeTint = cs.onPrimary,
        )
        PrefItem(
            icon = Icons.Filled.Style,
            title = stringResource(R.string.ui_palette_style),
            subtitle = stringResource(settings.paletteStyle.labelRes),
            shape = itemShape(2, itemCount),
            container = itemContainer(),
            content = cs.onSurface,
            badge = cs.primary,
            badgeTint = cs.onPrimary,
            onClick = { showStyleDialog = true },
        )
        PrefItem(
            icon = Icons.Filled.Tune,
            title = stringResource(R.string.ui_color_spec),
            subtitle =
                if (settings.paletteStyle.forcesSpec2026) {
                    stringResource(R.string.ui_color_spec_cmf_auto)
                } else if (runningSpec != settings.colorSpec) {
                    stringResource(
                        R.string.ui_color_spec_fallback,
                        stringResource(settings.colorSpec.labelRes),
                        stringResource(runningSpec.labelRes),
                        stringResource(settings.paletteStyle.labelRes),
                    )
                } else {
                    stringResource(settings.colorSpec.labelRes)
                },
            shape = itemShape(3, itemCount),
            container = itemContainer(),
            content = cs.onSurface,
            enabled = !settings.paletteStyle.forcesSpec2026,
            onDisabledClick = {
                Toast.makeText(ctx, R.string.ui_color_spec_cmf_toast, Toast.LENGTH_SHORT).show()
            },
            onClick = { showSpecDialog = true },
            badge = cs.primary,
            badgeTint = cs.onPrimary,
        )
        PrefItem(
            icon = Icons.Filled.Devices,
            title = stringResource(R.string.ui_scheme_platform),
            subtitle = stringResource(settings.schemePlatform.labelRes),
            shape = itemShape(4, itemCount),
            container = itemContainer(),
            content = cs.onSurface,
            badge = cs.primary,
            badgeTint = cs.onPrimary,
            onClick = { showPlatformDialog = true },
        )
        PrefItem(
            icon = Icons.Filled.Contrast,
            title = stringResource(R.string.ui_contrast),
            subtitle = settings.contrast.contrastLabel(ctx),
            shape = itemShape(5, itemCount),
            container = itemContainer(),
            content = cs.onSurface,
            badge = cs.primary,
            badgeTint = cs.onPrimary,
            onClick = { showContrastDialog = true },
        )
        PrefItem(
            icon = Icons.Filled.Palette,
            title = stringResource(R.string.ui_per_role_colors),
            subtitle =
                if (settings.roleOverrides.isEmpty) {
                    stringResource(R.string.ui_per_role_colors_desc)
                } else {
                    stringResource(R.string.ui_per_role_colors_count, settings.roleOverrides.count)
                },
            shape = itemShape(6, itemCount),
            container = itemContainer(),
            content = cs.onSurface,
            badge = cs.primary,
            badgeTint = cs.onPrimary,
            onClick = { showRoleSheet = true },
        )
        SwitchItem(
            icon = Icons.Filled.Animation,
            title = stringResource(R.string.ui_animate_color),
            subtitle = stringResource(R.string.ui_animate_color_desc),
            shape = itemShape(7, itemCount),
            checked = settings.animateColorChange,
            enabled = true,
            onChange = Appearance::setAnimateColorChange,
        )
        PrefItem(
            icon = Icons.Filled.Timer,
            title = stringResource(R.string.ui_animation_duration),
            subtitle =
                if (settings.animateColorChange) {
                    stringResource(R.string.ui_animation_duration_ms, settings.colorAnimationMs)
                } else {
                    stringResource(R.string.ui_animation_duration_enable_first)
                },
            shape = itemShape(8, itemCount),
            container = itemContainer(),
            content = cs.onSurface,
            enabled = settings.animateColorChange,
            badge = cs.primary,
            badgeTint = cs.onPrimary,
            onClick = { showColorAnimDialog = true },
        )
        SwitchItem(
            icon = Icons.Filled.FormatColorFill,
            title = stringResource(R.string.ui_dynamic_colors),
            subtitle =
                if (DynamicColorSupported) {
                    stringResource(R.string.ui_dynamic_colors_desc)
                } else {
                    stringResource(R.string.ui_requires_android_12)
                },
            shape = itemShape(9, itemCount),
            checked = dynamicActive,
            enabled = DynamicColorSupported,
            onChange = Appearance::setDynamicColor,
        )
        SwitchItem(
            icon = Icons.Filled.Contrast,
            title = stringResource(R.string.ui_amoled_mode),
            subtitle = stringResource(R.string.ui_amoled_mode_desc),
            shape = itemShape(10, itemCount),
            checked = settings.amoled,
            enabled = true,
            onChange = Appearance::setAmoled,
        )
    }

    if (showCustomColorSheet) {
        CustomColorSheet(onDismiss = { showCustomColorSheet = false })
    }
    if (showContrastDialog) {
        ContrastDialog(onDismiss = { showContrastDialog = false })
    }
    if (showColorAnimDialog && settings.animateColorChange) {
        ColorAnimationDialog(onDismiss = { showColorAnimDialog = false })
    }
    if (showRoleSheet) {
        RoleOverrideSheet(onDismiss = { showRoleSheet = false })
    }
    if (showAccentSheet) {
        AccentSheet(
            selected = settings.accent,
            onSelect = {
                Appearance.setCustomSeed(0)
                Appearance.setAccent(it)
            },
            onDismiss = { showAccentSheet = false },
        )
    }
    if (showStyleDialog) {
        OptionDialog(
            icon = Icons.Filled.Style,
            title = stringResource(R.string.ui_palette_style),
            options = PaletteStyle.entries,
            selected = settings.paletteStyle,
            label = { ctx.getString(it.labelRes) },
            onSelect = Appearance::setPaletteStyle,
            onDismiss = { showStyleDialog = false },
        )
    }
    if (showSpecDialog) {
        OptionDialog(
            icon = Icons.Filled.Tune,
            title = stringResource(R.string.ui_color_spec),
            options = offeredSpecs,
            selected = if (settings.colorSpec in offeredSpecs) settings.colorSpec else runningSpec,
            label = { ctx.getString(it.labelRes) },
            onSelect = Appearance::setColorSpec,
            onDismiss = { showSpecDialog = false },
        )
    }
    if (showPlatformDialog) {
        OptionDialog(
            icon = Icons.Filled.Devices,
            title = stringResource(R.string.ui_scheme_platform),
            options = SchemePlatform.entries,
            selected = settings.schemePlatform,
            label = { ctx.getString(it.labelRes) },
            onSelect = Appearance::setSchemePlatform,
            onDismiss = { showPlatformDialog = false },
        )
    }
}

@Composable
internal fun IconsAndFontGroup(initiallyExpanded: Boolean = false) {
    val ctx = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val settings by Appearance.settings.collectAsStateWithLifecycle()
    var showFontFamilyDialog by rememberSaveable { mutableStateOf(false) }
    var showIconStyleDialog by rememberSaveable { mutableStateOf(false) }
    var showIconShapeSheet by rememberSaveable { mutableStateOf(false) }
    var showArrowIconSheet by rememberSaveable { mutableStateOf(false) }
    var showArrowShapeSheet by rememberSaveable { mutableStateOf(false) }
    val fontImportScope = rememberCoroutineScope()
    val fontPickerLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            fontImportScope.launch {
                val result = withContext(Dispatchers.IO) {
                    CustomFontStorage.importFromUri(ctx, uri)
                }
                result
                    .onSuccess { fontName ->
                        Appearance.setCustomFontImported(fontName)
                        Toast.makeText(ctx, ctx.getString(R.string.ui_custom_font_imported, fontName), Toast.LENGTH_SHORT).show()
                    }
                    .onFailure {
                        Toast.makeText(ctx, R.string.ui_custom_font_invalid, Toast.LENGTH_SHORT).show()
                    }
            }
        }
    val customFontEnabled = settings.fontFamily == AppFontFamily.CUSTOM
    val itemCount = 6
    val arrowShapeEnabled = settings.arrowIconStyle != ArrowIconStyle.NONE

    SettingGroup(
        icon = Icons.Filled.Category,
        title = stringResource(R.string.ui_group_icons_font),
        initiallyExpanded = initiallyExpanded,
    ) {
        PrefItem(
            icon = Icons.Filled.Title,
            title = stringResource(R.string.ui_font_family),
            subtitle =
                if (settings.fontFamily == AppFontFamily.CUSTOM && settings.customFontName.isNotBlank()) {
                    settings.customFontName
                } else {
                    stringResource(settings.fontFamily.labelRes)
                },
            shape = itemShape(0, itemCount),
            container = itemContainer(),
            content = cs.onSurface,
            onClick = { showFontFamilyDialog = true },
            badge = cs.primary,
            badgeTint = cs.onPrimary,
        )
        PrefItem(
            icon = Icons.Filled.FileOpen,
            title = stringResource(R.string.ui_custom_font_import),
            subtitle =
                when {
                    !customFontEnabled -> stringResource(R.string.ui_custom_font_select_first)
                    settings.customFontName.isNotBlank() -> settings.customFontName
                    else -> stringResource(R.string.ui_custom_font_pick)
                },
            shape = itemShape(1, itemCount),
            container = itemContainer(),
            content = cs.onSurface,
            enabled = customFontEnabled,
            onClick = {
                fontPickerLauncher.launch(
                    arrayOf(
                        "font/ttf",
                        "font/otf",
                        "application/x-font-ttf",
                        "application/x-font-opentype",
                        "application/octet-stream",
                        "*/*",
                    ),
                )
            },
            badge = cs.primary,
            badgeTint = cs.onPrimary,
        )
        PrefItem(
            icon = Icons.Filled.Brush,
            title = stringResource(R.string.ui_icon_style),
            subtitle = stringResource(settings.iconStyle.labelRes),
            shape = itemShape(2, itemCount),
            container = itemContainer(),
            content = cs.onSurface,
            onClick = { showIconStyleDialog = true },
            badge = cs.primary,
            badgeTint = cs.onPrimary,
        )
        PrefItem(
            icon = Icons.Filled.Category,
            title = stringResource(R.string.ui_icon_shape),
            subtitle = stringResource(settings.iconShape.labelRes),
            shape = itemShape(3, itemCount),
            container = itemContainer(),
            content = cs.onSurface,
            onClick = { showIconShapeSheet = true },
            badge = cs.primary,
            badgeTint = cs.onPrimary,
            end = { IconShapePreview(shape = settings.iconShape, icon = Icons.Filled.Category) },
        )
        PrefItem(
            icon = Icons.AutoMirrored.Filled.ArrowForward,
            title = stringResource(R.string.ui_arrow_icon),
            subtitle = stringResource(settings.arrowIconStyle.labelRes),
            shape = itemShape(4, itemCount),
            container = itemContainer(),
            content = cs.onSurface,
            onClick = { showArrowIconSheet = true },
            badge = cs.primary,
            badgeTint = cs.onPrimary,
            end = { ArrowBadgePreview(shape = settings.arrowShape, arrowStyle = settings.arrowIconStyle) },
        )
        PrefItem(
            icon = Icons.Filled.Interests,
            title = stringResource(R.string.ui_arrow_shape),
            subtitle =
                if (arrowShapeEnabled) {
                    stringResource(settings.arrowShape.labelRes)
                } else {
                    stringResource(R.string.ui_arrow_shape_enable_icon)
                },
            shape = itemShape(5, itemCount),
            container = itemContainer(),
            content = cs.onSurface,
            enabled = arrowShapeEnabled,
            onDisabledClick = {
                Toast.makeText(ctx, R.string.ui_arrow_shape_enable_icon_toast, Toast.LENGTH_SHORT).show()
            },
            onClick = { showArrowShapeSheet = true },
            badge = cs.primary,
            badgeTint = cs.onPrimary,
            end = { ArrowBadgePreview(shape = settings.arrowShape, arrowStyle = settings.arrowIconStyle) },
        )
    }

    if (showFontFamilyDialog) {
        OptionDialog(
            icon = Icons.Filled.Title,
            title = stringResource(R.string.ui_font_family),
            options = AppFontFamily.entries,
            selected = settings.fontFamily,
            label = { ctx.getString(it.labelRes) },
            onSelect = Appearance::setFontFamily,
            onDismiss = { showFontFamilyDialog = false },
        )
    }
    if (showIconStyleDialog) {
        OptionDialog(
            icon = Icons.Filled.Brush,
            title = stringResource(R.string.ui_icon_style),
            options = IconStyle.entries,
            selected = settings.iconStyle,
            label = { ctx.getString(it.labelRes) },
            onSelect = Appearance::setIconStyle,
            onDismiss = { showIconStyleDialog = false },
        )
    }
    if (showIconShapeSheet) {
        IconShapeSheet(
            title = stringResource(R.string.ui_icon_shape),
            previewIcon = Icons.Filled.Category,
            selected = settings.iconShape,
            onSelect = Appearance::setIconShape,
            onDismiss = { showIconShapeSheet = false },
        )
    }
    if (showArrowIconSheet) {
        ArrowIconSheet(
            title = stringResource(R.string.ui_arrow_icon),
            arrowShape = settings.arrowShape,
            selected = settings.arrowIconStyle,
            onSelect = Appearance::setArrowIconStyle,
            onDismiss = { showArrowIconSheet = false },
        )
    }
    if (showArrowShapeSheet) {
        IconShapeSheet(
            title = stringResource(R.string.ui_arrow_shape),
            previewIcon = settings.arrowIconStyle.toImageVector() ?: Icons.Rounded.ChevronRight,
            selected = settings.arrowShape,
            onSelect = Appearance::setArrowShape,
            onDismiss = { showArrowShapeSheet = false },
        )
    }
}

@Composable
internal fun LayoutDisplayGroup(initiallyExpanded: Boolean = false) {
    val ctx = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val settings by Appearance.settings.collectAsStateWithLifecycle()
    val prefStore = rememberComposePreferenceStore(DataStore.configurationStore)
    val alwaysShowAddress = prefStore.getBoolean(Key.ALWAYS_SHOW_ADDRESS, false)
    val blurredAddress = prefStore.getBoolean(Key.BLURRED_ADDRESS, false)
    val speedInterval = prefStore.getString(Key.SPEED_INTERVAL, "1000")
    val profileTrafficStats = prefStore.getBoolean(Key.PROFILE_TRAFFIC_STATISTICS, true)
    var showBarEffectDialog by rememberSaveable { mutableStateOf(false) }
    var showNavBarStyleDialog by rememberSaveable { mutableStateOf(false) }
    val barEffectEnabled = settings.blur && BlurSupported
    val trafficEnabled = speedInterval != "0"
    val itemCount = 7

    SettingGroup(
        icon = Icons.Filled.Dashboard,
        title = stringResource(R.string.ui_group_layout),
        initiallyExpanded = initiallyExpanded,
    ) {
        SwitchItem(
            icon = Icons.Filled.BlurOn,
            title = stringResource(R.string.ui_blur_effect),
            subtitle =
                if (BlurSupported) {
                    stringResource(R.string.ui_blur_effect_desc)
                } else {
                    stringResource(R.string.ui_requires_android_13)
                },
            shape = itemShape(0, itemCount),
            checked = settings.blur && BlurSupported,
            enabled = BlurSupported,
            onChange = Appearance::setBlur,
        )
        PrefItem(
            icon = Icons.Filled.CallToAction,
            title = stringResource(R.string.ui_nav_bar_style),
            subtitle = stringResource(settings.navigationBarStyle.labelRes),
            shape = itemShape(1, itemCount),
            container = itemContainer(),
            content = cs.onSurface,
            onClick = { showNavBarStyleDialog = true },
            badge = cs.primary,
            badgeTint = cs.onPrimary,
        )
        PrefItem(
            icon = Icons.Filled.Tab,
            title = stringResource(R.string.ui_bar_effect),
            subtitle =
                if (barEffectEnabled) {
                    stringResource(R.string.ui_bar_effect_desc, stringResource(settings.barEffect.labelRes))
                } else {
                    stringResource(R.string.ui_bar_effect_enable_blur)
                },
            shape = itemShape(2, itemCount),
            container = itemContainer(),
            content = cs.onSurface,
            enabled = barEffectEnabled,
            onDisabledClick = {
                Toast.makeText(ctx, R.string.ui_bar_effect_enable_blur_toast, Toast.LENGTH_SHORT).show()
            },
            onClick = { showBarEffectDialog = true },
            badge = cs.primary,
            badgeTint = cs.onPrimary,
        )
        SwitchItem(
            icon = Icons.Filled.GridView,
            title = stringResource(R.string.ui_profile_dual_column),
            subtitle = stringResource(R.string.ui_profile_dual_column_desc),
            shape = itemShape(3, itemCount),
            checked = settings.profileDualColumn,
            enabled = true,
            onChange = Appearance::setProfileDualColumn,
        )
        SwitchItem(
            icon = Icons.Filled.Visibility,
            title = stringResource(R.string.always_show_address),
            subtitle = stringResource(R.string.always_show_address_summary),
            shape = itemShape(4, itemCount),
            checked = alwaysShowAddress,
            enabled = true,
            onChange = { prefStore.putBoolean(Key.ALWAYS_SHOW_ADDRESS, it) },
        )
        SwitchItem(
            icon = Icons.Filled.VisibilityOff,
            title = stringResource(R.string.blurred_address),
            subtitle =
                if (alwaysShowAddress) {
                    stringResource(R.string.blurred_address_summary)
                } else {
                    stringResource(R.string.ui_blurred_address_enable_first)
                },
            shape = itemShape(5, itemCount),
            checked = blurredAddress,
            enabled = alwaysShowAddress,
            onChange = { prefStore.putBoolean(Key.BLURRED_ADDRESS, it) },
        )
        SwitchItem(
            icon = Icons.Filled.BarChart,
            title = stringResource(R.string.profile_traffic_statistics),
            subtitle =
                if (trafficEnabled) {
                    stringResource(R.string.profile_traffic_statistics_summary)
                } else {
                    stringResource(R.string.ui_profile_traffic_enable_speed_first)
                },
            shape = itemShape(6, itemCount),
            checked = profileTrafficStats,
            enabled = trafficEnabled,
            onChange = { prefStore.putBoolean(Key.PROFILE_TRAFFIC_STATISTICS, it) },
        )
    }

    if (showBarEffectDialog) {
        OptionDialog(
            icon = Icons.Filled.Tab,
            title = stringResource(R.string.ui_bar_effect),
            options = BarEffect.entries,
            selected = settings.barEffect,
            label = { ctx.getString(it.labelRes) },
            onSelect = Appearance::setBarEffect,
            onDismiss = { showBarEffectDialog = false },
        )
    }
    if (showNavBarStyleDialog) {
        OptionDialog(
            icon = Icons.Filled.CallToAction,
            title = stringResource(R.string.ui_nav_bar_style),
            options = NavigationBarStyle.entries,
            selected = settings.navigationBarStyle,
            label = { ctx.getString(it.labelRes) },
            onSelect = Appearance::setNavigationBarStyle,
            onDismiss = { showNavBarStyleDialog = false },
        )
    }
}

@Composable
internal fun GeneralAppearanceGroup(initiallyExpanded: Boolean = false) {
    val cs = MaterialTheme.colorScheme
    val settings by Appearance.settings.collectAsStateWithLifecycle()
    val prefStore = rememberComposePreferenceStore(DataStore.configurationStore)
    val languageEntries = stringArrayResource(R.array.language_entries)
    val languageValues = stringArrayResource(R.array.language_values)
    val currentLanguage = prefStore.getString(Key.APP_LANGUAGE, "")
    val currentLanguageLabel =
        languageValues.indexOf(currentLanguage)
            .takeIf { it in languageEntries.indices }
            ?.let { languageEntries[it] }
            ?: languageEntries.firstOrNull().orEmpty()
    var showLanguageDialog by rememberSaveable { mutableStateOf(false) }

    SettingGroup(
        icon = Icons.Filled.Tune,
        title = stringResource(R.string.ui_group_general),
        initiallyExpanded = initiallyExpanded,
    ) {
        PrefItem(
            icon = Icons.Filled.Language,
            title = stringResource(R.string.language),
            subtitle = currentLanguageLabel,
            shape = itemShape(0, 2),
            container = itemContainer(),
            content = cs.onSurface,
            onClick = { showLanguageDialog = true },
            badge = cs.primary,
            badgeTint = cs.onPrimary,
        )
        SwitchItem(
            icon = Icons.Filled.TouchApp,
            title = stringResource(R.string.ui_haptics),
            subtitle = stringResource(R.string.ui_haptics_desc),
            shape = itemShape(1, 2),
            checked = settings.hapticsEnabled,
            enabled = true,
            onChange = Appearance::setHapticsEnabled,
        )
    }

    if (showLanguageDialog) {
        OptionDialog(
            icon = Icons.Filled.Language,
            title = stringResource(R.string.language),
            options = languageValues.toList(),
            selected = currentLanguage,
            label = { value ->
                languageValues.indexOf(value)
                    .takeIf { it in languageEntries.indices }
                    ?.let { languageEntries[it] }
                    ?: value
            },
            onSelect = { value ->
                prefStore.putString(Key.APP_LANGUAGE, value)
                AppLocale.apply(value)
            },
            onDismiss = { showLanguageDialog = false },
        )
    }
}

@Composable
internal fun UiScaleGroup() {
    val cs = MaterialTheme.colorScheme
    val settings by Appearance.settings.collectAsStateWithLifecycle()
    var showDensityDialog by rememberSaveable { mutableStateOf(false) }
    var showFontDialog by rememberSaveable { mutableStateOf(false) }

    SettingGroup(
        icon = Icons.Filled.ZoomIn,
        title = stringResource(R.string.ui_scale_group),
        initiallyExpanded = false,
    ) {
        SwitchItem(
            icon = Icons.Filled.AspectRatio,
            title = stringResource(R.string.ui_auto_scale),
            subtitle = stringResource(R.string.ui_auto_scale_desc),
            shape = itemShape(0, 3),
            checked = settings.autoScaleUi,
            enabled = true,
            onChange = Appearance::setAutoScaleUi,
        )
        PrefItem(
            icon = Icons.Filled.ZoomIn,
            title = stringResource(R.string.ui_display_scale),
            subtitle =
                if (settings.autoScaleUi) {
                    stringResource(R.string.ui_scale_disabled_auto)
                } else {
                    stringResource(R.string.ui_display_scale_desc, settings.uiScale.toUiScalePercent())
                },
            shape = itemShape(1, 3),
            container = itemContainer(),
            content = cs.onSurface,
            enabled = !settings.autoScaleUi,
            badge = cs.primary,
            badgeTint = cs.onPrimary,
            onClick = { showDensityDialog = true },
        )
        PrefItem(
            icon = Icons.Filled.FormatSize,
            title = stringResource(R.string.ui_font_size),
            subtitle =
                if (settings.autoScaleUi) {
                    stringResource(R.string.ui_scale_disabled_auto)
                } else {
                    stringResource(R.string.ui_font_size_desc, settings.fontScale.toUiScalePercent())
                },
            shape = itemShape(2, 3),
            container = itemContainer(),
            content = cs.onSurface,
            enabled = !settings.autoScaleUi,
            badge = cs.primary,
            badgeTint = cs.onPrimary,
            onClick = { showFontDialog = true },
        )
    }

    if (showDensityDialog) {
        LiveScaleDialog(
            icon = Icons.Filled.ZoomIn,
            title = stringResource(R.string.ui_display_scale),
            description = stringResource(R.string.ui_display_scale_dialog_desc),
            currentScale = settings.uiScale,
            min = UI_SCALE_MIN,
            max = UI_SCALE_MAX,
            step = UI_SCALE_STEP,
            coerce = { it.coerceToUiScale() },
            onApply = Appearance::setUiScale,
            live = false,
            onDismiss = { showDensityDialog = false },
        )
    }

    if (showFontDialog) {
        LiveScaleDialog(
            icon = Icons.Filled.FormatSize,
            title = stringResource(R.string.ui_font_size),
            description = stringResource(R.string.ui_font_size_dialog_desc),
            currentScale = settings.fontScale,
            min = FONT_SCALE_MIN,
            max = FONT_SCALE_MAX,
            step = FONT_SCALE_STEP,
            coerce = { it.coerceToFontScale() },
            onApply = Appearance::setFontScale,
            live = false,
            onDismiss = { showFontDialog = false },
        )
    }
}

@Composable
private fun LiveScaleDialog(
    icon: ImageVector,
    title: String,
    description: String,
    currentScale: Float,
    min: Float,
    max: Float,
    step: Float,
    coerce: (Float) -> Float,
    onApply: (Float) -> Unit,
    onDismiss: () -> Unit,
    live: Boolean = true,
    onSaved: () -> Unit = {},
) {
    val original = rememberSaveable { coerce(currentScale) }
    var selected by rememberSaveable { mutableFloatStateOf(original) }
    var confirmed by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) { if (confirmed) onDismiss() }
    val cancel = {
        if (live && !confirmed) onApply(original)
        onDismiss()
    }
    val span = max - min
    val sliderTick = rememberStableHapticAction(HapticFeedbackType.SegmentTick)
    val sliderState =
        rememberSliderState(
            value = (selected - min) / span,
            steps = Math.round(span / step) - 1,
        )

    AppDialog(
        icon = icon,
        title = title,
        onDismiss = cancel,
        confirmButton = {
            DialogConfirmButton(stringResource(if (live) R.string.ui_save else R.string.ui_apply)) {
                confirmed = true
                if (!live && selected != original) onApply(selected)
                onDismiss()
                if (selected != original) onSaved()
            }
        },
        dismissButton = { DialogCancelButton(label = stringResource(R.string.ui_cancel), onClick = cancel) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    "${selected.toUiScalePercent()}%",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.headlineMedium,
                )
                Slider(
                    state = sliderState,
                    onValueChange = {
                        val snapped = coerce(min + it * span)
                        if (snapped != selected) sliderTick()
                        if (live && snapped != selected) onApply(snapped)
                        selected = snapped
                        sliderState.value = (snapped - min) / span
                    },
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        "${min.toUiScalePercent()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "${max.toUiScalePercent()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}

@Composable
internal fun BackgroundGroup() {
    val ctx = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val settings by Appearance.settings.collectAsStateWithLifecycle()
    val event = remember { SeasonalEvent.on() }
    var showPicker by rememberSaveable { mutableStateOf(false) }
    var showIntervalDialog by rememberSaveable { mutableStateOf(false) }
    val none = settings.backgroundType == BackgroundType.NONE
    val random = settings.backgroundType == BackgroundType.RANDOM
    val count = 4
    val types = remember { BackgroundType.entries.filter { it !in BackgroundType.SEASONAL } }

    SettingGroup(
        icon = Icons.Filled.Animation,
        title = stringResource(R.string.ui_animated_background),
        initiallyExpanded = false,
    ) {
        PrefItem(
            icon = Icons.Filled.Animation,
            title = stringResource(R.string.ui_choose_background),
            subtitle = "${stringResource(settings.backgroundType.labelRes)}: ${stringResource(settings.backgroundType.descriptionRes)}",
            shape = itemShape(0, count),
            container = itemContainer(),
            content = cs.onSurface,
            badge = cs.primary,
            badgeTint = cs.onPrimary,
            onClick = { showPicker = true },
        )
        PrefItem(
            icon = Icons.Filled.Shuffle,
            title = stringResource(R.string.ui_random_interval),
            subtitle =
                if (random) {
                    stringResource(settings.randomInterval.labelRes)
                } else {
                    stringResource(R.string.ui_random_interval_pick_random_first)
                },
            shape = itemShape(1, count),
            container = itemContainer(),
            content = cs.onSurface,
            enabled = random,
            badge = cs.primary,
            badgeTint = cs.onPrimary,
            onClick = { showIntervalDialog = true },
        )
        SwitchItem(
            icon = Icons.Filled.Layers,
            title = stringResource(R.string.ui_background_parallax),
            subtitle =
                if (none) {
                    stringResource(R.string.ui_background_pick_first)
                } else {
                    stringResource(R.string.ui_background_parallax_desc)
                },
            shape = itemShape(count - 2, count),
            checked = settings.backgroundParallax,
            enabled = !none,
            onChange = Appearance::setBackgroundParallax,
        )
        SwitchItem(
            icon = Icons.Filled.Celebration,
            title = stringResource(R.string.ui_seasonal_themes),
            subtitle =
                when {
                    none -> stringResource(R.string.ui_background_pick_first)
                    event != null -> stringResource(R.string.ui_seasonal_themes_active, stringResource(event.labelRes), event.endLabel)
                    else -> stringResource(R.string.ui_seasonal_themes_desc)
                },
            shape = itemShape(count - 1, count),
            checked = settings.seasonalThemes,
            enabled = !none,
            onChange = Appearance::setSeasonalThemes,
        )
    }

    if (showPicker) {
        OptionDialog(
            icon = Icons.Filled.Animation,
            title = stringResource(R.string.ui_animated_background),
            options = types,
            selected = settings.backgroundType,
            label = { ctx.getString(it.labelRes) },
            onSelect = Appearance::setBackgroundType,
            onDismiss = { showPicker = false },
        )
    }
    if (showIntervalDialog) {
        OptionDialog(
            icon = Icons.Filled.Shuffle,
            title = stringResource(R.string.ui_random_interval),
            options = RandomInterval.entries,
            selected = settings.randomInterval,
            label = { ctx.getString(it.labelRes) },
            onSelect = Appearance::setRandomInterval,
            onDismiss = { showIntervalDialog = false },
        )
    }
}

@Composable
internal fun NightModeGroup() {
    val settings by Appearance.settings.collectAsStateWithLifecycle()
    SettingGroup(
        icon = Icons.Filled.BrightnessMedium,
        title = stringResource(R.string.ui_night_mode),
        initiallyExpanded = false,
    ) {
        val options =
            listOf(
                Triple(R.string.ui_theme_dark, Icons.Filled.DarkMode, ThemeMode.DARK),
                Triple(R.string.ui_theme_light, Icons.Filled.LightMode, ThemeMode.LIGHT),
                Triple(R.string.ui_theme_system, Icons.Filled.SettingsSuggest, ThemeMode.SYSTEM),
            )
        options.forEachIndexed { index, (labelRes, icon, mode) ->
            NightModeItem(
                title = stringResource(labelRes),
                icon = icon,
                selected = settings.mode == mode,
                shape = itemShape(index, options.size),
                onClick = { Appearance.setMode(mode) },
            )
        }
    }
}

@Composable
internal fun NightModeItem(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    shape: Shape,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    PrefItem(
        icon = icon,
        title = title,
        subtitle = null,
        shape = shape,
        container = if (selected) cs.primaryContainer else itemContainer(),
        content = if (selected) cs.onPrimaryContainer else cs.onSurface,
        onClick = onClick,
        badge = if (selected) cs.onSecondaryContainer else cs.primary,
        badgeTint = if (selected) cs.secondaryContainer else cs.onPrimary,
        end = {
            Icon(
                if (selected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                modifier = Modifier.padding(end = 8.dp),
            )
        },
    )
}
