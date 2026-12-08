package io.nekohasekai.sagernet.amier.usage

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import io.nekohasekai.sagernet.GroupType
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.ktx.Logs
import io.nekohasekai.sagernet.ui.MainActivity

/** Pengingat masa aktif subscription (dari header Subscription-Userinfo `expire=`), 3 hari sebelum habis. */
object ExpiryReminder {
    private const val CHANNEL = "amier-expiry"
    const val REMIND_DAYS = 3L

    data class Due(val groupId: Long, val name: String, val daysLeft: Long, val key: String)

    fun parseExpire(userinfo: String?): Long? = userinfo.orEmpty().split(';')
        .map { it.trim() }
        .firstOrNull { it.startsWith("expire=") }
        ?.substringAfter('=')?.trim()?.toLongOrNull()
        ?.takeIf { it > 0 }

    fun daysLeft(expireSec: Long, nowMs: Long): Long = (expireSec * 1000 - nowMs) / 86_400_000L

    /** Grup yang perlu diingatkan: masa aktif tersisa 0–3 hari, belum lewat, dan belum pernah diingatkan untuk tanggal itu. */
    fun due(groups: List<Triple<Long, String, String?>>, nowMs: Long, notified: Set<String>): List<Due> =
        groups.mapNotNull { (id, name, info) ->
            val exp = parseExpire(info) ?: return@mapNotNull null
            if (exp * 1000 <= nowMs) return@mapNotNull null
            val left = daysLeft(exp, nowMs)
            val key = "$id:$exp"
            if (left > REMIND_DAYS || key in notified) null else Due(id, name, left, key)
        }

    /** Cek semua subscription dan kirim notifikasi bila perlu. Aman dipanggil berulang. */
    fun check() {
        try {
            val groups = SagerDatabase.groupDao.allGroups()
                .filter { it.type == GroupType.SUBSCRIPTION }
                .map { Triple(it.id, it.displayName(), it.subscription?.subscriptionUserinfo) }
            val notified = DataStore.amierExpiryNotified.split(',').filter { it.isNotBlank() }.toSet()
            val list = due(groups, System.currentTimeMillis(), notified)
            if (list.isEmpty()) return
            list.forEach { notify(it) }
            // Simpan hanya kunci untuk grup yang masih ada, agar tidak menumpuk.
            val ids = groups.map { it.first }.toSet()
            DataStore.amierExpiryNotified = (notified + list.map { it.key })
                .filter { it.substringBefore(':').toLongOrNull() in ids }
                .joinToString(",")
        } catch (e: Exception) {
            Logs.w(e)
        }
    }

    private fun notify(d: Due) {
        val ctx = SagerNet.application
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val nm = ctx.getSystemService(NotificationManager::class.java) ?: return
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL, ctx.getString(R.string.amier_expiry_channel), NotificationManager.IMPORTANCE_DEFAULT),
            )
        }
        val text = if (d.daysLeft <= 0) {
            ctx.getString(R.string.amier_expiry_today, d.name)
        } else {
            ctx.getString(R.string.amier_expiry_days, d.name, d.daysLeft)
        }
        val open = PendingIntent.getActivity(
            ctx,
            0,
            Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val n = NotificationCompat.Builder(ctx, CHANNEL)
            .setSmallIcon(R.drawable.ic_service_active)
            .setContentTitle(ctx.getString(R.string.amier_expiry_title))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        try {
            nm.notify(7000 + (d.groupId % 1000).toInt(), n)
        } catch (e: SecurityException) {
            Logs.w(e)
        }
    }
}
