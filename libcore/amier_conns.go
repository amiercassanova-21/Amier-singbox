package libcore

import (
	"encoding/json"
	"net"
	"sort"
	"strconv"
	"strings"
	"time"

	"github.com/sagernet/sing-box/common/trafficcontrol"
	"github.com/sagernet/sing/service"
)

// Binder carries at most 1 MB per call, so long lists are cut.
const (
	maxOpenConnections   = 800
	maxClosedConnections = 200
)

type connectionInfo struct {
	ID       string   `json:"id"`
	Package  string   `json:"package,omitempty"`
	UID      int32    `json:"uid,omitempty"`
	Host     string   `json:"host"`
	Address  string   `json:"address"`
	Network  string   `json:"network"`
	Protocol string   `json:"protocol,omitempty"`
	Outbound string   `json:"outbound"`
	Kind     string   `json:"kind"`
	Chain    []string `json:"chain,omitempty"`
	Rule     string   `json:"rule,omitempty"`
	Up       int64    `json:"up"`
	Down     int64    `json:"down"`
	Seconds  int64    `json:"seconds"`
}

type connectionList struct {
	Total       int              `json:"total"`
	Connections []connectionInfo `json:"connections"`
}

func (b *BoxInstance) trafficManager() *trafficcontrol.Manager {
	return service.PtrFromContext[trafficcontrol.Manager](b.ctx)
}

// ConnectionCount is the number of open connections.
func (b *BoxInstance) ConnectionCount() int32 {
	if manager := b.trafficManager(); manager != nil {
		return int32(manager.ConnectionsLen())
	}
	return 0
}

// Connections returns the open, or the recently closed, connections as JSON, newest first.
func (b *BoxInstance) Connections(closed bool) string {
	list := connectionList{Connections: []connectionInfo{}}
	if manager := b.trafficManager(); manager != nil {
		var items []*trafficcontrol.TrackerMetadata
		limit := maxOpenConnections
		if closed {
			items = manager.ClosedConnections()
			limit = maxClosedConnections
			sort.SliceStable(items, func(i, j int) bool { return items[i].ClosedAt.After(items[j].ClosedAt) })
		} else {
			items = manager.Connections()
			sort.SliceStable(items, func(i, j int) bool { return items[i].CreatedAt.After(items[j].CreatedAt) })
		}
		list.Total = len(items)
		for _, item := range items[:min(len(items), limit)] {
			list.Connections = append(list.Connections, newConnectionInfo(item, closed))
		}
	}
	data, _ := json.Marshal(list)
	return string(data)
}

func newConnectionInfo(item *trafficcontrol.TrackerMetadata, closed bool) connectionInfo {
	metadata := item.Metadata
	end := time.Now()
	if closed {
		end = item.ClosedAt
	}
	info := connectionInfo{
		ID:       item.ID.String(),
		Host:     metadata.Domain,
		Address:  net.JoinHostPort(metadata.Destination.AddrString(), strconv.Itoa(int(metadata.Destination.Port))),
		Network:  metadata.Network,
		Protocol: metadata.Protocol,
		Outbound: item.Outbound,
		Kind:     item.OutboundType,
		Chain:    item.Chain,
		Up:       item.Upload.Load(),
		Down:     item.Download.Load(),
		Seconds:  int64(end.Sub(item.CreatedAt).Seconds()),
	}
	if info.Host == "" {
		info.Host = metadata.Destination.AddrString()
	}
	if process := metadata.ProcessInfo; process != nil {
		info.UID = process.UserId
		if len(process.PackageNames) > 0 {
			info.Package = process.PackageNames[0]
		}
	}
	if item.Rule != nil {
		// A rule for many apps lists every user id.
		info.Rule = shorten(item.Rule.String(), 200) + " => " + item.Rule.Action().String()
	}
	return info
}

func shorten(text string, limit int) string {
	if runes := []rune(text); len(runes) > limit {
		return string(runes[:limit]) + "…"
	}
	return text
}

// CloseConnections closes the given connections (comma-separated ids), or all of them when ids is empty.
func (b *BoxInstance) CloseConnections(ids string) {
	manager := b.trafficManager()
	if manager == nil {
		return
	}
	if ids == "" {
		manager.CloseAllConnections()
		return
	}
	wanted := make(map[string]bool)
	for _, id := range strings.Split(ids, ",") {
		wanted[id] = true
	}
	for _, item := range manager.Connections() {
		if wanted[item.ID.String()] {
			if tracker := manager.Connection(item.ID); tracker != nil {
				_ = tracker.Close()
			}
		}
	}
}
