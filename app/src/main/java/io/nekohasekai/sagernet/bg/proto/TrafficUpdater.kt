package io.nekohasekai.sagernet.bg.proto

class TrafficUpdater(
    private val box: libcore.BoxInstance,
    val items: List<TrafficLooperData>, // contain "bypass"
) {

    class TrafficLooperData(
        // Don't associate proxyEntity
        var tag: String,
        var tx: Long = 0,
        var rx: Long = 0,
        var txBase: Long = 0,
        var rxBase: Long = 0,
        var txRate: Long = 0,
        var rxRate: Long = 0,
        var lastUpdate: Long = 0,
        var ignore: Boolean = false,
        var rxDelta: Long = 0,
        var txDelta: Long = 0,
        var hasTrafficDelta: Boolean = false,
    ) {
        /** Trafik grup yang lewat akun ini: tampil di akun, tetapi total sesi (rx - rxBase) tetap. */
        fun creditFromSet(rx: Long, tx: Long) {
            this.rx += rx
            this.tx += tx
            rxBase += rx
            txBase += tx
            hasTrafficDelta = true
        }

        /** Nolkan angka akun tanpa mengubah total sesi (rx - rxBase), supaya kuota tidak terhitung dua kali. */
        fun reset() {
            rxBase -= rx
            txBase -= tx
            rx = 0L
            tx = 0L
            rxRate = 0L
            txRate = 0L
            hasTrafficDelta = false
        }
    }

    private fun updateOne(item: TrafficLooperData): TrafficLooperData {
        // last update
        val now = System.currentTimeMillis()
        val interval = now - item.lastUpdate
        item.lastUpdate = now
        if (interval <= 0) {
            item.rxRate = 0
            item.txRate = 0
            return TrafficLooperData(tag = item.tag)
        }

        // query
        val tx = box.queryStats(item.tag, "uplink")
        val rx = box.queryStats(item.tag, "downlink")

        // add diff
        item.rx += rx
        item.tx += tx
        item.rxRate = rx * 1000 / interval
        item.txRate = tx * 1000 / interval

        // return diff
        return TrafficLooperData(
            tag = item.tag,
            rx = rx,
            tx = tx,
            rxRate = item.rxRate,
            txRate = item.txRate,
        )
    }

    fun updateAll() {
        val updated = mutableMapOf<String, TrafficLooperData>() // diffs
        items.forEach { item ->
            item.rxDelta = 0L
            item.txDelta = 0L
            item.hasTrafficDelta = false
            if (item.ignore) return@forEach
            val diff = updated[item.tag]
            // query a tag only once
            if (diff == null) {
                val newDiff = updateOne(item)
                updated[item.tag] = newDiff
                item.rxDelta = newDiff.rx
                item.txDelta = newDiff.tx
                item.hasTrafficDelta = newDiff.rx != 0L || newDiff.tx != 0L
            } else {
                item.rx += diff.rx
                item.tx += diff.tx
                item.rxRate = diff.rxRate
                item.txRate = diff.txRate
                item.rxDelta = diff.rx
                item.txDelta = diff.tx
                item.hasTrafficDelta = diff.rx != 0L || diff.tx != 0L
            }
        }
//        Logs.d(JavaUtil.gson.toJson(items))
//        Logs.d(JavaUtil.gson.toJson(updated))
    }
}
