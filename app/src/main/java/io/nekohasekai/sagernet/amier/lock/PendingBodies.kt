package io.nekohasekai.sagernet.amier.lock

import java.util.IdentityHashMap

/** Peta identitas-objek → isi tersegel; bila penuh, yang TERTUA dibuang (bukan semuanya). */
class PendingBodies<K : Any>(private val capacity: Int) {
    private val map = IdentityHashMap<K, String>()
    private val order = ArrayDeque<K>()

    @Synchronized
    fun put(key: K, body: String) {
        if (map.put(key, body) == null) order.addLast(key)
        while (map.size > capacity) {
            val oldest = order.removeFirst()
            map.remove(oldest)
        }
    }

    @Synchronized
    fun take(key: K): String? {
        val v = map.remove(key) ?: return null
        order.removeAll { it === key }
        return v
    }

    @Synchronized
    fun discard(keys: Collection<K>) = keys.forEach { take(it) }
}
