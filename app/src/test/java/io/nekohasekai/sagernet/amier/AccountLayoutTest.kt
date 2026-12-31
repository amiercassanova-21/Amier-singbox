package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.menu.ProxyMenu
import io.nekohasekai.sagernet.amier.proxy.AccountLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountLayoutTest {
    @Test fun limaTampilanSatuSampaiLimaKolom() = assertEquals(listOf(1, 2, 3, 4, 5), AccountLayout.entries.map { it.columns })

    @Test fun bawaanDanNilaiAsingMemakaiKartu() {
        assertEquals(2, AccountLayout.DEFAULT.columns)
        assertEquals(AccountLayout.DEFAULT, AccountLayout.from(99))
        assertEquals(AccountLayout.DEFAULT, AccountLayout.from(-1))
        AccountLayout.entries.forEach { assertEquals(it, AccountLayout.from(it.ordinal)) }
    }

    @Test fun namaDuaBarisHanyaBilaAdaYangPanjang() {
        assertEquals(1, AccountLayout.DENSE.nameLines(listOf("Admin 01", "Admin 02")))
        assertEquals(2, AccountLayout.DENSE.nameLines(listOf("Admin 01", "SGDO7 Admin 01")))
        assertEquals(2, AccountLayout.COMPACT.nameLines(listOf("Link 2 Admin 05")))
        assertEquals(1, AccountLayout.COMPACT.nameLines(listOf("XL Admin 01")))
        assertEquals(1, AccountLayout.CARD.nameLines(listOf("SGDO7 Admin 01 yang panjang")))
    }

    @Test fun pilihannyaAdaDiMenu() = assertTrue("amier_account_layout" in ProxyMenu.headerActions)
}
