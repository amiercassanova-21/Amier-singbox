package autopick

import (
	"context"
	"net"
	"slices"
	"sync/atomic"
	"time"

	"github.com/sagernet/sing-box/adapter"
	"github.com/sagernet/sing-tun"
	"github.com/sagernet/sing/common/bufio"
	N "github.com/sagernet/sing/common/network"
)

// Ping saving levels of Options.Saver.
const (
	SaverOff   = 0 // test at every interval
	SaverOn    = 1 // test only when apps wait for an answer, or when the last test is getting old
	SaverExtra = 2 // the same, with much longer gaps
)

// probeCost is the estimated data of one successful test over VLESS + WebSocket + TLS. Counting
// real bytes is not possible here: almost all of it is the handshake below the outbound.
const probeCost = 6200

var probeUsage atomic.Int64

// TakeProbeUsage returns the estimated bytes used by tests since the last call.
func TakeProbeUsage() int64 { return probeUsage.Swap(0) }

// saverGap is how old the last test may get while nothing looks wrong.
func saverGap(level int, screenOn bool) time.Duration {
	switch {
	case level == SaverExtra && screenOn:
		return 3 * time.Minute
	case level == SaverExtra:
		return 10 * time.Minute
	case screenOn:
		return time.Minute
	default:
		return 3 * time.Minute
	}
}

// saverHealth is the gap between two rounds of Load Balance while every server is healthy.
func saverHealth(level int, screenOn bool) time.Duration {
	switch {
	case level == SaverExtra && screenOn:
		return 5 * time.Minute
	case level == SaverExtra:
		return 15 * time.Minute
	case screenOn:
		return 90 * time.Second
	default:
		return 6 * time.Minute
	}
}

// traffic watches the connections of apps through the group.
type traffic struct {
	tags   []string
	opened atomic.Int64
	up     atomic.Int64
	down   atomic.Int64

	flowing bool // data arrived before the last call of waiting
}

var _ adapter.ConnectionTracker = (*traffic)(nil)

// waiting reports whether nothing arrived since the last call although apps sent or opened
// something, or although data was arriving until then: a download that stalls sends nothing.
func (t *traffic) waiting() bool {
	opened, up, down := t.opened.Swap(0), t.up.Swap(0), t.down.Swap(0)
	stopped := t.flowing && down == 0
	t.flowing = down > 0
	return stopped || ((opened > 0 || up > 0) && down == 0)
}

func (t *traffic) watches(outbound adapter.Outbound) bool {
	return outbound != nil && slices.Contains(t.tags, outbound.Tag())
}

func (t *traffic) RoutedConnection(_ context.Context, conn net.Conn, _ adapter.InboundContext, _ adapter.Rule, outbound adapter.Outbound) net.Conn {
	if !t.watches(outbound) {
		return conn
	}
	t.opened.Add(1)
	return bufio.NewInt64CounterConn(conn, []*atomic.Int64{&t.up}, []*atomic.Int64{&t.down})
}

func (t *traffic) RoutedPacketConnection(_ context.Context, conn N.PacketConn, _ adapter.InboundContext, _ adapter.Rule, outbound adapter.Outbound) N.PacketConn {
	if !t.watches(outbound) {
		return conn
	}
	t.opened.Add(1)
	return bufio.NewInt64CounterPacketConn(conn, []*atomic.Int64{&t.up}, nil, []*atomic.Int64{&t.down}, nil)
}

func (t *traffic) RoutedFlow(_ context.Context, _ adapter.InboundContext, _ adapter.Rule, outbound adapter.Outbound) tun.FlowTracker {
	if !t.watches(outbound) {
		return nil
	}
	t.opened.Add(1)
	return flowTraffic{t}
}

type flowTraffic struct{ *traffic }

func (flowTraffic) AttachFlow(tun.FlowHandle)     {}
func (f flowTraffic) CountForward(n int)          { f.up.Add(int64(n)) }
func (f flowTraffic) CountReverse(n int)          { f.down.Add(int64(n)) }
func (flowTraffic) FlowEstablished()              {}
func (flowTraffic) CloseFlow(tun.FlowCloseReason) {}
