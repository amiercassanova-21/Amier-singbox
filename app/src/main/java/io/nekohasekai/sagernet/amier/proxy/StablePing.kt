package io.nekohasekai.sagernet.amier.proxy

object StablePing {
    fun score(samples: List<Int>): Double? = 0.0
    fun choose(samples: Map<Long, List<Int>>, current: Long): Long? = -1L
    fun push(window: List<Int>, sample: Int): List<Int> = window
}
