package libcore

import (
	"context"
	"time"

	"libcore/internal/device"

	"github.com/sagernet/sing-box/adapter"
	"github.com/sagernet/sing/service"
)

// DnsAnswers asks one DNS server now, past the cache. An unknown tag counts as answering: there is
// nothing to warn about.
func (b *BoxInstance) DnsAnswers(tag string) (answers bool) {
	defer device.DeferPanicToError("box.DnsAnswers", func(error) { answers = true })
	transport, loaded := service.FromContext[adapter.DNSTransportManager](b.ctx).Transport(tag)
	if !loaded {
		return true
	}
	ctx, cancel := context.WithTimeout(b.ctx, 3*time.Second)
	defer cancel()
	addresses, err := service.FromContext[adapter.DNSRouter](b.ctx).Lookup(ctx, "www.gstatic.com", adapter.DNSQueryOptions{
		Transport:              transport,
		DisableCache:           true,
		DisableOptimisticCache: true,
	})
	return err == nil && len(addresses) > 0
}
