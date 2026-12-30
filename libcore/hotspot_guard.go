package libcore

import (
	"context"
	"net"
	"strings"

	"github.com/sagernet/sing-box/adapter"
	"github.com/sagernet/sing-tun"
	N "github.com/sagernet/sing/common/network"
)

// hotspotGuard closes connections to the Amier hotspot inbounds that do not come from a device on
// this phone's own hotspot network. The inbounds listen on every interface because the hotspot can
// be turned on (with a new address) while the VPN is already running.
type hotspotGuard struct{}

var _ adapter.ConnectionTracker = hotspotGuard{}

const hotspotInboundPrefix = "amier-hotspot-"

func (hotspotGuard) refuses(metadata adapter.InboundContext) bool {
	if !strings.HasPrefix(metadata.Inbound, hotspotInboundPrefix) {
		return false
	}
	return intfNB4A == nil || !intfNB4A.Hotspot_IsSourceAllowed(metadata.Source.Addr.Unmap().String())
}

func (g hotspotGuard) RoutedConnection(_ context.Context, conn net.Conn, metadata adapter.InboundContext, _ adapter.Rule, _ adapter.Outbound) net.Conn {
	if g.refuses(metadata) {
		_ = conn.Close()
	}
	return conn
}

func (g hotspotGuard) RoutedPacketConnection(_ context.Context, conn N.PacketConn, metadata adapter.InboundContext, _ adapter.Rule, _ adapter.Outbound) N.PacketConn {
	if g.refuses(metadata) {
		_ = conn.Close()
	}
	return conn
}

func (hotspotGuard) RoutedFlow(context.Context, adapter.InboundContext, adapter.Rule, adapter.Outbound) tun.FlowTracker {
	return nil
}
