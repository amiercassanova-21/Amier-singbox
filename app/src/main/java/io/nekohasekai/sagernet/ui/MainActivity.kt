package io.nekohasekai.sagernet.ui

import android.os.SystemClock
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Link
import io.nekohasekai.sagernet.amier.ui.conn.ConnectionsScreen
import io.nekohasekai.sagernet.amier.ui.kokpit.KokpitScreen
import io.nekohasekai.sagernet.amier.ui.rules.RulesScreen
import io.nekohasekai.sagernet.amier.ui.home.IpDetectGate
import io.nekohasekai.sagernet.amier.ui.settings.DnsPickerDialog
import io.nekohasekai.sagernet.amier.ui.proxy.ProxyPicker
import io.nekohasekai.sagernet.amier.settings.PrivateDns
import io.nekohasekai.sagernet.amier.settings.WifiPause
import io.nekohasekai.sagernet.amier.settings.dnsHomeLabel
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
import android.view.View
import android.view.animation.PathInterpolator
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.referentialEqualityPolicy
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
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
import io.nekohasekai.sagernet.aidl.TrafficData
import io.nekohasekai.sagernet.aidl.TrafficDataBatch
import io.nekohasekai.sagernet.amier.format.formatAmount
import io.nekohasekai.sagernet.bg.BaseService
import io.nekohasekai.sagernet.bg.SagerConnection
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.GroupManager
import io.nekohasekai.sagernet.database.ProfileManager
import io.nekohasekai.sagernet.database.ProxyEntity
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
import io.nekohasekai.sagernet.amier.ui.shell.AmierBottomBar
import io.nekohasekai.sagernet.amier.ui.home.HomeScreen
import io.nekohasekai.sagernet.amier.ui.quota.AmierQuotaScreen
import io.nekohasekai.sagernet.amier.ui.tools.AmierHostToIpScreen
import io.nekohasekai.sagernet.amier.ui.tools.AmierHotspotScreen
import io.nekohasekai.sagernet.amier.ui.settings.AmierSettingsScreen
import io.nekohasekai.sagernet.amier.usage.currentQuotaPeriod
import io.nekohasekai.sagernet.amier.usage.effectivePeriod
import io.nekohasekai.sagernet.amier.usage.effectiveToday
import io.nekohasekai.sagernet.amier.usage.isCalendarMonth
import io.nekohasekai.sagernet.amier.usage.rememberUsageTick
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.WifiTethering
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import io.nekohasekai.sagernet.amier.ui.proxy.ProxyScreen
import io.nekohasekai.sagernet.amier.proxy.AmierAutoGroup
import io.nekohasekai.sagernet.amier.proxy.AutoPick
import io.nekohasekai.sagernet.amier.proxy.dockPing
import io.nekohasekai.sagernet.amier.proxy.SelectMode
import io.nekohasekai.sagernet.amier.ui.home.IpInfo
import io.nekohasekai.sagernet.amier.ui.home.IpInfoSheet
import io.nekohasekai.sagernet.amier.ui.shell.protocolBadge
import io.nekohasekai.sagernet.amier.ui.home.HomeUiState
import io.nekohasekai.sagernet.ui.apps.AppManagerActivity
import io.nekohasekai.sagernet.amier.ui.shell.AmierDock
import io.nekohasekai.sagernet.amier.ui.shell.pushBack
import io.nekohasekai.sagernet.amier.ui.tools.AmierToolsScreen
import io.nekohasekai.sagernet.amier.usage.QuotaGuard
import io.nekohasekai.sagernet.amier.usage.QuotaOver
import io.nekohasekai.sagernet.ui.WebDAVSettingsActivity
import io.nekohasekai.sagernet.ui.tools.CellularNetworkActivity
import io.nekohasekai.sagernet.ui.tools.NetworkInterfacesActivity
import io.nekohasekai.sagernet.ui.tools.RuleSetMatchActivity
import io.nekohasekai.sagernet.ui.tools.SpeedTestActivity
import io.nekohasekai.sagernet.ui.tools.StunActivity
import io.nekohasekai.sagernet.database.SagerDatabase
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Work
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.ui.components.AppMotion
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.AppUpdateDialog
import io.nekohasekai.sagernet.ui.components.dialogs.DialogCancelButton
import io.nekohasekai.sagernet.ui.components.dialogs.DialogConfirmButton
import io.nekohasekai.sagernet.ui.components.navigation.FloatingBulletinHost
import io.nekohasekai.sagernet.ui.components.navigation.LocalBlurBackdrop
import io.nekohasekai.sagernet.ui.components.navigation.LocalBottomInset
import io.nekohasekai.sagernet.ui.components.navigation.LocalTopInset
import io.nekohasekai.sagernet.ui.components.navigation.blurBackdropSource
import io.nekohasekai.sagernet.ui.components.navigation.bottomScrim
import io.nekohasekai.sagernet.ui.components.navigation.floatingTopBarSpace
import io.nekohasekai.sagernet.ui.components.navigation.rememberBlurBackdrop
import io.nekohasekai.sagernet.ui.components.navigation.stableNavBarBottomPadding
import io.nekohasekai.sagernet.ui.onboarding.Onboarding
import io.nekohasekai.sagernet.ui.onboarding.OnboardingScreen
import io.nekohasekai.sagernet.ui.screens.AboutScreen
import io.nekohasekai.sagernet.ui.screens.ConfigurationScreen
import io.nekohasekai.sagernet.ui.screens.GroupScreen
import io.nekohasekai.sagernet.ui.screens.LogcatScreen
import io.nekohasekai.sagernet.ui.screens.RouteScreen
import io.nekohasekai.sagernet.ui.screens.SettingsScreen
import io.nekohasekai.sagernet.ui.screens.ToolsScreen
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
    HOME(R.string.amier_tab_home, Icons.Rounded.Home, inBottomBar = true),
    PROXY(R.string.amier_tab_proxy, Icons.Rounded.Language, inBottomBar = true),
    AMIER_TOOLS(R.string.amier_tab_tools, Icons.Rounded.Work, inBottomBar = true),
    KOKPIT(R.string.amier_kokpit, Icons.Rounded.Speed),
    CONNECTIONS(R.string.amier_connections, Icons.Rounded.Link),
    RULES(R.string.amier_rules, Icons.Rounded.AccountTree),
    QUOTA(R.string.amier_quota_reset, Icons.Rounded.BarChart),
    AMIER_SETTINGS(R.string.amier_settings_title, Icons.Rounded.Settings),
    HOST_TO_IP(R.string.amier_host_to_ip, Icons.Rounded.Language),
    HOTSPOT(R.string.amier_hotspot_title, Icons.Rounded.WifiTethering),
    CONFIGURATION(R.string.menu_configuration, Icons.Rounded.Router),
    GROUP(R.string.menu_group, Icons.Rounded.FolderCopy),
    ROUTE(R.string.menu_route, Icons.Rounded.AccountTree),
    SETTINGS(R.string.settings, Icons.Rounded.Settings),
    TOOLS(R.string.menu_tools, Icons.Rounded.Build),
    LOGCAT(R.string.menu_log, Icons.Rounded.Terminal),
    ABOUT(R.string.menu_about, Icons.Rounded.Info),
}

class MainActivity :
    ThemedActivity(),
    SagerConnection.Callback,
    OnPreferenceDataStoreChangeListener {

    val connection = SagerConnection(SagerConnection.CONNECTION_ID_MAIN_ACTIVITY_FOREGROUND, true)

    private val currentDestination = MutableStateFlow(MainDestination.HOME)
    private val serviceStateFlow = MutableStateFlow(BaseService.State.Idle)
    private val txRateFlow = MutableStateFlow(0L)
    private val rxRateFlow = MutableStateFlow(0L)
    private val selectedProxyFlow = MutableStateFlow(DataStore.selectedProxy)
    private val rateHistoryFlow = MutableStateFlow<List<Pair<Long, Long>>>(emptyList())
    private val amierPrefTick = MutableStateFlow(0)
    private val toolsTabFlow = MutableStateFlow(0)

    // Riwayat layar: tombol kembali menuju layar pembukanya.
    private var backStack = emptyList<MainDestination>()

    private fun openScreen(target: MainDestination) {
        backStack = pushBack(backStack, currentDestination.value, target, target.inBottomBar)
        currentDestination.value = target
    }

    private fun goBack() {
        currentDestination.value = backStack.lastOrNull() ?: MainDestination.HOME
        backStack = backStack.dropLast(1)
    }

    private val detectedIpFlow = MutableStateFlow<IpInfo?>(null)
    private val proxyPickerRequest = MutableStateFlow<ProxyPicker?>(null)
    private val ipGate = IpDetectGate()
    private val ipDetectingFlow = MutableStateFlow(false)

    /** Deteksi IP keluar (thread utama). Hasil sesi lama dibuang; nilai lama tetap tampil sampai ada hasil baru. */
    private fun startIpDetect(delayMs: Long = 0L) {
        val token = ipGate.start() ?: return
        ipDetectingFlow.value = true
        runOnDefaultDispatcher {
            delay(delayMs)
            val ip = detectOutboundIp()
            onMainDispatcher {
                if (ipGate.finish(token)) {
                    ipDetectingFlow.value = false
                    if (ip != null) detectedIpFlow.value = ip
                }
            }
        }
    }
    private val profileRefreshSignal = MutableStateFlow(0)

    private val pendingSubscriptionImport = MutableStateFlow<ProxyGroup?>(null)
    private val pendingProfileImport = MutableStateFlow<AbstractBean?>(null)
    private val missingPluginDialog = MutableStateFlow<Pair<String, PluginEntry>?>(null)
    private val showPreviewDialog = MutableStateFlow(false)
    private val quotaOver = MutableStateFlow<QuotaOver?>(null)

    private val connect = registerForActivityResult(VpnRequestActivity.StartService()) {
        if (it) showComposeSnackbar(getString(R.string.vpn_permission_denied))
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        // Amier: tetap di layar yang sama saat aplikasi dibuat ulang (mis. ganti bahasa).
        outState.putString("amierDestination", currentDestination.value.name)
        outState.putStringArrayList("amierBackStack", ArrayList(backStack.map { it.name }))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        savedInstanceState?.getString("amierDestination")
            ?.let { name -> MainDestination.entries.firstOrNull { it.name == name } }
            ?.let { currentDestination.value = it }
        backStack = savedInstanceState?.getStringArrayList("amierBackStack").orEmpty()
            .mapNotNull { name -> MainDestination.entries.firstOrNull { it.name == name } }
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

        if (intent?.action == Intent.ACTION_VIEW || (savedInstanceState == null && intent?.action == QuotaGuard.ACTION_ASK)) {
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
        val refreshTick by profileRefreshSignal.collectAsState()

        val subImport by pendingSubscriptionImport.collectAsState()
        val profImport by pendingProfileImport.collectAsState()
        val pluginMissing by missingPluginDialog.collectAsState()
        val previewHint by showPreviewDialog.collectAsState()

        val isSettingsSubScreen = !destination.inBottomBar
        val showDock = destination == MainDestination.HOME || destination == MainDestination.PROXY

        BackHandler(enabled = destination != MainDestination.HOME) {
            goBack()
        }

        val isConnected = serviceState == BaseService.State.Connected
        val lifecycle = LocalLifecycleOwner.current.lifecycle
        val detectedIp by detectedIpFlow.collectAsState()
        val proxyPicker by proxyPickerRequest.collectAsState()
        val ipDetecting by ipDetectingFlow.collectAsState()
        var showHomeDns by remember { mutableStateOf(false) }
        var dnsRev by remember { mutableIntStateOf(0) }
        if (showHomeDns) {
            DnsPickerDialog(DataStore.remoteDns, onDismiss = { showHomeDns = false }) { value ->
                DataStore.remoteDns = value
                dnsRev++
                if (DataStore.serviceState.canStop) {
                    SagerNet.reloadService()
                    showComposeSnackbar(getString(R.string.amier_applied_reload))
                }
            }
        }
        var showIpInfo by remember { mutableStateOf(false) }
        val selectedId by selectedProxyFlow.collectAsState()
        // referentialEqualityPolicy: kesamaan profil tidak menghitung nama, jadi ganti nama harus tetap terlihat.
        var dockAccounts by remember { mutableStateOf<List<ProxyEntity>>(emptyList(), referentialEqualityPolicy()) }
        var autoMode by remember { mutableStateOf<SelectMode?>(null) }
        var activeHistory by remember { mutableStateOf<String?>(null) }
        var groupName by remember { mutableStateOf<String?>(null) }
        val rateHistory by rateHistoryFlow.collectAsState()
        val prefTick by amierPrefTick.collectAsState()
        // Periode kuota dihitung ulang tiap komposisi (pengaturan kuota memicu prefTick).
        val usageTick = rememberUsageTick()
        val quotaPeriod = remember(prefTick, LocalDate.now()) { currentQuotaPeriod() }
        val todayKey = quotaPeriod.todayKey
        val todayUsage by remember(todayKey, usageTick) { SagerDatabase.dailyUsageDao.observeDay(todayKey) }
            .collectAsState(initial = null)
        val periodUsage by remember(quotaPeriod.effectiveStartKey, usageTick) {
            SagerDatabase.dailyUsageDao.observeSince(quotaPeriod.effectiveStartKey)
        }.collectAsState(initial = 0L)
        var dockTesting by remember { mutableStateOf(false) }
        // Hasil tes manual dari dock, dan riwayat ping akun aktif saat itu.
        var dockTest by remember { mutableStateOf<Pair<Int, String?>?>(null) }
        // Jeda di WiFi sedang berlaku: internet langsung, tidak ada akun yang dipakai.
        var wifiPaused by remember { mutableStateOf(false) }
        var dnsBlocked by remember { mutableStateOf(false) }
        var privateDns by remember { mutableStateOf<String?>(null) }
        LaunchedEffect(isConnected, wifiPaused) {
            dnsBlocked = false
            if (!isConnected) return@LaunchedEffect
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    privateDns = withContext(Dispatchers.IO) { PrivateDns.host() }
                    dnsBlocked = wifiPaused && withContext(Dispatchers.IO) { runCatching { connection.service?.isChosenDnsBlocked }.getOrNull() } == true
                    delay(60_000)
                }
            }
        }
        val dockPingMs = dockPing(dockTest?.first, dockTest?.second, activeHistory).takeUnless { wifiPaused }
        var elapsedText by remember { mutableStateOf<String?>(null) }

        // Nama akun/profil di Beranda ikut berubah segera setelah diedit.
        var nameTick by remember { mutableIntStateOf(0) }
        DisposableEffect(Unit) {
            val profileListener = object : ProfileManager.Listener {
                override suspend fun onAdd(profile: ProxyEntity) = Unit
                override suspend fun onUpdated(data: List<TrafficData>) = Unit
                override suspend fun onUpdated(profile: ProxyEntity, noTraffic: Boolean) = onMainDispatcher { nameTick += 1 }
                override suspend fun onRemoved(groupId: Long, profileId: Long) = Unit
            }
            val groupListener = object : GroupManager.Listener {
                override suspend fun groupAdd(group: ProxyGroup) = Unit
                override suspend fun groupUpdated(group: ProxyGroup) = onMainDispatcher { nameTick += 1 }
                override suspend fun groupRemoved(groupId: Long) = Unit
                override suspend fun groupUpdated(groupId: Long) = onMainDispatcher { nameTick += 1 }
            }
            ProfileManager.addListener(profileListener)
            GroupManager.addListener(groupListener)
            onDispose {
                ProfileManager.removeListener(profileListener)
                GroupManager.removeListener(groupListener)
            }
        }
        LaunchedEffect(selectedId, refreshTick, prefTick, nameTick, isConnected, wifiPaused) {
            // Akun yang dipakai mode otomatis ditulis proses VPN, jadi dibaca berkala selama aplikasi terbuka.
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    val mode = withContext(Dispatchers.IO) {
                        SelectMode.entries.getOrNull(DataStore.amierSelectMode)
                            .takeIf { selectedId != 0L && selectedId == DataStore.amierAutoProxy }
                    }
                    withContext(Dispatchers.IO) {
                        runCatching {
                            val ids = when {
                                wifiPaused -> emptyList()
                                mode == null -> listOf(selectedId)
                                isConnected -> AutoPick.activeIds(DataStore.amierAutoActive).toList()
                                else -> emptyList()
                            }
                            val accounts = ids.mapNotNull { SagerDatabase.proxyDao.getById(it) }
                            val ping = accounts.singleOrNull()?.let { SagerDatabase.pingRowDao.history(it.id) }
                            val filter = DataStore.amierProfileFilter
                            Triple(accounts, ping, if (filter == -1L) null else SagerDatabase.groupDao.getById(filter)?.displayName())
                        }.getOrNull()
                    }?.let { (accounts, ping, group) ->
                        val before = dockAccounts.singleOrNull()?.id
                        val now = accounts.singleOrNull()?.id
                        if (isConnected && before != null && now != null && before != now) {
                            // Pindah akun tanpa memutus VPN: ping & IP akun lama tidak berlaku lagi.
                            dockTest = null
                            ipGate.reset()
                            detectedIpFlow.value = null
                            startIpDetect(delayMs = 1_000)
                        }
                        autoMode = mode
                        dockAccounts = accounts
                        activeHistory = ping.takeIf { mode != null && isConnected }
                        groupName = group
                    }
                    if (mode == null || !isConnected) break
                    delay(3_000)
                }
            }
        }
        val modeName = stringResource(
            when (autoMode) {
                SelectMode.BEST_PING -> R.string.amier_mode_best_ping
                SelectMode.STABLE_PING -> R.string.amier_mode_stable_ping
                SelectMode.LOAD_BALANCE -> R.string.amier_mode_load_balance
                else -> R.string.amier_state_connected
            },
        )
        val dockName = when {
            wifiPaused -> stringResource(R.string.amier_wifi_paused)
            autoMode == SelectMode.LOAD_BALANCE || (autoMode != null && dockAccounts.isEmpty()) -> modeName
            else -> dockAccounts.firstOrNull()?.displayName() ?: stringResource(R.string.amier_no_server)
        }
        val dockDetail = if (wifiPaused) {
            stringResource(R.string.amier_wifi_paused_detail)
        } else if (autoMode == SelectMode.LOAD_BALANCE && dockAccounts.isNotEmpty()) {
            stringResource(R.string.amier_dock_accounts, dockAccounts.size)
        } else {
            modeName
        }
        val dockProtocol = if (wifiPaused) stringResource(R.string.amier_ip_wifi) else if (autoMode == null && dockAccounts.isEmpty()) "—" else protocolBadge(dockAccounts.map { it.displayType() })
        if (showIpInfo && isConnected) {
            val onWifi = remember { WifiPause.wifiState(null) == true }
            IpInfoSheet(
                info = detectedIp,
                detecting = ipDetecting,
                viaWifi = onWifi,
                account = "$dockName · $dockProtocol".takeUnless { wifiPaused },
                pingMs = dockPingMs,
                onCopy = {
                    // Toast, bukan snackbar: snackbar tertutup lembar ini.
                    val copied = SagerNet.trySetPrimaryClip(it)
                    Toast.makeText(this@MainActivity, if (copied) R.string.copy_success else R.string.copy_failed, Toast.LENGTH_SHORT).show()
                },
                onRecheck = { startIpDetect() },
                onDismiss = { showIpInfo = false },
            )
        }
        LaunchedEffect(isConnected) {
            if (!isConnected) {
                showIpInfo = false
                ipGate.reset()
                ipDetectingFlow.value = false
                detectedIpFlow.value = null
                rateHistoryFlow.value = emptyList()
                dockTest = null
                elapsedText = null
                wifiPaused = false
            } else {
                // Beranda selalu menampilkan IP keluar + bendera (tidak bergantung setelan lama).
                if (detectedIpFlow.value == null) {
                    delay(400)
                    startIpDetect()
                }
                var seenSince = 0L
                lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                    wifiPaused = withContext(Dispatchers.IO) { runCatching { connection.service?.isWifiPaused }.getOrNull() } ?: false
                    // Dicatat proses VPN, jadi tidak mulai dari nol lagi saat aplikasi dibuka ulang.
                    val since = withContext(Dispatchers.IO) { runCatching { connection.service?.connectedSince }.getOrNull() } ?: 0L
                    if (seenSince != 0L && since != seenSince) {
                        // VPN dimulai ulang selagi aplikasi tidak tampil (mis. pindah WiFi): IP & ping lama tidak berlaku.
                        dockTest = null
                        ipGate.reset()
                        detectedIpFlow.value = null
                        startIpDetect()
                    }
                    seenSince = since
                    while (since > 0L) {
                        val sec = (SystemClock.elapsedRealtime() - since) / 1000
                        elapsedText = "%02d:%02d:%02d".format(sec / 3600, sec / 60 % 60, sec % 60)
                        delay(1000)
                    }
                }
            }
        }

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
        val backdrop = rememberBlurBackdrop()
        val navBarInset = stableNavBarBottomPadding()
        val topBarInset = floatingTopBarSpace()
        // Tinggi bilah bawah Amier ±64dp, dock ±67dp dengan sisi bawahnya (+ jarak 10dp).
        val mainBottomInset = navBarInset + 64.dp + if (showDock) 67.dp + 20.dp else 10.dp
        val bottomInset = if (!isSettingsSubScreen) mainBottomInset else navBarInset

        CompositionLocalProvider(
            LocalTopInset provides topBarInset,
            LocalBottomInset provides bottomInset,
            LocalBlurBackdrop provides backdrop,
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
                    val backToOpener: () -> Unit = { goBack() }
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
                            MainDestination.HOME -> HomeScreen(
                                state = HomeUiState(
                                    connected = isConnected,
                                    todayBytes = effectiveToday(todayKey, todayUsage?.let { it.rx + it.tx } ?: 0L, quotaPeriod.base),
                                    monthBytes = effectivePeriod(periodUsage, quotaPeriod.effectiveStartKey, quotaPeriod.base),
                                    dailyLimit = DataStore.amierQuotaDailyLimit,
                                    monthlyLimit = DataStore.amierQuotaMonthlyLimit,
                                    periodLabel = if (isCalendarMonth(DataStore.amierQuotaResetDay, quotaPeriod.periodStartKey, quotaPeriod.effectiveStartKey)) {
                                        null
                                    } else {
                                        stringResource(
                                            R.string.amier_quota_period_since,
                                            LocalDate.parse(quotaPeriod.effectiveStartKey).format(DateTimeFormatter.ofPattern("d MMM")),
                                        )
                                    },
                                    quotaFooter = if (DataStore.amierQuotaMonthlyLimit > 0L || DataStore.amierQuotaResetDay != 1) {
                                        stringResource(
                                            R.string.amier_quota_next_reset,
                                            quotaPeriod.nextReset.format(DateTimeFormatter.ofPattern("d MMM")),
                                        )
                                    } else {
                                        null
                                    },
                                    rxRate = rxRate,
                                    txRate = txRate,
                                    rateHistory = rateHistory,
                                    modeLabel = stringResource(
                                        when (SelectMode.entries.getOrNull(DataStore.amierSelectMode)) {
                                            SelectMode.BEST_PING -> R.string.amier_mode_best_ping
                                            SelectMode.STABLE_PING -> R.string.amier_mode_stable_ping
                                            SelectMode.LOAD_BALANCE -> R.string.amier_mode_load_balance
                                            else -> R.string.amier_mode_manual
                                        },
                                    ),
                                    exitIp = detectedIp?.label,
                                    ipDetecting = ipDetecting,
                                    dnsLabel = dnsRev.let { dnsHomeLabel(DataStore.remoteDns) },
                                    profileLabel = groupName ?: stringResource(R.string.amier_all_profiles),
                                    wifiPaused = wifiPaused,
                                    dnsBlocked = dnsBlocked,
                                    privateDns = privateDns,
                                ),
                                // Android tidak menyediakan pintasan langsung ke DNS Pribadi.
                                onPrivateDnsClick = { runCatching { startActivity(Intent(android.provider.Settings.ACTION_WIRELESS_SETTINGS)) } },
                                onModeClick = {
                                    proxyPickerRequest.value = ProxyPicker.MODE
                                    openScreen(MainDestination.PROXY)
                                },
                                onProfileClick = {
                                    proxyPickerRequest.value = ProxyPicker.PROFILE
                                    openScreen(MainDestination.PROXY)
                                },
                                onDnsClick = { showHomeDns = true },
                                onIpClick = {
                                    showIpInfo = true
                                    if (detectedIp == null) startIpDetect()
                                },
                                onCellular = { startActivity(Intent(this@MainActivity, CellularNetworkActivity::class.java)) },
                                onOpenKokpit = { openScreen(MainDestination.KOKPIT) },
                                onOpenQuota = {
                                    openScreen(MainDestination.QUOTA)
                                },
                            )

                            MainDestination.KOKPIT -> KokpitScreen(
                                connected = isConnected,
                                status = if (isConnected) listOfNotNull(if (wifiPaused) dockName else modeName.takeIf { autoMode != null }, elapsedText).joinToString(" · ") else null,
                                rates = rateHistory,
                                pingMs = dockPingMs,
                                pingHistory = activeHistory,
                                activeIds = if (isConnected) dockAccounts.map { it.id }.toSet() else emptySet(),
                                connectionCount = { runCatching { connection.service?.connectionCount() }.getOrNull() },
                                onBack = backToOpener,
                                onOpenConnections = { openScreen(MainDestination.CONNECTIONS) },
                            )

                            MainDestination.CONNECTIONS -> ConnectionsScreen(
                                connected = isConnected,
                                rxRate = rxRate,
                                txRate = txRate,
                                load = { closed -> connection.service?.connections(closed) },
                                close = { ids -> runCatching { connection.service?.closeConnections(ids.joinToString(",")) } },
                                onShowMessage = { showComposeSnackbar(it) },
                                onBack = backToOpener,
                            )

                            MainDestination.RULES -> RulesScreen(
                                onShowMessage = { showComposeSnackbar(it) },
                                onOpenApps = { startActivity(Intent(this@MainActivity, AppManagerActivity::class.java)) },
                                onOpenCustom = { openScreen(MainDestination.ROUTE) },
                                onBack = backToOpener,
                            )

                            MainDestination.PROXY -> ProxyScreen(
                                refreshSignal = refreshTick,
                                onShowMessage = { showComposeSnackbar(it) },
                                onOpenGroups = { openScreen(MainDestination.GROUP) },
                                openPicker = proxyPicker,
                                onPickerHandled = { proxyPickerRequest.value = null },
                                onTested = { pings ->
                                    val list = pings.toList()
                                    runCatching { connection.service?.recordPings(list.map { it.first }.toLongArray(), list.map { it.second }.toIntArray()) }
                                },
                                wifiPaused = wifiPaused,
                                onResetTraffic = { ids -> runCatching { connection.service?.resetTraffic(ids) } },
                            )

                            MainDestination.AMIER_TOOLS -> AmierToolsScreen(onEntry = { entry ->
                                fun startTool(cls: Class<*>) = startActivity(Intent(this@MainActivity, cls))
                                fun go(dest: MainDestination) {
                                    openScreen(dest)
                                }
                                when (entry.id) {
                                    "speed_test" -> startTool(SpeedTestActivity::class.java)
                                    "amier_apps_vpn" -> startTool(AppManagerActivity::class.java)
                                    "stun_test" -> startTool(StunActivity::class.java)
                                    "ruleset_match_title" -> startTool(RuleSetMatchActivity::class.java)
                                    "cellular_network_title" -> startTool(CellularNetworkActivity::class.java)
                                    "network_interfaces_title" -> startTool(NetworkInterfacesActivity::class.java)
                                    "webdav_settings" -> startTool(WebDAVSettingsActivity::class.java)
                                    "backup_groups_and_configurations", "backup_rules", "backup_settings",
                                    "backup_import", "backup_to_webdav", "restore_from_webdav",
                                    -> {
                                        toolsTabFlow.value = 1
                                        go(MainDestination.TOOLS)
                                    }
                                    "settings" -> go(MainDestination.SETTINGS)
                                    "amier_settings_title" -> go(MainDestination.AMIER_SETTINGS)
                                    "menu_route" -> go(MainDestination.ROUTE)
                                    "menu_group" -> go(MainDestination.GROUP)
                                    "menu_configuration" -> go(MainDestination.CONFIGURATION)
                                    "menu_log" -> go(MainDestination.LOGCAT)
                                    "menu_about" -> go(MainDestination.ABOUT)
                                    "amier_connections" -> go(MainDestination.CONNECTIONS)
                                    "amier_rules" -> go(MainDestination.RULES)
                                    "amier_quota_reset" -> go(MainDestination.QUOTA)
                                    "amier_host_to_ip" -> go(MainDestination.HOST_TO_IP)
                                    "amier_hotspot" -> go(MainDestination.HOTSPOT)
                                    else -> {
                                        if (entry.comingSoon) showComposeSnackbar(getString(R.string.amier_coming_soon))
                                    }
                                }
                                Unit
                            })

                            MainDestination.CONFIGURATION -> ConfigurationScreen(
                                refreshSignal = refreshTick,
                                onShowMessage = { showComposeSnackbar(it) },
                                onSearchActiveChanged = {},
                                onResetTraffic = { ids -> runCatching { connection.service?.resetTraffic(ids) } },
                            )

                            MainDestination.GROUP -> GroupScreen(
                                onBack = backToOpener,
                                onShowMessage = { showComposeSnackbar(it) },
                            )

                            MainDestination.ROUTE -> RouteScreen(
                                onBack = backToOpener,
                                onShowMessage = { showComposeSnackbar(it) },
                            )

                            MainDestination.SETTINGS -> SettingsScreen(
                                onBack = backToOpener,
                                onOpenTools = {
                                    toolsTabFlow.value = 0
                                    openScreen(MainDestination.TOOLS)
                                },
                                onOpenLogcat = { openScreen(MainDestination.LOGCAT) },
                                onOpenAbout = { openScreen(MainDestination.ABOUT) },
                                onHideFromRecentAppsChanged = { applyHideFromRecentApps(it) },
                                onShowMessage = { msg, actionLabel, onAction ->
                                    showComposeSnackbar(msg, actionLabel = actionLabel, onAction = onAction)
                                },
                            )

                            MainDestination.TOOLS -> CompositionLocalProvider(LocalBottomInset provides navBarInset) {
                                ToolsScreen(
                                    onBack = backToOpener,
                                    initialTab = toolsTabFlow.value,
                                    onShowMessage = { showComposeSnackbar(it) },
                                )
                            }

                            MainDestination.LOGCAT -> CompositionLocalProvider(LocalBottomInset provides navBarInset) {
                                LogcatScreen(
                                    onBack = backToOpener,
                                    onShowMessage = { showComposeSnackbar(it) },
                                )
                            }

                            MainDestination.QUOTA -> AmierQuotaScreen(onShowMessage = { showComposeSnackbar(it) }, onBack = backToOpener)

                            MainDestination.HOST_TO_IP -> AmierHostToIpScreen(onShowMessage = { showComposeSnackbar(it) }, onBack = backToOpener)

                            MainDestination.HOTSPOT -> AmierHotspotScreen(onShowMessage = { showComposeSnackbar(it) }, onBack = backToOpener)

                            MainDestination.AMIER_SETTINGS -> AmierSettingsScreen(
                                onShowMessage = { showComposeSnackbar(it) },
                                onOpenApps = { startActivity(Intent(this@MainActivity, AppManagerActivity::class.java)) },
                                onOpenQuota = {
                                    openScreen(MainDestination.QUOTA)
                                },
                                onOpenAbout = {
                                    openScreen(MainDestination.ABOUT)
                                },
                                onOpenAdvanced = {
                                    openScreen(MainDestination.SETTINGS)
                                },
                                onBack = { goBack() },
                                onOpenRules = { openScreen(MainDestination.RULES) },
                                onOpenBackup = {
                                    toolsTabFlow.value = 1
                                    openScreen(MainDestination.TOOLS)
                                },
                            )

                            MainDestination.ABOUT -> CompositionLocalProvider(LocalBottomInset provides navBarInset) {
                                AboutScreen(
                                    onBack = backToOpener,
                                    onShowMessage = { showComposeSnackbar(it) },
                                )
                            }
                        }
                    }
                }

                val bg = MaterialTheme.colorScheme.background
                val fadeBrush = remember(bg) { bottomScrim(bg) }
                AnimatedVisibility(
                    visible = !isSettingsSubScreen,
                    enter = AppMotion.fadeEnter(),
                    exit = AppMotion.fadeExit(),
                    modifier = Modifier.align(Alignment.BottomCenter),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(mainBottomInset + 24.dp)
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
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // Tes koneksi dari dock (ping + IP keluar).
                        val runDockTest: () -> Unit = {
                                    dockTesting = true
                                    val ipToken = ipGate.start()
                                    if (ipToken != null) ipDetectingFlow.value = true
                                    runOnDefaultDispatcher {
                                        val result = runCatching { urlTest() }
                                        val ip = if (result.isSuccess && ipToken != null) detectOutboundIp() else null
                                        onMainDispatcher {
                                            dockTesting = false
                                            if (ipToken != null && ipGate.finish(ipToken)) {
                                                ipDetectingFlow.value = false
                                                if (ip != null) detectedIpFlow.value = ip
                                            }
                                            result.fold(
                                                onSuccess = { dockTest = it to activeHistory },
                                                onFailure = {
                                                    dockTest = null
                                                    showComposeSnackbar(getString(R.string.connection_test_error, it.readableMessage))
                                                },
                                            )
                                        }
                                    }
                                }
                        if (showDock) {
                            AmierDock(
                                serverName = dockName,
                                protocol = dockProtocol,
                                state = serviceState,
                                pingMs = dockPingMs,
                                elapsed = elapsedText,
                                detail = dockDetail,
                                testing = dockTesting,
                                onToggle = {
                                    if (DataStore.serviceState.canStop) {
                                        SagerNet.stopService()
                                    } else {
                                        connectOrAsk()
                                    }
                                },
                                // Beranda: ketuk nama server = buka Proxy untuk ganti server; tekan lama = tes koneksi.
                                // Proxy: ketuk = tes koneksi (seperti sebelumnya, hanya saat tersambung).
                                infoClickEnabled = destination == MainDestination.HOME ||
                                    (serviceState == BaseService.State.Connected && !dockTesting && !wifiPaused),
                                onInfoClick = {
                                    if (destination == MainDestination.HOME) {
                                        openScreen(MainDestination.PROXY)
                                    } else {
                                        runDockTest()
                                    }
                                },
                                onInfoLongClick = { runDockTest() }.takeIf {
                                    serviceState == BaseService.State.Connected && !dockTesting && !wifiPaused
                                },
                                infoClickLabel = stringResource(
                                    if (destination == MainDestination.HOME) R.string.amier_dock_open_proxy else R.string.connection_test,
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                        AmierBottomBar(
                            selected = destination,
                            onSelect = { openScreen(it) },
                        )
                    }
                }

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
                            openScreen(MainDestination.GROUP)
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

        val over by quotaOver.collectAsState()
        over?.let { q ->
            val (used, usedUnit) = formatAmount(q.used)
            val (limit, limitUnit) = formatAmount(q.limit)
            AppDialog(
                icon = Icons.Rounded.BarChart,
                title = stringResource(
                    R.string.amier_quota_over_title,
                    stringResource(if (q.monthly) R.string.amier_quota_kind_monthly else R.string.amier_quota_kind_daily),
                ),
                onDismiss = { quotaOver.value = null },
                text = { Text(stringResource(R.string.amier_quota_over_text, "$used $usedUnit", "$limit $limitUnit")) },
                confirmButton = {
                    DialogConfirmButton(
                        label = stringResource(R.string.amier_quota_over_connect),
                        onClick = {
                            quotaOver.value = null
                            QuotaGuard.allowOver()
                            connect.launch(null)
                        },
                    )
                },
                dismissButton = {
                    DialogCancelButton(
                        label = stringResource(android.R.string.cancel),
                        onClick = { quotaOver.value = null },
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

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Dari tile, widget, atau pintasan: batas kuota sudah habis, tanyakan dulu.
        if (intent.action == QuotaGuard.ACTION_ASK) {
            if (!DataStore.serviceState.canStop) quotaOver.value = QuotaGuard.overBeforeConnect()
            return
        }
        val uri = intent.data ?: return
        runOnDefaultDispatcher {
            if (uri.scheme == "sn" && uri.host == "subscription" || uri.scheme == "clash") {
                importSubscription(uri)
            } else {
                importProfile(uri)
            }
        }
    }

    /** Sambungkan; bila batas kuota sudah habis, tanyakan dulu. */
    private fun connectOrAsk() {
        val over = QuotaGuard.overBeforeConnect()
        if (over == null) connect.launch(null) else quotaOver.value = over
    }

    fun urlTest(): Int {
        if (!DataStore.serviceState.connected || connection.service == null) {
            error("not started")
        }
        return connection.service!!.urlTest()
    }

    private fun detectOutboundIp(): IpInfo? {
        if (!DataStore.serviceState.connected) return null
        return runCatching { connection.service?.detectIP() }.getOrNull()?.let(IpInfo::parse)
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
        val target = AmierAutoGroup.useImportGroup()
        ProfileManager.createProfile(target.id, profile)
        onMainDispatcher {
            openScreen(MainDestination.PROXY)
            profileRefreshSignal.value++
            showComposeSnackbar(getString(R.string.amier_added_to, 1, target.displayName()))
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
        rateHistoryFlow.value = (rateHistoryFlow.value + (stats.rxRateProxy to stats.txRateProxy)).takeLast(60)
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

            Key.PROFILE_ID -> selectedProxyFlow.value = DataStore.selectedProxy

            Key.AMIER_SELECT_MODE, Key.AMIER_PROFILE_FILTER,
            Key.AMIER_QUOTA_DAILY_LIMIT, Key.AMIER_QUOTA_MONTHLY_LIMIT, Key.AMIER_QUOTA_RESET_DAY,
            Key.AMIER_QUOTA_BASE_DAY, Key.AMIER_QUOTA_BASE_BYTES,
            -> amierPrefTick.value++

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
