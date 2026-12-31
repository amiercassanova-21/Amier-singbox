package moe.matsuri.nb4a.utils

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.drawable.Drawable
import androidx.appcompat.content.res.AppCompatResources
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ktx.Logs
import java.io.File

// SagerNet Class

const val KB = 1024L
const val MB = KB * 1024
const val GB = MB * 1024

/** Berkas dasbor MetaCubeXD & WebView dari versi lama (sampai 0.9.14), sudah tidak dipakai. */
fun SagerNet.removeOldDashboard() {
    try {
        listOf("metacubexd", "metacubexd.version.txt").forEach { File(filesDir, it).deleteRecursively() }
        filesDir.parentFile?.listFiles { f -> f.name.startsWith("app_webview") || f.name.startsWith("app_hws_webview") }
            ?.forEach { it.deleteRecursively() }
        val store = DataStore.configurationStore
        listOf("enableClashAPI", "yacdURL", "amierClashSecret").filter { store.getString(it) != null || store.getBoolean(it) != null }
            .forEach { store.remove(it) }
    } catch (e: Exception) {
        Logs.e(e)
    }
}

// Context utils

@SuppressLint("DiscouragedApi")
fun Context.getDrawableByName(name: String?): Drawable? {
    val resourceId: Int = resources.getIdentifier(name, "drawable", packageName)
    return AppCompatResources.getDrawable(this, resourceId)
}

// Traffic display

fun Long.toBytesString(): String {
    val size = this.toDouble()
    return when {
        this >= GB -> String.format("%.2f GiB", size / GB)
        this >= MB -> String.format("%.2f MiB", size / MB)
        this >= KB -> String.format("%.2f KiB", size / KB)
        else -> "$this Bytes"
    }
}

// List

fun String.listByLineOrComma(): List<String> = this.split(",", "\n").map { it.trim() }.filter { it.isNotEmpty() }
