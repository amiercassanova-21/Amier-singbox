package io.nekohasekai.sagernet.ui.components.preferences

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.nekohasekai.sagernet.Key
import io.nekohasekai.sagernet.R

@StringRes
fun resolvePreferenceHelpRes(key: String): Int? = when (key) {
    Key.PROFILE_NAME, Key.NAME -> R.string.pref_help_profile_name
    Key.GROUP_NAME -> R.string.pref_help_group_name
    Key.GROUP_OUTBOUND_DNS -> R.string.pref_help_group_outbound_dns
    Key.SUBSCRIPTION_LINK -> R.string.pref_help_subscription_link
    Key.SUBSCRIPTION_SERVER_DNS -> R.string.pref_help_subscription_server_dns
    Key.SUBSCRIPTION_FILTER_REGEX -> R.string.pref_help_subscription_filter_regex
    Key.SUBSCRIPTION_AUTO_UPDATE_DELAY -> R.string.pref_help_subscription_auto_update_delay
    Key.SUBSCRIPTION_USER_AGENT -> R.string.pref_help_subscription_user_agent
    Key.SUBSCRIPTION_HWID -> R.string.pref_help_subscription_hwid
    Key.PROXY_SET_GROUP_FILTER -> R.string.pref_help_proxy_set_group_filter
    Key.PROXY_SET_TEST_URL -> R.string.pref_help_proxy_set_test_url
    Key.PROXY_SET_INTERVAL -> R.string.pref_help_proxy_set_interval
    Key.PROXY_SET_IDLE_TIMEOUT -> R.string.pref_help_proxy_set_idle_timeout
    Key.PROXY_SET_TOLERANCE -> R.string.pref_help_proxy_set_tolerance
    Key.ROUTE_NAME -> R.string.pref_help_route_name
    Key.ROUTE_DOMAIN -> R.string.pref_help_route_domain
    Key.ROUTE_IP -> R.string.pref_help_route_ip
    Key.ROUTE_PORT -> R.string.pref_help_route_port
    Key.ROUTE_SOURCE -> R.string.pref_help_route_source
    Key.ROUTE_SOURCE_PORT -> R.string.pref_help_route_source_port
    Key.ROUTE_PROTOCOL -> R.string.pref_help_route_protocol
    Key.ROUTE_RULESET -> R.string.pref_help_route_ruleset
    Key.ROUTE_SSID -> R.string.pref_help_route_ssid
    Key.ROUTE_BSSID -> R.string.pref_help_route_bssid
    Key.ROUTE_CLASH_MODE -> R.string.pref_help_route_clash_mode
    Key.ROUTE_CLIENT_TYPE -> R.string.pref_help_route_client_type
    Key.ROUTE_NETWORK_TYPE -> R.string.pref_help_route_network_type
    Key.ROUTE_NETWORK_INTERFACE_ADDRESS -> R.string.pref_help_route_network_interface_address
    Key.ROUTE_DNS_SERVER_ADDRESS -> R.string.pref_help_route_dns_server_address
    Key.ROUTE_DNS_SEARCH_DOMAIN -> R.string.pref_help_route_dns_search_domain
    Key.ROUTE_PACKAGE_NAME_REGEX -> R.string.pref_help_route_package_regex
    Key.ROUTE_OVERRIDE_ADDRESS -> R.string.pref_help_route_override_address
    Key.ROUTE_OVERRIDE_PORT -> R.string.pref_help_route_override_port
    Key.ROUTE_RESOLVE_CLIENT_SUBNET -> R.string.pref_help_route_resolve_client_subnet
    Key.ROUTE_RESOLVE_REWRITE_TTL -> R.string.pref_help_route_resolve_rewrite_ttl
    Key.ROUTE_SNIFF_TIMEOUT -> R.string.pref_help_route_sniff_timeout
    Key.ROUTE_SNIFFERS -> R.string.pref_help_route_sniffers
    Key.ROUTE_TLS_FRAGMENT_FALLBACK_DELAY, Key.TLS_FRAGMENT_FALLBACK_DELAY -> R.string.pref_help_tls_fragment_fallback_delay
    Key.ROUTE_TLS_SPOOF, Key.TLS_SPOOF -> R.string.pref_help_tls_spoof
    Key.ROUTE_TLS_SPOOF_METHOD, Key.TLS_SPOOF_METHOD -> R.string.pref_help_tls_spoof_method
    Key.REMOTE_DNS -> R.string.pref_help_remote_dns
    Key.DIRECT_DNS -> R.string.pref_help_direct_dns
    Key.BOOTSTRAP_DNS -> R.string.pref_help_bootstrap_dns
    Key.DNS_HOSTS -> R.string.pref_help_dns_hosts
    Key.DNS_CACHE_CAPACITY -> R.string.pref_help_dns_cache_capacity
    Key.DNS_OPTIMISTIC_CACHE -> R.string.pref_help_dns_optimistic_cache
    Key.DNS_QUERY_TIMEOUT -> R.string.pref_help_dns_query_timeout
    Key.LOCAL_DNS_PORT -> R.string.pref_help_local_dns_port
    Key.FAKE_DNS_RANGE_4 -> R.string.pref_help_fake_dns_range_4
    Key.FAKE_DNS_RANGE_6 -> R.string.pref_help_fake_dns_range_6
    Key.VPN_SESSION_NAME -> R.string.pref_help_vpn_session_name
    Key.HTTP_PROXY_BYPASS -> R.string.pref_help_http_proxy_bypass
    Key.DEBUG_LISTEN -> R.string.pref_help_debug_listen
    Key.LOG_MAX_LINE -> R.string.pref_help_log_max_line
    Key.IP_TEST_SERVERS -> R.string.pref_help_ip_test_servers
    Key.MDNS_INTERFACES -> R.string.pref_help_mdns_interfaces
    Key.NETWORK_PREFERRED_INTERFACES -> R.string.pref_help_network_preferred_interfaces
    Key.NTP_ADDRESS -> R.string.pref_help_ntp_address
    Key.NTP_PORT -> R.string.pref_help_ntp_port
    Key.NTP_INTERVAL -> R.string.pref_help_ntp_interval
    Key.RULES_GEOIP_URL -> R.string.pref_help_rules_geoip_url
    Key.RULES_GEOSITE_URL -> R.string.pref_help_rules_geosite_url
    Key.RULES_UPDATE_INTERVAL -> R.string.pref_help_rules_update_interval
    Key.TCP_KEEP_ALIVE_IDLE -> R.string.pref_help_tcp_keep_alive_idle
    Key.TCP_KEEP_ALIVE_INTERVAL -> R.string.pref_help_tcp_keep_alive_interval
    Key.UDP_TIMEOUT -> R.string.pref_help_udp_timeout
    Key.UPLOAD_SPEED, Key.SERVER_UPLOAD_SPEED -> R.string.pref_help_upload_speed
    Key.DOWNLOAD_SPEED, Key.SERVER_DOWNLOAD_SPEED -> R.string.pref_help_download_speed
    Key.WEBDAV_SERVER -> R.string.pref_help_webdav_server
    Key.WEBDAV_PATH -> R.string.pref_help_webdav_path
    Key.WEBDAV_USERNAME -> R.string.pref_help_webdav_username
    Key.WEBDAV_PASSWORD -> R.string.pref_help_webdav_password
    Key.SERVER_ADDRESS, Key.SERVER -> R.string.pref_help_server_address
    Key.SERVER_PORT -> R.string.pref_help_server_port
    Key.SERVER_PORTS -> R.string.pref_help_server_ports
    Key.USERNAME, Key.SERVER_USERNAME -> R.string.pref_help_username
    Key.PASSWORD, Key.SERVER_PASSWORD, Key.SERVER_PASSWORD1, Key.AUTH -> R.string.pref_help_password
    Key.UUID, Key.SERVER_USER_ID -> R.string.pref_help_uuid
    Key.ALTER_ID -> R.string.pref_help_alter_id
    Key.SNI, Key.SERVER_SNI, Key.TLS_SERVER_NAME, Key.SERVER_NAME -> R.string.pref_help_sni
    Key.ALPN, Key.SERVER_ALPN -> R.string.pref_help_alpn
    Key.HOST, Key.SERVER_HOST, Key.OBFS_HOST -> R.string.pref_help_host
    Key.PATH, Key.SERVER_PATH -> R.string.pref_help_path
    Key.HEADERS, Key.SERVER_HEADERS -> R.string.pref_help_headers
    Key.CERTIFICATE, Key.CERTIFICATES, Key.SERVER_CERTIFICATES, Key.CERTIFICATE_AUTHORITY -> R.string.pref_help_certificates
    Key.CERTIFICATE_SHA256, Key.CERT_PUBLIC_KEY_SHA256, Key.SERVER_PINNED_CERT_CHAIN_SHA256, Key.PEER_FINGERPRINT, Key.TLS_PEER_FINGERPRINT -> R.string.pref_help_cert_sha256
    Key.CLIENT_CERT, Key.CLIENT_CERTIFICATE, Key.MCA_CERTIFICATE -> R.string.pref_help_client_cert
    Key.CLIENT_KEY, Key.MCA_KEY -> R.string.pref_help_client_key
    Key.CLIENT_KEY_PASSWORD, Key.MCA_KEY_PASSWORD -> R.string.pref_help_client_key_password
    Key.ECH_CONFIG -> R.string.pref_help_ech_config
    Key.ECH_QUERY_SERVER_NAME -> R.string.pref_help_ech_query_server_name
    Key.REALITY_PUB_KEY -> R.string.pref_help_reality_pub_key
    Key.REALITY_SHORT_ID -> R.string.pref_help_reality_short_id
    Key.WS_MAX_EARLY_DATA -> R.string.pref_help_ws_max_early_data
    Key.EARLY_DATA_HEADER_NAME -> R.string.pref_help_early_data_header_name
    Key.SERVER_OBFS, Key.SERVER_OBFS_PARAM, Key.SERVER_PROTOCOL_PARAM, Key.PLUGIN_CONFIG -> R.string.pref_help_obfs
    Key.MTU, Key.SERVER_MTU, Key.INITIAL_MTU, Key.MINIMUM_MTU -> R.string.pref_help_mtu
    Key.MUX_CONCURRENCY, Key.MAX_CONCURRENT_STREAMS, Key.SERVER_INSECURE_CONCURRENCY -> R.string.pref_help_mux_concurrency
    Key.MUX_MAX_CONNECTIONS -> R.string.pref_help_mux_max_connections
    Key.MUX_MIN_STREAMS -> R.string.pref_help_mux_min_streams
    Key.MUX_BRUTAL_UP_MBPS -> R.string.pref_help_mux_brutal_up
    Key.MUX_BRUTAL_DOWN_MBPS -> R.string.pref_help_mux_brutal_down
    Key.SERVER_HOP_INTERVAL, Key.HOP_INTERVAL_MAX, Key.HOP_INTERVAL_JITTER -> R.string.pref_help_hop_interval
    Key.STREAM_RECEIVE_WINDOW, Key.CONNECTION_RECEIVE_WINDOW, Key.SERVER_STREAM_RECEIVE_WINDOW, Key.SERVER_CONNECTION_RECEIVE_WINDOW -> R.string.pref_help_receive_window
    Key.CONGESTION_CONTROL, Key.QUIC_CONGESTION_CONTROL, Key.BBR_PROFILE -> R.string.pref_help_congestion_control
    Key.IDLE_SESSION_CHECK_INTERVAL, Key.IDLE_SESSION_TIMEOUT, Key.IDLE_TIMEOUT, Key.TUNNEL_TIMEOUT -> R.string.pref_help_idle_session
    Key.MIN_IDLE_SESSION -> R.string.pref_help_min_idle_session
    Key.KEEP_ALIVE_INTERVAL, Key.KEEP_ALIVE_PERIOD, Key.PERSISTENT_KEEPALIVE_INTERVAL, Key.PEER_PERSISTENT_KEEPALIVE -> R.string.pref_help_keepalive
    Key.CLIENT_METADATA -> R.string.pref_help_client_metadata
    Key.INITIAL_PACKET_SIZE -> R.string.pref_help_initial_packet_size
    Key.MAX_PATHS -> R.string.pref_help_max_paths
    Key.EXTRA_PATHS -> R.string.pref_help_extra_paths
    Key.LOCAL_ADDRESS -> R.string.pref_help_local_address
    Key.PRIVATE_KEY, Key.SERVER_PRIVATE_KEY -> R.string.pref_help_private_key
    Key.PEER_PUBLIC_KEY, Key.SERVER_PUBLIC_KEY -> R.string.pref_help_public_key
    Key.PEER_PRE_SHARED_KEY, Key.PRE_SHARED_KEY, Key.PSK -> R.string.pref_help_psk
    Key.RESERVED -> R.string.pref_help_reserved
    Key.LISTEN_PORT -> R.string.pref_help_listen_port
    Key.JC -> R.string.pref_help_awg_jc
    Key.JMIN -> R.string.pref_help_awg_jmin
    Key.JMAX -> R.string.pref_help_awg_jmax
    Key.S1 -> R.string.pref_help_awg_s1
    Key.S2 -> R.string.pref_help_awg_s2
    Key.S3 -> R.string.pref_help_awg_s3
    Key.S4 -> R.string.pref_help_awg_s4
    Key.H1, Key.H2, Key.H3, Key.H4 -> R.string.pref_help_awg_h
    Key.I1, Key.I2, Key.I3, Key.I4, Key.I5 -> R.string.pref_help_awg_i
    Key.HEADER_PROTECTION_KEY -> R.string.pref_help_awg_header_protection_key
    Key.CONTENT_PADDING_ADDITION -> R.string.pref_help_awg_content_padding
    Key.REKEY_AFTER_TIME, Key.REKEY_TIMEOUT, Key.REJECT_AFTER_TIME, Key.KEEPALIVE_TIMEOUT, Key.MAX_HANDSHAKE_ATTEMPTS -> R.string.pref_help_awg_timing
    Key.DOMAINS -> R.string.pref_help_mdns_domains
    Key.ENCRYPTION_KEY -> R.string.pref_help_mdns_encryption_key
    Key.RESOLVERS -> R.string.pref_help_mdns_resolvers
    Key.LOCAL_DNS_CACHE_MAX_RECORDS, Key.LOCAL_DNS_CACHE_TTL_SECONDS, Key.LOCAL_DNS_PENDING_TIMEOUT_SECONDS, Key.DNS_RESPONSE_FRAGMENT_TIMEOUT_SECONDS, Key.LOCAL_DNS_CACHE_FLUSH_INTERVAL_SECONDS -> R.string.pref_help_mdns_dns_cache
    Key.PACKET_DUPLICATION_COUNT, Key.SETUP_PACKET_DUPLICATION_COUNT, Key.STREAM_RESOLVER_FAILOVER_RESEND_THRESHOLD, Key.STREAM_RESOLVER_FAILOVER_COOLDOWN, Key.AUTO_DISABLE_TIMEOUT_WINDOW_SECONDS -> R.string.pref_help_mdns_health
    Key.COMPRESSION_MIN_SIZE -> R.string.pref_help_mdns_compression
    Key.MIN_UPLOAD_MTU, Key.MIN_DOWNLOAD_MTU, Key.MAX_UPLOAD_MTU, Key.MAX_DOWNLOAD_MTU, Key.MTU_TEST_RETRIES, Key.MTU_TEST_TIMEOUT, Key.MTU_TEST_PARALLELISM -> R.string.pref_help_mdns_mtu
    Key.RX_TX_WORKERS, Key.TUNNEL_PROCESS_WORKERS, Key.TUNNEL_PACKET_TIMEOUT_SECONDS, Key.DISPATCHER_IDLE_POLL_INTERVAL_SECONDS, Key.RX_CHANNEL_SIZE, Key.SOCKS_UDP_ASSOCIATE_READ_TIMEOUT_SECONDS, Key.CLIENT_TERMINAL_STREAM_RETENTION_SECONDS, Key.CLIENT_CANCELLED_SETUP_RETENTION_SECONDS -> R.string.pref_help_mdns_runtime
    Key.SESSION_INIT_RETRY_BASE_SECONDS, Key.SESSION_INIT_RETRY_STEP_SECONDS, Key.SESSION_INIT_RETRY_LINEAR_AFTER, Key.SESSION_INIT_RETRY_MAX_SECONDS, Key.SESSION_INIT_BUSY_RETRY_INTERVAL_SECONDS, Key.SESSION_INIT_RACING_COUNT, Key.PING_AGGRESSIVE_INTERVAL_SECONDS, Key.PING_LAZY_INTERVAL_SECONDS, Key.PING_COOLDOWN_INTERVAL_SECONDS, Key.PING_COLD_INTERVAL_SECONDS, Key.PING_WARM_THRESHOLD_SECONDS, Key.PING_COOL_THRESHOLD_SECONDS, Key.PING_COLD_THRESHOLD_SECONDS -> R.string.pref_help_mdns_session_ping
    Key.MAX_PACKETS_PER_BATCH, Key.ARQ_WINDOW_SIZE, Key.ARQ_INITIAL_RTO_SECONDS, Key.ARQ_MAX_RTO_SECONDS, Key.ARQ_CONTROL_INITIAL_RTO_SECONDS, Key.ARQ_CONTROL_MAX_RTO_SECONDS, Key.ARQ_MAX_CONTROL_RETRIES, Key.ARQ_INACTIVITY_TIMEOUT_SECONDS, Key.ARQ_DATA_PACKET_TTL_SECONDS, Key.ARQ_CONTROL_PACKET_TTL_SECONDS, Key.ARQ_MAX_DATA_RETRIES, Key.ARQ_DATA_NACK_MAX_GAP, Key.ARQ_DATA_NACK_INITIAL_DELAY_SECONDS, Key.ARQ_DATA_NACK_REPEAT_SECONDS, Key.ARQ_TERMINAL_DRAIN_TIMEOUT_SECONDS, Key.ARQ_TERMINAL_ACK_WAIT_TIMEOUT_SECONDS -> R.string.pref_help_mdns_arq
    Key.CLI_STRATEGY -> R.string.pref_help_byedpi_cli
    Key.AUTH_KEY -> R.string.pref_help_tailscale_auth_key
    Key.CONTROL_URL -> R.string.pref_help_tailscale_control_url
    Key.HOSTNAME, Key.LOCAL_HOSTNAME -> R.string.pref_help_tailscale_hostname
    Key.STATE_DIRECTORY, Key.TAILDROP_DIRECTORY -> R.string.pref_help_tailscale_state_dir
    Key.EXIT_NODE -> R.string.pref_help_tailscale_exit_node
    Key.ADVERTISE_ROUTES -> R.string.pref_help_tailscale_routes
    Key.ADVERTISE_TAGS -> R.string.pref_help_tailscale_tags
    Key.DERP_MAP_URL, Key.DERP_REGION, Key.DERP_SERVERS, Key.SERVER_DISCO_KEY -> R.string.pref_help_tailscale_derp
    Key.CIPHER, Key.DATA_CIPHERS, Key.COMPRESSION -> R.string.pref_help_openvpn_cipher
    Key.CONTROL_WRAP_TYPE, Key.CONTROL_WRAP_KEY, Key.CONTROL_WRAP_DIRECTION -> R.string.pref_help_openvpn_tls_crypt
    Key.REMOTE_CERTIFICATE_KU, Key.REMOTE_CERTIFICATE_EKU -> R.string.pref_help_openvpn_cert_ku
    Key.AUTH_GROUP, Key.FLAVOR, Key.REPORTED_OS, Key.USER_AGENT, Key.SERVER_NAME_TYPE, Key.HTTP_VERSION, Key.NETWORK, Key.TRAFFIC_PATTERN, Key.USER_KEY -> R.string.pref_help_openconnect_auth_group
    Key.COMMAND_ARGS, Key.CONFIG_FILE_NAME, Key.ENVIRONMENT -> R.string.pref_help_custom_plugin
    Key.REALM_SERVER_URL, Key.REALM_TOKEN, Key.REALM_ID, Key.REALM_STUN_SERVERS -> R.string.pref_help_hysteria_realm
    Key.SSH_CIPHER, Key.SSH_MAC, Key.SSH_KEX_ALGORITHM -> R.string.pref_help_ssh_algorithms
    Key.RELAY_SERVER_PORT, Key.RELAY_SERVER_STATIC_ENDPOINTS -> R.string.pref_help_tailscale_relay
    Key.UDP_TIMEOUT, Key.UDP_NAT_MAX -> R.string.pref_help_endpoint_udp_nat
    Key.COOKIE, Key.CLIENT_VERSION, Key.TOKEN_SECRET, Key.TOKEN_PIN, Key.TOKEN_DEVICE_ID -> R.string.pref_help_openconnect_session
    Key.MOBILE_PLATFORM_VERSION, Key.MOBILE_DEVICE_TYPE, Key.MOBILE_DEVICE_UNIQUE_ID -> R.string.pref_help_openconnect_mobile
    Key.CSD_WRAPPER_PATH, Key.HIP_WRAPPER_PATH, Key.TNCC_WRAPPER_PATH, Key.FORTINET_HOST_CHECK -> R.string.pref_help_openconnect_hostcheck
    Key.DTLS_LOCAL_PORT, Key.BASE_MTU, Key.DPD_INTERVAL, Key.RECONNECT_TIMEOUT, Key.TROJAN_INTERVAL, Key.QUEUE_LENGTH -> R.string.pref_help_openconnect_tuning
    else -> null
}

@Composable
fun resolvePreferenceHelpText(key: String): String? = resolvePreferenceHelpRes(key)?.let { stringResource(it) }
