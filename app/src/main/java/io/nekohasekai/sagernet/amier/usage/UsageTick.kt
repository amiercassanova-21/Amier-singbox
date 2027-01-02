package io.nekohasekai.sagernet.amier.usage

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay

private const val REFRESH_MS = 5_000L

/**
 * Angka yang naik saat layar dibuka dan tiap 5 detik selama terlihat, untuk membaca ulang pemakaian.
 * Pemakaian ditulis proses VPN; kabar Room antarproses bisa berhenti sampai (layar lama di latar belakang),
 * sehingga angka di layar tertahan walau datanya sudah tersimpan.
 */
@Composable
fun rememberUsageTick(): Int {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                tick++
                delay(REFRESH_MS)
            }
        }
    }
    return tick
}
