package io.nekohasekai.sagernet.group

import android.annotation.SuppressLint
import androidx.core.net.toUri
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SubscriptionFilterMode
import io.nekohasekai.sagernet.amier.proxy.AmierAutoGroup
import io.nekohasekai.sagernet.amier.sub.SubLinks
import io.nekohasekai.sagernet.database.*
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.http.HttpBean
import io.nekohasekai.sagernet.fmt.hysteria.HysteriaBean
import io.nekohasekai.sagernet.fmt.hysteria.parseHysteria1Json
import io.nekohasekai.sagernet.fmt.shadowsocks.ShadowsocksBean
import io.nekohasekai.sagernet.fmt.shadowsocks.parseShadowsocks
import io.nekohasekai.sagernet.fmt.snell.parseClashSnell
import io.nekohasekai.sagernet.fmt.socks.SOCKSBean
import io.nekohasekai.sagernet.fmt.trojan.TrojanBean
import io.nekohasekai.sagernet.fmt.trojan_go.parseTrojanGo
import io.nekohasekai.sagernet.fmt.tuic.TuicBean
import io.nekohasekai.sagernet.fmt.v2ray.StandardV2RayBean
import io.nekohasekai.sagernet.fmt.v2ray.VMessBean
import io.nekohasekai.sagernet.fmt.v2ray.isTLS
import io.nekohasekai.sagernet.fmt.v2ray.setTLS
import io.nekohasekai.sagernet.fmt.wireguard.AmneziaWGBean
import io.nekohasekai.sagernet.fmt.wireguard.WireGuardBean
import io.nekohasekai.sagernet.fmt.wireguard.WireGuardConfDocument
import io.nekohasekai.sagernet.fmt.wireguard.WireGuardConfParser
import io.nekohasekai.sagernet.fmt.wireguard.applyAmneziaWG3Options
import io.nekohasekai.sagernet.fmt.wireguard.parseAmneziaWGJsonContainer
import io.nekohasekai.sagernet.fmt.wireguard.parseAmneziaWGToggle
import io.nekohasekai.sagernet.group.device.buildSubscriptionRequestFingerprint
import io.nekohasekai.sagernet.ktx.*
import java.io.File
import java.io.StringReader
import java.security.MessageDigest
import java.util.IdentityHashMap
import kotlinx.coroutines.CancellationException
import libcore.Libcore
import moe.matsuri.nb4a.Protocols
import moe.matsuri.nb4a.proxy.anytls.AnyTLSBean
import moe.matsuri.nb4a.proxy.config.ConfigBean
import moe.matsuri.nb4a.utils.Util
import org.ini4j.Ini
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import org.yaml.snakeyaml.TypeDescription
import org.yaml.snakeyaml.Yaml
import org.yaml.snakeyaml.error.YAMLException

internal fun mergeCurrentSubscriptionSettings(
    current: SubscriptionBean,
    updated: SubscriptionBean,
) {
    updated.link = current.link
    updated.forceResolve = current.forceResolve
    updated.deduplication = current.deduplication
    updated.updateWhenConnectedOnly = current.updateWhenConnectedOnly
    updated.customUserAgent = current.customUserAgent
    updated.autoUpdate = current.autoUpdate
    updated.autoUpdateDelay = current.autoUpdateDelay
    updated.filterMode = current.filterMode
    updated.filterRegex = current.filterRegex
    updated.serverDnsResolver = current.serverDnsResolver
    updated.hwidEnabled = current.hwidEnabled
    updated.spoofApp = current.spoofApp
    updated.hwid = current.hwid
    updated.spoofDevice = current.spoofDevice
    updated.devicePresetId = current.devicePresetId
    updated.deviceHeaders = current.deviceHeaders
}

@Suppress("EXPERIMENTAL_API_USAGE")
object RawUpdater : GroupUpdater() {

    override suspend fun doUpdate(
        proxyGroup: ProxyGroup,
        subscription: SubscriptionBean,
        userInterface: GroupManager.Interface?,
        byUser: Boolean,
    ) {
        val parsedLinks = SubLinks.parse(subscription.link)
        val links = parsedLinks.map { it.url }
        // Awalan nama dipasang setelah penyaringan, supaya saringan nama tetap membaca nama asli.
        val prefixOf = IdentityHashMap<AbstractBean, String>()
        var proxies: List<AbstractBean>
        val failed = ArrayList<String>()
        // Ada link gagal yang isi terakhirnya tidak tersimpan: akunnya tidak dikenali, jadi jangan hapus apa pun.
        var incomplete = false
        if (links.size <= 1) {
            val fetched = fetchLink(subscription, links.firstOrNull() ?: subscription.link)
            proxies = fetched.proxies
            fetched.userinfo?.let { subscription.subscriptionUserinfo = it }
            applyRemoteName(proxyGroup, fetched.title)
        } else {
            val fetched = links.map { link ->
                try {
                    fetchLink(subscription, link).also {
                        // Server hidup tetapi tidak mengirim akun, misalnya langganan habis.
                        if (it.proxies.isEmpty()) error(app.getString(R.string.no_proxies_found))
                        saveLastContent(link, it)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    failed.add(SubLinks.label(link))
                    Logs.w("Subscription link ${SubLinks.label(link)}: ${e.javaClass.simpleName}")
                    readLastContent(link).also { if (it == null) incomplete = true }
                }
            }
            if (failed.size == links.size) {
                error(app.getString(R.string.amier_sub_links_all_failed, failed.joinToString()))
            }
            SubLinks.prefixes(parsedLinks).zip(fetched).forEach { (prefix, link) ->
                if (prefix.isNotEmpty()) link?.proxies?.forEach { prefixOf[it] = prefix }
            }
            proxies = fetched.filterNotNull().flatMap { it.proxies }
            subscription.subscriptionUserinfo = SubLinks.nearest(fetched.mapNotNull { it?.userinfo })
            applyRemoteName(proxyGroup, fetched.firstNotNullOfOrNull { it?.title?.takeIf(String::isNotBlank) }.orEmpty())
        }

        if (subscription.forceResolve) forceResolve(proxies, proxyGroup.id)

        val filterMode = subscription.filterMode ?: SubscriptionFilterMode.DISABLED
        val filterRegex = subscription.filterRegex ?: ""
        if (filterMode != SubscriptionFilterMode.DISABLED && filterRegex.isNotBlank()) {
            val regex = filterRegex.toRegex()
            proxies = when (filterMode) {
                SubscriptionFilterMode.INCLUDE -> proxies.filter { regex.containsMatchIn(it.displayName()) }
                SubscriptionFilterMode.EXCLUDE -> proxies.filterNot { regex.containsMatchIn(it.displayName()) }
                else -> proxies
            }
            Logs.d("After filter (mode=$filterMode): ${proxies.size}")
        }

        val exists = SagerDatabase.proxyDao.getByGroup(proxyGroup.id)
        val duplicate = ArrayList<String>()
        if (subscription.deduplication) {
            Logs.d("Before deduplication: ${proxies.size}")
            val uniqueProxies = LinkedHashSet<Protocols.Deduplication>()
            val uniqueNames = HashMap<Protocols.Deduplication, String>()
            for (_proxy in proxies) {
                val proxy = Protocols.Deduplication(_proxy, _proxy.javaClass.toString())
                if (!uniqueProxies.add(proxy)) {
                    val index = uniqueProxies.indexOf(proxy)
                    if (uniqueNames.containsKey(proxy)) {
                        val name = uniqueNames[proxy]!!.replace(" ($index)", "")
                        if (name.isNotBlank()) {
                            duplicate.add("$name ($index)")
                            uniqueNames[proxy] = ""
                        }
                    }
                    duplicate.add(_proxy.displayName() + " ($index)")
                } else {
                    uniqueNames[proxy] = _proxy.displayName()
                }
            }
            uniqueProxies.retainAll(uniqueNames.keys)
            proxies = uniqueProxies.toList().map { it.bean }
        }

        if (proxies.isEmpty()) {
            error(app.getString(R.string.no_proxies_found))
        }

        Logs.d("New profiles: ${proxies.size}")

        for (proxy in proxies) prefixOf[proxy]?.let { proxy.name = "$it ${proxy.displayName()}" }

        val nameMap = SubLinks.keys(proxies.map { it.displayName() }).zip(proxies).toMap()

        Logs.d("Unique profiles: ${nameMap.size}")

        val matched = SubLinks.match(
            exists.map { SubLinks.Account(it.displayName(), contentKey(it.requireBean())) },
            proxies.map { SubLinks.Account(it.displayName(), contentKey(it)) },
            byName = !incomplete,
        )
        val toReplace = nameMap.keys.withIndex().mapNotNull { (i, name) -> matched[i]?.let { name to exists[it] } }.toMap()
        val kept = matched.values.toSet()
        val toDelete = if (incomplete) emptyList() else exists.filterIndexed { i, _ -> i !in kept }

        Logs.d("toDelete profiles: ${toDelete.size}")
        Logs.d("toReplace profiles: ${toReplace.size}")

        val toUpdate = ArrayList<ProxyEntity>()
        val added = mutableListOf<String>()
        val updated = mutableMapOf<String, String>()
        val deleted = toDelete.map { it.displayName() }

        var userOrder = 1L
        var changed = toDelete.size
        // Akun yang isinya berubah, bukan hanya berganti nama.
        val changedIds = HashSet<Long>()
        for ((name, bean) in nameMap.entries) {
            if (toReplace.contains(name)) {
                val entity = toReplace[name]!!
                val existsBean = entity.requireBean()
                // 更新订阅，保留自定义覆写设置
                bean.customOutboundJson = existsBean.customOutboundJson
                bean.customConfigJson = existsBean.customConfigJson
                when {
                    existsBean != bean || existsBean.displayName() != bean.displayName() -> {
                        changed++
                        val oldName = existsBean.displayName()
                        if (existsBean != bean) changedIds.add(entity.id)
                        entity.putBean(bean)
                        entity.userOrder = userOrder
                        toUpdate.add(entity)
                        updated[oldName] = bean.displayName()

                        Logs.d("Updated profile: $name")
                    }

                    entity.userOrder != userOrder -> {
                        entity.putBean(bean)
                        toUpdate.add(entity)
                        entity.userOrder = userOrder

                        Logs.d("Reordered profile: $name")
                    }

                    else -> {
                        Logs.d("Ignored profile: $name")
                    }
                }
            } else {
                changed++
                SagerDatabase.proxyDao.addProxy(
                    ProxyEntity(
                        groupId = proxyGroup.id,
                        userOrder = userOrder,
                    ).apply {
                        putBean(bean)
                    },
                )
                added.add(bean.displayName())
                Logs.d("Inserted profile: $name")
            }
            userOrder++
        }

        SagerDatabase.proxyDao.updateProxy(toUpdate).also {
            Logs.d("Updated profiles: $it")
        }

        SagerDatabase.proxyDao.deleteProxy(toDelete).also {
            Logs.d("Deleted profiles: $it")
        }

        val existCount = SagerDatabase.proxyDao.countByGroup(proxyGroup.id).toInt()

        if (existCount != proxies.size) {
            Logs.e("Exist profiles: $existCount, new profiles: ${proxies.size}")
        }

        subscription.lastUpdated = (System.currentTimeMillis() / 1000).toInt()
        SagerDatabase.groupDao.getById(proxyGroup.id)?.subscription?.let { currentSub ->
            mergeCurrentSubscriptionSettings(currentSub, subscription)
        }
        SagerDatabase.groupDao.updateGroup(proxyGroup)
        pruneLastContent()
        AmierAutoGroup.onSubscriptionUpdated(proxyGroup.id, changedIds, added.isNotEmpty() || toDelete.isNotEmpty())
        io.nekohasekai.sagernet.amier.usage.ExpiryReminder.check()
        finishUpdate(proxyGroup)

        userInterface?.onUpdateSuccess(
            proxyGroup,
            changed,
            added,
            updated,
            deleted,
            duplicate,
            byUser,
        )
        if (byUser && failed.isNotEmpty()) {
            userInterface?.alert(app.getString(R.string.amier_sub_links_some_failed, failed.joinToString("\n")))
        }
    }

    private class FetchedLink(val content: String, val proxies: List<AbstractBean>, val userinfo: String?, val title: String)

    /** Ambil dan baca satu link langganan. */
    @SuppressLint("Recycle")
    private suspend fun fetchLink(subscription: SubscriptionBean, link: String): FetchedLink {
        if (link.startsWith("content://")) {
            val contentText = app.contentResolver.openInputStream(link.toUri())
                ?.bufferedReader()
                ?.readText()

            val proxies = contentText?.let { parseRaw(contentText) }
                ?: error(app.getString(R.string.no_proxies_found_in_subscription))
            return FetchedLink(contentText, proxies, null, "")
        }
        val client = Libcore.newHttpClient().apply {
            trySocks5(DataStore.mixedPort)
            tryH3Direct()
            keepAlive()
            when (DataStore.appTLSVersion) {
                "1.3" -> restrictedTLS()
                "1.2" -> modernTLS()
            }
        }
        try {
            val response = client.newRequest().apply {
                if (DataStore.allowInsecureOnRequest) {
                    allowInsecure()
                }
                setURL(link)
                val fingerprint = buildSubscriptionRequestFingerprint(subscription, USER_AGENT)
                setUserAgent(fingerprint.userAgent)
                for ((name, value) in fingerprint.headers) {
                    setHeader(name, value)
                }
            }.execute()
            if (Util.getStringBox(response.getHeader("x-hwid-not-supported")).equals("true", ignoreCase = true)) {
                error(app.getString(R.string.hwid_not_supported))
            }
            if (Util.getStringBox(response.getHeader("x-hwid-max-devices-reached")).equals("true", ignoreCase = true) ||
                Util.getStringBox(response.getHeader("x-hwid-limit")).equals("true", ignoreCase = true)
            ) {
                error(app.getString(R.string.hwid_max_devices_reached))
            }
            val content = Util.getStringBox(response.contentString)
            val proxies = parseRaw(content)
                ?: error(app.getString(R.string.no_proxies_found))

            var userinfo = Util.getStringBox(response.getHeader("Subscription-Userinfo"))
            if (userinfo.isBlank()) {
                findBodyHeader(content, "subscription-userinfo")?.let { userinfo = it }
            }
            var title = parseBodyProfileTitle(content)
            if (title.isBlank()) {
                title = runCatching { Util.decodeFilename(Util.getStringBox(response.getHeader("content-disposition"))) }.getOrDefault("")
            }
            return FetchedLink(content, proxies, userinfo, title)
        } finally {
            client.close()
        }
    }

    /** Penanda isi akun tanpa nama dan tanpa setelan khusus buatan pengguna. */
    private fun contentKey(bean: AbstractBean): Any {
        val outbound = bean.customOutboundJson
        val config = bean.customConfigJson
        bean.customOutboundJson = ""
        bean.customConfigJson = ""
        return listOf(bean.javaClass, bean.serverAddress, bean.serverPort, bean.hashCode()).also {
            bean.customOutboundJson = outbound
            bean.customConfigJson = config
        }
    }

    // 修改默认名字
    private fun applyRemoteName(proxyGroup: ProxyGroup, remoteName: String) {
        if (proxyGroup.name?.startsWith("Subscription #") == true && remoteName.isNotBlank()) {
            proxyGroup.name = remoteName
        }
    }

    // Isi terakhir tiap link, supaya akun dari link yang sedang gagal tetap ada dengan nama yang sama.
    private val lastContentDir get() = File(app.noBackupFilesDir, "langganan")

    private fun lastContentFile(link: String) = File(
        lastContentDir,
        MessageDigest.getInstance("SHA-256").digest(link.toByteArray()).joinToString("") { "%02x".format(it) },
    )

    private fun saveLastContent(link: String, fetched: FetchedLink) {
        runCatching {
            lastContentDir.mkdirs()
            lastContentFile(link).writeText(SubLinks.pack(fetched.userinfo.orEmpty(), fetched.content))
        }.onFailure { Logs.w("Save subscription content: ${it.javaClass.simpleName}") }
    }

    private suspend fun readLastContent(link: String): FetchedLink? {
        val file = lastContentFile(link)
        if (!file.isFile) return null
        return try {
            val (userinfo, content) = SubLinks.unpack(file.readText())
            parseRaw(content)?.let { FetchedLink(content, it, userinfo, "") }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Pesan galat bisa memuat isi langganan.
            Logs.w("Saved subscription content: ${e.javaClass.simpleName}")
            null
        }
    }

    /** Buang isi tersimpan milik link yang sudah tidak dipakai grup mana pun. */
    suspend fun pruneLastContent() {
        val files = lastContentDir.listFiles()?.takeIf { it.isNotEmpty() } ?: return
        val used = SagerDatabase.groupDao.subscriptions()
            .flatMap { SubLinks.split(it.subscription?.link) }
            .mapTo(HashSet()) { lastContentFile(it).name }
        files.filter { it.name !in used }.forEach { it.delete() }
    }

    fun findBodyHeader(content: String, name: String): String? = Regex("(?m)^\\s*#$name:\\s*(.+)$", RegexOption.IGNORE_CASE).find(content)?.groupValues?.get(1)?.trim()

    fun parseBodyProfileTitle(content: String): String {
        var title = findBodyHeader(content, "profile-title") ?: ""
        if (title.startsWith("base64:")) {
            title = runCatching {
                title.removePrefix("base64:").trim().decodeBase64UrlSafe()
            }.getOrDefault("").trim()
        }
        return title
    }

    @Suppress("UNCHECKED_CAST")
    suspend fun parseRaw(text: String, fileName: String = ""): List<AbstractBean>? {
        val proxies = mutableListOf<AbstractBean>()

        if (text.contains("proxies:")) {
            // clash & meta

            try {
                val yaml = Yaml().apply {
                    addTypeDescription(TypeDescription(String::class.java, "str"))
                }.loadAs(text, Map::class.java)

                val globalClientFingerprint = yaml["global-client-fingerprint"]?.toString() ?: ""

                for (proxy in (
                    yaml["proxies"] as? (List<Map<String, Any?>>) ?: error(
                        app.getString(R.string.no_proxies_found_in_file),
                    )
                    )) {
                    // Note: YAML numbers parsed as "Long"

                    when (proxy["type"] as String) {
                        "socks5" -> {
                            proxies.add(
                                SOCKSBean().apply {
                                    serverAddress = proxy["server"] as String
                                    serverPort = proxy["port"].toString().toInt()
                                    username = proxy["username"]?.toString()
                                    password = proxy["password"]?.toString()
                                    name = proxy["name"]?.toString()
                                },
                            )
                        }

                        "http" -> {
                            proxies.add(
                                HttpBean().apply {
                                    serverAddress = proxy["server"] as String
                                    serverPort = proxy["port"].toString().toInt()
                                    username = proxy["username"]?.toString()
                                    password = proxy["password"]?.toString()
                                    setTLS(proxy["tls"]?.toString() == "true")
                                    sni = proxy["sni"]?.toString()
                                    name = proxy["name"]?.toString()
                                    allowInsecure = proxy["skip-cert-verify"]?.toString() == "true"
                                },
                            )
                        }

                        "ss" -> {
                            val ssPlugin = mutableListOf<String>()
                            if (proxy.contains("plugin")) {
                                val opts = proxy["plugin-opts"] as Map<String, Any?>
                                when (proxy["plugin"]) {
                                    "obfs" -> {
                                        ssPlugin.apply {
                                            add("obfs-local")
                                            add("obfs=" + (opts["mode"]?.toString() ?: ""))
                                            add("obfs-host=" + (opts["host"]?.toString() ?: ""))
                                        }
                                    }

                                    "v2ray-plugin" -> {
                                        ssPlugin.apply {
                                            add("v2ray-plugin")
                                            add("mode=" + (opts["mode"]?.toString() ?: ""))
                                            if (opts["mode"]?.toString() == "true") add("tls")
                                            add("host=" + (opts["host"]?.toString() ?: ""))
                                            add("path=" + (opts["path"]?.toString() ?: ""))
                                            if (opts["mux"]?.toString() == "true") add("mux=8")
                                        }
                                    }
                                }
                            }
                            proxies.add(
                                ShadowsocksBean().apply {
                                    serverAddress = proxy["server"] as String
                                    serverPort = proxy["port"].toString().toInt()
                                    password = proxy["password"]?.toString()
                                    method = clashCipher(proxy["cipher"] as String)
                                    plugin = ssPlugin.joinToString(";")
                                    name = proxy["name"]?.toString()
                                },
                            )
                        }

                        "vmess", "vless", "trojan" -> {
                            val bean = when (proxy["type"] as String) {
                                "vmess" -> VMessBean()

                                "vless" -> VMessBean().apply {
                                    alterId = -1 // make it VLESS
                                    packetEncoding = 2 // clash meta default XUDP
                                }

                                "trojan" -> TrojanBean().apply {
                                    security = "tls"
                                }

                                else -> error("impossible")
                            }

                            bean.serverAddress = proxy["server"]?.toString() ?: continue
                            bean.serverPort = proxy["port"]?.toString()?.toIntOrNull() ?: continue

                            for (opt in proxy) {
                                when (opt.key) {
                                    "name" -> bean.name = opt.value?.toString()

                                    "password" -> if (bean is TrojanBean) {
                                        bean.password =
                                            opt.value?.toString()
                                    }

                                    "uuid" -> if (bean is VMessBean) {
                                        bean.uuid =
                                            opt.value?.toString()
                                    }

                                    "alterId" -> if (bean is VMessBean && !bean.isVLESS) {
                                        bean.alterId =
                                            opt.value?.toString()?.toIntOrNull()
                                    }

                                    "cipher" -> if (bean is VMessBean && !bean.isVLESS) {
                                        bean.encryption =
                                            (opt.value as? String)
                                    }

                                    "flow" -> if (bean is VMessBean && bean.isVLESS) {
                                        (opt.value as? String)?.let {
                                            if (it.contains("xtls-rprx-vision")) {
                                                bean.encryption = "xtls-rprx-vision"
                                            }
                                        }
                                    }

                                    "packet-encoding" -> if (bean is VMessBean) {
                                        bean.packetEncoding = when ((opt.value as? String)) {
                                            "packetaddr" -> 1
                                            "xudp" -> 2
                                            else -> 0
                                        }
                                    }

                                    "tls" -> if (bean is VMessBean) {
                                        bean.security =
                                            if (opt.value as? Boolean == true) "tls" else ""
                                    }

                                    "servername", "sni" -> bean.sni = opt.value?.toString()

                                    "alpn" ->
                                        bean.alpn =
                                            (opt.value as? List<Any>)?.joinToString("\n")

                                    "skip-cert-verify" ->
                                        bean.allowInsecure =
                                            opt.value as? Boolean == true

                                    "client-fingerprint" ->
                                        bean.utlsFingerprint =
                                            opt.value as String

                                    "reality-opts" -> (opt.value as? Map<String, Any?>)?.also {
                                        for (realityOpt in it) {
                                            bean.security = "tls"

                                            when (realityOpt.key) {
                                                "public-key" ->
                                                    bean.realityPubKey =
                                                        realityOpt.value?.toString()

                                                "short-id" ->
                                                    bean.realityShortId =
                                                        realityOpt.value?.toString()
                                            }
                                        }
                                    }

                                    "network" -> {
                                        when (opt.value) {
                                            "h2", "http" -> bean.type = "http"
                                            "ws", "grpc" -> bean.type = opt.value as String
                                        }
                                    }

                                    "ws-opts" -> (opt.value as? Map<String, Any?>)?.also {
                                        for (wsOpt in it) {
                                            when (wsOpt.key) {
                                                "headers" -> (wsOpt.value as? Map<Any, Any?>)?.forEach { (key, value) ->
                                                    when (key.toString().lowercase()) {
                                                        "host" -> {
                                                            bean.host = value?.toString()
                                                        }
                                                    }
                                                }

                                                "path" -> {
                                                    bean.path = wsOpt.value?.toString()
                                                }

                                                "max-early-data" -> {
                                                    bean.wsMaxEarlyData =
                                                        wsOpt.value?.toString()?.toIntOrNull()
                                                }

                                                "early-data-header-name" -> {
                                                    bean.earlyDataHeaderName =
                                                        wsOpt.value?.toString()
                                                }

                                                "v2ray-http-upgrade" -> {
                                                    if (wsOpt.value as? Boolean == true) {
                                                        bean.type = "httpupgrade"
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    "h2-opts" -> (opt.value as? Map<String, Any?>)?.also {
                                        for (h2Opt in it) {
                                            when (h2Opt.key) {
                                                "host" ->
                                                    bean.host =
                                                        (h2Opt.value as? List<Any>)?.joinToString("\n")

                                                "path" -> bean.path = h2Opt.value?.toString()
                                            }
                                        }
                                    }

                                    "http-opts" -> (opt.value as? Map<String, Any?>)?.also {
                                        for (httpOpt in it) {
                                            when (httpOpt.key) {
                                                "path" ->
                                                    bean.path =
                                                        (httpOpt.value as? List<Any>)?.joinToString("\n")

                                                "headers" -> {
                                                    (httpOpt.value as? Map<Any, List<Any>>)?.forEach { (key, value) ->
                                                        when (key.toString().lowercase()) {
                                                            "host" -> {
                                                                bean.host = value.joinToString("\n")
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    "grpc-opts" -> (opt.value as? Map<String, Any?>)?.also {
                                        for (grpcOpt in it) {
                                            when (grpcOpt.key) {
                                                "grpc-service-name" ->
                                                    bean.path =
                                                        grpcOpt.value?.toString()
                                            }
                                        }
                                    }

                                    "smux" -> (opt.value as? Map<String, Any?>)?.also {
                                        for (smuxOpt in it) {
                                            when (smuxOpt.key) {
                                                "enabled" ->
                                                    bean.enableMux =
                                                        smuxOpt.value.toString() == "true"

                                                "max-streams" ->
                                                    bean.muxConcurrency =
                                                        smuxOpt.value.toString().toInt()

                                                "padding" ->
                                                    bean.muxPadding =
                                                        smuxOpt.value.toString() == "true"
                                            }
                                        }
                                    }

                                    "ech-opts" -> (opt.value as? Map<String, Any?>)?.also {
                                        for (echOpt in it) {
                                            when (echOpt.key) {
                                                "enable" ->
                                                    bean.enableECH =
                                                        echOpt.value.toString() == "true"

                                                "config" ->
                                                    bean.echConfig =
                                                        echOpt.value?.toString()
                                            }
                                        }
                                    }
                                }
                            }
                            proxies.add(bean)
                        }

                        "anytls" -> {
                            val bean = AnyTLSBean()
                            for (opt in proxy) {
                                if (opt.value == null) continue
                                when (opt.key.replace("_", "-")) {
                                    "name" -> bean.name = opt.value.toString()

                                    "server" -> bean.serverAddress = opt.value as String

                                    "port" -> bean.serverPort = opt.value.toString().toInt()

                                    "password" -> bean.password = opt.value.toString()

                                    "client-fingerprint" ->
                                        bean.utlsFingerprint =
                                            opt.value as String

                                    "sni" -> bean.sni = opt.value.toString()

                                    "skip-cert-verify" ->
                                        bean.allowInsecure =
                                            opt.value.toString() == "true"

                                    "alpn" -> {
                                        val alpn = (opt.value as? (List<String>))
                                        bean.alpn = alpn?.joinToString("\n")
                                    }

                                    "reality-pub-key", "public-key" ->
                                        bean.realityPubKey =
                                            opt.value.toString()

                                    "reality-short-id", "short-id" ->
                                        bean.realityShortId =
                                            opt.value.toString()
                                }
                            }
                            proxies.add(bean)
                        }

                        "wireguard" -> {
                            val peers = proxy["peers"] as? List<Map<String, Any?>>
                            val configToUse = peers?.firstOrNull() ?: proxy
                            val merged = LinkedHashMap<String, Any?>().apply {
                                putAll(proxy)
                                putAll(configToUse)
                            }

                            @Suppress("UNCHECKED_CAST")
                            val awgOptions = (
                                proxy["amnezia-wg-option"] ?: configToUse["amnezia-wg-option"]
                                    ?: proxy["amnezia_wg_option"] ?: configToUse["amnezia_wg_option"]
                                ) as? Map<String, Any?>
                            val keepaliveStr = (
                                merged["persistent-keepalive"] ?: merged["persistent_keepalive"]
                                    ?: merged["persistent-keepalive-interval"] ?: merged["persistent_keepalive_interval"]
                                )
                                ?.toString().orEmpty()
                            val isAwg = awgOptions != null || keepaliveStr.contains('-')

                            if (isAwg) {
                                val bean = AmneziaWGBean().applyDefaultValues().apply {
                                    name = proxy["name"].toString()
                                    for ((key, value) in merged) {
                                        if (value == null) continue
                                        when (key.replace("_", "-")) {
                                            "server" -> serverAddress = value.toString()

                                            "port" -> serverPort = value.toString().toIntOrNull() ?: 0

                                            "mtu" -> mtu = value.toString().toIntOrNull() ?: 1280

                                            "ip" -> {
                                                val ipValue = value.toString()
                                                localAddress = if (!ipValue.contains("/")) "$ipValue/32" else ipValue
                                            }

                                            "ipv6" -> {
                                                val ipv6Value = value.toString()
                                                val processedIPv6Value = if (!ipv6Value.contains("/")) "$ipv6Value/128" else ipv6Value
                                                localAddress = if (localAddress.isNullOrEmpty()) processedIPv6Value else "$localAddress\n$processedIPv6Value"
                                            }

                                            "private-key" -> privateKey = value.toString()

                                            "public-key" -> peerPublicKey = value.toString()

                                            "pre-shared-key", "preshared-key" -> peerPreSharedKey = value.toString()

                                            "persistent-keepalive", "persistent-keepalive-interval" -> peerPersistentKeepalive = value.toString()

                                            "reserved" -> {
                                                reserved = when (value) {
                                                    is List<*> -> value.joinToString(",") { it.toString().trim() }
                                                    else -> value.toString().replace("[\\[\\] ]".toRegex(), "")
                                                }
                                            }
                                        }
                                    }
                                    awgOptions?.forEach { (k, v) ->
                                        if (v == null) return@forEach
                                        val str = v.toString()
                                        when (k.replace("_", "-").lowercase()) {
                                            "jc" -> str.toIntOrNull()?.let { jc = it }
                                            "jmin" -> str.toIntOrNull()?.let { jmin = it }
                                            "jmax" -> str.toIntOrNull()?.let { jmax = it }
                                            "s1" -> str.toIntOrNull()?.let { s1 = it }
                                            "s2" -> str.toIntOrNull()?.let { s2 = it }
                                            "s3" -> str.toIntOrNull()?.let { s3 = it }
                                            "s4" -> str.toIntOrNull()?.let { s4 = it }
                                            "h1" -> h1 = str
                                            "h2" -> h2 = str
                                            "h3" -> h3 = str
                                            "h4" -> h4 = str
                                            "i1" -> i1 = str
                                            "i2" -> i2 = str
                                            "i3" -> i3 = str
                                            "i4" -> i4 = str
                                            "i5" -> i5 = str
                                            "header-protection-key" -> headerProtectionKey = str
                                            "content-padding-addition" -> contentPaddingAddition = str
                                            "rekey-after-time" -> rekeyAfterTime = str
                                            "rekey-timeout" -> rekeyTimeout = str
                                            "reject-after-time" -> rejectAfterTime = str
                                            "keepalive-timeout" -> keepaliveTimeout = str
                                            "max-handshake-attempts" -> maxHandshakeAttempts = str
                                            "random-trailers" -> parseAmneziaWGToggle(str)?.let { randomTrailers = it }
                                            "disable-cookies" -> parseAmneziaWGToggle(str)?.let { disableCookies = it }
                                        }
                                    }
                                }
                                proxies.add(bean)
                            } else {
                                val bean = WireGuardBean().apply {
                                    name = proxy["name"].toString()

                                    for ((key, value) in configToUse) {
                                        when (key.replace("_", "-")) {
                                            "server" -> serverAddress = value.toString()

                                            "port" -> serverPort = value.toString().toIntOrNull() ?: 0

                                            "mtu" -> mtu = value.toString().toIntOrNull() ?: 0

                                            "ip" -> {
                                                val ipValue = value.toString()
                                                localAddress = if (!ipValue.contains("/")) {
                                                    "$ipValue/32"
                                                } else {
                                                    ipValue
                                                }
                                            }

                                            "ipv6" -> {
                                                val ipv6Value = value.toString()
                                                val processedIPv6Value = if (!ipv6Value.contains("/")) {
                                                    "$ipv6Value/128"
                                                } else {
                                                    ipv6Value
                                                }
                                                if (localAddress.isNullOrEmpty()) {
                                                    localAddress = processedIPv6Value
                                                } else {
                                                    localAddress += "\n$processedIPv6Value"
                                                }
                                            }

                                            "private-key" -> privateKey = value.toString()

                                            "public-key" -> peerPublicKey = value.toString()

                                            "pre-shared-key", "preshared-key" -> peerPreSharedKey = value.toString()

                                            "reserved" -> {
                                                val reservedValue = value
                                                when (reservedValue) {
                                                    is List<*> -> {
                                                        if (reservedValue.size == 1) {
                                                            reserved = reservedValue[0].toString().replace("[\\[\\] ]".toRegex(), "")
                                                        } else {
                                                            reserved = reservedValue.joinToString("\n") { it.toString() }
                                                        }
                                                    }

                                                    else -> {
                                                        reserved = reservedValue.toString().replace("[\\[\\] ]".toRegex(), "")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                proxies.add(bean)
                            }
                        }

                        "hysteria" -> {
                            val bean = HysteriaBean()
                            bean.protocolVersion = 1
                            var hopPorts = ""
                            for (opt in proxy) {
                                if (opt.value == null) continue
                                when (opt.key.replace("_", "-")) {
                                    "name" -> bean.name = opt.value.toString()

                                    "server" -> bean.serverAddress = opt.value as String

                                    "port" -> bean.serverPorts = opt.value.toString()

                                    "ports" -> hopPorts = opt.value.toString()

                                    "obfs" -> bean.obfuscation = opt.value.toString()

                                    "auth-str" -> {
                                        bean.authPayloadType = HysteriaBean.TYPE_STRING
                                        bean.authPayload = opt.value.toString()
                                    }

                                    "sni" -> bean.sni = opt.value.toString()

                                    "skip-cert-verify" ->
                                        bean.allowInsecure =
                                            opt.value.toString() == "true"

                                    "up" ->
                                        bean.uploadMbps =
                                            opt.value.toString().substringBefore(" ").toIntOrNull()
                                                ?: 100

                                    "down" ->
                                        bean.downloadMbps =
                                            opt.value.toString().substringBefore(" ").toIntOrNull()
                                                ?: 100

                                    "recv-window-conn" ->
                                        bean.connectionReceiveWindow =
                                            opt.value.toString().toIntOrNull() ?: 0

                                    "recv-window" ->
                                        bean.streamReceiveWindow =
                                            opt.value.toString().toIntOrNull() ?: 0

                                    "disable-mtu-discovery" ->
                                        bean.disableMtuDiscovery =
                                            opt.value.toString() == "true" || opt.value.toString() == "1"

                                    "alpn" -> {
                                        val alpn = (opt.value as? (List<String>))
                                        bean.alpn = alpn?.joinToString("\n") ?: "h3"
                                    }
                                }
                            }
                            if (hopPorts.isNotBlank()) {
                                bean.serverPorts = hopPorts
                            }
                            proxies.add(bean)
                        }

                        "hysteria2" -> {
                            val bean = HysteriaBean()
                            bean.protocolVersion = 2
                            var hopPorts = ""
                            for (opt in proxy) {
                                if (opt.value == null) continue
                                when (opt.key.replace("_", "-")) {
                                    "name" -> bean.name = opt.value.toString()

                                    "server" -> bean.serverAddress = opt.value as String

                                    "port" -> bean.serverPorts = opt.value.toString()

                                    "ports" -> hopPorts = opt.value.toString()

                                    "obfs-password" -> bean.obfuscation = opt.value.toString()

                                    "password" -> bean.authPayload = opt.value.toString()

                                    "sni" -> bean.sni = opt.value.toString()

                                    "skip-cert-verify" ->
                                        bean.allowInsecure =
                                            opt.value.toString() == "true"

                                    "up" ->
                                        bean.uploadMbps =
                                            opt.value.toString().substringBefore(" ").toIntOrNull() ?: 0

                                    "down" ->
                                        bean.downloadMbps =
                                            opt.value.toString().substringBefore(" ").toIntOrNull() ?: 0
                                }
                            }
                            if (hopPorts.isNotBlank()) {
                                bean.serverPorts = hopPorts
                            }
                            proxies.add(bean)
                        }

                        "tuic" -> {
                            val bean = TuicBean()
                            var ip = ""
                            for (opt in proxy) {
                                if (opt.value == null) continue
                                when (opt.key.replace("_", "-")) {
                                    "name" -> bean.name = opt.value.toString()

                                    "server" -> bean.serverAddress = opt.value.toString()

                                    "ip" -> ip = opt.value.toString()

                                    "port" -> bean.serverPort = opt.value.toString().toInt()

                                    "token" -> {
                                        bean.protocolVersion = 4
                                        bean.token = opt.value.toString()
                                    }

                                    "uuid" -> bean.uuid = opt.value.toString()

                                    "password" -> bean.token = opt.value.toString()

                                    "skip-cert-verify" ->
                                        bean.allowInsecure =
                                            opt.value.toString() == "true"

                                    "disable-sni" ->
                                        bean.disableSNI =
                                            opt.value.toString() == "true"

                                    "reduce-rtt" ->
                                        bean.reduceRTT =
                                            opt.value.toString() == "true"

                                    "sni" -> bean.sni = opt.value.toString()

                                    "alpn" -> {
                                        val alpn = (opt.value as? (List<String>))
                                        bean.alpn = alpn?.joinToString("\n")
                                    }

                                    "congestion-controller" ->
                                        bean.congestionController =
                                            opt.value.toString()

                                    "udp-relay-mode" -> bean.udpRelayMode = opt.value.toString()
                                }
                            }
                            if (ip.isNotBlank()) {
                                bean.serverAddress = ip
                                if (bean.sni.isNullOrBlank() && !bean.serverAddress.isNullOrBlank() && !bean.serverAddress.isIpAddress()) {
                                    bean.sni = bean.serverAddress
                                }
                            }
                            proxies.add(bean)
                        }

                        "snell" -> {
                            val bean = parseClashSnell(proxy)
                            proxies.add(bean)
                        }
                    }
                }

                // Fix ent
                proxies.forEach {
                    it.initializeDefaultValues()
                    if (it is StandardV2RayBean) {
                        // 1. SNI
                        if (it.isTLS() && it.sni.isNullOrBlank() && !it.host.isNullOrBlank() && !it.host.isIpAddress()) {
                            it.sni = it.host
                        }
                        // 2. globalClientFingerprint
                        if (!it.realityPubKey.isNullOrBlank() && it.utlsFingerprint.isNullOrBlank()) {
                            it.utlsFingerprint = globalClientFingerprint
                            if (it.utlsFingerprint.isNullOrBlank()) it.utlsFingerprint = "chrome"
                        }
                    }
                }
                return proxies
            } catch (e: YAMLException) {
                Logs.parseError(e)
            }
        } else if (WireGuardConfParser.looksLikeWireGuardConf(text)) {
            // wireguard / amneziawg
            try {
                val document = WireGuardConfParser.parse(text)
                val parsed = if (document.isAmneziaWG) parseAmneziaWG(document) else parseWireGuard(document)
                proxies.addAll(
                    parsed.map {
                        if (fileName.isNotBlank()) it.name = fileName.removeSuffix(".conf")
                        it
                    },
                )
                return proxies
            } catch (e: Exception) {
                Logs.parseError(e)
            }
        }

        try {
            val json = JSONTokener(text).nextValue()
            return parseJSON(json)
        } catch (ignored: Exception) {
        }

        try {
            return parseProxies(text.linesNoComments().joinToString("\n").decodeBase64UrlSafe(), allowLocked = false)
                .takeIf { it.isNotEmpty() }
                ?: error("Not found")
        } catch (e: Exception) {
            Logs.parseError(e)
        }

        try {
            return parseProxies(text, allowLocked = false).takeIf { it.isNotEmpty() } ?: error("Not found")
        } catch (e: SubscriptionFoundException) {
            throw e
        } catch (ignored: Exception) {
        }

        return null
    }

    fun clashCipher(cipher: String): String = when (cipher) {
        "dummy" -> "none"
        else -> cipher
    }

    private fun parseWireGuardAddresses(values: List<String>): String = values.flatMap { it.split(",") }.map(String::trim).filter(String::isNotEmpty).joinToString("\n")

    private fun parseWireGuardEndpoint(endpoint: String): Pair<String, Int>? {
        val trimmed = endpoint.trim()
        if (trimmed.isEmpty()) return null
        val host: String
        val portStr: String
        if (trimmed.startsWith("[")) {
            val closeIdx = trimmed.indexOf("]:")
            if (closeIdx < 0) return null
            host = trimmed.substring(1, closeIdx)
            portStr = trimmed.substring(closeIdx + 2)
        } else {
            val colonIdx = trimmed.lastIndexOf(':')
            if (colonIdx <= 0) return null
            host = trimmed.substring(0, colonIdx)
            portStr = trimmed.substring(colonIdx + 1)
        }
        val port = portStr.toIntOrNull() ?: return null
        if (host.isBlank() || port !in 1..65535) return null
        return host to port
    }

    fun parseWireGuard(conf: String): List<WireGuardBean> = parseWireGuard(WireGuardConfParser.parse(conf))

    private fun parseWireGuard(document: WireGuardConfDocument): List<WireGuardBean> {
        val iface = document.interfaceOptions
        val bean = WireGuardBean().applyDefaultValues()
        val localAddresses = iface.getAll("Address")
        if (localAddresses.isEmpty()) error("Empty address in 'Interface' selection")
        bean.localAddress = parseWireGuardAddresses(localAddresses)
        bean.privateKey = iface["PrivateKey"]
        bean.mtu = iface["MTU"]?.toIntOrNull() ?: 1280
        val peers = document.peers
        if (peers.isEmpty()) error("Missing 'Peer' selections")
        val beans = mutableListOf<WireGuardBean>()
        for (peer in peers) {
            val (host, port) = peer["Endpoint"]?.let(::parseWireGuardEndpoint) ?: continue
            val peerBean = bean.clone()
            peerBean.serverAddress = host
            peerBean.serverPort = port
            peerBean.peerPublicKey = peer["PublicKey"] ?: continue
            peerBean.peerPreSharedKey = peer["PreSharedKey"] ?: peer["PresharedKey"] ?: ""
            peerBean.persistentKeepaliveInterval = (peer["PersistentKeepalive"] ?: peer["PersistentKeepAlive"])?.toIntOrNull() ?: 0
            peerBean.reserved = peer["Reserved"] ?: ""
            beans.add(peerBean.applyDefaultValues())
        }
        if (beans.isEmpty()) error("Empty available peer list")
        return beans
    }

    fun parseAmneziaWG(conf: String): List<AmneziaWGBean> = parseAmneziaWG(WireGuardConfParser.parse(conf))

    private fun parseAmneziaWG(document: WireGuardConfDocument): List<AmneziaWGBean> {
        val iface = document.interfaceOptions
        val bean = AmneziaWGBean().applyDefaultValues()
        val localAddresses = iface.getAll("Address")
        if (localAddresses.isEmpty()) error("Empty address in 'Interface' selection")
        bean.localAddress = parseWireGuardAddresses(localAddresses)
        bean.privateKey = iface["PrivateKey"]
        bean.mtu = iface["MTU"]?.toIntOrNull() ?: 1280
        // AWG 1.0 parameters
        iface["Jc"]?.toIntOrNull()?.let { bean.jc = it }
        iface["Jmin"]?.toIntOrNull()?.let { bean.jmin = it }
        iface["Jmax"]?.toIntOrNull()?.let { bean.jmax = it }
        iface["S1"]?.toIntOrNull()?.let { bean.s1 = it }
        iface["S2"]?.toIntOrNull()?.let { bean.s2 = it }
        iface["H1"]?.let { bean.h1 = it }
        iface["H2"]?.let { bean.h2 = it }
        iface["H3"]?.let { bean.h3 = it }
        iface["H4"]?.let { bean.h4 = it }
        // AWG 1.5 parameters
        iface["I1"]?.let { bean.i1 = it }
        iface["I2"]?.let { bean.i2 = it }
        iface["I3"]?.let { bean.i3 = it }
        iface["I4"]?.let { bean.i4 = it }
        iface["I5"]?.let { bean.i5 = it }
        // AWG 2.0 parameters
        iface["S3"]?.toIntOrNull()?.let { bean.s3 = it }
        iface["S4"]?.toIntOrNull()?.let { bean.s4 = it }
        // AWG 3.0 & 3.1 parameters
        bean.applyAmneziaWG3Options { iface[it] }

        val peers = document.peers
        if (peers.isEmpty()) error("Missing 'Peer' selections")
        val beans = mutableListOf<AmneziaWGBean>()
        for (peer in peers) {
            val (host, port) = peer["Endpoint"]?.let(::parseWireGuardEndpoint) ?: continue
            val peerBean = bean.clone()
            peerBean.serverAddress = host
            peerBean.serverPort = port
            peerBean.peerPublicKey = peer["PublicKey"] ?: continue
            peerBean.peerPreSharedKey = peer["PreSharedKey"] ?: peer["PresharedKey"] ?: ""
            peerBean.peerPersistentKeepalive = (peer["PersistentKeepalive"] ?: peer["PersistentKeepAlive"]) ?: "0"
            peerBean.reserved = peer["Reserved"] ?: ""
            beans.add(peerBean.applyDefaultValues())
        }
        if (beans.isEmpty()) error("Empty available peer list")
        return beans
    }

    fun parseJSON(json: Any): List<AbstractBean> {
        val proxies = ArrayList<AbstractBean>()

        if (json is JSONObject) {
            when {
                json.optString("type") == "amneziawg" -> {
                    return parseAmneziaWGJsonContainer(json)
                }

                json.has("server") && (json.has("up") || json.has("up_mbps")) -> {
                    return listOf(json.parseHysteria1Json())
                }

                json.has("method") -> {
                    return listOf(json.parseShadowsocks())
                }

                json.has("remote_addr") -> {
                    return listOf(json.parseTrojanGo())
                }

                json.has("outbounds") -> {
                    return json.getJSONArray("outbounds")
                        .filterIsInstance<JSONObject>()
                        .mapNotNull {
                            val ty = it.getStr("type")
                            if (ty == null || ty == "" ||
                                ty == "dns" || ty == "block" || ty == "direct" || ty == "selector" || ty == "urltest"
                            ) {
                                null
                            } else {
                                it
                            }
                        }.map {
                            ConfigBean().apply {
                                applyDefaultValues()
                                type = 1
                                config = it.toStringPretty()
                                name = it.getStr("tag")
                            }
                        }
                }

                json.has("server") && json.has("server_port") -> {
                    return listOf(
                        ConfigBean().applyDefaultValues().apply {
                            type = 1
                            config = json.toStringPretty()
                        },
                    )
                }
            }
        } else {
            json as JSONArray
            json.forEach { _, it ->
                if (isJsonObjectValid(it)) {
                    proxies.addAll(parseJSON(it))
                }
            }
        }

        proxies.forEach { it.initializeDefaultValues() }
        return proxies
    }
}
