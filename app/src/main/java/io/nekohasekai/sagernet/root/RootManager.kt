package io.nekohasekai.sagernet.root

import io.nekohasekai.sagernet.ktx.Logs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

/**
 * Detects whether the device grants root access via libsu.
 */
object RootManager {

    fun cachedRoot(): Boolean = RootClient.rootAvailable.value ?: false

    fun isRootAvailable(forceRefresh: Boolean = false): Boolean {
        if (!forceRefresh) RootClient.rootAvailable.value?.let { return it }
        return runBlocking(Dispatchers.IO) {
            refresh()
        }
    }

    suspend fun refresh(): Boolean = withContext(Dispatchers.IO) {
        try {
            val isRoot = RootClient.checkRootAvailable()
            Logs.i("RootManager: root available = $isRoot")
            isRoot
        } catch (e: Exception) {
            Logs.w("RootManager: root probe failed", e)
            false
        }
    }
}
