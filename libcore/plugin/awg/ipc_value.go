package awg

import (
	"errors"
	"strings"
)

// The IPC config is one "key=value" per line, so a value holding a line break
// would add settings of its own.
func validateIpcValue(name string, value string) error {
	if strings.ContainsAny(value, "\r\n\x00") {
		return errors.New(name + " must be a single line")
	}
	return nil
}
