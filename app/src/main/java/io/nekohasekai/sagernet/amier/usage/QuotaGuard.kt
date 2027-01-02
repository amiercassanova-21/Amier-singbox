package io.nekohasekai.sagernet.amier.usage

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Network
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.amier.format.formatAmount
import io.nekohasekai.sagernet.amier.settings.WifiPause
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.ktx.Logs
import io.nekohasekai.sagernet.ui.MainActivity
import java.time.LocalDate
import java.time.ZoneId

/** Kunci periode & pemakaian kuota saat ini (setelah tanggal reset dan reset manual). */
data class QuotaPeriod(
    val todayKey: String,
    val periodStartKey: String,
    val effectiveStartKey: String,
    val nextReset: LocalDate,
    val base: ResetBase?,
)

fun currentQuotaPeriod(now: LocalDate = LocalDate.now(ZoneId.systemDefault())): QuotaPeriod {
    val resetDay = DataStore.amierQuotaResetDay
    val start = periodStart(now, resetDay).toString()
    val base = DataStore.amierQuotaBaseDay.takeIf { it.isNotEmpty() }?.let { ResetBase(it, DataStore.amierQuotaBaseBytes) }
    return QuotaPeriod(now.toString(), start, effectivePeriodStart(start, base), nextReset(now, resetDay), base)
}

/**
 * Cek batas kuota di proses VPN (dipanggil tiap kuota disimpan): notifikasi sekali di 80% dan
 * sekali di 100% per hari/periode, dan putus otomatis sekali saat 100% bila diaktifkan.
 */
object QuotaGuard {
    /** Membuka MainActivity dengan pertanyaan "tetap sambung?". */
    const val ACTION_ASK = "io.nekohasekai.sagernet.ASK_QUOTA"
    private const val CHANNEL = "amier-quota"
    private const val ID_DAILY = 7301
    private const val ID_MONTHLY = 7302

    fun check() {
        val dailyLimit = DataStore.amierQuotaDailyLimit
        val monthlyLimit = DataStore.amierQuotaMonthlyLimit
        if (dailyLimit <= 0L && monthlyLimit <= 0L) return
        try {
            val p = currentQuotaPeriod()
            val dao = SagerDatabase.dailyUsageDao
            val today = effectiveToday(p.todayKey, dao.getDay(p.todayKey)?.let { it.rx + it.tx } ?: 0L, p.base)
            val period = effectivePeriod(dao.sumSince(p.effectiveStartKey), p.effectiveStartKey, p.base)
            var stop = false
            val free = freeOnWifi(SagerNet.underlyingNetwork)
            if (dailyLimit > 0L) {
                stop = evaluate(today, dailyLimit, p.todayKey, p.base, free, false) || stop
            }
            if (monthlyLimit > 0L) {
                stop = evaluate(period, monthlyLimit, p.effectiveStartKey, p.base, free, true) || stop
            }
            if (stop) SagerNet.stopService()
        } catch (e: Exception) {
            Logs.w(e)
        }
    }

    /**
     * Batas yang habis dan perlu ditanyakan sebelum menyambung: hanya bila "Putus otomatis" menyala dan
     * sambungan ini memang akan memakai kuota.
     */
    fun overBeforeConnect(): QuotaOver? {
        if (!DataStore.amierQuotaAutoStop) return null
        val dailyLimit = DataStore.amierQuotaDailyLimit
        val monthlyLimit = DataStore.amierQuotaMonthlyLimit
        if (dailyLimit <= 0L && monthlyLimit <= 0L) return null
        return try {
            // VPN sedang putus: lihat jaringan saat ini, bukan jaringan yang dicatat sambungan sebelumnya.
            if (freeOnWifi(null)) return null
            val p = currentQuotaPeriod()
            val dao = SagerDatabase.dailyUsageDao
            quotaOver(
                effectiveToday(p.todayKey, dao.getDay(p.todayKey)?.let { it.rx + it.tx } ?: 0L, p.base),
                dailyLimit,
                effectivePeriod(dao.sumSince(p.effectiveStartKey), p.effectiveStartKey, p.base),
                monthlyLimit,
            )
        } catch (e: Exception) {
            Logs.w(e)
            null
        }
    }

    fun askIntent(context: Context): Intent =
        Intent(context, MainActivity::class.java).setAction(ACTION_ASK).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    /** User memilih tetap menyambung: batas yang sudah habis tidak memutus lagi pada hari/periode ini. */
    fun allowOver() {
        val p = currentQuotaPeriod()
        val dao = SagerDatabase.dailyUsageDao
        val today = effectiveToday(p.todayKey, dao.getDay(p.todayKey)?.let { it.rx + it.tx } ?: 0L, p.base)
        val period = effectivePeriod(dao.sumSince(p.effectiveStartKey), p.effectiveStartKey, p.base)
        if (quotaLevel(today, DataStore.amierQuotaDailyLimit) == QuotaLevel.FULL) {
            DataStore.amierQuotaAllowedDaily = quotaAllowKey(p.todayKey, DataStore.amierQuotaDailyLimit, p.base)
        }
        if (quotaLevel(period, DataStore.amierQuotaMonthlyLimit) == QuotaLevel.FULL) {
            DataStore.amierQuotaAllowedMonthly = quotaAllowKey(p.effectiveStartKey, DataStore.amierQuotaMonthlyLimit, p.base)
        }
    }

    /** Di WiFi yang tidak memakai kuota (dijeda, atau hanya data seluler yang dihitung). */
    private fun freeOnWifi(network: Network?) =
        (DataStore.amierWifiPause || DataStore.amierQuotaCellularOnly) && WifiPause.wifiState(network) == true

    /** @return true bila VPN perlu diputus. */
    private fun evaluate(used: Long, limit: Long, periodKey: String, base: ResetBase?, free: Boolean, monthly: Boolean): Boolean {
        val allowed = if (monthly) DataStore.amierQuotaAllowedMonthly else DataStore.amierQuotaAllowedDaily
        val stop = DataStore.amierQuotaAutoStop && !free && quotaLevel(used, limit) == QuotaLevel.FULL &&
            allowed != quotaAllowKey(periodKey, limit, base)
        val marker = if (monthly) DataStore.amierQuotaNotifiedMonthly else DataStore.amierQuotaNotifiedDaily
        val notified = marker.takeIf { it.startsWith("$periodKey:") }?.substringAfter(":")?.toIntOrNull() ?: 0
        val threshold = thresholdToNotify(quotaPercent(used, limit), notified)
        if (threshold == null) {
            if (stop) notify(used, limit, 100, monthly, true)
            return stop
        }
        val newMarker = "$periodKey:$threshold"
        if (monthly) DataStore.amierQuotaNotifiedMonthly = newMarker else DataStore.amierQuotaNotifiedDaily = newMarker
        if (DataStore.amierQuotaNotify || stop) notify(used, limit, threshold, monthly, stop)
        return stop
    }

    private fun notify(used: Long, limit: Long, threshold: Int, monthly: Boolean, stopped: Boolean) {
        val ctx = SagerNet.application
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val nm = ctx.getSystemService(NotificationManager::class.java) ?: return
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL, ctx.getString(R.string.amier_quota_channel), NotificationManager.IMPORTANCE_DEFAULT),
            )
        }
        val kind = ctx.getString(if (monthly) R.string.amier_quota_kind_monthly else R.string.amier_quota_kind_daily)
        val title = if (threshold >= 100) {
            ctx.getString(R.string.amier_quota_notif_full, kind)
        } else {
            ctx.getString(R.string.amier_quota_notif_warn, kind, threshold)
        }
        val (u, uu) = formatAmount(used)
        val (l, lu) = formatAmount(limit)
        var text = ctx.getString(R.string.amier_quota_notif_text, "$u $uu", "$l $lu")
        if (stopped) text += " " + ctx.getString(R.string.amier_quota_notif_stopped)
        val open = PendingIntent.getActivity(
            ctx,
            0,
            Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val n = NotificationCompat.Builder(ctx, CHANNEL)
            .setSmallIcon(R.drawable.ic_service_active)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        try {
            nm.notify(if (monthly) ID_MONTHLY else ID_DAILY, n)
        } catch (e: SecurityException) {
            Logs.w(e)
        }
    }
}
