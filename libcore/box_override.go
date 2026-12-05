package libcore

import (
	"github.com/sagernet/sing-box/option"
)

// OverrideOptions are applied on top of the parsed config at instance creation,
// mirroring sing-box daemon.OverrideOptions.
type OverrideOptions struct {
	AutoRedirect bool
}

func (o *OverrideOptions) apply(options *option.Options) {
	if o == nil {
		return
	}
	for _, inbound := range options.Inbounds {
		if tunInboundOptions, isTUN := inbound.Options.(*option.TunInboundOptions); isTUN {
			tunInboundOptions.AutoRedirect = o.AutoRedirect && tunInboundOptions.AutoRoute
			break
		}
	}
}
