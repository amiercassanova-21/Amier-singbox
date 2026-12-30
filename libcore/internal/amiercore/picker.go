package amiercore

import (
	"strings"
	"sync"
	"time"
)

// Pick modes for Decide. Manual mode never calls Decide.
const (
	ModeStable = "stable" // Ping Stabil: highest score
	ModeLowest = "lowest" // Ping Terkecil: lowest latest delay
)

// Decision reasons.
const (
	ReasonActiveFailed = "active_failed" // the active server failed twice in a row
	ReasonBetter       = "better"        // a candidate was clearly better three times in a row
)

const (
	activeFailLimit     = 2                // consecutive failures of the active server that switch at once
	switchStreak        = 3                // consecutive "clearly better" results needed to switch
	betterScoreDiff     = 15.0             // or at least 15 points higher (avoids 84 vs 100 deadlock)
	minCandidateSamples = 3                // results a server needs before it is compared
	switchCooldown      = 45 * time.Second // quiet window after a switch (ignored for active_failed)
)

// Decision is what the picker wants to do after the latest measurement.
type Decision struct {
	Switch bool   // true: connect to Target
	Target string // guid to switch to ("" when Switch is false)
	Reason string // ReasonActiveFailed or ReasonBetter ("" when Switch is false)
}

var (
	pickMu       sync.Mutex
	streakActive string
	streakTarget string
	streakCount  int
	lastSwitchAt time.Time
	pickerNow    = time.Now
	betterRatio  = 1.2 // "clearly better" = at least 20 % better (SetSwitchPercent)
)

// ResetPicker forgets the anti-jump streak and switch cooldown (e.g. on a new connection or a manual server change).
func ResetPicker() {
	pickMu.Lock()
	defer pickMu.Unlock()
	streakActive, streakTarget, streakCount = "", "", 0
	lastSwitchAt = time.Time{}
}

// ClearSwitchCooldown clears only the post-switch cooldown (used when a stale candidate failed its confirmation ping).
func ClearSwitchCooldown() {
	pickMu.Lock()
	defer pickMu.Unlock()
	lastSwitchAt = time.Time{}
}

// SetSwitchPercent sets how much better (in percent) a candidate must be to replace a working server.
func SetSwitchPercent(percent int) {
	pickMu.Lock()
	defer pickMu.Unlock()
	betterRatio = 1 + float64(percent)/100
}

// Decide is called after each new measurement of the active server. candidates is a
// comma-separated list of guids the picker may use (the active one is skipped if present).
//
// Anti-jump: switch only when the same candidate was clearly better (≥ 20 %, or ≥ 15 points in
// Ping Stabil) three times in a row after the cooldown, or at once when the active server failed
// twice in a row.
func Decide(mode, active, candidates string) *Decision {
	pickMu.Lock()
	defer pickMu.Unlock()
	none := &Decision{}
	if mode != ModeStable && mode != ModeLowest {
		return none
	}
	if streakActive != active {
		streakActive, streakTarget, streakCount = active, "", 0
	}
	now := pickerNow()
	ha := snapshot(active)
	best, bestH := bestCandidate(mode, active, candidates)
	if failedTail(ha, activeFailLimit) {
		streakTarget, streakCount = "", 0
		if best == "" {
			return none
		}
		lastSwitchAt = now
		return &Decision{Switch: true, Target: best, Reason: ReasonActiveFailed}
	}
	if !lastSwitchAt.IsZero() && now.Sub(lastSwitchAt) < switchCooldown {
		return none
	}
	if best == "" || len(ha) < minCandidateSamples || !better(mode, bestH, ha) {
		streakTarget, streakCount = "", 0
		return none
	}
	if streakTarget == best {
		streakCount++
	} else {
		streakTarget, streakCount = best, 1
	}
	if streakCount < switchStreak {
		return none
	}
	streakTarget, streakCount = "", 0
	lastSwitchAt = now
	return &Decision{Switch: true, Target: best, Reason: ReasonBetter}
}

// bestCandidate returns the best usable candidate: enough results and its latest ping succeeded.
func bestCandidate(mode, active, candidates string) (string, []int64) {
	var best string
	var bestH []int64
	for _, g := range strings.Split(candidates, ",") {
		g = strings.TrimSpace(g)
		if g == "" || g == active {
			continue
		}
		h := snapshot(g)
		if len(h) < minCandidateSamples || h[len(h)-1] < 0 {
			continue
		}
		if best == "" || better1(mode, h, bestH) {
			best, bestH = g, h
		}
	}
	return best, bestH
}

// better reports whether c is clearly better than a (≥ 20 %, or ≥ 15 points in Ping Stabil).
func better(mode string, c, a []int64) bool {
	if mode == ModeLowest {
		ca, aa := lastOK(c), lastOK(a)
		if aa < 0 {
			return ca >= 0
		}
		return ca >= 0 && float64(ca)*betterRatio <= float64(aa)
	}
	cs, as := score(c).Score, score(a).Score
	return cs > as && (cs >= as*betterRatio || cs-as >= betterScoreDiff)
}

// better1 reports whether c is at all better than b (used to rank candidates).
func better1(mode string, c, b []int64) bool {
	if mode == ModeLowest {
		return lastOK(c) < lastOK(b)
	}
	return score(c).Score > score(b).Score
}

func lastOK(h []int64) int64 {
	for i := len(h) - 1; i >= 0; i-- {
		if h[i] >= 0 {
			return h[i]
		}
	}
	return -1
}

func failedTail(h []int64, n int) bool {
	if len(h) < n {
		return false
	}
	for _, v := range h[len(h)-n:] {
		if v >= 0 {
			return false
		}
	}
	return true
}

// PickBest chooses the server to connect to (Ping Stabil / Ping Terkecil at connect time): the
// best usable candidate when it ranks above current or current has no usable results, otherwise
// current. No anti-jump streak: nothing is connected yet.
func PickBest(mode, current, candidates string) string {
	if mode != ModeStable && mode != ModeLowest {
		return current
	}
	best, bestH := bestCandidate(mode, current, candidates)
	if best == "" {
		return current
	}
	hc := snapshot(current)
	if len(hc) < minCandidateSamples || hc[len(hc)-1] < 0 || better1(mode, bestH, hc) {
		return best
	}
	return current
}

// Best returns the best usable candidate, "" when none has enough good results.
func Best(mode, candidates string) string {
	best, _ := bestCandidate(mode, "", candidates)
	return best
}

// StillBetter compares again after a fresh result of the candidate: one lucky old ping must not win.
func StillBetter(mode, candidate, active string) bool {
	return better(mode, snapshot(candidate), snapshot(active))
}

// NeedsSamples reports whether a server has too few results to be compared yet.
func NeedsSamples(guid string) bool { return len(snapshot(guid)) < minCandidateSamples }
