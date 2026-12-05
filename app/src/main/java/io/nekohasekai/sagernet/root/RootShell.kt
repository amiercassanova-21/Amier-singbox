package io.nekohasekai.sagernet.root

import android.content.Context
import com.topjohnwu.superuser.Shell
import io.nekohasekai.sagernet.ktx.Logs
import java.io.File

/**
 * Root command runner backed by libsu's persistent root Shell.
 */
object RootShell {

    const val ROOT_RUNTIME_DIR = "root_runtime"

    data class Result(val code: Int, val output: String) {
        val success: Boolean get() = code == 0
    }

    /** Write [script] to `<filesDir>/root_runtime/<name>` and run it as root. */
    fun runScript(context: Context, name: String, script: String): Result {
        val dir = File(context.filesDir, ROOT_RUNTIME_DIR).apply { mkdirs() }
        val file = File(dir, name).apply {
            writeText(script)
            setReadable(false, false)
            setReadable(true, true)
            setWritable(false, false)
            setWritable(true, true)
        }
        val safePath = file.absolutePath.replace("'", "'\\''")
        val cmd = "if command -v timeout >/dev/null 2>&1; then timeout -s TERM -k 2 25 sh '$safePath'; else sh '$safePath'; fi"
        return exec(cmd, logFailure = true)
    }

    /** Run a short inline root command without rewriting script files on disk. */
    fun runInline(command: String, timeoutSeconds: Long = 10, logFailure: Boolean = true): Result {
        val safeCmd = command.replace("'", "'\\''")
        val bounded = if (timeoutSeconds > 0) {
            "if command -v timeout >/dev/null 2>&1; then timeout -s TERM -k 2 $timeoutSeconds sh -c '$safeCmd'; else $command; fi"
        } else {
            command
        }
        return exec(bounded, logFailure = logFailure)
    }

    private fun exec(command: String, logFailure: Boolean = true): Result {
        return try {
            // Ensure RootClient's default libsu Shell.Builder (FLAG_MOUNT_MASTER) is initialized.
            RootClient.rootAvailable
            val shell = Shell.getShell()
            if (!shell.isRoot) {
                if (logFailure) Logs.w("RootShell: root permission not granted")
                return Result(-1, "root permission not granted")
            }
            val output = ArrayList<String>()
            val res = shell.newJob().add(command).to(output, output).exec()
            val result = Result(res.code, output.joinToString("\n"))
            if (!result.success && logFailure) {
                Logs.w("RootShell: root command exited ${result.code}: ${result.output.trim()}")
            }
            result
        } catch (e: Exception) {
            if (e is InterruptedException) Thread.currentThread().interrupt()
            if (logFailure) Logs.e("RootShell: root command failed", e)
            Result(-1, e.javaClass.simpleName)
        }
    }
}
