package libcore

import (
	"context"
	"errors"
	"net/netip"
	"os"
	"path/filepath"
	"slices"
	"strings"
	"sync"

	"github.com/sagernet/sing-box/adapter"
	"github.com/sagernet/sing-box/common/srs"
	"github.com/sagernet/sing-box/option"
	R "github.com/sagernet/sing-box/route/rule"
	M "github.com/sagernet/sing/common/metadata"
)

var errRuleSetMatchCancelled = errors.New("rule set match cancelled")

type RuleSetMatchResult struct {
	entries []string
}

func (r *RuleSetMatchResult) Count() int {
	if r == nil {
		return 0
	}
	return len(r.entries)
}

func (r *RuleSetMatchResult) Get(index int) string {
	if r == nil || index < 0 || index >= len(r.entries) {
		return ""
	}
	return r.entries[index]
}

type RuleSetMatchSession struct {
	ctx       context.Context
	cancel    context.CancelCauseFunc
	closeOnce sync.Once
	runOnce   sync.Once
	run       func(context.Context, string) ([]string, error)
	result    *RuleSetMatchResult
	err       error
}

func NewRuleSetMatchSession() *RuleSetMatchSession {
	ctx, cancel := context.WithCancelCause(context.Background())
	session := &RuleSetMatchSession{
		ctx:    ctx,
		cancel: cancel,
	}
	session.run = func(ctx context.Context, keyword string) ([]string, error) {
		return matchRuleSetDirs(
			ctx,
			[]string{
				filepath.Join(externalAssetsPath, customGeoDirName),
				filepath.Join(externalAssetsPath, geoDirName),
			},
			keyword,
		)
	}
	return session
}

func (s *RuleSetMatchSession) Run(keyword string) (*RuleSetMatchResult, error) {
	if s == nil {
		return nil, errors.New("nil rule set match session")
	}
	s.runOnce.Do(func() {
		entries, err := s.run(s.ctx, keyword)
		s.result = &RuleSetMatchResult{entries: entries}
		s.err = err
	})
	if s.result == nil {
		s.result = &RuleSetMatchResult{}
	}
	return s.result, s.err
}

func (s *RuleSetMatchSession) Close() {
	if s == nil {
		return
	}
	s.closeOnce.Do(func() {
		s.cancel(errRuleSetMatchCancelled)
	})
}

func matchRuleSetDirs(ctx context.Context, dirs []string, keyword string) ([]string, error) {
	keyword = strings.TrimSpace(keyword)
	if keyword == "" {
		return nil, errors.New("destination address is empty")
	}

	var metadata adapter.InboundContext
	var wantPrefix string
	if address, err := netip.ParseAddr(keyword); err == nil {
		metadata.Destination = M.SocksaddrFrom(address.Unmap(), 0)
		wantPrefix = "geoip-"
	} else {
		metadata.Domain = strings.TrimSuffix(strings.ToLower(keyword), ".")
		wantPrefix = "geosite-"
	}

	seen := make(map[string]struct{})
	var result []string

	for idx, dir := range dirs {
		isCustomDir := idx == 0
		entries, err := os.ReadDir(dir)
		if os.IsNotExist(err) {
			continue
		}
		if err != nil {
			return nil, err
		}

		for _, entry := range entries {
			if err := context.Cause(ctx); err != nil {
				return nil, err
			}
			if entry.IsDir() {
				continue
			}
			name := entry.Name()
			if !strings.HasSuffix(name, ".srs") {
				continue
			}

			var label string
			switch {
			case strings.HasPrefix(name, "geoip-"):
				if wantPrefix != "geoip-" {
					continue
				}
				label = "geoip:" + strings.TrimSuffix(strings.TrimPrefix(name, "geoip-"), ".srs")
			case strings.HasPrefix(name, "geosite-"):
				if wantPrefix != "geosite-" {
					continue
				}
				label = "geosite:" + strings.TrimSuffix(strings.TrimPrefix(name, "geosite-"), ".srs")
			case isCustomDir:
				label = "rule-set:" + strings.TrimSuffix(name, ".srs")
			default:
				continue
			}

			if _, exists := seen[label]; exists {
				continue
			}
			if srsFileMatches(ctx, filepath.Join(dir, name), &metadata) {
				seen[label] = struct{}{}
				result = append(result, label)
			}
		}
	}
	slices.Sort(result)
	return result, nil
}

func srsFileMatches(ctx context.Context, path string, metadata *adapter.InboundContext) bool {
	file, err := os.Open(path)
	if err != nil {
		return false
	}
	defer file.Close()

	ruleSet, err := srs.Read(file, false)
	if err != nil {
		return false
	}
	plainRuleSet, err := ruleSet.Upgrade()
	if err != nil {
		return false
	}
	return slices.ContainsFunc(plainRuleSet.Rules, func(ruleOptions option.HeadlessRule) bool {
		rule, err := R.NewHeadlessRule(ctx, ruleOptions)
		if err != nil {
			return false
		}
		metadata.ResetRuleMatchCache()
		return rule.Match(metadata)
	})
}
