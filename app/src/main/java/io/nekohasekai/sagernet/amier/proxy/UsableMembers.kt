package io.nekohasekai.sagernet.amier.proxy

/**
 * Anggota grup otomatis yang bisa dijalankan. Satu akun tanpa plugin menggagalkan seluruh VPN, jadi akun itu dilewati;
 * bila tidak ada yang tersisa, daftar aslinya dipakai supaya pesan "plugin tidak ada" tetap muncul.
 */
fun <T> usableMembers(members: List<T>, ready: (T) -> Boolean): List<T> = members.filter(ready).ifEmpty { members }
