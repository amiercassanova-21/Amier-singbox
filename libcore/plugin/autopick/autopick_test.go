package autopick

import (
	"context"
	"errors"
	"fmt"
	"io"
	"net"
	"net/http"
	"net/http/httptest"
	"strings"
	"sync"
	"sync/atomic"
	"testing"
	"time"

	"libcore/internal/amiercore"

	"github.com/sagernet/sing-box/adapter"
	"github.com/sagernet/sing-box/adapter/outbound"
	"github.com/sagernet/sing-box/log"
	M "github.com/sagernet/sing/common/metadata"
	N "github.com/sagernet/sing/common/network"
	"github.com/sagernet/sing/service"
)

// fakeServer dials everything directly, or fails while down.
type fakeServer struct {
	outbound.Adapter
	target string // where every connection really goes
	down   atomic.Bool
	dials  atomic.Int64
}

func (s *fakeServer) DialContext(ctx context.Context, _ string, _ M.Socksaddr) (net.Conn, error) {
	if s.down.Load() {
		return nil, errors.New("server down")
	}
	s.dials.Add(1)
	return new(net.Dialer).DialContext(ctx, "tcp", s.target)
}

func (s *fakeServer) ListenPacket(context.Context, M.Socksaddr) (net.PacketConn, error) {
	if s.down.Load() {
		return nil, errors.New("server down")
	}
	return net.ListenPacket("udp", "127.0.0.1:0")
}

type fakeManager struct {
	adapter.OutboundManager
	servers map[string]*fakeServer
}

func (m fakeManager) Outbound(tag string) (adapter.Outbound, bool) {
	server, ok := m.servers[tag]
	return server, ok
}

type fakeHost struct {
	sync.Mutex
	screenOff atomic.Bool
	active    []string
	pings     map[string]string
}

func (h *fakeHost) ScreenOn() bool { return !h.screenOff.Load() }

func (h *fakeHost) OnPing(id string, history string, _ int32, _ string) {
	h.Lock()
	defer h.Unlock()
	h.pings[id] = history
}

func (h *fakeHost) OnActive(ids string, _ string) {
	h.Lock()
	defer h.Unlock()
	h.active = append(h.active, ids)
}

func (h *fakeHost) last() string {
	h.Lock()
	defer h.Unlock()
	if len(h.active) == 0 {
		return ""
	}
	return h.active[len(h.active)-1]
}

// start runs an instance with servers "a", "b", ... that answer every HTTP request.
func start(t *testing.T, mode string, histories ...string) (adapter.Outbound, []*fakeServer, *fakeHost, func()) {
	t.Helper()
	return startSaver(t, mode, SaverOff, histories...)
}

func startSaver(t *testing.T, mode string, saver int, histories ...string) (adapter.Outbound, []*fakeServer, *fakeHost, func()) {
	t.Helper()
	amiercore.Reset()
	web := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, _ *http.Request) { w.WriteHeader(http.StatusNoContent) }))
	t.Cleanup(web.Close)
	manager := fakeManager{servers: map[string]*fakeServer{}}
	options := Options{Mode: mode, Saver: saver, URL: "http://ping.test/", Histories: histories}
	var servers []*fakeServer
	for i := range histories {
		tag := string(rune('a' + i))
		server := &fakeServer{
			Adapter: outbound.NewAdapter("fake", tag, []string{N.NetworkTCP, N.NetworkUDP}, nil),
			target:  strings.TrimPrefix(web.URL, "http://"),
		}
		servers = append(servers, server)
		manager.servers[tag] = server
		options.Outbounds = append(options.Outbounds, tag)
		options.IDs = append(options.IDs, fmt.Sprint(i+1))
	}
	fake := &fakeHost{pings: map[string]string{}}
	SetHost(fake)
	ctx := service.ContextWith[adapter.OutboundManager](service.ContextWithDefaultRegistry(context.Background()), manager)
	logger := log.NewNOPFactory().NewLogger("test")
	out, err := NewOutbound(ctx, nil, logger, "auto", options)
	if err != nil {
		t.Fatal(err)
	}
	scope := adapter.NewScope(ctx, logger)
	for _, stage := range []adapter.StartStage{adapter.StartStateStart, adapter.StartStateStarted} {
		if err := out.(adapter.Lifecycle).Start(stage, scope); err != nil {
			t.Fatal(err)
		}
	}
	stop := sync.OnceFunc(func() { _ = scope.Close() })
	t.Cleanup(stop)
	return out, servers, fake, stop
}

func eventually(t *testing.T, limit time.Duration, what string, ok func() bool) {
	t.Helper()
	for deadline := time.Now().Add(limit); time.Now().Before(deadline); time.Sleep(50 * time.Millisecond) {
		if ok() {
			return
		}
	}
	t.Fatal("timed out: ", what)
}

func TestPickerStartsOnTheBestKnownServer(t *testing.T) {
	out, _, host, _ := start(t, amiercore.ModeStable, "400,900,300", "50,50,50")
	if got := out.(*Picker).Selected(N.NetworkTCP).Tag(); got != "b" || host.last() != "2" {
		t.Fatalf("selected %s, reported %q", got, host.last())
	}
}

func TestPickerReplacesDeadServer(t *testing.T) {
	out, servers, host, stop := start(t, amiercore.ModeLowest, "10,10,10", "900,900,900", "")
	picker := out.(*Picker)
	closed := make(chan struct{})
	picker.AttachConnection(closerFunc(func() error { close(closed); return nil }))
	servers[0].down.Store(true)
	eventually(t, 10*time.Second, "switch to b", func() bool { return host.last() == "2" })
	select {
	case <-closed:
	case <-time.After(time.Second):
		t.Fatal("connections of the dead server stay open")
	}
	conn, err := picker.DialContext(context.Background(), "tcp", M.ParseSocksaddr("situs.com:80"))
	if err != nil {
		t.Fatal(err)
	}
	_ = conn.Close()
	stop()
	host.Lock()
	defer host.Unlock()
	if !strings.HasSuffix(host.pings["1"], "-1,-1") {
		t.Fatalf("failures of a not saved: %q", host.pings["1"])
	}
}

func TestPickerUsesUntestedServerWhenNothingElseIsKnown(t *testing.T) {
	_, servers, host, _ := start(t, amiercore.ModeStable, "10,10,10", "", "")
	servers[0].down.Store(true)
	servers[1].down.Store(true)
	eventually(t, 10*time.Second, "switch to c", func() bool { return host.last() == "3" })
}

func TestPickerBlamesNobodyWhenThePhoneLosesSignal(t *testing.T) {
	_, servers, host, stop := start(t, amiercore.ModeStable, "10,10,10", "20,20,20")
	servers[0].down.Store(true)
	servers[1].down.Store(true)
	time.Sleep(6 * time.Second)
	stop()
	host.Lock()
	defer host.Unlock()
	if len(host.active) != 1 || amiercore.History("1") != "10,10,10" || amiercore.History("2") != "20,20,20" {
		t.Fatalf("active %v, a %q, b %q", host.active, amiercore.History("1"), amiercore.History("2"))
	}
}

func TestBalanceKeepsSitesAndSkipsDeadServers(t *testing.T) {
	out, servers, _, _ := start(t, ModeBalance, "", "", "")
	dial := func(site string) {
		t.Helper()
		conn, err := out.DialContext(context.Background(), "tcp", M.ParseSocksaddr(site+":80"))
		if err != nil {
			t.Fatal(err)
		}
		_ = conn.Close()
	}
	for range 5 {
		dial("situs.com")
	}
	used := 0
	for _, server := range servers {
		if n := server.dials.Load(); n == 5 {
			used++
		} else if n != 0 {
			t.Fatalf("one site used several servers: %d", n)
		}
	}
	if used != 1 {
		t.Fatalf("used %d servers", used)
	}
	servers[0].down.Store(true)
	for i := range 40 {
		dial(fmt.Sprintf("situs%d.com", i))
	}
	if servers[1].dials.Load() == 0 || servers[2].dials.Load() == 0 {
		t.Fatal("connections are not spread")
	}
	conn, err := out.ListenPacket(context.Background(), M.ParseSocksaddr("1.1.1.1:53"))
	if err != nil {
		t.Fatal(err)
	}
	_ = conn.Close()
}

func TestBalanceBlamesNobodyWhenThePhoneLosesSignal(t *testing.T) {
	out, servers, _, _ := start(t, ModeBalance, "10,10,10", "10,10,10")
	for _, server := range servers {
		server.down.Store(true)
	}
	for range 10 {
		_, _ = out.DialContext(context.Background(), "tcp", M.ParseSocksaddr("situs.com:80"))
	}
	time.Sleep(500 * time.Millisecond)
	if alive := out.(*Balance).balancer.Alive(); len(alive) != 2 || amiercore.History("1") != "10,10,10" {
		t.Fatalf("alive %v, history %q", alive, amiercore.History("1"))
	}
}

func TestBalanceHalfClose(t *testing.T) {
	listener, err := net.Listen("tcp", "127.0.0.1:0")
	if err != nil {
		t.Fatal(err)
	}
	defer listener.Close()
	go func() {
		conn, err := listener.Accept()
		if err != nil {
			return
		}
		defer conn.Close()
		sent, _ := io.ReadAll(conn) // answers only after the client finished sending
		_, _ = conn.Write([]byte("terima " + string(sent)))
	}()
	out, servers, _, _ := start(t, ModeBalance, "")
	servers[0].target = listener.Addr().String()
	conn, err := out.DialContext(context.Background(), "tcp", M.ParseSocksaddr("situs.com:80"))
	if err != nil {
		t.Fatal(err)
	}
	defer conn.Close()
	_, _ = conn.Write([]byte("halo"))
	writer, ok := N.UnwrapWriter(conn).(N.WriteCloser)
	if !ok {
		t.Fatal("no half close")
	}
	_ = writer.CloseWrite()
	answer, err := io.ReadAll(conn)
	if err != nil || string(answer) != "terima halo" {
		t.Fatalf("%q, %v", answer, err)
	}
}

func TestNothingRunsAfterStop(t *testing.T) {
	_, servers, _, stop := start(t, amiercore.ModeLowest, "10,10,10", "20,20,20")
	stop()
	time.Sleep(200 * time.Millisecond)
	before := servers[0].dials.Load()
	time.Sleep(3 * time.Second)
	if after := servers[0].dials.Load(); after != before {
		t.Fatalf("still measuring after stop: %d -> %d", before, after)
	}
}

func TestPickerNotesThatItsOnlyServerFails(t *testing.T) {
	_, servers, _, _ := start(t, amiercore.ModeStable, "10,10,10")
	servers[0].down.Store(true)
	eventually(t, 8*time.Second, "failure recorded", func() bool { return strings.HasSuffix(amiercore.History("1"), ",-1") })
}

func TestManualResultJoinsTheRunningHistory(t *testing.T) {
	_, _, host, stop := start(t, amiercore.ModeStable, "10,10,10", "")
	RecordPing("2", 77)
	RecordPing("99", 5) // not in this group
	if got := amiercore.History("2"); got != "77" {
		t.Fatalf("history %q", got)
	}
	host.Lock()
	saved := host.pings["2"]
	host.Unlock()
	if saved != "77" || amiercore.History("99") != "" {
		t.Fatalf("saved %q, foreign %q", saved, amiercore.History("99"))
	}
	stop()
	RecordPing("2", 88)
	if got := amiercore.History("2"); got != "77" {
		t.Fatalf("recorded after stop: %q", got)
	}
}

// A phone call opens no new connection, so the screen being off must not stop the tests.
func TestBalanceKeepsTestingWithScreenOff(t *testing.T) {
	_, servers, host, _ := start(t, ModeBalance, "10,10,10", "10,10,10")
	host.screenOff.Store(true)
	eventually(t, 6*time.Second, "first round", func() bool { return servers[0].dials.Load() > 0 })
	time.Sleep(healthShortestGap + 500*time.Millisecond)
	before := servers[0].dials.Load()
	TestNow()
	eventually(t, 3*time.Second, "another round", func() bool { return servers[0].dials.Load() > before })
}

func TestSaverSkipsTestsWhileNothingLooksWrong(t *testing.T) {
	out, servers, _, _ := startSaver(t, amiercore.ModeStable, SaverOn, "10,10,10")
	picker := out.(*Picker)
	TakeProbeUsage()
	eventually(t, 5*time.Second, "first test", func() bool { return servers[0].dials.Load() == 1 })
	eventually(t, time.Second, "usage counted", func() bool { return TakeProbeUsage() == probeCost })
	// Data flows: no test at the next interval.
	picker.traffic.up.Add(100)
	picker.traffic.down.Add(100)
	time.Sleep(activeScreenOn + 2*time.Second)
	if n := servers[0].dials.Load(); n != 1 {
		t.Fatalf("tested %d times while data flows", n)
	}
	// An app sent something and nothing came back: test at the next interval.
	picker.traffic.up.Add(100)
	eventually(t, activeScreenOn+2*time.Second, "test while an app waits", func() bool { return servers[0].dials.Load() == 2 })
	TestNow()
	eventually(t, 4*time.Second, "test on request", func() bool { return servers[0].dials.Load() == 3 })
}

func TestSaverStillReplacesDeadServer(t *testing.T) {
	out, servers, host, _ := startSaver(t, amiercore.ModeLowest, SaverOn, "10,10,10", "900,900,900")
	eventually(t, 5*time.Second, "first test", func() bool { return servers[0].dials.Load() > 0 })
	servers[0].down.Store(true)
	out.(*Picker).traffic.opened.Add(1)
	eventually(t, activeScreenOn+8*time.Second, "switch to b", func() bool { return host.last() == "2" })
}

func TestSaverNoticesStalledDownload(t *testing.T) {
	var tr traffic
	tr.down.Add(1000)
	if tr.waiting() {
		t.Fatal("waiting while data arrives")
	}
	if !tr.waiting() {
		t.Fatal("a download that stopped was not noticed")
	}
	if tr.waiting() {
		t.Fatal("still waiting while idle")
	}
}

func TestSaverBalanceSkipsOnlyWhileAllHealthy(t *testing.T) {
	out, servers, _, _ := startSaver(t, "balance", SaverOn, "10,10,10", "10,10,10")
	b := out.(*Balance)
	eventually(t, 5*time.Second, "first round", func() bool { return servers[0].dials.Load() > 0 && b.balancer.AllHealthy() })
	if !b.canSkip(time.Now()) {
		t.Fatal("round not skipped while every server is healthy")
	}
	if b.canSkip(time.Now().Add(-time.Hour)) {
		t.Fatal("round skipped although the last one is old")
	}
	b.balancer.ApplyProbe(0, -1)
	b.balancer.ApplyProbe(0, -1)
	b.balancer.ApplyProbe(0, -1)
	if b.canSkip(time.Now()) {
		t.Fatal("round skipped although a server failed")
	}
}

func TestSaverGaps(t *testing.T) {
	for _, screenOn := range []bool{true, false} {
		if saverGap(SaverOn, screenOn) >= saverGap(SaverExtra, screenOn) || saverHealth(SaverOn, screenOn) >= saverHealth(SaverExtra, screenOn) {
			t.Fatal("extra must test less often")
		}
	}
	if saverGap(SaverOn, true) <= activeScreenOn || saverGap(SaverOn, false) <= activeScreenOff || saverHealth(SaverOn, true) <= healthScreenOn || saverHealth(SaverOn, false) <= healthScreenOff {
		t.Fatal("saving must test less often than normal")
	}
}

type closerFunc func() error

func (f closerFunc) Close() error { return f() }
