package libcore

var intfBox BoxPlatformInterface
var intfNB4A NB4AInterface

var useProcfs bool
var isBgProcess bool

type NB4AInterface interface {
	UseOfficialAssets() bool
	Hotspot_IsSourceAllowed(source string) bool
	Pick_IsScreenOn() bool
	Pick_OnPing(id string, history string, score int32, label string)
	Pick_OnActive(ids string, reason string)
	Selector_OnProxySelected(selectorTag string, tag string)
	MasterDnsVPN_OnResolverProgress(found int32, total int32, ready bool)
	MasterDnsVPN_OnFailure(noWorkingDNS bool, message string)
}

type AutoRedirectHandler interface {
	WriteLog(level int32, message string)
	JudgeFlowFileDescriptor() (int32, error)
	RedirectListenerFileDescriptor() (int32, error)
	RouteAddressSetFileDescriptor() (int32, error)
}

type AutoRedirectSession interface {
	Close() error
	UpdateRouteAddressSet() error
}

type BoxPlatformInterface interface {
	AutoDetectInterfaceControl(fd int32) error
	OpenTun(singTunOptionsJson, tunPlatformOptionsJson string) (int, error)
	UseProcFS() bool
	FindConnectionOwner(ipProtocol int32, sourceAddress string, sourcePort int32, destinationAddress string, destinationPort int32) (int32, error)
	PackageNameByUid(uid int32) (string, error)
	UIDByPackageName(packageName string) (int32, error)
	WIFIState() string
	UsePlatformAutoRedirect() bool
	CreateAutoRedirect(options []byte, handler AutoRedirectHandler) (AutoRedirectSession, error)
}
