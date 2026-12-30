package libcore

import (
	"libcore/internal/device"
	"libcore/internal/masterdnsvpnbridge"
	"libcore/plugin/autopick"
	"os"
	"path/filepath"
	"runtime"
	"runtime/debug"
	"strings"
	_ "unsafe"

	"log"

	"github.com/sagernet/sing-box/nekoutils"
	"github.com/sagernet/sing-box/option"
)

func init() {
	debug.SetTraceback("all")
	debug.SetPanicOnFault(true)
}

//go:linkname resourcePaths github.com/sagernet/sing-box/constant.resourcePaths
var resourcePaths []string

func NekoLogPrintln(s string) {
	log.Println(s)
}

func NekoLogClear() {
	resetCoreLogEntries()
	coreLogWriter.Truncate()
}

func ForceGc() {
	go debug.FreeOSMemory()
}

func InitCore(process, cachePath, internalAssets, externalAssets string,
	maxLogSizeKb int32, logEnable bool, debugMode bool,
	if1 NB4AInterface, if2 BoxPlatformInterface, if3 LocalDNSTransport,
) {
	defer device.DeferPanicToError("InitCore", func(err error) { log.Println(err) })
	isBgProcess = strings.HasSuffix(process, ":bg")

	intfNB4A = if1
	autopick.SetHost(pickHost{if1})
	intfBox = if2
	useProcfs = intfBox.UseProcFS()
	gLocalDNSTransport = newPlatformTransport(if3, "", option.LocalDNSServerOptions{})

	// Working dir
	tmp := filepath.Join(cachePath, "../no_backup")
	os.MkdirAll(tmp, 0755)
	os.Chdir(tmp)

	// sing-box fs
	resourcePaths = append(resourcePaths, externalAssets)
	externalAssetsPath = externalAssets
	internalAssetsPath = internalAssets

	// Set up log
	if maxLogSizeKb < 50 {
		maxLogSizeKb = 50
	}
	setupCoreLog(int(maxLogSizeKb)*1024, filepath.Join(cachePath, "neko.log"), !logEnable, isBgProcess)

	if debugMode {
		runtime.SetMutexProfileFraction(1)
		runtime.SetBlockProfileRate(1)
	}

	// nekoutils & plugin bridges
	nekoutils.Selector_OnProxySelected = intfNB4A.Selector_OnProxySelected
	masterdnsvpnbridge.SetReporter(intfNB4A.MasterDnsVPN_OnResolverProgress)
	masterdnsvpnbridge.SetFailureReporter(intfNB4A.MasterDnsVPN_OnFailure)

	// Set up some component
	go func() {
		defer device.DeferPanicToError("InitCore-go", func(err error) { log.Println(err) })
		// certs
		pem, err := os.ReadFile(externalAssetsPath + "ca.pem")
		if err == nil {
			updateRootCACerts(pem)
		}

		// bg
		if isBgProcess {
			extractAssets()
		}
	}()
}
