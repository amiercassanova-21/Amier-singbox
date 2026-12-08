package io.nekohasekai.sagernet.amier.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import io.nekohasekai.sagernet.QuickToggleShortcut
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.amier.format.formatAmount
import io.nekohasekai.sagernet.amier.usage.currentQuotaPeriod
import io.nekohasekai.sagernet.amier.usage.effectivePeriod
import io.nekohasekai.sagernet.amier.usage.effectiveToday
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.ktx.Logs
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher

/** Sisa kuota bulanan; null bila tidak ada batas. */
fun quotaRemaining(limit: Long, used: Long): Long? = if (limit <= 0L) null else (limit - used).coerceAtLeast(0L)

/** Widget layar utama: status VPN, pemakaian hari ini / sisa kuota, ketuk untuk sambung/putus. */
class AmierWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        refresh(context)
    }

    companion object {
        @Volatile private var lastRefresh = 0L

        /** Perbarui semua widget (aman dipanggil dari proses mana pun). */
        fun refresh(context: Context, throttleMs: Long = 0L) {
            val now = System.currentTimeMillis()
            if (throttleMs > 0 && now - lastRefresh < throttleMs) return
            lastRefresh = now
            val app = context.applicationContext
            runOnDefaultDispatcher {
                try {
                    val manager = AppWidgetManager.getInstance(app) ?: return@runOnDefaultDispatcher
                    val ids = manager.getAppWidgetIds(ComponentName(app, AmierWidget::class.java))
                    if (ids.isEmpty()) return@runOnDefaultDispatcher
                    manager.updateAppWidget(ids, build(app))
                } catch (e: Exception) {
                    Logs.w(e)
                }
            }
        }

        private fun amount(bytes: Long) = formatAmount(bytes).let { "${it.first} ${it.second}" }

        private fun build(ctx: Context): RemoteViews {
            val connected = DataStore.serviceState.connected
            val p = currentQuotaPeriod()
            val dao = SagerDatabase.dailyUsageDao
            val todayBytes = effectiveToday(p.todayKey, dao.getDay(p.todayKey)?.let { it.rx + it.tx } ?: 0L, p.base)
            val monthUsed = effectivePeriod(dao.sumSince(p.effectiveStartKey), p.effectiveStartKey, p.base)
            val left = quotaRemaining(DataStore.amierQuotaMonthlyLimit, monthUsed)
            val detail = if (left != null) {
                ctx.getString(R.string.amier_widget_left, amount(left))
            } else {
                ctx.getString(R.string.amier_widget_today, amount(todayBytes))
            }
            val toggle = PendingIntent.getActivity(
                ctx,
                0,
                Intent(ctx, QuickToggleShortcut::class.java).setAction(Intent.ACTION_MAIN).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            return RemoteViews(ctx.packageName, R.layout.amier_widget).apply {
                setImageViewResource(R.id.widget_icon, if (connected) R.drawable.ic_service_active else R.drawable.ic_service_idle)
                setTextViewText(R.id.widget_status, ctx.getString(if (connected) R.string.amier_widget_on else R.string.amier_widget_off))
                setTextViewText(R.id.widget_detail, detail)
                setOnClickPendingIntent(R.id.widget_root, toggle)
            }
        }
    }
}
