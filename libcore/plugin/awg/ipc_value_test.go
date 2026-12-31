package awg

import (
	"strings"
	"testing"
)

func TestValidateIpcValue(t *testing.T) {
	for _, value := range []string{"", "5-10", "<b 0xf6ab3267fa><c><t>"} {
		if err := validateIpcValue("i1", value); err != nil {
			t.Errorf("%q rejected: %v", value, err)
		}
	}
	for _, value := range []string{"1\nprivate_key=00", "1\r", "1\x00"} {
		err := validateIpcValue("i1", value)
		if err == nil {
			t.Errorf("%q accepted", value)
		} else if strings.Contains(err.Error(), "private_key") {
			t.Errorf("error repeats the value: %v", err)
		}
	}
}
