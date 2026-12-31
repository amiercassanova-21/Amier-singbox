package io.nekohasekai.sagernet.amier.proxy

enum class PingGrade { GOOD, FAIR, BAD, FAILED }

/**
 * Warna batang riwayat ping: < 400 ms bagus, 400–799 sedang, ≥ 800 lambat, ≤ 0 gagal. Yang diukur adalah
 * membuka situs lewat akun, jadi beberapa ratus milidetik itu wajar (batas sama dengan zashboard).
 */
fun pingGrade(ms: Int): PingGrade = when {
    ms <= 0 -> PingGrade.FAILED
    ms < 400 -> PingGrade.GOOD
    ms < 800 -> PingGrade.FAIR
    else -> PingGrade.BAD
}

/** [count] hasil terakhir dari riwayat yang disimpan (ms, -1 = gagal), terbaru di akhir. */
fun recentPings(history: String, count: Int): List<Int> = history.split(',').mapNotNull { it.toIntOrNull() }.takeLast(count)

/**
 * Angka ping di kartu akun: ms, -1 = gagal, null = belum diuji. Riwayat dipakai lebih dulu karena ping otomatis
 * hanya mengisi riwayat; [status]/[ping] akun dipakai bila tes manual lebih baru, yaitu riwayat masih sama
 * dengan saat tes itu ([historyAtTest]).
 */
fun shownPing(status: Int, ping: Int, history: String, historyAtTest: String?): Int? =
    if (history.isEmpty() || history == historyAtTest) {
        when (status) {
            1 -> ping
            2, 3 -> -1
            else -> null
        }
    } else {
        recentPings(history, 1).lastOrNull()
    }

/** Ping (ms) setinggi batang penuh: ping tertinggi di riwayat, paling rendah 150 ms agar ping kecil tetap terlihat kecil. */
fun pingBarTop(pings: List<Int>): Int = maxOf(150, pings.maxOrNull() ?: 0)

/** Kunci urut "menurut ping" untuk angka yang tampil ([shownPing]); gagal dan belum diuji di belakang. */
fun pingSortKey(shown: Int?): Int = shown?.takeIf { it > 0 } ?: Int.MAX_VALUE

/**
 * Ping di dock: hasil tes manual [tested] sampai mode otomatis menguji lagi, yaitu riwayat akun aktif berubah
 * dari [historyAtTest]. [history] null = tidak ada satu akun aktif yang diuji otomatis (Manual, Load Balance).
 */
fun dockPing(tested: Int?, historyAtTest: String?, history: String?): Int? =
    if (history == null || (tested != null && history == historyAtTest)) tested else recentPings(history, 1).lastOrNull()?.takeIf { it > 0 }
