package balancer

import (
	"context"
	"io"
	"net"
	"sync"
	"sync/atomic"
	"time"

	"github.com/sagernet/sing-box/adapter"
	"github.com/sagernet/sing-box/adapter/outbound"
	"github.com/sagernet/sing-box/log"
	E "github.com/sagernet/sing/common/exceptions"
	"github.com/sagernet/sing/common/json/badoption"
	M "github.com/sagernet/sing/common/metadata"
	"github.com/sagernet/sing/service"
)

const TypeBalancer = "balancer"

type Options struct {
	Outbounds []string           `json:"outbounds" reference:"outbound"`
	Interval  badoption.Duration `json:"interval,omitempty"`
}

func RegisterOutbound(registry *outbound.Registry) {
	outbound.Register[Options](registry, TypeBalancer, NewOutbound)
}

var (
	_ adapter.OutboundGroup = (*Outbound)(nil)
	_ adapter.Referrer      = (*Outbound)(nil)
)

type Outbound struct {
	outbound.Adapter
	ctx       context.Context
	outbound  adapter.OutboundManager
	tags      []string
	index     atomic.Int64
	outbounds []adapter.Outbound
	interval  time.Duration
	cancel    context.CancelFunc

	// Amier: akun yang gagal tersambung dilewati sementara (failover).
	badMu    sync.Mutex
	badUntil []time.Time
}

// badCooldown: lama akun yang gagal dilewati sebelum dicoba lagi.
const badCooldown = 30 * time.Second

func (o *Outbound) isBad(i int) bool {
	o.badMu.Lock()
	defer o.badMu.Unlock()
	return i < len(o.badUntil) && time.Now().Before(o.badUntil[i])
}

func (o *Outbound) markGood(i int) {
	o.badMu.Lock()
	defer o.badMu.Unlock()
	if i < len(o.badUntil) {
		o.badUntil[i] = time.Time{}
	}
}

// maxAttempts: akun terpilih + paling banyak 2 cadangan, agar galat tujuan (bukan server)
// tidak membuat latensi berlipat dan menandai semua akun gagal.
const maxAttempts = 3

func (o *Outbound) markBad(i int) {
	o.badMu.Lock()
	defer o.badMu.Unlock()
	if i < len(o.badUntil) {
		o.badUntil[i] = time.Now().Add(badCooldown)
	}
}

func NewOutbound(ctx context.Context, router adapter.Router, logger log.ContextLogger, tag string, options Options) (adapter.Outbound, error) {
	if len(options.Outbounds) == 0 {
		return nil, E.New("missing tags")
	}
	interval := options.Interval.Build()
	if interval <= 0 {
		interval = 5 * time.Second
	}
	ctx, cancel := context.WithCancel(ctx)
	return &Outbound{
		Adapter:  outbound.NewAdapter(TypeBalancer, tag, nil, options.Outbounds),
		ctx:      ctx,
		outbound: service.FromContext[adapter.OutboundManager](ctx),
		tags:     options.Outbounds,
		interval: interval,
		cancel:   cancel,
	}, nil
}

func (o *Outbound) Start(stage adapter.StartStage, scope *adapter.Scope) error {
	if stage != adapter.StartStateStart {
		return nil
	}
	outbounds := make([]adapter.Outbound, len(o.tags))
	for i, tag := range o.tags {
		detour, loaded := o.outbound.Outbound(tag)
		if !loaded {
			return E.New("outbound ", i, " not found: ", tag)
		}
		outbounds[i] = detour
	}
	o.outbounds = outbounds
	o.badUntil = make([]time.Time, len(outbounds))
	go o.loopRotate()
	return nil
}

func (o *Outbound) loopRotate() {
	timer := time.NewTimer(o.interval)
	defer timer.Stop()
	for {
		select {
		case <-o.ctx.Done():
			return
		case <-timer.C:
			o.increaseIndex()
			timer.Reset(o.interval)
		}
	}
}

func (o *Outbound) increaseIndex() int {
	for {
		old := o.index.Load()
		newValue := old + 1
		if int(newValue) >= len(o.outbounds) {
			newValue = 0
		}
		if o.index.CompareAndSwap(old, newValue) {
			return int(newValue)
		}
	}
}

func (o *Outbound) selectedIndex() int {
	return pickHealthy(int(o.index.Load()), len(o.outbounds), o.isBad)
}

func (o *Outbound) selected() adapter.Outbound {
	return o.outbounds[o.selectedIndex()]
}

func (o *Outbound) Close() error {
	o.cancel()
	return nil
}

func (o *Outbound) Network() []string {
	return o.selected().Network()
}

func (o *Outbound) Selected(network string) adapter.Outbound {
	return o.selected()
}

func (o *Outbound) AttachConnection(closer io.Closer) func() {
	return func() {}
}

func (o *Outbound) All() []string {
	return o.tags
}

func (o *Outbound) References() (outbounds []string, dnsServers []string) {
	return []string{o.selected().Tag()}, nil
}

// DialContext mencoba akun terpilih; bila gagal, akun itu ditandai dan akun sehat berikutnya dicoba.
func (o *Outbound) DialContext(ctx context.Context, network string, destination M.Socksaddr) (net.Conn, error) {
	n := len(o.outbounds)
	start := o.selectedIndex()
	var lastErr error
	attempts := 0
	for k := 0; k < n && attempts < maxAttempts; k++ {
		i := (start + k) % n
		if k > 0 && o.isBad(i) {
			continue
		}
		attempts++
		conn, err := o.outbounds[i].DialContext(ctx, network, destination)
		if err == nil {
			o.markGood(i)
			return conn, nil
		}
		lastErr = err
		if ctx.Err() != nil {
			return nil, err
		}
		o.markBad(i)
	}
	return nil, lastErr
}

// ListenPacket sama seperti DialContext, untuk UDP.
func (o *Outbound) ListenPacket(ctx context.Context, destination M.Socksaddr) (net.PacketConn, error) {
	n := len(o.outbounds)
	start := o.selectedIndex()
	var lastErr error
	attempts := 0
	for k := 0; k < n && attempts < maxAttempts; k++ {
		i := (start + k) % n
		if k > 0 && o.isBad(i) {
			continue
		}
		attempts++
		conn, err := o.outbounds[i].ListenPacket(ctx, destination)
		if err == nil {
			o.markGood(i)
			return conn, nil
		}
		lastErr = err
		if ctx.Err() != nil {
			return nil, err
		}
		o.markBad(i)
	}
	return nil, lastErr
}
