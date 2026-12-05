@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)

package io.nekohasekai.sagernet.ui.settings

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.ui.components.dialogs.AppModalBottomSheet
import io.nekohasekai.sagernet.ui.components.dialogs.WindowBlurEffect
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.theme.ArrowIconStyle
import io.nekohasekai.sagernet.ui.theme.IconBadgeShape
import io.nekohasekai.sagernet.ui.theme.toComposeShape
import io.nekohasekai.sagernet.ui.theme.toImageVector

private const val PickerColumns = 3

@Composable
internal fun IconShapePreview(
    shape: IconBadgeShape,
    icon: ImageVector,
) {
    val cs = MaterialTheme.colorScheme
    val composeShape = shape.toComposeShape()
    if (composeShape != null) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(composeShape)
                .background(cs.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = cs.onPrimaryContainer,
                modifier = Modifier.size(18.dp),
            )
        }
    } else {
        Box(
            modifier = Modifier.size(32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = cs.primary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
internal fun ArrowBadgePreview(
    shape: IconBadgeShape,
    arrowStyle: ArrowIconStyle,
) {
    val cs = MaterialTheme.colorScheme
    val arrowVector = arrowStyle.toImageVector()
    if (arrowVector == null) {
        Box(
            modifier = Modifier.size(32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.VisibilityOff,
                contentDescription = null,
                tint = cs.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
        return
    }
    val composeShape = shape.toComposeShape()
    if (composeShape != null) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(composeShape)
                .background(cs.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = arrowVector,
                contentDescription = null,
                tint = cs.onSurface,
                modifier = Modifier.size(18.dp),
            )
        }
    } else {
        Box(
            modifier = Modifier.size(32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = arrowVector,
                contentDescription = null,
                tint = cs.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
internal fun IconShapeSheet(
    title: String,
    previewIcon: ImageVector,
    selected: IconBadgeShape,
    onSelect: (IconBadgeShape) -> Unit,
    onDismiss: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    AppModalBottomSheet(
        modifier = Modifier.statusBarsPadding(),
        onDismissRequest = onDismiss,
    ) {
        WindowBlurEffect()
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = cs.onSurface,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            )
            Spacer(Modifier.height(8.dp))
            IconBadgeShape.entries.chunked(PickerColumns).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowItems.forEach { shapeOption ->
                        Box(Modifier.weight(1f)) {
                            IconShapeTile(
                                shapeOption = shapeOption,
                                previewIcon = previewIcon,
                                selected = shapeOption == selected,
                                onClick = { onSelect(shapeOption) },
                            )
                        }
                    }
                    repeat(PickerColumns - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun IconShapeTile(
    shapeOption: IconBadgeShape,
    previewIcon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val composeShape = shapeOption.toComposeShape()
    val cardBg = if (selected) cs.primaryContainer else cs.surfaceContainer
    val labelColor = if (selected) cs.onPrimaryContainer else cs.onSurface
    val badgeBg = if (selected) cs.primary else cs.surfaceContainerHighest
    val badgeIconTint = if (selected) cs.onPrimary else cs.onSurface

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(cardBg)
            .clickable(onClick = hapticClick(block = onClick), role = Role.Button)
            .padding(horizontal = 8.dp, vertical = 12.dp),
    ) {
        Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
            if (composeShape != null) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(composeShape)
                        .background(badgeBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = previewIcon,
                        contentDescription = null,
                        tint = badgeIconTint,
                        modifier = Modifier.size(24.dp),
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .border(
                            width = 1.5.dp,
                            color = (if (selected) cs.primary else cs.outlineVariant).copy(alpha = 0.7f),
                            shape = RoundedCornerShape(14.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = previewIcon,
                        contentDescription = null,
                        tint = if (selected) cs.primary else cs.onSurfaceVariant,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(cs.tertiary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = cs.onTertiary,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(shapeOption.labelRes),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun ArrowIconSheet(
    title: String,
    arrowShape: IconBadgeShape,
    selected: ArrowIconStyle,
    onSelect: (ArrowIconStyle) -> Unit,
    onDismiss: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    AppModalBottomSheet(
        modifier = Modifier.statusBarsPadding(),
        onDismissRequest = onDismiss,
    ) {
        WindowBlurEffect()
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = cs.onSurface,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            )
            Spacer(Modifier.height(8.dp))
            ArrowIconStyle.entries.chunked(PickerColumns).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowItems.forEach { styleOption ->
                        Box(Modifier.weight(1f)) {
                            ArrowIconTile(
                                styleOption = styleOption,
                                arrowShape = arrowShape,
                                selected = styleOption == selected,
                                onClick = { onSelect(styleOption) },
                            )
                        }
                    }
                    repeat(PickerColumns - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ArrowIconTile(
    styleOption: ArrowIconStyle,
    arrowShape: IconBadgeShape,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val composeShape = arrowShape.toComposeShape()
    val vector = styleOption.toImageVector()
    val cardBg = if (selected) cs.primaryContainer else cs.surfaceContainer
    val labelColor = if (selected) cs.onPrimaryContainer else cs.onSurface
    val badgeBg = if (selected) cs.primary else cs.surfaceContainerHighest
    val badgeIconTint = if (selected) cs.onPrimary else cs.onSurface

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(cardBg)
            .clickable(onClick = hapticClick(block = onClick), role = Role.Button)
            .padding(horizontal = 8.dp, vertical = 12.dp),
    ) {
        Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
            if (vector == null) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .border(
                            width = 1.5.dp,
                            color = (if (selected) cs.primary else cs.outlineVariant).copy(alpha = 0.7f),
                            shape = RoundedCornerShape(14.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.VisibilityOff,
                        contentDescription = null,
                        tint = if (selected) cs.primary else cs.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                }
            } else if (composeShape != null) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(composeShape)
                        .background(badgeBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = vector,
                        contentDescription = null,
                        tint = badgeIconTint,
                        modifier = Modifier.size(24.dp),
                    )
                }
            } else {
                Box(
                    modifier = Modifier.size(44.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = vector,
                        contentDescription = null,
                        tint = if (selected) cs.primary else cs.onSurface,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(cs.tertiary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = cs.onTertiary,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(styleOption.labelRes),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}
