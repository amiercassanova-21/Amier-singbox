// Package autopick is the outbound behind Best Ping, Ping Stabil and Load Balance. The decisions
// are made by internal/amiercore; this package measures the servers and carries the connections.
package autopick

import (
	"context"
	"slices"
	"sync"
	"sync/atomic"
	"time"

	"libcore/internal/amiercore"

	"github.com/sagernet/sing-box/adapter"
	"github.com/sagernet/sing-box/adapter/outbound"
	"github.com/sagernet/sing-box/common/urltest"
	"github.com/sagernet/sing-box/log"
	E "github.com/sagernet/sing/common/exceptions"
	"github.com/sagernet/sing/common/json/badoption"
	"github.com/sagernet/sing/service"
	"github.com/sagernet/sing/service/pause"
)

const (
	Type = "amier-auto"

	ModeBalance = "balance"

	probeTimeout = 5 * time.Second
	saveEvery    = time.Minute
	networkDelay = time.Second // let a new network settle before measuring on it
)

// Options: outbounds, ids and histories are parallel lists. An id is the profile id of the app.
type Options struct {
	Outbounds      []string           `json:"outbounds" reference:"outbound"`
	IDs            []string           `json:"ids"`
	Histories      []string           `json:"histories,omitempty"`
	Mode           string             `json:"mode"`
	URL            string             `json:"url,omitempty"`
	Current        string             `json:"current,omitempty"`
	BackupInterval badoption.Duration `json:"backup_interval,omitempty"`
	BackupCount    int                `json:"backup_count,omitempty"`
	SwitchPercent  int                `json:"switch_percent,omitempty"`
	MaxMembers     int                `json:"max_members,omitempty"`
	Strategy       string             `json:"strategy,omitempty"`
	Saver          int                `json:"saver,omitempty"`
}

// Host is the app side.
type Host interface {
	ScreenOn() bool
	// OnPing stores the history of one server.
	OnPing(id string, history string, score int32, label string)
	// OnActive tells which servers carry connections now (comma-separated ids).
	OnActive(ids string, reason string)
}

type noHost struct{}

func (noHost) ScreenOn() bool                       { return true }
func (noHost) OnPing(string, string, int32, string) {}
func (noHost) OnActive(string, string)              {}

var host Host = noHost{}

// SetHost must be called before any instance starts.
func SetHost(h Host) { host = h }

// running is the started instance; the VPN has one.
var running atomic.Pointer[group]

// TestNow measures at once instead of at the next interval.
func TestNow() {
	if g := running.Load(); g != nil {
		g.wake()
	}
}

// RecordPing adds a result measured elsewhere (a manual test), which the next save would otherwise overwrite.
func RecordPing(id string, ms int64) {
	g := running.Load()
	if g == nil {
		return
	}
	if index := slices.IndexFunc(g.members, func(m member) bool { return m.id == id }); index >= 0 {
		g.record(index, ms)
	}
}

func RegisterOutbound(registry *outbound.Registry) {
	outbound.Register[Options](registry, Type, NewOutbound)
}

func NewOutbound(ctx context.Context, router adapter.Router, logger log.ContextLogger, tag string, options Options) (adapter.Outbound, error) {
	if len(options.Outbounds) == 0 {
		return nil, E.New("missing outbounds")
	}
	if len(options.IDs) != len(options.Outbounds) {
		return nil, E.New("ids and outbounds must have the same length")
	}
	ctx, cancel := context.WithCancel(ctx)
	group := &group{ctx: ctx, cancel: cancel, logger: logger, host: host, options: options, kick: make(chan struct{}, 1)}
	if options.Mode == ModeBalance {
		return newBalance(tag, group), nil
	}
	if options.Mode != amiercore.ModeStable && options.Mode != amiercore.ModeLowest {
		cancel()
		return nil, E.New("unknown mode: ", options.Mode)
	}
	return newPicker(tag, router, group), nil
}

type member struct {
	id       string
	outbound adapter.Outbound
}

// group is what both modes share: the servers, measuring them and saving the results.
type group struct {
	ctx     context.Context
	cancel  context.CancelFunc
	logger  log.ContextLogger
	host    Host
	options Options
	pause   pause.Manager
	members []member
	kick    chan struct{}
	kicked  bool // the last wait ended by wake; used by the measuring loop only

	saveMu sync.Mutex
	saved  map[string]savedPing
}

type savedPing struct {
	at    time.Time
	label string
	dirty bool
}

// load resolves the outbounds and restores their ping history.
func (g *group) load() error {
	manager := service.FromContext[adapter.OutboundManager](g.ctx)
	g.pause = service.FromContext[pause.Manager](g.ctx)
	g.saved = make(map[string]savedPing)
	for i, tag := range g.options.Outbounds {
		detour, loaded := manager.Outbound(tag)
		if !loaded {
			return E.New("outbound ", i, " not found: ", tag)
		}
		id := g.options.IDs[i]
		g.members = append(g.members, member{id, detour})
		if i < len(g.options.Histories) {
			amiercore.Restore(id, g.options.Histories[i])
		}
	}
	return nil
}

func (g *group) close() error {
	running.CompareAndSwap(g, nil)
	g.cancel()
	g.saveMu.Lock()
	defer g.saveMu.Unlock()
	for id, s := range g.saved {
		if s.dirty {
			g.saveLocked(id)
		}
	}
	return nil
}

func (g *group) ids() []string {
	ids := make([]string, len(g.members))
	for i, m := range g.members {
		ids[i] = m.id
	}
	return ids
}

// asleep: the phone dozes, so a failed test would say nothing about the server.
func (g *group) asleep() bool {
	return g.pause != nil && (g.pause.IsDevicePaused() || g.pause.IsNetworkPaused())
}

// probe measures one server in milliseconds, -1 when it failed.
func (g *group) probe(index int) int64 {
	ctx, cancel := context.WithTimeout(g.ctx, probeTimeout)
	defer cancel()
	result := make(chan int64, 1)
	go func() {
		delay, err := urltest.URLTest(ctx, g.options.URL, g.members[index].outbound)
		if err != nil {
			result <- -1
			return
		}
		probeUsage.Add(probeCost)
		result <- int64(delay)
	}()
	select {
	case ms := <-result:
		return ms
	case <-ctx.Done():
		return -1
	}
}

// probeAll measures several servers at once, at most five at a time. ok is false when the results
// must not be used because the phone went to sleep or the VPN stopped meanwhile.
func (g *group) probeAll(indexes []int) (results []int64, ok bool) {
	results = make([]int64, len(indexes))
	slots := make(chan struct{}, 5)
	var wg sync.WaitGroup
	for n, index := range indexes {
		wg.Add(1)
		slots <- struct{}{}
		go func() {
			defer wg.Done()
			results[n] = g.probe(index)
			<-slots
		}()
	}
	wg.Wait()
	return results, g.ctx.Err() == nil && !g.asleep()
}

func (g *group) record(index int, ms int64) {
	id := g.members[index].id
	amiercore.Record(id, ms)
	g.save(id)
}

// save stores a history at most once a minute per server, or when its label changed.
func (g *group) save(id string) {
	g.saveMu.Lock()
	defer g.saveMu.Unlock()
	s := g.saved[id]
	if time.Since(s.at) < saveEvery && amiercore.Score(id).Label == s.label {
		s.dirty = true
		g.saved[id] = s
		return
	}
	g.saveLocked(id)
}

func (g *group) saveLocked(id string) {
	stat := amiercore.Score(id)
	g.saved[id] = savedPing{at: time.Now(), label: stat.Label}
	g.host.OnPing(id, amiercore.History(id), int32(stat.Score), stat.Label)
}

// wake makes the measuring loop run now.
func (g *group) wake() {
	select {
	case g.kick <- struct{}{}:
	default:
	}
}

func (g *group) networkChanged() {
	time.AfterFunc(networkDelay, func() {
		if g.ctx.Err() == nil {
			g.wake()
		}
	})
}

// wait sleeps; false when the VPN stopped. A wake ends it early.
func (g *group) wait(d time.Duration) bool {
	timer := time.NewTimer(d)
	defer timer.Stop()
	g.kicked = false
	select {
	case <-g.ctx.Done():
		return false
	case <-g.kick:
		g.kicked = true
	case <-timer.C:
	}
	return true
}

// sleep is wait without early end.
func (g *group) sleep(d time.Duration) bool {
	timer := time.NewTimer(d)
	defer timer.Stop()
	select {
	case <-g.ctx.Done():
		return false
	case <-timer.C:
		return true
	}
}
