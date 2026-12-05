module libcore

go 1.27

tool (
	github.com/sagernet/gomobile/cmd/gobind
	github.com/sagernet/gomobile/cmd/gomobile
)

require (
	github.com/Mahdi-zarei/speedtest-go v1.7.13-0.20260107171856-79c565dfd83a
	github.com/miekg/dns v1.1.72
	github.com/amnezia-vpn/amneziawg-go/v3 v3.0.0
	github.com/exclavenetwork/sing-juicity v0.3.1
	github.com/google/shlex v0.0.0-20191202100458-e7afc7fbc510
	masterdnsvpn-go v0.0.0
	github.com/xchacha20-poly1305/sing-trusttunnel v0.4.0-beta.1
	github.com/sagernet/gomobile v0.1.13
	golang.org/x/sys v0.50.0
)

replace github.com/sagernet/sing-box => ../../sing-box
replace github.com/amnezia-vpn/amneziawg-go/v3 => ./third_party/amneziawg-go
replace masterdnsvpn-go => ./third_party/MasterDnsVPN-plus
replace github.com/exclavenetwork/sing-juicity => ../../sing-juicity
replace github.com/xchacha20-poly1305/sing-trusttunnel => ../../sing-trusttunnel
