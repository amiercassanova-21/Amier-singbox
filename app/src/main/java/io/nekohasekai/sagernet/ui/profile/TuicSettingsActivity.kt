package io.nekohasekai.sagernet.ui.profile
import android.os.Bundle
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.fmt.tuic.TuicBean
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ui.components.preferences.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class TuicSettingsActivity : ProfileSettingsActivity<TuicBean>() {

    override fun createEntity() = TuicBean().applyDefaultValues()

    private val pbm = PreferenceBindingManager().apply {
        add(PreferenceBinding(Type.Text, Key.CLIENT_CERT))
        add(PreferenceBinding(Type.Text, Key.CLIENT_KEY))
        add(PreferenceBinding(Type.Text, Key.CERT_PUBLIC_KEY_SHA256))
        add(PreferenceBinding(Type.Text, Key.CERTIFICATE_SHA256))
        add(PreferenceBinding(Type.Bool, Key.ENABLE_ECH))
        add(PreferenceBinding(Type.Text, Key.ECH_CONFIG))
        add(PreferenceBinding(Type.Text, Key.ECH_QUERY_SERVER_NAME))
        add(PreferenceBinding(Type.Bool, Key.DISABLE_PATH_MTU_DISCOVERY))
        add(PreferenceBinding(Type.Text, Key.IDLE_TIMEOUT))
        add(PreferenceBinding(Type.Text, Key.KEEP_ALIVE_PERIOD))
        add(PreferenceBinding(Type.TextToInt, Key.INITIAL_PACKET_SIZE))
        add(PreferenceBinding(Type.TextToInt, Key.MAX_CONCURRENT_STREAMS))
        add(PreferenceBinding(Type.TextToInt, Key.STREAM_RECEIVE_WINDOW))
        add(PreferenceBinding(Type.TextToInt, Key.CONNECTION_RECEIVE_WINDOW))
        add(PreferenceBinding(Type.Bool, Key.TUIC_UDP_OVER_STREAM))
        add(PreferenceBinding(Type.Text, Key.TUIC_HEARTBEAT))
    }

    override fun TuicBean.init() {
        DataStore.profileName = name
        DataStore.serverAddress = serverAddress
        DataStore.serverPort = serverPort
        DataStore.serverUsername = uuid
        DataStore.serverPassword = token
        DataStore.serverALPN = alpn
        DataStore.serverCertificates = caText
        DataStore.serverUDPRelayMode = udpRelayMode
        DataStore.serverCongestionController = congestionController
        DataStore.serverDisableSNI = disableSNI
        DataStore.serverSNI = sni
        DataStore.serverReduceRTT = reduceRTT
        DataStore.serverAllowInsecure = allowInsecure
        pbm.writeToCacheAll(this)
    }

    override fun TuicBean.serialize() {
        name = DataStore.profileName
        serverAddress = DataStore.serverAddress
        serverPort = DataStore.serverPort
        uuid = DataStore.serverUsername
        token = DataStore.serverPassword
        alpn = DataStore.serverALPN
        caText = DataStore.serverCertificates
        udpRelayMode = DataStore.serverUDPRelayMode
        congestionController = DataStore.serverCongestionController
        disableSNI = DataStore.serverDisableSNI
        sni = DataStore.serverSNI
        reduceRTT = DataStore.serverReduceRTT
        allowInsecure = DataStore.serverAllowInsecure
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.Tuic
    override val passwordKeys: Set<String> = setOf(Key.SERVER_PASSWORD)

    override fun isPreferenceEnabled(key: String, store: ComposePreferenceStore): Boolean {
        if (key == Key.SERVER_SNI) {
            return !store.getBoolean(Key.SERVER_DISABLE_SNI, false)
        }
        return true
    }

    override fun isPreferenceVisible(key: String, store: ComposePreferenceStore): Boolean = when (key) {
        Key.SERVER_SNI -> !store.getBoolean(Key.SERVER_DISABLE_SNI, false)
        "echConfig", "echQueryServerName" -> store.getBoolean("enableECH", false)
        else -> true
    }
}
