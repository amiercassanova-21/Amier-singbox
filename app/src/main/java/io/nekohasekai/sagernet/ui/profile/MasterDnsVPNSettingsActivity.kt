package io.nekohasekai.sagernet.ui.profile

import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.fmt.masterdns.MasterDnsVPNBean
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ui.components.dialogs.AppDialog
import io.nekohasekai.sagernet.ui.components.dialogs.DialogOptionRow
import io.nekohasekai.sagernet.ui.components.preferences.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type
import androidx.compose.material3.ButtonDefaults

class MasterDnsVPNSettingsActivity : ProfileSettingsActivity<MasterDnsVPNBean>() {

    private var showPresetDialog by mutableStateOf(false)
    private var selectedPreset by mutableStateOf("stable")

    private val pbm = PreferenceBindingManager()
    private val additionalBindings = mutableListOf<PreferenceBinding>()

    private fun bind(type: Int, fieldName: String, additional: Boolean = false): PreferenceBinding = pbm.add(PreferenceBinding(type, fieldName)).also {
        if (additional) additionalBindings.add(it)
    }

    private val name = bind(Type.Text, Key.NAME)
    private val domains = bind(Type.Text, Key.DOMAINS)
    private val dataEncryptionMethod = bind(Type.TextToInt, Key.DATA_ENCRYPTION_METHOD)
    private val encryptionKey = bind(Type.Text, Key.ENCRYPTION_KEY)
    private val resolvers = bind(Type.Text, Key.RESOLVERS)

    private val localDNSCacheMaxRecords = bind(Type.TextToInt, Key.LOCAL_DNS_CACHE_MAX_RECORDS, true)
    private val localDNSCacheTTLSeconds = bind(Type.TextToDouble, Key.LOCAL_DNS_CACHE_TTL_SECONDS, true)
    private val localDNSPendingTimeoutSeconds = bind(Type.TextToDouble, Key.LOCAL_DNS_PENDING_TIMEOUT_SECONDS, true)
    private val dnsResponseFragmentTimeoutSeconds = bind(Type.TextToDouble, Key.DNS_RESPONSE_FRAGMENT_TIMEOUT_SECONDS, true)
    private val localDNSCachePersistToFile = bind(Type.Bool, Key.LOCAL_DNS_CACHE_PERSIST_TO_FILE, true)
    private val localDNSCacheFlushIntervalSeconds = bind(Type.TextToDouble, Key.LOCAL_DNS_CACHE_FLUSH_INTERVAL_SECONDS, true)
    private val resolverBalancingStrategy = bind(Type.TextToInt, Key.RESOLVER_BALANCING_STRATEGY, true)
    private val packetDuplicationCount = bind(Type.TextToInt, Key.PACKET_DUPLICATION_COUNT, true)
    private val setupPacketDuplicationCount = bind(Type.TextToInt, Key.SETUP_PACKET_DUPLICATION_COUNT, true)
    private val streamResolverFailoverResendThreshold = bind(Type.TextToInt, Key.STREAM_RESOLVER_FAILOVER_RESEND_THRESHOLD, true)
    private val streamResolverFailoverCooldown = bind(Type.TextToDouble, Key.STREAM_RESOLVER_FAILOVER_COOLDOWN, true)
    private val recheckInactiveServersEnabled = bind(Type.Bool, Key.RECHECK_INACTIVE_SERVERS_ENABLED, true)
    private val autoDisableTimeoutServers = bind(Type.Bool, Key.AUTO_DISABLE_TIMEOUT_SERVERS, true)
    private val autoDisableTimeoutWindowSeconds = bind(Type.TextToDouble, Key.AUTO_DISABLE_TIMEOUT_WINDOW_SECONDS, true)
    private val baseEncodeData = bind(Type.Bool, Key.BASE_ENCODE_DATA, true)
    private val uploadCompressionType = bind(Type.TextToInt, Key.UPLOAD_COMPRESSION_TYPE, true)
    private val downloadCompressionType = bind(Type.TextToInt, Key.DOWNLOAD_COMPRESSION_TYPE, true)
    private val compressionMinSize = bind(Type.TextToInt, Key.COMPRESSION_MIN_SIZE, true)
    private val minUploadMTU = bind(Type.TextToInt, Key.MIN_UPLOAD_MTU, true)
    private val minDownloadMTU = bind(Type.TextToInt, Key.MIN_DOWNLOAD_MTU, true)
    private val maxUploadMTU = bind(Type.TextToInt, Key.MAX_UPLOAD_MTU, true)
    private val maxDownloadMTU = bind(Type.TextToInt, Key.MAX_DOWNLOAD_MTU, true)
    private val autoRemoveLowMTUServers = bind(Type.Bool, Key.AUTO_REMOVE_LOW_MTU_SERVERS, true)
    private val mtuTestRetries = bind(Type.TextToInt, Key.MTU_TEST_RETRIES, true)
    private val mtuTestTimeout = bind(Type.TextToDouble, Key.MTU_TEST_TIMEOUT, true)
    private val mtuTestParallelism = bind(Type.TextToInt, Key.MTU_TEST_PARALLELISM, true)
    private val rxTxWorkers = bind(Type.TextToInt, Key.RX_TX_WORKERS, true)
    private val tunnelProcessWorkers = bind(Type.TextToInt, Key.TUNNEL_PROCESS_WORKERS, true)
    private val tunnelPacketTimeoutSeconds = bind(Type.TextToDouble, Key.TUNNEL_PACKET_TIMEOUT_SECONDS, true)
    private val dispatcherIdlePollIntervalSeconds = bind(Type.TextToDouble, Key.DISPATCHER_IDLE_POLL_INTERVAL_SECONDS, true)
    private val rxChannelSize = bind(Type.TextToInt, Key.RX_CHANNEL_SIZE, true)
    private val socksUDPAssociateReadTimeoutSeconds = bind(Type.TextToDouble, Key.SOCKS_UDP_ASSOCIATE_READ_TIMEOUT_SECONDS, true)
    private val clientTerminalStreamRetentionSeconds = bind(Type.TextToDouble, Key.CLIENT_TERMINAL_STREAM_RETENTION_SECONDS, true)
    private val clientCancelledSetupRetentionSeconds = bind(Type.TextToDouble, Key.CLIENT_CANCELLED_SETUP_RETENTION_SECONDS, true)
    private val sessionInitRetryBaseSeconds = bind(Type.TextToDouble, Key.SESSION_INIT_RETRY_BASE_SECONDS, true)
    private val sessionInitRetryStepSeconds = bind(Type.TextToDouble, Key.SESSION_INIT_RETRY_STEP_SECONDS, true)
    private val sessionInitRetryLinearAfter = bind(Type.TextToInt, Key.SESSION_INIT_RETRY_LINEAR_AFTER, true)
    private val sessionInitRetryMaxSeconds = bind(Type.TextToDouble, Key.SESSION_INIT_RETRY_MAX_SECONDS, true)
    private val sessionInitBusyRetryIntervalSeconds = bind(Type.TextToDouble, Key.SESSION_INIT_BUSY_RETRY_INTERVAL_SECONDS, true)
    private val sessionInitRacingCount = bind(Type.TextToInt, Key.SESSION_INIT_RACING_COUNT, true)
    private val pingAggressiveIntervalSeconds = bind(Type.TextToDouble, Key.PING_AGGRESSIVE_INTERVAL_SECONDS, true)
    private val pingLazyIntervalSeconds = bind(Type.TextToDouble, Key.PING_LAZY_INTERVAL_SECONDS, true)
    private val pingCooldownIntervalSeconds = bind(Type.TextToDouble, Key.PING_COOLDOWN_INTERVAL_SECONDS, true)
    private val pingColdIntervalSeconds = bind(Type.TextToDouble, Key.PING_COLD_INTERVAL_SECONDS, true)
    private val pingWarmThresholdSeconds = bind(Type.TextToDouble, Key.PING_WARM_THRESHOLD_SECONDS, true)
    private val pingCoolThresholdSeconds = bind(Type.TextToDouble, Key.PING_COOL_THRESHOLD_SECONDS, true)
    private val pingColdThresholdSeconds = bind(Type.TextToDouble, Key.PING_COLD_THRESHOLD_SECONDS, true)
    private val maxPacketsPerBatch = bind(Type.TextToInt, Key.MAX_PACKETS_PER_BATCH, true)
    private val arqWindowSize = bind(Type.TextToInt, Key.ARQ_WINDOW_SIZE, true)
    private val arqInitialRTOSeconds = bind(Type.TextToDouble, Key.ARQ_INITIAL_RTO_SECONDS, true)
    private val arqMaxRTOSeconds = bind(Type.TextToDouble, Key.ARQ_MAX_RTO_SECONDS, true)
    private val arqControlInitialRTOSeconds = bind(Type.TextToDouble, Key.ARQ_CONTROL_INITIAL_RTO_SECONDS, true)
    private val arqControlMaxRTOSeconds = bind(Type.TextToDouble, Key.ARQ_CONTROL_MAX_RTO_SECONDS, true)
    private val arqMaxControlRetries = bind(Type.TextToInt, Key.ARQ_MAX_CONTROL_RETRIES, true)
    private val arqInactivityTimeoutSeconds = bind(Type.TextToDouble, Key.ARQ_INACTIVITY_TIMEOUT_SECONDS, true)
    private val arqDataPacketTTLSeconds = bind(Type.TextToDouble, Key.ARQ_DATA_PACKET_TTL_SECONDS, true)
    private val arqControlPacketTTLSeconds = bind(Type.TextToDouble, Key.ARQ_CONTROL_PACKET_TTL_SECONDS, true)
    private val arqMaxDataRetries = bind(Type.TextToInt, Key.ARQ_MAX_DATA_RETRIES, true)
    private val arqDataNackMaxGap = bind(Type.TextToInt, Key.ARQ_DATA_NACK_MAX_GAP, true)
    private val arqDataNackInitialDelaySeconds = bind(Type.TextToDouble, Key.ARQ_DATA_NACK_INITIAL_DELAY_SECONDS, true)
    private val arqDataNackRepeatSeconds = bind(Type.TextToDouble, Key.ARQ_DATA_NACK_REPEAT_SECONDS, true)
    private val arqTerminalDrainTimeoutSeconds = bind(Type.TextToDouble, Key.ARQ_TERMINAL_DRAIN_TIMEOUT_SECONDS, true)
    private val arqTerminalAckWaitTimeoutSeconds = bind(Type.TextToDouble, Key.ARQ_TERMINAL_ACK_WAIT_TIMEOUT_SECONDS, true)

    private val importResolvers = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val text = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: return@registerForActivityResult
            DataStore.profileCacheStore.putString("resolvers", text)
        }
    }

    override fun createEntity() = MasterDnsVPNBean().applyDefaultValues()

    override fun MasterDnsVPNBean.init() {
        initializeDefaultValues()
        pbm.writeToCacheAll(this)
    }

    override fun MasterDnsVPNBean.serialize() {
        pbm.fromCacheAll(this)
        initializeDefaultValues()
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.MasterDnsVPN
    override val passwordKeys: Set<String> = setOf("encryptionKey")

    override fun onPreferenceAction(key: String, store: ComposePreferenceStore) {
        when (key) {
            "preset" -> showPresetDialog = true
            "importResolvers" -> importResolvers.launch(arrayOf("text/*", "application/octet-stream", "*/*"))
        }
    }

    @Composable
    override fun ProfileSettingsContent(store: ComposePreferenceStore) {
        super.ProfileSettingsContent(store)
        if (showPresetDialog) {
            val presets = listOf(
                "stable" to stringResource(R.string.masterdnsvpn_preset_default),
                "mobile" to stringResource(R.string.masterdnsvpn_preset_mobile),
                "censored" to stringResource(R.string.masterdnsvpn_preset_censored),
                "throughput" to stringResource(R.string.masterdnsvpn_preset_speed),
            )
            AppDialog(
                icon = Icons.Rounded.Tune,
                title = stringResource(R.string.masterdnsvpn_preset),
                onDismiss = { showPresetDialog = false },
                confirmButton = {
                    TextButton(onClick = { showPresetDialog = false }, shapes = ButtonDefaults.shapes()) {
                        Text(stringResource(android.R.string.cancel))
                    }
                },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        presets.forEach { (presetKey, label) ->
                            DialogOptionRow(
                                label = label,
                                selected = selectedPreset == presetKey,
                                onClick = {
                                    selectedPreset = presetKey
                                    val bean = MasterDnsVPNBean().applyDefaultValues()
                                    bean.applyPreset(presetKey)
                                    additionalBindings.forEach {
                                        it.bean = bean
                                        it.writeToCache()
                                    }
                                    showPresetDialog = false
                                },
                            )
                        }
                    }
                },
            )
        }
    }
}
