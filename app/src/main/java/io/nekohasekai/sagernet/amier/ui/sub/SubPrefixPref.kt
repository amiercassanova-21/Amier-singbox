package io.nekohasekai.sagernet.amier.ui.sub

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.amier.sub.SubLinks
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogConfirmButton
import io.nekohasekai.sagernet.ui.components.preferences.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.preferences.PrefActionRow

/** Awalan nama akun per link; hanya tampil bila langganan berisi dua link atau lebih. */
@Composable
fun SubPrefixPref(store: ComposePreferenceStore) {
    val links = SubLinks.parse(store.getString(Key.SUBSCRIPTION_LINK, ""))
    if (links.size < 2) return
    val prefixes = SubLinks.prefixes(links)
    val original = stringResource(R.string.amier_sub_prefix_original)
    val title = stringResource(R.string.amier_sub_prefix)
    var open by remember { mutableStateOf(false) }

    PrefActionRow(
        title = title,
        summary = prefixes.joinToString { it.ifEmpty { original } },
        icon = Icons.Rounded.Title,
        onClick = { open = true },
    )
    if (!open) return

    val drafts = remember(links) { mutableStateListOf(*prefixes.toTypedArray()) }
    AppDialog(
        icon = Icons.Rounded.Title,
        title = title,
        onDismiss = { open = false },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    stringResource(R.string.amier_sub_prefix_help),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                links.forEachIndexed { i, link ->
                    OutlinedTextField(
                        value = drafts[i],
                        onValueChange = { drafts[i] = it.take(SubLinks.MAX_PREFIX) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text(SubLinks.label(link.url), maxLines = 1) },
                        placeholder = { Text(original) },
                        shape = RoundedCornerShape(16.dp),
                    )
                }
            }
        },
        confirmButton = {
            DialogConfirmButton(label = stringResource(android.R.string.ok)) {
                store.putString(Key.SUBSCRIPTION_LINK, SubLinks.join(links, drafts))
                open = false
            }
        },
        dismissButton = {
            DialogCancelButton(label = stringResource(android.R.string.cancel)) { open = false }
        },
    )
}
