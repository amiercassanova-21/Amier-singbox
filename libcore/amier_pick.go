package libcore

import (
	"libcore/internal/amiercore"
	"libcore/plugin/autopick"
)

// pickHost passes the results of Best Ping, Ping Stabil and Load Balance to the app.
type pickHost struct{ NB4AInterface }

var _ autopick.Host = pickHost{}

func (h pickHost) ScreenOn() bool { return h.Pick_IsScreenOn() }

func (h pickHost) OnPing(id string, history string, score int32, label string) {
	h.Pick_OnPing(id, history, score, label)
}

func (h pickHost) OnActive(ids string, reason string) { h.Pick_OnActive(ids, reason) }

// TestPingNow measures the servers of the automatic mode at once (the screen was turned on).
func TestPingNow() { autopick.TestNow() }

// RecordPing gives a manual result (ms, or negative when it failed) to the running automatic mode.
func RecordPing(id string, ms int32) { autopick.RecordPing(id, int64(ms)) }

// TakePingUsage returns the estimated bytes used by automatic tests since the last call.
func TakePingUsage() int64 { return autopick.TakeProbeUsage() }

// PingRecord is a stored ping history with its Ping Stabil summary.
type PingRecord struct {
	History string
	Score   int32
	Label   string
}

// AppendPing adds one result (ms, or negative when it failed) to a stored history.
func AppendPing(history string, ms int32) *PingRecord {
	next, stat := amiercore.Append(history, int64(ms))
	return &PingRecord{History: next, Score: int32(stat.Score), Label: stat.Label}
}
