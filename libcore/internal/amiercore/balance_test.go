package amiercore

import (
	"fmt"
	"testing"
	"time"
)

func TestAffinitySpreadAndMinimalDisruptionNineServers(t *testing.T) {
	guids := make([]string, 9)
	weights := make([]float64, 9)
	actives := make([]int64, 9)
	for i := range guids {
		guids[i] = fmt.Sprintf("vps-%d", i)
		weights[i] = 1.0
	}
	counts := make([]int, 9)
	owner := make(map[string]int, 900)
	for d := 0; d < 900; d++ {
		key := fmt.Sprintf("site-%d.com", d)
		idx := pickIndexForKey(key, weights, actives, guids, 0)
		// Deterministic affinity: same domain always picks the same server.
		if again := pickIndexForKey(key, weights, actives, guids, 99); again != idx {
			t.Fatalf("affinity broke for %s: %d vs %d", key, idx, again)
		}
		counts[idx]++
		owner[key] = idx
	}
	for _, c := range counts {
		if c < 50 || c > 160 {
			t.Fatalf("9-server spread skewed: counts=%v", counts)
		}
	}
	// Kill one VPS: domains on the other 8 VPSes must NOT move.
	dead := 3
	weights[dead] = 0
	for d := 0; d < 900; d++ {
		key := fmt.Sprintf("site-%d.com", d)
		idx := pickIndexForKey(key, weights, actives, guids, 0)
		if idx == dead {
			t.Fatalf("dead server selected for %s", key)
		}
		if owner[key] != dead && idx != owner[key] {
			t.Fatalf("unrelated domain %s moved from %d to %d", key, owner[key], idx)
		}
	}
}

func TestBoundedLoadSpillsOverHeavyTarget(t *testing.T) {
	guids := []string{"a", "b", "c", "d", "e"}
	weights := []float64{1, 1, 1, 1, 1}
	actives := make([]int64, 5)
	primary := pickIndexForKey("heavy.example.com", weights, actives, guids, 0)
	// Below floor (4), stays sticky on primary.
	actives[primary] = 3
	if got := pickIndexForKey("heavy.example.com", weights, actives, guids, 0); got != primary {
		t.Fatalf("expected primary %d below floor, got %d", primary, got)
	}
	// At floor (4), spills to next hash choice.
	actives[primary] = 4
	spilled := pickIndexForKey("heavy.example.com", weights, actives, guids, 0)
	if spilled == primary {
		t.Fatalf("expected spillover away from loaded primary %d", primary)
	}
}

func TestEmptyKeyUsesWeightedLeastConnections(t *testing.T) {
	guids := []string{"a", "b", "c"}
	// b is degraded (0.5), a & c are healthy (1.0).
	weights := []float64{1.0, 0.5, 1.0}
	actives := []int64{2, 1, 1} // loads: a=2.0, b=2.0, c=1.0
	if got := pickIndexForKey("", weights, actives, guids, 0); got != 2 {
		t.Fatalf("expected index 2 (lowest load 1.0), got %d", got)
	}
	// All equal load: rr tie-break rotates cleanly.
	actives = []int64{0, 0, 0}
	seen := map[int]bool{}
	for rr := uint64(0); rr < 6; rr++ {
		seen[pickIndexForKey("", weights, actives, guids, rr)] = true
	}
	if len(seen) != 3 {
		t.Fatalf("expected rotation across all 3 alive servers, saw %v", seen)
	}
	// All dead: round-robin fallback.
	if got := pickIndexForKey("", []float64{0, 0, 0}, actives, guids, 5); got != 2 {
		t.Fatalf("all-dead rr: got %d", got)
	}
}

func TestComputeWeightEqualScoreAndSlowStart(t *testing.T) {
	now := time.Now()
	stable := []int64{50, 52, 51, 49, 50}
	shaky := []int64{2000, -1, 3000, -1, 2500, -1, 2200}

	// Equal mode: healthy=1.0, degraded=0.5, dead=0.0, unknown=1.0.
	if w, _ := computeWeight(HealthHealthy, time.Time{}, nil, StrategyEqual, now); w != 1.0 {
		t.Fatalf("equal unknown: %v", w)
	}
	if w, _ := computeWeight(HealthDegraded, time.Time{}, shaky, StrategyEqual, now); w != 0.5 {
		t.Fatalf("equal degraded: %v", w)
	}
	if w, _ := computeWeight(HealthDead, time.Time{}, stable, StrategyEqual, now); w != 0 {
		t.Fatalf("equal dead: %v", w)
	}

	// Score mode: unknown=0.5, floor=0.2, degraded capped at 0.5.
	if w, _ := computeWeight(HealthHealthy, time.Time{}, nil, StrategyScore, now); w != weightScoreUnk {
		t.Fatalf("score unknown: %v", w)
	}
	if w, _ := computeWeight(HealthDegraded, time.Time{}, shaky, StrategyScore, now); w != weightScoreMin {
		t.Fatalf("score shaky floor: %v", w)
	}
	if w, _ := computeWeight(HealthDegraded, time.Time{}, stable, StrategyScore, now); w != weightShaky {
		t.Fatalf("score degraded cap: %v", w)
	}

	// Slow start ramps from 15% to 100% over 30 s.
	wStart, ss := computeWeight(HealthHealthy, now, stable, StrategyEqual, now)
	if !ss || wStart != balanceSlowStartMin {
		t.Fatalf("slow start t=0: w=%v ss=%v", wStart, ss)
	}
	wMid, ss := computeWeight(HealthHealthy, now, stable, StrategyEqual, now.Add(15*time.Second))
	if !ss || wMid < 0.5 || wMid > 0.65 {
		t.Fatalf("slow start t=15s: w=%v ss=%v", wMid, ss)
	}
	wDone, ss := computeWeight(HealthHealthy, now, stable, StrategyEqual, now.Add(30*time.Second))
	if ss || wDone != 1.0 {
		t.Fatalf("slow start t=30s: w=%v ss=%v", wDone, ss)
	}
}

func TestPanicThresholdSmallAndLargePools(t *testing.T) {
	// Small pool (<= 3): panic only when ALL fail.
	if isPanicFailure(2, 3) {
		t.Fatal("2/3 should not panic so survivor takes traffic")
	}
	if !isPanicFailure(3, 3) {
		t.Fatal("3/3 should panic")
	}
	// 9-server pool: panic at >= 50% (5+ failing simultaneously).
	if isPanicFailure(4, 9) {
		t.Fatal("4/9 should not panic")
	}
	if !isPanicFailure(5, 9) {
		t.Fatal("5/9 should panic")
	}

	Reset()
	list := make([]*backend, 9)
	for i := range list {
		guid := fmt.Sprintf("g%d", i)
		fill(guid, 50, 50, 50, 50, 50)
		list[i] = &backend{guid: guid, status: HealthHealthy}
	}
	b := &Balancer{backends: list}
	now := time.Now()
	// 6 of 9 fail in one round (suspect signal drop): no -1 recorded, none ejected.
	res := []int64{-1, -1, -1, -1, -1, -1, 60, 60, 60}
	b.applyRoundResults(res, now)
	if len(snapshot("g0")) != 5 || list[0].status != HealthHealthy {
		t.Fatalf("panic round 1 polluted g0: len=%d status=%s", len(snapshot("g0")), list[0].status)
	}
	// Round 2 same subset: still held.
	b.applyRoundResults(res, now.Add(30*time.Second))
	if list[0].status != HealthHealthy {
		t.Fatalf("panic round 2 ejected g0: status=%s", list[0].status)
	}
	// Round 3 same subset: confirmed genuine failure -> starts degrading g0..g5.
	b.applyRoundResults(res, now.Add(60*time.Second))
	if list[0].status != HealthDegraded {
		t.Fatalf("panic round 3 should degrade g0: status=%s", list[0].status)
	}
	// Round 4 same subset: confirmed dead -> g0..g5 become dead, g6..g8 stay healthy.
	b.applyRoundResults(res, now.Add(90*time.Second))
	if list[0].status != HealthDead || list[6].status != HealthHealthy {
		t.Fatalf("panic round 4: g0=%s g6=%s", list[0].status, list[6].status)
	}
}

func TestPanicThresholdShiftingSubsetPerBackend(t *testing.T) {
	Reset()
	list := make([]*backend, 9)
	for i := range list {
		guid := fmt.Sprintf("p%d", i)
		fill(guid, 50, 50, 50, 50, 50)
		list[i] = &backend{guid: guid, status: HealthHealthy}
	}
	b := &Balancer{backends: list}
	now := time.Now()
	// Round 1: 0..4 fail (5/9 = panic). All stay healthy.
	b.applyRoundResults([]int64{-1, -1, -1, -1, -1, 60, 60, 60, 60}, now)
	// Round 2: 0..3 and 5 fail (shifting subset, still 5/9 panic). 0..3 now at 2, 4 reset to 0, 5 at 1.
	b.applyRoundResults([]int64{-1, -1, -1, -1, 60, -1, 60, 60, 60}, now.Add(30*time.Second))
	if list[0].status != HealthHealthy || list[4].status != HealthHealthy || list[5].status != HealthHealthy {
		t.Fatalf("round 2 premature change: p0=%s p4=%s p5=%s", list[0].status, list[4].status, list[5].status)
	}
	// Round 3: 0..3 and 6 fail. 0..3 hit 3 -> degraded; 4, 5, 6 remain healthy.
	b.applyRoundResults([]int64{-1, -1, -1, -1, 60, 60, -1, 60, 60}, now.Add(60*time.Second))
	if list[0].status != HealthDegraded || list[4].status != HealthHealthy || list[5].status != HealthHealthy || list[6].status != HealthHealthy {
		t.Fatalf("round 3 expected only p0..p3 degraded: p0=%s p4=%s p5=%s p6=%s", list[0].status, list[4].status, list[5].status, list[6].status)
	}
}

func TestHysteresisAndRecoverySlowStart(t *testing.T) {
	Reset()
	be := &backend{guid: "s1", status: HealthHealthy}
	ok := &backend{guid: "s2", status: HealthHealthy}
	b := &Balancer{backends: []*backend{be, ok}}
	// Enough good history so 1 transient timeout keeps Ping Stabil score >= 50.
	fill("s1", 50, 50, 50, 50, 50, 50, 50, 50, 50, 50)
	fill("s2", 50, 50, 50, 50, 50)
	t0 := time.Now()

	// 1st fail (1/2 in pool <= 3, not panic) -> degraded (not dead yet).
	b.applyRoundResults([]int64{-1, 50}, t0)
	if be.status != HealthDegraded {
		t.Fatalf("1st fail: got %s", be.status)
	}
	// 1st OK -> still degraded (hysteresis needs 2 consecutive OK).
	b.applyRoundResults([]int64{50, 50}, t0.Add(10*time.Second))
	if be.status != HealthDegraded {
		t.Fatalf("1st ok should stay degraded: got %s", be.status)
	}
	// 2nd OK -> back to healthy.
	b.applyRoundResults([]int64{50, 50}, t0.Add(20*time.Second))
	if be.status != HealthHealthy {
		t.Fatalf("2nd ok should promote to healthy: got %s", be.status)
	}
	// 2 consecutive fails -> dead.
	b.applyRoundResults([]int64{-1, 50}, t0.Add(30*time.Second))
	b.applyRoundResults([]int64{-1, 50}, t0.Add(40*time.Second))
	if be.status != HealthDead {
		t.Fatalf("2 fails should be dead: got %s", be.status)
	}
	// Recovery from dead triggers slow start; with 3/16 failures (score < 50) it starts degraded.
	recAt := t0.Add(50 * time.Second)
	b.applyRoundResults([]int64{55, 50}, recAt)
	if be.status != HealthDegraded || be.recoveredAt.IsZero() {
		t.Fatalf("recovery: status=%s recoveredAt=%v", be.status, be.recoveredAt)
	}
}

func TestAffinityKey(t *testing.T) {
	for host, want := range map[string]string{
		"www.Example.com.": "example.com",
		"a.toko.co.id":     "toko.co.id",
		"example.com":      "example.com",
		"1.2.3.4":          "v4:010203",
		"::ffff:1.2.3.9":   "v4:010203",
		"2001:db8::1":      "v6:20010db800000000",
		"0.0.0.0":          "",
		"":                 "",
	} {
		if got := AffinityKey(host); got != want {
			t.Errorf("AffinityKey(%q) = %q, want %q", host, got, want)
		}
	}
}

func TestAcquireSkipsDeadAndTried(t *testing.T) {
	Reset()
	fill("mati", 50, -1, -1)
	fill("a", 50, 50, 50)
	fill("b", 50, 50, 50)
	b := NewBalancer([]string{"mati", "a", "b"}, StrategyEqual)
	for i := 0; i < 30; i++ {
		if idx := b.Acquire(fmt.Sprintf("situs%d.com", i), nil); idx == 0 {
			t.Fatal("dead server picked")
		} else {
			b.Release(idx)
		}
	}
	tried := map[int]bool{}
	for range 3 {
		idx := b.Acquire("situs.com", tried)
		if idx < 0 || tried[idx] {
			t.Fatalf("idx %d, tried %v", idx, tried)
		}
		tried[idx] = true
	}
	if idx := b.Acquire("situs.com", tried); idx != -1 {
		t.Fatalf("got %d after every server was tried", idx)
	}
}

func TestPassiveFailDegradesAndAsksForOneProbe(t *testing.T) {
	Reset()
	b := NewBalancer([]string{"a", "b"}, StrategyEqual)
	if !b.OnPassiveFail(0) {
		t.Fatal("first failure should ask for a probe")
	}
	if b.OnPassiveFail(0) || b.OnPassiveFail(0) {
		t.Fatal("probe already running")
	}
	if b.backends[0].status != HealthDegraded || b.AllHealthy() {
		t.Fatalf("status %s", b.backends[0].status)
	}
	b.DropProbe(0) // phone signal lost: the server is not blamed
	if b.backends[0].consecFail != 0 || b.backends[0].probing {
		t.Fatalf("%+v", b.backends[0])
	}
	b.ApplyProbe(0, -1)
	b.ApplyProbe(0, -1)
	if b.backends[0].status != HealthDead {
		t.Fatalf("status %s", b.backends[0].status)
	}
}

func TestChooseMembers(t *testing.T) {
	Reset()
	fill("lambat", 900, 900, 900, 900, 900)
	fill("cepat", 40, 40, 40, 40, 40)
	fill("mati", 40, 40, 40, -1, -1)
	if got := ChooseMembers([]string{"lambat", "mati", "baru", "cepat"}, 2); fmt.Sprint(got) != "[cepat lambat]" {
		t.Fatalf("got %v", got)
	}
	if got := ChooseMembers([]string{"mati", "cepat"}, 10); fmt.Sprint(got) != "[cepat mati]" {
		t.Fatalf("got %v", got)
	}
}
