package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.lock.PendingBodies
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PendingBodiesTest {
    @Test
    fun evictsOnlyOldestWhenFull() {
        val p = PendingBodies<Any>(capacity = 3)
        val keys = List(5) { Any() }
        keys.forEachIndexed { i, k -> p.put(k, "b$i") }
        assertNull(p.take(keys[0]))
        assertNull(p.take(keys[1]))
        assertEquals("b2", p.take(keys[2]))
        assertEquals("b4", p.take(keys[4]))
    }

    @Test
    fun keysAreByIdentity() {
        val p = PendingBodies<String>(capacity = 10)
        val a = String(charArrayOf('x')); val b = String(charArrayOf('x'))
        p.put(a, "A")
        assertNull(p.take(b))
        assertEquals("A", p.take(a))
        assertNull(p.take(a))
    }

    @Test
    fun discardRemovesGivenKeys() {
        val p = PendingBodies<Any>(capacity = 10)
        val k = Any(); p.put(k, "x"); p.discard(listOf(k))
        assertNull(p.take(k))
    }
}
