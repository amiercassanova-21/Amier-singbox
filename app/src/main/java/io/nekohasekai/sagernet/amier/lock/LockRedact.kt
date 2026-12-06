package io.nekohasekai.sagernet.amier.lock

import io.nekohasekai.sagernet.fmt.AbstractBean
import java.lang.reflect.Modifier

/**
 * Penyamaran profil terkunci: semua kolom teks dikosongkan (uuid, password, kunci, sni, path…),
 * kecuali nama dan alamat server. Angka & sakelar (port, alterId/VLESS, versi protokol, mux)
 * tetap, supaya jenis profil dan keputusan plugin tetap benar walau isinya tersegel.
 */
object LockRedact {
    private val keep = setOf("name", "serverAddress")

    fun <T : AbstractBean> redact(full: T): T {
        var cls: Class<*>? = full.javaClass
        while (cls != null && cls != Any::class.java) {
            for (f in cls.declaredFields) {
                val m = f.modifiers
                if (Modifier.isStatic(m) || Modifier.isTransient(m) || f.type != String::class.java || f.name in keep) continue
                f.isAccessible = true
                if (f.get(full) != null) f.set(full, "")
            }
            cls = cls.superclass
        }
        return full
    }
}
