package autopick

import (
	"context"
	"io"
	"net"
	"slices"
	"strings"
	"sync/atomic"
	"time"

	"libcore/internal/amiercore"

	"github.com/sagernet/sing-box/adapter"
	"github.com/sagernet/sing-box/adapter/outbound"
	"github.com/sagernet/sing-box/common/interrupt"
	E "github.com/sagernet/sing/common/exceptions"
	M "github.com/sagernet/sing/common/metadata"
	N "github.com/sagernet/sing/common/network"
)

const (
	activeFirstDelay  = 5 * time.Second
	activeScreenOn    = 10 * time.Second
	activeScreenOff   = 30 * time.Second
	activeRetry       = 2 * time.Second // after a failure, and the shortest gap between two tests
	backupFirstDelay  = 20 * time.Second
	warmUpGap         = 20 * time.Second
	warmUpRounds      = 3
	defaultBackupGap  = 3 * time.Minute
	defaultBackups    = 6
	maxSwitchAttempts = 3
	rescueCount       = 5
)

var (
	_ adapter.OutboundGroup           = (*Picker)(nil)
	_ adapter.InterfaceUpdateListener = (*Picker)(nil)
	_ adapter.Referrer                = (*Picker)(nil)
)

// Picker is Best Ping and Ping Stabil: one server at a time, replaced without restarting the VPN.
type Picker struct {
	outbound.Adapter
	*group
	active     atomic.Int64
	connection *interrupt.Group
	cursor     int // next backup server; used by backupLoop only
}

func newPicker(tag string, group *group) *Picker {
	return &Picker{
		Adapter:    outbound.NewAdapter(Type, tag, nil, group.options.Outbounds),
		group:      group,
		connection: interrupt.NewGroup(),
	}
}

func (p *Picker) Start(stage adapter.StartStage, scope *adapter.Scope) error {
	switch stage {
	case adapter.StartStateStart:
		if err := p.load(); err != nil {
			return err
		}
		if p.options.SwitchPercent > 0 {
			amiercore.SetSwitchPercent(p.options.SwitchPercent)
		}
		amiercore.ResetPicker()
		ids := p.ids()
		current := p.options.Current
		if !slices.Contains(ids, current) {
			current = ids[0]
		}
		best := amiercore.PickBest(p.options.Mode, current, strings.Join(ids, ","))
		p.active.Store(int64(slices.Index(ids, best)))
	case adapter.StartStateStarted:
		scope.Add(p.close)
		host.OnActive(p.members[p.active.Load()].id, "")
		go p.activeLoop()
		go p.backupLoop()
	}
	return nil
}

func (p *Picker) activeLoop() {
	if !p.sleep(activeFirstDelay) {
		return
	}
	failures := 0
	for {
		started := time.Now()
		if !p.asleep() {
			index := int(p.active.Load())
			ms := p.probe(index)
			if p.ctx.Err() != nil {
				return
			}
			if !p.asleep() {
				p.record(index, ms)
				if ms < 0 {
					failures++
				} else {
					failures = 0
				}
				p.decide()
			}
		}
		interval := activeScreenOff
		if failures == 1 {
			interval = activeRetry
		} else if host.ScreenOn() {
			interval = activeScreenOn
		}
		if !p.wait(interval) {
			return
		}
		if gap := activeRetry - time.Since(started); gap > 0 && !p.sleep(gap) {
			return
		}
	}
}

// decide switches to another server when amiercore says so. The new server is always tested first:
// when it fails too, the phone's own signal is the likely cause.
func (p *Picker) decide() {
	ids := p.ids()
	active := ids[p.active.Load()]
	candidates := slices.DeleteFunc(slices.Clone(ids), func(id string) bool { return id == active })
	var failed []int
	for range maxSwitchAttempts {
		decision := amiercore.Decide(p.options.Mode, active, strings.Join(candidates, ","))
		if !decision.Switch {
			break
		}
		target := slices.Index(ids, decision.Target)
		ms := p.probe(target)
		if p.ctx.Err() != nil || p.asleep() {
			return
		}
		if ms >= 0 {
			p.record(target, ms)
			p.recordFailures(failed)
			p.switchTo(target, decision.Reason)
			return
		}
		if decision.Reason != amiercore.ReasonActiveFailed {
			p.record(target, -1)
			amiercore.ClearSwitchCooldown()
			return
		}
		failed = append(failed, target)
		candidates = slices.DeleteFunc(candidates, func(id string) bool { return id == decision.Target })
	}
	if amiercore.Failing(active) {
		p.rescue(candidates, failed)
	}
}

// rescue looks for any working server when the active one is down and no tested server is usable.
func (p *Picker) rescue(candidates []string, failed []int) {
	ids := p.ids()
	var indexes []int
	for n := range candidates {
		// Start somewhere else each time, so a long list is not always tried from the top.
		id := candidates[(n+int(time.Now().Unix()))%len(candidates)]
		if index := slices.Index(ids, id); !slices.Contains(indexes, index) {
			indexes = append(indexes, index)
		}
		if len(indexes) == rescueCount {
			break
		}
	}
	results, ok := p.probeAll(indexes)
	if !ok {
		return
	}
	best := -1
	for n, ms := range results {
		if ms >= 0 && (best < 0 || ms < results[best]) {
			best = n
		}
	}
	if best < 0 {
		return
	}
	for n, index := range indexes {
		p.record(index, results[n])
	}
	p.recordFailures(failed)
	p.switchTo(indexes[best], amiercore.ReasonActiveFailed)
}

func (p *Picker) recordFailures(indexes []int) {
	for _, index := range indexes {
		p.record(index, -1)
	}
}

func (p *Picker) switchTo(index int, reason string) {
	old := p.active.Swap(int64(index))
	p.logger.Info("switched from ", p.options.Outbounds[old], " to ", p.options.Outbounds[index], ": ", reason)
	// Connections over a dead server are closed so apps reconnect; a merely slower one keeps them.
	p.connection.Interrupt(reason == amiercore.ReasonActiveFailed)
	host.OnActive(p.members[index].id, reason)
}

func (p *Picker) backupLoop() {
	if !p.sleep(backupFirstDelay) {
		return
	}
	interval := p.options.BackupInterval.Build()
	if interval <= 0 {
		interval = defaultBackupGap
	}
	for warmUp := 1; ; warmUp++ {
		gap := interval
		if !p.asleep() && host.ScreenOn() {
			indexes := p.nextBackups()
			results, ok := p.probeAll(indexes)
			if p.ctx.Err() != nil {
				return
			}
			// Every server failing at once is the phone's signal, not the servers.
			if ok && !(len(results) >= 2 && slices.Max(results) < 0) {
				for n, index := range indexes {
					p.record(index, results[n])
				}
			}
			// The first rounds stay on the same servers so they can be compared within a minute.
			if warmUp < warmUpRounds && slices.ContainsFunc(indexes, func(index int) bool {
				return amiercore.NeedsSamples(p.members[index].id)
			}) {
				gap = warmUpGap
			} else {
				p.cursor += len(indexes)
			}
		}
		if !p.sleep(gap) {
			return
		}
	}
}

func (p *Picker) nextBackups() []int {
	count := p.options.BackupCount
	if count <= 0 {
		count = defaultBackups
	}
	active := int(p.active.Load())
	var indexes []int
	for n := 0; n < len(p.members) && len(indexes) < count; n++ {
		if index := (p.cursor + n) % len(p.members); index != active {
			indexes = append(indexes, index)
		}
	}
	return indexes
}

func (p *Picker) InterfaceUpdated(context.Context) { p.networkChanged() }

func (p *Picker) Selected(network string) adapter.Outbound {
	if len(p.members) == 0 {
		return nil
	}
	active := p.members[p.active.Load()].outbound
	if network == "" || slices.Contains(active.Network(), network) {
		return active
	}
	for _, m := range p.members {
		if slices.Contains(m.outbound.Network(), network) {
			return m.outbound
		}
	}
	return nil
}

func (p *Picker) Network() []string {
	if active := p.Selected(""); active != nil {
		return active.Network()
	}
	return []string{N.NetworkTCP, N.NetworkUDP}
}

func (p *Picker) All() []string { return p.options.Outbounds }

func (p *Picker) References() ([]string, []string) {
	if active := p.Selected(""); active != nil {
		return []string{active.Tag()}, nil
	}
	return nil, nil
}

func (p *Picker) AttachConnection(closer io.Closer) func() { return p.connection.Add(closer, true) }

func (p *Picker) DialContext(ctx context.Context, network string, destination M.Socksaddr) (net.Conn, error) {
	selected := p.Selected(N.NetworkName(network))
	if selected == nil {
		return nil, E.New("no server supports ", network)
	}
	conn, err := selected.DialContext(ctx, network, destination)
	if err != nil {
		if !E.IsClosedOrCanceled(err) {
			p.wake()
		}
		return nil, err
	}
	return p.connection.NewConn(conn, interrupt.IsExternalConnectionFromContext(ctx)), nil
}

func (p *Picker) ListenPacket(ctx context.Context, destination M.Socksaddr) (net.PacketConn, error) {
	selected := p.Selected(N.NetworkUDP)
	if selected == nil {
		return nil, E.New("no server supports UDP")
	}
	conn, err := selected.ListenPacket(ctx, destination)
	if err != nil {
		if !E.IsClosedOrCanceled(err) {
			p.wake()
		}
		return nil, err
	}
	return p.connection.NewPacketConn(conn, interrupt.IsExternalConnectionFromContext(ctx)), nil
}
