package io.nekohasekai.sagernet.amier.proxy

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import io.nekohasekai.sagernet.database.SagerDatabase
import libcore.Libcore

/** 30 hasil ping terakhir satu akun (ms dipisah koma, -1 = gagal) beserta skor & label Ping Stabil. */
@Entity(tableName = "amier_ping")
data class PingRow(
    @PrimaryKey val profileId: Long,
    val history: String,
    val score: Int,
    val label: String,
)

@Dao
interface PingRowDao {
    @Query("SELECT * FROM amier_ping")
    fun all(): List<PingRow>

    @Query("SELECT history FROM amier_ping WHERE profileId = :profileId")
    fun history(profileId: Long): String?

    @Query("INSERT OR REPLACE INTO amier_ping(profileId, history, score, label) VALUES(:profileId, :history, :score, :label)")
    fun put(profileId: Long, history: String, score: Int, label: String)

    @Query("DELETE FROM amier_ping WHERE profileId NOT IN (SELECT id FROM proxy_entities)")
    fun deleteOrphans()

    @Query("DELETE FROM amier_ping WHERE profileId = :profileId")
    fun delete(profileId: Long)

    @Query("DELETE FROM amier_ping")
    fun reset()
}

/** Label kestabilan dari inti; [UNKNOWN] = belum cukup data (kurang dari 5 hasil). */
enum class PingLabel(val key: String) {
    UNKNOWN("unknown"),
    STABLE("stable"),
    FAIR("fair"),
    SHAKY("shaky"),
    ;

    companion object {
        fun from(key: String?): PingLabel = entries.firstOrNull { it.key == key } ?: UNKNOWN
    }
}

object PingHistory {
    /**
     * Catat hasil satu putaran tes URL (id akun → ms, atau -1). Bila dua akun atau lebih gagal semua,
     * yang bermasalah kemungkinan sinyal HP, jadi tidak ada yang dicatat.
     */
    fun record(results: Map<Long, Int>): Boolean {
        if (!worthRecording(results.values)) return false
        val dao = SagerDatabase.pingRowDao
        results.forEach { (id, ms) ->
            val r = Libcore.appendPing(dao.history(id).orEmpty(), ms)
            dao.put(id, r.history, r.score, r.label)
        }
        return true
    }

    fun worthRecording(results: Collection<Int>): Boolean = results.size == 1 || results.any { it >= 0 }

    /** Ping terakhir dalam [history]: ms, -1 bila gagal, null bila kosong. */
    fun last(history: String): Int? = history.substringAfterLast(',').toIntOrNull()
}
