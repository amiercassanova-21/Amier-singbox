package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.hotspot.AmierHotspot

/** Folder WebDAV untuk backup. Bawaan Amier; pengguna lama MeowBox tetap di folder lamanya. */
object WebDavFolder {
    const val DEFAULT = "AmierSingbox"
    const val LEGACY = "MeowBox"

    /**
     * true bila [url] memakai `http://` ke internet: kata sandi dan isi cadangan bisa dibaca di jalan.
     * Server di jaringan rumah (alamat privat, `.local`, nama tanpa titik) tetap boleh.
     */
    fun leaksPassword(url: String): Boolean {
        if (!url.trim().startsWith("http://", ignoreCase = true)) return false
        val host = url.trim().substring("http://".length).substringBefore('/').substringBefore('?').substringBefore('#')
            .substringAfterLast('@').let { if (it.startsWith("[")) it.substringBefore(']') + "]" else it.substringBefore(':') }
            .lowercase()
        val local = host == "[::1]" || !host.contains('.') && !host.startsWith("[") || host.endsWith(".local") ||
            host.matches(Regex("127(\\.\\d{1,3}){3}")) || (host.split('.').size == 4 && host.split('.').all { it.toIntOrNull() != null } && AmierHotspot.isPrivate(host))
        return !local
    }

    fun resolve(stored: String?): String = stored.orEmpty().trim().trim('/').ifBlank { DEFAULT }

    /**
     * Migrasi sekali (saat aplikasi dibuka pertama kali setelah update): bila server sudah diatur tapi
     * folder belum pernah diisi, kembalikan "MeowBox" agar backup lama tetap terbaca. null = tidak perlu disimpan.
     */
    fun legacyFolder(storedPath: String?, server: String?, migrated: Boolean): String? =
        if (!migrated && storedPath == null && !server.isNullOrBlank()) LEGACY else null
}
