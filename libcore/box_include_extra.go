package libcore

import (
	"libcore/plugin/autopick"
	"libcore/plugin/awg"
	"libcore/plugin/balancer"
	"libcore/plugin/byedpi"
	"libcore/plugin/juicity"
	"libcore/plugin/masterdnsvpn"
	"libcore/plugin/trusttunnel"

	"github.com/sagernet/sing-box/adapter/certificate"
	"github.com/sagernet/sing-box/adapter/endpoint"
	"github.com/sagernet/sing-box/adapter/outbound"
	"github.com/sagernet/sing-box/dns"
	"github.com/sagernet/sing-box/dns/transport/dhcp"
	"github.com/sagernet/sing-box/dns/transport/mdns"
	"github.com/sagernet/sing-box/protocol/masque"
	"github.com/sagernet/sing-box/protocol/openconnect"
	"github.com/sagernet/sing-box/protocol/openvpn"
	"github.com/sagernet/sing-box/protocol/snell"
	"github.com/sagernet/sing-box/protocol/tailscale"
	originca "github.com/sagernet/sing-box/service/origin_ca"
)

func registerPreviewOutbounds(registry *outbound.Registry) {
	autopick.RegisterOutbound(registry)
	balancer.RegisterOutbound(registry)
	snell.RegisterOutbound(registry)
	tailscale.RegisterTailcatOutbound(registry)
	byedpi.RegisterOutbound(registry)
	juicity.RegisterOutbound(registry)
	masterdnsvpn.RegisterOutbound(registry)
	trusttunnel.RegisterOutbound(registry)
	registerNaiveOutbound(registry)
}

func registerPreviewEndpoints(registry *endpoint.Registry) {
	awg.RegisterEndpoint(registry)
	masque.RegisterEndpoint(registry)
	tailscale.RegisterEndpoint(registry)
	openvpn.RegisterEndpoint(registry)
	openconnect.RegisterEndpoint(registry)
}

func registerPreviewDNSTransports(registry *dns.TransportRegistry) {
	dhcp.RegisterTransport(registry)
	mdns.RegisterTransport(registry)
	tailscale.RegistryTransport(registry)
	openvpn.RegisterDNSTransport(registry)
	openconnect.RegisterDNSTransport(registry)
}

func registerPreviewCertificateProviders(registry *certificate.Registry) {
	tailscale.RegisterCertificateProvider(registry)
	originca.RegisterCertificateProvider(registry)
}
