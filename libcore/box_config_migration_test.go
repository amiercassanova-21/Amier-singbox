package libcore

import (
	"context"
	"encoding/json"
	"fmt"
	"io"
	"net"
	"net/http"
	"net/http/httptest"
	"net/url"
	"strings"
	"testing"
	"time"

	"github.com/miekg/dns"
	box "github.com/sagernet/sing-box"
	"github.com/sagernet/sing-box/adapter"
	"github.com/sagernet/sing-box/boxapi"
	"github.com/sagernet/sing-box/option"
	"github.com/sagernet/sing/service"
)

const oldConfig = `{
 "log":{"disabled":true},
 "inbounds":[{"type":"tun","tag":"tun-in","inet4_address":["172.19.0.1/28"],"endpoint_independent_nat":true,"sniff":true,"sniff_override_destination":true,"domain_strategy":"prefer_ipv4"}],
 "outbounds":[{"type":"selector","tag":"proxy","outbounds":["direct"]},{"type":"direct","tag":"direct"},{"type":"block","tag":"block"},{"type":"dns","tag":"dns-out"}],
 "dns":{"independent_cache":true,"final":"dns-remote","fakeip":{"enabled":true,"inet4_range":"198.18.0.0/15","inet6_range":"fc00::/18"},"servers":[
  {"address":"rcode://success","tag":"dns-block"},
  {"address":"local","tag":"dns-local","detour":"direct"},
  {"address":"223.5.5.5","tag":"dns-direct","detour":"direct","address_resolver":"dns-local","strategy":"prefer_ipv4"},
  {"address":"https://dns.example/dns-query","tag":"dns-remote","address_resolver":"dns-direct","strategy":"prefer_ipv4"},
  {"address":"fakeip","tag":"dns-fake","strategy":"ipv4_only"}],
  "rules":[{"outbound":["any"],"server":"dns-direct"},{"domain":["blocked.example"],"server":"dns-block"},{"inbound":["tun-in"],"server":"dns-fake","disable_cache":true}]},
 "route":{"rules":[{"port":[53],"outbound":"dns-out"},{"domain":["blocked.example"],"outbound":"block"}]}
}`

func parseMigrated(t *testing.T, input string) (context.Context, option.Options, configObject) {
	t.Helper()
	content, err := migrateConfig(input)
	if err != nil {
		t.Fatal(err)
	}
	ctx := box.Context(context.Background(), arcaenboxAndroidInboundRegistry(), arcaenboxAndroidOutboundRegistry(), arcaenboxAndroidEndpointRegistry(), arcaenboxAndroidDNSTransportRegistry(nil), arcaenboxAndroidServiceRegistry(), arcaenboxAndroidCertificateRegistry())
	var options option.Options
	if err = options.UnmarshalJSONContext(ctx, content); err != nil {
		t.Fatalf("%v\n%s", err, content)
	}
	var m configObject
	_ = json.Unmarshal(content, &m)
	return ctx, options, m
}

func TestLegacyDNSAndTunMigration(t *testing.T) {
	_, _, m := parseMigrated(t, oldConfig)
	route := object(m["route"])
	dns := object(m["dns"])
	if object(route["default_domain_resolver"])["server"] != "dns-direct" || object(route["default_domain_resolver"])["strategy"] != "prefer_ipv4" {
		t.Fatal("lost node DNS resolver")
	}
	if dns["fakeip"] != nil || dns["independent_cache"] != nil {
		t.Fatal("legacy DNS options remain")
	}
	servers := array(dns["servers"])
	if object(servers[2])["detour"] != "proxy" {
		t.Fatal("remote DNS bypassed proxy")
	}
	rules := array(dns["rules"])
	if object(rules[0])["rcode"] != "NOERROR" {
		t.Fatal("blocking DNS response changed")
	}
	if len(array(object(rules[len(rules)-1])["query_type"])) != 2 {
		t.Fatal("fake DNS must only handle A/AAAA")
	}
	in := object(array(m["inbounds"])[0])
	if len(array(in["address"])) != 1 || in["sniff"] != nil {
		t.Fatal("legacy TUN remains")
	}
	if object(array(route["rules"])[0])["action"] != "sniff" {
		t.Fatal("lost sniff override")
	}
	again, err := migrateConfig(string(mustJSON(m)))
	if err != nil {
		t.Fatal(err)
	}
	var same configObject
	_ = json.Unmarshal(again, &same)
	if string(mustJSON(same)) != string(mustJSON(m)) {
		t.Fatal("migration is not idempotent")
	}
}
func mustJSON(v any) []byte {
	b, e := json.Marshal(v)
	if e != nil {
		panic(e)
	}
	return b
}
func mustURL(t *testing.T, value string) *url.URL {
	t.Helper()
	u, e := url.Parse(value)
	if e != nil {
		t.Fatal(e)
	}
	return u
}

func TestWireguardMigration(t *testing.T) {
	_, _, m := parseMigrated(t, `{"outbounds":[{"type":"wireguard","tag":"proxy","server":"127.0.0.1","server_port":51820,"local_address":["10.0.0.2/32"],"private_key":"AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=","peer_public_key":"AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=","reserved":"AQID","mtu":1408}],"route":{"final":"proxy"}}`)
	if len(array(m["outbounds"])) != 0 || len(array(m["endpoints"])) != 1 {
		t.Fatal("wireguard was not migrated to endpoint")
	}
	e := object(array(m["endpoints"])[0])
	if object(array(e["peers"])[0])["reserved"] != "AQID" {
		t.Fatal("lost reserved bytes")
	}
}

func TestMigratedCoreProxyTraffic(t *testing.T) {
	server := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) { _, _ = io.WriteString(w, "arcaenbox-core-traffic-ok") }))
	defer server.Close()
	listener, err := net.Listen("tcp", "127.0.0.1:0")
	if err != nil {
		t.Fatal(err)
	}
	port := listener.Addr().(*net.TCPAddr).Port
	listener.Close()
	var raw configObject
	_ = json.Unmarshal([]byte(oldConfig), &raw)
	// The application forces the remote DoH hostname through direct DNS. This
	// must coexist with FakeIP and its query_type rules in the modern DNS router.
	dnsOptions := object(raw["dns"])
	dnsOptions["rules"] = append([]any{configObject{"domain": []any{"dns.example"}, "server": "dns-direct"}}, array(dnsOptions["rules"])...)
	raw["inbounds"] = []any{configObject{"type": "mixed", "tag": "mixed-in", "listen": "127.0.0.1", "listen_port": port, "sniff": true}}
	ctx, options, _ := parseMigrated(t, string(mustJSON(raw)))
	b, err := box.New(box.Options{Context: ctx, Options: options})
	if err != nil {
		t.Fatal(err)
	}
	defer b.Close()
	if err = b.Start(); err != nil {
		t.Fatal(err)
	}
	stats := boxapi.NewSbV2rayServer(option.V2RayStatsServiceOptions{Enabled: true, Outbounds: []string{"proxy"}})
	b.Router().AppendTracker(stats.StatsService())
	// Exercise a real HTTP CONNECT/mixed inbound, routing and outbound path.
	proxyURL := "http://127.0.0.1:" + fmt.Sprint(port)
	transport := http.DefaultTransport.(*http.Transport).Clone()
	transport.Proxy = http.ProxyURL(mustURL(t, proxyURL))
	client := &http.Client{Transport: transport, Timeout: 5 * time.Second}
	defer transport.CloseIdleConnections()
	response, err := client.Get(server.URL)
	if err != nil {
		t.Fatal(err)
	}
	body, err := io.ReadAll(response.Body)
	response.Body.Close()
	if err != nil || string(body) != "arcaenbox-core-traffic-ok" {
		t.Fatalf("unexpected response %q %v", body, err)
	}
	time.Sleep(50 * time.Millisecond)
	if stats.QueryStats("outbound>>>proxy>>>traffic>>>downlink") <= 0 {
		t.Fatal("traffic stats were not recorded")
	}
}

func TestRejectInvalidLegacyDNS(t *testing.T) {
	for _, input := range []string{`null`, `{"dns":{"servers":[{"address":"unsupported://bad"}]}}`, `{"dns":{"rules":[{"outbound":["specific-proxy"],"server":"x"}]}}`} {
		if _, err := migrateConfig(input); err == nil {
			t.Fatal("invalid migration accepted", input)
		}
	}
}

func TestPreserveModernConfiguration(t *testing.T) {
	_, _, m := parseMigrated(t, `{"outbounds":[{"type":"direct","tag":"direct"}],"dns":{"servers":[{"type":"https","tag":"doh","server":"1.1.1.1"}]},"route":{"final":"direct"}}`)
	if strings.Contains(string(mustJSON(m)), "domain_resolver") {
		t.Fatal("modern resolver was changed")
	}
}

func TestLegacyIPv6DNSAndDirectDefault(t *testing.T) {
	_, _, m := parseMigrated(t, `{"outbounds":[{"type":"direct","tag":"proxy"}],"dns":{"servers":[{"address":"2606:4700:4700::1111","tag":"dns"}],"final":"dns"}}`)
	s := object(array(object(m["dns"])["servers"])[0])
	if s["server"] != "2606:4700:4700::1111" || s["server_port"] != nil {
		t.Fatal("IPv6 DNS address was split as a host and port")
	}
	if s["detour"] != nil {
		t.Fatal("empty direct outbound cannot be a DNS detour")
	}
}

func TestLegacyWireguardPeersAndBlockSelector(t *testing.T) {
	_, _, m := parseMigrated(t, `{"outbounds":[{"type":"selector","tag":"proxy","outbounds":["block","wg"]},{"type":"block","tag":"block"},{"type":"wireguard","tag":"wg","local_address":["10.0.0.2/32"],"private_key":"AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=","peers":[{"server":"vpn.example","server_port":51820,"public_key":"AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=","allowed_ips":["0.0.0.0/0"]}]}]}`)
	peer := object(array(object(array(m["endpoints"])[0])["peers"])[0])
	if peer["address"] != "vpn.example" || peer["port"] != float64(51820) || peer["server_port"] != nil {
		t.Fatalf("peer endpoint lost: %v", peer)
	}
	if len(array(m["outbounds"])) != 2 || object(array(m["outbounds"])[1])["type"] != "block" {
		t.Fatal("block selector target removed")
	}
}

func TestModernFakeDNSPreservesIPv4Only(t *testing.T) {
	var raw configObject
	_ = json.Unmarshal([]byte(oldConfig), &raw)
	delete(raw, "inbounds") // Exercise the real DNS router without requiring a host TUN device.
	dnsOptions := object(raw["dns"])
	dnsOptions["rules"] = append([]any{configObject{"domain": []any{"dns.example"}, "server": "dns-direct"}}, array(dnsOptions["rules"])...)
	ctx, options, _ := parseMigrated(t, string(mustJSON(raw)))
	b, err := box.New(box.Options{Context: ctx, Options: options})
	if err != nil {
		t.Fatal(err)
	}
	defer b.Close()
	if err = b.Start(); err != nil {
		t.Fatal(err)
	}
	router := service.FromContext[adapter.DNSRouter](ctx)
	for _, qtype := range []uint16{dns.TypeA, dns.TypeAAAA} {
		query := new(dns.Msg)
		query.SetQuestion("fake.example.", qtype)
		queryContext, cancel := context.WithTimeout(adapter.WithContext(ctx, &adapter.InboundContext{Inbound: "tun-in"}), time.Second)
		response, err := router.Exchange(queryContext, query, adapter.DNSQueryOptions{})
		cancel()
		if err != nil {
			t.Fatal(err)
		}
		if response.Rcode != dns.RcodeSuccess {
			t.Fatalf("unexpected DNS code: %v", response)
		}
		if qtype == dns.TypeAAAA && len(response.Answer) != 0 {
			t.Fatal("IPv4-only FakeIP returned IPv6")
		}
		if qtype == dns.TypeA && len(response.Answer) == 0 {
			t.Fatal("FakeIP stopped answering IPv4")
		}
	}
}

func TestWireguardPreservesModernEndpointAndDialerOptions(t *testing.T) {
	_, _, m := parseMigrated(t, `{"dns":{"servers":[{"type":"udp","tag":"dns-direct","server":"1.1.1.1"}],"final":"dns-direct"},"outbounds":[{"type":"wireguard","tag":"wg","server":"vpn.example","server_port":51820,"local_address":["10.0.0.2/32"],"private_key":"AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=","peer_public_key":"AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=","mtu":1408,"udp_timeout":"5m","udp_mapping":"endpoint_independent","udp_filtering":"address_and_port_dependent","udp_nat_max":1024,"on_demand":true,"domain_strategy":"prefer_ipv4"}],"route":{"final":"wg"}}`)
	e := object(array(m["endpoints"])[0])
	if e["udp_timeout"] != "5m" || e["udp_mapping"] != "endpoint_independent" || e["udp_filtering"] != "address_and_port_dependent" || e["udp_nat_max"] != float64(1024) || e["on_demand"] != true {
		t.Fatalf("lost modern wireguard endpoint options: %v", e)
	}
	dr := object(e["domain_resolver"])
	if dr["server"] != "dns-direct" || dr["strategy"] != "prefer_ipv4" {
		t.Fatalf("lost wireguard domain_strategy migration: %v", e["domain_resolver"])
	}
}

func TestDomainStrategyMergesWithExistingDomainResolverAndStripsVLESSEncryption(t *testing.T) {
	_, _, m := parseMigrated(t, `{"dns":{"servers":[{"type":"udp","tag":"dns-group-1","server":"1.1.1.1"}],"final":"dns-group-1"},"outbounds":[{"type":"vless","tag":"v","server":"example.com","server_port":443,"uuid":"bf000d23-0752-40b4-affe-68f7707a9661","encryption":"none","domain_resolver":"dns-group-1","domain_strategy":"prefer_ipv6"}],"route":{"final":"v"}}`)
	out := object(array(m["outbounds"])[0])
	if out["encryption"] != nil {
		t.Fatalf("unsupported vless encryption field was not stripped: %v", out)
	}
	dr := object(out["domain_resolver"])
	if dr["server"] != "dns-group-1" || dr["strategy"] != "prefer_ipv6" {
		t.Fatalf("domain_strategy was not merged into existing domain_resolver: %v", out["domain_resolver"])
	}
}

func TestRejectUnsupportedVLESSEncryption(t *testing.T) {
	_, err := migrateConfig(`{"outbounds":[{"type":"vless","tag":"v","server":"example.com","server_port":443,"uuid":"bf000d23-0752-40b4-affe-68f7707a9661","encryption":"mlkem768x25519plus.native.0rtt.example"}]}`)
	if err == nil || !strings.Contains(err.Error(), "encryption") {
		t.Fatalf("expected unsupported VLESS encryption error, got %v", err)
	}
}

func TestMigrateConfigExport(t *testing.T) {
	out, err := MigrateConfig(oldConfig)
	if err != nil {
		t.Fatal(err)
	}
	var m configObject
	if err = json.Unmarshal([]byte(out), &m); err != nil {
		t.Fatalf("exported config is not valid JSON: %v", err)
	}
	if object(m["dns"])["fakeip"] != nil {
		t.Fatal("legacy dns.fakeip must not be present in exported config")
	}
	if !strings.Contains(out, "\n    ") {
		t.Fatal("exported config should be indented")
	}
}

func TestMigrateLegacyECHDirectOverrideFallbackDelayAndRuleSetDetour(t *testing.T) {
	_, _, m := parseMigrated(t, `{
		"dns": {
			"servers": [
				{"type": "udp", "tag": "dns-direct", "server": "1.1.1.1"},
				{"type": "udp", "tag": "dns-remote", "server": "8.8.8.8"}
			],
			"rules": [
				{"ip_cidr": ["10.0.0.0/8"], "rule_set_ip_cidr_accept_empty": true, "action": "route", "server": "dns-direct"}
			],
			"final": "dns-remote"
		},
		"outbounds": [
			{"type": "direct", "tag": "direct-ov", "override_address": "1.1.1.1", "override_port": 443},
			{"type": "vless", "tag": "proxy", "server": "example.com", "server_port": 443, "uuid": "bf000d23-0752-40b4-affe-68f7707a9661", "tls": {"enabled": true, "ech": {"enabled": true, "pq_signature_schemes_enabled": true, "dynamic_record_sizing_disabled": true}}}
		],
		"route": {
			"rule_set": [
				{"type": "remote", "tag": "ads", "format": "binary", "url": "https://example.com/ads.srs", "download_detour": "proxy"}
			],
			"rules": [
				{"domain": ["override.example"], "outbound": "direct-ov"},
				{"domain": ["fallback.example"], "action": "route-options", "fallback_delay": 300000000}
			],
			"final": "proxy"
		}
	}`)

	// Legacy ECH fields stripped
	proxyOut := object(array(m["outbounds"])[1])
	ech := object(object(proxyOut["tls"])["ech"])
	if ech["pq_signature_schemes_enabled"] != nil || ech["dynamic_record_sizing_disabled"] != nil {
		t.Fatalf("legacy ECH fields were not stripped: %v", ech)
	}

	// Direct outbound override moved to route rule
	directOut := object(array(m["outbounds"])[0])
	if directOut["override_address"] != nil || directOut["override_port"] != nil {
		t.Fatalf("direct outbound override fields were not stripped: %v", directOut)
	}
	routeRules := array(object(m["route"])["rules"])
	ovRule := object(routeRules[0])
	if ovRule["override_address"] != "1.1.1.1" || ovRule["override_port"] != float64(443) {
		t.Fatalf("direct outbound override was not copied to route rule: %v", ovRule)
	}

	// Numeric fallback_delay converted to duration string
	fbRule := object(routeRules[1])
	if fbRule["fallback_delay"] != "300ms" {
		t.Fatalf("numeric fallback_delay was not converted to duration string: %v", fbRule["fallback_delay"])
	}

	// Remote rule_set download_detour migrated to http_clients + http_client
	rs := object(array(object(m["route"])["rule_set"])[0])
	if rs["download_detour"] != nil || rs["http_client"] != "meowbox-http-proxy" {
		t.Fatalf("rule_set download_detour was not migrated: %v", rs)
	}
	clients := array(m["http_clients"])
	if len(clients) != 1 || object(clients[0])["detour"] != "proxy" {
		t.Fatalf("expected generated http_client for download_detour: %v", clients)
	}

	// Legacy DNS address filter migrated to evaluate + match_response
	dnsRules := array(object(m["dns"])["rules"])
	if len(dnsRules) < 2 || object(dnsRules[0])["action"] != "evaluate" || object(dnsRules[0])["server"] != "dns-remote" {
		t.Fatalf("expected preceding evaluate DNS rule: %v", dnsRules)
	}
	addrRule := object(dnsRules[1])
	if addrRule["match_response"] != true || addrRule["rule_set_ip_cidr_accept_empty"] != nil {
		t.Fatalf("legacy DNS address filter rule was not migrated: %v", addrRule)
	}
}
