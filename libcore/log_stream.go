package libcore

import (
	"strings"
	"sync"

	sblog "github.com/sagernet/sing-box/log"
	"github.com/sagernet/sing/common/observable"
)

const defaultLogMaxLines = 3000

type logRing struct {
	entries  []*sblog.Entry
	maxLines int
	start    int
}

func (r *logRing) push(entry *sblog.Entry) {
	if r.maxLines <= 0 {
		return
	}
	if len(r.entries) < r.maxLines {
		r.entries = append(r.entries, entry)
		return
	}
	r.entries[r.start] = entry
	r.start++
	if r.start == len(r.entries) {
		r.start = 0
	}
}

func (r *logRing) array() []*sblog.Entry {
	result := make([]*sblog.Entry, 0, len(r.entries))
	result = append(result, r.entries[r.start:]...)
	result = append(result, r.entries[:r.start]...)
	return result
}

func (r *logRing) reset() {
	clear(r.entries)
	r.entries = r.entries[:0]
	r.start = 0
}

var (
	coreLogAccess     sync.RWMutex
	coreLogLines      = logRing{maxLines: defaultLogMaxLines}
	coreLogSubscriber = observable.NewSubscriber[*sblog.Entry](256)
	coreLogObserver   = observable.NewObserver[*sblog.Entry](coreLogSubscriber, 64)
)

func SetLogMaxLines(maxLines int32) {
	if maxLines < 64 {
		maxLines = 64
	}
	coreLogAccess.Lock()
	defer coreLogAccess.Unlock()
	if int(maxLines) == coreLogLines.maxLines {
		return
	}
	saved := coreLogLines.array()
	coreLogLines = logRing{maxLines: int(maxLines)}
	if len(saved) > int(maxLines) {
		saved = saved[len(saved)-int(maxLines):]
	}
	for _, entry := range saved {
		coreLogLines.push(entry)
	}
}

func pushCoreLogEntry(level uint8, message string) {
	trimmed := strings.TrimRight(message, "\r\n")
	if trimmed == "" {
		return
	}
	item := &sblog.Entry{
		Level:   sblog.Level(level),
		Message: trimmed,
	}
	coreLogAccess.Lock()
	coreLogLines.push(item)
	coreLogAccess.Unlock()
	coreLogSubscriber.Emit(item)
}

func resetCoreLogEntries() {
	coreLogAccess.Lock()
	coreLogLines.reset()
	coreLogAccess.Unlock()
	coreLogSubscriber.Emit(nil)
}

type LogBatch struct {
	entries []*sblog.Entry
}

func (b *LogBatch) Len() int32 {
	if b == nil {
		return 0
	}
	return int32(len(b.entries))
}

func (b *LogBatch) Level(index int32) int32 {
	if b == nil || index < 0 || int(index) >= len(b.entries) {
		return int32(sblog.LevelInfo)
	}
	return int32(b.entries[index].Level)
}

func (b *LogBatch) Message(index int32) string {
	if b == nil || index < 0 || int(index) >= len(b.entries) {
		return ""
	}
	return b.entries[index].Message
}

type LogStreamListener interface {
	OnLogs(reset bool, batch *LogBatch)
}

type LogStreamSubscription struct {
	closeOnce sync.Once
	done      chan struct{}
}

func (s *LogStreamSubscription) Close() {
	if s == nil {
		return
	}
	s.closeOnce.Do(func() {
		close(s.done)
	})
}

func SavedLogs() *LogBatch {
	coreLogAccess.RLock()
	saved := coreLogLines.array()
	coreLogAccess.RUnlock()
	return &LogBatch{entries: saved}
}

func SubscribeLogs(listener LogStreamListener) *LogStreamSubscription {
	if listener == nil {
		return nil
	}
	coreLogAccess.Lock()
	saved := coreLogLines.array()
	subscription, obsDone, err := coreLogObserver.Subscribe()
	coreLogAccess.Unlock()
	if err != nil {
		return nil
	}
	sub := &LogStreamSubscription{
		done: make(chan struct{}),
	}
	go func() {
		defer coreLogObserver.UnSubscribe(subscription)
		listener.OnLogs(true, &LogBatch{entries: saved})
		for {
			select {
			case <-sub.done:
				return
			case <-obsDone:
				return
			case message := <-subscription:
				var reset bool
				var batch []*sblog.Entry
				if message == nil {
					reset = true
				} else {
					batch = append(batch, message)
				}
			fetch:
				for {
					select {
					case message = <-subscription:
						if message == nil {
							batch = nil
							reset = true
						} else {
							batch = append(batch, message)
						}
					default:
						break fetch
					}
				}
				listener.OnLogs(reset, &LogBatch{entries: batch})
			}
		}
	}()
	return sub
}
