package amiercore

import "sort"

// Labels returned in Stat.Label.
const (
	LabelUnknown = "unknown" // fewer than MinSamples results
	LabelStable  = "stable"
	LabelFair    = "fair"
	LabelShaky   = "shaky"
)

// MinSamples is how many results a server needs before it gets a label.
const MinSamples = 5

// Stat is the Ping Stabil summary of one server's recent results.
type Stat struct {
	Samples int64   // results in the history
	Fails   int64   // failed pings among them
	Median  int64   // median delay of successful pings, ms (-1 when none succeeded)
	Jitter  int64   // mean change between consecutive successful pings, ms
	Spikes  int64   // successful pings above 1.5× the median (and at least 50 ms over it)
	Score   float64 // 0..100, higher is better (0 when nothing succeeded)
	Label   string  // LabelUnknown, LabelStable, LabelFair or LabelShaky
}

// Score summarises a server's history.
func Score(guid string) *Stat { return score(snapshot(guid)) }

// Append adds one result to a stored history and summarises it, without touching the memory.
func Append(history string, delayMs int64) (string, *Stat) {
	if delayMs < 0 {
		delayMs = -1
	}
	h := append(decode(history), delayMs)
	if len(h) > HistorySize {
		h = h[len(h)-HistorySize:]
	}
	return encode(h), score(h)
}

func score(h []int64) *Stat {
	st := &Stat{Samples: int64(len(h)), Median: -1, Label: LabelUnknown}
	var ok []int64
	for _, v := range h {
		if v < 0 {
			st.Fails++
		} else {
			ok = append(ok, v)
		}
	}
	if len(ok) > 0 {
		st.Median = median(ok)
		var diff int64
		for i := 1; i < len(ok); i++ {
			d := ok[i] - ok[i-1]
			if d < 0 {
				d = -d
			}
			diff += d
		}
		if len(ok) > 1 {
			st.Jitter = diff / int64(len(ok)-1)
		}
		for _, v := range ok {
			if 2*v > 3*st.Median && v-st.Median >= 50 {
				st.Spikes++
			}
		}
		n := float64(len(h))
		failRate := float64(st.Fails) / n
		st.Score = 100 -
			capAt(float64(st.Median)/25, 40) - // 1000 ms costs the full 40
			capAt(float64(st.Jitter)/8, 25) - // 200 ms jitter costs the full 25
			capAt(float64(st.Spikes)/n*60, 15) -
			capAt(failRate*300, 60) // 10 % failures costs 30, 20 % or more the full 60
		if st.Score < 0 {
			st.Score = 0
		}
	}
	if st.Samples < MinSamples {
		return st
	}
	switch {
	case st.Score >= 75:
		st.Label = LabelStable
	case st.Score >= 50:
		st.Label = LabelFair
	default:
		st.Label = LabelShaky
	}
	return st
}

func median(v []int64) int64 {
	s := append([]int64(nil), v...)
	sort.Slice(s, func(i, j int) bool { return s[i] < s[j] })
	m := len(s) / 2
	if len(s)%2 == 1 {
		return s[m]
	}
	return (s[m-1] + s[m]) / 2
}

func capAt(v, max float64) float64 {
	if v > max {
		return max
	}
	return v
}
