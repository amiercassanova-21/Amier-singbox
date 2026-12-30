package libcore

import (
	"context"
	"encoding/json"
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
		body := strings.TrimSpace(string(bodyBytes))
		if body == "" {
			continue
		}
		if strings.HasPrefix(body, "{") {
			var payload map[string]any
			if json.Unmarshal(bodyBytes, &payload) == nil {
				ip := firstStringField(payload, "ip", "query")
				if ip != "" {
					cc := strings.ToUpper(firstStringField(payload, "country_code", "countryCode", "country"))
					if len(cc) != 2 {
						cc = ""
					}
					return cc + "|" + ip, nil
				}
			}
			continue
		}
		firstLine := strings.TrimSpace(strings.SplitN(body, "\n", 2)[0])
		if len(firstLine) >= 7 && len(firstLine) <= 45 && !strings.Contains(firstLine, "<") {
			return "|" + firstLine, nil
		}
	}
	return "", nil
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
