package io.nekohasekai.sagernet.amier.tools

private val localPanel = Regex("^http://(127\\.0\\.0\\.1|localhost):9090/ui/?$")

/** Alamat dasbor bawaan yang langsung masuk dengan kunci Clash API; panel lain dikembalikan apa adanya. */
fun dashboardUrl(url: String, secret: String): String {
    val host = localPanel.find(url)?.groupValues?.get(1) ?: return url
    return "http://$host:9090/ui/#/setup?hostname=$host&port=9090&secret=$secret&http=1"
}
