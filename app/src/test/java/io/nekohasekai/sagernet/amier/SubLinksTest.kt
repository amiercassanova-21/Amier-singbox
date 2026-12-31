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
}
