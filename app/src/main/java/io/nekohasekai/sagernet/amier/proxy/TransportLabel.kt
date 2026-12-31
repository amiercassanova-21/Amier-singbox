package io.nekohasekai.sagernet.amier.proxy

/** Transport akun untuk kartu Proxy, misalnya "WS TLS"; pembeda akun yang nama dan protokolnya sama. */
fun transportLabel(type: String?, tls: Boolean, reality: Boolean, short: Boolean): String {
    val name = when (val t = type.orEmpty().lowercase()) {
        "", "tcp" -> "TCP"
        "grpc" -> "gRPC"
        "httpupgrade" -> if (short) "HUp" else "HTTPUpgrade"
        "xhttp", "splithttp" -> "XHTTP"
        "kcp" -> "mKCP"
        else -> t.uppercase()
    }
    return when {
        reality -> "$name Reality"
        tls -> "$name TLS"
        else -> name
    }
}
