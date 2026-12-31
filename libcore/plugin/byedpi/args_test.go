package byedpi

import (
	"reflect"
	"strings"
	"testing"
)

func TestSanitizeArgsDropsEmbeddedControlAndDebugArgs(t *testing.T) {
	args := []string{
		"--ip", "0.0.0.0",
		"--port", "1080",
		"--protect-path", "/tmp/protect",
		"-D",
		"-x", "2",
		"--debug", "1",
		"--split", "1",
		"--disorder", "3",
		"--tlsrec", "1+s",
	}
	want := []string{
		"--split", "1",
		"--disorder", "3",
		"--tlsrec", "1+s",
	}

	got, err := sanitizeArgs(args)
	if err != nil {
		t.Fatal(err)
	}
	if !reflect.DeepEqual(got, want) {
		t.Fatalf("sanitizeArgs() = %#v, want %#v", got, want)
	}
}

func TestSanitizeArgs(t *testing.T) {
	for _, test := range []struct{ name, in, want string }{
		{"long value with equals", "--port=1080 --split=1", "--split 1"},
		{"value attached to a short flag", "-p1080 -x2 -s1+s -At,r -f-1", "-s 1+s -A t,r -f -1"},
		{"value starting with a dash", "-f -1 -s 1", "-f -1 -s 1"},
		{"bundled short flags", "-DNXp1080 -FYs1", "-N -X -F -Y -s 1"},
		{"abbreviated long names", "--prote /tmp/x --spl 1 --cache-f /tmp/c", "--split 1"},
		{"exact name wins over a longer one", "--fake -1 --auto torst", "--fake -1 --auto torst"},
		{"cache file", "-y /tmp/c --cache-file /tmp/c --cache-file=/tmp/c -s1", "-s 1"},
		{"cache-dump, dropped by older versions", "--cache-dump /tmp/c -s1", "-s 1"},
		{"pidfile, transparent and copy", "-w/tmp/p --pidfile=/tmp/p -E --transparent -B1 -s1", "-s 1"},
		{"inline lists", "-H :a.com --hosts=:b.com -j :1.1.1.1 -l:abc", "-H :a.com --hosts :b.com -j :1.1.1.1 -l :abc"},
		{"words that are not flags", "ciadpi -s1 stray -d3", "-s 1 -d 3"},
		{"everything after a double dash", "-s1 -- -p 1080", "-s 1"},
		{"control flag missing its value", "-s1 -p", "-s 1"},
		{"comment and cache prefix", "-# note -/24", "-# note -/ 24"},
	} {
		t.Run(test.name, func(t *testing.T) {
			got, err := sanitizeArgs(strings.Fields(test.in))
			if err != nil {
				t.Fatal(err)
			}
			if !reflect.DeepEqual(got, strings.Fields(test.want)) {
				t.Fatalf("got %q, want %q", got, test.want)
			}
		})
	}
}

func TestSanitizeArgsRejects(t *testing.T) {
	for _, in := range []string{
		"-H /data/hosts.txt", "--hosts=/data/hosts.txt", "-j/data/ip.txt", "--fake-data /data/f",
		"--unknown", "-s1 -k", "--c 1", "--no-udp=1", "-s",
	} {
		if got, err := sanitizeArgs(strings.Fields(in)); err == nil {
			t.Errorf("%q accepted as %q", in, got)
		}
	}
}
