package masterdnsvpn

import (
	"crypto/sha256"
	"encoding/hex"
	"os"
	"path/filepath"
)

// The tag is a profile name and may hold "../", so only its hash reaches the path.
func defaultProfileDir(tag string) string {
	sum := sha256.Sum256([]byte(tag))
	return filepath.Join(os.TempDir(), "masterdnsvpn-"+hex.EncodeToString(sum[:8]))
}
