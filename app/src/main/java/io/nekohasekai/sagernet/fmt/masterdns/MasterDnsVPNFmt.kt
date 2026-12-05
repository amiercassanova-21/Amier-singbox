package io.nekohasekai.sagernet.fmt.masterdns

import android.util.Base64
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.database.DataStore
import java.io.File
import moe.matsuri.nb4a.SingBoxOptions
import org.json.JSONObject

private const val StormDnsSchema = "stormdns"
private const val StormDnsProfileType = "whitedns.profile"
private const val StormDnsVersion = 1

fun MasterDnsVPNBean.buildClientConfigText(): String {
    fun q(value: String) = "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
    fun b(value: Boolean) = value.toString()
    val domainList = domains.split(',', '\n')
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .joinToString(", ") { q(it) }
    val masterDnsLogLevel = when (DataStore.logLevel) {
        3 -> "WARN"
        4 -> "INFO"
        5, 6 -> "DEBUG"
        else -> "ERROR"
    }
    return """
DOMAINS = [$domainList]
DATA_ENCRYPTION_METHOD = $dataEncryptionMethod
ENCRYPTION_KEY = ${q(encryptionKey)}
PROTOCOL_TYPE = "SOCKS5"
LISTEN_IP = "127.0.0.1"
LISTEN_PORT = 0
SOCKS5_AUTH = false
LOCAL_DNS_ENABLED = false
LOCAL_DNS_CACHE_MAX_RECORDS = $localDNSCacheMaxRecords
LOCAL_DNS_CACHE_TTL_SECONDS = $localDNSCacheTTLSeconds
LOCAL_DNS_PENDING_TIMEOUT_SECONDS = $localDNSPendingTimeoutSeconds
DNS_RESPONSE_FRAGMENT_TIMEOUT_SECONDS = $dnsResponseFragmentTimeoutSeconds
LOCAL_DNS_CACHE_PERSIST_TO_FILE = ${b(localDNSCachePersistToFile)}
LOCAL_DNS_CACHE_FLUSH_INTERVAL_SECONDS = $localDNSCacheFlushIntervalSeconds
RESOLVER_BALANCING_STRATEGY = $resolverBalancingStrategy
PACKET_DUPLICATION_COUNT = $packetDuplicationCount
SETUP_PACKET_DUPLICATION_COUNT = $setupPacketDuplicationCount
STREAM_RESOLVER_FAILOVER_RESEND_THRESHOLD = $streamResolverFailoverResendThreshold
STREAM_RESOLVER_FAILOVER_COOLDOWN = $streamResolverFailoverCooldown
RECHECK_INACTIVE_SERVERS_ENABLED = ${b(recheckInactiveServersEnabled)}
AUTO_DISABLE_TIMEOUT_SERVERS = ${b(autoDisableTimeoutServers)}
AUTO_DISABLE_TIMEOUT_WINDOW_SECONDS = $autoDisableTimeoutWindowSeconds
BASE_ENCODE_DATA = ${b(baseEncodeData)}
UPLOAD_COMPRESSION_TYPE = $uploadCompressionType
DOWNLOAD_COMPRESSION_TYPE = $downloadCompressionType
COMPRESSION_MIN_SIZE = $compressionMinSize
MIN_UPLOAD_MTU = $minUploadMTU
MIN_DOWNLOAD_MTU = $minDownloadMTU
MAX_UPLOAD_MTU = $maxUploadMTU
MAX_DOWNLOAD_MTU = $maxDownloadMTU
AUTO_REMOVE_LOW_MTU_SERVERS = ${b(autoRemoveLowMTUServers)}
MTU_TEST_RETRIES = $mtuTestRetries
MTU_TEST_TIMEOUT = $mtuTestTimeout
MTU_TEST_PARALLELISM = $mtuTestParallelism
SAVE_MTU_SERVERS_TO_FILE = false
RX_TX_WORKERS = $rxTxWorkers
TUNNEL_PROCESS_WORKERS = $tunnelProcessWorkers
TUNNEL_PACKET_TIMEOUT_SECONDS = $tunnelPacketTimeoutSeconds
DISPATCHER_IDLE_POLL_INTERVAL_SECONDS = $dispatcherIdlePollIntervalSeconds
RX_CHANNEL_SIZE = $rxChannelSize
SOCKS_UDP_ASSOCIATE_READ_TIMEOUT_SECONDS = $socksUDPAssociateReadTimeoutSeconds
CLIENT_TERMINAL_STREAM_RETENTION_SECONDS = $clientTerminalStreamRetentionSeconds
CLIENT_CANCELLED_SETUP_RETENTION_SECONDS = $clientCancelledSetupRetentionSeconds
SESSION_INIT_RETRY_BASE_SECONDS = $sessionInitRetryBaseSeconds
SESSION_INIT_RETRY_STEP_SECONDS = $sessionInitRetryStepSeconds
SESSION_INIT_RETRY_LINEAR_AFTER = $sessionInitRetryLinearAfter
SESSION_INIT_RETRY_MAX_SECONDS = $sessionInitRetryMaxSeconds
SESSION_INIT_BUSY_RETRY_INTERVAL_SECONDS = $sessionInitBusyRetryIntervalSeconds
SESSION_INIT_RACING_COUNT = $sessionInitRacingCount
PING_AGGRESSIVE_INTERVAL_SECONDS = $pingAggressiveIntervalSeconds
PING_LAZY_INTERVAL_SECONDS = $pingLazyIntervalSeconds
PING_COOLDOWN_INTERVAL_SECONDS = $pingCooldownIntervalSeconds
PING_COLD_INTERVAL_SECONDS = $pingColdIntervalSeconds
PING_WARM_THRESHOLD_SECONDS = $pingWarmThresholdSeconds
PING_COOL_THRESHOLD_SECONDS = $pingCoolThresholdSeconds
PING_COLD_THRESHOLD_SECONDS = $pingColdThresholdSeconds
MAX_PACKETS_PER_BATCH = $maxPacketsPerBatch
ARQ_WINDOW_SIZE = $arqWindowSize
ARQ_INITIAL_RTO_SECONDS = $arqInitialRTOSeconds
ARQ_MAX_RTO_SECONDS = $arqMaxRTOSeconds
ARQ_CONTROL_INITIAL_RTO_SECONDS = $arqControlInitialRTOSeconds
ARQ_CONTROL_MAX_RTO_SECONDS = $arqControlMaxRTOSeconds
ARQ_MAX_CONTROL_RETRIES = $arqMaxControlRetries
ARQ_INACTIVITY_TIMEOUT_SECONDS = $arqInactivityTimeoutSeconds
ARQ_DATA_PACKET_TTL_SECONDS = $arqDataPacketTTLSeconds
ARQ_CONTROL_PACKET_TTL_SECONDS = $arqControlPacketTTLSeconds
ARQ_MAX_DATA_RETRIES = $arqMaxDataRetries
ARQ_DATA_NACK_MAX_GAP = $arqDataNackMaxGap
ARQ_DATA_NACK_INITIAL_DELAY_SECONDS = $arqDataNackInitialDelaySeconds
ARQ_DATA_NACK_REPEAT_SECONDS = $arqDataNackRepeatSeconds
ARQ_TERMINAL_DRAIN_TIMEOUT_SECONDS = $arqTerminalDrainTimeoutSeconds
ARQ_TERMINAL_ACK_WAIT_TIMEOUT_SECONDS = $arqTerminalAckWaitTimeoutSeconds
LOG_LEVEL = ${q(masterDnsLogLevel)}
    """.trimIndent()
}

private fun MasterDnsVPNBean.resolverList(): List<String> = resolvers.lineSequence()
    .flatMap { it.splitToSequence(',') }
    .map { it.trim() }
    .filter { it.isNotEmpty() }
    .toList()

fun buildSingBoxOutboundMasterDnsVPNBean(bean: MasterDnsVPNBean, profileId: Long): SingBoxOptions.Outbound_MasterDnsVPNOptions {
    val profileDir = File(masterDnsVPNProfileCacheRoot(), profileId.toString()).also { it.mkdirs() }
    return SingBoxOptions.Outbound_MasterDnsVPNOptions().apply {
        type = "masterdnsvpn"
        config = bean.buildClientConfigText()
        resolvers = bean.resolverList()
        profile_dir = profileDir.absolutePath
    }
}

fun masterDnsVPNProfileCacheRoot(): File = File(SagerNet.application.cacheDir, "masterdnsvpn_profiles")

fun deleteMasterDnsVPNProfileCache(profileId: Long) {
    File(masterDnsVPNProfileCacheRoot(), profileId.toString()).deleteRecursively()
}

fun MasterDnsVPNBean.toUri(): String {
    val domain = domains.orEmpty().lineSequence()
        .flatMap { it.splitToSequence(',') }
        .map { it.trim().trimEnd('.') }
        .filter { it.isNotEmpty() }
        .joinToString(",")
    val key = encryptionKey.orEmpty().trim()

    if (domain.isBlank() || key.isBlank()) {
        throw IllegalArgumentException("Server domain and encryption key are required to export")
    }

    val profileJson = JSONObject()
        .put("name", name.orEmpty().takeIf { it.isNotBlank() } ?: domain)
        .put(
            "server",
            JSONObject()
                .put("domain", domain)
                .put("encryption_key", key)
                .put("encryption_method", (dataEncryptionMethod ?: 1).coerceIn(0, 5)),
        )

    resolvers.orEmpty().trim().takeIf { it.isNotEmpty() }?.let {
        profileJson.put("resolvers", it)
    }

    profileJson.putOptional("resolver_balancing_strategy", resolverBalancingStrategy)
    profileJson.putOptional("packet_duplication_count", packetDuplicationCount)
    profileJson.putOptional("setup_packet_duplication_count", setupPacketDuplicationCount)
    profileJson.putOptional("base_encode_data", baseEncodeData)
    profileJson.putOptional("upload_compression_type", uploadCompressionType)
    profileJson.putOptional("download_compression_type", downloadCompressionType)
    profileJson.putOptional("min_upload_mtu", minUploadMTU)
    profileJson.putOptional("max_upload_mtu", maxUploadMTU)
    profileJson.putOptional("min_download_mtu", minDownloadMTU)
    profileJson.putOptional("max_download_mtu", maxDownloadMTU)
    profileJson.putOptional("rx_tx_workers", rxTxWorkers)
    profileJson.putOptional("tunnel_process_workers", tunnelProcessWorkers)
    profileJson.putOptional("max_packets_per_batch", maxPacketsPerBatch)
    profileJson.putOptional("arq_window_size", arqWindowSize)
    profileJson.putOptional("arq_initial_rto_seconds", arqInitialRTOSeconds)
    profileJson.putOptional("arq_max_rto_seconds", arqMaxRTOSeconds)
    profileJson.putOptional("ping_aggressive_interval_seconds", pingAggressiveIntervalSeconds)
    profileJson.putOptional("ping_lazy_interval_seconds", pingLazyIntervalSeconds)
    profileJson.putOptional("ping_cooldown_interval_seconds", pingCooldownIntervalSeconds)
    profileJson.putOptional("ping_cold_interval_seconds", pingColdIntervalSeconds)

    val root = JSONObject()
        .put("schema", StormDnsProfileType)
        .put("version", StormDnsVersion)
        .put("profile", profileJson)

    return "$StormDnsSchema://${encodeStormDnsPayload(root)}"
}

fun parseStormDns(url: String): MasterDnsVPNBean {
    val decoded = decodeStormDnsPayload(url)

    val profileJson = decoded.optJSONObject("profile")
        ?: throw IllegalArgumentException("profile is not defined")

    val serverJson = profileJson.optJSONObject("server")
        ?: throw IllegalArgumentException("server is not defined")

    val domain = serverJson.mustGetString("domain")
        .lineSequence()
        .flatMap { it.splitToSequence(',') }
        .map { it.trim().trimEnd('.') }
        .filter { it.isNotEmpty() }
        .joinToString(",")

    val encryptionKey = serverJson.mustGetString("encryption_key").trim()

    if (domain.isBlank()) {
        throw IllegalArgumentException("server domain is not defined")
    }
    if (encryptionKey.isBlank()) {
        throw IllegalArgumentException("server encryption key is not defined")
    }

    val profileName = profileJson.getStringOrDefault("name", domain).trim()
    val encryptionMethod = serverJson.mustGetInt("encryption_method")

    if (encryptionMethod !in 0..5) {
        throw IllegalArgumentException("Server encryption method must be between 0 and 5")
    }

    return MasterDnsVPNBean().apply {
        initializeDefaultValues()

        name = profileName
        domains = domain
        this.encryptionKey = encryptionKey
        dataEncryptionMethod = encryptionMethod

        profileJson.optionalString("resolvers")
            ?.takeIf { it.isNotBlank() }
            ?.let { resolvers = it }

        profileJson.optionalString("preset")
            ?.takeIf { it.isNotBlank() }
            ?.let(::applyPreset)

        profileJson.optionalInt("resolver_balancing_strategy")?.let { resolverBalancingStrategy = it }
        profileJson.optionalInt("packet_duplication_count")?.let { packetDuplicationCount = it }
        profileJson.optionalInt("setup_packet_duplication_count")?.let { setupPacketDuplicationCount = it }
        profileJson.optionalBoolean("base_encode_data")?.let { baseEncodeData = it }
        profileJson.optionalInt("upload_compression_type")?.let { uploadCompressionType = it }
        profileJson.optionalInt("download_compression_type")?.let { downloadCompressionType = it }
        profileJson.optionalInt("min_upload_mtu")?.let { minUploadMTU = it }
        profileJson.optionalInt("max_upload_mtu")?.let { maxUploadMTU = it }
        profileJson.optionalInt("min_download_mtu")?.let { minDownloadMTU = it }
        profileJson.optionalInt("max_download_mtu")?.let { maxDownloadMTU = it }
        profileJson.optionalInt("rx_tx_workers")?.let { rxTxWorkers = it }
        profileJson.optionalInt("tunnel_process_workers")?.let { tunnelProcessWorkers = it }
        profileJson.optionalInt("max_packets_per_batch")?.let { maxPacketsPerBatch = it }
        profileJson.optionalInt("arq_window_size")?.let { arqWindowSize = it }
        profileJson.optionalDouble("arq_initial_rto_seconds")?.let { arqInitialRTOSeconds = it }
        profileJson.optionalDouble("arq_max_rto_seconds")?.let { arqMaxRTOSeconds = it }
        profileJson.optionalDouble("ping_aggressive_interval_seconds")?.let { pingAggressiveIntervalSeconds = it }
        profileJson.optionalDouble("ping_lazy_interval_seconds")?.let { pingLazyIntervalSeconds = it }
        profileJson.optionalDouble("ping_cooldown_interval_seconds")?.let { pingCooldownIntervalSeconds = it }
        profileJson.optionalDouble("ping_cold_interval_seconds")?.let { pingColdIntervalSeconds = it }
    }
}

private fun encodeStormDnsPayload(root: JSONObject): String = Base64.encodeToString(
    root.toString().toByteArray(Charsets.UTF_8),
    Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP,
)

private fun decodeStormDnsPayload(raw: String): JSONObject {
    val link = raw.trim()
    val prefix = "$StormDnsSchema://"
    if (!link.startsWith(prefix)) {
        throw IllegalArgumentException("Invalid stormdns link")
    }
    val payload = link.removePrefix(prefix).trim()
    if (payload.isBlank()) {
        throw IllegalArgumentException("Profile link is empty")
    }
    val paddedPayload = payload.substringBefore('#').substringBefore('?').let {
        it.padEnd(it.length + ((4 - it.length % 4) % 4), '=')
    }
    val bytes = runCatching {
        Base64.decode(paddedPayload, Base64.URL_SAFE or Base64.NO_WRAP)
    }.recoverCatching {
        Base64.decode(paddedPayload, Base64.NO_WRAP)
    }.getOrElse {
        throw IllegalArgumentException("Profile link payload is not valid base64")
    }
    return JSONObject(bytes.toString(Charsets.UTF_8))
}

private fun JSONObject.putOptional(name: String, value: Any?) {
    if (value != null) put(name, value)
}

private fun JSONObject.optionalString(name: String): String? {
    if (!has(name) || isNull(name)) return null
    return opt(name)?.toString()
}

private fun JSONObject.mustGetString(name: String): String = optionalString(name)?.takeIf(String::isNotBlank)
    ?: throw IllegalArgumentException("$name is not defined")

private fun JSONObject.getStringOrDefault(name: String, defaultValue: String): String = optionalString(name)?.takeIf(String::isNotBlank) ?: defaultValue

private fun JSONObject.optionalInt(name: String): Int? {
    if (!has(name) || isNull(name)) return null
    val value: Any = opt(name) ?: return null
    return when (value) {
        is Number -> value.toInt()
        is String -> value.trim().toIntOrNull()
        else -> null
    }
}

private fun JSONObject.mustGetInt(name: String): Int = optionalInt(name) ?: throw IllegalArgumentException("$name is not defined")

private fun JSONObject.optionalBoolean(name: String): Boolean? {
    if (!has(name) || isNull(name)) return null
    val value: Any = opt(name) ?: return null
    return when (value) {
        is Boolean -> value
        is String -> value.trim().toBooleanStrictOrNull()
        is Number -> value.toInt() != 0
        else -> null
    }
}

private fun JSONObject.optionalDouble(name: String): Double? {
    if (!has(name) || isNull(name)) return null
    val value: Any = opt(name) ?: return null
    return when (value) {
        is Number -> value.toDouble()
        is String -> value.trim().toDoubleOrNull()
        else -> null
    }
}
