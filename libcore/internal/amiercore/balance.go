package amiercore

import (
	"encoding/hex"
	"hash/fnv"
	"math"
	"net/netip"
	"sort"
	"strings"
	"sync"
	"sync/atomic"
	"time"
)

// Load Balance: spreads new connections over several servers. The site a connection goes to picks
// its server (weighted rendezvous hashing with bounded loads), so one site keeps one exit IP and
// only the sites of a dead or overloaded server move. UDP uses weighted least connections.

const (
	StrategyEqual = "equal" // healthy = 1.0, degraded/shaky = 0.5, dead = 0.0
	StrategyScore = "score" // weighted by Ping Stabil score (unknown = 0.5, floor = 0.2)

	HealthHealthy  = "healthy"
	HealthDegraded = "degraded"
	HealthDead     = "dead"

	balanceReactiveGap     = 5 * time.Second
	balanceSlowStartWindow = 30 * time.Second
	balanceSlowStartMin    = 0.15

	balanceBoundedFactor = 1.5
	balanceBoundedFloor  = 4.0

	balancePanicRatio       = 0.5
	balancePanicSmallMax    = 3
	balancePanicConfirmRuns = 3

	balancePassiveFailLimit = 3
	balanceHysteresisOK     = 2

	weightHealthy  = 1.0
	weightShaky    = 0.5
	weightScoreMin = 0.2
	weightScoreUnk = 0.5
)

// Common two-label public suffixes so e.g. a.co.id and b.co.id do not hash to "co.id".
var twoLabelSuffixes = map[string]struct{}{
	"co.id": {}, "or.id": {}, "web.id": {}, "go.id": {}, "ac.id": {},
	"sch.id": {}, "my.id": {}, "biz.id": {}, "net.id": {},
	"co.uk": {}, "org.uk": {}, "ac.uk": {},
	"com.au": {}, "net.au": {}, "org.au": {},
	"co.jp": {}, "ne.jp": {}, "or.jp": {},
	"com.br": {}, "com.cn": {}, "net.cn": {}, "org.cn": {},
	"com.sg": {}, "com.my": {}, "co.kr": {}, "co.in": {},
	"com.tw": {}, "com.hk": {}, "co.nz": {}, "co.za": {},
}

type backend struct {
	guid   string
	active int64

	// Protected by Balancer.stateMu
	status         string
	consecFail     int
	recoverOK      int
	passiveFails   int
	panicFailCount int
	recoveredAt    time.Time
	lastProbe      time.Time
	probing        bool
}

// Balancer keeps the load and health of the Load Balance members.
type Balancer struct {
	backends []*backend
	strategy string
	rr       uint64
	stateMu  sync.Mutex
}

// NewBalancer uses the ping history already recorded for each guid as the starting health.
func NewBalancer(guids []string, strategy string) *Balancer {
	b := &Balancer{strategy: strategy}
	for _, guid := range guids {
		b.backends = append(b.backends, &backend{guid: guid, status: HealthHealthy})
	}
	b.initStates()
	return b
}

// ChooseMembers returns the guids that take part in Load Balance: at most max, best score first
// (no score yet counts as 50). Servers whose last two tests failed are skipped unless fewer than
// two would remain.
func ChooseMembers(guids []string, max int) []string {
	if len(guids) <= 1 {
		return guids
	}
	type cand struct {
		guid  string
		score float64
	}
	var alive, dead []cand
	for _, guid := range guids {
		h := snapshot(guid)
		c := cand{guid, 50}
		if len(h) >= MinSamples {
			c.score = score(h).Score
		}
		if failedTail(h, activeFailLimit) {
			dead = append(dead, c)
		} else {
			alive = append(alive, c)
		}
	}
	sort.SliceStable(alive, func(i, j int) bool { return alive[i].score > alive[j].score })
	if len(alive) < 2 {
		alive = append(alive, dead...)
	}
	if len(alive) > max {
		alive = alive[:max]
	}
	out := make([]string, len(alive))
	for i, c := range alive {
		out[i] = c.guid
	}
	return out
}

// Acquire picks a server for a new connection and counts it; tried servers are skipped. Call
// Release when the connection ends. It returns -1 when every server was tried.
func (b *Balancer) Acquire(key string, tried map[int]bool) int {
	if len(tried) >= len(b.backends) {
		return -1
	}
	w, _ := b.snapshotWeights(time.Now())
	actives := make([]int64, len(b.backends))
	guids := make([]string, len(b.backends))
	var alive float64
	for i, be := range b.backends {
		actives[i] = atomic.LoadInt64(&be.active)
		guids[i] = be.guid
		if tried[i] {
			w[i] = 0
		}
		alive += w[i]
	}
	idx := pickIndexForKey(key, w, actives, guids, atomic.AddUint64(&b.rr, 1))
	for alive <= 0 && tried[idx] { // every server is dead: take turns over the untried ones
		idx = (idx + 1) % len(b.backends)
	}
	atomic.AddInt64(&b.backends[idx].active, 1)
	return idx
}

// Release ends a connection counted by Acquire.
func (b *Balancer) Release(index int) { atomic.AddInt64(&b.backends[index].active, -1) }

// OnPassiveOK notes that a real connection received data from the server.
func (b *Balancer) OnPassiveOK(index int) {
	b.stateMu.Lock()
	b.backends[index].passiveFails = 0
	b.stateMu.Unlock()
}

// OnPassiveFail notes a real connection that failed. It returns true when the server should be
// probed now; the caller must then report the result with ApplyProbe.
func (b *Balancer) OnPassiveFail(index int) bool {
	now := time.Now()
	b.stateMu.Lock()
	defer b.stateMu.Unlock()
	be := b.backends[index]
	be.passiveFails++
	if be.passiveFails >= balancePassiveFailLimit && be.status == HealthHealthy {
		be.status = HealthDegraded
		be.recoverOK = 0
	}
	if be.probing || now.Sub(be.lastProbe) < balanceReactiveGap {
		return false
	}
	be.probing = true
	be.lastProbe = now
	return true
}

// ApplyProbe records one probe asked for by OnPassiveFail (ms < 0 = failed).
func (b *Balancer) ApplyProbe(index int, ms int64) {
	b.stateMu.Lock()
	defer b.stateMu.Unlock()
	be := b.backends[index]
	be.probing = false
	Record(be.guid, ms)
	b.applyProbeResultLocked(be, ms, time.Now())
}

// DropProbe ends a probe asked for by OnPassiveFail without using its result.
func (b *Balancer) DropProbe(index int) {
	b.stateMu.Lock()
	b.backends[index].probing = false
	b.stateMu.Unlock()
}

// ApplyRound records one probe of every server, in order.
func (b *Balancer) ApplyRound(results []int64) { b.applyRoundResults(results, time.Now()) }

func (b *Balancer) initStates() {
	b.stateMu.Lock()
	defer b.stateMu.Unlock()
	for _, be := range b.backends {
		h := snapshot(be.guid)
		switch {
		case failedTail(h, activeFailLimit):
			be.status = HealthDead
			be.consecFail = activeFailLimit
		case len(h) >= MinSamples && score(h).Score < 50:
			be.status = HealthDegraded
		default:
			be.status = HealthHealthy
		}
	}
}

func computeWeight(status string, recoveredAt time.Time, h []int64, strategy string, now time.Time) (float64, bool) {
	if status == HealthDead {
		return 0, false
	}
	var w float64
	if strategy == StrategyScore {
		if len(h) < MinSamples {
			w = weightScoreUnk
		} else {
			w = score(h).Score / 100.0
			if w < weightScoreMin {
				w = weightScoreMin
			}
		}
		if status == HealthDegraded && w > weightShaky {
			w = weightShaky
		}
	} else {
		if status == HealthDegraded {
			w = weightShaky
		} else {
			w = weightHealthy
		}
	}
	inSlowStart := false
	if !recoveredAt.IsZero() {
		elapsed := now.Sub(recoveredAt)
		if elapsed < 0 {
			elapsed = 0
		}
		if elapsed < balanceSlowStartWindow {
			factor := balanceSlowStartMin + (1.0-balanceSlowStartMin)*(float64(elapsed)/float64(balanceSlowStartWindow))
			w *= factor
			inSlowStart = true
		}
	}
	return w, inSlowStart
}

func (b *Balancer) snapshotWeights(now time.Time) ([]float64, []string) {
	w := make([]float64, len(b.backends))
	statuses := make([]string, len(b.backends))
	b.stateMu.Lock()
	defer b.stateMu.Unlock()
	for i, be := range b.backends {
		if !be.recoveredAt.IsZero() && now.Sub(be.recoveredAt) >= balanceSlowStartWindow {
			be.recoveredAt = time.Time{}
		}
		var history []int64
		if b.strategy == StrategyScore {
			history = snapshot(be.guid)
		}
		w[i], _ = computeWeight(be.status, be.recoveredAt, history, b.strategy, now)
		statuses[i] = be.status
	}
	return w, statuses
}

// pickIndexForKey selects a backend index:
// - all dead (sumW <= 0): round-robin so traffic is never refused outright.
// - empty key (UDP / unspecified target): full Weighted Least Connections.
// - non-empty key (TCP domain/IP): Weighted Rendezvous Hashing with Bounded Loads.
func pickIndexForKey(key string, w []float64, actives []int64, guids []string, rr uint64) int {
	n := len(w)
	if n == 0 {
		return 0
	}
	var sumW float64
	var totalActive int64
	for i, x := range w {
		if x > 0 {
			sumW += x
			if i < len(actives) {
				totalActive += actives[i]
			}
		}
	}
	if sumW <= 0 {
		return int(rr % uint64(n))
	}
	if key == "" {
		return pickWeightedLeastConn(w, actives, rr)
	}
	type cand struct {
		idx   int
		score float64
		guid  string
	}
	cands := make([]cand, 0, n)
	for i, x := range w {
		if x <= 0 {
			continue
		}
		u := hashUnit(key, guids[i])
		cands = append(cands, cand{
			idx:   i,
			score: -x / math.Log(u),
			guid:  guids[i],
		})
	}
	sort.Slice(cands, func(i, j int) bool {
		if cands[i].score != cands[j].score {
			return cands[i].score > cands[j].score
		}
		return cands[i].guid < cands[j].guid
	})
	avgPerUnit := float64(totalActive+1) / sumW
	for _, c := range cands {
		wi := w[c.idx]
		floor := balanceBoundedFloor * math.Min(1.0, wi)
		capForI := math.Max(floor, math.Ceil(avgPerUnit*balanceBoundedFactor*wi))
		var act int64
		if c.idx < len(actives) {
			act = actives[c.idx]
		}
		if float64(act) < capForI {
			return c.idx
		}
	}
	return pickWeightedLeastConn(w, actives, rr)
}

func pickWeightedLeastConn(w []float64, actives []int64, rr uint64) int {
	n := len(w)
	start := int(rr % uint64(n))
	bestIdx := -1
	bestLoad := math.MaxFloat64
	for offset := 0; offset < n; offset++ {
		i := (start + offset) % n
		if w[i] <= 0 {
			continue
		}
		var act int64
		if i < len(actives) {
			act = actives[i]
		}
		load := float64(act) / w[i]
		if bestIdx < 0 || load < bestLoad {
			bestIdx = i
			bestLoad = load
		}
	}
	if bestIdx < 0 {
		return start
	}
	return bestIdx
}

// hashUnit deterministically maps (key, guid) strictly into (0, 1) so math.Log(u) is finite.
func hashUnit(key, guid string) float64 {
	h := fnv.New64a()
	_, _ = h.Write([]byte(key))
	_, _ = h.Write([]byte{0})
	_, _ = h.Write([]byte(guid))
	x := h.Sum64()
	// SplitMix64 finalizer improves avalanche across similar guids/domains.
	x += 0x9e3779b97f4a7c15
	x = (x ^ (x >> 30)) * 0xbf58476d1ce4e5b9
	x = (x ^ (x >> 27)) * 0x94d049bb133111eb
	x = x ^ (x >> 31)
	const denom = float64(uint64(1) << 53)
	return (float64(x>>11) + 0.5) / denom
}

func baseDomain(host string) string {
	parts := strings.Split(host, ".")
	if len(parts) <= 2 {
		return host
	}
	last2 := parts[len(parts)-2] + "." + parts[len(parts)-1]
	if _, ok := twoLabelSuffixes[last2]; ok && len(parts) >= 3 {
		return parts[len(parts)-3] + "." + last2
	}
	return last2
}

// AllHealthy reports whether no server is degraded or dead.
func (b *Balancer) AllHealthy() bool {
	b.stateMu.Lock()
	defer b.stateMu.Unlock()
	for _, be := range b.backends {
		if be.status != HealthHealthy {
			return false
		}
	}
	return true
}

func isPanicFailure(failed, total int) bool {
	if total <= 0 || failed <= 0 {
		return false
	}
	if total <= balancePanicSmallMax {
		return failed == total
	}
	return float64(failed)/float64(total) >= balancePanicRatio
}

func (b *Balancer) applyRoundResults(results []int64, now time.Time) {
	n := len(b.backends)
	failed := 0
	for _, ms := range results {
		if ms < 0 {
			failed++
		}
	}
	panicRound := isPanicFailure(failed, n)

	b.stateMu.Lock()
	defer b.stateMu.Unlock()
	if panicRound {
		// Suspect phone-signal issue: avoid polluting ping history with -1 or ejecting servers
		// until each individual backend has failed balancePanicConfirmRuns consecutive panic rounds.
		for i, ms := range results {
			be := b.backends[i]
			if ms >= 0 {
				be.panicFailCount = 0
				Record(be.guid, ms)
				b.applyProbeResultLocked(be, ms, now)
			} else {
				be.panicFailCount++
				if be.panicFailCount >= balancePanicConfirmRuns {
					Record(be.guid, ms)
					b.applyProbeResultLocked(be, ms, now)
				}
			}
		}
		return
	}

	for i, ms := range results {
		be := b.backends[i]
		be.panicFailCount = 0
		Record(be.guid, ms)
		b.applyProbeResultLocked(be, ms, now)
	}
}

func (b *Balancer) applyProbeResultLocked(be *backend, ms int64, now time.Time) {
	if ms < 0 {
		be.consecFail++
		be.recoverOK = 0
		if be.consecFail >= activeFailLimit {
			be.status = HealthDead
			be.recoveredAt = time.Time{}
		} else if be.status == HealthHealthy {
			be.status = HealthDegraded
		}
		return
	}
	wasDead := be.status == HealthDead
	be.consecFail = 0
	be.passiveFails = 0
	h := snapshot(be.guid)
	shaky := len(h) >= MinSamples && score(h).Score < 50
	if wasDead {
		be.recoveredAt = now
		be.recoverOK = 0
		if shaky {
			be.status = HealthDegraded
		} else {
			be.status = HealthHealthy
		}
		return
	}
	if be.status == HealthDegraded {
		be.recoverOK++
		if be.recoverOK >= balanceHysteresisOK && !shaky {
			be.status = HealthHealthy
			be.recoverOK = 0
		}
		return
	}
	if shaky {
		be.status = HealthDegraded
		be.recoverOK = 0
	}
}

// Alive returns the guids that currently receive connections.
func (b *Balancer) Alive() []string {
	b.stateMu.Lock()
	defer b.stateMu.Unlock()
	var alive []string
	for _, be := range b.backends {
		if be.status != HealthDead {
			alive = append(alive, be.guid)
		}
	}
	return alive
}

// AffinityKey turns a destination (domain or IP) into the key that keeps a site on one server.
func AffinityKey(host string) string {
	host = strings.ToLower(strings.TrimSuffix(strings.TrimSpace(host), "."))
	addr, err := netip.ParseAddr(host)
	if err != nil {
		return baseDomain(host)
	}
	addr = addr.Unmap()
	if addr.IsUnspecified() {
		return ""
	}
	raw := addr.AsSlice()
	if addr.Is4() {
		return "v4:" + hex.EncodeToString(raw[:3])
	}
	return "v6:" + hex.EncodeToString(raw[:8])
}
