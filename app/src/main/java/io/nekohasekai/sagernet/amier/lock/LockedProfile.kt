package io.nekohasekai.sagernet.amier.lock

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query

/**
 * Isi tersegel profil terkunci. [fingerprint] = tipe:server:port data yang disamarkan, agar
 * baris lama tidak terpakai oleh profil lain yang kebetulan mendapat id yang sama.
 */
@Entity(tableName = "amier_locked")
data class LockedProfile(
    @PrimaryKey val profileId: Long,
    val body: String,
    val fingerprint: String,
)

@Dao
interface LockedProfileDao {
    @Query("SELECT * FROM amier_locked")
    fun all(): List<LockedProfile>

    @Query("INSERT OR REPLACE INTO amier_locked(profileId, body, fingerprint) VALUES(:profileId, :body, :fingerprint)")
    fun put(profileId: Long, body: String, fingerprint: String)

    @Query("DELETE FROM amier_locked")
    fun reset()
}
