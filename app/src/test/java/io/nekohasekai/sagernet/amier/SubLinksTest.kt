package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.sub.SubLinks
import org.junit.Assert.assertEquals
import org.junit.Test

class SubLinksTest {
    @Test fun satuLinkTetapSatu() {
        assertEquals(listOf("https://a.id/sub/1"), SubLinks.split("https://a.id/sub/1"))
        assertEquals(listOf("https://a.id/sub/1"), SubLinks.split("  https://a.id/sub/1\n\n"))
        assertEquals(listOf("https://a.id/x?next=https://b.id"), SubLinks.split("https://a.id/x?next=https://b.id"))
    }

    @Test fun satuLinkPerBarisAtauDipisahSpasi() {
        val links = listOf("https://a.id/1", "http://b.id/2", "content://c/3")
        assertEquals(links, SubLinks.split("https://a.id/1\r\nhttp://b.id/2\n\n content://c/3 "))
        assertEquals(links, SubLinks.split("https://a.id/1 http://b.id/2 content://c/3"))
    }

    @Test fun linkKembarDiambilSekali() {
        assertEquals(listOf("https://a.id/1"), SubLinks.split("https://a.id/1\nhttps://a.id/1"))
    }

    @Test fun kosong() = assertEquals(emptyList<String>(), SubLinks.split(" \n "))

    @Test fun namaLinkTanpaToken() {
        assertEquals("sgdo7.contoh.id", SubLinks.label("https://sgdo7.contoh.id/sub/rahasia"))
        assertEquals("a.id:8443", SubLinks.label("https://user:sandi@a.id:8443?token=rahasia"))
        assertEquals("content", SubLinks.label("content://com.app/berkas-rahasia"))
        assertEquals("?", SubLinks.label("rahasia"))
    }

    @Test fun masaAktifTerdekat() {
        val far = "upload=1; expire=1900000000"
        val near = "upload=2; expire=1800000000"
        assertEquals(near, SubLinks.nearest(listOf(far, "", near)))
        assertEquals("upload=3; total=9", SubLinks.nearest(listOf("", "upload=3; total=9")))
        assertEquals("", SubLinks.nearest(listOf("", "")))
    }

    @Test fun isiTersimpanKembaliUtuh() {
        assertEquals("u=1" to "a\nb\n", SubLinks.unpack(SubLinks.pack("u=1", "a\nb\n")))
        assertEquals("" to "x", SubLinks.unpack(SubLinks.pack("", "x")))
    }

    @Test fun akunKembarDibedakanTanpaMengubahNama() {
        assertEquals(listOf("Admin 01", "Admin 02", "Admin 01 (1)", "Admin 01 (2)"), SubLinks.keys(listOf("Admin 01", "Admin 02", "Admin 01", "Admin 01")))
        // Akun yang dulu disimpan sebagai "(1)" tetap dikenali sebagai kembaran yang sama.
        assertEquals(SubLinks.keys(listOf("Admin 01", "Admin 01")), SubLinks.keys(listOf("Admin 01", "Admin 01 (1)")))
        assertEquals(listOf("A", "A (1)", "A (2)"), SubLinks.keys(listOf("A", "A (1)", "A")))
    }

    private fun prefixes(text: String) = SubLinks.prefixes(SubLinks.parse(text))

    @Test fun satuLinkSelaluNamaAsli() {
        assertEquals(listOf(""), prefixes("https://sgdo7.contoh.id/sub/1"))
        assertEquals(listOf(""), prefixes("https://sgdo7.contoh.id/sub/1#XL"))
    }

    @Test fun banyakLinkMemakaiNamaDepanHost() {
        assertEquals(listOf("SGDO7", "SGDO8"), prefixes("https://sgdo7.contoh.id/sub/1\nhttps://sgdo8.contoh.id/sub/1"))
        // Paling panjang 10 huruf.
        assertEquals(listOf("SERVERSING", "B"), prefixes("https://serversingapura.id/1\nhttps://b.id/1"))
    }

    @Test fun namaDepanSamaAtauIpMemakaiNomorLink() {
        assertEquals(listOf("Link 1", "Link 2", "C"), prefixes("https://sub.a.id/1\nhttps://sub.b.id/1\nhttps://c.id"))
        assertEquals(listOf("Link 1", "Link 2", "C"), prefixes("https://10.0.0.1:8443/1\ncontent://x/1\nhttps://c.id"))
    }

    @Test fun awalanBuatanSendiriDanKosong() {
        val text = "https://a.id/1#XL\nhttps://b.id/1#\nhttps://c.id/1#SG%201"
        assertEquals(listOf("XL", "", "SG 1"), prefixes(text))
        assertEquals(listOf("https://a.id/1", "https://b.id/1", "https://c.id/1"), SubLinks.split(text))
    }

    @Test fun awalanTersimpanDanTerbacaUtuh() {
        val links = SubLinks.parse("https://a.id/1\nhttps://b.id/1\nhttps://c.id/1")
        val saved = SubLinks.join(links, listOf("A", "", "50% + #1"))
        // Awalan yang sama dengan bawaan tidak ditulis, supaya tetap otomatis.
        assertEquals("https://a.id/1", saved.lines().first())
        assertEquals(listOf("A", "", "50% + #1"), prefixes(saved))
    }

    @Test fun akunDicocokkanDariNamaLaluDariIsinya() {
        val old = listOf("Admin 01", "Admin 02", "Lama")
        val new = listOf("SGDO7 Admin 02", "Admin 01", "SGDO7 Admin 02")
        val oldServer = listOf("s1", "s2", "s9")
        val newServer = listOf("s2", "s1", "s3")
        // Berganti awalan = akun yang sama; akun lain tidak ikut tertukar.
        assertEquals(mapOf(1 to 0, 0 to 1), SubLinks.match(old, new) { o, n -> oldServer[o] == newServer[n] })
    }
}
