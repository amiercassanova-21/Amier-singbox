package io.nekohasekai.sagernet.amier.proxy

/** Tampilan akun di layar Proxy. Urutan tidak boleh diubah: yang disimpan adalah nomor urutnya. */
enum class AccountLayout(val columns: Int, private val nameFit: Int = Int.MAX_VALUE) {
    LIST(1),
    CARD(2),
    COMPACT(3, 12),
    DENSE(4, 9),
    MINI(5, 8),
    ;

    /** Baris nama, sama untuk semua kartu supaya tingginya rata; dua baris hanya bila ada nama yang panjang. */
    fun nameLines(names: List<String>): Int = if (names.any { it.length > nameFit }) 2 else 1

    companion object {
        val DEFAULT = CARD
        fun from(stored: Int): AccountLayout = entries.getOrElse(stored) { DEFAULT }
    }
}
