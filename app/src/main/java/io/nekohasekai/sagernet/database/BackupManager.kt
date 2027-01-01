package io.nekohasekai.sagernet.database

import io.nekohasekai.sagernet.ktx.app
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.amier.lock.LockedBackup
import io.nekohasekai.sagernet.amier.lock.LockedProfile
import android.os.Parcelable
import android.util.Base64
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.amier.WebDavFolder
import io.nekohasekai.sagernet.amier.backup.AutoBackup
import io.nekohasekai.sagernet.amier.usage.DailyUsage
import io.nekohasekai.sagernet.amier.usage.mergeUsage
import io.nekohasekai.sagernet.bg.SubscriptionUpdater
import io.nekohasekai.sagernet.database.preference.KeyValuePair
import io.nekohasekai.sagernet.database.preference.PublicDatabase
import io.nekohasekai.sagernet.fmt.KryoConverters
import io.nekohasekai.sagernet.ktx.unmarshall
import io.nekohasekai.sagernet.ui.theme.Appearance
import java.io.StringReader
import java.net.URLDecoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import libcore.HTTPClient
import libcore.Libcore
import moe.matsuri.nb4a.utils.Util
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

object BackupManager {

    const val BACKUP_VERSION = 3
    private const val BACKUP_PREFIX = "amier_backup_"
    private const val MEOWBOX_BACKUP_PREFIX = "meowbox_backup_"
    private const val HUSI_BACKUP_PREFIX = "husi_backup_"

    data class BackupPayload(
        val version: Int,
        val groups: List<ProxyGroup>?,
        val profiles: List<ProxyEntity>?,
        val assets: List<AssetEntity>?,
        val rules: List<RuleEntity>?,
        val settings: List<KeyValuePair>?,
        val locked: List<LockedProfile>? = null,
        val usage: List<DailyUsage>? = null,
    ) {
        val hasGroupsAndConfig: Boolean get() = groups != null || profiles != null || assets != null
        val hasRules: Boolean get() = rules != null
        val hasSettings: Boolean get() = settings != null
    }

    data class WebDAVEntry(
        val name: String,
        val size: Long = -1L,
        val lastModified: String = "",
    )

    @Suppress("UNCHECKED_CAST")
    private val ruleCreator: Parcelable.Creator<RuleEntity> by lazy {
        RuleEntity::class.java.getField("CREATOR").get(null) as Parcelable.Creator<RuleEntity>
    }

    fun fileNameTimestamp(): String = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(Date())

    fun defaultBackupFileName(): String = "$BACKUP_PREFIX${fileNameTimestamp()}.json"

    fun isBackupFileName(name: String): Boolean = (name.startsWith(BACKUP_PREFIX) || name.startsWith(MEOWBOX_BACKUP_PREFIX) || name.startsWith(HUSI_BACKUP_PREFIX)) &&
        name.endsWith(".json", ignoreCase = true)

    private fun encodeUrlSafe(bytes: ByteArray): String = Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)

    private fun decodeFlexibleBase64(text: String): ByteArray = try {
        Base64.decode(text, Base64.URL_SAFE)
    } catch (_: IllegalArgumentException) {
        Base64.decode(text, Base64.DEFAULT)
    }

    fun exportBackup(
        backupGroupsAndConfig: Boolean,
        backupRules: Boolean,
        backupSettings: Boolean,
    ): String {
        val root = JSONObject().apply {
            put("version", BACKUP_VERSION)
            if (backupGroupsAndConfig) {
                put(
                    "profiles",
                    JSONArray().apply {
                        SagerDatabase.proxyDao.getAll().forEach { profile ->
                            put(encodeUrlSafe(KryoConverters.serialize(profile)))
                        }
                    },
                )
                // Amier: isi tersegel config terkunci ikut dicadangkan.
                val profileIds = SagerDatabase.proxyDao.getAll().map { it.id }.toSet()
                put(LockedBackup.KEY, LockedBackup.toJson(LockedBackup.rowsFor(SagerDatabase.lockedProfileDao.all(), profileIds)))
                put(
                    "groups",
                    JSONArray().apply {
                        SagerDatabase.groupDao.allGroups().forEach { group ->
                            put(encodeUrlSafe(KryoConverters.serialize(group)))
                        }
                    },
                )
                put(
                    "assets",
                    JSONArray().apply {
                        SagerDatabase.assetDao.getAll().forEach { asset ->
                            put(asset.toJson())
                        }
                    },
                )
            }
            if (backupRules) {
                put(
                    "rules",
                    JSONArray().apply {
                        SagerDatabase.rulesDao.allRules().forEach { rule ->
                            put(rule.toJson())
                        }
                    },
                )
            }
            if (backupSettings) {
                put("settings", exportSettingsJson(PublicDatabase.kvPairDao.all().filterNot(::isLocalSetting)))
                // Amier: riwayat pemakaian ikut bersama setelan kuotanya.
                put(
                    "usage",
                    JSONArray().apply {
                        SagerDatabase.dailyUsageDao.all().forEach { put(JSONObject().put("day", it.day).put("rx", it.rx).put("tx", it.tx)) }
                    },
                )
            }
        }
        return root.toString(2)
    }

    fun parseBackup(jsonText: String): BackupPayload {
        val trimmed = jsonText.trim()
        if (trimmed.isEmpty()) error("Empty backup file")
        val root = JSONObject(trimmed)
        val version = root.optInt("version", 1)
        if (version !in 1..BACKUP_VERSION) {
            error("Unsupported backup version: $version")
        }

        val groups = root.optJSONArray("groups")?.let { arr ->
            List(arr.length()) { i ->
                val raw = decodeFlexibleBase64(arr.getString(i))
                if (version >= 2) {
                    KryoConverters.deserialize(ProxyGroup(), raw)
                } else {
                    runCatching { raw.unmarshall(ProxyGroup.CREATOR::createFromParcel) }
                        .getOrElse { KryoConverters.deserialize(ProxyGroup(), raw) }
                }
            }
        }

        val profiles = root.optJSONArray("profiles")?.let { arr ->
            List(arr.length()) { i ->
                val raw = decodeFlexibleBase64(arr.getString(i))
                if (version >= 2) {
                    KryoConverters.deserialize(ProxyEntity(), raw)
                } else {
                    runCatching { raw.unmarshall(ProxyEntity.CREATOR::createFromParcel) }
                        .getOrElse { KryoConverters.deserialize(ProxyEntity(), raw) }
                }
            }
        }

        val locked = root.optJSONArray(LockedBackup.KEY)?.let { LockedBackup.fromJson(it) }

        val assets = root.optJSONArray("assets")?.let { arr ->
            List(arr.length()) { i ->
                assetFromJson(arr.getJSONObject(i))
            }
        }

        val rules = root.optJSONArray("rules")?.let { arr ->
            List(arr.length()) { i ->
                val item = arr.get(i)
                if (item is JSONObject) {
                    ruleFromJson(item)
                } else {
                    decodeFlexibleBase64(item.toString()).unmarshall(ruleCreator::createFromParcel)
                }
            }
        }

        val settings: List<KeyValuePair>? = when (val rawSettings = root.opt("settings")) {
            is JSONObject -> importSettingsJson(rawSettings)

            is JSONArray -> List(rawSettings.length()) { i ->
                decodeFlexibleBase64(rawSettings.getString(i))
                    .unmarshall(KeyValuePair.CREATOR::createFromParcel)
            }

            null -> null

            else -> null
        }

        val usage = root.optJSONArray("usage")?.let { arr ->
            List(arr.length()) { i -> arr.getJSONObject(i).let { DailyUsage(it.getString("day"), it.getLong("rx"), it.getLong("tx")) } }
        }

        if (groups == null && profiles == null && assets == null && rules == null && settings == null) {
            error("Invalid backup file: no backup data found")
        }

        return BackupPayload(
            version = version,
            groups = groups,
            profiles = profiles,
            assets = assets,
            rules = rules,
            settings = settings,
            locked = locked,
            usage = usage,
        )
    }

    internal fun isLocalSetting(pair: KeyValuePair) = pair.key.startsWith(AutoBackup.LOCAL_KEY_PREFIX)

    suspend fun restoreBackup(
        payload: BackupPayload,
        restoreGroupsAndConfig: Boolean,
        restoreRules: Boolean,
        restoreSettings: Boolean,
    ) {
        if (DataStore.serviceState.canStop) {
            SagerNet.stopService()
        }

        if (restoreSettings && payload.settings != null) {
            // Amier: jadwal cadangan otomatis tetap milik HP ini.
            val settings = payload.settings.filterNot(::isLocalSetting) + PublicDatabase.kvPairDao.all().filter(::isLocalSetting)
            PublicDatabase.instance.runInTransaction {
                PublicDatabase.kvPairDao.reset()
                if (settings.isNotEmpty()) {
                    PublicDatabase.kvPairDao.insert(settings)
                }
            }
            Appearance.reload(broadcast = true)
        }

        if (restoreSettings && payload.usage != null) {
            SagerDatabase.dailyUsageDao.put(mergeUsage(SagerDatabase.dailyUsageDao.all(), payload.usage))
        }

        // Amier: satu transaksi, supaya kegagalan di tengah tidak menghapus server yang ada.
        SagerDatabase.instance.runInTransaction {
            if (restoreGroupsAndConfig && payload.hasGroupsAndConfig) {
                if (payload.profiles != null || payload.groups != null) {
                    SagerDatabase.proxyDao.reset()
                    SagerDatabase.groupDao.reset()
                    val groupsToInsert = payload.groups.orEmpty()
                    if (groupsToInsert.isNotEmpty()) {
                        SagerDatabase.groupDao.insert(groupsToInsert)
                    } else {
                        SagerDatabase.groupDao.createGroup(ProxyGroup(ungrouped = true))
                    }
                    val profilesToInsert = payload.profiles.orEmpty()
                    if (profilesToInsert.isNotEmpty()) {
                        SagerDatabase.proxyDao.insert(profilesToInsert)
                    }
                    // Amier: baris kunci lama tidak berlaku lagi; pulihkan yang ada di cadangan.
                    SagerDatabase.lockedProfileDao.reset()
                    // Riwayat ping milik server lama; nomor profil di cadangan bisa berarti server lain.
                    SagerDatabase.pingRowDao.reset()
                    LockedBackup.rowsFor(payload.locked, profilesToInsert.map { it.id }.toSet()).forEach {
                        SagerDatabase.lockedProfileDao.put(it.profileId, it.body, it.fingerprint)
                    }
                }
                if (payload.assets != null) {
                    SagerDatabase.assetDao.reset()
                    if (payload.assets.isNotEmpty()) {
                        SagerDatabase.assetDao.insert(payload.assets)
                    }
                }
            }

            if (restoreRules && payload.rules != null) {
                SagerDatabase.rulesDao.reset()
                if (payload.rules.isNotEmpty()) {
                    SagerDatabase.rulesDao.insert(payload.rules)
                }
            }
        }

        if (restoreGroupsAndConfig && payload.hasGroupsAndConfig) {
            // Amier: jadwal pembaruan otomatis mengikuti langganan yang baru dipulihkan.
            SubscriptionUpdater.reconfigureUpdater()
            val allGroups = SagerDatabase.groupDao.allGroups()
            val currentGroup = allGroups.firstOrNull { it.id == DataStore.selectedGroup } ?: allGroups.firstOrNull()
            if (currentGroup != null) {
                DataStore.selectedGroup = currentGroup.id
                GroupManager.postReload(currentGroup.id)
                val firstProfile = SagerDatabase.proxyDao.getByGroup(currentGroup.id).firstOrNull()
                if (SagerDatabase.proxyDao.getById(DataStore.selectedProxy) == null) {
                    DataStore.selectedProxy = firstProfile?.id ?: 0L
                }
            }
        }
    }

    // --- WebDAV Operations (matching husi-dev PROPFIND / MKCOL / PUT / GET / DELETE) ---

    /** URL folder, nama pengguna, kata sandi; null bila server belum diatur. */
    fun webDavConfig(): Triple<String, String, String>? {
        val store = DataStore.configurationStore
        val server = store.getString(Key.WEBDAV_SERVER, "").orEmpty().trim().trimEnd('/')
        if (server.isBlank()) return null
        val path = WebDavFolder.resolve(store.getString(Key.WEBDAV_PATH))
        return Triple(
            "$server/$path",
            store.getString(Key.WEBDAV_USERNAME, "").orEmpty(),
            store.getString(Key.WEBDAV_PASSWORD, "").orEmpty(),
        )
    }

    /** [url]: alamat yang akan dibuka; ditolak bila kata sandi akan terkirim tanpa enkripsi ke internet. */
    internal fun newWebDavClient(url: String): HTTPClient {
        if (WebDavFolder.leaksPassword(url)) error(app.getString(R.string.amier_webdav_http_refused))
        return newWebDavHttpClient()
    }

    private fun newWebDavHttpClient(): HTTPClient = Libcore.newHttpClient().apply {
        if (DataStore.serviceState.started) {
            trySocks5(DataStore.mixedPort)
        }
        keepAlive()
        when (DataStore.appTLSVersion) {
            "1.3" -> restrictedTLS()
            "1.2" -> modernTLS()
        }
    }

    internal fun webDavAuthHeader(user: String, pass: String): String? = if (user.isNotBlank()) {
        "Basic " + Base64.encodeToString("$user:$pass".toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
    } else {
        null
    }

    fun webDavUpload(
        dirUrl: String,
        user: String,
        pass: String,
        fileName: String,
        jsonContent: String,
    ) {
        val client = newWebDavClient(dirUrl)
        val auth = webDavAuthHeader(user, pass)
        val cleanDir = dirUrl.trimEnd('/')
        try {
            runCatching {
                val mkcolResp = client.newRequest().apply {
                    if (DataStore.allowInsecureOnRequest) allowInsecure()
                    setURL("$cleanDir/")
                    setMethod("MKCOL")
                    setUserAgent("AmierSingbox")
                    if (auth != null) setHeader("Authorization", auth)
                }.executeRaw()
                runCatching { mkcolResp.content }
            }

            val putResp = client.newRequest().apply {
                if (DataStore.allowInsecureOnRequest) allowInsecure()
                setURL("$cleanDir/$fileName")
                setMethod("PUT")
                setUserAgent("AmierSingbox")
                setHeader("Content-Type", "application/json; charset=utf-8")
                if (auth != null) setHeader("Authorization", auth)
                setContent(jsonContent.toByteArray(Charsets.UTF_8))
            }.executeRaw()
            runCatching { putResp.content }
            if (putResp.statusCode !in 200..299) error("HTTP ${putResp.status}")
        } finally {
            client.close()
        }
    }

    fun webDavListBackups(
        dirUrl: String,
        user: String,
        pass: String,
    ): List<WebDAVEntry> {
        val client = newWebDavClient(dirUrl)
        val auth = webDavAuthHeader(user, pass)
        val cleanDir = dirUrl.trimEnd('/')
        val propfindBody =
            """<?xml version="1.0" encoding="utf-8"?><d:propfind xmlns:d="DAV:"><d:prop><d:getcontentlength/><d:getlastmodified/><d:resourcetype/></d:prop></d:propfind>"""
        try {
            val resp = client.newRequest().apply {
                if (DataStore.allowInsecureOnRequest) allowInsecure()
                setURL("$cleanDir/")
                setMethod("PROPFIND")
                setUserAgent("AmierSingbox")
                setHeader("Depth", "1")
                setHeader("Content-Type", "application/xml; charset=utf-8")
                if (auth != null) setHeader("Authorization", auth)
                setContentString(propfindBody)
            }.executeRaw()
            val bodyBytes = resp.content
            if (resp.statusCode == 404) return emptyList()
            if (resp.statusCode !in 200..299 && resp.statusCode != 207) error("HTTP ${resp.status}")
            val xml = bodyBytes?.toString(Charsets.UTF_8).orEmpty()
            return parsePropfindBackups(xml)
        } finally {
            client.close()
        }
    }

    fun webDavDownload(
        dirUrl: String,
        user: String,
        pass: String,
        fileName: String,
    ): String {
        val client = newWebDavClient(dirUrl)
        val auth = webDavAuthHeader(user, pass)
        val cleanDir = dirUrl.trimEnd('/')
        try {
            val resp = client.newRequest().apply {
                if (DataStore.allowInsecureOnRequest) allowInsecure()
                setURL("$cleanDir/$fileName")
                setMethod("GET")
                setUserAgent("AmierSingbox")
                if (auth != null) setHeader("Authorization", auth)
            }.executeRaw()
            val body = Util.getStringBox(resp.contentString)
            if (resp.statusCode !in 200..299) error("HTTP ${resp.status}")
            return body
        } finally {
            client.close()
        }
    }

    fun webDavDelete(
        dirUrl: String,
        user: String,
        pass: String,
        fileName: String,
    ) {
        val client = newWebDavClient(dirUrl)
        val auth = webDavAuthHeader(user, pass)
        val cleanDir = dirUrl.trimEnd('/')
        try {
            val resp = client.newRequest().apply {
                if (DataStore.allowInsecureOnRequest) allowInsecure()
                setURL("$cleanDir/$fileName")
                setMethod("DELETE")
                setUserAgent("AmierSingbox")
                if (auth != null) setHeader("Authorization", auth)
            }.executeRaw()
            runCatching { resp.content }
            if (resp.statusCode !in 200..299 && resp.statusCode != 404) error("HTTP ${resp.status}")
        } finally {
            client.close()
        }
    }

    private fun parsePropfindBackups(xml: String): List<WebDAVEntry> {
        if (xml.isBlank()) return emptyList()
        val results = mutableListOf<WebDAVEntry>()
        val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = true }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))

        var inResponse = false
        var currentTag = ""
        var href = ""
        var size = -1L
        var lastModified = ""
        var isCollection = false

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    val local = parser.name.lowercase(Locale.US)
                    currentTag = local
                    if (local == "response") {
                        inResponse = true
                        href = ""
                        size = -1L
                        lastModified = ""
                        isCollection = false
                    } else if (inResponse && local == "collection") {
                        isCollection = true
                    }
                }

                XmlPullParser.TEXT -> {
                    if (inResponse) {
                        val text = parser.text.orEmpty().trim()
                        if (text.isNotEmpty()) {
                            when (currentTag) {
                                "href" -> href = text
                                "getcontentlength" -> size = text.toLongOrNull() ?: size
                                "getlastmodified" -> lastModified = text
                            }
                        }
                    }
                }

                XmlPullParser.END_TAG -> {
                    val local = parser.name.lowercase(Locale.US)
                    if (local == "response" && inResponse) {
                        inResponse = false
                        if (!isCollection && href.isNotBlank()) {
                            val rawName = href.trimEnd('/').substringAfterLast('/')
                            val decodedName = runCatching { URLDecoder.decode(rawName, "UTF-8") }.getOrDefault(rawName)
                            if (isBackupFileName(decodedName)) {
                                results.add(WebDAVEntry(decodedName, size, lastModified))
                            }
                        }
                    }
                    currentTag = ""
                }
            }
            event = parser.next()
        }
        return results.sortedByDescending { it.name }
    }

    // --- JSON Converters (husi-dev v3 compatible structured JSON) ---

    private fun AssetEntity.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("url", url)
        put("name", name)
        put("version", version)
        put("autoUpdateDelay", autoUpdateDelay)
        put("lastUpdated", lastUpdated)
    }

    private fun assetFromJson(o: JSONObject): AssetEntity = AssetEntity(
        id = o.optLong("id", 0L),
        url = o.optString("url", ""),
        name = o.optString("name", ""),
        version = o.optString("version", ""),
        autoUpdateDelay = o.optInt("autoUpdateDelay", 0),
        lastUpdated = o.optLong("lastUpdated", 0L),
    )

    private fun RuleEntity.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("config", config)
        put("userOrder", userOrder)
        put("enabled", enabled)
        put("domains", domains)
        put("ip", ip)
        put("port", port)
        put("sourcePort", sourcePort)
        put("network", network)
        put("source", source)
        put("protocol", protocol)
        put("ruleset", ruleset)
        put("outbound", outbound)
        put("packages", JSONArray(packages.toList()))
        put("action", action)
        put("invert", invert)
        put("ssid", ssid)
        put("bssid", bssid)
        put("clashMode", clashMode)
        put("clientType", clientType)
        put("packageNameRegex", packageNameRegex)
        put("networkType", networkType)
        put("networkIsExpensive", networkIsExpensive)
        put("networkInterfaceAddress", networkInterfaceAddress)
        put("dnsOnly", dnsOnly)
        put("overrideAddress", overrideAddress)
        put("overridePort", overridePort)
        put("tlsFragment", tlsFragment)
        put("tlsFragmentFallbackDelay", tlsFragmentFallbackDelay)
        put("tlsRecordFragment", tlsRecordFragment)
        put("tlsSpoof", tlsSpoof)
        put("tlsSpoofMethod", tlsSpoofMethod)
        put("resolveStrategy", resolveStrategy)
        put("resolveDisableCache", resolveDisableCache)
        put("resolveRewriteTTL", resolveRewriteTTL)
        put("resolveClientSubnet", resolveClientSubnet)
        put("sniffTimeout", sniffTimeout)
        put("sniffers", sniffers)
        put("customDnsConfig", customDnsConfig)
    }

    private fun ruleFromJson(o: JSONObject): RuleEntity {
        val pkgs = mutableSetOf<String>()
        o.optJSONArray("packages")?.let { arr ->
            for (i in 0 until arr.length()) pkgs.add(arr.getString(i))
        }
        return RuleEntity(
            id = o.optLong("id", 0L),
            name = o.optString("name", ""),
            config = o.optString("config", ""),
            userOrder = o.optLong("userOrder", 0L),
            enabled = o.optBoolean("enabled", false),
            domains = o.optString("domains", ""),
            ip = o.optString("ip", ""),
            port = o.optString("port", ""),
            sourcePort = o.optString("sourcePort", ""),
            network = o.optString("network", ""),
            source = o.optString("source", ""),
            protocol = o.optString("protocol", ""),
            ruleset = o.optString("ruleset", ""),
            outbound = o.optLong("outbound", 0L),
            packages = pkgs,
            action = o.optString("action", ""),
            invert = o.optBoolean("invert", false),
            ssid = o.optString("ssid", ""),
            bssid = o.optString("bssid", ""),
            clashMode = o.optString("clashMode", ""),
            clientType = o.optString("clientType", ""),
            packageNameRegex = o.optString("packageNameRegex", ""),
            networkType = o.optString("networkType", ""),
            networkIsExpensive = o.optBoolean("networkIsExpensive", false),
            networkInterfaceAddress = o.optString("networkInterfaceAddress", ""),
            dnsOnly = o.optBoolean("dnsOnly", false),
            overrideAddress = o.optString("overrideAddress", ""),
            overridePort = o.optInt("overridePort", 0),
            tlsFragment = o.optBoolean("tlsFragment", false),
            tlsFragmentFallbackDelay = o.optString("tlsFragmentFallbackDelay", ""),
            tlsRecordFragment = o.optBoolean("tlsRecordFragment", false),
            tlsSpoof = o.optString("tlsSpoof", ""),
            tlsSpoofMethod = o.optString("tlsSpoofMethod", ""),
            resolveStrategy = o.optString("resolveStrategy", ""),
            resolveDisableCache = o.optBoolean("resolveDisableCache", false),
            resolveRewriteTTL = o.optInt("resolveRewriteTTL", 0),
            resolveClientSubnet = o.optString("resolveClientSubnet", ""),
            sniffTimeout = o.optString("sniffTimeout", ""),
            sniffers = o.optString("sniffers", ""),
            customDnsConfig = o.optString("customDnsConfig", ""),
        )
    }

    @Suppress("DEPRECATION")
    private fun exportSettingsJson(pairs: List<KeyValuePair>): JSONObject = JSONObject().apply {
        pairs.forEach { kv ->
            val entry = JSONObject().put("type", kv.valueType)
            when (kv.valueType) {
                KeyValuePair.TYPE_BOOLEAN -> entry.put("value", kv.boolean ?: false)
                KeyValuePair.TYPE_FLOAT -> entry.put("value", (kv.float ?: 0f).toDouble())
                KeyValuePair.TYPE_INT, KeyValuePair.TYPE_LONG -> entry.put("value", kv.long ?: 0L)
                KeyValuePair.TYPE_STRING -> entry.put("value", kv.string.orEmpty())
                KeyValuePair.TYPE_STRING_SET -> entry.put("value", JSONArray(kv.stringSet.orEmpty().toList()))
                else -> entry.put("value", encodeUrlSafe(kv.value))
            }
            put(kv.key, entry)
        }
    }

    @Suppress("DEPRECATION")
    private fun importSettingsJson(obj: JSONObject): List<KeyValuePair> {
        val result = mutableListOf<KeyValuePair>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val raw = obj.opt(k)
            val kv = KeyValuePair(k)
            if (raw is JSONObject && raw.has("type")) {
                when (raw.optInt("type")) {
                    KeyValuePair.TYPE_BOOLEAN -> kv.put(raw.optBoolean("value", false))

                    KeyValuePair.TYPE_FLOAT -> kv.put(raw.optDouble("value", 0.0).toFloat())

                    KeyValuePair.TYPE_INT -> kv.put(raw.optInt("value", 0))

                    KeyValuePair.TYPE_LONG -> kv.put(raw.optLong("value", 0L))

                    KeyValuePair.TYPE_STRING -> kv.put(raw.optString("value", ""))

                    KeyValuePair.TYPE_STRING_SET -> {
                        val set = mutableSetOf<String>()
                        raw.optJSONArray("value")?.let { arr ->
                            for (i in 0 until arr.length()) set.add(arr.getString(i))
                        }
                        kv.put(set)
                    }

                    else -> {
                        kv.valueType = raw.optInt("type")
                        kv.value = decodeFlexibleBase64(raw.optString("value", ""))
                    }
                }
            } else {
                // Plain husi-style flat JSON values (Boolean / Number / String / Array)
                when (raw) {
                    is Boolean -> kv.put(raw)

                    is Int -> kv.put(raw.toLong())

                    is Long -> kv.put(raw)

                    is Double -> kv.put(raw.toFloat())

                    is String -> kv.put(raw)

                    is JSONArray -> {
                        val set = mutableSetOf<String>()
                        for (i in 0 until raw.length()) set.add(raw.getString(i))
                        kv.put(set)
                    }

                    null -> continue

                    else -> continue
                }
            }
            result.add(kv)
        }
        return result
    }
}
