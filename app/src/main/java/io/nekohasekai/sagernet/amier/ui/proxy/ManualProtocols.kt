package io.nekohasekai.sagernet.amier.ui.proxy

import android.content.Context
import android.content.Intent
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.ui.profile.*
import moe.matsuri.nb4a.proxy.anytls.AnyTLSSettingsActivity
import moe.matsuri.nb4a.proxy.byedpi.ByeDPISettingsActivity
import moe.matsuri.nb4a.proxy.config.ConfigSettingActivity
import moe.matsuri.nb4a.proxy.shadowtls.ShadowTLSSettingsActivity

/** Satu jenis akun yang bisa dibuat manual (label dari string lama, atau teks tetap). */
class ManualProtocol(val labelRes: Int?, val label: String?, val intent: (Context) -> Intent)

private inline fun <reified T> open(labelRes: Int) = ManualProtocol(labelRes, null) { Intent(it, T::class.java) }

/** Daftar "Pengaturan manual" — sama dengan menu tambah profil MeowBox, urutan sama. */
val manualProtocols: List<ManualProtocol> = listOf(
    open<SocksSettingsActivity>(R.string.action_socks),
    open<HttpSettingsActivity>(R.string.action_http),
    open<ShadowsocksSettingsActivity>(R.string.action_shadowsocks),
    open<VMessSettingsActivity>(R.string.action_vmess),
    ManualProtocol(null, "VLESS") { Intent(it, VMessSettingsActivity::class.java).putExtra("vless", true) },
    open<TrojanSettingsActivity>(R.string.action_trojan),
    open<TrojanGoSettingsActivity>(R.string.action_trojan_go),
    open<MieruSettingsActivity>(R.string.action_mieru),
    open<NaiveSettingsActivity>(R.string.action_naive),
    open<HysteriaSettingsActivity>(R.string.action_hysteria),
    open<TuicSettingsActivity>(R.string.action_tuic),
    open<JuicitySettingsActivity>(R.string.action_juicity),
    open<ShadowTLSSettingsActivity>(R.string.action_shadowtls),
    open<AnyTLSSettingsActivity>(R.string.action_anytls),
    open<SnellSettingsActivity>(R.string.action_snell),
    open<SSHSettingsActivity>(R.string.action_ssh),
    open<WireGuardSettingsActivity>(R.string.action_wireguard),
    open<AmneziaWGSettingsActivity>(R.string.action_amneziawg),
    open<MasterDnsVPNSettingsActivity>(R.string.masterdnsvpn),
    open<ByeDPISettingsActivity>(R.string.action_byedpi),
    open<DirectSettingsActivity>(R.string.action_direct),
    open<TailscaleSettingsActivity>(R.string.action_tailscale),
    open<TailcatSettingsActivity>(R.string.action_tailcat),
    open<MASQUESettingsActivity>(R.string.action_masque),
    open<OpenVPNSettingsActivity>(R.string.action_openvpn),
    open<OpenConnectSettingsActivity>(R.string.action_openconnect),
    open<TrustTunnelSettingsActivity>(R.string.action_trusttunnel),
    open<ShadowQUICSettingsActivity>(R.string.action_shadowquic),
    open<CustomPluginSettingsActivity>(R.string.action_custom_plugin),
    open<ProxySetSettingsActivity>(R.string.proxy_set),
    open<ConfigSettingActivity>(R.string.custom_config),
    open<ChainSettingsActivity>(R.string.proxy_chain),
)
