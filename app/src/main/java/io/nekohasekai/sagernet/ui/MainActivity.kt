package io.nekohasekai.sagernet.ui

import android.Manifest.permission.POST_NOTIFICATIONS
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.RemoteException
import android.text.format.Formatter
import android.view.View
import android.view.animation.PathInterpolator
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import io.nekohasekai.sagernet.ui.theme.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.animation.doOnEnd
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.nekohasekai.sagernet.BuildConfig
import io.nekohasekai.sagernet.GroupType
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.aidl.ISagerNetService
import io.nekohasekai.sagernet.aidl.SpeedDisplayData
import io.nekohasekai.sagernet.aidl.TrafficDataBatch
import io.nekohasekai.sagernet.bg.BaseService
import io.nekohasekai.sagernet.bg.SagerConnection
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.GroupManager
import io.nekohasekai.sagernet.database.ProfileManager
import io.nekohasekai.sagernet.database.ProxyGroup
import io.nekohasekai.sagernet.database.SubscriptionBean
import io.nekohasekai.sagernet.database.preference.OnPreferenceDataStoreChangeListener
import io.nekohasekai.sagernet.database.preference.PreferenceDataStore
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.KryoConverters
import io.nekohasekai.sagernet.fmt.PluginEntry
import io.nekohasekai.sagernet.group.GroupInterfaceAdapter
import io.nekohasekai.sagernet.group.GroupUpdater
import io.nekohasekai.sagernet.ktx.Logs
import io.nekohasekai.sagernet.ktx.isPreview
import io.nekohasekai.sagernet.ktx.launchCustomTab
import io.nekohasekai.sagernet.ktx.onMainDispatcher
import io.nekohasekai.sagernet.ktx.parseProxies
import io.nekohasekai.sagernet.ktx.readableMessage
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.ui.background.AnimatedBackground
import io.nekohasekai.sagernet.ui.background.BackgroundType
import io.nekohasekai.sagernet.ui.background.LocalAnimatedBackgroundActive
import io.nekohasekai.sagernet.ui.background.presets.rememberActiveBackground
import io.nekohasekai.sagernet.ui.components.AppMotion
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.AppUpdateDialog
import io.nekohasekai.sagernet.ui.components.dialogs.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogConfirmButton
import io.nekohasekai.sagernet.ui.components.hapticClick
import io.nekohasekai.sagernet.ui.components.navigation.AnimatedNavIcon
import io.nekohasekai.sagernet.ui.components.navigation.FloatingBarHeight
import io.nekohasekai.sagernet.ui.components.navigation.FloatingBarHorizontalPadding
import io.nekohasekai.sagernet.ui.components.navigation.FloatingBarTopPadding
import io.nekohasekai.sagernet.ui.components.navigation.FloatingBulletinHost
import io.nekohasekai.sagernet.ui.components.navigation.FloatingGlassButton
import io.nekohasekai.sagernet.ui.components.navigation.FloatingTabBar
import io.nekohasekai.sagernet.ui.components.navigation.FloatingTabBarMargin
import io.nekohasekai.sagernet.ui.components.navigation.LocalBlurBackdrop
import io.nekohasekai.sagernet.ui.components.navigation.LocalBottomInset
import io.nekohasekai.sagernet.ui.components.navigation.LocalTopInset
import io.nekohasekai.sagernet.ui.components.navigation.RollingNumberText
import io.nekohasekai.sagernet.ui.components.navigation.barGlass
import io.nekohasekai.sagernet.ui.components.navigation.blurBackdropSource
import io.nekohasekai.sagernet.ui.components.navigation.blurEffect
import io.nekohasekai.sagernet.ui.components.navigation.bottomScrim
import io.nekohasekai.sagernet.ui.components.navigation.floatingTabBarSpace
import io.nekohasekai.sagernet.ui.components.navigation.floatingTopBarSpace
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import io.nekohasekai.sagernet.ui.components.navigation.stableNavBarBottomPadding
import io.nekohasekai.sagernet.ui.components.navigation.stableStatusBarTopPadding
import io.nekohasekai.sagernet.ui.onboarding.Onboarding
import io.nekohasekai.sagernet.ui.onboarding.OnboardingScreen
import io.nekohasekai.sagernet.ui.screens.AboutScreen
import io.nekohasekai.sagernet.ui.screens.ConfigurationScreen
import io.nekohasekai.sagernet.ui.screens.GroupScreen
import io.nekohasekai.sagernet.ui.screens.LogcatScreen
import io.nekohasekai.sagernet.ui.screens.RouteScreen
import io.nekohasekai.sagernet.ui.screens.SettingsScreen
import io.nekohasekai.sagernet.ui.screens.ToolsScreen
import io.nekohasekai.sagernet.ui.screens.WebviewScreen
import io.nekohasekai.sagernet.ui.settings.AppearanceSettingsSheet
import io.nekohasekai.sagernet.ui.theme.Appearance
import io.nekohasekai.sagernet.ui.theme.NavigationBarStyle
import io.nekohasekai.sagernet.utils.AppReleaseInfo
import io.nekohasekai.sagernet.utils.AppUpdateManager
import io.nekohasekai.sagernet.utils.UpdateCheckResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import moe.matsuri.nb4a.utils.Util

enum class MainDestination(
    val titleRes: Int,
    val icon: ImageVector,
    val inBottomBar: Boolean = false,
) {
    CONFIGURATION(R.string.menu_configuration, Icons.Rounded.Router, inBottomBar = true),
    GROUP(R.string.menu_group, Icons.Rounded.FolderCopy, inBottomBar = true),
    ROUTE(R.string.menu_route, Icons.Rounded.AccountTree, inBottomBar = true),
    SETTINGS(R.string.settings, Icons.Rounded.Settings, inBottomBar = true),
    TRAFFIC(R.string.menu_dashboard, Icons.Rounded.Dashboard),
    TOOLS(R.string.menu_tools, Icons.Rounded.Build),
    LOGCAT(R.string.menu_log, Icons.Rounded.Terminal),
    ABOUT(R.string.menu_about, Icons.Rounded.Info),
}

class MainActivity :
    ThemedActivity(),
    SagerConnection.Callback,
    OnPreferenceDataStoreChangeListener {

    val connection = SagerConnection(SagerConnection.CONNECTION_ID_MAIN_ACTIVITY_FOREGROUND, true)

    private val currentDestination = MutableStateFlow(MainDestination.CONFIGURATION)
    private val serviceStateFlow = MutableStateFlow(BaseService.State.Idle)
    private val txRateFlow = MutableStateFlow(0L)
    private val rxRateFlow = MutableStateFlow(0L)
    private val connectionTestStatusFlow = MutableStateFlow<String?>(null)
    private val detectedIpFlow = MutableStateFlow<String?>(null)
    private val enableClashApiFlow = MutableStateFlow(DataStore.enableClashAPI)
    private val profileRefreshSignal = MutableStateFlow(0)

    private val pendingSubscriptionImport = MutableStateFlow<ProxyGroup?>(null)
    private val pendingProfileImport = MutableStateFlow<AbstractBean?>(null)
    private val missingPluginDialog = MutableStateFlow<Pair<String, PluginEntry>?>(null)
    private val showPreviewDialog = MutableStateFlow(false)

    private val connect = registerForActivityResult(VpnRequestActivity.StartService()) {
        if (it) showComposeSnackbar(getString(R.string.vpn_permission_denied))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        splashScreen.setOnExitAnimationListener { splashViewProvider ->
            val splashView = splashViewProvider.view
            val iconView = runCatching { splashViewProvider.iconView }.getOrNull()
            val fadeOut = ObjectAnimator.ofFloat(splashView, View.ALPHA, 1f, 0f)
            val scaleX = iconView?.let { ObjectAnimator.ofFloat(it, View.SCALE_X, 1f, 1.12f) }
            val scaleY = iconView?.let { ObjectAnimator.ofFloat(it, View.SCALE_Y, 1f, 1.12f) }
            AnimatorSet().apply {
                duration = 280L
                interpolator = PathInterpolator(0.23f, 1f, 0.32f, 1f)
                if (scaleX != null && scaleY != null) {
                    playTogether(fadeOut, scaleX, scaleY)
                } else {
                    play(fadeOut)
                }
                doOnEnd { splashViewProvider.remove() }
                start()
            }
        }
        super.onCreate(savedInstanceState)
        Onboarding.init(this)
        MessageStore.setCurrentActivity(this)

        connection.connect(this, this)
        DataStore.configurationStore.registerChangeListener(this)
        GroupManager.userInterface = GroupInterfaceAdapter(this)

        if (intent?.action == Intent.ACTION_VIEW) {
            onNewIntent(intent)
        }

        if (Onboarding.done.value && Build.VERSION.SDK_INT >= 33) {
            val checkPermission = ContextCompat.checkSelfPermission(this, POST_NOTIFICATIONS)
            if (checkPermission != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(POST_NOTIFICATIONS), 0)
            }
        }

        if (isPreview) {
            showPreviewDialog.value = true
        }

        setComposeContent(renderBackground = false) {
            val onboardingDone by Onboarding.done.collectAsStateWithLifecycle()
            AnimatedContent(
                targetState = onboardingDone,
                transitionSpec = { AppMotion.fadeThrough() },
                label = "onboardingTransition",
            ) { done ->
                if (done) {
                    MainExpressiveShell()
                } else {
                    OnboardingScreen(onFinish = { Onboarding.complete() })
                }
            }
        }
    }

    @Composable
    private fun MainExpressiveShell() {
        val destination by currentDestination.collectAsState()
        val serviceState by serviceStateFlow.collectAsState()
        val txRate by txRateFlow.collectAsState()
        val rxRate by rxRateFlow.collectAsState()
        val clashApiEnabled by enableClashApiFlow.collectAsState()
        val refreshTick by profileRefreshSignal.collectAsState()

        val subImport by pendingSubscriptionImport.collectAsState()
        val profImport by pendingProfileImport.collectAsState()
        val pluginMissing by missingPluginDialog.collectAsState()
        val previewHint by showPreviewDialog.collectAsState()

        val isSettingsSubScreen = destination == MainDestination.TOOLS ||
            destination == MainDestination.ABOUT ||
            destination == MainDestination.LOGCAT ||
            destination == MainDestination.TRAFFIC

        BackHandler(enabled = destination != MainDestination.CONFIGURATION) {
            currentDestination.value = if (isSettingsSubScreen) {
                MainDestination.SETTINGS
            } else {
                MainDestination.CONFIGURATION
            }
        }

        val appearance by Appearance.settings.collectAsStateWithLifecycle()
        val backgroundActive = appearance.backgroundType != BackgroundType.NONE
        var showAppearanceSheet by rememberSaveable { mutableStateOf(false) }
        var pendingAppUpdate by remember { mutableStateOf<AppReleaseInfo?>(null) }

        LaunchedEffect(Unit) {
            if (AppUpdateManager.autoCheckEnabled) {
                delay(1500L)
                val result = AppUpdateManager.checkForUpdate(respectIgnored = true)
                if (result is UpdateCheckResult.Available) {
                    pendingAppUpdate = result.release
                }
            }
        }
        var configSearchActive by remember { mutableStateOf(false) }
        val bottomTabs = remember { MainDestination.entries.filter { it.inBottomBar } }
        val backdrop = rememberBlurBackdrop()
        val isMaterialNav = appearance.navigationBarStyle == NavigationBarStyle.MATERIAL
        val statusBarInset = stableStatusBarTopPadding()
        val navBarInset = stableNavBarBottomPadding()
        val topBarInset = floatingTopBarSpace()
        val mainBottomInset = if (isMaterialNav) {
            navBarInset + 80.dp + 10.dp + 76.dp
        } else {
            floatingTabBarSpace() + 10.dp + 76.dp
        }
        val bottomInset = if (!isSettingsSubScreen) mainBottomInset else navBarInset

        CompositionLocalProvider(
            LocalTopInset provides topBarInset,
            LocalBottomInset provides mainBottomInset,
            LocalBlurBackdrop provides backdrop,
            LocalAnimatedBackgroundActive provides backgroundActive,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .blurBackdropSource(backdrop),
                ) {
                    AnimatedVisibility(
                        visible = backgroundActive,
                        enter = AppMotion.fadeEnter(),
                        exit = AppMotion.fadeExit(),
                    ) {
                        AnimatedBackground(
                            type = rememberActiveBackground(),
                            enableParallax = appearance.backgroundParallax,
                        )
                    }
                    val backToSettings: () -> Unit = { currentDestination.value = MainDestination.SETTINGS }
                    val density = LocalDensity.current
                    val slidePx = remember(density) {
                        with(density) { AppMotion.SHARED_AXIS_SLIDE_DP.dp.roundToPx() }
                    }
                    AnimatedContent(
                        targetState = destination,
                        transitionSpec = {
                            if (targetState.inBottomBar != initialState.inBottomBar) {
                                AppMotion.sharedAxisX(
                                    forward = !targetState.inBottomBar,
                                    slidePx = slidePx,
                                )
                            } else {
                                AppMotion.fadeThrough()
                            }
                        },
                        label = "mainDestinationTransition",
                        modifier = Modifier.fillMaxSize(),
                    ) { target ->
                        when (target) {
                            MainDestination.CONFIGURATION -> ConfigurationScreen(
                                refreshSignal = refreshTick,
                                onShowMessage = { showComposeSnackbar(it) },
                                onSearchActiveChanged = { configSearchActive = it },
                            )

                            MainDestination.GROUP -> GroupScreen(
                                onShowMessage = { showComposeSnackbar(it) },
                            )

                            MainDestination.ROUTE -> RouteScreen(
                                onShowMessage = { showComposeSnackbar(it) },
                            )

                            MainDestination.SETTINGS -> SettingsScreen(
                                clashApiEnabled = clashApiEnabled,
                                onOpenTools = { currentDestination.value = MainDestination.TOOLS },
                                onOpenLogcat = { currentDestination.value = MainDestination.LOGCAT },
                                onOpenDashboard = { currentDestination.value = MainDestination.TRAFFIC },
                                onOpenAbout = { currentDestination.value = MainDestination.ABOUT },
                                onClashApiChanged = { enableClashApiFlow.value = it },
                                onHideFromRecentAppsChanged = { applyHideFromRecentApps(it) },
                                onShowMessage = { msg, actionLabel, onAction ->
                                    showComposeSnackbar(msg, actionLabel = actionLabel, onAction = onAction)
                                },
                            )

                            MainDestination.TRAFFIC -> CompositionLocalProvider(LocalBottomInset provides navBarInset) {
                                WebviewScreen(onBack = backToSettings)
                            }

                            MainDestination.TOOLS -> CompositionLocalProvider(LocalBottomInset provides navBarInset) {
                                ToolsScreen(
                                    onBack = backToSettings,
                                    onShowMessage = { showComposeSnackbar(it) },
                                )
                            }

                            MainDestination.LOGCAT -> CompositionLocalProvider(LocalBottomInset provides navBarInset) {
                                LogcatScreen(
                                    onBack = backToSettings,
                                    onShowMessage = { showComposeSnackbar(it) },
                                )
                            }

                            MainDestination.ABOUT -> CompositionLocalProvider(LocalBottomInset provides navBarInset) {
                                AboutScreen(
                                    onBack = backToSettings,
                                    onShowMessage = { showComposeSnackbar(it) },
                                )
                            }
                        }
                    }
                }

                val bg = MaterialTheme.colorScheme.background
                val fadeBrush = remember(bg) { bottomScrim(bg) }
                val scrimHeight = if (isMaterialNav) {
                    navBarInset + 80.dp + 104.dp
                } else {
                    floatingTabBarSpace() + 104.dp
                }
                AnimatedVisibility(
                    visible = !isSettingsSubScreen,
                    enter = AppMotion.fadeEnter(),
                    exit = AppMotion.fadeExit(),
                    modifier = Modifier.align(Alignment.BottomCenter),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(scrimHeight)
                            .background(fadeBrush),
                    )
                }

                AnimatedVisibility(
                    visible = !isSettingsSubScreen,
                    enter = AppMotion.slideInBottom(),
                    exit = AppMotion.slideOutBottom(),
                    modifier = Modifier.align(Alignment.BottomCenter),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isMaterialNav) {
                                    Modifier
                                } else {
                                    Modifier
                                        .padding(bottom = navBarInset + FloatingTabBarMargin)
                                },
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ExpressiveConnectionDock(
                            state = serviceState,
                            txRate = txRate,
                            rxRate = rxRate,
                            onToggleConnection = {
                                if (DataStore.serviceState.canStop) {
                                    SagerNet.stopService()
                                } else {
                                    connect.launch(null)
                                }
                            },
                            onUrlTest = { urlTest() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                        )
                        if (isMaterialNav) {
                            NavigationBar(
                                modifier = Modifier.blurEffect(
                                    backdrop = backdrop,
                                    blendColor = MaterialTheme.colorScheme.surfaceContainer,
                                ),
                                containerColor = if (backdrop != null) {
                                    Color.Transparent
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainer
                                },
                            ) {
                                bottomTabs.forEach { dest ->
                                    NavigationBarItem(
                                        selected = destination == dest,
                                        onClick = hapticClick { currentDestination.value = dest },
                                        icon = {
                                            AnimatedNavIcon(
                                                selected = destination == dest,
                                                icon = dest.icon,
                                                contentDescription = stringResource(dest.titleRes),
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(dest.titleRes),
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                    )
                                }
                            }
                        } else {
                            FloatingTabBar(
                                items = bottomTabs,
                                selectedIndex = { bottomTabs.indexOf(destination).coerceAtLeast(0) },
                                onSelected = { idx -> currentDestination.value = bottomTabs[idx] },
                                iconContent = { dest, _ ->
                                    AnimatedNavIcon(
                                        selected = destination == dest,
                                        icon = dest.icon,
                                        contentDescription = null,
                                        iconModifier = Modifier.size(22.dp),
                                    )
                                },
                                labelContent = { dest, _ ->
                                    Text(
                                        text = stringResource(dest.titleRes),
                                        fontSize = 11.sp,
                                        lineHeight = 14.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = !isSettingsSubScreen && !(destination == MainDestination.CONFIGURATION && configSearchActive),
                    enter = AppMotion.fadeEnter(),
                    exit = AppMotion.fadeExit(),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = FloatingBarHorizontalPadding, top = statusBarInset + FloatingBarTopPadding),
                ) {
                    FloatingGlassButton(
                        contentDescription = stringResource(R.string.ui_customization),
                        onClick = { showAppearanceSheet = true },
                        backdrop = backdrop,
                        size = FloatingBarHeight,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                AppearanceSettingsSheet(
                    visible = showAppearanceSheet,
                    onDismiss = { showAppearanceSheet = false },
                )

                FloatingBulletinHost(
                    hostState = composeSnackbarHostState,
                    backdrop = backdrop,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = bottomInset + 12.dp),
                )
            }
        }

        pendingAppUpdate?.let { release ->
            AppUpdateDialog(
                release = release,
                showSkipButton = true,
                onDismiss = { pendingAppUpdate = null },
                onShowMessage = { showComposeSnackbar(it) },
            )
        }

        subImport?.let { group ->
            val displayName = group.name.takeIf { !it.isNullOrBlank() } ?: "Subscription"
            AppDialog(
                icon = Icons.Rounded.CloudDownload,
                title = stringResource(R.string.subscription_import),
                onDismiss = { pendingSubscriptionImport.value = null },
                text = { Text(stringResource(R.string.subscription_import_message, displayName)) },
                confirmButton = {
                    DialogConfirmButton(
                        label = stringResource(R.string.yes),
                        onClick = {
                            pendingSubscriptionImport.value = null
                            currentDestination.value = MainDestination.GROUP
                            runOnDefaultDispatcher { finishImportSubscription(group) }
                        },
                    )
                },
                dismissButton = {
                    DialogCancelButton(
                        label = stringResource(android.R.string.cancel),
                        onClick = { pendingSubscriptionImport.value = null },
                    )
                },
            )
        }

        profImport?.let { profile ->
            AppDialog(
                icon = Icons.Rounded.Download,
                title = stringResource(R.string.profile_import),
                onDismiss = { pendingProfileImport.value = null },
                text = { Text(stringResource(R.string.profile_import_message, profile.displayName())) },
                confirmButton = {
                    DialogConfirmButton(
                        label = stringResource(R.string.yes),
                        onClick = {
                            pendingProfileImport.value = null
                            runOnDefaultDispatcher { finishImportProfile(profile) }
                        },
                    )
                },
                dismissButton = {
                    DialogCancelButton(
                        label = stringResource(android.R.string.cancel),
                        onClick = { pendingProfileImport.value = null },
                    )
                },
            )
        }

        pluginMissing?.let { (profileName, pluginEntity) ->
            AppDialog(
                icon = Icons.Rounded.Extension,
                title = stringResource(R.string.missing_plugin),
                onDismiss = { missingPluginDialog.value = null },
                text = {
                    Text(stringResource(R.string.profile_requiring_plugin, profileName, pluginEntity.displayName))
                },
                confirmButton = {
                    DialogConfirmButton(
                        label = stringResource(R.string.action_download),
                        onClick = {
                            missingPluginDialog.value = null
                            launchCustomTab(pluginEntity.downloadSource.downloadLink)
                        },
                    )
                },
                dismissButton = {
                    DialogCancelButton(
                        label = stringResource(R.string.action_learn_more),
                        onClick = {
                            missingPluginDialog.value = null
                            launchCustomTab("https://matsuridayo.github.io/nb4a-plugin/")
                        },
                    )
                },
            )
        }

        if (previewHint) {
            AppDialog(
                icon = Icons.Rounded.Info,
                title = BuildConfig.PRE_VERSION_NAME,
                onDismiss = { showPreviewDialog.value = false },
                text = { Text(stringResource(R.string.preview_version_hint)) },
                confirmButton = {
                    DialogConfirmButton(
                        label = stringResource(android.R.string.ok),
                        onClick = { showPreviewDialog.value = false },
                    )
                },
            )
        }
    }

    @Composable
    private fun ExpressiveConnectionDock(
        state: BaseService.State,
        txRate: Long,
        rxRate: Long,
        onToggleConnection: () -> Unit,
        onUrlTest: () -> Int,
        modifier: Modifier = Modifier,
    ) {
        val isConnected = state == BaseService.State.Connected
        val isTransitioning = state == BaseService.State.Connecting || state == BaseService.State.Stopping
        var testing by remember { mutableStateOf(false) }
        val testStatusText by connectionTestStatusFlow.collectAsState()
        val detectedIp by detectedIpFlow.collectAsState()

        LaunchedEffect(isConnected) {
            if (!isConnected) {
                detectedIpFlow.value = null
                connectionTestStatusFlow.value = null
            } else if (DataStore.autoDetectIP && detectedIpFlow.value.isNullOrBlank()) {
                delay(400)
                runOnDefaultDispatcher {
                    val ip = detectOutboundIp()
                    onMainDispatcher {
                        if (ip != null) {
                            detectedIpFlow.value = ip
                        }
                    }
                }
            }
        }

        val motionScheme = MaterialTheme.motionScheme
        val dockContainerColor by animateColorAsState(
            targetValue = when {
                isConnected -> MaterialTheme.colorScheme.primaryContainer
                isTransitioning -> MaterialTheme.colorScheme.secondaryContainer
                else -> MaterialTheme.colorScheme.surfaceContainer
            },
            animationSpec = motionScheme.defaultEffectsSpec(),
            label = "dockColor",
        )
        val fabContainerColor by animateColorAsState(
            targetValue = if (isConnected) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.primary
            },
            animationSpec = motionScheme.defaultEffectsSpec(),
            label = "dockFabContainerColor",
        )
        val fabContentColor by animateColorAsState(
            targetValue = if (isConnected) {
                MaterialTheme.colorScheme.onErrorContainer
            } else {
                MaterialTheme.colorScheme.onPrimary
            },
            animationSpec = motionScheme.defaultEffectsSpec(),
            label = "dockFabContentColor",
        )
        val backdrop = LocalBlurBackdrop.current
        val dockInteractionSource = remember { MutableInteractionSource() }
        val dockPressed by dockInteractionSource.collectIsPressedAsState()
        val dockPressScale by animateFloatAsState(
            targetValue = if (dockPressed) 0.965f else 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
            label = "dockPressScale",
        )
        Surface(
            onClick = hapticClick {
                testing = true
                connectionTestStatusFlow.value = getString(R.string.connection_test_testing)
                runOnDefaultDispatcher {
                    val result = runCatching { onUrlTest() }
                    val ip = if (result.isSuccess && DataStore.autoDetectIP) detectOutboundIp() else detectedIpFlow.value
                    onMainDispatcher {
                        testing = false
                        if (ip != null) detectedIpFlow.value = ip
                        connectionTestStatusFlow.value = result.fold(
                            onSuccess = { ms -> getString(R.string.connection_test_available, ms) },
                            onFailure = { getString(R.string.connection_test_error, it.readableMessage) },
                        )
                    }
                }
            },
            enabled = isConnected && !testing,
            interactionSource = dockInteractionSource,
            modifier = modifier
                .graphicsLayer {
                    scaleX = dockPressScale
                    scaleY = dockPressScale
                }
                .barGlass(
                    backdrop = backdrop,
                    shape = CircleShape,
                    containerColor = dockContainerColor,
                    drawFlatBackground = false,
                ),
            shape = CircleShape,
            color = if (backdrop != null) Color.Transparent else dockContainerColor,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 22.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val statusLabel = when (state) {
                        BaseService.State.Connected -> testStatusText ?: stringResource(R.string.vpn_connected)
                        BaseService.State.Connecting -> stringResource(R.string.connecting)
                        BaseService.State.Stopping -> stringResource(R.string.stopping)
                        else -> stringResource(R.string.not_connected)
                    }
                    AnimatedContent(
                        targetState = statusLabel,
                        transitionSpec = { AppMotion.crossfade(motionScheme) },
                        label = "dockStatusLabel",
                    ) { label ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isConnected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    val txStr = Formatter.formatFileSize(this@MainActivity, txRate)
                    val rxStr = Formatter.formatFileSize(this@MainActivity, rxRate)
                    val trafficLine = if (!detectedIp.isNullOrBlank()) {
                        "$detectedIp  •  ↑ $txStr/s  ↓ $rxStr/s"
                    } else {
                        "↑ $txStr/s  •  ↓ $rxStr/s"
                    }
                    RollingNumberText(
                        text = trafficLine,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isConnected) {
                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                val fabInteractionSource = remember { MutableInteractionSource() }
                val fabPressed by fabInteractionSource.collectIsPressedAsState()
                val fabPressScale by animateFloatAsState(
                    targetValue = if (fabPressed) 0.92f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                    label = "dockFabPressScale",
                )
                FloatingActionButton(
                    onClick = hapticClick(block = onToggleConnection),
                    interactionSource = fabInteractionSource,
                    shape = CircleShape,
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp,
                        focusedElevation = 0.dp,
                        hoveredElevation = 0.dp,
                    ),
                    containerColor = fabContainerColor,
                    contentColor = fabContentColor,
                    modifier = Modifier
                        .size(56.dp)
                        .graphicsLayer {
                            scaleX = fabPressScale
                            scaleY = fabPressScale
                        },
                ) {
                    val fabIconState = when {
                        isTransitioning -> 0
                        isConnected -> 1
                        else -> 2
                    }
                    AnimatedContent(
                        targetState = fabIconState,
                        transitionSpec = { AppMotion.pop(motionScheme) },
                        label = "dockFabIcon",
                    ) { iconState ->
                        when (iconState) {
                            0 -> LoadingIndicator(
                                modifier = Modifier.size(28.dp),
                                color = fabContentColor,
                            )

                            1 -> Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = stringResource(R.string.stop),
                                modifier = Modifier.size(28.dp),
                            )

                            else -> Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(R.string.connect),
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        MessageStore.setCurrentActivity(this)
        if (DataStore.hideFromRecentApps) {
            applyHideFromRecentApps(DataStore.hideFromRecentApps)
        }
    }

    fun applyHideFromRecentApps(hide: Boolean) {
        try {
            val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val tasks = activityManager.appTasks
            if (tasks.isNotEmpty()) {
                tasks[0].setExcludeFromRecents(hide)
            }
        } catch (e: Exception) {
            Logs.w("Failed to set excludeFromRecents: ${e.message}")
        }
    }

    fun refreshNavMenu(clashApi: Boolean) {
        enableClashApiFlow.value = clashApi
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val uri = intent.data ?: return
        runOnDefaultDispatcher {
            if (uri.scheme == "sn" && uri.host == "subscription" || uri.scheme == "clash") {
                importSubscription(uri)
            } else {
                importProfile(uri)
            }
        }
    }

    fun urlTest(): Int {
        if (!DataStore.serviceState.connected || connection.service == null) {
            error("not started")
        }
        return connection.service!!.urlTest()
    }

    private fun countryCodeToFlag(code: String?): String {
        val cc = code?.trim()?.uppercase() ?: return ""
        if (cc.length != 2 || cc.any { it !in 'A'..'Z' }) return ""
        val first = Character.toChars(0x1F1E6 + (cc[0] - 'A'))
        val second = Character.toChars(0x1F1E6 + (cc[1] - 'A'))
        return String(first) + String(second)
    }

    private fun detectOutboundIp(): String? {
        if (!DataStore.serviceState.connected) return null
        val raw = runCatching { connection.service?.detectIP() }.getOrNull()?.trim().orEmpty()
        if (raw.isEmpty()) return null
        val parts = raw.split("|", limit = 2)
        return if (parts.size == 2) {
            val flag = countryCodeToFlag(parts[0])
            val ip = parts[1].trim()
            if (ip.isEmpty()) {
                null
            } else if (flag.isNotEmpty()) {
                "$flag $ip"
            } else {
                ip
            }
        } else {
            raw
        }
    }

    suspend fun importSubscription(uri: Uri) {
        val group: ProxyGroup
        val url = uri.getQueryParameter("url")
        if (!url.isNullOrBlank()) {
            group = ProxyGroup(type = GroupType.SUBSCRIPTION)
            val subscription = SubscriptionBean()
            group.subscription = subscription
            subscription.link = url
            group.name = uri.getQueryParameter("name")
        } else {
            val data = uri.encodedQuery.takeIf { !it.isNullOrBlank() } ?: return
            try {
                group = KryoConverters.deserialize(
                    ProxyGroup().apply { export = true },
                    Util.zlibDecompress(Util.b64Decode(data)),
                ).apply { export = false }
            } catch (e: Exception) {
                onMainDispatcher { showComposeSnackbar(e.readableMessage) }
                return
            }
        }

        val name = group.name.takeIf { !it.isNullOrBlank() }
            ?: group.subscription?.link
            ?: group.subscription?.token
        if (name.isNullOrBlank()) return

        group.name = group.name.takeIf { !it.isNullOrBlank() }
            ?: ("Subscription #" + System.currentTimeMillis())

        pendingSubscriptionImport.value = group
    }

    private suspend fun finishImportSubscription(subscription: ProxyGroup) {
        GroupManager.createGroup(subscription)
        GroupUpdater.startUpdate(subscription, true)
    }

    suspend fun importProfile(uri: Uri) {
        val profile = try {
            parseProxies(uri.toString()).getOrNull(0) ?: error(getString(R.string.no_proxies_found))
        } catch (e: Exception) {
            onMainDispatcher { showComposeSnackbar(e.readableMessage) }
            return
        }
        pendingProfileImport.value = profile
    }

    private suspend fun finishImportProfile(profile: AbstractBean) {
        val targetId = DataStore.selectedGroupForImport()
        ProfileManager.createProfile(targetId, profile)
        onMainDispatcher {
            currentDestination.value = MainDestination.CONFIGURATION
            profileRefreshSignal.value++
            showComposeSnackbar(resources.getQuantityString(R.plurals.added, 1, 1))
        }
    }

    override fun missingPlugin(profileName: String, pluginName: String) {
        val pluginEntity = PluginEntry.find(pluginName)
        if (pluginEntity == null) {
            showComposeSnackbar(getString(R.string.plugin_unknown, pluginName))
            return
        }
        missingPluginDialog.value = profileName to pluginEntity
    }

    private fun changeState(state: BaseService.State, msg: String? = null) {
        DataStore.serviceState = state
        serviceStateFlow.value = state
        profileRefreshSignal.value++
        if (state != BaseService.State.Connected) {
            txRateFlow.value = 0L
            rxRateFlow.value = 0L
        }
        if (msg != null) {
            showComposeSnackbar(getString(R.string.vpn_error, msg))
        }
    }

    override fun stateChanged(state: BaseService.State, profileName: String?, msg: String?) {
        changeState(state, msg)
    }

    override fun onServiceConnected(service: ISagerNetService) = changeState(
        try {
            BaseService.State.values()[service.state]
        } catch (_: RemoteException) {
            BaseService.State.Idle
        },
    )

    override fun onServiceDisconnected() = changeState(BaseService.State.Idle)

    override fun onBinderDied() {
        connection.disconnect(this)
        connection.connect(this, this)
    }

    override fun cbSpeedUpdate(stats: SpeedDisplayData) {
        txRateFlow.value = stats.txRateProxy
        rxRateFlow.value = stats.rxRateProxy
    }

    override suspend fun cbTrafficUpdate(data: TrafficDataBatch) {
        ProfileManager.postUpdate(data.items)
    }

    override fun cbSelectorUpdate(id: Long) {
        val old = DataStore.selectedProxy
        DataStore.selectedProxy = id
        DataStore.currentProfile = id
        profileRefreshSignal.value++
        runOnDefaultDispatcher {
            ProfileManager.postUpdate(old, true)
            ProfileManager.postUpdate(id, true)
        }
    }

    override fun onPreferenceDataStoreChanged(store: PreferenceDataStore, key: String) {
        when (key) {
            Key.SERVICE_MODE -> onBinderDied()

            Key.ENABLE_CLASH_API -> enableClashApiFlow.value = DataStore.enableClashAPI

            Key.PROXY_APPS, Key.BYPASS_MODE, Key.INDIVIDUAL -> {
                if (DataStore.serviceState.canStop) {
                    showComposeSnackbar(
                        message = getString(R.string.need_reload),
                        actionLabel = getString(R.string.apply),
                        onAction = { SagerNet.reloadService() },
                    )
                }
            }
        }
    }

    override fun onStart() {
        connection.updateConnectionId(SagerConnection.CONNECTION_ID_MAIN_ACTIVITY_FOREGROUND)
        super.onStart()
    }

    override fun onStop() {
        connection.updateConnectionId(SagerConnection.CONNECTION_ID_MAIN_ACTIVITY_BACKGROUND)
        super.onStop()
    }

    override fun onDestroy() {
        super.onDestroy()
        GroupManager.userInterface = null
        DataStore.configurationStore.unregisterChangeListener(this)
        connection.disconnect(this)
    }
}
