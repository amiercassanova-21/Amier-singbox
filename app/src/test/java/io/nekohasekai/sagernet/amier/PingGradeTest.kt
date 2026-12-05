package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.proxy.PingGrade
import io.nekohasekai.sagernet.amier.proxy.pingGrade
import org.junit.Assert.assertEquals
import org.junit.Test

class PingGradeTest {
    @Test fun ping() {
        assertEquals(PingGrade.GOOD, pingGrade(59))
        assertEquals(PingGrade.FAIR, pingGrade(60))
        assertEquals(PingGrade.FAIR, pingGrade(99))
        assertEquals(PingGrade.BAD, pingGrade(100))
        assertEquals(PingGrade.FAILED, pingGrade(0))
        assertEquals(PingGrade.FAILED, pingGrade(-1))
    }
}
