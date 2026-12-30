package libcore

import (
	"errors"
	"io"
	"sync/atomic"
	"time"
)

var errHTTPTimeout = errors.New("http: timed out")

// httpIdleTimeout is how long a download may stay without a single new byte.
const httpIdleTimeout = 60 * time.Second

// idleBody cancels its request when no data arrives for the given time, and on Close.
type idleBody struct {
	io.ReadCloser
	cancel  func()
	timeout time.Duration
	timer   *time.Timer
	expired atomic.Bool
}

func newIdleBody(body io.ReadCloser, cancel func(), timeout time.Duration) *idleBody {
	b := &idleBody{ReadCloser: body, cancel: cancel, timeout: timeout}
	b.timer = time.AfterFunc(timeout, func() {
		b.expired.Store(true)
		cancel()
	})
	return b
}

func (b *idleBody) Read(p []byte) (int, error) {
	n, err := b.ReadCloser.Read(p)
	if err != nil {
		b.timer.Stop()
		if b.expired.Load() && err != io.EOF {
			err = errHTTPTimeout
		}
		return n, err
	}
	b.timer.Reset(b.timeout)
	return n, nil
}

func (b *idleBody) Close() error {
	b.timer.Stop()
	err := b.ReadCloser.Close()
	b.cancel()
	return err
}
