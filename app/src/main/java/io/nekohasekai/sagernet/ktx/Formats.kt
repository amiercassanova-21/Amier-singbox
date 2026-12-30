package io.nekohasekai.sagernet.ktx

import io.nekohasekai.sagernet.amier.lock.AmierLock
import io.nekohasekai.sagernet.amier.lock.LockedLink
import com.google.gson.JsonParser
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.fmt.Serializable
import io.nekohasekai.sagernet.fmt.http.parseHttp
import io.nekohasekai.sagernet.fmt.hysteria.parseHysteria1
import io.nekohasekai.sagernet.fmt.hysteria.parseHysteria2
import io.nekohasekai.sagernet.fmt.juicity.parseJuicity
import io.nekohasekai.sagernet.fmt.masterdns.parseStormDns
import io.nekohasekai.sagernet.fmt.naive.parseNaive
import io.nekohasekai.sagernet.fmt.parseUniversal
import io.nekohasekai.sagernet.fmt.shadowquic.parseShadowQUIC
import io.nekohasekai.sagernet.fmt.shadowsocks.parseShadowsocks
import io.nekohasekai.sagernet.fmt.snell.parseSnell
import io.nekohasekai.sagernet.fmt.socks.parseSOCKS
import io.nekohasekai.sagernet.fmt.trojan.parseTrojan
import io.nekohasekai.sagernet.fmt.trojan_go.parseTrojanGo
import io.nekohasekai.sagernet.fmt.trusttunnel.parseTrustTunnel
import io.nekohasekai.sagernet.fmt.tuic.parseTuic
import io.nekohasekai.sagernet.fmt.v2ray.parseV2Ray
import io.nekohasekai.sagernet.fmt.wireguard.AmneziaWGBean
import io.nekohasekai.sagernet.fmt.wireguard.WireGuardBean
import io.nekohasekai.sagernet.fmt.wireguard.applyAmneziaWG3Options
import io.nekohasekai.sagernet.fmt.wireguard.parseAmneziaWGUri
import io.nekohasekai.sagernet.fmt.wireguard.parseThroneWireGuardUri
import io.nekohasekai.sagernet.group.RawUpdater
import java.io.ByteArrayOutputStream
import java.util.zip.InflaterOutputStream
import moe.matsuri.nb4a.proxy.anytls.parseAnytls
import moe.matsuri.nb4a.utils.JavaUtil.gson
import moe.matsuri.nb4a.utils.Util
import okhttp3.HttpUrl
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

// JSON & Base64

fun JSONObject.toStringPretty(): String = gson.toJson(JsonParser.parseString(this.toString()))

inline fun <reified T : Any> JSONArray.filterIsInstance(): List<T> {
    val list = mutableListOf<T>()
    for (i in 0 until this.length()) {
        if (this[i] is T) list.add(this[i] as T)
    }
    return list
}

inline fun JSONArray.forEach(action: (Int, Any) -> Unit) {
    for (i in 0 until this.length()) {
        action(i, this[i])
    }
}

inline fun JSONObject.forEach(action: (String, Any) -> Unit) {
    for (k in this.keys()) {
        action(k, this.get(k))
    }
}

fun isJsonObjectValid(j: Any): Boolean {
    if (j is JSONObject) return true
    if (j is JSONArray) return true
    try {
        JSONObject(j as String)
    } catch (ex: JSONException) {
        try {
            JSONArray(j)
        } catch (ex1: JSONException) {
            return false
        }
    }
    return true
}

// wtf hutool
fun JSONObject.getStr(name: String): String? {
    val obj = this.opt(name) ?: return null
    if (obj is String) {
        if (obj.isBlank()) {
            return null
        }
        return obj
    } else {
        return null
    }
}

fun JSONObject.getBool(name: String): Boolean? = try {
    getBoolean(name)
} catch (ignored: Exception) {
    null
}

// 重名了喵
fun JSONObject.getIntNya(name: String): Int? = try {
    getInt(name)
} catch (ignored: Exception) {
    null
}

fun String.decodeBase64UrlSafe(): String = String(Util.b64Decode(this))

// Sub

class SubscriptionFoundException(val link: String) : RuntimeException()
class AmneziaApiKeyUnsupportedException : RuntimeException("Amnezia API VPN keys are not supported")

fun String.linesNoComments(): List<String> = split('\n').map { it.trim() }.filterNot { it.startsWith("#") }

suspend fun parseProxies(text: String, allowLocked: Boolean = true): List<AbstractBean> {
    val lines = text.linesNoComments()
    val links = lines.flatMap { it.split(' ') }
    val linksByLine = lines

    val entities = ArrayList<AbstractBean>()
    val entitiesByLine = ArrayList<AbstractBean>()

    // Bean cslock yang dibuat panggilan ini; yang tidak ikut dikembalikan dibuang dari antrean AmierLock.
    val lockedMade = ArrayList<AbstractBean>()
    // Amier: isi link tidak boleh masuk log; pesan galat isi config terkunci (allowLocked = false) bisa memuatnya.
    fun logFailed(e: Throwable) = if (allowLocked) Logs.w(e) else Logs.w("Link gagal dibaca: ${e.javaClass.simpleName}")

    fun String.parseLink(entities: ArrayList<AbstractBean>) {
        if (startsWith("clash://install-config?") || startsWith("sn://subscription?")) {
            throw SubscriptionFoundException(this)
        }

        if (startsWith(LockedLink.PREFIX)) {
            // Amier: config terkunci (bean sudah disamarkan; isi tersegel disimpan saat dibuat).
            if (allowLocked) AmierLock.parseLocked(this)?.let { lockedMade.add(it); entities.add(it) }
        } else if (startsWith("sn://")) {
            Logs.d("Try parse universal link")
            runCatching {
                entities.add(parseUniversal(this))
            }.onFailure {
                logFailed(it)
            }
        } else if (startsWith("socks://") || startsWith("socks4://") || startsWith("socks4a://") || startsWith(
                "socks5://",
            )
        ) {
            Logs.d("Try parse socks link")
            runCatching {
                entities.add(parseSOCKS(this))
            }.onFailure {
                logFailed(it)
            }
        } else if (matches("(http|https)://.*".toRegex())) {
            Logs.d("Try parse http link")
            runCatching {
                entities.add(parseHttp(this))
            }.onFailure {
                logFailed(it)
                val clashUrl = HttpUrl.Builder()
                    .scheme("https")
                    .host("install-config")
                    .addQueryParameter("url", this)
                    .build()
                    .toString()
                    .replaceFirst("https://", "clash://")
                throw (SubscriptionFoundException(clashUrl))
            }
        } else if (startsWith("vmess://")) {
            Logs.d("Try parse v2ray link")
            runCatching {
                entities.add(parseV2Ray(this))
            }.onFailure {
                logFailed(it)
            }
        } else if (startsWith("vless://")) {
            Logs.d("Try parse vless link")
            runCatching {
                entities.add(parseV2Ray(this))
            }.onFailure {
                logFailed(it)
            }
        } else if (startsWith("trojan://")) {
            Logs.d("Try parse trojan link")
            runCatching {
                entities.add(parseTrojan(this))
            }.onFailure {
                logFailed(it)
            }
        } else if (startsWith("trojan-go://")) {
            Logs.d("Try parse trojan-go link")
            runCatching {
                entities.add(parseTrojanGo(this))
            }.onFailure {
                logFailed(it)
            }
        } else if (startsWith("ss://")) {
            Logs.d("Try parse shadowsocks link")
            runCatching {
                entities.add(parseShadowsocks(this))
            }.onFailure {
                logFailed(it)
            }
        } else if (startsWith("naive+")) {
            Logs.d("Try parse naive link")
            runCatching {
                entities.add(parseNaive(this))
            }.onFailure {
                logFailed(it)
            }
        } else if (startsWith("hysteria://")) {
            Logs.d("Try parse hysteria1 link")
            runCatching {
                entities.add(parseHysteria1(this))
            }.onFailure {
                logFailed(it)
            }
        } else if (startsWith("hysteria2://") || startsWith("hy2://")) {
            Logs.d("Try parse hysteria2 link")
            runCatching {
                entities.add(parseHysteria2(this))
            }.onFailure {
                logFailed(it)
            }
        } else if (startsWith("tuic://")) {
            Logs.d("Try parse TUIC link")
            runCatching {
                entities.add(parseTuic(this))
            }.onFailure {
                logFailed(it)
            }
        } else if (startsWith("juicity://")) {
            Logs.d("Try parse Juicity link")
            runCatching {
                entities.add(parseJuicity(this))
            }.onFailure {
                logFailed(it)
            }
        } else if (startsWith("snell://")) {
            Logs.d("Try parse Snell link")
            runCatching {
                entities.add(parseSnell(this))
            }.onFailure {
                logFailed(it)
            }
        } else if (startsWith("anytls://")) {
            Logs.d("Try parse anytls link")
            runCatching {
                entities.add(parseAnytls(this))
            }.onFailure {
                logFailed(it)
            }
        } else if (startsWith("tt://")) {
            Logs.d("Try parse trusttunnel link")
            runCatching {
                entities.add(parseTrustTunnel(this))
            }.onFailure {
                logFailed(it)
            }
        } else if (startsWith("sq://") || startsWith("shadowquic://")) {
            Logs.d("Try parse shadowquic link")
            runCatching {
                entities.add(parseShadowQUIC(this))
            }.onFailure {
                logFailed(it)
            }
        } else if (startsWith("stormdns://", ignoreCase = true)) {
            Logs.d("Try parse stormdns link")
            runCatching {
                entities.add(parseStormDns(this))
            }.onFailure {
                logFailed(it)
            }
        } else if (startsWith("wg://", ignoreCase = true) ||
            startsWith("wireguard://", ignoreCase = true)
        ) {
            Logs.d("Try parse WireGuard link")
            runCatching {
                entities.add(parseThroneWireGuardUri(this))
            }.onFailure {
                logFailed(it)
            }
        } else if (startsWith("amneziawg://", ignoreCase = true) ||
            startsWith("awg://", ignoreCase = true)
        ) {
            Logs.d("Try parse AmneziaWG link")
            runCatching {
                entities.addAll(parseAmneziaWGUri(this))
            }.onFailure {
                logFailed(it)
            }
        } else if (startsWith("vpn://")) {
            Logs.d("Try parse AmneziaVPN vpn:// link")
            runCatching {
                entities.addAll(parseAmneziaVpnLink(this))
            }.onFailure {
                if (it is AmneziaApiKeyUnsupportedException) throw it
                logFailed(it)
            }
        }
    }

    for (link in links) {
        link.parseLink(entities)
    }
    for (link in linksByLine) {
        link.parseLink(entitiesByLine)
    }
//    var isBadLink = false
    if (entities.onEach { it.initializeDefaultValues() }.size == entitiesByLine.onEach { it.initializeDefaultValues() }.size) {
        run test@{
            entities.forEachIndexed { index, bean ->
                val lineBean = entitiesByLine[index]
                if (bean == lineBean && bean.displayName() != lineBean.displayName()) {
//                isBadLink = true
                    return@test
                }
            }
        }
    }
    val result = if (entities.size > entitiesByLine.size) entities else entitiesByLine
    if (lockedMade.isNotEmpty()) {
        val kept = java.util.Collections.newSetFromMap(java.util.IdentityHashMap<AbstractBean, Boolean>()).apply { addAll(result) }
        AmierLock.discard(lockedMade.filter { it !in kept })
    }
    return result
}

fun <T : Serializable> T.applyDefaultValues(): T {
    initializeDefaultValues()
    return this
}

fun parseAmneziaVpnLink(link: String): List<AbstractBean> {
    val encoded = link.removePrefix("vpn://")
    return parseAmneziaVpnPayload(Util.b64Decode(encoded))
}

fun parseAmneziaVpnPayload(decoded: ByteArray): List<AbstractBean> {
    if (decoded.size < 4) error("vpn:// link too short")

    val isApiKey = decoded[0] == 0.toByte() &&
        decoded[1] == 0.toByte() &&
        decoded[2] == 0.toByte() &&
        decoded[3] == 0xff.toByte()

    val compressed = decoded.copyOfRange(4, decoded.size)

    val out = ByteArrayOutputStream()
    InflaterOutputStream(out).use { it.write(compressed) }
    val json = JSONObject(out.toString("UTF-8"))

    if (isApiKey || json.has("api_key") || json.has("auth_data")) {
        throw AmneziaApiKeyUnsupportedException()
    }

    val serverTitle = json.optString("name").takeIf { it.isNotBlank() }
        ?: json.optString("description").takeIf { it.isNotBlank() }
    val containers = json.optJSONArray("containers") ?: error("No containers in vpn:// link")
    val results = mutableListOf<AbstractBean>()

    for (i in 0 until containers.length()) {
        val container = containers.getJSONObject(i)
        when (container.optString("container")) {
            "amnezia-wireguard" -> {
                val wgConfig = container.optJSONObject("wireguard") ?: continue
                results.addAll(parseAmneziaWireGuardContainer(wgConfig))
            }

            "amnezia-awg" -> {
                val awgConfig = container.optJSONObject("awg")
                    ?: container.optJSONObject("awg2")
                    ?: continue
                val lastConfig = awgConfig.optString("last_config").takeIf { it.isNotBlank() }
                    ?: continue
                results.addAll(parseAmneziaAwgLastConfig(lastConfig))
            }

            "amnezia-awg2" -> {
                val awgConfig = container.optJSONObject("awg") ?: continue
                val lastConfigStr = awgConfig.optString("last_config").takeIf { it.isNotBlank() } ?: continue
                results.addAll(parseAmneziaAwgLastConfig(lastConfigStr))
            }
        }
    }

    if (results.isEmpty()) error("No supported AmneziaWG/WireGuard configuration found in vpn:// link")
    serverTitle?.let { title ->
        results.forEach { it.name = title }
    }
    return results
}

private fun parseAmneziaWireGuardContainer(wgConfig: JSONObject): List<WireGuardBean> {
    val lastConfig = wgConfig.optString("last_config").takeIf { it.isNotBlank() } ?: return emptyList()
    val lc = runCatching { JSONObject(lastConfig) }.getOrNull()
    val config = lc?.optString("config")?.takeIf { it.isNotBlank() } ?: lastConfig
    return runCatching { RawUpdater.parseWireGuard(config) }.getOrElse {
        Logs.w(it)
        emptyList()
    }
}

private fun parseAmneziaAwgLastConfig(lastConfig: String): List<AmneziaWGBean> {
    val lastConfigJson = runCatching { JSONObject(lastConfig) }.getOrNull()
    val config = lastConfigJson?.let { lc ->
        val nativeConfig = lc.optString("config").takeIf { it.isNotBlank() } ?: return emptyList()
        val peerSection = Regex("""(?im)^\s*\[Peer]\s*$""").find(nativeConfig)
        val interfaceIni = peerSection?.let { nativeConfig.substring(0, it.range.first) } ?: nativeConfig
        val hostName = lc.optString("hostName").takeIf { it.isNotBlank() } ?: return emptyList()
        val port = lc.optString("port").takeIf { it.isNotBlank() } ?: return emptyList()
        val serverPubKey = lc.optString("server_pub_key").takeIf { it.isNotBlank() } ?: return emptyList()
        val pskKey = lc.optString("psk_key")
        val keepAlive = lc.optString("persistent_keep_alive")
        val allowedIpsArr = lc.optJSONArray("allowed_ips")
        val allowedIps = if (allowedIpsArr != null && allowedIpsArr.length() > 0) {
            (0 until allowedIpsArr.length()).joinToString(", ") { allowedIpsArr.getString(it) }
        } else {
            "0.0.0.0/0, ::/0"
        }

        buildString {
            append(interfaceIni.trimEnd())
            append("\n\n[Peer]\n")
            append("PublicKey = $serverPubKey\n")
            if (pskKey.isNotBlank()) append("PresharedKey = $pskKey\n")
            append("Endpoint = $hostName:$port\n")
            append("AllowedIPs = $allowedIps\n")
            if (keepAlive.isNotBlank()) append("PersistentKeepalive = $keepAlive\n")
        }
    } ?: lastConfig

    return runCatching { RawUpdater.parseAmneziaWG(config) }.getOrElse {
        Logs.w(it)
        emptyList()
    }.onEach { bean ->
        lastConfigJson?.let { json ->
            bean.applyAmneziaWG3Options { key ->
                json.optString(key).takeIf(String::isNotBlank)
            }
        }
    }
}
