package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.ui.shell.DockAction
import io.nekohasekai.sagernet.amier.ui.shell.dockAction
import io.nekohasekai.sagernet.bg.BaseService
import org.junit.Assert.assertEquals
import org.junit.Test

class DockActionTest {
    @Test fun matiTampilSambung() {
        assertEquals(DockAction.CONNECT, dockAction(BaseService.State.Idle))
        assertEquals(DockAction.CONNECT, dockAction(BaseService.State.Stopped))
    }

    @Test fun menyambungTampilBatal() = assertEquals(DockAction.CANCEL, dockAction(BaseService.State.Connecting))

    @Test fun tersambungTampilPutus() = assertEquals(DockAction.DISCONNECT, dockAction(BaseService.State.Connected))

    @Test fun sedangMemutusSibuk() = assertEquals(DockAction.BUSY, dockAction(BaseService.State.Stopping))
}
