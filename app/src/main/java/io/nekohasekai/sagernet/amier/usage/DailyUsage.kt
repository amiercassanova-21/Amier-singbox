package io.nekohasekai.sagernet.amier.usage

import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/** Pemakaian data lewat VPN per hari (byte). */
@Entity(tableName = "daily_usage")
data class DailyUsage(
    @PrimaryKey val day: String,
    val rx: Long,
    val tx: Long,
)

@Dao
abstract class DailyUsageDao {
    // Dua langkah, bukan UPSERT: SQLite Android 7 (3.9) belum mendukung ON CONFLICT DO UPDATE.
    @Query("INSERT OR IGNORE INTO daily_usage(day, rx, tx) VALUES(:day, 0, 0)")
    protected abstract fun ensureDay(day: String)

    @Query("UPDATE daily_usage SET rx = rx + :rx, tx = tx + :tx WHERE day = :day")
    protected abstract fun increment(day: String, rx: Long, tx: Long)

    @Transaction
    open fun add(day: String, rx: Long, tx: Long) {
        ensureDay(day)
        increment(day, rx, tx)
    }

    @Query("SELECT * FROM daily_usage ORDER BY day")
    abstract fun all(): List<DailyUsage>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun put(rows: List<DailyUsage>)

    @Query("SELECT * FROM daily_usage WHERE day = :day")
    abstract fun getDay(day: String): DailyUsage?

    @Query("SELECT COALESCE(SUM(rx + tx), 0) FROM daily_usage WHERE day >= :start")
    abstract fun sumSince(start: String): Long

    @Query("SELECT COALESCE(SUM(rx + tx), 0) FROM daily_usage WHERE day >= :start")
    abstract fun observeSince(start: String): Flow<Long>

    @Query("SELECT * FROM daily_usage WHERE day >= :start ORDER BY day")
    abstract fun observeRange(start: String): Flow<List<DailyUsage>>

    @Query("SELECT * FROM daily_usage WHERE day = :day")
    abstract fun observeDay(day: String): Flow<DailyUsage?>

    @Query("SELECT COALESCE(SUM(rx + tx), 0) FROM daily_usage WHERE day LIKE :prefix || '%'")
    abstract fun observeMonth(prefix: String): Flow<Long>
}
