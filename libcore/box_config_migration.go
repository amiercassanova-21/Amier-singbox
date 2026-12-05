package libcore

import (
	"bytes"
	"encoding/json"
	"fmt"
	"net"
	"net/url"
	"strconv"
	"strings"
	"time"
)

type configObject = map[string]any

func object(v any) configObject { m, _ := v.(map[string]any); return m }
func array(v any) []any {
	if v == nil {
		return nil
	}
	if a, ok := v.([]any); ok {
		return a
	}
	return []any{v}
}
func str(v any) string                    { s, _ := v.(string); return s }
func take(m configObject, key string) any { v := m[key]; delete(m, key); return v }

// Translate legacy ArcaenBox profiles in memory. Stored user profiles are never rewritten.
// The same normalization is used by connection tests, VPN startup and custom JSON profiles.
func migrateConfig(input string) ([]byte, error) {
	var root configObject
	if err := json.Unmarshal([]byte(input), &root); err != nil {
		return nil, err
	}
	if root == nil {
		return nil, fmt.Errorf("configuration must be an object")
	}
	route := object(root["route"])
	if route == nil {
		route = configObject{}
		root["route"] = route
	}
	dns := object(root["dns"])
	dnsStrategies := map[string]string{}
	rcodeServers := map[string]string{}
	var fakeTags []string
	if dns != nil {
		fake := object(take(dns, "fakeip"))
		delete(dns, "independent_cache") // Always independent in 1.14.
		var servers []any
		for _, raw := range array(dns["servers"]) {
			s := object(raw)
			if s == nil {
				return nil, fmt.Errorf("invalid DNS server")
			}
			if str(s["type"]) != "" && s["type"] != "legacy" {
				servers = append(servers, s)
				continue
			}
			address := str(take(s, "address"))
			tag := str(s["tag"])
			if address == "" {
				return nil, fmt.Errorf("DNS server %q has no address", tag)
			}
			dnsStrategies[tag] = str(take(s, "strategy"))
			resolver := str(take(s, "address_resolver"))
			strategy := take(s, "address_strategy")
			fallback := take(s, "address_fallback_delay")
			if resolver != "" {
				s["domain_resolver"] = configObject{"server": resolver}
				if str(strategy) != "" {
					object(s["domain_resolver"])["strategy"] = strategy
				}
			}
			if fallback != nil {
				s["fallback_delay"] = fallback
			}
			switch {
			case strings.HasPrefix(address, "rcode://"):
				code := strings.ToUpper(strings.TrimPrefix(address, "rcode://"))
				if code == "SUCCESS" {
					code = "NOERROR"
				}
				if code == "NAME_ERROR" {
					code = "NXDOMAIN"
				}
				rcodeServers[tag] = code
				continue
			case address == "local":
				s["type"] = "local"
				delete(s, "detour")
			case address == "fakeip":
				s = configObject{"tag": tag, "type": "fakeip"}
				for _, key := range []string{"inet4_range", "inet6_range"} {
					if fake[key] != nil {
						s[key] = fake[key]
					}
				}
				fakeTags = append(fakeTags, tag)
			default:
				a := address
				if !strings.Contains(a, "://") {
					if net.ParseIP(a) != nil && strings.Contains(a, ":") {
						a = "[" + a + "]"
					}
					a = "udp://" + a
				}
				u, err := url.Parse(a)
				if err != nil {
					return nil, fmt.Errorf("invalid DNS server %q", tag)
				}
				typ := u.Scheme
				if typ == "h3" {
					typ = "http3"
				}
				switch typ {
				case "udp", "tcp", "tls", "https", "quic", "http3":
				default:
					return nil, fmt.Errorf("unsupported legacy DNS protocol %q", typ)
				}
				s["type"] = typ
				host := u.Hostname()
				if host == "" {
					return nil, fmt.Errorf("empty DNS host")
				}
				s["server"] = host
				if p := u.Port(); p != "" {
					port, e := strconv.Atoi(p)
					if e != nil || port < 1 || port > 65535 {
						return nil, fmt.Errorf("invalid DNS port")
					}
					s["server_port"] = port
				}
				if typ == "https" || typ == "http3" {
					if u.Path != "" {
						s["path"] = u.EscapedPath()
						if u.RawQuery != "" {
							s["path"] = str(s["path"]) + "?" + u.RawQuery
						}
					}
				}
				if typ == "tls" || typ == "https" || typ == "quic" || typ == "http3" {
					s["tls"] = configObject{"enabled": true}
				}
				// Legacy remote DNS uses the default outbound; modern DNS defaults to direct.
				if str(s["detour"]) == "" {
					if final := str(route["final"]); final != "" {
						s["detour"] = final
					} else if len(array(root["outbounds"])) > 0 {
						s["detour"] = object(array(root["outbounds"])[0])["tag"]
					}
				}
				for _, rawOutbound := range array(root["outbounds"]) {
					out := object(rawOutbound)
					if out["tag"] == s["detour"] && out["type"] == "direct" && len(out) == 2 {
						delete(s, "detour")
						break
					}
				}
			}
			stripLegacyTLSFields(s)
			servers = append(servers, s)
		}
		dns["servers"] = servers
		var rules []any
		hasUntaggedEvaluate := false
		evalServer := str(dns["final"])
		if evalServer == "" {
			for _, rawServer := range servers {
				s := object(rawServer)
				if s != nil && str(s["type"]) != "fakeip" && str(s["tag"]) != "" {
					evalServer = str(s["tag"])
					break
				}
			}
		}
		for _, raw := range array(dns["rules"]) {
			rule := object(raw)
			if rule == nil {
				return nil, fmt.Errorf("invalid DNS rule")
			}
			if rule["outbound"] != nil {
				matches := array(take(rule, "outbound"))
				if len(matches) == 1 && matches[0] == "any" && len(rule) <= 2 {
					if route["default_domain_resolver"] == nil {
						route["default_domain_resolver"] = dnsResolver(str(rule["server"]), dnsStrategies)
					}
					continue
				}
				return nil, fmt.Errorf("legacy outbound DNS rule requires a domain_resolver on the outbound")
			}
			migrateDNSRule(rule, dnsStrategies, rcodeServers, fakeTags)
			if str(rule["action"]) == "evaluate" && str(rule["tag"]) == "" {
				hasUntaggedEvaluate = true
			}
			if needsDNSResponseEvaluate(rule) && !hasUntaggedEvaluate {
				targetServer := evalServer
				if targetServer == "" {
					targetServer = str(rule["server"])
				}
				if targetServer != "" {
					rules = append(rules, configObject{"action": "evaluate", "server": targetServer})
					hasUntaggedEvaluate = true
				}
			}
			if blocked := dnsStrategyRule(rule); blocked != nil {
				rules = append(rules, blocked)
			}
			rules = append(rules, rule)
		}
		final := str(dns["final"])
		if code, ok := rcodeServers[final]; ok {
			rules = append(rules, configObject{"action": "predefined", "rcode": code})
			delete(dns, "final")
		}
		if strategy := dnsStrategies[final]; strategy != "" {
			dns["strategy"] = strategy
			if blocked := dnsStrategyRule(configObject{"strategy": strategy}); blocked != nil {
				rules = append(rules, blocked)
			}
		}
		if len(rules) > 0 {
			dns["rules"] = rules
		} else {
			delete(dns, "rules")
		}
	}
	if route["default_domain_resolver"] == nil && dns != nil {
		for _, s := range array(dns["servers"]) {
			if object(s)["tag"] == "dns-direct" {
				route["default_domain_resolver"] = dnsResolver("dns-direct", dnsStrategies)
				break
			}
		}
	}
	var before []any
	for index, raw := range array(root["inbounds"]) {
		in := object(raw)
		if in == nil {
			return nil, fmt.Errorf("invalid inbound")
		}
		tag := str(in["tag"])
		if tag == "" {
			tag = fmt.Sprintf("arcaenbox-inbound-%d", index)
			in["tag"] = tag
		}
		sniff := take(in, "sniff")
		take(in, "sniff_override_destination")
		timeout := take(in, "sniff_timeout")
		if sniff == true {
			rule := configObject{"inbound": []any{tag}, "action": "sniff"}
			if timeout != nil {
				rule["timeout"] = timeout
			}
			before = append(before, rule)
		}
		strategy := str(take(in, "domain_strategy"))
		if strategy != "" && strategy != "as_is" {
			before = append(before, configObject{"inbound": []any{tag}, "action": "resolve", "strategy": strategy})
		}
		delete(in, "udp_disable_domain_unmapping")
		if in["type"] == "tun" {
			for _, part := range []string{"address", "route_address", "route_exclude_address"} {
				a4, a6 := take(in, "inet4_"+part), take(in, "inet6_"+part)
				if a4 != nil || a6 != nil {
					in[part] = append(append(array(in[part]), array(a4)...), array(a6)...)
				}
			}
			delete(in, "endpoint_independent_nat")
			delete(in, "gso")
		}
		stripLegacyTLSFields(in)
	}
	special := map[string]string{}
	directOverrides := map[string]configObject{}
	var outbounds []any
	for _, raw := range array(root["outbounds"]) {
		out := object(raw)
		if out == nil {
			return nil, fmt.Errorf("invalid outbound")
		}
		if out["type"] == "dns" || out["type"] == "block" {
			action := "reject"
			if out["type"] == "dns" {
				action = "hijack-dns"
			}
			special[str(out["tag"])] = action
			if out["type"] == "block" {
				outbounds = append(outbounds, out)
			} // Still supported as a selector target.
			continue
		}
		if out["type"] == "direct" {
			addr := take(out, "override_address")
			port := take(out, "override_port")
			if addr != nil || port != nil {
				ov := configObject{}
				if addr != nil {
					ov["override_address"] = addr
				}
				if port != nil {
					ov["override_port"] = port
				}
				directOverrides[str(out["tag"])] = ov
			}
		}
		if out["type"] == "wireguard" {
			endpoint := migrateWireguard(out)
			root["endpoints"] = append(array(root["endpoints"]), endpoint)
			continue
		}
		if out["type"] == "vless" {
			// sing-box 1.15 VLESSOutboundOptions has no encryption field. "none" is a no-op and
			// safe to drop; anything else (e.g. ML-KEM) would silently produce an unencrypted,
			// non-working profile, so fail loudly instead.
			if enc := str(take(out, "encryption")); enc != "" && enc != "none" {
				return nil, fmt.Errorf("VLESS outbound %q uses encryption %q, which sing-box 1.15 does not support", str(out["tag"]), enc)
			}
		}
		stripLegacyTLSFields(out)
		applyLegacyDomainStrategy(out, route, dns)
		outbounds = append(outbounds, out)
	}
	if root["outbounds"] != nil {
		root["outbounds"] = outbounds
	}
	for _, raw := range array(root["endpoints"]) {
		ep := object(raw)
		if ep == nil {
			continue
		}
		stripLegacyTLSFields(ep)
		applyLegacyDomainStrategy(ep, route, dns)
	}
	for _, raw := range array(root["http_clients"]) {
		stripLegacyTLSFields(object(raw))
	}
	migrateRuleSetDownloadDetour(root, route)
	rules := array(route["rules"])
	for _, r := range rules {
		migrateRouteRule(object(r), special, directOverrides)
	}
	if action := special[str(route["final"])]; action != "" {
		rules = append(rules, configObject{"action": action})
		delete(route, "final")
	} else if ov := directOverrides[str(route["final"])]; len(ov) > 0 {
		finalRule := configObject{"action": "route", "outbound": str(route["final"])}
		for k, v := range ov {
			finalRule[k] = v
		}
		rules = append(rules, finalRule)
		delete(route, "final")
	}
	if len(before) > 0 || len(rules) > 0 {
		route["rules"] = append(before, rules...)
	}
	if exp := object(root["experimental"]); exp != nil {
		if cf := object(exp["cache_file"]); cf != nil {
			if take(cf, "store_rdrc") == true && cf["store_dns"] == nil {
				cf["store_dns"] = true
			}
			delete(cf, "rdrc_timeout")
		}
	}
	return json.Marshal(root)
}

// MigrateConfig converts a legacy configuration, as produced by the Kotlin ConfigBuilder, into
// the format accepted by sing-box 1.15 and returns it indented. It lets the app export a config
// that matches what the core actually runs. The result may still reference Android-only paths
// (local rule-sets, cache file, clash UI) and needs adjusting before use on another device.
func MigrateConfig(config string) (string, error) {
	content, err := migrateConfig(config)
	if err != nil {
		return "", err
	}
	var out bytes.Buffer
	if err = json.Indent(&out, content, "", "    "); err != nil {
		return "", err
	}
	return out.String(), nil
}

func migrateDNSRule(rule configObject, strategies map[string]string, rcodes map[string]string, fakeTags []string) {
	if rule == nil {
		return
	}
	delete(rule, "rule_set_ip_cidr_accept_empty")
	for _, child := range array(rule["rules"]) {
		migrateDNSRule(object(child), strategies, rcodes, fakeTags)
	}
	if (rule["ip_cidr"] != nil || rule["ip_is_private"] == true || rule["ip_accept_any"] == true) &&
		rule["match_response"] == nil && str(rule["action"]) != "evaluate" {
		rule["match_response"] = true
	}
	server := str(rule["server"])
	if code, ok := rcodes[server]; ok {
		delete(rule, "server")
		delete(rule, "disable_cache")
		rule["action"] = "predefined"
		rule["rcode"] = code
		return
	}
	if strategy := strategies[server]; strategy != "" && rule["strategy"] == nil {
		rule["strategy"] = strategy
	}
	for _, tag := range fakeTags {
		if server == tag && rule["query_type"] == nil {
			rule["query_type"] = []any{"A", "AAAA"}
		}
	}
}

func needsDNSResponseEvaluate(rule configObject) bool {
	if rule == nil {
		return false
	}
	if rule["match_response"] == true {
		return true
	}
	for _, child := range array(rule["rules"]) {
		if needsDNSResponseEvaluate(object(child)) {
			return true
		}
	}
	return false
}

func dnsResolver(server string, strategies map[string]string) any {
	if strategy := strategies[server]; strategy != "" && strategy != "as_is" {
		return configObject{"server": server, "strategy": strategy}
	}
	return server
}

// Modern DNS rules evaluate individual A/AAAA requests. Keep lookup preference
// in dns.strategy/domain_resolver, and express family exclusions as empty replies.
// A legacy rule-action strategy cannot coexist with FakeIP query_type rules.
func dnsStrategyRule(rule configObject) configObject {
	strategy := str(take(rule, "strategy"))
	var excluded string
	switch strategy {
	case "ipv4_only":
		excluded = "AAAA"
	case "ipv6_only":
		excluded = "A"
	default:
		return nil
	}
	match := configObject{}
	for key, value := range rule {
		switch key {
		case "action", "server", "disable_cache", "disable_optimistic_cache", "rewrite_ttl", "timeout", "client_subnet", "remove_client_subnet", "speculative":
		default:
			match[key] = value
		}
	}
	blocked := configObject{"query_type": []any{excluded}, "action": "predefined", "rcode": "NOERROR"}
	if len(match) == 0 {
		return blocked
	}
	return configObject{"type": "logical", "mode": "and", "rules": []any{match, configObject{"query_type": []any{excluded}}}, "action": "predefined", "rcode": "NOERROR"}
}

func migrateRouteRule(rule configObject, special map[string]string, directOverrides map[string]configObject) {
	if rule == nil {
		return
	}
	for _, child := range array(rule["rules"]) {
		migrateRouteRule(object(child), special, directOverrides)
	}
	if delay, ok := rule["fallback_delay"].(float64); ok && delay >= 0 {
		rule["fallback_delay"] = time.Duration(int64(delay)).String()
	}
	if ov := directOverrides[str(rule["outbound"])]; len(ov) > 0 {
		for k, v := range ov {
			if rule[k] == nil {
				rule[k] = v
			}
		}
	}
	if action := special[str(rule["outbound"])]; action != "" {
		delete(rule, "outbound")
		rule["action"] = action
	}
}

func stripLegacyTLSFields(target configObject) {
	if target == nil {
		return
	}
	tls := object(target["tls"])
	if tls == nil {
		return
	}
	if ech := object(tls["ech"]); ech != nil {
		delete(ech, "pq_signature_schemes_enabled")
		delete(ech, "dynamic_record_sizing_disabled")
	}
}

func migrateRuleSetDownloadDetour(root configObject, route configObject) {
	clients := array(root["http_clients"])
	clientTags := map[string]bool{}
	for _, raw := range clients {
		if c := object(raw); c != nil && str(c["tag"]) != "" {
			clientTags[str(c["tag"])] = true
		}
	}
	detourClient := map[string]string{}
	added := false
	for _, raw := range array(route["rule_set"]) {
		rs := object(raw)
		if rs == nil {
			continue
		}
		detour := str(take(rs, "download_detour"))
		if detour == "" || rs["http_client"] != nil {
			continue
		}
		tag, ok := detourClient[detour]
		if !ok {
			tag = "meowbox-http-" + detour
			for idx := 1; clientTags[tag]; idx++ {
				tag = fmt.Sprintf("meowbox-http-%s-%d", detour, idx)
			}
			clientTags[tag] = true
			detourClient[detour] = tag
			clients = append(clients, configObject{"tag": tag, "detour": detour})
			added = true
		}
		rs["http_client"] = tag
	}
	if added {
		root["http_clients"] = clients
	}
}
func migrateWireguard(out configObject) configObject {
	e := configObject{"type": "wireguard", "tag": out["tag"], "address": out["local_address"], "private_key": out["private_key"]}
	for _, k := range []string{
		"system", "name", "mtu", "workers", "listen_port",
		"udp_timeout", "udp_mapping", "udp_filtering", "udp_nat_max", "on_demand",
		"detour", "domain_resolver", "domain_strategy",
		"bind_interface", "inet4_bind_address", "inet6_bind_address", "bind_address_no_port",
		"routing_mark", "reuse_addr", "connect_timeout",
		"tcp_fast_open", "tcp_multi_path", "disable_tcp_keep_alive", "tcp_keep_alive", "tcp_keep_alive_interval",
		"udp_fragment", "network_strategy", "network_type", "fallback_network_type", "fallback_delay",
	} {
		if out[k] != nil {
			e[k] = out[k]
		}
	}
	peer := configObject{"address": out["server"], "port": out["server_port"], "public_key": out["peer_public_key"], "allowed_ips": []any{"0.0.0.0/0", "::/0"}}
	for _, k := range []string{"pre_shared_key", "reserved", "persistent_keepalive_interval"} {
		if out[k] != nil {
			peer[k] = out[k]
		}
	}
	e["peers"] = []any{peer}
	if peers := array(out["peers"]); len(peers) > 0 {
		e["peers"] = peers
		for _, p := range peers {
			m := object(p)
			if endpoint := str(take(m, "server")); endpoint != "" {
				m["address"] = endpoint
				host, port, err := net.SplitHostPort(endpoint)
				if err == nil {
					m["address"] = host
					m["port"], _ = strconv.Atoi(port)
				}
			}
			if port := take(m, "server_port"); port != nil {
				m["port"] = port
			}
			if m["allowed_ips"] == nil {
				m["allowed_ips"] = []any{"0.0.0.0/0", "::/0"}
			}
		}
	}
	return e
}

func applyLegacyDomainStrategy(target configObject, route configObject, dns configObject) {
	strategy := str(take(target, "domain_strategy"))
	if strategy == "" || strategy == "as_is" {
		return
	}
	if existing := target["domain_resolver"]; existing != nil {
		if s := str(existing); s != "" {
			target["domain_resolver"] = configObject{"server": s, "strategy": strategy}
		} else if obj := object(existing); obj != nil && str(obj["strategy"]) == "" {
			obj["strategy"] = strategy
		}
		return
	}
	resolver := str(route["default_domain_resolver"])
	if resolver == "" {
		resolver = str(object(route["default_domain_resolver"])["server"])
	}
	if resolver == "" && dns != nil {
		resolver = str(dns["final"])
	}
	if resolver != "" {
		target["domain_resolver"] = configObject{"server": resolver, "strategy": strategy}
	}
}
