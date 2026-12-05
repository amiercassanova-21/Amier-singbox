package io.nekohasekai.sagernet.ui.profile
import android.os.Bundle
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.fmt.naive.NaiveBean
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas

class NaiveSettingsActivity : ProfileSettingsActivity<NaiveBean>() {

    override fun createEntity() = NaiveBean()

    override fun NaiveBean.init() {
        DataStore.profileName = name
        DataStore.serverAddress = serverAddress
        DataStore.serverPort = serverPort
        DataStore.serverUsername = username
        DataStore.serverPassword = password
        DataStore.serverProtocol = proto
        DataStore.serverSNI = sni
        DataStore.serverCertificates = certificates
        DataStore.serverHeaders = extraHeaders
        DataStore.serverInsecureConcurrency = insecureConcurrency
        DataStore.profileCacheStore.putBoolean("sUoT", sUoT)
        DataStore.profileCacheStore.putBoolean("noPostQuantum", noPostQuantum)
        DataStore.profileCacheStore.putString("idleTimeout", if ((idleTimeout ?: 0) > 0) idleTimeout.toString() else "")
        DataStore.profileCacheStore.putString("tunnelTimeout", if ((tunnelTimeout ?: 0) > 0) tunnelTimeout.toString() else "")
        DataStore.profileCacheStore.putString(Key.NAIVE_QUIC_CONGESTION_CONTROL, quicCongestionControl)
        DataStore.profileCacheStore.putString(Key.NAIVE_STREAM_RECEIVE_WINDOW, streamReceiveWindow)
        DataStore.profileCacheStore.putString(Key.NAIVE_QUIC_SESSION_RECEIVE_WINDOW, quicSessionReceiveWindow)
    }

    override fun NaiveBean.serialize() {
        name = DataStore.profileName
        serverAddress = DataStore.serverAddress
        serverPort = DataStore.serverPort
        username = DataStore.serverUsername
        password = DataStore.serverPassword
        proto = DataStore.serverProtocol
        sni = DataStore.serverSNI
        certificates = DataStore.serverCertificates
        extraHeaders = DataStore.serverHeaders.replace("\r\n", "\n")
        insecureConcurrency = DataStore.serverInsecureConcurrency
        sUoT = DataStore.profileCacheStore.getBoolean("sUoT")
        noPostQuantum = DataStore.profileCacheStore.getBoolean("noPostQuantum")
        idleTimeout = DataStore.profileCacheStore.getString("idleTimeout")?.toIntOrNull() ?: 0
        tunnelTimeout = DataStore.profileCacheStore.getString("tunnelTimeout")?.toIntOrNull() ?: 0
        quicCongestionControl = DataStore.profileCacheStore.getString(Key.NAIVE_QUIC_CONGESTION_CONTROL).orEmpty()
        streamReceiveWindow = DataStore.profileCacheStore.getString(Key.NAIVE_STREAM_RECEIVE_WINDOW).orEmpty()
        quicSessionReceiveWindow = DataStore.profileCacheStore.getString(Key.NAIVE_QUIC_SESSION_RECEIVE_WINDOW).orEmpty()
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.Naive
    override val passwordKeys: Set<String> = setOf(Key.SERVER_PASSWORD)
}
