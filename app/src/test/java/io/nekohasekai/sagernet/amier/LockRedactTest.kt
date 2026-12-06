package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.lock.LockRedact
import io.nekohasekai.sagernet.fmt.v2ray.VMessBean
import org.junit.Assert.assertEquals
import org.junit.Test

class LockRedactTest {
    private fun full() = VMessBean().apply {
        initializeDefaultValues()
        name = "Akun"
        serverAddress = "srv.example.com"
        serverPort = 443
        uuid = "rahasia-uuid"
        alterId = -1
    }

    // Review: data disamarkan tetap memuat angka/sakelar (VLESS tetap VLESS), tapi teks rahasia kosong
    @Test fun uuidDikosongkan() = assertEquals("", (LockRedact.redact(full()) as VMessBean).uuid)
    @Test fun vlessTetapVless() = assertEquals(-1, (LockRedact.redact(full()) as VMessBean).alterId)
    @Test fun serverTetap() = assertEquals("srv.example.com", LockRedact.redact(full()).serverAddress)
    @Test fun portTetap() = assertEquals(443, LockRedact.redact(full()).serverPort)
    @Test fun namaTetap() = assertEquals("Akun", LockRedact.redact(full()).name)
}
