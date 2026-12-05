package libcore

import (
	"os"

	"github.com/sagernet/sing-box/adapter"
)

func connectionOwner(uid int32, name string) *adapter.ConnectionOwner {
	owner := &adapter.ConnectionOwner{UserId: uid}
	if name != "" {
		owner.PackageNames = []string{name}
	}
	return owner
}

func (s *platformStub) UsePlatformAutoRedirect() bool { return false }

func (s *platformStub) CreateAutoRedirect(options adapter.AutoRedirectOptions) (adapter.AutoRedirectSession, error) {
	return nil, os.ErrInvalid
}

func (p *platformLocalDNSTransport) Start(stage adapter.StartStage, scope *adapter.Scope) error {
	return nil
}
