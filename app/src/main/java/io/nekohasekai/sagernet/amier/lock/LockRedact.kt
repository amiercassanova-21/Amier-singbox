package io.nekohasekai.sagernet.amier.lock

import io.nekohasekai.sagernet.fmt.AbstractBean

object LockRedact {
    fun <T : AbstractBean> redact(full: T): T = full
}
