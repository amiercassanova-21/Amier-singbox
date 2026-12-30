package masterdnsvpn

import (
	"os"
	"path/filepath"
	"strings"
	"testing"
)

func TestDefaultProfileDirStaysInTemp(t *testing.T) {
	seen := map[string]string{}
	for _, tag := range []string{"proxy", "../../files/x", "/etc", "a/b", "..", ""} {
		dir := defaultProfileDir(tag)
		if filepath.Dir(dir) != filepath.Clean(os.TempDir()) || !strings.HasPrefix(filepath.Base(dir), "masterdnsvpn-") {
			t.Errorf("%q -> %q", tag, dir)
		}
		if other, ok := seen[dir]; ok {
			t.Errorf("%q and %q share %q", tag, other, dir)
		}
		seen[dir] = tag
	}
}
