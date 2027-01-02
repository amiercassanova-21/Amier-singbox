package autopick

import (
	"context"
	"net"
	"slices"
	"strings"
	"sync"
	"sync/atomic"
	"time"

	"libcore/internal/amiercore"

	"github.com/sagernet/sing-box/adapter"
	"github.com/sagernet/sing-box/adapter/outbound"
	"github.com/sagernet/sing/common/bufio"
	E "github.com/sagernet/sing/common/exceptions"
	M "github.com/sagernet/sing/common/metadata"
	N "github.com/sagernet/sing/common/network"
)

const (
	healthFirstDelay  = 3 * time.Second
	healthScreenOn    = 30 * time.Second
	healthScreenOff   = 180 * time.Second
	healthShortestGap = 5 * time.Second
	quickFailWindow   = 10 * time.Second
	maxDialAttempts   = 3
	defaultMaxMembers = 10
)

var _ adapter.InterfaceUpdateListener = (*Balance)(nil)

// Balance is Load Balance. It is deliberately not an adapter.OutboundGroup: the router dials the
// selected member of a group itself, which would skip the per-site choice and the failover here.
type Balance struct {
	outbound.Adapter
	*group
	balancer    *amiercore.Balancer
	connections atomic.Int64
	alive       string // used by healthLoop only
}

func newBalance(tag string, group *group) *Balance {
	return &Balance{
		Adapter: outbound.NewAdapter(Type, tag, []string{N.NetworkTCP, N.NetworkUDP}, group.options.Outbounds),
		group:   group,
	}
}

func (b *Balance) Start(stage adapter.StartStage, scope *adapter.Scope) error {
	switch stage {
	case adapter.StartStateStart:
		if err := b.load(); err != nil {
			return err
		}
		limit := b.options.MaxMembers
		if limit <= 0 {
			limit = defaultMaxMembers
		}
		chosen := amiercore.ChooseMembers(b.ids(), limit)
		b.members = slices.DeleteFunc(b.members, func(m member) bool { return !slices.Contains(chosen, m.id) })
		b.balancer = amiercore.NewBalancer(b.ids(), b.options.Strategy)
	case adapter.StartStateStarted:
		scope.Add(b.close)
		running.Store(b.group)
		b.reportAlive()
		go b.healthLoop()
	}
	return nil
}

func (b *Balance) healthLoop() {
	if !b.sleep(healthFirstDelay) {
		return
	}
	indexes := make([]int, len(b.members))
	for i := range indexes {
		indexes[i] = i
	}
	var tested time.Time
	for {
		// Also with the screen off: a running call opens no new connection.
		if !b.asleep() && !b.canSkip(tested) {
			tested = time.Now()
			results, ok := b.probeAll(indexes)
			if b.ctx.Err() != nil {
				return
			}
			if ok {
				b.balancer.ApplyRound(results)
				for _, m := range b.members {
					b.save(m.id)
				}
				b.reportAlive()
			}
		}
		interval := healthScreenOff
		if b.host.ScreenOn() {
			interval = healthScreenOn
		}
		if !b.sleep(healthShortestGap) || !b.wait(interval-healthShortestGap) {
			return
		}
	}
}

// canSkip reports whether a round would tell nothing new. As soon as a server looks unwell, rounds
// run at the normal pace, so it returns quickly.
func (b *Balance) canSkip(tested time.Time) bool {
	return b.options.Saver != SaverOff && !b.kicked.Load() && !tested.IsZero() && b.balancer.AllHealthy() &&
		time.Since(tested) < saverHealth(b.options.Saver, b.host.ScreenOn())
}

func (b *Balance) reportAlive() {
	if alive := strings.Join(b.balancer.Alive(), ","); alive != b.alive {
		b.alive = alive
		b.host.OnActive(alive, "")
	}
}

// failed notes a connection that failed on a server and tests that server when due.
func (b *Balance) failed(index int) {
	if !b.balancer.OnPassiveFail(index) {
		return
	}
	go func() {
		// Another server is tested along: when both fail, the phone's signal is the likely cause.
		indexes := []int{index}
		if len(b.members) > 1 {
			indexes = append(indexes, (index+1+int(b.connections.Load())%(len(b.members)-1))%len(b.members))
		}
		results, ok := b.probeAll(indexes)
		if !ok || (results[0] < 0 && len(results) > 1 && results[1] < 0) {
			b.balancer.DropProbe(index)
			return
		}
		b.balancer.ApplyProbe(index, results[0])
		b.save(b.members[index].id)
	}()
}

func (b *Balance) InterfaceUpdated(context.Context) { b.networkChanged() }

// open tries the best server for key, then others while they fail to connect.
func (b *Balance) open(ctx context.Context, network string, key string, dial func(server adapter.Outbound, index int) error) error {
	tried := make(map[int]bool)
	for i, m := range b.members {
		if !slices.Contains(m.outbound.Network(), network) {
			tried[i] = true
		}
	}
	lastErr := E.New("no server supports ", network)
	for range maxDialAttempts {
		index := b.balancer.Acquire(key, tried)
		if index < 0 {
			break
		}
		err := dial(b.members[index].outbound, index)
		if err == nil {
			b.connections.Add(1)
			return nil
		}
		b.balancer.Release(index)
		if ctx.Err() != nil || E.IsClosedOrCanceled(err) {
			return err
		}
		b.failed(index)
		tried[index] = true
		lastErr = err
	}
	return lastErr
}

func (b *Balance) DialContext(ctx context.Context, network string, destination M.Socksaddr) (net.Conn, error) {
	var conn net.Conn
	name := N.NetworkName(network)
	key := ""
	if name == N.NetworkTCP {
		key = siteKey(ctx, destination)
	}
	err := b.open(ctx, name, key, func(server adapter.Outbound, index int) error {
		remote, err := server.DialContext(ctx, network, destination)
		if err == nil {
			conn = &balancedConn{Conn: remote, balance: b, index: index, started: time.Now()}
		}
		return err
	})
	if err != nil {
		return nil, err
	}
	return conn, nil
}

func (b *Balance) ListenPacket(ctx context.Context, destination M.Socksaddr) (net.PacketConn, error) {
	var conn net.PacketConn
	err := b.open(ctx, N.NetworkUDP, "", func(server adapter.Outbound, index int) error {
		remote, err := server.ListenPacket(ctx, destination)
		if err == nil {
			conn = &balancedPacketConn{NetPacketConn: bufio.NewPacketConn(remote), balance: b, index: index}
		}
		return err
	})
	if err != nil {
		return nil, err
	}
	return conn, nil
}

// siteKey prefers the sniffed domain: apps often connect to an IP that changes between requests.
func siteKey(ctx context.Context, destination M.Socksaddr) string {
	if destination.IsDomain() {
		return amiercore.AffinityKey(destination.Fqdn)
	}
	if metadata := adapter.ContextFrom(ctx); metadata != nil && metadata.Domain != "" {
		return amiercore.AffinityKey(metadata.Domain)
	}
	return amiercore.AffinityKey(destination.Addr.String())
}

// balancedConn counts the connection and notices servers that accept it but never answer.
type balancedConn struct {
	net.Conn
	balance  *Balance
	index    int
	started  time.Time
	sent     atomic.Bool
	answered atomic.Bool
	closed   sync.Once
}

func (c *balancedConn) Read(p []byte) (int, error) {
	n, err := c.Conn.Read(p)
	if n > 0 && !c.answered.Swap(true) {
		c.balance.balancer.OnPassiveOK(c.index)
	}
	return n, err
}

func (c *balancedConn) Write(p []byte) (int, error) {
	n, err := c.Conn.Write(p)
	if n > 0 && !c.sent.Load() {
		c.sent.Store(true)
	}
	return n, err
}

func (c *balancedConn) Close() error {
	c.closed.Do(func() {
		c.balance.balancer.Release(c.index)
		if c.sent.Load() && !c.answered.Load() && time.Since(c.started) < quickFailWindow && c.balance.ctx.Err() == nil {
			c.balance.failed(c.index)
		}
	})
	return c.Conn.Close()
}

// CloseWrite keeps the download going after the app finished sending; without it the router would
// close the whole connection.
func (c *balancedConn) CloseWrite() error {
	if writer, ok := N.UnwrapWriter(c.Conn).(N.WriteCloser); ok {
		return writer.CloseWrite()
	}
	return c.Close()
}

func (c *balancedConn) Upstream() any { return c.Conn }

type balancedPacketConn struct {
	N.NetPacketConn
	balance *Balance
	index   int
	closed  sync.Once
}

func (c *balancedPacketConn) Close() error {
	c.closed.Do(func() { c.balance.balancer.Release(c.index) })
	return c.NetPacketConn.Close()
}

func (c *balancedPacketConn) ReaderReplaceable() bool { return true }
func (c *balancedPacketConn) WriterReplaceable() bool { return true }
func (c *balancedPacketConn) Upstream() any           { return c.NetPacketConn }
