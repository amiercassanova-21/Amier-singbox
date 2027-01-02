package io.nekohasekai.sagernet.database

import android.os.Binder
import android.os.Build
import io.nekohasekai.sagernet.amier.proxy.AmierAutoGroup
import io.nekohasekai.sagernet.CONNECTION_TEST_URL
import io.nekohasekai.sagernet.GroupType
import io.nekohasekai.sagernet.IPv6Mode
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.TunImplementation
import io.nekohasekai.sagernet.bg.BaseService
import io.nekohasekai.sagernet.bg.VpnService
import io.nekohasekai.sagernet.database.preference.OnPreferenceDataStoreChangeListener
import io.nekohasekai.sagernet.database.preference.PreferenceDataStore
import io.nekohasekai.sagernet.database.preference.PublicDatabase
import io.nekohasekai.sagernet.database.preference.RoomPreferenceDataStore
import io.nekohasekai.sagernet.ktx.boolean
import io.nekohasekai.sagernet.ktx.int
import io.nekohasekai.sagernet.ktx.long
import io.nekohasekai.sagernet.ktx.parsePort
import io.nekohasekai.sagernet.ktx.string
import io.nekohasekai.sagernet.ktx.stringToInt
import io.nekohasekai.sagernet.ktx.stringToIntIfExists
import moe.matsuri.nb4a.TempDatabase

object DataStore : OnPreferenceDataStoreChangeListener {

    // share service state in main & bg process
    @Volatile
    var serviceState = BaseService.State.Idle

    @Volatile
    var mixedInboundAuthed: Boolean = false

    val configurationStore = RoomPreferenceDataStore(PublicDatabase.kvPairDao)
    val profileCacheStore = RoomPreferenceDataStore(TempDatabase.profileCacheDao)

    // last used, but may not be running
    var currentProfile by configurationStore.long(Key.PROFILE_CURRENT)

    var selectedProxy by configurationStore.long(Key.PROFILE_ID)
    var selectedGroup by configurationStore.long(Key.PROFILE_GROUP) { currentGroupId() } // "ungrouped" group id = 1

    // Amier: mode pemilihan (ordinal SelectMode, bawaan 2 = Ping Stabil), filter profil (-1 = semua),
    // id ProxySet internal "Amier Otomatis" (0 = belum dibuat).
    var amierSelectMode by configurationStore.int(Key.AMIER_SELECT_MODE) { 2 }
    var amierAccountLayout by configurationStore.int(Key.AMIER_ACCOUNT_LAYOUT) { 1 }
    var amierProfileFilter by configurationStore.long(Key.AMIER_PROFILE_FILTER) { -1L }
    var amierAutoProxy by configurationStore.long(Key.AMIER_AUTO_PROXY)

    // Amier kuota: batas dalam byte (0 = tanpa batas), tanggal reset bulanan 1–31,
    // dasar reset manual (hari ISO + byte hari itu), penanda notifikasi "<awal periode>:<ambang>".
    var amierQuotaDailyLimit by configurationStore.long(Key.AMIER_QUOTA_DAILY_LIMIT)
    var amierQuotaMonthlyLimit by configurationStore.long(Key.AMIER_QUOTA_MONTHLY_LIMIT)
    var amierQuotaResetDay by configurationStore.int(Key.AMIER_QUOTA_RESET_DAY) { 1 }
    var amierQuotaNotify by configurationStore.boolean(Key.AMIER_QUOTA_NOTIFY) { true }
    var amierQuotaAutoStop by configurationStore.boolean(Key.AMIER_QUOTA_AUTO_STOP)
    var amierQuotaBaseDay by configurationStore.string(Key.AMIER_QUOTA_BASE_DAY)
    var amierQuotaBaseBytes by configurationStore.long(Key.AMIER_QUOTA_BASE_BYTES)
    var amierQuotaNotifiedDaily by configurationStore.string(Key.AMIER_QUOTA_NOTIFIED_DAILY)
    var amierQuotaNotifiedMonthly by configurationStore.string(Key.AMIER_QUOTA_NOTIFIED_MONTHLY)

    /** Batas yang sudah habis tetapi user memilih "Tetap sambung", lihat [io.nekohasekai.sagernet.amier.usage.quotaAllowKey]. */
    var amierQuotaAllowedDaily by configurationStore.string("amierQuotaAllowedDaily")
    var amierQuotaAllowedMonthly by configurationStore.string("amierQuotaAllowedMonthly")

    // Amier Host to IP: sumber DNS terakhir (nama enum) dan riwayat (satu host per baris).
    var amierHostSource by configurationStore.string(Key.AMIER_HOST_SOURCE) { "SYSTEM" }
    var amierHostHistory by configurationStore.string(Key.AMIER_HOST_HISTORY)

    // Amier Bagikan via Hotspot: proxy tanpa login untuk HP lain di hotspot ini.
    var amierHotspotEnabled by configurationStore.boolean(Key.AMIER_HOTSPOT_ENABLED)
    var amierHotspotSocksPort by configurationStore.int(Key.AMIER_HOTSPOT_SOCKS_PORT) { 9050 }
    var amierHotspotHttpPort by configurationStore.int(Key.AMIER_HOTSPOT_HTTP_PORT) { 9091 }

    // Amier Ping Stabil: interval (menit), selisih skor untuk pindah (%), maks. akun diuji.
    var amierStableInterval by configurationStore.int(Key.AMIER_STABLE_INTERVAL) { 3 }
    var amierStableSwitch by configurationStore.int(Key.AMIER_STABLE_SWITCH) { 15 }
    var amierStableMax by configurationStore.int(Key.AMIER_STABLE_MAX) { 10 }

    // Amier: akun yang sedang dipakai mode otomatis (id dipisah koma), ditulis proses VPN.
    var amierAutoActive by configurationStore.string(Key.AMIER_AUTO_ACTIVE)
    var amierPickMigrated by configurationStore.boolean(Key.AMIER_PICK_MIGRATED)

    // Amier Load Balance: jumlah server yang ikut, dan jatah menurut skor (mati = rata).
    var amierBalanceMax by configurationStore.int(Key.AMIER_BALANCE_MAX) { 10 }
    var amierBalanceByScore by configurationStore.boolean(Key.AMIER_BALANCE_BY_SCORE)
    var amierExpert by configurationStore.boolean("amierExpertMode") { false }

    // Isi notifikasi VPN.
    var amierNotifySpeed by configurationStore.boolean("amierNotifySpeed") { true }
    var amierNotifyUsage by configurationStore.boolean("amierNotifyUsage") { true }

    // Nomor aturan "situs tanpa VPN" yang diatur layar Aturan.
    var amierSitesRule by configurationStore.long("amierSitesRule")
    /** Tes ping otomatis: 0 = Normal, 1 = Hemat, 2 = Sangat hemat. */
    var amierPingSaver by configurationStore.int("amierPingSaver") { 1 }

    /** Kuota hanya menghitung data seluler. */
    var amierQuotaCellularOnly by configurationStore.boolean("amierQuotaCellularOnly") { false }
    var amierWifiPause by configurationStore.boolean("amierWifiPause") { false }
    var amierAutoBackupDays by configurationStore.int("amierAutoBackupDays") { 0 }
    var amierAutoBackupLast by configurationStore.string("amierAutoBackupLast") { "" }
    var amierAutoBackupId by configurationStore.string("amierAutoBackupId") { "" }
    var amierAutoBackupName by configurationStore.string("amierAutoBackupName") { "" }
    var amierExpiryNotified by configurationStore.string("amierExpiryNotified") { "" }

    // only in bg process
    var vpnService: VpnService? = null
    var baseService: BaseService.Interface? = null

    // main

    var runningTest = false

    fun currentGroupId(): Long {
        val currentSelected = configurationStore.getLong(Key.PROFILE_GROUP, -1)
        if (currentSelected > 0L) return currentSelected
        val groupId = ProfileManager.ensureDefaultGroupId()
        selectedGroup = groupId
        return groupId
    }

    fun currentGroup(): ProxyGroup {
        val currentSelected = configurationStore.getLong(Key.PROFILE_GROUP, -1)
        if (currentSelected > 0L) {
            SagerDatabase.groupDao.getById(currentSelected)?.let { return it }
        }
        val groupId = ProfileManager.ensureDefaultGroupId()
        val group = SagerDatabase.groupDao.getById(groupId)
            ?: SagerDatabase.groupDao.allGroups().first()
        selectedGroup = group.id
        return group
    }

    fun selectedGroupForImport(): Long {
        val current = currentGroup()
        // Amier: grup internal "Amier Otomatis" tidak tampil di layar Proxy, jadi tidak boleh menjadi tujuan.
        val auto = AmierAutoGroup.groupId()
        if (current.type == GroupType.BASIC && current.id != auto) return current.id
        SagerDatabase.groupDao.allGroups().firstOrNull { it.type == GroupType.BASIC && it.id != auto }?.let { return it.id }
        // Tidak pakai `!!`: kalau hanya ada grup subscription, buat grup default baru.
        return ProfileManager.ensureBasicGroupId()
    }

    var appTLSVersion by configurationStore.string(Key.APP_TLS_VERSION)
    var groupLayoutMode by configurationStore.stringToInt(Key.GROUP_LAYOUT_MODE) { 0 }
    var profileCardStyle by configurationStore.stringToInt(Key.PROFILE_CARD_STYLE) { 0 }

    var allowInsecureOnRequest by configurationStore.boolean(Key.ALLOW_INSECURE_ON_REQUEST)
    var networkChangeResetConnections by configurationStore.boolean(Key.NETWORK_CHANGE_RESET_CONNECTIONS) { true }
    var wakeResetConnections by configurationStore.boolean(Key.WAKE_RESET_CONNECTIONS)

    //

    var isExpert by configurationStore.boolean(Key.APP_EXPERT)
    var appLanguage by configurationStore.string(Key.APP_LANGUAGE) { "" }
    var serviceMode by configurationStore.string(Key.SERVICE_MODE) { Key.MODE_VPN }

    var trafficSniffing by configurationStore.stringToInt(Key.TRAFFIC_SNIFFING) { 1 }
    var resolveDestination by configurationStore.boolean(Key.RESOLVE_DESTINATION)

    var mtu by configurationStore.stringToInt(Key.MTU) { 9000 }

    var bypassLan by configurationStore.boolean(Key.BYPASS_LAN) { true }
    var bypassLanInCore by configurationStore.boolean(Key.BYPASS_LAN_IN_CORE)
    var concurrentDial by configurationStore.boolean(Key.CONCURRENT_DIAL)

    var allowAccess by configurationStore.boolean(Key.ALLOW_ACCESS)
    var stunTestPreset by configurationStore.string(Key.STUN_TEST_PRESET) { "balanced" }
    var stunTestCustomServers by configurationStore.string(Key.STUN_TEST_CUSTOM_SERVERS) { "" }
    var speedTestDuration by configurationStore.stringToInt(Key.SPEED_TEST_DURATION) { 5000 }
    var speedTestConnections by configurationStore.stringToInt(Key.SPEED_TEST_CONNECTIONS) { 8 }
    var speedTestServerMode by configurationStore.stringToInt(Key.SPEED_TEST_SERVER_MODE)
    var speedTestServerValue by configurationStore.string(Key.SPEED_TEST_SERVER_VALUE) { "" }
    var speedTestFinalResult by configurationStore.stringToInt(Key.SPEED_TEST_FINAL_RESULT)
    var speedInterval by configurationStore.stringToInt(Key.SPEED_INTERVAL) { 1000 }

    var globalCustomConfig by configurationStore.string(Key.GLOBAL_CUSTOM_CONFIG) { "" }

    var remoteDns by configurationStore.string(Key.REMOTE_DNS) { "https://dns.google/dns-query" }
    var directDns by configurationStore.string(Key.DIRECT_DNS) { "https://223.5.5.5/dns-query" }
    var enableDnsRouting by configurationStore.boolean(Key.ENABLE_DNS_ROUTING) { true }
    var enableFakeDns by configurationStore.boolean(Key.ENABLE_FAKEDNS) { true }

    var rulesProvider by configurationStore.stringToInt(Key.RULES_PROVIDER)
    var logLevel by configurationStore.stringToInt(Key.LOG_LEVEL) {
        3 /* WARN */
    }
    var logBufSize by configurationStore.int(Key.LOG_BUF_SIZE) { 0 }
    var acquireWakeLock by configurationStore.boolean(Key.ACQUIRE_WAKE_LOCK)
    var hideFromRecentApps by configurationStore.boolean(Key.HIDE_FROM_RECENT_APPS)

    var rulesGeositeUrl by configurationStore.string(Key.RULES_GEOSITE_URL) { "https://codeload.github.com/SagerNet/sing-geosite/tar.gz/refs/heads/rule-set" }
    var rulesGeoipUrl by configurationStore.string(Key.RULES_GEOIP_URL) { "https://codeload.github.com/SagerNet/sing-geoip/tar.gz/refs/heads/rule-set" }
    var rulesUpdateInterval by configurationStore.string(Key.RULES_UPDATE_INTERVAL) { "0" } // 默认为0，不自动更新

    // hopefully hashCode = mHandle doesn't change, currently this is true from KitKat to Nougat
    private val userIndex by lazy { Binder.getCallingUserHandle().hashCode() }
    val mixedSecret: String
        @Synchronized get() {
            var s = configurationStore.getString(Key.MIXED_SECRET)
            if (s == null) {
                s = java.util.UUID.randomUUID().toString().replace("-", "")
                configurationStore.putString(Key.MIXED_SECRET, s)
            }
            return s
        }

    var mixedUsername by configurationStore.string(Key.MIXED_USERNAME_PREF) { Key.MIXED_USERNAME }

    var mixedPort: Int
        get() = getLocalPort(Key.MIXED_PORT, 2080)
        set(value) = saveLocalPort(Key.MIXED_PORT, value)

    val mixedInboundNeedsAuth: Boolean
        get() = serviceMode == Key.MODE_VPN &&
            !(appendHttpProxy && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)

    val mixedInboundHasAuth: Boolean
        get() = mixedInboundNeedsAuth &&
            (mixedUsername.isNotEmpty() || mixedSecret.isNotEmpty())

    val mixedInboundUser: String get() = if (mixedInboundAuthed) mixedUsername else ""
    val mixedInboundPass: String get() = if (mixedInboundAuthed) mixedSecret else ""

    fun initGlobal() {
        if (configurationStore.getString(Key.MIXED_PORT) == null) {
            mixedPort = mixedPort
        }
    }

    private fun getLocalPort(key: String, default: Int): Int = parsePort(configurationStore.getString(key), default + userIndex)

    private fun saveLocalPort(key: String, value: Int) {
        configurationStore.putString(key, "$value")
    }

    var ipv6Mode by configurationStore.stringToInt(Key.IPV6_MODE) { IPv6Mode.DISABLE }

    var meteredNetwork by configurationStore.boolean(Key.METERED_NETWORK)
    var proxyApps by configurationStore.boolean(Key.PROXY_APPS)
    var bypass by configurationStore.boolean(Key.BYPASS_MODE) { true }
    var individual by configurationStore.string(Key.INDIVIDUAL)
    var showDirectSpeed by configurationStore.boolean(Key.SHOW_DIRECT_SPEED) { true }

    val persistAcrossReboot by configurationStore.boolean(Key.PERSIST_ACROSS_REBOOT) { false }

    var appendHttpProxy by configurationStore.boolean(Key.APPEND_HTTP_PROXY)
    var httpProxyBypass by configurationStore.string(Key.HTTP_PROXY_BYPASS) { "" }
    var dnsHosts by configurationStore.string(Key.DNS_HOSTS) { "" }
    var dnsCache by configurationStore.boolean(Key.DNS_CACHE) { true }
    var dnsOptimistic by configurationStore.boolean(Key.DNS_OPTIMISTIC) { false }
    var dnsCacheCapacity by configurationStore.stringToInt(Key.DNS_CACHE_CAPACITY) { 4096 }
    var dnsQueryTimeout by configurationStore.stringToInt(Key.DNS_QUERY_TIMEOUT) { 10 }
    var dnsBlockAAAA by configurationStore.boolean(Key.DNS_BLOCK_AAAA) { false }
    var dnsBlockHttps by configurationStore.boolean(Key.DNS_BLOCK_HTTPS) { false }
    var dnsSystemHosts by configurationStore.boolean(Key.DNS_SYSTEM_HOSTS) { false }
    var bootstrapDns by configurationStore.string(Key.BOOTSTRAP_DNS) { "" }
    var udpTimeout by configurationStore.stringToInt(Key.UDP_TIMEOUT) { 0 }
    var coreCacheFile by configurationStore.boolean(Key.CORE_CACHE_FILE) { false }
    var coreCacheBufferSize by configurationStore.string(Key.CORE_CACHE_BUFFER_SIZE) { "1MB" }
    var coreCacheFlushInterval by configurationStore.string(Key.CORE_CACHE_FLUSH_INTERVAL) { "" }
    var coreOomKiller by configurationStore.boolean(Key.CORE_OOM_KILLER) { false }
    var coreOomKillerMemoryLimit by configurationStore.string(Key.CORE_OOM_KILLER_MEMORY_LIMIT) { "" }
    var coreOomKillerSafetyMargin by configurationStore.string(Key.CORE_OOM_KILLER_SAFETY_MARGIN) { "5MB" }
    var coreOomKillerMinInterval by configurationStore.string(Key.CORE_OOM_KILLER_MIN_INTERVAL) { "100ms" }
    var coreOomKillerMaxInterval by configurationStore.string(Key.CORE_OOM_KILLER_MAX_INTERVAL) { "10s" }
    var tunDnsMode by configurationStore.string(Key.TUN_DNS_MODE) { "" }
    var tunUdpMapping by configurationStore.string(Key.TUN_UDP_MAPPING) { "" }
    var tunUdpFiltering by configurationStore.string(Key.TUN_UDP_FILTERING) { "" }
    var tunUdpNatMax by configurationStore.stringToInt(Key.TUN_UDP_NAT_MAX) { 0 }
    var strictRoute by configurationStore.boolean(Key.STRICT_ROUTE) { true }
    var connectionTestURL by configurationStore.string(Key.CONNECTION_TEST_URL) { CONNECTION_TEST_URL }
    var connectionTestConcurrent by configurationStore.int(Key.CONNECTION_TEST_CONCURRENT) { 5 }
    var connectionTestTimeout by configurationStore.int(Key.CONNECTION_TEST_TIMEOUT) { 3000 }

    var tunImplementation by configurationStore.stringToInt(Key.TUN_IMPLEMENTATION) { TunImplementation.NATIVE }
    var enableHevTun by configurationStore.boolean(Key.ENABLE_HEV_TUN)
    var rootLanSharing by configurationStore.boolean(Key.ROOT_LAN_SHARING)
    var autoRedirect by configurationStore.boolean(Key.AUTO_REDIRECT)
    var profileTrafficStatistics by configurationStore.boolean(Key.PROFILE_TRAFFIC_STATISTICS) { true }

    // protocol

    var globalAllowInsecure by configurationStore.boolean(Key.GLOBAL_ALLOW_INSECURE) { false }

    var enableTLSFragment by configurationStore.boolean(Key.ENABLE_TLS_FRAGMENT) { false }
    var fragmentLength by configurationStore.string(Key.FRAGMENT_LENGTH) { "100-200" }
    var fragmentInterval by configurationStore.string(Key.FRAGMENT_INTERVAL) { "10-20" }

    // old cache, DO NOT ADD

    var dirty by profileCacheStore.boolean(Key.PROFILE_DIRTY)
    var editingId by profileCacheStore.long(Key.PROFILE_ID)
    var editingGroup by profileCacheStore.long(Key.PROFILE_GROUP)
    var profileName by profileCacheStore.string(Key.PROFILE_NAME)
    var serverAddress by profileCacheStore.string(Key.SERVER_ADDRESS)
    var serverPort by profileCacheStore.stringToInt(Key.SERVER_PORT)
    var serverPorts by profileCacheStore.string("serverPorts")
    var serverUsername by profileCacheStore.string(Key.SERVER_USERNAME)
    var serverPassword by profileCacheStore.string(Key.SERVER_PASSWORD)
    var serverPassword1 by profileCacheStore.string(Key.SERVER_PASSWORD1)
    var serverMethod by profileCacheStore.string(Key.SERVER_METHOD)

    var sharedStorage by profileCacheStore.string("sharedStorage")

    var serverProtocol by profileCacheStore.string(Key.SERVER_PROTOCOL)
    var serverObfs by profileCacheStore.string(Key.SERVER_OBFS)
    var serverProtocolParam by profileCacheStore.string(Key.SERVER_PROTOCOL_PARAM)
    var serverObfsParam by profileCacheStore.string(Key.SERVER_OBFS_PARAM)

    var serverNetwork by profileCacheStore.string(Key.SERVER_NETWORK)
    var serverHost by profileCacheStore.string(Key.SERVER_HOST)
    var serverPath by profileCacheStore.string(Key.SERVER_PATH)
    var serverSNI by profileCacheStore.string(Key.SERVER_SNI)
    var serverEncryption by profileCacheStore.string(Key.SERVER_ENCRYPTION)
    var serverALPN by profileCacheStore.string(Key.SERVER_ALPN)
    var serverCertificates by profileCacheStore.string(Key.SERVER_CERTIFICATES)
    var serverMTU by profileCacheStore.stringToInt(Key.SERVER_MTU)
    var serverHeaders by profileCacheStore.string(Key.SERVER_HEADERS)
    var serverAllowInsecure by profileCacheStore.boolean(Key.SERVER_ALLOW_INSECURE)

    var serverAuthType by profileCacheStore.stringToInt(Key.SERVER_AUTH_TYPE)
    var serverUploadSpeed by profileCacheStore.stringToInt(Key.SERVER_UPLOAD_SPEED)
    var serverDownloadSpeed by profileCacheStore.stringToInt(Key.SERVER_DOWNLOAD_SPEED)
    var serverStreamReceiveWindow by profileCacheStore.stringToIntIfExists(Key.SERVER_STREAM_RECEIVE_WINDOW)
    var serverConnectionReceiveWindow by profileCacheStore.stringToIntIfExists(Key.SERVER_CONNECTION_RECEIVE_WINDOW)
    var serverDisableMtuDiscovery by profileCacheStore.boolean(Key.SERVER_DISABLE_MTU_DISCOVERY)
    var serverHopInterval by profileCacheStore.stringToInt(Key.SERVER_HOP_INTERVAL) { 10 }

    var protocolVersion by profileCacheStore.stringToInt(Key.PROTOCOL_VERSION) { 2 } // default is SOCKS5

    var serverProtocolInt by profileCacheStore.stringToInt(Key.SERVER_PROTOCOL)
    var serverPrivateKey by profileCacheStore.string(Key.SERVER_PRIVATE_KEY)
    var serverInsecureConcurrency by profileCacheStore.stringToInt(Key.SERVER_INSECURE_CONCURRENCY)

    var serverUDPRelayMode by profileCacheStore.string(Key.SERVER_UDP_RELAY_MODE)
    var serverCongestionController by profileCacheStore.string(Key.SERVER_CONGESTION_CONTROLLER)
    var serverDisableSNI by profileCacheStore.boolean(Key.SERVER_DISABLE_SNI)
    var serverReduceRTT by profileCacheStore.boolean(Key.SERVER_REDUCE_RTT)

    var serverUserId by profileCacheStore.string(Key.SERVER_USER_ID)
    var serverPinnedCertChainSha256 by profileCacheStore.string(Key.SERVER_PINNED_CERT_CHAIN_SHA256)

    var routeName by profileCacheStore.string(Key.ROUTE_NAME)
    var routeDomain by profileCacheStore.string(Key.ROUTE_DOMAIN)
    var routeIP by profileCacheStore.string(Key.ROUTE_IP)
    var routePort by profileCacheStore.string(Key.ROUTE_PORT)
    var routeSourcePort by profileCacheStore.string(Key.ROUTE_SOURCE_PORT)
    var routeNetwork by profileCacheStore.string(Key.ROUTE_NETWORK)
    var routeSource by profileCacheStore.string(Key.ROUTE_SOURCE)
    var routeProtocol by profileCacheStore.string(Key.ROUTE_PROTOCOL)
    var routeRuleset by profileCacheStore.string(Key.ROUTE_RULESET)
    var routeOutbound by profileCacheStore.stringToInt(Key.ROUTE_OUTBOUND)
    var routeOutboundRule by profileCacheStore.long(Key.ROUTE_OUTBOUND + "Long")
    var routePackages by profileCacheStore.string(Key.ROUTE_PACKAGES)

    var frontProxy by profileCacheStore.long(Key.GROUP_FRONT_PROXY + "Long")
    var landingProxy by profileCacheStore.long(Key.GROUP_LANDING_PROXY + "Long")
    var frontProxyTmp by profileCacheStore.stringToInt(Key.GROUP_FRONT_PROXY)
    var landingProxyTmp by profileCacheStore.stringToInt(Key.GROUP_LANDING_PROXY)

    var serverConfig by profileCacheStore.string(Key.SERVER_CONFIG)
    var serverCustom by profileCacheStore.string(Key.SERVER_CUSTOM)
    var serverCustomOutbound by profileCacheStore.string(Key.SERVER_CUSTOM_OUTBOUND)

    var groupName by profileCacheStore.string(Key.GROUP_NAME)
    var groupType by profileCacheStore.stringToInt(Key.GROUP_TYPE)
    var groupOrder by profileCacheStore.stringToInt(Key.GROUP_ORDER)
    var groupIsSelector by profileCacheStore.boolean(Key.GROUP_IS_SELECTOR)

    var subscriptionLink by profileCacheStore.string(Key.SUBSCRIPTION_LINK)
    var subscriptionForceResolve by profileCacheStore.boolean(Key.SUBSCRIPTION_FORCE_RESOLVE)
    var subscriptionDeduplication by profileCacheStore.boolean(Key.SUBSCRIPTION_DEDUPLICATION)
    var subscriptionUpdateWhenConnectedOnly by profileCacheStore.boolean(Key.SUBSCRIPTION_UPDATE_WHEN_CONNECTED_ONLY)
    var subscriptionUserAgent by profileCacheStore.string(Key.SUBSCRIPTION_USER_AGENT)
    var subscriptionAutoUpdate by profileCacheStore.boolean(Key.SUBSCRIPTION_AUTO_UPDATE)
    var subscriptionAutoUpdateDelay by profileCacheStore.stringToInt(Key.SUBSCRIPTION_AUTO_UPDATE_DELAY) { 360 }
    var subscriptionFilterMode by profileCacheStore.stringToInt(Key.SUBSCRIPTION_FILTER_MODE) { 0 }
    var subscriptionFilterRegex by profileCacheStore.string(Key.SUBSCRIPTION_FILTER_REGEX)
    var subscriptionServerDns by profileCacheStore.string(Key.SUBSCRIPTION_SERVER_DNS)
    var subscriptionHwidEnabled by profileCacheStore.boolean(Key.SUBSCRIPTION_HWID_ENABLED)
    var subscriptionSpoofApp by profileCacheStore.stringToInt(Key.SUBSCRIPTION_SPOOF_APP) { 0 }
    var subscriptionHwid by profileCacheStore.string(Key.SUBSCRIPTION_HWID)
    var subscriptionSpoofDevice by profileCacheStore.boolean(Key.SUBSCRIPTION_SPOOF_DEVICE)
    var subscriptionDevicePreset by profileCacheStore.string(Key.SUBSCRIPTION_DEVICE_PRESET)
    var subscriptionDeviceHeaders by profileCacheStore.string(Key.SUBSCRIPTION_DEVICE_HEADERS)

    var rulesFirstCreate by profileCacheStore.boolean("rulesFirstCreate")

    // var enableTLSFragment by configurationStore.boolean(Key.ENABLE_TLS_FRAGMENT)

    var webdavServer: String?
        get() = configurationStore.getString("webdavServer")
        set(value) = configurationStore.putString("webdavServer", value)

    var webdavUsername: String?
        get() = configurationStore.getString("webdavUsername")
        set(value) = configurationStore.putString("webdavUsername", value)

    var webdavPassword: String?
        get() = configurationStore.getString("webdavPassword")
        set(value) = configurationStore.putString("webdavPassword", value)

    var webdavPath: String?
        get() = configurationStore.getString(Key.WEBDAV_PATH) ?: io.nekohasekai.sagernet.amier.WebDavFolder.DEFAULT
        set(value) = configurationStore.putString(Key.WEBDAV_PATH, value)

    var globalMode by configurationStore.boolean(Key.GLOBAL_MODE)

    // husi-dev ported sing-box settings
    var fakeDnsForAll by configurationStore.boolean(Key.FAKE_DNS_FOR_ALL) { false }
    var fakeDnsRange4 by configurationStore.string(Key.FAKE_DNS_RANGE_4) { "198.18.0.0/15" }
    var fakeDnsRange6 by configurationStore.string(Key.FAKE_DNS_RANGE_6) { "fc00::/18" }
    var domainStrategyForDirect by configurationStore.string(Key.DOMAIN_STRATEGY_FOR_DIRECT) { "" }
    var localDnsPort by configurationStore.stringToInt(Key.LOCAL_DNS_PORT) { 0 }
    var networkStrategy by configurationStore.string(Key.NETWORK_STRATEGY) { "" }
    var networkPreferredInterfaces by configurationStore.string(Key.NETWORK_PREFERRED_INTERFACES) { "" }
    var ntpEnable by configurationStore.boolean(Key.NTP_ENABLE) { false }
    var ntpAddress by configurationStore.string(Key.NTP_ADDRESS) { "time.apple.com" }
    var ntpPort by configurationStore.stringToInt(Key.NTP_PORT) { 123 }
    var ntpInterval by configurationStore.string(Key.NTP_INTERVAL) { "30m" }
    var disableTcpKeepAlive by configurationStore.boolean(Key.DISABLE_TCP_KEEP_ALIVE) { false }
    var tcpKeepAliveIdle by configurationStore.string(Key.TCP_KEEP_ALIVE_IDLE) { "" }
    var tcpKeepAliveInterval by configurationStore.string(Key.TCP_KEEP_ALIVE_INTERVAL) { "" }
    var allowAppsBypassVpn by configurationStore.boolean(Key.ALLOW_APPS_BYPASS_VPN) { false }
    var vpnSessionName by configurationStore.string(Key.VPN_SESSION_NAME) { "" }
    var showGroupInNotification by configurationStore.boolean(Key.SHOW_GROUP_IN_NOTIFICATION) { false }
    var notificationBgColor by configurationStore.int(Key.NOTIFICATION_BG_COLOR) { 0 }
    var notificationAccentColor by configurationStore.int(Key.NOTIFICATION_ACCENT_COLOR) { 0 }
    var alwaysShowAddress by configurationStore.boolean(Key.ALWAYS_SHOW_ADDRESS) { false }
    var blurredAddress by configurationStore.boolean(Key.BLURRED_ADDRESS) { false }
    var privacyMode by configurationStore.boolean(Key.PRIVACY_MODE) { false }
    var logMaxLine by configurationStore.stringToInt(Key.LOG_MAX_LINE) { 64 }
    var customPluginPrefix by configurationStore.string(Key.CUSTOM_PLUGIN_PREFIX) { "" }
    var approvedCustomPluginIds by configurationStore.string(Key.APPROVED_CUSTOM_PLUGIN_IDS) { "" }
    var providerHysteria2 by configurationStore.stringToInt(Key.PROVIDER_HYSTERIA2) { 0 }
    var providerJuicity by configurationStore.stringToInt(Key.PROVIDER_JUICITY) { 0 }
    var providerNaive by configurationStore.stringToInt(Key.PROVIDER_NAIVE) { 0 }
    var providerVless by configurationStore.stringToInt(Key.PROVIDER_VLESS) { 0 }
    var providerVmess by configurationStore.stringToInt(Key.PROVIDER_VMESS) { 0 }
    var providerTrojan by configurationStore.stringToInt(Key.PROVIDER_TROJAN) { 0 }
    var providerShadowsocks by configurationStore.stringToInt(Key.PROVIDER_SHADOWSOCKS) { 0 }
    var providerSocks by configurationStore.stringToInt(Key.PROVIDER_SOCKS) { 0 }
    var providerHttp by configurationStore.stringToInt(Key.PROVIDER_HTTP) { 0 }
    var providerWireguard by configurationStore.stringToInt(Key.PROVIDER_WIREGUARD) { 0 }
    var providerMasque by configurationStore.stringToInt(Key.PROVIDER_MASQUE) { 0 }
    var uploadSpeed by configurationStore.stringToInt(Key.UPLOAD_SPEED) { 0 }
    var downloadSpeed by configurationStore.stringToInt(Key.DOWNLOAD_SPEED) { 0 }
    var securityAdvisory by configurationStore.boolean(Key.SECURITY_ADVISORY) { true }
    var dnsOptimisticCache by configurationStore.string(Key.DNS_OPTIMISTIC_CACHE) { "72h" }
    var mdnsInterfaces by configurationStore.string(Key.MDNS_INTERFACES) { "" }
    var enableMdns by configurationStore.boolean(Key.ENABLE_MDNS) { false }
    var dnsReverseMapping by configurationStore.boolean(Key.DNS_REVERSE_MAPPING) { false }
    var dnsClientSubnet by configurationStore.string(Key.DNS_CLIENT_SUBNET) { "" }
    var certProvider by configurationStore.string(Key.CERT_PROVIDER) { "mozilla" }
    var connectionTestUnifiedDelay by configurationStore.boolean(Key.CONNECTION_TEST_UNIFIED_DELAY) { false }
    var connectionTestIgnoreHandshakeTime by configurationStore.boolean(Key.CONNECTION_TEST_IGNORE_HANDSHAKE_TIME) { false }
    var ipTestServers by configurationStore.string(Key.IP_TEST_SERVERS) { "https://api.ip.sb/geoip\nhttps://ipwho.is/\nhttps://ipinfo.io/json\nhttps://api.ipify.org" }
    var autoDetectIP by configurationStore.boolean(Key.AUTO_DETECT_IP) { false }

    override fun onPreferenceDataStoreChanged(store: PreferenceDataStore, key: String) {
    }
}
