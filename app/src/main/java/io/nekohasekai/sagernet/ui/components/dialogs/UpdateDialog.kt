package io.nekohasekai.sagernet.ui.components.dialogs

import android.text.format.Formatter
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.ktx.launchCustomTab
import io.nekohasekai.sagernet.ui.components.ExpressivePillBadge
import io.nekohasekai.sagernet.ui.components.WavyLinearProgress
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.utils.AppReleaseInfo
import io.nekohasekai.sagernet.utils.AppUpdateManager
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import io.nekohasekai.sagernet.ui.components.navigation.RollingNumberText

@Composable
fun AppUpdateDialog(
    release: AppReleaseInfo,
    showSkipButton: Boolean = true,
    onDismiss: () -> Unit,
    onSkipVersion: () -> Unit = {},
    onShowMessage: ((String) -> Unit)? = null,
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()

    var downloading by remember(release.tagName) { mutableStateOf(false) }
    var progress by remember(release.tagName) { mutableFloatStateOf(-1f) }
    var downloadedBytes by remember(release.tagName) { mutableLongStateOf(0L) }
    var totalBytes by remember(release.tagName) { mutableLongStateOf(release.apkSizeBytes) }
    var downloadedApk by remember(release.tagName) { mutableStateOf<File?>(null) }
    var errorMessage by remember(release.tagName) { mutableStateOf<String?>(null) }
    var downloadJob by remember(release.tagName) { mutableStateOf<Job?>(null) }

    DisposableEffect(release.tagName) {
        onDispose {
            downloadJob?.cancel()
        }
    }

    val startDownload: () -> Unit = {
        if (release.apkDownloadUrl == null) {
            context.launchCustomTab(release.htmlUrl)
            onDismiss()
        } else {
            errorMessage = null
            downloading = true
            progress = -1f
            downloadedBytes = 0L
            downloadJob = scope.launch {
                try {
                    val apk = AppUpdateManager.downloadApk(context, release) { done, total ->
                        downloadedBytes = done
                        totalBytes = total
                        progress = if (total > 0L) (done.toFloat() / total.toFloat()).coerceIn(0f, 1f) else -1f
                    }
                    downloadedApk = apk
                    downloading = false
                    val launched = AppUpdateManager.installApk(context, apk)
                    if (!launched) {
                        val hint = context.getString(R.string.app_update_install_permission_hint)
                        if (onShowMessage != null) {
                            onShowMessage(hint)
                        } else {
                            Toast.makeText(context, hint, Toast.LENGTH_LONG).show()
                        }
                    }
                } catch (_: CancellationException) {
                    downloading = false
                } catch (e: Exception) {
                    downloading = false
                    errorMessage = e.localizedMessage ?: e.javaClass.simpleName
                }
            }
        }
    }

    AppDialog(
        icon = Icons.Rounded.NewReleases,
        title = stringResource(R.string.app_update_available),
        onDismiss = {
            if (!downloading) onDismiss()
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ExpressivePillBadge(
                        text = stringResource(
                            if (release.isPrerelease) {
                                R.string.app_update_channel_preview
                            } else {
                                R.string.app_update_channel_stable
                            },
                        ),
                        containerColor = if (release.isPrerelease) cs.tertiaryContainer else cs.primaryContainer,
                        contentColor = if (release.isPrerelease) cs.onTertiaryContainer else cs.onPrimaryContainer,
                    )
                    Text(
                        text = "${AppUpdateManager.currentDisplayVersion} → ${release.tagName}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurface,
                    )
                }

                if (release.apkSizeBytes > 0L) {
                    Text(
                        text = stringResource(
                            R.string.app_update_apk_size,
                            Formatter.formatShortFileSize(context, release.apkSizeBytes),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }

                if (release.body.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = cs.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp),
                    ) {
                        Text(
                            text = release.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(12.dp),
                        )
                    }
                }

                if (downloading) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (progress >= 0f) {
                            WavyLinearProgress(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            RollingNumberText(
                                text = stringResource(
                                    R.string.app_update_downloading_progress,
                                    (progress * 100).toInt(),
                                    Formatter.formatShortFileSize(context, downloadedBytes),
                                    Formatter.formatShortFileSize(context, totalBytes),
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = cs.primary,
                            )
                        } else {
                            LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Text(
                                text = stringResource(R.string.app_update_downloading),
                                style = MaterialTheme.typography.labelMedium,
                                color = cs.primary,
                            )
                        }
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = stringResource(R.string.app_update_download_failed, errorMessage.orEmpty()),
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.error,
                    )
                }

                if (!downloading) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (showSkipButton) {
                            TextButton(
                                onClick = hapticClick {
                                    AppUpdateManager.ignoredTag = release.tagName
                                    onSkipVersion()
                                    onDismiss()
                                },
                                shapes = ButtonDefaults.shapes(),
                            ) {
                                Text(stringResource(R.string.app_update_skip_version))
                            }
                        }
                        TextButton(
                            onClick = hapticClick { context.launchCustomTab(release.htmlUrl) },
                            shapes = ButtonDefaults.shapes(),
                        ) {
                            Text(stringResource(R.string.app_update_open_github))
                        }
                    }
                }
            }
        },
        confirmButton = {
            when {
                downloading -> {
                    DialogCancelButton(
                        label = stringResource(android.R.string.cancel),
                        onClick = {
                            downloadJob?.cancel()
                            downloading = false
                        },
                    )
                }

                downloadedApk != null -> {
                    DialogConfirmButton(
                        label = stringResource(R.string.app_update_install_now),
                        onClick = {
                            val apk = downloadedApk ?: return@DialogConfirmButton
                            val launched = AppUpdateManager.installApk(context, apk)
                            if (!launched) {
                                val hint = context.getString(R.string.app_update_install_permission_hint)
                                if (onShowMessage != null) {
                                    onShowMessage(hint)
                                } else {
                                    Toast.makeText(context, hint, Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                    )
                }

                else -> {
                    DialogConfirmButton(
                        label = stringResource(R.string.app_update_download_now),
                        onClick = startDownload,
                    )
                }
            }
        },
        dismissButton = if (!downloading) {
            {
                DialogCancelButton(
                    label = stringResource(R.string.app_update_later),
                    onClick = onDismiss,
                )
            }
        } else {
            null
        },
    )
}
