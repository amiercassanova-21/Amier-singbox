package io.nekohasekai.sagernet.fmt.trusttunnel

import java.io.EOFException
import okio.Buffer
import okio.ByteString
import okio.ByteString.Companion.decodeBase64
import okio.ByteString.Companion.decodeHex

enum class TrustTunnelTlsProfile(val id: Byte) {
    CHROME(0x00),
    CHROME_CANARY(0x01),
    SAFARI(0x02),
    FIREFOX(0x03),
    OKHTTP(0x04),
    OPENSSL(0x05),
    BORINGSSL(0x06),
}

internal fun splitHostPort(address: String): Pair<String, Int>? {
    val trimmed = address.trim()
    if (trimmed.isEmpty()) return null
    val host: String
    val portStr: String
    if (trimmed.startsWith("[")) {
        val close = trimmed.indexOf(']')
        if (close <= 1 || close + 2 > trimmed.length || trimmed[close + 1] != ':') return null
        host = trimmed.substring(1, close)
        portStr = trimmed.substring(close + 2)
    } else {
        val colon = trimmed.lastIndexOf(':')
        if (colon <= 0 || colon != trimmed.indexOf(':')) return null
        host = trimmed.substring(0, colon)
        portStr = trimmed.substring(colon + 1)
    }
    val port = portStr.toIntOrNull() ?: return null
    if (port !in 1..65535 || host.isEmpty()) return null
    return host to port
}

internal fun joinHostPort(host: String, port: Int): String = if (host.contains(':') && !host.startsWith("[")) "[$host]:$port" else "$host:$port"

private fun Buffer.readQuicVarint(): Long {
    val first = readByte().toInt() and 0xFF
    val prefix = first ushr 6
    var value = (first and 0x3F).toLong()
    val extraBytes = (1 shl prefix) - 1
    repeat(extraBytes) {
        value = (value shl 8) or (readByte().toInt() and 0xFF).toLong()
    }
    return value
}

private fun Buffer.writeQuicVarint(value: Long) {
    require(value in 0L..0x3FFFFFFFFFFFFFFFL) { "QUIC varint out of range: $value" }
    when {
        value < 0x40L -> writeByte(value.toInt())
        value < 0x4000L -> writeShort((0x4000 or value.toInt()))
        value < 0x40000000L -> writeInt((0x80000000.toInt() or value.toInt()))
        else -> writeLong((0xC000000000000000UL.toLong() or value))
    }
}

data class TrustTunnelLink(
    val hostname: String,
    val addresses: List<String>,
    val customSni: String = "",
    val username: String,
    val password: String,
    val skipVerification: Boolean = false,
    val certificate: ByteString = ByteString.EMPTY,
    val http3: Boolean = false,
    val tlsProfile: TrustTunnelTlsProfile? = null,
    val name: String = "",
) {

    init {
        require(hostname.isNotEmpty()) { "missing hostname" }
        require(addresses.isNotEmpty()) { "missing addresses" }
        addresses.forEachIndexed { index, address ->
            require(splitHostPort(address) != null) { "address [$index] is invalid" }
        }
        require(username.isNotEmpty()) { "missing username" }
        require(password.isNotEmpty()) { "missing password" }
    }

    fun build(): String {
        val records = Buffer()
        records.writeRecord(TAG_VERSION, Buffer().also { it.writeQuicVarint(VERSION_WRITTEN) }.readByteArray())
        records.writeRecord(TAG_HOSTNAME, hostname)
        addresses.forEach { records.writeRecord(TAG_ADDRESSES, it) }
        if (customSni.isNotEmpty()) records.writeRecord(TAG_CUSTOM_SNI, customSni)
        records.writeRecord(TAG_USERNAME, username)
        records.writeRecord(TAG_PASSWORD, password)
        if (skipVerification) records.writeRecord(TAG_SKIP_VERIFICATION, byteArrayOf(1))
        if (certificate.size > 0) records.writeRecord(TAG_CERTIFICATE, certificate.toByteArray())
        if (http3) records.writeRecord(TAG_UPSTREAM_PROTOCOL, byteArrayOf(UPSTREAM_HTTP3))
        if (tlsProfile != null) records.writeRecord(TAG_TLS_PROFILE, byteArrayOf(tlsProfile.id))
        if (name.isNotEmpty()) records.writeRecord(TAG_NAME, name)
        val encoded = records.readByteString().base64Url().trimEnd('=')
        return "$SCHEME_PREFIX?$encoded"
    }

    companion object {
        private const val SCHEME_PREFIX = "tt://"

        private const val TAG_VERSION = 0x00L
        private const val TAG_HOSTNAME = 0x01L
        private const val TAG_ADDRESSES = 0x02L
        private const val TAG_CUSTOM_SNI = 0x03L
        private const val TAG_USERNAME = 0x05L
        private const val TAG_PASSWORD = 0x06L
        private const val TAG_SKIP_VERIFICATION = 0x07L
        private const val TAG_CERTIFICATE = 0x08L
        private const val TAG_UPSTREAM_PROTOCOL = 0x09L
        private const val TAG_CLIENT_RANDOM_PREFIX = 0x0BL
        private const val TAG_NAME = 0x0CL
        private const val TAG_SUBSCRIPTION_URL = 0x0EL
        private const val TAG_CLIENT_RANDOM_AUTH_KEY = 0x0FL
        private const val TAG_TLS_PROFILE = 0x10L

        private const val VERSION_WRITTEN = 1L
        private const val VERSION_MAX_SUPPORTED = 2L

        private const val BOOL_FALSE: Byte = 0
        private const val BOOL_TRUE: Byte = 1
        private const val UPSTREAM_HTTP2: Byte = 1
        private const val UPSTREAM_HTTP3: Byte = 2
        private const val MAX_RANDOM_LENGTH = 32

        fun parse(link: String): TrustTunnelLink {
            require(link.startsWith(SCHEME_PREFIX)) { "schema is not tt" }
            val encoded = link.removePrefix(SCHEME_PREFIX).removePrefix("?")
            val records = encoded.decodeBase64()
                ?.let { Buffer().write(it) }
                ?: throw IllegalArgumentException("invalid base64")

            var hostname = ""
            val addresses = mutableListOf<String>()
            var customSni = ""
            var username = ""
            var password = ""
            var skipVerification = false
            var certificate = ByteString.EMPTY
            var http3 = false
            var tlsProfile: TrustTunnelTlsProfile? = null
            var name = ""
            var subscriptionUrl: String? = null
            try {
                while (!records.exhausted()) {
                    val tag = records.readQuicVarint()
                    val length = records.readQuicVarint()
                    require(length <= records.size) { "invalid length of tag $tag: $length" }
                    val value = records.readByteString(length)
                    when (tag) {
                        TAG_VERSION -> {
                            val version = Buffer().write(value).readQuicVarint()
                            require(version <= VERSION_MAX_SUPPORTED) { "unsupported version: $version" }
                        }

                        TAG_HOSTNAME -> hostname = value.strictUtf8(tag)

                        TAG_ADDRESSES -> {
                            val address = value.strictUtf8(tag)
                            require(splitHostPort(address) != null) { "invalid address: $address" }
                            addresses += address
                        }

                        TAG_CUSTOM_SNI -> customSni = value.strictUtf8(tag)

                        TAG_USERNAME -> username = value.strictUtf8(tag)

                        TAG_PASSWORD -> password = value.strictUtf8(tag)

                        TAG_SKIP_VERIFICATION -> skipVerification = value.bool(tag)

                        TAG_CERTIFICATE -> certificate = value

                        TAG_UPSTREAM_PROTOCOL -> {
                            http3 = when (val protocol = value.singleByte(tag)) {
                                UPSTREAM_HTTP2 -> false
                                UPSTREAM_HTTP3 -> true
                                else -> throw IllegalArgumentException("invalid upstream protocol: $protocol")
                            }
                        }

                        TAG_NAME -> name = value.strictUtf8(tag)

                        TAG_SUBSCRIPTION_URL -> {
                            val url = value.strictUtf8(tag)
                            require(url.startsWith("https://")) { "subscription URL is not https: $url" }
                            subscriptionUrl = url
                        }

                        TAG_CLIENT_RANDOM_PREFIX -> {
                            val parts = value.strictUtf8(tag).split("/")
                            require(parts.size <= 2) { "invalid random prefix format" }
                            parts.forEach {
                                val decoded = it.decodeHex()
                                require(decoded.size <= MAX_RANDOM_LENGTH) { "invalid random length" }
                            }
                        }

                        TAG_CLIENT_RANDOM_AUTH_KEY -> value.strictUtf8(tag).decodeHex()

                        TAG_TLS_PROFILE -> {
                            val id = value.singleByte(tag)
                            tlsProfile = TrustTunnelTlsProfile.values().firstOrNull { it.id == id }
                                ?: throw IllegalArgumentException("invalid TLS profile ID: ${id.toInt() and 0xFF}")
                        }

                        else -> Unit
                    }
                }
            } catch (_: EOFException) {
                throw IllegalArgumentException("truncated record")
            }
            val hasServer = hostname.isNotEmpty() && addresses.isNotEmpty() &&
                username.isNotEmpty() && password.isNotEmpty()
            require(hasServer || subscriptionUrl == null) { "subscription-only links are not supported" }
            return TrustTunnelLink(
                hostname = hostname,
                addresses = addresses,
                customSni = customSni,
                username = username,
                password = password,
                skipVerification = skipVerification,
                certificate = certificate,
                http3 = http3,
                tlsProfile = tlsProfile,
                name = name,
            )
        }

        private fun ByteString.singleByte(tag: Long): Byte {
            require(size == 1) { "invalid length of tag $tag: $size" }
            return this[0]
        }

        private fun ByteString.bool(tag: Long): Boolean = when (val b = singleByte(tag)) {
            BOOL_FALSE -> false
            BOOL_TRUE -> true
            else -> throw IllegalArgumentException("invalid boolean of tag $tag: $b")
        }

        private fun ByteString.strictUtf8(tag: Long): String = try {
            toByteArray().decodeToString(throwOnInvalidSequence = true)
        } catch (_: CharacterCodingException) {
            throw IllegalArgumentException("invalid UTF-8 in tag $tag")
        }

        private fun Buffer.writeRecord(tag: Long, value: String) {
            writeRecord(tag, value.encodeToByteArray())
        }

        private fun Buffer.writeRecord(tag: Long, value: ByteArray) {
            writeQuicVarint(tag)
            writeQuicVarint(value.size.toLong())
            write(value)
        }
    }
}
