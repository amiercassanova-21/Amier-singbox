@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package io.nekohasekai.sagernet.ui.settings

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InvertColors
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tonality
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kmpalette.rememberPaletteState
import com.materialkolor.ktx.fixIfDisliked
import com.materialkolor.ktx.isDisliked
import com.materialkolor.palette.themeColors
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.AppModalBottomSheet
import io.nekohasekai.sagernet.ui.components.dialogs.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogConfirmButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogOptionRow
import io.nekohasekai.sagernet.ui.components.dialogs.ShapedIconBadge
import io.nekohasekai.sagernet.ui.components.dialogs.SheetItemSurface
import io.nekohasekai.sagernet.ui.components.dialogs.WindowBlurEffect
import io.nekohasekai.sagernet.ui.components.dialogs.groupedItemShape
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.theme.Appearance
import io.nekohasekai.sagernet.ui.theme.COLOR_ANIM_DEFAULT_MS
import io.nekohasekai.sagernet.ui.theme.COLOR_ANIM_OPTIONS_MS
import io.nekohasekai.sagernet.ui.theme.ContrastPreset
import io.nekohasekai.sagernet.ui.theme.PaletteRole
import io.nekohasekai.sagernet.ui.theme.PaletteStyle
import io.nekohasekai.sagernet.ui.theme.coerceToColorAnimMs
import io.nekohasekai.sagernet.ui.theme.decodeImageBitmap
import io.nekohasekai.sagernet.ui.theme.get
import io.nekohasekai.sagernet.ui.theme.harmonyColors
import io.nekohasekai.sagernet.ui.theme.paletteColorScheme
import io.nekohasekai.sagernet.ui.theme.parseHexColor
import io.nekohasekai.sagernet.ui.theme.seedColor
import io.nekohasekai.sagernet.ui.theme.toHexString
import io.nekohasekai.sagernet.ui.theme.tonalRamp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val SheetGroupGap = 12.dp

@Composable
internal fun ContrastDialog(onDismiss: () -> Unit) {
    val original = rememberSaveable { Appearance.settings.value.contrast }
    var selected by rememberSaveable { mutableFloatStateOf(original) }
    var confirmed by remember { mutableStateOf(false) }
    val cancel = {
        if (!confirmed) Appearance.setContrast(original)
        onDismiss()
    }

    AppDialog(
        icon = Icons.Filled.Contrast,
        title = stringResource(R.string.ui_contrast),
        onDismiss = cancel,
        confirmButton = {
            DialogConfirmButton(stringResource(R.string.ui_save)) {
                confirmed = true
                onDismiss()
            }
        },
        dismissButton = { DialogCancelButton(label = stringResource(R.string.ui_cancel), onClick = cancel) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ContrastPreset.entries.forEach { preset ->
                    DialogOptionRow(
                        label = stringResource(preset.labelRes),
                        selected = kotlin.math.abs(selected - preset.value) < 0.01f,
                        onClick = {
                            selected = preset.value
                            Appearance.setContrast(preset.value)
                        },
                    )
                }
            }
        },
    )
}

@Composable
internal fun ColorAnimationDialog(onDismiss: () -> Unit) {
    val original = rememberSaveable {
        Appearance.settings.value.colorAnimationMs
            .coerceToColorAnimMs()
    }
    var selected by rememberSaveable { mutableIntStateOf(original) }

    AppDialog(
        icon = Icons.Filled.Timer,
        title = stringResource(R.string.ui_animation_duration),
        onDismiss = onDismiss,
        confirmButton = {
            DialogConfirmButton(stringResource(R.string.ui_save)) {
                Appearance.setColorAnimationMs(selected)
                onDismiss()
            }
        },
        dismissButton = { DialogCancelButton(label = stringResource(R.string.ui_cancel), onClick = onDismiss) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                (COLOR_ANIM_OPTIONS_MS + original).distinct().sorted().forEach { ms ->
                    DialogOptionRow(
                        label = if (ms == COLOR_ANIM_DEFAULT_MS) stringResource(R.string.ui_animation_duration_default, ms) else stringResource(R.string.ui_animation_duration_ms, ms),
                        selected = ms == selected,
                        onClick = { selected = ms },
                    )
                }
            }
        },
    )
}

@Composable
private fun ColorSheetScaffold(
    startLabel: String,
    onStart: () -> Unit,
    endLabel: String,
    onEnd: () -> Unit,
    onDismiss: () -> Unit,
    startEnabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val sheetState =
        rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        )
    AppModalBottomSheet(
        modifier = Modifier.statusBarsPadding(),
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        WindowBlurEffect()
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(bottom = 32.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = hapticClick(block = onStart),
                    enabled = startEnabled,
                    shapes = ButtonDefaults.shapes(),
                ) { Text(startLabel) }
                Button(
                    onClick = hapticClick(block = onEnd),
                    shapes = ButtonDefaults.shapes(),
                ) { Text(endLabel) }
            }
            Spacer(Modifier.height(SheetGroupGap))
            content()
        }
    }
}

@Composable
internal fun CustomColorSheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by Appearance.settings.collectAsStateWithLifecycle()
    var color by remember { mutableStateOf(settings.seedColor) }
    var hexText by remember { mutableStateOf(settings.seedColor.toHexString()) }
    var candidates by remember { mutableStateOf<List<Color>>(emptyList()) }
    var extracting by remember { mutableStateOf(false) }

    fun setColor(
        c: Color,
        syncHex: Boolean = true,
    ) {
        color = c
        if (syncHex) hexText = c.toHexString()
        Appearance.setCustomSeed(c.toArgb())
    }

    val paletteState = rememberPaletteState()
    var pendingImage by remember { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(pendingImage) {
        val image = pendingImage ?: return@LaunchedEffect
        paletteState.generate(image)
        val colors = paletteState.palette
            ?.themeColors(fallback = color)
            .orEmpty()
            .ifEmpty { listOf(color) }
        candidates = colors
        setColor(colors.first())
        extracting = false
        pendingImage = null
    }

    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            extracting = true
            scope.launch {
                val image = decodeImageBitmap(context, uri)
                if (image == null) {
                    extracting = false
                    Toast.makeText(context, R.string.ui_failed_read_image, Toast.LENGTH_SHORT).show()
                } else {
                    pendingImage = image
                }
            }
        }

    var showCmfSheet by remember { mutableStateOf(false) }
    if (showCmfSheet) {
        ColorPickSheet(
            title = stringResource(R.string.ui_cmf_tertiary_seed),
            initial = settings.cmfTertiarySeed.let { if (it != 0) Color(it) else color },
            onApply = { Appearance.setCmfTertiarySeed(it.toArgb()) },
            onDismiss = { showCmfSheet = false },
        )
    }

    ColorSheetScaffold(
        startLabel = stringResource(R.string.ui_use_preset),
        onStart = {
            Appearance.setCustomSeed(0)
            Toast.makeText(context, R.string.ui_reverted_preset_toast, Toast.LENGTH_SHORT).show()
            onDismiss()
        },
        endLabel = stringResource(R.string.ui_done),
        onEnd = onDismiss,
        onDismiss = onDismiss,
    ) {
        ColorEditorGroup(
            label = stringResource(R.string.ui_seed_color),
            color = color,
            hexText = hexText,
            onHexChange = {
                hexText = it
                parseHexColor(it)?.let { parsed -> setColor(parsed, syncHex = false) }
            },
            onColor = { setColor(it) },
        )

        Spacer(Modifier.height(SheetGroupGap))
        val imageCount = if (candidates.size > 1) 2 else 1
        SheetItemSurface(
            shape = groupedItemShape(0, imageCount),
            onClick = {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            enabled = !extracting,
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ShapedIconBadge(Icons.Filled.Image)
                Text(
                    stringResource(if (extracting) R.string.ui_reading_image else R.string.ui_extract_from_image),
                    modifier = Modifier.padding(start = 16.dp),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        if (candidates.size > 1) {
            SheetItemSurface(shape = groupedItemShape(1, 2)) {
                Column(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        stringResource(R.string.ui_colors_from_image),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        candidates.forEach { c ->
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable(onClick = hapticClick(block = { setColor(c) }), role = Role.Button)
                                    .padding(4.dp),
                            ) {
                                SeedPreview(c, selected = c == color)
                            }
                        }
                    }
                }
            }
        }

        if (settings.paletteStyle == PaletteStyle.Cmf) {
            Spacer(Modifier.height(SheetGroupGap))
            ColorRoleRow(
                icon = Icons.Filled.ColorLens,
                title = stringResource(R.string.ui_cmf_tertiary_seed),
                argb = settings.cmfTertiarySeed,
                emptyLabel = stringResource(R.string.ui_auto_from_seed),
                autoColor = MaterialTheme.colorScheme.tertiary,
                shape = groupedItemShape(0, 1),
                onClick = { showCmfSheet = true },
                onReset = { Appearance.setCmfTertiarySeed(0) },
            )
        }

        if (color.isDisliked()) {
            Spacer(Modifier.height(SheetGroupGap))
            SheetItemSurface(
                shape = groupedItemShape(0, 1),
                onClick = { setColor(color.fixIfDisliked()) },
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ShapedIconBadge(Icons.Filled.AutoFixHigh)
                    Column(Modifier.weight(1f).padding(start = 16.dp)) {
                        Text(
                            stringResource(R.string.ui_fix_disliked_color),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            stringResource(R.string.ui_fix_disliked_color_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        val harmony = remember(color) { harmonyColors(color) }
        if (harmony.isNotEmpty()) {
            Spacer(Modifier.height(SheetGroupGap))
            SheetItemSurface(shape = groupedItemShape(0, 1)) {
                Column(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        stringResource(R.string.ui_color_harmony),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        harmony.forEach { c ->
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable(onClick = hapticClick(block = { setColor(c) }), role = Role.Button)
                                    .padding(4.dp),
                            ) {
                                SeedPreview(c, selected = c == color)
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(SheetGroupGap))
        SheetItemSurface(shape = groupedItemShape(0, 1)) {
            Column(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    stringResource(R.string.ui_tonal_palette),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                TonalRamp(seed = color)
            }
        }
    }
}

@Composable
internal fun RoleOverrideSheet(onDismiss: () -> Unit) {
    val settings by Appearance.settings.collectAsStateWithLifecycle()
    var editing by rememberSaveable { mutableStateOf<PaletteRole?>(null) }

    ColorSheetScaffold(
        startLabel = stringResource(R.string.ui_reset_all),
        onStart = { Appearance.clearRoleOverrides() },
        endLabel = stringResource(R.string.ui_done),
        onEnd = onDismiss,
        onDismiss = onDismiss,
        startEnabled = !settings.roleOverrides.isEmpty,
    ) {
        val roles = PaletteRole.entries
        roles.forEachIndexed { index, role ->
            ColorRoleRow(
                icon = role.icon,
                title = stringResource(role.labelRes),
                argb = settings.roleOverrides.get(role),
                emptyLabel = stringResource(R.string.ui_automatic),
                autoColor = role.themeColor(MaterialTheme.colorScheme),
                shape = groupedItemShape(index, roles.size),
                onClick = { editing = role },
                onReset = { Appearance.setRoleOverride(role, 0) },
            )
        }
    }

    editing?.let { role ->
        ColorPickSheet(
            title = stringResource(role.labelRes),
            initial = settings.roleOverrides.get(role).let { if (it != 0) Color(it) else settings.seedColor },
            onApply = { Appearance.setRoleOverride(role, it.toArgb()) },
            onDismiss = { editing = null },
        )
    }
}

@Composable
private fun ColorPickSheet(
    title: String,
    initial: Color,
    onApply: (Color) -> Unit,
    onDismiss: () -> Unit,
) {
    var color by remember { mutableStateOf(initial) }
    var hexText by remember { mutableStateOf(initial.toHexString()) }

    ColorSheetScaffold(
        startLabel = stringResource(R.string.ui_cancel),
        onStart = onDismiss,
        endLabel = stringResource(R.string.ui_apply),
        onEnd = {
            onApply(color)
            onDismiss()
        },
        onDismiss = onDismiss,
    ) {
        ColorEditorGroup(
            label = title,
            color = color,
            hexText = hexText,
            onHexChange = {
                hexText = it
                parseHexColor(it)?.let { parsed -> color = parsed }
            },
            onColor = {
                color = it
                hexText = it.toHexString()
            },
        )
    }
}

@Composable
private fun ColorEditorGroup(
    label: String,
    color: Color,
    hexText: String,
    onHexChange: (String) -> Unit,
    onColor: (Color) -> Unit,
) {
    SheetItemSurface(shape = groupedItemShape(0, 3)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShapedIconBadge(Icons.Filled.Colorize)
            Column(Modifier.weight(1f).padding(horizontal = 16.dp)) {
                Text(
                    label,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            SeedPreview(color)
        }
    }
    SheetItemSurface(shape = groupedItemShape(1, 3)) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
            HsvSliders(color = color, onColor = onColor)
        }
    }
    SheetItemSurface(shape = groupedItemShape(2, 3)) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShapedIconBadge(Icons.Filled.Tag)
            val hexState = rememberTextFieldState(initialText = hexText)
            val currentHexText by rememberUpdatedState(hexText)
            val currentOnHexChange by rememberUpdatedState(onHexChange)
            LaunchedEffect(hexState) {
                snapshotFlow { hexState.text.toString() }.collect { current ->
                    if (current != currentHexText) currentOnHexChange(current)
                }
            }
            LaunchedEffect(hexText) {
                if (hexState.text.toString() != hexText) {
                    hexState.setTextAndPlaceCursorAtEnd(hexText)
                }
            }
            OutlinedTextField(
                state = hexState,
                lineLimits = TextFieldLineLimits.SingleLine,
                isError = parseHexColor(hexText) == null,
                modifier = Modifier.weight(1f),
                colors =
                    OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = Color.Transparent,
                        errorBorderColor = Color.Transparent,
                    ),
            )
        }
    }
}

@Composable
private fun ColorRoleRow(
    icon: ImageVector,
    title: String,
    argb: Int,
    emptyLabel: String,
    autoColor: Color,
    shape: androidx.compose.ui.graphics.Shape,
    onClick: () -> Unit,
    onReset: () -> Unit,
) {
    SheetItemSurface(shape = shape, onClick = onClick) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShapedIconBadge(icon)
            Column(Modifier.weight(1f).padding(horizontal = 16.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (argb == 0) {
                    Text(
                        emptyLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (argb != 0) {
                IconButton(onClick = hapticClick(block = onReset), shapes = IconButtonDefaults.shapes()) {
                    Icon(Icons.Filled.Restore, contentDescription = stringResource(R.string.ui_reset))
                }
            }
            SeedPreview(if (argb != 0) Color(argb) else autoColor)
        }
    }
}

@Composable
internal fun rememberSeedScheme(seed: Color): ColorScheme? {
    val settings by Appearance.settings.collectAsStateWithLifecycle()
    val scheme by produceState<ColorScheme?>(
        initialValue = null,
        seed,
        settings.paletteStyle,
        settings.colorSpec,
        settings.schemePlatform,
    ) {
        value =
            withContext(Dispatchers.Default) {
                paletteColorScheme(seed, false, settings.paletteStyle, settings.colorSpec, platform = settings.schemePlatform)
            }
    }
    return scheme
}

@Composable
private fun SeedPreview(
    seed: Color,
    selected: Boolean = false,
) {
    val current = rememberSeedScheme(seed)
    if (current != null) SwatchContent(current, selected) else FallbackSwatchContent(seed, selected)
}

private fun PaletteRole.themeColor(cs: ColorScheme): Color = when (this) {
    PaletteRole.PRIMARY -> cs.primary
    PaletteRole.SECONDARY -> cs.secondary
    PaletteRole.TERTIARY -> cs.tertiary
    PaletteRole.NEUTRAL -> cs.surfaceContainerHighest
    PaletteRole.NEUTRAL_VARIANT -> cs.surfaceVariant
    PaletteRole.ERROR -> cs.error
}

private val PaletteRole.icon: ImageVector
    get() =
        when (this) {
            PaletteRole.PRIMARY -> Icons.Filled.Palette
            PaletteRole.SECONDARY -> Icons.Filled.ColorLens
            PaletteRole.TERTIARY -> Icons.Filled.Brush
            PaletteRole.NEUTRAL -> Icons.Filled.Tonality
            PaletteRole.NEUTRAL_VARIANT -> Icons.Filled.InvertColors
            PaletteRole.ERROR -> Icons.Filled.ErrorOutline
        }

@Composable
private fun HsvSliders(
    color: Color,
    onColor: (Color) -> Unit,
) {
    val hsv = remember(color) { FloatArray(3).also { android.graphics.Color.colorToHSV(color.toArgb(), it) } }
    var hue by remember { mutableFloatStateOf(hsv[0]) }
    var sat by remember { mutableFloatStateOf(hsv[1]) }
    var value by remember { mutableFloatStateOf(hsv[2]) }
    val hueState = rememberSliderState(value = hue / 360f)
    val satState = rememberSliderState(value = sat)
    val valueState = rememberSliderState(value = value)

    LaunchedEffect(color) {
        val fromState = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value)))
        if (fromState.toArgb() != color.toArgb()) {
            hue = hsv[0]
            sat = hsv[1]
            value = hsv[2]
            hueState.value = hue / 360f
            satState.value = sat
            valueState.value = value
        }
    }

    fun emit() = onColor(Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value))))

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(stringResource(R.string.ui_hue), style = MaterialTheme.typography.labelMedium)
        Slider(
            state = hueState,
            onValueChange = {
                hue = it * 360f
                hueState.value = it
                emit()
            },
        )
        Text(stringResource(R.string.ui_saturation), style = MaterialTheme.typography.labelMedium)
        Slider(
            state = satState,
            onValueChange = {
                sat = it
                satState.value = it
                emit()
            },
        )
        Text(stringResource(R.string.ui_brightness), style = MaterialTheme.typography.labelMedium)
        Slider(
            state = valueState,
            onValueChange = {
                value = it
                valueState.value = it
                emit()
            },
        )
    }
}

@Composable
private fun TonalRamp(seed: Color) {
    val ramp = remember(seed) { tonalRamp(seed) }
    Row(
        Modifier
            .fillMaxWidth()
            .height(36.dp)
            .clip(RoundedCornerShape(12.dp)),
    ) {
        ramp.forEach { (_, c) ->
            Box(
                Modifier
                    .weight(1f)
                    .height(36.dp)
                    .background(c),
            )
        }
    }
}
