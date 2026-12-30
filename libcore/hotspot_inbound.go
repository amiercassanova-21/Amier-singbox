package libcore

import (
	"context"
	"errors"
	"net"

	"github.com/sagernet/sing-box/adapter"
	"github.com/sagernet/sing-box/adapter/inbound"
	"github.com/sagernet/sing-box/log"
	"github.com/sagernet/sing-box/option"
	"github.com/sagernet/sing-box/protocol/mixed"
	N "github.com/sagernet/sing/common/network"
)

// typeHotspot is a mixed inbound that only serves devices on this phone's own hotspot network. It
// listens on every interface because the hotspot can be turned on (with a new address) while the
// VPN is already running, so the check is made for each connection, before any route or DNS rule.
const typeHotspot = "amier-hotspot"

var errNotHotspotClient = errors.New("not a device on this phone's hotspot")

func registerHotspotInbound(registry *inbound.Registry) {
	inbound.Register[option.HTTPMixedInboundOptions](registry, typeHotspot, func(ctx context.Context, router adapter.Router, logger log.ContextLogger, tag string, options option.HTTPMixedInboundOptions) (adapter.Inbound, error) {
		return mixed.NewInbound(ctx, hotspotRouter{router}, logger, tag, options)
	})
}

type hotspotRouter struct{ adapter.Router }

func refusesHotspotSource(metadata adapter.InboundContext) bool {
	return intfNB4A == nil || !intfNB4A.Hotspot_IsSourceAllowed(metadata.Source.Addr.Unmap().String())
}

func (r hotspotRouter) RouteConnectionEx(ctx context.Context, conn net.Conn, metadata adapter.InboundContext, onClose N.CloseHandlerFunc) {
	if refusesHotspotSource(metadata) {
		N.CloseOnHandshakeFailure(conn, onClose, errNotHotspotClient)
		return
	}
	r.Router.RouteConnectionEx(ctx, conn, metadata, onClose)
}

func (r hotspotRouter) RoutePacketConnectionEx(ctx context.Context, conn N.PacketConn, metadata adapter.InboundContext, onClose N.CloseHandlerFunc) {
	if refusesHotspotSource(metadata) {
		N.CloseOnHandshakeFailure(conn, onClose, errNotHotspotClient)
		return
	}
	r.Router.RoutePacketConnectionEx(ctx, conn, metadata, onClose)
}
