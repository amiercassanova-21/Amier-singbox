package libcore

import (
	"encoding/json"
	"fmt"
	"io"
	"net"
	"net/http"
	"net/http/httptest"
	"net/url"
	"strings"
	"testing"
	"time"
)

func TestConnectionsAreListedAndClosed(t *testing.T) {
	release := make(chan struct{})
	web := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, _ *http.Request) {
		_, _ = w.Write([]byte("halo"))
		w.(http.Flusher).Flush()
		<-release
	}))
	defer web.Close()
	defer close(release)
	free, err := net.Listen("tcp", "127.0.0.1:0")
	if err != nil {
		t.Fatal(err)
	}
	port := free.Addr().(*net.TCPAddr).Port
	_ = free.Close()

	b, err := NewSingBoxInstance(fmt.Sprintf(`{"inbounds":[{"type":"mixed","tag":"mixed-in","listen":"127.0.0.1","listen_port":%d}],"outbounds":[{"type":"direct","tag":"proxy"}]}`, port), nil)
	if err != nil {
		t.Fatal(err)
	}
	defer b.Close()
	if err = b.Start(); err != nil {
		t.Fatal(err)
	}
	read := func(closed bool) (list connectionList) {
		if err := json.Unmarshal([]byte(b.Connections(closed)), &list); err != nil {
			t.Fatal(err)
		}
		return
	}
	if list := read(false); list.Total != 0 || list.Connections == nil {
		t.Fatalf("before: %+v", list)
	}

	client := &http.Client{Transport: &http.Transport{Proxy: http.ProxyURL(&url.URL{Scheme: "http", Host: fmt.Sprintf("127.0.0.1:%d", port)})}, Timeout: 10 * time.Second}
	response, err := client.Get(web.URL)
	if err != nil {
		t.Fatal(err)
	}
	defer response.Body.Close()
	if _, err = io.ReadFull(response.Body, make([]byte, 4)); err != nil {
		t.Fatal(err)
	}
	list := read(false)
	if len(list.Connections) != 1 || b.ConnectionCount() != 1 {
		t.Fatalf("open: %+v, count %d", list, b.ConnectionCount())
	}
	open := list.Connections[0]
	if open.Outbound != "proxy" || open.Kind != "direct" || open.Host != "127.0.0.1" || open.Address != strings.TrimPrefix(web.URL, "http://") || open.Down == 0 {
		t.Fatalf("connection: %+v", open)
	}

	b.CloseConnections("bukan-id")
	if b.ConnectionCount() != 1 {
		t.Fatal("an unknown id closed a connection")
	}
	b.CloseConnections(open.ID)
	if b.ConnectionCount() != 0 {
		t.Fatal("the connection is still open")
	}
	if done := read(true); done.Total != 1 || done.Connections[0].ID != open.ID {
		t.Fatalf("closed: %+v", done)
	}
}
