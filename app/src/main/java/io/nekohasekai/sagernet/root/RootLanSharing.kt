package io.nekohasekai.sagernet.root

import android.content.Context
import io.nekohasekai.sagernet.database.DataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

object RootLanSharing {

    @Volatile
    private var lanSharingStarted = false
    private var lanShareJob: Job? = null

    fun startClientSharing(context: Context): Boolean {
        if (DataStore.rootLanSharing && RootManager.isRootAvailable()) {
            if (lanShareJob != null) return false
            lanSharingStarted = true
            lanShareJob = CoroutineScope(Dispatchers.IO).launch {
                RootProxyManager.startClientSharing(context)
            }
        }
        return true
    }

    fun stopClientSharing(context: Context) {
        if (!lanSharingStarted) return
        lanSharingStarted = false
        runBlocking { lanShareJob?.cancelAndJoin() }
        lanShareJob = null
        RootProxyManager.stop(context)
    }
}
