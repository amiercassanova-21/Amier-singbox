package libcore

import (
	"context"
	"io"
	"log"
	"net/http"
	"os"
	"sync"
	"time"
)

type coreLogWriterType struct {
	mu       sync.Mutex
	file     *os.File
	maxBytes int64
	disabled bool
}

var coreLogWriter = &coreLogWriterType{}

func setupCoreLog(maxBytes int, path string, disable bool, truncateOnStart bool) {
	coreLogWriter.mu.Lock()
	defer coreLogWriter.mu.Unlock()

	if coreLogWriter.file != nil {
		_ = coreLogWriter.file.Close()
		coreLogWriter.file = nil
	}
	coreLogWriter.maxBytes = int64(maxBytes)
	coreLogWriter.disabled = disable

	if disable {
		log.SetOutput(io.Discard)
		return
	}

	flags := os.O_CREATE | os.O_WRONLY | os.O_APPEND
	if truncateOnStart {
		flags = os.O_CREATE | os.O_WRONLY | os.O_TRUNC
	}
	f, err := os.OpenFile(path, flags, 0644)
	if err != nil {
		return
	}
	coreLogWriter.file = f
	log.SetFlags(log.LstdFlags)
	log.SetOutput(coreLogWriter)
}

func (w *coreLogWriterType) Write(p []byte) (int, error) {
	w.mu.Lock()
	defer w.mu.Unlock()

	if w.disabled || w.file == nil {
		return len(p), nil
	}
	if w.maxBytes > 0 {
		if st, err := w.file.Stat(); err == nil && st.Size()+int64(len(p)) > w.maxBytes {
			_ = w.file.Truncate(0)
			_, _ = w.file.Seek(0, io.SeekStart)
		}
	}
	return w.file.Write(p)
}

func (w *coreLogWriterType) Truncate() {
	w.mu.Lock()
	defer w.mu.Unlock()

	if w.file != nil {
		_ = w.file.Truncate(0)
		_, _ = w.file.Seek(0, io.SeekStart)
	}
}

func httpUrlTest(client *http.Client, link string, timeoutMs int32) (int32, error) {
	if link == "" {
		link = "https://www.gstatic.com/generate_204"
	}
	if timeoutMs <= 0 {
		timeoutMs = 5000
	}
	ctx, cancel := context.WithTimeout(context.Background(), time.Duration(timeoutMs)*time.Millisecond)
	defer cancel()

	req, err := http.NewRequestWithContext(ctx, http.MethodGet, link, nil)
	if err != nil {
		return 0, err
	}
	start := time.Now()
	resp, err := client.Do(req)
	if err != nil {
		return 0, err
	}
	defer resp.Body.Close()
	_, _ = io.Copy(io.Discard, io.LimitReader(resp.Body, 4096))
	elapsed := int32(time.Since(start).Milliseconds())
	if elapsed < 1 {
		elapsed = 1
	}
	return elapsed, nil
}
