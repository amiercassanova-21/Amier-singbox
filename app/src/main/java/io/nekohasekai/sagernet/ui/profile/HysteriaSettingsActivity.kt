package io.nekohasekai.sagernet.ui.profile
import android.os.Bundle
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.fmt.hysteria.HysteriaBean
import io.nekohasekai.sagernet.ktx.applyDefaultValues
import io.nekohasekai.sagernet.ui.components.preferences.ComposePreferenceStore
import io.nekohasekai.sagernet.ui.components.preferences.PrefSectionSpec
import io.nekohasekai.sagernet.ui.components.preferences.ProtocolPreferenceSchemas
import moe.matsuri.nb4a.proxy.PreferenceBinding
import moe.matsuri.nb4a.proxy.PreferenceBindingManager
import moe.matsuri.nb4a.proxy.Type

class HysteriaSettingsActivity : ProfileSettingsActivity<HysteriaBean>() {

    override fun createEntity() = HysteriaBean().applyDefaultValues()

    private val pbm = PreferenceBindingManager().apply {
        add(PreferenceBinding(Type.Text, Key.BBR_PROFILE))
        add(PreferenceBinding(Type.Bool, Key.DISABLE_SNI))
        add(PreferenceBinding(Type.Text, Key.CLIENT_CERT))
        add(PreferenceBinding(Type.Text, Key.CLIENT_KEY))
        add(PreferenceBinding(Type.Text, Key.CERT_PUBLIC_KEY_SHA256))
        add(PreferenceBinding(Type.Text, Key.CERTIFICATE_SHA256))
        add(PreferenceBinding(Type.Bool, Key.ENABLE_ECH))
        add(PreferenceBinding(Type.Text, Key.ECH_CONFIG))
        add(PreferenceBinding(Type.Text, Key.ECH_QUERY_SERVER_NAME))
        add(PreferenceBinding(Type.Text, Key.IDLE_TIMEOUT))
        add(PreferenceBinding(Type.Text, Key.KEEP_ALIVE_PERIOD))
        add(PreferenceBinding(Type.TextToInt, Key.INITIAL_PACKET_SIZE))
        add(PreferenceBinding(Type.TextToInt, Key.MAX_CONCURRENT_STREAMS))
        add(PreferenceBinding(Type.Text, Key.HOP_INTERVAL_MAX))
        add(PreferenceBinding(Type.Bool, Key.DISABLE_CHROME_PARROT))
        add(PreferenceBinding(Type.Text, Key.REALM_SERVER_URL))
        add(PreferenceBinding(Type.Text, Key.REALM_TOKEN))
        add(PreferenceBinding(Type.Text, Key.REALM_ID))
        add(PreferenceBinding(Type.Text, Key.REALM_STUN_SERVERS))
        add(PreferenceBinding(Type.TextToInt, Key.REALM_IP_VERSION))
        add(PreferenceBinding(Type.Text, Key.OBFS_TYPE))
        add(PreferenceBinding(Type.TextToInt, Key.OBFS_MIN_PACKET_SIZE))
        add(PreferenceBinding(Type.TextToInt, Key.OBFS_MAX_PACKET_SIZE))
        add(PreferenceBinding(Type.Text, Key.FINAL_MASK))
    }

    override fun HysteriaBean.init() {
        DataStore.profileName = name
        DataStore.protocolVersion = protocolVersion
        DataStore.serverAddress = serverAddress
        DataStore.serverPorts = serverPorts
        DataStore.serverObfs = obfuscation
        DataStore.serverAuthType = authPayloadType
        DataStore.serverProtocolInt = protocol
        DataStore.serverPassword = authPayload
        DataStore.serverSNI = sni
        DataStore.serverALPN = alpn
        DataStore.serverCertificates = caText
        DataStore.serverAllowInsecure = allowInsecure
        DataStore.serverUploadSpeed = uploadMbps
        DataStore.serverDownloadSpeed = downloadMbps
        DataStore.serverStreamReceiveWindow = streamReceiveWindow
        DataStore.serverConnectionReceiveWindow = connectionReceiveWindow
        DataStore.serverDisableMtuDiscovery = disableMtuDiscovery
        DataStore.serverHopInterval = hopInterval
        pbm.writeToCacheAll(this)
    }

    override fun HysteriaBean.serialize() {
        name = DataStore.profileName
        protocolVersion = DataStore.protocolVersion
        serverAddress = DataStore.serverAddress
        serverPorts = DataStore.serverPorts
        obfuscation = DataStore.serverObfs
        authPayloadType = DataStore.serverAuthType
        authPayload = DataStore.serverPassword
        protocol = DataStore.serverProtocolInt
        sni = DataStore.serverSNI
        alpn = DataStore.serverALPN
        caText = DataStore.serverCertificates
        allowInsecure = DataStore.serverAllowInsecure
        uploadMbps = DataStore.serverUploadSpeed
        downloadMbps = DataStore.serverDownloadSpeed
        streamReceiveWindow = DataStore.serverStreamReceiveWindow
        connectionReceiveWindow = DataStore.serverConnectionReceiveWindow
        disableMtuDiscovery = DataStore.serverDisableMtuDiscovery
        hopInterval = DataStore.serverHopInterval
        pbm.fromCacheAll(this)
    }

    override val preferenceSchema: List<PrefSectionSpec> = ProtocolPreferenceSchemas.Hysteria
    override val passwordKeys: Set<String> = setOf(Key.SERVER_PASSWORD)

    override fun isPreferenceVisible(key: String, store: ComposePreferenceStore): Boolean {
        if (key == Key.SERVER_SNI && store.getBoolean("disableSNI", false)) return false
        if (key in setOf("echConfig", "echQueryServerName") && !store.getBoolean("enableECH", false)) return false
        val version = store.getString(Key.PROTOCOL_VERSION, "2").toIntOrNull() ?: 2
        val authType = store.getString(Key.SERVER_AUTH_TYPE, "0")
        return if (version == 2) {
            key !in setOf(
                Key.SERVER_AUTH_TYPE,
                Key.SERVER_PROTOCOL,
                Key.SERVER_ALPN,
                Key.SERVER_STREAM_RECEIVE_WINDOW,
                Key.SERVER_CONNECTION_RECEIVE_WINDOW,
                Key.SERVER_DISABLE_MTU_DISCOVERY,
            )
        } else {
            if (key in setOf("hopIntervalMax", "disableChromeParrot")) {
                false
            } else if (key == Key.SERVER_PASSWORD) {
                authType != "${HysteriaBean.TYPE_NONE}"
            } else {
                true
            }
        }
    }
}
