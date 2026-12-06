package io.nekohasekai.sagernet.amier.lock

import org.json.JSONArray
import org.json.JSONObject

/**
 * Cadangan config terkunci: yang disimpan hanya isi TERSEGEL (terenkripsi), sama seperti di database.
 * Hanya baris yang profilnya ikut dicadangkan/dipulihkan yang dipakai.
 */
object LockedBackup {
    const val KEY = "amierLocked"

    fun rowsFor(rows: List<LockedProfile>?, profileIds: Set<Long>): List<LockedProfile> =
        rows.orEmpty().filter { it.profileId in profileIds }

    fun toJson(rows: List<LockedProfile>): JSONArray = JSONArray().apply {
        rows.forEach {
            put(JSONObject().put("profileId", it.profileId).put("body", it.body).put("fingerprint", it.fingerprint))
        }
    }

    /** Entri rusak dilewati agar sisa cadangan tetap bisa dipulihkan. */
    fun fromJson(arr: JSONArray): List<LockedProfile> = (0 until arr.length()).mapNotNull { i ->
        runCatching {
            val o = arr.getJSONObject(i)
            LockedProfile(o.getLong("profileId"), o.getString("body"), o.getString("fingerprint"))
        }.getOrNull()
    }
}
