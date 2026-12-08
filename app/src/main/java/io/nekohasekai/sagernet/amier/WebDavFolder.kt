package io.nekohasekai.sagernet.amier

/** Folder WebDAV untuk backup. Bawaan Amier; pengguna lama MeowBox tetap di folder lamanya. */
object WebDavFolder {
    const val DEFAULT = "AmierSingbox"
    const val LEGACY = "MeowBox"

    fun resolve(stored: String?): String = stored.orEmpty().trim().trim('/').ifBlank { DEFAULT }

    /**
     * Migrasi sekali (saat aplikasi dibuka pertama kali setelah update): bila server sudah diatur tapi
     * folder belum pernah diisi, kembalikan "MeowBox" agar backup lama tetap terbaca. null = tidak perlu disimpan.
     */
    fun legacyFolder(storedPath: String?, server: String?, migrated: Boolean): String? =
        if (!migrated && storedPath == null && !server.isNullOrBlank()) LEGACY else null
}
