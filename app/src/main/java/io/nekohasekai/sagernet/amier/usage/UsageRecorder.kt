package io.nekohasekai.sagernet.amier.usage

import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.ktx.Logs
import java.time.ZoneId

/**
 * Mencatat kuota dari penghitung total sesi di TrafficLooper (proxy + langsung).
 * Delta dikumpulkan lalu disimpan ke tabel daily_usage tiap 10 detik dan saat VPN berhenti.
 */
object UsageRecorder {
    private const val PERSIST_INTERVAL_MS = 10_000L

    private var lastTx = 0L
    private var lastRx = 0L
    private var pendingTx = 0L
    private var pendingRx = 0L
    private var lastPersist = 0L

    /** Dipanggil saat loop trafik mulai: penghitung sesi baru mulai dari nol. */
    @Synchronized
    fun resetSession() {
        lastTx = 0L
        lastRx = 0L
    }

    /**
     * [count] = false: penghitung tetap maju, tetapi pemakaiannya tidak dicatat (WiFi saat hanya data seluler dihitung).
     * [pingBytes] = perkiraan data tes ping otomatis sejak panggilan terakhir.
     */
    @Synchronized
    fun onTotals(tx: Long, rx: Long, nowMs: Long, count: Boolean = true, pingBytes: Long = 0L) {
        if (count) {
            val pingTx = pingBytes / 4
            pendingTx += usageDelta(lastTx, tx) + pingTx
            pendingRx += usageDelta(lastRx, rx) + pingBytes - pingTx
        }
        lastTx = tx
        lastRx = rx
        if (nowMs - lastPersist >= PERSIST_INTERVAL_MS) flush(nowMs)
    }

    @Synchronized
    fun flush(nowMs: Long = System.currentTimeMillis()) {
        lastPersist = nowMs
        if (pendingTx == 0L && pendingRx == 0L) return
        try {
            SagerDatabase.dailyUsageDao.add(dayKey(nowMs, ZoneId.systemDefault()), pendingRx, pendingTx)
            pendingTx = 0L
            pendingRx = 0L
            QuotaGuard.check()
            ExpiryReminder.checkThrottled()
            io.nekohasekai.sagernet.amier.widget.AmierWidget.refresh(io.nekohasekai.sagernet.SagerNet.application, throttleMs = 60_000L)
        } catch (e: Exception) {
            Logs.w(e)
        }
    }
}
