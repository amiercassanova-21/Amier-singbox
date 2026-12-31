package io.nekohasekai.sagernet.amier.conn

import com.google.gson.JsonObject
import com.google.gson.JsonParser

/** Satu koneksi dari inti (lihat `libcore/amier_conns.go`). [account] = nama akun yang membawanya. */
data class Conn(
    val id: String,
    val packageName: String,
    val host: String,
    val address: String,
    val network: String,
    val protocol: String,
    val account: String,
    val direct: Boolean,
    val chain: List<String>,
    val rule: String,
    val up: Long,
    val down: Long,
    val seconds: Long,
) {
    val bytes: Long get() = up + down
}

/** [total] bisa lebih besar dari jumlah [items]: daftar yang sangat panjang dipotong inti. */
data class ConnList(val total: Int, val items: List<Conn>)

/** Semua koneksi satu aplikasi ke satu situs. */
data class SiteConns(val host: String, val conns: List<Conn>) {
    val bytes: Long = conns.sumOf { it.bytes }
    val seconds: Long = conns.maxOf { it.seconds }
}

/** Semua koneksi satu aplikasi; [packageName] kosong = sistem atau perangkat lain lewat hotspot. */
data class AppConns(val packageName: String, val conns: List<Conn>) {
    val bytes: Long = conns.sumOf { it.bytes }
    val sites: List<SiteConns> = conns.groupBy { it.host }.map { SiteConns(it.key, it.value) }.sortedByDescending { it.bytes }
}

enum class ConnFilter { ALL, VPN, DIRECT, CLOSED }

fun parseConnections(json: String): ConnList {
    if (json.isEmpty()) return ConnList(0, emptyList())
    val root = JsonParser.parseString(json).asJsonObject
    val names = root.getAsJsonObject("names")?.entrySet().orEmpty().associate { it.key to it.value.asString }
    fun JsonObject.text(key: String) = get(key)?.asString.orEmpty()
    fun JsonObject.number(key: String) = get(key)?.asLong ?: 0L
    val items = root.getAsJsonArray("connections").map { element ->
        val o = element.asJsonObject
        val tag = o.text("outbound")
        Conn(
            id = o.text("id"),
            packageName = o.text("package"),
            host = o.text("host"),
            address = o.text("address"),
            network = o.text("network"),
            protocol = o.text("protocol"),
            account = names[tag] ?: tag,
            direct = o.text("kind") == "direct",
            chain = o.getAsJsonArray("chain")?.map { names[it.asString] ?: it.asString }.orEmpty(),
            rule = o.text("rule"),
            up = o.number("up"),
            down = o.number("down"),
            seconds = o.number("seconds"),
        )
    }
    return ConnList(root.get("total").asInt, items)
}

/** Kelompokkan per aplikasi, yang paling banyak memakai data di atas. [label] = nama aplikasi untuk pencarian. */
fun groupByApp(items: List<Conn>, filter: ConnFilter, query: String, label: (String) -> String): List<AppConns> = items
    .filter {
        when (filter) {
            ConnFilter.VPN -> !it.direct
            ConnFilter.DIRECT -> it.direct
            else -> true
        }
    }
    .filter { query.isBlank() || it.host.contains(query.trim(), true) || label(it.packageName).contains(query.trim(), true) }
    .groupBy { it.packageName }
    .map { AppConns(it.key, it.value) }
    .sortedByDescending { it.bytes }
