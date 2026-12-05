package io.nekohasekai.sagernet.root

import android.content.Context
import android.os.Process
import android.util.AtomicFile
import io.nekohasekai.sagernet.IPv6Mode
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ktx.Logs
import io.nekohasekai.sagernet.ktx.isIpAddress
import java.io.File
import java.net.InetSocketAddress
import java.net.Socket

/**
 * Installs and removes iptables / ip-rule routing that steers system-wide traffic
 * into a root-owned `hev-socks5-tunnel` (`libroottun.so`) forwarding to the
 * in-process sing-box mixed (SOCKS5) inbound. Full TCP + UDP + optional LAN/hotspot sharing.
 */
object RootProxyManager {

    private const val CHAIN = "RNB_FILTER"
    private const val TUN = "utun7788"
    private const val TABLE = 2024
    private const val PRIORITY = 1000
    private const val FWMARK = 255
    private const val PROTECTED_VPN_MARK = "0x20000/0x20000"
    private const val MARK_SPEC = "0x20000000/0x20000000"
    private const val DNS_TETHER_UID = 1052
    private val systemNetworkBypassUids = listOf(1001, 1010, 1029, 1073)
    private const val TUN_ADDR_V4 = "198.18.0.1/15"
    private const val TUN_ADDR_V6 = "fdfe:dcba:9876::1/64"
    private const val TUN2SOCKS_BIN = "libroottun.so"
    private const val FWD_CHAIN = "RNB_FWD"
    private const val DNS_CHAIN = "RNB_DNS"
    private const val DNS_OUT_CHAIN = "RNB_DNS_OUT"
    private const val V6_CHAIN = "RNB6_FILTER"
    private const val V6_FWD_CHAIN = "RNB6_FWD"
    private const val V6_PRE_CHAIN = "RNB6_PRE"
    private const val FALLBACK_LAN_DNS = "1.1.1.1"
    private const val OOM_SCORE = "-1000"
    private const val MIXED_READY_TIMEOUT_MS = 4000L

    private val lock = Any()

    // Intranet & reserved CIDRs aligned with box_for_magisk (includes 100.64.0.0/10 carrier CGNAT)
    private val bypassCidrs = listOf(
        "0.0.0.0/8", "10.0.0.0/8", "100.64.0.0/10", "127.0.0.0/8",
        "169.254.0.0/16", "172.16.0.0/12", "192.0.0.0/24", "192.0.2.0/24",
        "192.88.99.0/24", "192.168.0.0/16", "198.51.100.0/24", "203.0.113.0/24",
        "224.0.0.0/4", "240.0.0.0/4", "255.255.255.255/32",
    )

    private val bypassCidrsV6 = listOf(
        "::/128",
        "::1/128",
        "::ffff:0:0/96",
        "100::/64",
        "fe80::/10",
        "fc00::/7",
        "ff00::/8",
    )

    private val lanInterfaces = listOf("ap+", "wlan+", "rndis+", "swlan+", "ncm+", "eth+")

    fun start(context: Context): Boolean = synchronized(lock) {
        val port = DataStore.mixedPort
        if (!waitForLocalPort(port, MIXED_READY_TIMEOUT_MS)) {
            Logs.w("RootProxyManager: sing-box mixed inbound 127.0.0.1:$port did not respond within ${MIXED_READY_TIMEOUT_MS}ms, continuing setup")
        }
        teardownLocked(context)
        val script = buildTun2socksSetup(context) ?: return false
        val result = RootShell.runScript(context, "setup_rules.sh", script)
        if (!result.success) {
            Logs.e("RootProxyManager: setup failed, rolling back:\n${result.output}")
            teardownLocked(context)
            return false
        }
        true
    }

    fun startClientSharing(context: Context): Boolean = synchronized(lock) {
        val port = DataStore.mixedPort
        waitForLocalPort(port, MIXED_READY_TIMEOUT_MS)
        teardownLocked(context)
        val script = buildTun2socksSetup(context, captureDeviceTraffic = false, forceLanShare = true)
            ?: return false
        val result = RootShell.runScript(context, "setup_rules.sh", script)
        if (!result.success) {
            Logs.e("RootProxyManager: client sharing setup failed:\n${result.output}")
            teardownLocked(context)
            return false
        }
        Logs.i("RootProxyManager: LAN client sharing installed")
        true
    }

    fun stop(context: Context) = synchronized(lock) {
        teardownLocked(context)
        Logs.i("RootProxyManager: rules removed")
    }

    /** Fast health probe checking that `utun7788` is up and `libroottun.so` is still running. */
    fun isHealthy(context: Context): Boolean = synchronized(lock) {
        val runDir = File(context.filesDir, RootShell.ROOT_RUNTIME_DIR)
        val pidFile = File(runDir, "tun2socks.pid").absolutePath.replace("'", "'\\''")
        val cmd = "ip link show $TUN >/dev/null 2>&1 && [ -f '$pidFile' ] && kill -0 \$(cat '$pidFile') 2>/dev/null"
        RootShell.runInline(cmd, timeoutSeconds = 5, logFailure = false).success
    }

    private fun waitForLocalPort(port: Int, timeoutMs: Long): Boolean {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            try {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress("127.0.0.1", port), 200)
                }
                return true
            } catch (_: Exception) {
                try {
                    Thread.sleep(100)
                } catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                    return false
                }
            }
        }
        return false
    }

    private fun teardownLocked(context: Context) {
        RootShell.runScript(context, "teardown_rules.sh", buildTeardown(context))
    }

    private fun resolvePackageUids(context: Context, packages: List<String>): List<String> {
        val pm = context.packageManager
        val uids = LinkedHashSet<String>()
        for (pkg in packages) {
            try {
                val info = pm.getApplicationInfo(pkg, 0)
                uids.add(info.uid.toString())
            } catch (_: Exception) {
            }
        }
        return uids.toList()
    }

    private fun remoteDnsIps(): List<String> = DataStore.remoteDns.lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.startsWith("#") }
        .map { it.substringAfter("://").substringBefore('/').substringBefore(':').trim('[', ']') }
        .filter { it.isIpAddress() }
        .toList()

    private fun iptInitPreamble(): String = buildString {
        appendLine("IPT='iptables -w 5'")
        appendLine("iptables -w 1 -L -n >/dev/null 2>&1 || IPT='iptables'")
        appendLine("IP6T='ip6tables -w 5'")
        appendLine("ip6tables -w 1 -L -n >/dev/null 2>&1 || IP6T='ip6tables'")
    }

    private fun buildTun2socksSetup(
        context: Context,
        captureDeviceTraffic: Boolean = true,
        forceLanShare: Boolean = false,
    ): String? {
        val bin = File(context.applicationInfo.nativeLibraryDir, TUN2SOCKS_BIN)
        if (!bin.exists()) {
            Logs.e("RootProxyManager: hev-socks5-tunnel binary missing at ${bin.absolutePath}")
            return null
        }
        val appUid = context.applicationInfo.uid
        val hasAuth = DataStore.mixedInboundHasAuth
        val socksUsername = if (hasAuth) DataStore.mixedUsername else null
        val socksPassword = if (hasAuth) DataStore.mixedSecret else null
        val port = DataStore.mixedPort
        val mtu = DataStore.mtu.coerceIn(1280, 9000)
        val runDir = File(context.filesDir, RootShell.ROOT_RUNTIME_DIR)
        if (!runDir.isDirectory && !runDir.mkdirs()) {
            Logs.e("RootProxyManager: failed to create runtime directory at ${runDir.absolutePath}")
            return null
        }
        val pidFile = File(runDir, "tun2socks.pid").absolutePath
        val logFile = File(runDir, "tun2socks.log").absolutePath
        val cfgFile = File(runDir, "tun2socks.yml")
        val oomGuardPid = File(runDir, "oomguard.pid").absolutePath
        val teardownScriptPath = File(runDir, "teardown_rules.sh").absolutePath
        val ipv6 = DataStore.ipv6Mode != IPv6Mode.DISABLE
        val lanShare = forceLanShare || DataStore.rootLanSharing
        val corePid = Process.myPid()

        val config = buildHevConfig(socksUsername, socksPassword, port, ipv6, mtu, lanShare)
        if (!writeHevConfig(cfgFile, config)) {
            return null
        }
        val cfgPath = cfgFile.absolutePath

        val perAppEnabled = DataStore.proxyApps
        val bypassApps = DataStore.bypass
        val selectedUids = if (perAppEnabled) {
            val pkgs = DataStore.individual.split('\n').map { it.trim() }.filter { it.isNotEmpty() }
            if (pkgs.isNotEmpty()) resolvePackageUids(context, pkgs) else emptyList()
        } else {
            emptyList()
        }

        return buildString {
            appendLine("set -e")
            append(iptInitPreamble())
            appendLine("BIN='${bin.absolutePath}'")
            appendLine("nohup sh -c 'while [ -d /proc/$corePid ]; do echo $OOM_SCORE > /proc/$corePid/oom_score_adj 2>/dev/null; sleep 5; done; [ -f \"$teardownScriptPath\" ] && sh \"$teardownScriptPath\" >/dev/null 2>&1' >/dev/null 2>&1 &")
            appendLine("echo \$! > '$oomGuardPid'")
            appendLine("if [ ! -e /dev/net/tun ]; then mkdir -p /dev/net; mknod /dev/net/tun c 10 200; chmod 666 /dev/net/tun; fi")
            appendLine("nohup \"\$BIN\" '$cfgPath' >'$logFile' 2>&1 &")
            appendLine("T2S_PID=\$!")
            appendLine("echo \$T2S_PID > '$pidFile'")
            appendLine("echo $OOM_SCORE > /proc/\$T2S_PID/oom_score_adj 2>/dev/null || true")
            appendLine("i=0; while [ \$i -lt 30 ]; do ip link show $TUN >/dev/null 2>&1 && break; sleep 0.2; i=\$((i+1)); done")
            appendLine("ip link show $TUN >/dev/null 2>&1 || { echo 'tun device did not come up'; cat '$logFile' 2>/dev/null; exit 1; }")
            appendLine("echo 0 > /proc/sys/net/ipv4/conf/$TUN/rp_filter 2>/dev/null || true")
            appendLine("echo 0 > /proc/sys/net/ipv4/conf/all/rp_filter 2>/dev/null || true")
            appendLine("echo 0 > /proc/sys/net/ipv4/conf/default/rp_filter 2>/dev/null || true")
            appendLine("ip addr replace $TUN_ADDR_V4 dev $TUN 2>/dev/null || ip addr add $TUN_ADDR_V4 dev $TUN 2>/dev/null || true")
            appendLine("ip link set dev $TUN mtu $mtu up")
            appendLine("ip route replace default dev $TUN table $TABLE mtu $mtu")
            appendLine("ip rule add fwmark $MARK_SPEC table $TABLE priority $PRIORITY")
            if (captureDeviceTraffic) {
                append(buildMangleMarking("\$IPT", false, appUid, perAppEnabled, bypassApps, selectedUids, lanShare))
                appendLine("\$IPT -t mangle -D POSTROUTING -o $TUN -p tcp --tcp-flags SYN,RST SYN -j TCPMSS --clamp-mss-to-pmtu 2>/dev/null || true")
                appendLine("\$IPT -t mangle -A POSTROUTING -o $TUN -p tcp --tcp-flags SYN,RST SYN -j TCPMSS --clamp-mss-to-pmtu 2>/dev/null || true")
                append(buildDnsDnat("\$IPT", false))
            }
            if (lanShare) {
                append(buildLanShareSetup(captureDeviceTraffic, ipv6, mtu))
            }
            if (captureDeviceTraffic) {
                appendLine("set +e")
                if (ipv6) {
                    appendLine("ip -6 addr replace $TUN_ADDR_V6 dev $TUN 2>/dev/null || ip -6 addr add $TUN_ADDR_V6 dev $TUN 2>/dev/null || true")
                    appendLine("ip -6 route replace default dev $TUN table $TABLE mtu $mtu 2>/dev/null || true")
                    appendLine("ip -6 rule add fwmark $MARK_SPEC table $TABLE priority $PRIORITY 2>/dev/null || true")
                    append(buildMangleMarking("\$IP6T", true, appUid, perAppEnabled, bypassApps, selectedUids, lanShare))
                    appendLine("\$IP6T -t mangle -D POSTROUTING -o $TUN -p tcp --tcp-flags SYN,RST SYN -j TCPMSS --clamp-mss-to-pmtu 2>/dev/null || true")
                    appendLine("\$IP6T -t mangle -A POSTROUTING -o $TUN -p tcp --tcp-flags SYN,RST SYN -j TCPMSS --clamp-mss-to-pmtu 2>/dev/null || true")
                    append(buildDnsDnat("\$IP6T", true))
                } else {
                    append(buildV6Blackhole(appUid, perAppEnabled, bypassApps, selectedUids))
                }
            }
        }
    }

    internal fun buildHevConfig(
        socksUsername: String?,
        socksPassword: String?,
        socksPort: Int,
        ipv6: Boolean,
        mtu: Int,
        lanSharing: Boolean,
    ): String {
        val v4 = TUN_ADDR_V4.substringBefore("/")
        val v6 = TUN_ADDR_V6.substringBefore("/")
        return buildString {
            appendLine("tunnel:")
            appendLine("  name: '$TUN'")
            appendLine("  mtu: $mtu")
            appendLine("  multi-queue: true")
            if (lanSharing) {
                appendLine("  offload:")
                appendLine("    jumbo: false")
                if (ipv6) appendLine("    tso: false")
            }
            appendLine("  ipv4: '$v4'")
            if (ipv6) appendLine("  ipv6: '$v6'")
            appendLine("socks5:")
            appendLine("  port: $socksPort")
            appendLine("  address: '127.0.0.1'")
            appendLine("  udp: 'udp'")
            if (!socksUsername.isNullOrEmpty() && !socksPassword.isNullOrEmpty()) {
                appendLine("  username: ${socksUsername.toSingleQuotedYamlScalar()}")
                appendLine("  password: ${socksPassword.toSingleQuotedYamlScalar()}")
            }
            appendLine("  tcp-fastopen: false")
            appendLine("misc:")
            appendLine("  task-stack-size: 81920")
            appendLine("  connect-timeout: 5000")
            appendLine("  read-write-timeout: 60000")
            appendLine("  limit-nofile: 65535")
        }
    }

    private fun writeHevConfig(file: File, config: String): Boolean {
        val atomicFile = AtomicFile(file)
        val output = try {
            atomicFile.startWrite()
        } catch (e: Exception) {
            Logs.e("RootProxyManager: failed to open HEV config at ${file.absolutePath}", e)
            return false
        }
        return try {
            output.write(config.toByteArray(Charsets.UTF_8))
            atomicFile.finishWrite(output)
            true
        } catch (e: Exception) {
            atomicFile.failWrite(output)
            Logs.e("RootProxyManager: failed to write HEV config at ${file.absolutePath}", e)
            false
        }
    }

    internal fun buildMangleMarking(
        cmd: String,
        isV6: Boolean,
        appUid: Int,
        perAppEnabled: Boolean,
        bypassApps: Boolean,
        selectedUids: List<String>,
        lanShare: Boolean,
    ): String {
        val allowMode = perAppEnabled && !bypassApps
        val bypassSelected = perAppEnabled && bypassApps && selectedUids.isNotEmpty()
        return buildString {
            appendLine("$cmd -t mangle -N $CHAIN 2>/dev/null || true")
            appendLine("$cmd -t mangle -F $CHAIN")
            appendLine("$cmd -t mangle -A $CHAIN -m mark --mark $FWMARK -j RETURN")
            appendLine("$cmd -t mangle -A $CHAIN -m mark --mark $PROTECTED_VPN_MARK -j RETURN")
            appendLine("$cmd -t mangle -A $CHAIN -m owner --uid-owner $appUid -j RETURN")
            appendLine("$cmd -t mangle -A $CHAIN -o lo -j RETURN")
            systemNetworkBypassUids.forEach {
                appendLine("$cmd -t mangle -A $CHAIN -m owner --uid-owner $it -j RETURN")
            }
            if (bypassSelected) {
                selectedUids.forEach { appendLine("$cmd -t mangle -A $CHAIN -m owner --uid-owner $it -j RETURN") }
            }
            if (!lanShare) appendLine("$cmd -t mangle -A $CHAIN -m owner --uid-owner $DNS_TETHER_UID -j RETURN")
            appendLine("$cmd -t mangle -A $CHAIN -p udp --dport 53 -j MARK --set-xmark $MARK_SPEC")
            appendLine("$cmd -t mangle -A $CHAIN -p tcp --dport 53 -j MARK --set-xmark $MARK_SPEC")
            appendLine("$cmd -t mangle -A $CHAIN -m addrtype --dst-type LOCAL -j RETURN 2>/dev/null || true")
            val cidrs = if (isV6) bypassCidrsV6 else bypassCidrs
            cidrs.forEach { appendLine("$cmd -t mangle -A $CHAIN -d $it -j RETURN") }
            if (isV6) {
                appendLine("for ip6 in \$(ip -6 addr show scope global 2>/dev/null | awk '/inet6/{print \$2}' | cut -d/ -f1); do $cmd -t mangle -A $CHAIN -d \"\$ip6\" -j RETURN 2>/dev/null || true; done")
            } else {
                appendLine("for ip4 in \$(ip -4 addr show 2>/dev/null | awk '/inet /{print \$2}' | cut -d/ -f1); do $cmd -t mangle -A $CHAIN -d \"\$ip4\" -j RETURN 2>/dev/null || true; done")
            }
            if (allowMode) {
                selectedUids.forEach { appendLine("$cmd -t mangle -A $CHAIN -m owner --uid-owner $it -j MARK --set-xmark $MARK_SPEC") }
            } else {
                appendLine("$cmd -t mangle -A $CHAIN -j MARK --set-xmark $MARK_SPEC")
            }
            appendLine("while $cmd -t mangle -D OUTPUT -j $CHAIN 2>/dev/null; do :; done")
            appendLine("$cmd -t mangle -A OUTPUT -j $CHAIN")
        }
    }

    private fun buildDnsDnat(cmd: String, v6: Boolean): String {
        val dns = remoteDnsIps().firstOrNull { it.contains(":") == v6 }
            ?: if (v6) return "" else FALLBACK_LAN_DNS
        val lanCidrs = if (v6) bypassCidrsV6 else bypassCidrs
        return buildString {
            if (v6) appendLine("if $cmd -t nat -S OUTPUT >/dev/null 2>&1; then")
            appendLine("$cmd -t nat -N $DNS_OUT_CHAIN 2>/dev/null || true")
            appendLine("$cmd -t nat -F $DNS_OUT_CHAIN")
            lanCidrs.forEach {
                appendLine("$cmd -t nat -A $DNS_OUT_CHAIN -m mark --mark $MARK_SPEC -d $it -p udp --dport 53 -j DNAT --to-destination $dns")
                appendLine("$cmd -t nat -A $DNS_OUT_CHAIN -m mark --mark $MARK_SPEC -d $it -p tcp --dport 53 -j DNAT --to-destination $dns")
            }
            appendLine("while $cmd -t nat -D OUTPUT -j $DNS_OUT_CHAIN 2>/dev/null; do :; done")
            appendLine("$cmd -t nat -A OUTPUT -j $DNS_OUT_CHAIN")
            if (v6) appendLine("fi")
        }
    }

    private fun buildV6Blackhole(
        appUid: Int,
        perAppEnabled: Boolean,
        bypassApps: Boolean,
        selectedUids: List<String>,
    ): String {
        val allowMode = perAppEnabled && !bypassApps
        val bypassSelected = perAppEnabled && bypassApps && selectedUids.isNotEmpty()
        val reject = "-j REJECT --reject-with icmp6-adm-prohibited"
        return buildString {
            appendLine("\$IP6T -t filter -N $V6_CHAIN 2>/dev/null || true")
            appendLine("\$IP6T -t filter -F $V6_CHAIN")
            appendLine("\$IP6T -t filter -A $V6_CHAIN -m mark --mark $FWMARK -j RETURN")
            appendLine("\$IP6T -t filter -A $V6_CHAIN -m mark --mark $PROTECTED_VPN_MARK -j RETURN")
            appendLine("\$IP6T -t filter -A $V6_CHAIN -m owner --uid-owner $appUid -j RETURN")
            appendLine("\$IP6T -t filter -A $V6_CHAIN -o lo -j RETURN")
            systemNetworkBypassUids.forEach {
                appendLine("\$IP6T -t filter -A $V6_CHAIN -m owner --uid-owner $it -j RETURN")
            }
            appendLine("\$IP6T -t filter -A $V6_CHAIN -m owner --uid-owner $DNS_TETHER_UID -j RETURN")
            bypassCidrsV6.forEach { appendLine("\$IP6T -t filter -A $V6_CHAIN -d $it -j RETURN") }
            if (bypassSelected) {
                selectedUids.forEach { appendLine("\$IP6T -t filter -A $V6_CHAIN -m owner --uid-owner $it -j RETURN") }
            }
            if (allowMode) {
                selectedUids.forEach { appendLine("\$IP6T -t filter -A $V6_CHAIN -m owner --uid-owner $it $reject") }
            } else {
                appendLine("\$IP6T -t filter -A $V6_CHAIN $reject")
            }
            appendLine("while \$IP6T -t filter -D OUTPUT -j $V6_CHAIN 2>/dev/null; do :; done")
            appendLine("\$IP6T -t filter -A OUTPUT -j $V6_CHAIN")
        }
    }

    private fun buildLanShareSetup(captureDeviceTraffic: Boolean, ipv6: Boolean, mtu: Int): String {
        val dns = remoteDnsIps().firstOrNull { !it.contains(":") } ?: FALLBACK_LAN_DNS
        val lanCidrs = listOf("10.0.0.0/8", "172.16.0.0/12", "192.168.0.0/16")
        return buildString {
            appendLine("set +e")
            appendLine("echo 1 > /proc/sys/net/ipv4/ip_forward 2>/dev/null || true")
            appendLine("\$IPT -N $FWD_CHAIN 2>/dev/null || true")
            appendLine("\$IPT -F $FWD_CHAIN")
            appendLine("\$IPT -A $FWD_CHAIN -i $TUN -j ACCEPT")
            appendLine("\$IPT -A $FWD_CHAIN -o $TUN -j ACCEPT")
            appendLine("while \$IPT -D FORWARD -j $FWD_CHAIN 2>/dev/null; do :; done")
            appendLine("\$IPT -I FORWARD -j $FWD_CHAIN")
            appendLine("\$IPT -t mangle -D FORWARD -o $TUN -p tcp --tcp-flags SYN,RST SYN -j TCPMSS --set-mss 1350 2>/dev/null || true")
            appendLine("\$IPT -t mangle -A FORWARD -o $TUN -p tcp --tcp-flags SYN,RST SYN -j TCPMSS --set-mss 1350")
            appendLine("\$IPT -t nat -N $DNS_CHAIN 2>/dev/null || true")
            appendLine("\$IPT -t nat -F $DNS_CHAIN")
            lanInterfaces.forEach { iface ->
                lanCidrs.forEach { cidr ->
                    appendLine("\$IPT -t nat -A $DNS_CHAIN -i $iface -d $cidr -p udp --dport 53 -j DNAT --to $dns")
                }
            }
            appendLine("while \$IPT -t nat -D PREROUTING -j $DNS_CHAIN 2>/dev/null; do :; done")
            appendLine("\$IPT -t nat -A PREROUTING -j $DNS_CHAIN")
            appendLine("ip rule add iif lo goto 6000 pref 5000 2>/dev/null || true")
            appendLine("ip rule add iif $TUN lookup main suppress_prefixlength 0 pref 5010 2>/dev/null || true")
            appendLine("ip rule add iif $TUN goto 6000 pref 5020 2>/dev/null || true")
            appendLine("ip rule add to 10.0.0.0/8 lookup main pref 5025 2>/dev/null || true")
            appendLine("ip rule add to 172.16.0.0/12 lookup main pref 5026 2>/dev/null || true")
            appendLine("ip rule add to 192.168.0.0/16 lookup main pref 5027 2>/dev/null || true")
            appendLine("ip rule add from 10.0.0.0/8 lookup $TABLE pref 5030 2>/dev/null || true")
            appendLine("ip rule add from 172.16.0.0/12 lookup $TABLE pref 5040 2>/dev/null || true")
            appendLine("ip rule add from 192.168.0.0/16 lookup $TABLE pref 5050 2>/dev/null || true")
            appendLine("ip rule add nop pref 6000 2>/dev/null || true")

            appendLine("\$IP6T -N $V6_FWD_CHAIN 2>/dev/null || true")
            appendLine("\$IP6T -F $V6_FWD_CHAIN")
            appendLine("while \$IP6T -D FORWARD -j $V6_FWD_CHAIN 2>/dev/null; do :; done")
            appendLine("\$IP6T -I FORWARD -j $V6_FWD_CHAIN")
            if (ipv6) {
                if (!captureDeviceTraffic) {
                    appendLine("ip -6 addr replace $TUN_ADDR_V6 dev $TUN 2>/dev/null || ip -6 addr add $TUN_ADDR_V6 dev $TUN 2>/dev/null || true")
                    appendLine("ip -6 route replace default dev $TUN table $TABLE mtu $mtu 2>/dev/null || true")
                    appendLine("ip -6 rule add fwmark $MARK_SPEC table $TABLE priority $PRIORITY 2>/dev/null || true")
                }
                appendLine("\$IP6T -A $V6_FWD_CHAIN -i $TUN -j ACCEPT")
                appendLine("\$IP6T -A $V6_FWD_CHAIN -o $TUN -j ACCEPT")
                appendLine("\$IP6T -t mangle -N $V6_PRE_CHAIN 2>/dev/null || true")
                appendLine("\$IP6T -t mangle -F $V6_PRE_CHAIN")
                lanInterfaces.forEach { iface ->
                    appendLine("\$IP6T -t mangle -A $V6_PRE_CHAIN -i $iface -p udp --dport 53 -j MARK --set-xmark $MARK_SPEC")
                    appendLine("\$IP6T -t mangle -A $V6_PRE_CHAIN -i $iface -p tcp --dport 53 -j MARK --set-xmark $MARK_SPEC")
                    bypassCidrsV6.forEach { cidr ->
                        appendLine("\$IP6T -t mangle -A $V6_PRE_CHAIN -i $iface -d $cidr -j RETURN")
                    }
                    appendLine("\$IP6T -t mangle -A $V6_PRE_CHAIN -i $iface -j MARK --set-xmark $MARK_SPEC")
                }
                appendLine("while \$IP6T -t mangle -D PREROUTING -j $V6_PRE_CHAIN 2>/dev/null; do :; done")
                appendLine("\$IP6T -t mangle -A PREROUTING -j $V6_PRE_CHAIN")
                appendLine("\$IP6T -A $V6_FWD_CHAIN -j REJECT --reject-with icmp6-no-route")
            } else {
                appendLine("\$IP6T -A $V6_FWD_CHAIN -j REJECT --reject-with icmp6-no-route")
            }
        }
    }

    private fun buildTeardown(context: Context): String {
        val runDir = File(context.filesDir, RootShell.ROOT_RUNTIME_DIR)
        val pidFile = File(runDir, "tun2socks.pid").absolutePath
        val cfgPath = File(runDir, "tun2socks.yml").absolutePath
        val oomGuardPid = File(runDir, "oomguard.pid").absolutePath
        val corePid = Process.myPid()
        return buildString {
            append(iptInitPreamble())
            for (cmd in listOf("\$IPT", "\$IP6T")) {
                appendLine("while $cmd -t mangle -D OUTPUT -j $CHAIN 2>/dev/null; do :; done")
                appendLine("$cmd -t mangle -F $CHAIN 2>/dev/null || true")
                appendLine("$cmd -t mangle -X $CHAIN 2>/dev/null || true")
                appendLine("while $cmd -t mangle -D POSTROUTING -o $TUN -p tcp --tcp-flags SYN,RST SYN -j TCPMSS --clamp-mss-to-pmtu 2>/dev/null; do :; done")
            }
            appendLine("while \$IP6T -t filter -D OUTPUT -j $V6_CHAIN 2>/dev/null; do :; done")
            appendLine("\$IP6T -t filter -F $V6_CHAIN 2>/dev/null || true")
            appendLine("\$IP6T -t filter -X $V6_CHAIN 2>/dev/null || true")
            appendLine("if [ -f '$oomGuardPid' ]; then P=\$(cat '$oomGuardPid'); kill \"\$P\" 2>/dev/null || true; kill -9 \"\$P\" 2>/dev/null || true; fi")
            appendLine("rm -f '$oomGuardPid'")
            appendLine("while ip rule del fwmark $MARK_SPEC table $TABLE priority $PRIORITY 2>/dev/null; do :; done")
            appendLine("while ip -6 rule del fwmark $MARK_SPEC table $TABLE priority $PRIORITY 2>/dev/null; do :; done")
            appendLine("while ip rule del fwmark 1 table $TABLE priority $PRIORITY 2>/dev/null; do :; done")
            appendLine("while ip -6 rule del fwmark 1 table $TABLE priority $PRIORITY 2>/dev/null; do :; done")
            appendLine("ip route flush table $TABLE 2>/dev/null || true")
            appendLine("ip -6 route flush table $TABLE 2>/dev/null || true")
            appendLine("while \$IPT -D FORWARD -j $FWD_CHAIN 2>/dev/null; do :; done")
            appendLine("\$IPT -F $FWD_CHAIN 2>/dev/null || true")
            appendLine("\$IPT -X $FWD_CHAIN 2>/dev/null || true")
            appendLine("while \$IPT -t mangle -D FORWARD -o $TUN -p tcp --tcp-flags SYN,RST SYN -j TCPMSS --set-mss 1350 2>/dev/null; do :; done")
            appendLine("while \$IPT -t nat -D PREROUTING -j $DNS_CHAIN 2>/dev/null; do :; done")
            appendLine("\$IPT -t nat -F $DNS_CHAIN 2>/dev/null || true")
            appendLine("\$IPT -t nat -X $DNS_CHAIN 2>/dev/null || true")
            appendLine("while \$IPT -t nat -D OUTPUT -j $DNS_OUT_CHAIN 2>/dev/null; do :; done")
            appendLine("\$IPT -t nat -F $DNS_OUT_CHAIN 2>/dev/null || true")
            appendLine("\$IPT -t nat -X $DNS_OUT_CHAIN 2>/dev/null || true")
            appendLine("while \$IP6T -t nat -D OUTPUT -j $DNS_OUT_CHAIN 2>/dev/null; do :; done")
            appendLine("\$IP6T -t nat -F $DNS_OUT_CHAIN 2>/dev/null || true")
            appendLine("\$IP6T -t nat -X $DNS_OUT_CHAIN 2>/dev/null || true")
            appendLine("while \$IP6T -D FORWARD -j $V6_FWD_CHAIN 2>/dev/null; do :; done")
            appendLine("\$IP6T -F $V6_FWD_CHAIN 2>/dev/null || true")
            appendLine("\$IP6T -X $V6_FWD_CHAIN 2>/dev/null || true")
            appendLine("while \$IP6T -t mangle -D PREROUTING -j $V6_PRE_CHAIN 2>/dev/null; do :; done")
            appendLine("\$IP6T -t mangle -F $V6_PRE_CHAIN 2>/dev/null || true")
            appendLine("\$IP6T -t mangle -X $V6_PRE_CHAIN 2>/dev/null || true")
            for (pref in listOf(5000, 5010, 5020, 5025, 5026, 5027, 5030, 5040, 5050, 6000)) {
                appendLine("while ip rule del pref $pref 2>/dev/null; do :; done")
            }
            appendLine("ip link set dev $TUN down 2>/dev/null || true")
            appendLine("if [ -f '$pidFile' ]; then P=\$(cat '$pidFile'); kill \"\$P\" 2>/dev/null || true; sleep 0.2; kill -9 \"\$P\" 2>/dev/null || true; fi")
            appendLine("pkill -9 -f '$cfgPath' 2>/dev/null || true")
            appendLine("rm -f '$pidFile'")
            appendLine("echo 0 > /proc/$corePid/oom_score_adj 2>/dev/null || true")
        }
    }
}

internal fun String.toSingleQuotedYamlScalar(): String = "'${replace("'", "''")}'"
