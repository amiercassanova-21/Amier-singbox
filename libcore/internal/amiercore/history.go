// Package amiercore is the server picker of Amier VPN (repo amier-vpnx, folder
// LoadBalance-bestping-pingstabil): ping history, Ping Stabil score, switch decisions and Load
// Balance weights. It has no Android or sing-box dependency; plugin/autopick connects it.
package amiercore

import (
	"strconv"
	"strings"
	"sync"
)

// HistorySize is how many recent ping results are kept per server.
const HistorySize = 30

var (
	mu      sync.Mutex
	samples = map[string][]int64{}
)

// Record adds one ping result for a server. delayMs < 0 means the ping failed.
func Record(guid string, delayMs int64) {
	if guid == "" {
		return
	}
	if delayMs < 0 {
		delayMs = -1
	}
	mu.Lock()
	defer mu.Unlock()
	h := append(samples[guid], delayMs)
	if len(h) > HistorySize {
		h = h[len(h)-HistorySize:]
	}
	samples[guid] = h
}

// History returns a server's results, oldest first, as comma-separated milliseconds
// (-1 = failed). Kotlin stores this string so the history survives an app restart.
func History(guid string) string {
	mu.Lock()
	defer mu.Unlock()
	return encode(samples[guid])
}

// Restore replaces a server's history with a string produced by History. Invalid entries are
// skipped; only the newest HistorySize entries are kept.
func Restore(guid string, data string) {
	if guid == "" {
		return
	}
	h := decode(data)
	mu.Lock()
	defer mu.Unlock()
	if len(h) == 0 {
		delete(samples, guid)
		return
	}
	samples[guid] = h
}

// Forget drops the history of one server (e.g. when it is deleted).
func Forget(guid string) {
	mu.Lock()
	defer mu.Unlock()
	delete(samples, guid)
}

// Reset drops every history.
func Reset() {
	mu.Lock()
	defer mu.Unlock()
	samples = map[string][]int64{}
}

func snapshot(guid string) []int64 {
	mu.Lock()
	defer mu.Unlock()
	return append([]int64(nil), samples[guid]...)
}

func encode(h []int64) string {
	parts := make([]string, len(h))
	for i, v := range h {
		parts[i] = strconv.FormatInt(v, 10)
	}
	return strings.Join(parts, ",")
}

func decode(data string) []int64 {
	var h []int64
	for _, p := range strings.Split(data, ",") {
		v, err := strconv.ParseInt(strings.TrimSpace(p), 10, 64)
		if err != nil {
			continue
		}
		if v < 0 {
			v = -1
		}
		h = append(h, v)
	}
	if len(h) > HistorySize {
		h = h[len(h)-HistorySize:]
	}
	return h
}
