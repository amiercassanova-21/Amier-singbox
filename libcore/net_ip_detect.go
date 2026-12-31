package libcore

import (
	"context"
	"encoding/json"
	"fmt"
	"io"
	"net/http"
	"strings"
	"time"

	"libcore/internal/device"

	box "github.com/sagernet/sing-box"
	"github.com/sagernet/sing-box/adapter"
	"github.com/sagernet/sing-box/boxapi"
)

var defaultIPDetectEndpoints = []string{
	"https://api.ip.sb/geoip",
	"https://ipwho.is/",
	"https://ipinfo.io/json",
	"https://api.ipify.org",
}

// DetectIP asks the endpoints in turn which address the internet sees. The result has one field per
// line, empty when unknown: country code, IP, city, region, ISP, ASN, time zone.
func DetectIP(i *BoxInstance, rawEndpoints string, timeout int32) (result string, err error) {
	defer device.DeferPanicToError("box.DetectIP", func(err_ error) { err = err_ })
	var connectionTracker adapter.ConnectionTracker
	var inst *box.Box
	if i != nil {
		if v2api := i.v2api.Load(); v2api != nil {
			connectionTracker = v2api.StatsService()
		}
		inst = i.instance
	} else if cur := getMainInstance(); cur != nil {
		if v2api := cur.v2api.Load(); v2api != nil {
			connectionTracker = v2api.StatsService()
		}
		inst = cur.instance
	}
	if inst == nil {
		return "", nil
	}

	var endpoints []string
	for _, line := range strings.Split(rawEndpoints, "\n") {
		u := strings.TrimSpace(line)
		if u == "" || strings.HasPrefix(u, "#") {
			continue
		}
		if strings.HasPrefix(u, "http://") || strings.HasPrefix(u, "https://") {
			endpoints = append(endpoints, u)
		}
	}
	if len(endpoints) == 0 {
		endpoints = defaultIPDetectEndpoints
	}

	if timeout < 1500 {
		timeout = 5000
	}
	client := boxapi.CreateProxyHttpClient(inst, connectionTracker)
	defer client.CloseIdleConnections()

	for _, endpoint := range endpoints {
		ctx, cancel := context.WithTimeout(context.Background(), time.Duration(timeout)*time.Millisecond)
		req, reqErr := http.NewRequestWithContext(ctx, http.MethodGet, endpoint, nil)
		if reqErr != nil {
			cancel()
			continue
		}
		req.Header.Set("User-Agent", "curl/8.0")
		req.Header.Set("Accept", "application/json, text/plain")
		resp, doErr := client.Do(req)
		if doErr != nil {
			cancel()
			continue
		}
		bodyBytes, readErr := io.ReadAll(io.LimitReader(resp.Body, 16*1024))
		resp.Body.Close()
		cancel()
		if readErr != nil || resp.StatusCode < 200 || resp.StatusCode >= 300 {
			continue
		}
		if info := parseIPInfo(string(bodyBytes)); info != "" {
			return info, nil
		}
	}
	return "", nil
}

func parseIPInfo(body string) string {
	body = strings.TrimSpace(body)
	var ip, country, city, region, isp, asn, zone string
	if strings.HasPrefix(body, "{") {
		var payload map[string]any
		if json.Unmarshal([]byte(body), &payload) != nil {
			return ""
		}
		ip = firstStringField(payload, "ip", "query")
		if country = strings.ToUpper(firstStringField(payload, "country_code", "countryCode", "country")); len(country) != 2 {
			country = ""
		}
		city = firstStringField(payload, "city")
		region = firstStringField(payload, "region", "regionName")
		zone = firstStringField(payload, "timezone")
		if nested, ok := payload["timezone"].(map[string]any); ok { // ipwho.is
			zone = firstStringField(nested, "id")
		}
		network := payload
		if nested, ok := payload["connection"].(map[string]any); ok { // ipwho.is
			network = nested
		}
		isp = firstStringField(network, "isp", "org", "asn_organization")
		if number, ok := network["asn"].(float64); ok {
			asn = fmt.Sprintf("AS%.0f", number)
		} else if name, rest, ok := strings.Cut(firstStringField(network, "org", "as"), " "); ok && strings.HasPrefix(name, "AS") { // ipinfo.io
			asn = name
			if firstStringField(network, "isp") == "" {
				isp = rest
			}
		}
	} else if line, _, _ := strings.Cut(body, "\n"); !strings.Contains(line, "<") {
		ip = strings.TrimSpace(line)
	}
	if len(ip) < 7 || len(ip) > 45 {
		return ""
	}
	fields := []string{country, ip, city, region, isp, asn, zone}
	for i, field := range fields {
		fields[i] = strings.Join(strings.Fields(field), " ")
	}
	return strings.Join(fields, "\n")
}

func firstStringField(m map[string]any, keys ...string) string {
	for _, k := range keys {
		if v, ok := m[k].(string); ok {
			v = strings.TrimSpace(v)
			if v != "" {
				return v
			}
		}
	}
	return ""
}
