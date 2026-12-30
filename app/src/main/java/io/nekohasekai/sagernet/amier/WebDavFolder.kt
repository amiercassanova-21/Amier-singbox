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
        val v4 = host.split('.').map { it.toIntOrNull() }
        val local = when {
            host.startsWith("[") -> host == "[::1]" || host.matches(Regex("\\[(f[cd]|fe[89ab])[0-9a-f:]+]"))
            '.' !in host -> true
            v4.size == 4 && null !in v4 -> v4[0] == 127 || AmierHotspot.isPrivate(host) || (v4[0] == 100 && v4[1]!! in 64..127)
            else -> listOf(".local", ".lan", ".internal", ".home.arpa").any(host::endsWith)
        }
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
