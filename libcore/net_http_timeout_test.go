package libcore

import (
	"context"
	"io"
	"strings"
	"testing"
	"time"
)

type stalledBody struct{ ctx context.Context }

func (s stalledBody) Read([]byte) (int, error) { <-s.ctx.Done(); return 0, s.ctx.Err() }
func (s stalledBody) Close() error             { return nil }

func TestIdleBodyStopsStalledDownload(t *testing.T) {
	ctx, cancel := context.WithCancel(context.Background())
	body := newIdleBody(stalledBody{ctx}, cancel, 50*time.Millisecond)
	_, err := io.ReadAll(body)
	if err != errHTTPTimeout {
		t.Fatalf("err = %v, want %v", err, errHTTPTimeout)
	}
}

func TestIdleBodyReadsAll(t *testing.T) {
	cancelled := false
	body := newIdleBody(io.NopCloser(strings.NewReader("amier")), func() { cancelled = true }, time.Second)
	content, err := io.ReadAll(body)
	if err != nil || string(content) != "amier" {
		t.Fatalf("%q, %v", content, err)
	}
	if cancelled {
		t.Fatal("cancelled before Close")
	}
	_ = body.Close()
	if !cancelled {
		t.Fatal("Close must release the request")
	}
}
