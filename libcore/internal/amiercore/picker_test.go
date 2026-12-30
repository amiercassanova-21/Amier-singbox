package amiercore

import (
	"testing"
	"time"
)

func setup(t *testing.T) {
	t.Helper()
	Reset()
	ResetPicker()
}

func TestManualModeNeverSwitches(t *testing.T) {
	setup(t)
	fill("a", -1, -1, -1)
	fill("b", 50, 50, 50)
	if d := Decide("manual", "a", "b"); d.Switch {
		t.Fatalf("got %+v", d)
	}
}

func TestActiveFailedTwiceSwitchesAtOnce(t *testing.T) {
	setup(t)
	fill("a", 60, 60, -1, -1)
	fill("b", 90, 95, 92)
	fill("c", 40, -1, 45, 41, -1) // latest failed: not usable
	d := Decide(ModeStable, "a", "a,b,c")
	if !d.Switch || d.Target != "b" || d.Reason != ReasonActiveFailed {
		t.Fatalf("got %+v", d)
	}
}

func TestActiveFailedWithoutCandidateStays(t *testing.T) {
	setup(t)
	fill("a", 60, -1, -1)
	fill("b", 50, 50) // too few results
	if d := Decide(ModeStable, "a", "b"); d.Switch {
		t.Fatalf("got %+v", d)
	}
}

func TestOneFailureDoesNotSwitch(t *testing.T) {
	setup(t)
	fill("a", 60, 61, -1)
	fill("b", 50, 50, 50)
	if d := Decide(ModeStable, "a", "b"); d.Switch && d.Reason == ReasonActiveFailed {
		t.Fatalf("got %+v", d)
	}
}

func TestBetterNeedsThreeInARow(t *testing.T) {
	setup(t)
	fill("a", 300, 600, 250, 700, 280, 650) // spiky
	fill("b", 60, 61, 60, 62, 61)
	for i := 1; i <= 2; i++ {
		if d := Decide(ModeStable, "a", "b"); d.Switch {
			t.Fatalf("switched after %d: %+v", i, d)
		}
	}
	d := Decide(ModeStable, "a", "b")
	if !d.Switch || d.Target != "b" || d.Reason != ReasonBetter {
		t.Fatalf("got %+v", d)
	}
}

func TestStreakBreaksWhenNotBetter(t *testing.T) {
	setup(t)
	fill("a", 300, 600, 250, 700, 280, 650)
	fill("b", 60, 61, 60, 62, 61)
	Decide(ModeStable, "a", "b")
	Decide(ModeStable, "a", "b")
	fill("a", 60, 61, 60, 62, 61, 60) // active recovered
	if d := Decide(ModeStable, "a", "b"); d.Switch {
		t.Fatalf("got %+v", d)
	}
	fill("a", 300, 600, 250, 700, 280, 650)
	if d := Decide(ModeStable, "a", "b"); d.Switch {
		t.Fatalf("streak should restart: %+v", d)
	}
}

func TestSlightlyBetterNeverSwitches(t *testing.T) {
	setup(t)
	fill("a", 100, 102, 101, 99, 100)
	fill("b", 90, 91, 90, 92, 91)
	for i := 0; i < 5; i++ {
		if d := Decide(ModeStable, "a", "b"); d.Switch {
			t.Fatalf("got %+v", d)
		}
	}
}

func TestLowestModeUsesLatestDelay(t *testing.T) {
	setup(t)
	fill("a", 50, 50, 200)
	fill("b", 300, 300, 100) // latest 100 ≤ 200/1.2
	fill("c", 90, 90, 150)
	var d *Decision
	for i := 0; i < 3; i++ {
		d = Decide(ModeLowest, "a", "b,c")
	}
	if !d.Switch || d.Target != "b" {
		t.Fatalf("got %+v", d)
	}
}

func TestChangedActiveResetsStreak(t *testing.T) {
	setup(t)
	fill("a", 300, 600, 250, 700, 280, 650)
	fill("x", 300, 600, 250, 700, 280, 650)
	fill("b", 60, 61, 60, 62, 61)
	Decide(ModeStable, "a", "b")
	Decide(ModeStable, "a", "b")
	if d := Decide(ModeStable, "x", "b"); d.Switch {
		t.Fatalf("got %+v", d)
	}
}

func TestPickBestManualKeepsCurrent(t *testing.T) {
	setup(t)
	fill("b", 50, 50, 50)
	if g := PickBest("manual", "a", "b"); g != "a" {
		t.Fatalf("got %q", g)
	}
}

func TestPickBestTakesBetterCandidate(t *testing.T) {
	setup(t)
	fill("a", 300, 600, 250, 700, 280)
	fill("b", 60, 61, 60, 62, 61)
	fill("c", 90, 91, 92, 90, 91)
	if g := PickBest(ModeStable, "a", "a,b,c"); g != "b" {
		t.Fatalf("got %q", g)
	}
}

func TestPickBestKeepsCurrentWhenBest(t *testing.T) {
	setup(t)
	fill("a", 60, 61, 60, 62, 61)
	fill("b", 90, 91, 92, 90, 91)
	if g := PickBest(ModeStable, "a", "b"); g != "a" {
		t.Fatalf("got %q", g)
	}
}

func TestPickBestReplacesUntestedOrFailedCurrent(t *testing.T) {
	setup(t)
	fill("b", 90, 91, 92)
	if g := PickBest(ModeLowest, "a", "b"); g != "b" {
		t.Fatalf("untested current: got %q", g)
	}
	fill("a", 40, 40, -1)
	if g := PickBest(ModeLowest, "a", "b"); g != "b" {
		t.Fatalf("failed current: got %q", g)
	}
}

func TestPickBestWithoutUsableCandidateKeepsCurrent(t *testing.T) {
	setup(t)
	fill("b", 50, -1) // too few and latest failed
	if g := PickBest(ModeStable, "a", "b"); g != "a" {
		t.Fatalf("got %q", g)
	}
}

func TestStableHighScoreCanSwitchByPointDiff(t *testing.T) {
	setup(t)
	// a scores ~84 (median 400ms -> -16), b scores ~99 (median 25ms -> -1): 15-point gap.
	fill("a", 400, 400, 400, 400, 400)
	fill("b", 25, 25, 25, 25, 25)
	if sa, sb := Score("a").Score, Score("b").Score; sb-sa < betterScoreDiff {
		t.Fatalf("unexpected fixture scores: a=%v b=%v", sa, sb)
	}
	for i := 0; i < 2; i++ {
		if d := Decide(ModeStable, "a", "b"); d.Switch {
			t.Fatalf("switched early at %d: %+v", i, d)
		}
	}
	d := Decide(ModeStable, "a", "b")
	if !d.Switch || d.Target != "b" || d.Reason != ReasonBetter {
		t.Fatalf("expected switch from ~84 to ~99, got %+v", d)
	}
}

func TestSwitchCooldownAppliesOnlyToBetter(t *testing.T) {
	setup(t)
	origNow := pickerNow
	t.Cleanup(func() { pickerNow = origNow })
	now := origNow()
	pickerNow = func() time.Time { return now }

	fill("a", 400, 400, 400, 400, 400)
	fill("b", 25, 25, 25, 25, 25)
	for i := 0; i < 3; i++ {
		Decide(ModeStable, "a", "b")
	}
	// Immediately after switching to b, a better candidate c must wait for cooldown.
	fill("b", 400, 400, 400, 400, 400)
	fill("c", 25, 25, 25, 25, 25)
	for i := 0; i < 5; i++ {
		if d := Decide(ModeStable, "b", "c"); d.Switch {
			t.Fatalf("cooldown ignored: %+v", d)
		}
	}
	// Active failure bypasses cooldown immediately.
	fill("b", 400, 400, -1, -1)
	if d := Decide(ModeStable, "b", "c"); !d.Switch || d.Reason != ReasonActiveFailed {
		t.Fatalf("active_failed should bypass cooldown: %+v", d)
	}
	// After cooldown elapses, ReasonBetter works again.
	now = now.Add(switchCooldown)
	fill("c", 400, 400, 400, 400, 400)
	fill("e", 25, 25, 25, 25, 25)
	var d *Decision
	for i := 0; i < 3; i++ {
		d = Decide(ModeStable, "c", "e")
	}
	if !d.Switch || d.Target != "e" || d.Reason != ReasonBetter {
		t.Fatalf("expected switch after cooldown, got %+v", d)
	}
}

func TestClearSwitchCooldownAllowsImmediateRetry(t *testing.T) {
	setup(t)
	origNow := pickerNow
	t.Cleanup(func() { pickerNow = origNow })
	now := origNow()
	pickerNow = func() time.Time { return now }

	fill("a", 400, 400, 400, 400, 400)
	fill("b", 25, 25, 25, 25, 25)
	for i := 0; i < 3; i++ {
		Decide(ModeStable, "a", "b")
	}
	// Simulate aborted switch (stale target failed confirm ping).
	ClearSwitchCooldown()
	fill("c", 25, 25, 25, 25, 25)
	var d *Decision
	for i := 0; i < 3; i++ {
		d = Decide(ModeStable, "a", "c")
	}
	if !d.Switch || d.Target != "c" || d.Reason != ReasonBetter {
		t.Fatalf("expected immediate retry after ClearSwitchCooldown, got %+v", d)
	}
}

func TestSwitchPercentIsConfigurable(t *testing.T) {
	setup(t)
	t.Cleanup(func() { SetSwitchPercent(20) })
	fill("a", 100, 100, 110)
	fill("b", 100, 100, 100) // 10 % better
	for i := 0; i < 5; i++ {
		if d := Decide(ModeLowest, "a", "b"); d.Switch {
			t.Fatalf("20 %% limit ignored: %+v", d)
		}
	}
	SetSwitchPercent(5)
	var d *Decision
	for i := 0; i < 3; i++ {
		d = Decide(ModeLowest, "a", "b")
	}
	if !d.Switch {
		t.Fatal("5 % limit should switch")
	}
}

func TestBestAndStillBetter(t *testing.T) {
	setup(t)
	fill("a", 100, 100, 100)
	fill("b", 300, 300, 60) // one lucky ping
	fill("c", 50, 50)       // too few
	if g := Best(ModeLowest, "a,b,c"); g != "b" {
		t.Fatalf("got %q", g)
	}
	if !StillBetter(ModeLowest, "b", "a") {
		t.Fatal("60 vs 100 should be better")
	}
	Record("b", 300)
	if StillBetter(ModeLowest, "b", "a") {
		t.Fatal("300 vs 100 must not be better")
	}
	if g := Best(ModeStable, "c"); g != "" {
		t.Fatalf("got %q", g)
	}
}
