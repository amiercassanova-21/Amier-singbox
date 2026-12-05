package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.format.formatAmount
import io.nekohasekai.sagernet.amier.format.formatRate
import org.junit.Assert.assertEquals
import org.junit.Test

class FormattersTest {
    @Test fun gb_pakaiKomaSatuDesimal() = assertEquals("1,8" to "GB", formatAmount(1_932_735_283L))

    @Test fun mb() = assertEquals("512" to "MB", formatAmount(536_870_912L))

    @Test fun nol() = assertEquals("0" to "B", formatAmount(0L))

    @Test fun kecepatan() = assertEquals("8,4 MB/s", formatRate(8_808_038L))
}
