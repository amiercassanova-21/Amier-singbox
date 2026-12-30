package byedpi

import (
	"fmt"
	"strings"
)

type argKind int

const (
	argFlag      argKind = iota // no value
	argValue                    // needs a value
	argInline                   // needs a value: a file path, or text after ":"
	argDropFlag                 // set by the app or useless here
	argDropValue                // the same, with a value
)

type argOption struct {
	long  string
	short byte
	kind  argKind
}

// allowedArgs mirrors options[] in third_party/byedpi/main.c. The app owns the
// listener, and a profile may come from someone else, so options that touch
// files, the listener or the process are dropped or refused.
var allowedArgs = []argOption{
	{"ip", 'i', argDropValue},
	{"port", 'p', argDropValue},
	{"protect-path", 'P', argDropValue},
	{"pidfile", 'w', argDropValue},
	{"cache-file", 'y', argDropValue},
	{"cache-dump", 0, argDropValue}, // not a ByeDPI name, but older versions dropped it
	{"copy", 'B', argDropValue},
	{"debug", 'x', argDropValue},
	{"daemon", 'D', argDropFlag},
	{"help", 'h', argDropFlag},
	{"version", 'v', argDropFlag},
	{"transparent", 'E', argDropFlag},

	{"hosts", 'H', argInline},
	{"ipset", 'j', argInline},
	{"fake-data", 'l', argInline},

	{"no-domain", 'N', argFlag},
	{"no-ipv6", 'X', argFlag},
	{"no-udp", 'U', argFlag},
	{"tfo", 'F', argFlag},
	{"md5sig", 'S', argFlag},
	{"wait-send", 'Z', argFlag},
	{"drop-sack", 'Y', argFlag},

	{"conn-ip", 'I', argValue},
	{"buf-size", 'b', argValue},
	{"max-conn", 'c', argValue},
	{"auto", 'A', argValue},
	{"auto-mode", 'L', argValue},
	{"cache-ttl", 'u', argValue},
	{"cache-merge", '/', argValue},
	{"timeout", 'T', argValue},
	{"proto", 'K', argValue},
	{"pf", 'V', argValue},
	{"round", 'R', argValue},
	{"split", 's', argValue},
	{"disorder", 'd', argValue},
	{"oob", 'o', argValue},
	{"disoob", 'q', argValue},
	{"fake", 'f', argValue},
	{"fake-sni", 'n', argValue},
	{"ttl", 't', argValue},
	{"fake-offset", 'O', argValue},
	{"fake-tls-mod", 'Q', argValue},
	{"oob-data", 'e', argValue},
	{"mod-http", 'M', argValue},
	{"tlsrec", 'r', argValue},
	{"tlsminor", 'm', argValue},
	{"udp-fake", 'a', argValue},
	{"def-ttl", 'g', argValue},
	{"await-int", 'W', argValue},
	{"connect-to", 'C', argValue},
	{"comment", '#', argValue},
}

// sanitizeArgs reads args the way getopt_long does (attached values, bundled
// short flags, "--name=value", abbreviated names) and rewrites what is allowed
// as separate, unabbreviated arguments.
func sanitizeArgs(args []string) ([]string, error) {
	filtered := make([]string, 0, len(args))
	index := 0
	add := func(option *argOption, name, value string, attached bool) error {
		switch option.kind {
		case argFlag, argDropFlag:
			if attached {
				return fmt.Errorf("ByeDPI option %s takes no value", name)
			}
			if option.kind == argFlag {
				filtered = append(filtered, name)
			}
			return nil
		}
		if !attached {
			if index+1 < len(args) {
				index++
				value = args[index]
			} else if option.kind != argDropValue {
				return fmt.Errorf("ByeDPI option %s needs a value", name)
			}
		}
		if option.kind == argDropValue {
			return nil
		}
		if option.kind == argInline && !strings.HasPrefix(value, ":") {
			return fmt.Errorf("ByeDPI option %s cannot read files; write the content after a colon", name)
		}
		filtered = append(filtered, name, value)
		return nil
	}

	for ; index < len(args); index++ {
		arg := args[index]
		if arg == "--" {
			break
		}
		if long, ok := strings.CutPrefix(arg, "--"); ok {
			name, value, attached := strings.Cut(long, "=")
			option := findLongArg(name)
			if option == nil {
				return nil, fmt.Errorf("unknown ByeDPI option --%s", name)
			}
			if err := add(option, "--"+option.long, value, attached); err != nil {
				return nil, err
			}
			continue
		}
		if len(arg) < 2 || arg[0] != '-' {
			continue // getopt_long skips words that are not options
		}
		for position := 1; position < len(arg); position++ {
			option := findShortArg(arg[position])
			if option == nil {
				return nil, fmt.Errorf("unknown ByeDPI option -%c", arg[position])
			}
			if option.kind == argFlag || option.kind == argDropFlag {
				if err := add(option, "-"+string(option.short), "", false); err != nil {
					return nil, err
				}
				continue
			}
			rest := arg[position+1:]
			if err := add(option, "-"+string(option.short), rest, rest != ""); err != nil {
				return nil, err
			}
			break
		}
	}
	return filtered, nil
}

func findShortArg(short byte) *argOption {
	for i := range allowedArgs {
		if allowedArgs[i].short == short {
			return &allowedArgs[i]
		}
	}
	return nil
}

// findLongArg accepts an exact name or an unambiguous prefix of one.
func findLongArg(name string) *argOption {
	var found *argOption
	for i := range allowedArgs {
		option := &allowedArgs[i]
		if option.long == name {
			return option
		}
		if name != "" && strings.HasPrefix(option.long, name) {
			if found != nil {
				return nil
			}
			found = option
		}
	}
	return found
}
