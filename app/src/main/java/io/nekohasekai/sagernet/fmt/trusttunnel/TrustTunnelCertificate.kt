package io.nekohasekai.sagernet.fmt.trusttunnel

import okio.Buffer
import okio.ByteString
import okio.ByteString.Companion.decodeBase64

private const val PEM_TYPE_CERTIFICATE = "CERTIFICATE"
private const val ASN1_SEQUENCE: Byte = 0x30
private const val ASN1_LONG_FORM_FLAG = 0x80
private const val ASN1_LONG_FORM_LENGTH_SIZE_MASK = 0x7F
private const val ASN1_MAX_LENGTH_SIZE = 3

private fun encodePemBlock(type: String, der: ByteString): String {
    val b64 = der.base64()
    val sb = StringBuilder()
    sb.append("-----BEGIN ").append(type).append("-----\n")
    var i = 0
    while (i < b64.length) {
        val end = minOf(i + 64, b64.length)
        sb.append(b64, i, end).append('\n')
        i = end
    }
    sb.append("-----END ").append(type).append("-----\n")
    return sb.toString()
}

private fun decodePemBlocks(pem: String): List<ByteString> {
    val regex = Regex("""-----BEGIN [^-]+-----([\s\S]*?)-----END [^-]+-----""")
    val out = mutableListOf<ByteString>()
    for (m in regex.findAll(pem)) {
        val body = m.groupValues[1].replace(Regex("""\s+"""), "")
        val decoded = body.decodeBase64() ?: continue
        out += decoded
    }
    return out
}

internal fun certificateChainToPem(chain: ByteString): String = splitDerCertificates(chain).joinToString("") { encodePemBlock(PEM_TYPE_CERTIFICATE, it) }

internal fun pemToCertificateChain(pem: String): ByteString {
    val certificates = decodePemBlocks(pem)
    require(certificates.isNotEmpty()) { "no PEM block in certificate" }
    val chain = Buffer()
    certificates.forEach { chain.write(it) }
    return chain.readByteString()
}

internal fun splitDerCertificates(chain: ByteString): List<ByteString> {
    val certificates = mutableListOf<ByteString>()
    var start = 0
    while (start < chain.size) {
        require(chain[start] == ASN1_SEQUENCE) { "no ASN.1 SEQUENCE at offset $start" }
        var cursor = start + 1
        require(cursor < chain.size) { "truncated DER certificate" }
        val lengthByte = chain[cursor++].toInt() and 0xFF
        val bodyLength = if (lengthByte and ASN1_LONG_FORM_FLAG == 0) {
            lengthByte
        } else {
            val lengthSize = lengthByte and ASN1_LONG_FORM_LENGTH_SIZE_MASK
            require(lengthSize in 1..ASN1_MAX_LENGTH_SIZE && cursor + lengthSize <= chain.size) {
                "invalid ASN.1 length at offset $start"
            }
            var length = 0
            repeat(lengthSize) { length = (length shl 8) or (chain[cursor++].toInt() and 0xFF) }
            length
        }
        val end = cursor + bodyLength
        require(end <= chain.size) { "truncated DER certificate" }
        certificates += chain.substring(start, end)
        start = end
    }
    return certificates
}
