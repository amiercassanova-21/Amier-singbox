package io.nekohasekai.sagernet.amier.usage

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import io.nekohasekai.sagernet.GroupType
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.ktx.Logs
import io.nekohasekai.sagernet.ui.MainActivity
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** Pengingat masa aktif subscription (dari header Subscription-Userinfo `expire=`), 3 hari sebelum habis. */
object ExpiryReminder {
    private const val CHANNEL = "amier-expiry"
    const val REMIND_DAYS = 3L

    data class Due(val groupId: Long, val name: String, val daysLeft: Long, val key: String)

    /** Detik epoch; panel yang mengirim milidetik atau desimal juga dikenali. */
    fun parseExpire(userinfo: String?): Long? = userinfo.orEmpty().split(';')
        .map { it.trim() }
        .firstOrNull { it.startsWith("expire=") }
        ?.substringAfter('=')?.trim()?.toDoubleOrNull()?.toLong()
        ?.let { if (it > 100_000_000_000L) it / 1000 else it }
        ?.takeIf { it > 0 }

    /** Selisih hari kalender (zona HP) dari hari ini ke tanggal habis. */
    fun daysLeft(expireSec: Long, nowMs: Long, zone: ZoneId = ZoneId.systemDefault()): Long =
        ChronoUnit.DAYS.between(
            Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDate(),
            Instant.ofEpochSecond(expireSec).atZone(zone).toLocalDate(),
        )

    /** Simpan hanya kunci tanggal habis yang masih berlaku untuk tiap grup. */
    fun pruneKeys(keys: Set<String>, currentExpire: Map<Long, Long>): Set<String> =
        keys.filter { k ->
            val id = k.substringBefore(':').toLongOrNull()
            val exp = k.substringAfter(':').toLongOrNull()
            id != null && exp != null && currentExpire[id] == exp
        }.toSet()

    /** Grup yang perlu diingatkan: masa aktif tersisa 0–3 hari, belum lewat, dan belum pernah diingatkan untuk tanggal itu. */
    fun due(
        groups: List<Triple<Long, String, String?>>,
        nowMs: Long,
        notified: Set<String>,
        zone: ZoneId = ZoneId.systemDefault(),
    ): List<Due> =
        groups.mapNotNull { (id, name, info) ->
            val exp = parseExpire(info) ?: return@mapNotNull null
            if (exp * 1000 <= nowMs) return@mapNotNull null
            val left = daysLeft(exp, nowMs, zone)
            val key = "$id:$exp"
            if (left > REMIND_DAYS || key in notified) null else Due(id, name, left, key)
        }

    @Volatile private var lastCheckMs = 0L

    /** Seperti [check], tapi paling sering sekali per 6 jam (untuk dipanggil dari pencatat pemakaian). */
    fun checkThrottled(nowMs: Long = System.currentTimeMillis()) {
        if (nowMs - lastCheckMs < 6 * 3_600_000L) return
        lastCheckMs = nowMs
        check()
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
            // Hanya yang benar-benar terkirim yang dicatat (mis. izin notifikasi belum diberikan → coba lagi nanti).
            val posted = list.filter { notify(it) }.map { it.key }
            if (posted.isEmpty()) return
            val current = groups.mapNotNull { g -> parseExpire(g.third)?.let { g.first to it } }.toMap()
            DataStore.amierExpiryNotified = pruneKeys(notified + posted, current).joinToString(",")
        } catch (e: Exception) {
            Logs.w(e)
        }
    }

    private fun notify(d: Due): Boolean {
        val ctx = SagerNet.application
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return false
        if (!NotificationManagerCompat.from(ctx).areNotificationsEnabled()) return false
        val nm = ctx.getSystemService(NotificationManager::class.java) ?: return false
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
        return try {
            // Tag sendiri agar tidak bentrok dengan id notifikasi lain.
            nm.notify(CHANNEL, d.groupId.toInt(), n)
            true
        } catch (e: SecurityException) {
            Logs.w(e)
            false
        }
    }
}
