package moe.matsuri.nb4a.plugin

import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.ProviderInfo
import android.content.pm.Signature
import android.net.Uri
import android.os.Build
import android.widget.Toast
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ktx.Logs
import io.nekohasekai.sagernet.plugin.PluginManager.loadString
import io.nekohasekai.sagernet.utils.PackageCache
import java.security.MessageDigest

enum class PluginPublisher(
    val authoritiesPrefix: String,
    val displayName: String,
    val trustedCertificates: Set<String>,
) {
    MEOWBOX(
        "moe.meowbox.plugin.",
        "MeowBox",
        setOf("8515bd56b897039c98329ef2d5747bb18b5167a2e66f206639b8b7479b842f67"),
    ),
    HUSI(
        "fr.husi.plugin.",
        "husi",
        setOf("55d8507c1b28d64236004ebb5da704e37ace3f102e9f90c6e4ec4182cd390e9e"),
    ),
    EXCLAVE(
        "com.github.dyhkwong.",
        "Exclave",
        setOf("e9fe39e1ce254c50c2f9470a757b378c0b7cc536119867f7691405b592e6994b"),
    ),
    SAGERNET(
        "io.nekohasekai.sagernet.plugin.",
        "SagerNet",
        setOf(
            "32250a4b5f3a6733df57a3b9ec16c38d2c7fc5f2f693a9636f8f7b3be3549641",
            "b7baa7fb895988eb731adb41882b53ade139f77de537b7c011ec33bd9677cbae",
        ),
    ),
    MATSURI(
        "moe.matsuri.exe.",
        "Matsuri",
        setOf("35762758ce86a6ec297d9ccac689469bc43b9fed8ae1b27f100a86bbac00a055"),
    ),
    ;

    companion object {
        fun ofAuthority(authority: String): PluginPublisher? = values().firstOrNull { authority.startsWith(it.authoritiesPrefix) }
    }
}

object Plugins {
    const val AUTHORITIES_PREFIX_MEOWBOX_EXE = "moe.meowbox.plugin."
    const val AUTHORITIES_PREFIX_HUSI_EXE = "fr.husi.plugin."
    const val AUTHORITIES_PREFIX_EXCLAVE_EXE = "com.github.dyhkwong."
    const val AUTHORITIES_PREFIX_SEKAI_EXE = "io.nekohasekai.sagernet.plugin."
    const val AUTHORITIES_PREFIX_NEKO_EXE = "moe.matsuri.exe."

    const val ACTION_NATIVE_PLUGIN = "io.nekohasekai.sagernet.plugin.ACTION_NATIVE_PLUGIN"

    const val METADATA_KEY_ID = "io.nekohasekai.sagernet.plugin.id"
    const val METADATA_KEY_EXECUTABLE_PATH = "io.nekohasekai.sagernet.plugin.executable_path"

    private val ownCertificates: Set<String> by lazy {
        SagerNet.application.packageManager.signingCertificates(SagerNet.application.packageName)
    }

    private fun customPrefixes(): List<String> = DataStore.customPluginPrefix
        .lines()
        .map { it.trim() }
        .filter { it.isNotEmpty() && it != "." }

    fun isExe(pkg: PackageInfo): Boolean {
        if (pkg.providers?.isEmpty() == true) return false
        val provider = pkg.providers?.get(0) ?: return false
        val auth = provider.authority ?: return false
        return isTrusted(auth, pkg.packageName)
    }

    /** Hanya plugin bertanda tangan penerbitnya (atau berawalan yang diizinkan pengguna) yang boleh dijalankan. */
    private fun isTrusted(auth: String, packageName: String): Boolean {
        val publisher = PluginPublisher.ofAuthority(auth)
            ?: return customPrefixes().any { auth.startsWith(it) }

        val trusted = publisher.trustedCertificates + ownCertificates
        val certs = SagerNet.application.packageManager.signingCertificates(packageName)
        if (certs.none { it in trusted }) {
            Logs.w("plugin $packageName was not signed by ${publisher.displayName}: $certs")
            return false
        }
        return true
    }

    fun preferExePrefix(): String = AUTHORITIES_PREFIX_HUSI_EXE

    fun isUsingMatsuriExe(pluginId: String): Boolean {
        getPlugin(pluginId)?.apply {
            if (authority.startsWith(AUTHORITIES_PREFIX_NEKO_EXE)) {
                return true
            }
        }
        return false
    }

    fun displayExeProvider(pkgName: String): String {
        PluginPublisher.ofAuthority(pkgName)?.let { return it.displayName }
        if (customPrefixes().any { pkgName.startsWith(it) }) return "Custom"
        return "Unknown"
    }

    fun getPlugin(pluginId: String): ProviderInfo? {
        if (pluginId.isBlank()) return null
        getPluginExternal(pluginId)?.let { return it }
        return ProviderInfo().apply { authority = AUTHORITIES_PREFIX_HUSI_EXE }
    }

    fun getPluginExternal(pluginId: String): ProviderInfo? {
        if (pluginId.isBlank()) return null

        var providers = getExtPluginOld(pluginId)
        if (providers.isEmpty()) providers = getExtPluginNew(pluginId)
        if (providers.isEmpty()) return null

        if (providers.size > 1) {
            for (publisher in PluginPublisher.values()) {
                val matched = providers.filter { it.authority.startsWith(publisher.authoritiesPrefix) }
                if (matched.isNotEmpty()) {
                    providers = matched
                    break
                }
            }
        }

        if (providers.size > 1) {
            val message = "Conflicting plugins found from: ${providers.joinToString { it.packageName }}"
            Toast.makeText(SagerNet.application, message, Toast.LENGTH_LONG).show()
        }

        return providers[0]
    }

    private fun getExtPluginNew(pluginId: String): List<ProviderInfo> {
        PackageCache.awaitLoadSync()
        val pkgs = PackageCache.installedPluginPackages
            .map { it.value }
            .filter { it.providers?.get(0)?.loadString(METADATA_KEY_ID) == pluginId }
        return pkgs.mapNotNull { it.providers?.get(0) }
    }

    private fun buildUri(id: String, auth: String) = Uri.Builder()
        .scheme("plugin")
        .authority(auth)
        .path("/$id")
        .build()

    private fun getExtPluginOld(pluginId: String): List<ProviderInfo> {
        var flags = PackageManager.GET_META_DATA
        if (Build.VERSION.SDK_INT >= 24) {
            flags = flags or PackageManager.MATCH_DIRECT_BOOT_UNAWARE or PackageManager.MATCH_DIRECT_BOOT_AWARE
        }
        val listMeowBox = SagerNet.application.packageManager.queryIntentContentProviders(
            Intent(ACTION_NATIVE_PLUGIN, buildUri(pluginId, "moe.meowbox")),
            flags,
        )
        val listHusi = SagerNet.application.packageManager.queryIntentContentProviders(
            Intent(ACTION_NATIVE_PLUGIN, buildUri(pluginId, "fr.husi")),
            flags,
        )
        val list1 = SagerNet.application.packageManager.queryIntentContentProviders(
            Intent(ACTION_NATIVE_PLUGIN, buildUri(pluginId, "io.nekohasekai.sagernet")),
            flags,
        )
        val list2 = SagerNet.application.packageManager.queryIntentContentProviders(
            Intent(ACTION_NATIVE_PLUGIN, buildUri(pluginId, "moe.matsuri.lite")),
            flags,
        )
        return (listMeowBox + listHusi + list1 + list2).mapNotNull {
            it.providerInfo
        }.distinctBy { it.packageName }.filter { it.exported && isTrusted(it.authority.orEmpty(), it.packageName) }
    }
}

private fun PackageManager.signingCertificates(packageName: String): Set<String> {
    val signatures: Array<Signature>? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = getPackageInfo(
                packageName,
                PackageManager.GET_SIGNING_CERTIFICATES,
            ).signingInfo
            if (signingInfo?.hasMultipleSigners() == true) {
                signingInfo.apkContentsSigners
            } else {
                signingInfo?.signingCertificateHistory
            }
        } else {
            @Suppress("DEPRECATION")
            getPackageInfo(packageName, PackageManager.GET_SIGNATURES).signatures
        }
    } catch (e: PackageManager.NameNotFoundException) {
        Logs.w(e)
        return emptySet()
    }

    val md = MessageDigest.getInstance("SHA-256")
    return signatures.orEmpty().mapTo(HashSet()) { sig ->
        md.reset()
        md.digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }
    }
}
