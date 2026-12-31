package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.conn.ConnFilter
import io.nekohasekai.sagernet.amier.conn.groupByApp
import io.nekohasekai.sagernet.amier.conn.parseConnections
import io.nekohasekai.sagernet.amier.rules.SiteRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KoneksiAturanTest {
    private val json = """{"names":{"proxy":"Admin 03"},"total":4,"connections":[
        {"id":"1","package":"com.yt","host":"a.yt.com","address":"1.1.1.1:443","network":"tcp","outbound":"proxy","kind":"vless","chain":["proxy"],"up":10,"down":90,"seconds":70},
        {"id":"2","package":"com.yt","host":"a.yt.com","address":"1.1.1.1:443","network":"tcp","outbound":"proxy","kind":"vless","up":0,"down":50,"seconds":5},
        {"id":"3","package":"com.bank","host":"bank.co.id","address":"2.2.2.2:443","network":"tcp","protocol":"tls","outbound":"bypass","kind":"direct","rule":"x","up":1,"down":1,"seconds":3},
        {"id":"4","host":"8.8.8.8","address":"8.8.8.8:53","network":"udp","outbound":"lain","kind":"socks","up":1,"down":300,"seconds":3}]}"""

    @Test fun koneksiDikelompokkanPerAplikasi() {
        val list = parseConnections(json)
        assertEquals(4, list.total)
        val apps = groupByApp(list.items, ConnFilter.ALL, "") { it }
        assertEquals(listOf("", "com.yt", "com.bank"), apps.map { it.packageName })
        assertEquals(1, apps[1].sites.size)
        assertEquals(150L, apps[1].sites[0].bytes)
        assertEquals(70L, apps[1].sites[0].seconds)
        assertEquals("Admin 03", apps[1].conns[0].account)
        assertEquals(listOf("Admin 03"), apps[1].conns[0].chain)
    }

    @Test fun saringanDanPencarian() {
        val items = parseConnections(json).items
        assertEquals(listOf("com.bank"), groupByApp(items, ConnFilter.DIRECT, "") { it }.map { it.packageName })
        assertEquals(2, groupByApp(items, ConnFilter.VPN, "") { it }.size)
        assertEquals(listOf("com.yt"), groupByApp(items, ConnFilter.ALL, " YouTube ") { if (it == "com.yt") "YouTube" else it }.map { it.packageName })
        assertEquals(listOf("com.bank"), groupByApp(items, ConnFilter.ALL, "bank.co") { "" }.map { it.packageName })
    }

    @Test fun vpnMatiBerartiKosong() = assertEquals(0, parseConnections("").items.size)

    @Test fun namaSitus() {
        assertEquals("contohbank.co.id", SiteRules.normalize(" https://www.ContohBank.co.id/masuk?x=1 "))
        assertEquals("i.ytimg.com", SiteRules.normalize("*.i.ytimg.com"))
        assertEquals("situs.id", SiteRules.normalize("situs.id:8443"))
        listOf("", "bank", "1.2.3.4", "a b.com", "situs..com", "-a.com", "[::1]", "situs.com,lain.com", "geosite:cn").forEach { assertNull(it, SiteRules.normalize(it)) }
    }

    @Test fun daftarSitus() {
        val sites = listOf("a.com", "b.co.id")
        assertEquals(sites, SiteRules.parse(SiteRules.join(sites)))
        assertTrue(SiteRules.covers(sites, "x.a.com"))
        assertFalse(SiteRules.covers(sites, "xa.com"))
    }

    // Isi yang ditulis pengguna di Aturan khusus tidak boleh ditulis ulang layar Aturan.
    @Test fun daftarSitusYangDiubahPenggunaDikenali() {
        assertTrue(SiteRules.isPlain("domain:a.com\ndomain:b.co.id"))
        listOf("", "geosite:id", "domain:a.com\nfull:x.com", "domain:a.com,geosite:id").forEach { assertFalse(it, SiteRules.isPlain(it)) }
    }
}
