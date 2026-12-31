package libcore

import "testing"

// The interface monitor of the app is a stub, and sing-box pauses the network while the monitor
// knows no interface. Everything that waits for the network would then sleep forever: the ping
// tests of plugin/autopick, WireGuard and AmneziaWG.
func TestNetworkIsAwakeAfterStart(t *testing.T) {
	b, err := NewSingBoxInstance(`{"outbounds":[{"type":"direct","tag":"proxy"}]}`, nil)
	if err != nil {
		t.Fatal(err)
	}
	defer b.Close()
	if err = b.Start(); err != nil {
		t.Fatal(err)
	}
	if b.pauseManager == nil {
		t.Fatal("no pause manager")
	}
	if b.pauseManager.IsNetworkPaused() {
		t.Fatal("the network is paused although the VPN runs")
	}
}
