package amiercore

import "testing"

func fill(guid string, v ...int64) {
	Forget(guid)
	for _, x := range v {
		Record(guid, x)
	}
}

func TestHistoryKeepsNewest30(t *testing.T) {
	Reset()
	for i := int64(0); i < 40; i++ {
		Record("a", i)
	}
	h := decode(History("a"))
	if len(h) != HistorySize || h[0] != 10 || h[29] != 39 {
		t.Fatalf("got %v", h)
	}
}

func TestRecordNormalisesFailuresAndIgnoresEmptyGuid(t *testing.T) {
	Reset()
	Record("", 50)
	Record("a", -7)
	if History("") != "" || History("a") != "-1" {
		t.Fatalf("got %q %q", History(""), History("a"))
	}
}

func TestRestoreRoundTripAndBadInput(t *testing.T) {
	Reset()
	fill("a", 80, -1, 95)
	Restore("b", History("a"))
	if History("b") != "80,-1,95" {
		t.Fatalf("got %q", History("b"))
	}
	Restore("c", "12, x,,-5,40")
	if History("c") != "12,-1,40" {
		t.Fatalf("got %q", History("c"))
	}
	Restore("c", "")
	if History("c") != "" {
		t.Fatal("empty restore should clear")
	}
}

func TestUnknownBelowMinSamples(t *testing.T) {
	fill("a", 50, 52, 51, 49)
	if s := Score("a"); s.Label != LabelUnknown || s.Median != 50 {
		t.Fatalf("got %+v", s)
	}
}

func TestNoHistory(t *testing.T) {
	Reset()
	s := Score("none")
	if s.Samples != 0 || s.Median != -1 || s.Score != 0 || s.Label != LabelUnknown {
		t.Fatalf("got %+v", s)
	}
}

func TestSteadyLowPingIsStable(t *testing.T) {
	fill("a", 60, 62, 61, 59, 60, 63, 61, 60)
	s := Score("a")
	if s.Label != LabelStable || s.Fails != 0 || s.Spikes != 0 {
		t.Fatalf("got %+v", s)
	}
}

func TestSpikyServerScoresBelowSteadyOne(t *testing.T) {
	fill("steady", 120, 125, 118, 122, 121, 119, 124, 120)
	fill("spiky", 60, 400, 65, 380, 62, 70, 450, 61)
	a, b := Score("steady"), Score("spiky")
	if b.Spikes == 0 || b.Score >= a.Score || b.Label == LabelStable {
		t.Fatalf("steady %+v spiky %+v", a, b)
	}
}

func TestFailuresMakeShaky(t *testing.T) {
	fill("a", 60, -1, 62, -1, 61, -1, 60, -1)
	if s := Score("a"); s.Label != LabelShaky || s.Fails != 4 {
		t.Fatalf("got %+v", s)
	}
}

func TestAllFailed(t *testing.T) {
	fill("a", -1, -1, -1, -1, -1)
	s := Score("a")
	if s.Median != -1 || s.Score != 0 || s.Label != LabelShaky {
		t.Fatalf("got %+v", s)
	}
}

func TestMedianEven(t *testing.T) {
	if m := median([]int64{10, 40, 20, 30}); m != 25 {
		t.Fatalf("got %d", m)
	}
}

func TestOneFailInTenIsNotStable(t *testing.T) {
	fill("a", 60, 61, 62, -1, 60, 61, 59, 60, 62, 61)
	if s := Score("a"); s.Label == LabelStable {
		t.Fatalf("got %+v", s)
	}
}

func TestRareFailStaysStable(t *testing.T) {
	fill("a", 60, 61, 62, 60, 61, 59, 60, 62, 61, 60, 61, 60, 62, 61, 60, 59, 61, 60, 62, -1)
	if s := Score("a"); s.Label != LabelStable {
		t.Fatalf("got %+v", s)
	}
}

func TestAppendKeepsMemoryUntouched(t *testing.T) {
	Reset()
	h, stat := Append("60,60,60,60", 60)
	if h != "60,60,60,60,60" || stat.Label != LabelStable || History("") != "" {
		t.Fatalf("got %q %+v", h, stat)
	}
	if h, _ := Append("", -9); h != "-1" {
		t.Fatalf("got %q", h)
	}
}
