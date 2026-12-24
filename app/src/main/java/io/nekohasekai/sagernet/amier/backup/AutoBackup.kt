package io.nekohasekai.sagernet.amier.backup

import android.content.Context
import android.os.Build
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkerParameters
import androidx.work.multiprocess.RemoteWorkManager
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.database.BackupManager
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ktx.Logs
import io.nekohasekai.sagernet.ktx.readableMessage
import java.util.concurrent.TimeUnit

/** Cadangan lengkap (server, aturan, setelan) yang diunggah sendiri ke WebDAV secara berkala. */
object AutoBackup {
    private const val WORK_NAME = "AmierAutoBackup"
    private const val KEEP = 5
    private const val MAX_TRIES = 3

    /** Jarak hari; 0 = mati. */
    val INTERVALS = listOf(0, 1, 7)

    data class Last(val time: Long, val error: String?)

    fun validInterval(days: Int): Int = if (days in INTERVALS) days else 0

    /** Nama HP disertakan agar beberapa HP bisa berbagi satu folder tanpa saling menghapus. */
    fun deviceTag(model: String): String = model.replace(Regex("[^A-Za-z0-9]+"), "-").trim('-').ifEmpty { "hp" }

    fun fileName(timestamp: String, model: String): String = "amier_backup_${timestamp}_auto_${deviceTag(model)}.json"

    /** Cadangan otomatis lama milik HP ini saja; cadangan manual tidak pernah disentuh. */
    fun toPrune(names: List<String>, model: String): List<String> {
        val own = Regex("""amier_backup_\d{4}-\d{2}-\d{2}_\d{2}-\d{2}-\d{2}_auto_${Regex.escape(deviceTag(model))}\.json""")
        return names.filter { own.matches(it) }.sortedDescending().drop(KEEP)
    }

    fun encodeLast(time: Long, error: String?): String = "$time|${error.orEmpty()}"

    fun parseLast(stored: String): Last? {
        val time = stored.substringBefore('|').toLongOrNull() ?: return null
        return Last(time, stored.substringAfter('|', "").ifEmpty { null })
    }

    /** Pasang ulang jadwal sesuai setelan; cadangan pertama berjalan begitu ada internet. */
    fun reschedule() {
        val manager = RemoteWorkManager.getInstance(SagerNet.application)
        val days = validInterval(DataStore.amierAutoBackupDays)
        if (days == 0) {
            manager.cancelUniqueWork(WORK_NAME)
            return
        }
        manager.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
            PeriodicWorkRequest.Builder(Task::class.java, days.toLong(), TimeUnit.DAYS)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build(),
        )
    }

    class Task(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
        override suspend fun doWork(): Result = try {
            val (dirUrl, user, pass) = BackupManager.webDavConfig() ?: error("WebDAV server URL is empty")
            val name = fileName(BackupManager.fileNameTimestamp(), Build.MODEL)
            BackupManager.webDavUpload(dirUrl, user, pass, name, BackupManager.exportBackup(true, true, true))
            DataStore.amierAutoBackupLast = encodeLast(System.currentTimeMillis(), null)
            // Gagal merapikan yang lama tidak membatalkan cadangan yang sudah terunggah.
            runCatching {
                toPrune(BackupManager.webDavListBackups(dirUrl, user, pass).map { it.name }, Build.MODEL)
                    .forEach { BackupManager.webDavDelete(dirUrl, user, pass, it) }
            }.onFailure { Logs.w(it) }
            Result.success()
        } catch (e: Exception) {
            Logs.w(e)
            DataStore.amierAutoBackupLast = encodeLast(System.currentTimeMillis(), e.readableMessage)
            if (runAttemptCount < MAX_TRIES) Result.retry() else Result.failure()
        }
    }
}
