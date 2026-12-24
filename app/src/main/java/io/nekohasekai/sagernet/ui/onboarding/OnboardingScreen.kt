@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package io.nekohasekai.sagernet.ui.onboarding

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.ui.res.painterResource
import io.nekohasekai.sagernet.amier.ui.theme.LocalAmierPalette
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.ui.components.AppMotion
import io.nekohasekai.sagernet.ui.components.hapticClick
import kotlin.math.absoluteValue
import kotlinx.coroutines.launch

/** `icon` null = logo burung hantu Amier. */
private data class OnboardPage(
    val icon: ImageVector?,
    val title: String,
    val body: String,
)

private data class CtaState(
    val label: String,
    val icon: ImageVector,
)

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    permissionsOnly: Boolean = false,
) {
    val scope = rememberCoroutineScope()
    val setup = rememberSetupState()

    val introPages =
        if (permissionsOnly) {
            emptyList()
        } else {
            listOf(
                OnboardPage(
                    icon = null,
                    title = stringResource(R.string.onboarding_welcome_title),
                    body = stringResource(R.string.onboarding_welcome_body),
                ),
                OnboardPage(
                    icon = Icons.Filled.AddLink,
                    title = stringResource(R.string.onboarding_server_title),
                    body = stringResource(R.string.onboarding_server_body),
                ),
                OnboardPage(
                    icon = Icons.Filled.DataUsage,
                    title = stringResource(R.string.onboarding_quota_title),
                    body = stringResource(R.string.onboarding_quota_body),
                ),
                OnboardPage(
                    icon = Icons.Filled.Speed,
                    title = stringResource(R.string.onboarding_stable_title),
                    body = stringResource(R.string.onboarding_stable_body),
                ),
            )
        }

    val permissionPages =
        setup.items.map { item ->
            OnboardPage(
                icon = if (item.granted) Icons.Filled.Check else item.icon,
                title = item.title,
                body = item.body,
            )
        }

    val pages = introPages + permissionPages
    val introCount = introPages.size
    val pageCount = pages.size
    val pagerState =
        rememberPagerState(
            initialPage = if (permissionsOnly) setup.items.indexOfFirst { !it.granted }.coerceAtLeast(0) else 0,
            pageCount = { pageCount },
        )
    val isLast = pagerState.currentPage == pageCount - 1
    val current = setup.items.getOrNull(pagerState.currentPage - introCount)

    val cta =
        when {
            current != null && !current.granted -> CtaState(current.cta, current.icon)

            !isLast -> CtaState(stringResource(R.string.onboarding_next), Icons.AutoMirrored.Filled.ArrowForward)

            setup.allGranted ->
                CtaState(
                    stringResource(if (permissionsOnly) R.string.onboarding_ready else R.string.onboarding_start),
                    Icons.Filled.Check,
                )

            else -> CtaState(stringResource(R.string.onboarding_complete_permissions), Icons.AutoMirrored.Filled.ArrowBack)
        }

    BackHandler(enabled = permissionsOnly || pagerState.currentPage > 0) {
        if (permissionsOnly && setup.allGranted) {
            onFinish()
        } else if (pagerState.currentPage > 0) {
            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AnimatedVisibility(
                    visible = pagerState.currentPage < introCount || !setup.allGranted,
                    enter = AppMotion.fadeEnter(),
                    exit = AppMotion.fadeExit(),
                ) {
                    TextButton(
                        onClick = hapticClick {
                            if (pagerState.currentPage < introCount && introCount < pageCount) {
                                scope.launch { pagerState.animateScrollToPage(introCount) }
                            } else {
                                onFinish()
                            }
                        },
                        shapes = ButtonDefaults.shapes(),
                    ) {
                        Text(stringResource(R.string.onboarding_skip), fontWeight = FontWeight.Bold)
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) { index ->
                val distance =
                    ((pagerState.currentPage - index) + pagerState.currentPageOffsetFraction)
                        .absoluteValue
                        .coerceIn(0f, 1f)
                OnboardingPageContent(
                    page = pages[index],
                    distance = distance,
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                if (pageCount > 1) PageIndicator(count = pageCount, current = pagerState.currentPage)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AnimatedVisibility(
                        visible = pagerState.currentPage > 0,
                        enter = AppMotion.expandHorizontalEnter(),
                        exit = AppMotion.expandHorizontalExit(),
                    ) {
                        Row {
                            FilledTonalIconButton(
                                onClick = hapticClick {
                                    scope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                    }
                                },
                                modifier = Modifier.size(56.dp),
                                shapes = IconButtonDefaults.shapes(),
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.onboarding_back),
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                        }
                    }

                    Button(
                        onClick = hapticClick {
                            when {
                                current != null && !current.granted -> current.onGrant()

                                !isLast ->
                                    scope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }

                                setup.allGranted -> onFinish()

                                else ->
                                    scope.launch {
                                        pagerState.animateScrollToPage(
                                            introCount + setup.items.indexOfFirst { !it.granted }.coerceAtLeast(0),
                                        )
                                    }
                            }
                        },
                        modifier =
                            Modifier
                                .weight(1f)
                                .height(56.dp),
                        shapes = ButtonDefaults.shapes(),
                        contentPadding = ButtonDefaults.ContentPadding,
                    ) {
                        val motion = MaterialTheme.motionScheme
                        AnimatedContent(
                            targetState = cta,
                            transitionSpec = { AppMotion.crossfade(motion) },
                            label = "onboarding_cta",
                        ) { state ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    state.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(ButtonDefaults.IconSize),
                                )
                                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                                Text(
                                    state.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingHero(
    icon: ImageVector?,
    distance: Float,
) {
    val palette = LocalAmierPalette.current
    val motion = MaterialTheme.motionScheme
    Box(
        modifier =
            Modifier
                .graphicsLayer {
                    alpha = 1f - distance
                    val s = 1f - 0.2f * distance
                    scaleX = s
                    scaleY = s
                }
                .size(176.dp)
                .clip(RoundedCornerShape(44.dp))
                .background(palette.card)
                .border(1.dp, palette.border, RoundedCornerShape(44.dp)),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = icon,
            transitionSpec = { AppMotion.crossfade(motion) },
            label = "hero_icon",
        ) { current ->
            if (current == null) {
                Image(
                    painter = painterResource(R.drawable.amier_logo),
                    contentDescription = null,
                    modifier = Modifier.size(128.dp),
                )
            } else {
                Icon(
                    imageVector = current,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(80.dp),
                )
            }
        }
    }
}

@Composable
private fun OnboardingPageContent(
    page: OnboardPage,
    distance: Float,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        OnboardingHero(icon = page.icon, distance = distance)

        Spacer(Modifier.height(40.dp))

        Text(
            text = page.title,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.graphicsLayer { alpha = 1f - distance },
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = page.body,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.graphicsLayer { alpha = 1f - distance },
        )
    }
}

@Composable
private fun PageIndicator(
    count: Int,
    current: Int,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { i ->
            val selected = i == current
            val width: Dp by animateDpAsState(
                targetValue = if (selected) 36.dp else 12.dp,
                animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                label = "dot_w",
            )
            val color by animateColorAsState(
                targetValue =
                    if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    },
                animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                label = "dot_c",
            )
            Box(
                Modifier
                    .height(12.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

private data class SetupItem(
    val icon: ImageVector,
    val title: String,
    val cta: String,
    val body: String,
    val granted: Boolean,
    val onGrant: () -> Unit,
)

private class SetupState(
    val items: List<SetupItem>,
) {
    val allGranted: Boolean = items.all { it.granted }
}

private fun canPostNotifications(context: Context): Boolean {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val perm = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
        if (perm != PackageManager.PERMISSION_GRANTED) return false
    }
    return NotificationManagerCompat.from(context).areNotificationsEnabled()
}

private fun openNotificationSettings(context: Context) {
    val intent =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
        }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
}

private fun isBatteryOptimizationIgnored(context: Context): Boolean {
    val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return true
    return pm.isIgnoringBatteryOptimizations(context.packageName)
}

@SuppressLint("BatteryLife")
private fun requestIgnoreBatteryOptimization(context: Context) {
    val direct = Intent(
        Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
        Uri.parse("package:${context.packageName}"),
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    if (runCatching { context.startActivity(direct) }.isFailure) {
        val fallback = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(fallback) }
    }
}

@Composable
private fun rememberSetupState(): SetupState {
    val ctx = LocalContext.current

    var notifOk by remember { mutableStateOf(canPostNotifications(ctx)) }
    var batteryOk by remember { mutableStateOf(isBatteryOptimizationIgnored(ctx)) }

    fun refresh() {
        notifOk = canPostNotifications(ctx)
        batteryOk = isBatteryOptimizationIgnored(ctx)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) refresh() }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notifPermission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            refresh()
            if (!granted) openNotificationSettings(ctx)
        }

    return SetupState(
        listOf(
            SetupItem(
                icon = Icons.Filled.Notifications,
                title = stringResource(R.string.onboarding_perm_notif_title),
                cta = stringResource(R.string.onboarding_perm_notif_cta),
                body = stringResource(R.string.onboarding_perm_notif_body),
                granted = notifOk,
                onGrant = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        openNotificationSettings(ctx)
                    }
                },
            ),
            SetupItem(
                icon = Icons.Filled.BatteryChargingFull,
                title = stringResource(R.string.onboarding_perm_battery_title),
                cta = stringResource(R.string.onboarding_perm_battery_cta),
                body = stringResource(R.string.onboarding_perm_battery_body),
                granted = batteryOk,
                onGrant = { requestIgnoreBatteryOptimization(ctx) },
            ),
        ),
    )
}
