package io.nekohasekai.sagernet.ktx

import io.nekohasekai.sagernet.database.DataStore
import java.io.InputStream
import java.io.OutputStream
import libcore.Libcore

object Logs {

    private const val LEVEL_ERROR = 2
    private const val LEVEL_WARN = 3
    private const val LEVEL_INFO = 4
    private const val LEVEL_DEBUG = 5

    private fun shouldLog(level: Int): Boolean {
        val threshold = runCatching { DataStore.logLevel }.getOrDefault(LEVEL_WARN)
        return level <= threshold
    }

    private fun mkTag(): String {
        val stackTrace = Thread.currentThread().stackTrace
        val idx = if (stackTrace.size > 4) 4 else stackTrace.lastIndex
        return stackTrace[idx].className.substringAfterLast(".")
    }

    fun d(message: String) {
        if (!shouldLog(LEVEL_DEBUG)) return
        Libcore.nekoLogPrintln("[Debug] [${mkTag()}] $message")
    }

    fun d(message: String, exception: Throwable) {
        if (!shouldLog(LEVEL_DEBUG)) return
        Libcore.nekoLogPrintln("[Debug] [${mkTag()}] $message\n${exception.stackTraceToString()}")
    }

    fun i(message: String) {
        if (!shouldLog(LEVEL_INFO)) return
        Libcore.nekoLogPrintln("[Info] [${mkTag()}] $message")
    }

    fun i(message: String, exception: Throwable) {
        if (!shouldLog(LEVEL_INFO)) return
        Libcore.nekoLogPrintln("[Info] [${mkTag()}] $message\n${exception.stackTraceToString()}")
    }

    fun w(message: String) {
        if (!shouldLog(LEVEL_WARN)) return
        Libcore.nekoLogPrintln("[Warning] [${mkTag()}] $message")
    }

    fun w(message: String, exception: Throwable) {
        if (!shouldLog(LEVEL_WARN)) return
        Libcore.nekoLogPrintln("[Warning] [${mkTag()}] $message\n${exception.stackTraceToString()}")
    }

    fun w(exception: Throwable) {
        if (!shouldLog(LEVEL_WARN)) return
        Libcore.nekoLogPrintln("[Warning] [${mkTag()}] ${exception.stackTraceToString()}")
    }

    /**
     * Amier: galat saat membaca link/config. Pesannya sering mengutip link lengkap (kata sandi, token),
     * jadi yang dicatat hanya jenis galat dan letaknya.
     */
    fun parseError(exception: Throwable) {
        if (!shouldLog(LEVEL_WARN)) return
        Libcore.nekoLogPrintln("[Warning] [${mkTag()}] ${exception.javaClass.name} @ ${exception.stackTrace.firstOrNull { "nekohasekai" in it.className || "nb4a" in it.className }}")
    }

    fun e(message: String) {
        if (!shouldLog(LEVEL_ERROR)) return
        Libcore.nekoLogPrintln("[Error] [${mkTag()}] $message")
    }

    fun e(message: String, exception: Throwable) {
        if (!shouldLog(LEVEL_ERROR)) return
        Libcore.nekoLogPrintln("[Error] [${mkTag()}] $message\n${exception.stackTraceToString()}")
    }

    fun e(exception: Throwable) {
        if (!shouldLog(LEVEL_ERROR)) return
        Libcore.nekoLogPrintln("[Error] [${mkTag()}] ${exception.stackTraceToString()}")
    }
}

fun InputStream.use(out: OutputStream) {
    use { input ->
        out.use { output ->
            input.copyTo(output)
        }
    }
}
