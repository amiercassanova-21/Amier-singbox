package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.sub.SubLinks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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

    private fun acc(vararg pairs: Pair<String, String>) = pairs.map { SubLinks.Account(it.first, it.second) }

    @Test fun bergantiAwalanTetapAkunYangSama() = assertEquals(
        mapOf(0 to 1, 1 to 0),
        SubLinks.match(acc("Admin 01" to "s1", "Admin 02" to "s2", "Lama" to "s9"), acc("XL Admin 02" to "s2", "Admin 01" to "s1", "XL Admin 02" to "s3")),
    )

    @Test fun kembarTidakTertukarSaatSatuHilangAtauUrutanBerubah() {
        assertEquals(mapOf(0 to 1), SubLinks.match(acc("SG" to "s1", "SG" to "s2"), acc("SG" to "s2")))
        assertEquals(mapOf(0 to 1, 1 to 0), SubLinks.match(acc("SG" to "s1", "SG" to "s2"), acc("SG" to "s2", "SG" to "s1")))
    }

    @Test fun nomorLinkBergeserTidakMenggeserAkun() = assertEquals(
        mapOf(0 to 1, 1 to 2),
        SubLinks.match(acc("Link 1 A" to "s1", "Link 2 A" to "s2", "Link 3 A" to "s3"), acc("Link 1 A" to "s2", "Link 2 A" to "s3")),
    )

    @Test fun isiBerubahDicocokkanDariNama() {
        assertEquals(mapOf(0 to 0, 1 to 1), SubLinks.match(acc("A" to "s1", "SG (1)" to "s2"), acc("A" to "baru", "SG (1)" to "baru2")))
        // Ada link gagal yang akunnya tidak dikenali: nama saja tidak cukup, bisa jadi milik link itu.
        assertEquals(emptyMap<Int, Int>(), SubLinks.match(acc("SG" to "s1"), acc("SG" to "s2"), byName = false))
    }

    @Test fun akunLamaBernomorKembaliKeNamaAsli() =
        assertEquals(mapOf(0 to 0, 1 to 1), SubLinks.match(acc("SG" to "s1", "SG (1)" to "s2"), acc("SG" to "s1", "SG" to "s2")))

    @Test fun linkBerisiKosongDianggapGagal() {
        val source = java.io.File("src/main/java/io/nekohasekai/sagernet/group/RawUpdater.kt").readText()
        val multi = source.substringAfter("links.map { link ->").substringBefore("catch")
        assertTrue(multi.contains("it.proxies.isEmpty()") && multi.indexOf("isEmpty()") < multi.indexOf("saveLastContent("))
    }
}
