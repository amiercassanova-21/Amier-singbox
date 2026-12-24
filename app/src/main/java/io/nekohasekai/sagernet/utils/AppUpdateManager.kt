package io.nekohasekai.sagernet.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import io.nekohasekai.sagernet.BuildConfig
import io.nekohasekai.sagernet.database.DataStore
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class AppReleaseInfo(
    val tagName: String,
    val name: String,
    val body: String,
    val htmlUrl: String,
    val isPrerelease: Boolean,
    val apkDownloadUrl: String?,
    val apkFileName: String?,
    val apkSizeBytes: Long,
)

sealed interface UpdateCheckResult {
    data class Available(val release: AppReleaseInfo) : UpdateCheckResult
    data object UpToDate : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

object AppUpdateManager {
    private const val RELEASES_API_URL =
        "https://api.github.com/repos/amiercassanova-21/Amier-singbox/releases?per_page=20"
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 20_000

    const val KEY_AUTO_CHECK = "app_update_auto_check"
    const val KEY_INCLUDE_PREVIEW = "app_update_include_preview"
    const val KEY_IGNORED_TAG = "app_update_ignored_tag"

    val isCurrentPreview: Boolean
        get() = BuildConfig.PRE_VERSION_NAME.isNotBlank()

    val currentDisplayVersion: String
        get() = BuildConfig.PRE_VERSION_NAME.ifBlank { "v${BuildConfig.VERSION_NAME}" }

    val defaultIncludePreview: Boolean
        get() = isCurrentPreview

    var autoCheckEnabled: Boolean
        get() = DataStore.configurationStore.getBoolean(KEY_AUTO_CHECK, true)
        set(value) = DataStore.configurationStore.putBoolean(KEY_AUTO_CHECK, value)

    var includePreview: Boolean
        get() = DataStore.configurationStore.getBoolean(KEY_INCLUDE_PREVIEW, defaultIncludePreview)
        set(value) = DataStore.configurationStore.putBoolean(KEY_INCLUDE_PREVIEW, value)

    var ignoredTag: String
        get() = DataStore.configurationStore.getString(KEY_IGNORED_TAG, "").orEmpty()
        set(value) = DataStore.configurationStore.putString(KEY_IGNORED_TAG, value)

    suspend fun checkForUpdate(
        includePreview: Boolean = this.includePreview,
        respectIgnored: Boolean = false,
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        try {
            val conn = (URL(RELEASES_API_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "AmierSingbox/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                conn.disconnect()
                return@withContext UpdateCheckResult.Error("HTTP $code")
            }
            val raw = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val releases = JSONArray(raw)
            var bestCandidate: AppReleaseInfo? = null

            for (i in 0 until releases.length()) {
                val obj = releases.optJSONObject(i) ?: continue
                if (obj.optBoolean("draft", false)) continue
                val prerelease = obj.optBoolean("prerelease", false)
                if (prerelease && !includePreview) continue

                val tag = obj.optString("tag_name").trim()
                if (tag.isEmpty()) continue
                if (!isNewerRelease(tag, prerelease, BuildConfig.VERSION_NAME, BuildConfig.PRE_VERSION_NAME)) {
                    continue
                }

                val info = parseRelease(obj, tag, prerelease)
                if (bestCandidate == null || compareReleaseOrder(info, bestCandidate) > 0) {
                    bestCandidate = info
                }
            }

            if (bestCandidate == null) {
                UpdateCheckResult.UpToDate
            } else if (respectIgnored && bestCandidate.tagName == ignoredTag) {
                UpdateCheckResult.UpToDate
            } else {
                UpdateCheckResult.Available(bestCandidate)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UpdateCheckResult.Error(e.localizedMessage ?: e.javaClass.simpleName)
        }
    }

    suspend fun downloadApk(
        context: Context,
        release: AppReleaseInfo,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
    ): File = withContext(Dispatchers.IO) {
        val url = release.apkDownloadUrl ?: error("No APK asset available")
        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        updatesDir.listFiles()?.forEach { it.delete() }

        val safeName = (release.apkFileName ?: "AmierSingbox-${release.tagName}.apk")
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
        val target = File(updatesDir, safeName)

        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = true
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = 30_000
            setRequestProperty("User-Agent", "AmierSingbox/${BuildConfig.VERSION_NAME}")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                error("HTTP $code")
            }
            val total = conn.contentLengthLong.takeIf { it > 0L } ?: release.apkSizeBytes
            conn.inputStream.use { input ->
                FileOutputStream(target).use { output ->
                    val buf = ByteArray(16 * 1024)
                    var downloaded = 0L
                    var lastReport = 0L
                    while (true) {
                        ensureActive()
                        val read = input.read(buf)
                        if (read == -1) break
                        output.write(buf, 0, read)
                        downloaded += read
                        val now = System.currentTimeMillis()
                        if (now - lastReport >= 100L || (total > 0L && downloaded >= total)) {
                            lastReport = now
                            onProgress(downloaded, total)
                        }
                    }
                    output.flush()
                    onProgress(downloaded, total.coerceAtLeast(downloaded))
                }
            }
            target
        } catch (e: Exception) {
            target.delete()
            throw e
        } finally {
            conn.disconnect()
        }
    }

    /**
     * Returns true if the installer intent was launched, or false if the user was redirected
     * to grant "Install unknown apps" permission first.
     */
    fun installApk(context: Context, apkFile: File): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val permIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}"),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(permIntent)
            return false
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${BuildConfig.APPLICATION_ID}.cache",
            apkFile,
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(installIntent)
        return true
    }

    private fun parseRelease(
        obj: JSONObject,
        tag: String,
        prerelease: Boolean,
    ): AppReleaseInfo {
        val assets = obj.optJSONArray("assets")
        val matchedAsset = pickBestApkAsset(assets)
        return AppReleaseInfo(
            tagName = tag,
            name = obj.optString("name").ifBlank { tag },
            body = obj.optString("body").trim(),
            htmlUrl = obj.optString("html_url").ifBlank {
                "https://github.com/amiercassanova-21/Amier-singbox/releases/tag/$tag"
            },
            isPrerelease = prerelease,
            apkDownloadUrl = matchedAsset?.optString("browser_download_url")?.takeIf { it.isNotBlank() },
            apkFileName = matchedAsset?.optString("name")?.takeIf { it.isNotBlank() },
            apkSizeBytes = matchedAsset?.optLong("size", -1L) ?: -1L,
        )
    }

    private fun pickBestApkAsset(assets: JSONArray?): JSONObject? {
        if (assets == null || assets.length() == 0) return null
        val apks = mutableListOf<JSONObject>()
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name")
            if (name.endsWith(".apk", ignoreCase = true)) {
                apks.add(asset)
            }
        }
        return apks.getOrNull(pickApkIndex(apks.map { it.optString("name") }, Build.SUPPORTED_ABIS.orEmpty().toList()))
    }

    /** Urutan APK yang cocok untuk HP ini; -1 bila semuanya khusus prosesor lain. */
    internal fun pickApkIndex(names: List<String>, abis: List<String>): Int {
        for (abi in abis) {
            val i = names.indexOfFirst { it.contains(abi, ignoreCase = true) }
            if (i >= 0) return i
        }
        return names.indexOfFirst { name -> KNOWN_ABIS.none { name.contains(it, ignoreCase = true) } }
    }

    private val KNOWN_ABIS = listOf("arm64-v8a", "armeabi-v7a", "x86")

    internal fun isNewerRelease(
        remoteTag: String,
        remotePrerelease: Boolean,
        currentVersionName: String,
        currentPreVersionName: String,
    ): Boolean {
        val remoteSemver = extractSemver(remoteTag)
        val currentSemver = extractSemver(currentPreVersionName.ifBlank { currentVersionName })

        val semverCmp = compareSemver(remoteSemver, currentSemver)
        if (semverCmp > 0) return true
        if (semverCmp < 0) return false

        val currentIsPreview = currentPreVersionName.isNotBlank()
        // Same base version: stable release supersedes preview build
        if (currentIsPreview && !remotePrerelease) return true
        // Same base version: preview does not supersede already-installed stable build
        if (!currentIsPreview && remotePrerelease) return false
        // Same base version & both stable: already on same version
        if (!currentIsPreview && !remotePrerelease) return false

        // Both preview on same base version: compare YYYYMMDD stamp (e.g. pre-1.5.5-20261205)
        if (remoteTag.equals(currentPreVersionName, ignoreCase = true)) return false
        val remoteDate = extractDateStamp(remoteTag)
        val currentDate = extractDateStamp(currentPreVersionName)
        if (remoteDate != null && currentDate != null) {
            return remoteDate > currentDate
        }
        return remoteTag > currentPreVersionName
    }

    private fun compareReleaseOrder(a: AppReleaseInfo, b: AppReleaseInfo): Int {
        val semverCmp = compareSemver(extractSemver(a.tagName), extractSemver(b.tagName))
        if (semverCmp != 0) return semverCmp
        if (a.isPrerelease != b.isPrerelease) return if (!a.isPrerelease) 1 else -1
        val dateA = extractDateStamp(a.tagName) ?: 0L
        val dateB = extractDateStamp(b.tagName) ?: 0L
        if (dateA != dateB) return dateA.compareTo(dateB)
        return a.tagName.compareTo(b.tagName)
    }

    private fun extractSemver(raw: String): List<Int> {
        val match = Regex("""(\d+)\.(\d+)(?:\.(\d+))?""").find(raw) ?: return listOf(0, 0, 0)
        return listOf(
            match.groupValues[1].toIntOrNull() ?: 0,
            match.groupValues[2].toIntOrNull() ?: 0,
            match.groupValues[3].toIntOrNull() ?: 0,
        )
    }

    private fun compareSemver(a: List<Int>, b: List<Int>): Int {
        for (i in 0 until 3) {
            val diff = a.getOrElse(i) { 0 }.compareTo(b.getOrElse(i) { 0 })
            if (diff != 0) return diff
        }
        return 0
    }

    private fun extractDateStamp(raw: String): Long? =
        Regex("""(\d{8})""").find(raw)?.groupValues?.getOrNull(1)?.toLongOrNull()
}
