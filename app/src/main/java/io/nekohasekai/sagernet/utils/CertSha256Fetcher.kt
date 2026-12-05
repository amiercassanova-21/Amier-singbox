package io.nekohasekai.sagernet.utils

import io.nekohasekai.sagernet.ktx.isIpAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.security.MessageDigest
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.SNIHostName
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocket
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Fetches the leaf TLS certificate SHA-256 fingerprint (hex) directly from a server,
 * compatible with both Xray-core (`pinnedPeerCertSha256`) and sing-box (`certificate_sha256`).
 */
object CertSha256Fetcher {

    private const val TIMEOUT_MS = 8_000

    suspend fun fetchTlsCertSha256(
        host: String,
        port: Int,
        sni: String? = null,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanHost = host.trim()
            require(cleanHost.isNotEmpty()) { "Server address is empty" }
            require(port in 1..65535) { "Invalid server port: $port" }

            val trustAll = arrayOf<TrustManager>(
                object : X509TrustManager {
                    override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
                    override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
                    override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
                },
            )
            val sslContext = SSLContext.getInstance("TLS")
            sslContext.init(null, trustAll, SecureRandom())

            val effectiveSni = sni?.trim()?.takeIf { it.isNotEmpty() }
                ?: cleanHost.takeIf { !it.isIpAddress() }

            var rawSocket: Socket? = null
            var sslSocket: SSLSocket? = null
            try {
                rawSocket = Socket().apply {
                    connect(InetSocketAddress(cleanHost, port), TIMEOUT_MS)
                    soTimeout = TIMEOUT_MS
                }
                sslSocket = (sslContext.socketFactory.createSocket(
                    rawSocket,
                    effectiveSni ?: cleanHost,
                    port,
                    true,
                ) as SSLSocket).apply {
                    soTimeout = TIMEOUT_MS
                    if (!effectiveSni.isNullOrEmpty() && !effectiveSni.isIpAddress()) {
                        val params = sslParameters
                        params.serverNames = listOf(SNIHostName(effectiveSni))
                        sslParameters = params
                    }
                    startHandshake()
                }
                val cert = sslSocket.session.peerCertificates.firstOrNull()
                    ?: error("No peer certificate received from $cleanHost:$port")
                val digest = MessageDigest.getInstance("SHA-256").digest(cert.encoded)
                digest.joinToString("") { "%02x".format(it) }
            } finally {
                runCatching { sslSocket?.close() }
                runCatching { rawSocket?.close() }
            }
        }
    }
}
