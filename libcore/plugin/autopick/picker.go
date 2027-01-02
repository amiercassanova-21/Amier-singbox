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
	activeFirstDelay  = time.Second
	activeScreenOn    = 10 * time.Second
	activeScreenOff   = 30 * time.Second
	activeRetry       = 2 * time.Second // after a failure, and the shortest gap between two tests
	backupFirstDelay  = 20 * time.Second
	warmUpGap         = 20 * time.Second
	warmUpRounds      = 3
	defaultBackupGap  = 3 * time.Minute
	defaultBackups    = 6
	failuresToReplace = 2
	rescueCount       = 5 // servers tested at once when the active one is down
	rescueBest        = 3 // of which: the best known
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
	router     adapter.Router
	traffic    *traffic
	cursor     int // next backup server; used by backupLoop only
	rescued    int // where the next rescue starts; used by activeLoop only
}

func newPicker(tag string, router adapter.Router, group *group) *Picker {
	return &Picker{
		Adapter:    outbound.NewAdapter(Type, tag, nil, group.options.Outbounds),
		group:      group,
		connection: interrupt.NewGroup(),
		router:     router,
		traffic:    &traffic{tags: append([]string{tag}, group.options.Outbounds...)},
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
		if p.router != nil && p.options.Saver != SaverOff {
			p.router.AppendTracker(p.traffic)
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
		running.Store(p.group)
		p.host.OnActive(p.members[p.active.Load()].id, "")
		go p.activeLoop()
		go p.backupLoop()
	}
	return nil
}

func (p *Picker) activeLoop() {
	if !p.sleep(activeFirstDelay) {
		return
	}
	failures := 0 // results held back until it is known whether the server or the phone's signal failed
	var tested time.Time
	for {
		started := time.Now()
		waiting := p.traffic.waiting()
		if !p.asleep() && (failures > 0 || !p.canSkip(tested, waiting)) {
			tested = started
			index := int(p.active.Load())
			ms := p.probe(index)
			if p.ctx.Err() != nil {
				return
			}
			switch {
			case p.asleep():
			case ms >= 0:
				if failures == 1 && len(p.members) > 1 { // a short hiccup of this server; longer ones were blamed on the signal
					p.record(index, -1)
				}
				failures = 0
				p.record(index, ms)
				p.considerBetter()
			default:
				failures++
				if len(p.members) == 1 { // nothing to compare with
					p.record(index, -1)
				} else if failures >= failuresToReplace && p.replaceFailed(index, failures) {
					failures = 0
				}
			}
			if p.ctx.Err() != nil {
				return
			}
		}
		interval := activeScreenOff
		if failures == 1 {
			interval = activeRetry
		} else if p.host.ScreenOn() {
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

// canSkip reports whether a test would tell nothing new: no app waits for an answer, nobody asked
// for a test, and the last one is still fresh enough.
func (p *Picker) canSkip(tested time.Time, waiting bool) bool {
	if p.options.Saver == SaverOff || p.kicked.Load() || waiting || tested.IsZero() {
		return false
	}
	if amiercore.NeedsSamples(p.members[p.active.Load()].id) {
		return false
	}
	return time.Since(tested) < saverGap(p.options.Saver, p.host.ScreenOn())
}

func (p *Picker) candidates(active int) []string {
	return slices.Delete(p.ids(), active, active+1)
}

// considerBetter switches when amiercore finds a clearly better server and a fresh test agrees.
func (p *Picker) considerBetter() {
	index := int(p.active.Load())
	ids := p.ids()
	decision := amiercore.Decide(p.options.Mode, ids[index], strings.Join(p.candidates(index), ","))
	if !decision.Switch {
		return
	}
	target := slices.Index(ids, decision.Target)
	ms := p.probe(target)
	if p.ctx.Err() != nil || p.asleep() {
		return
	}
	p.record(target, ms)
	if ms < 0 || !amiercore.StillBetter(p.options.Mode, ids[target], ids[index]) {
		amiercore.ClearSwitchCooldown()
		return
	}
	p.switchTo(target, decision.Reason)
}

// replaceFailed looks for a working server: the best known ones first, then a few others. When
// nothing answers, the phone's own signal is the likely cause and no result is recorded.
func (p *Picker) replaceFailed(index int, failures int) bool {
	ids := p.ids()
	left := p.candidates(index)
	var indexes []int
	for range rescueBest {
		best := amiercore.Best(p.options.Mode, strings.Join(left, ","))
		if best == "" {
			break
		}
		indexes = append(indexes, slices.Index(ids, best))
		left = slices.DeleteFunc(left, func(id string) bool { return id == best })
	}
	for n := 0; n < len(left) && len(indexes) < rescueCount; n++ {
		indexes = append(indexes, slices.Index(ids, left[(p.rescued+n)%len(left)]))
	}
	p.rescued += rescueCount - rescueBest
	results, ok := p.probeAll(indexes)
	if !ok {
		return false
	}
	// indexes is ordered best first, so take the first that answers.
	found := slices.IndexFunc(results, func(ms int64) bool { return ms >= 0 })
	if found < 0 {
		return false
	}
	for range failures {
		p.record(index, -1)
	}
	for n, tested := range indexes {
		p.record(tested, results[n])
	}
	p.switchTo(indexes[found], amiercore.ReasonActiveFailed)
	return true
}

func (p *Picker) switchTo(index int, reason string) {
	old := p.active.Swap(int64(index))
	p.logger.Info("switched from ", p.options.Outbounds[old], " to ", p.options.Outbounds[index], ": ", reason)
	// Connections over a dead server are closed so apps reconnect; a merely slower one keeps them.
	p.connection.Interrupt(reason == amiercore.ReasonActiveFailed)
	p.host.OnActive(p.members[index].id, reason)
}

func (p *Picker) backupLoop() {
	if !p.sleep(backupFirstDelay) {
		return
	}
	interval := p.options.BackupInterval.Build()
	if interval <= 0 {
		interval = defaultBackupGap
	}
	if p.options.Saver == SaverExtra {
		interval *= 3
	}
	for warmUp := 1; ; warmUp++ {
		gap := interval
		if !p.asleep() && p.host.ScreenOn() {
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
