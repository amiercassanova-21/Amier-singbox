package io.nekohasekai.sagernet.amier.settings

import android.os.Build
import io.nekohasekai.sagernet.SagerNet

/** "DNS Pribadi" Android yang diisi nama server: terenkripsi, jadi melewati DNS pilihan dan blokir iklan aplikasi ini. */
object PrivateDns {
    /** Nama servernya, atau null bila mati, otomatis, atau tidak ada di versi Android ini. */
    fun host(): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return null
        return runCatching {
            val connectivity = SagerNet.connectivity
            connectivity.getLinkProperties(connectivity.activeNetwork)?.privateDnsServerName
        }.getOrNull()
    }
}
