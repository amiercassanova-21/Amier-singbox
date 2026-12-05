//go:build !linux

package libcore

import (
	"os"

	"github.com/sagernet/sing-box/adapter"
)

func (w *boxPlatformInterfaceWrapper) CreateAutoRedirect(options adapter.AutoRedirectOptions) (adapter.AutoRedirectSession, error) {
	return nil, os.ErrInvalid
}

func NewAutoRedirectService(options []byte, handler AutoRedirectHandler) (AutoRedirectSession, error) {
	return nil, os.ErrInvalid
}
