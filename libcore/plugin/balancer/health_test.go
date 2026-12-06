package balancer

import "testing"

func TestPickHealthy(t *testing.T) {
	bad := map[int]bool{}
	isBad := func(i int) bool { return bad[i] }
	if got := pickHealthy(1, 3, isBad); got != 1 {
		t.Fatalf("semua sehat: want 1 got %d", got)
	}
	bad[1] = true
	if got := pickHealthy(1, 3, isBad); got != 2 {
		t.Fatalf("lewati yang gagal: want 2 got %d", got)
	}
	bad[2] = true
	if got := pickHealthy(1, 3, isBad); got != 0 {
		t.Fatalf("berputar ke awal: want 0 got %d", got)
	}
	bad[0] = true
	if got := pickHealthy(1, 3, isBad); got != 1 {
		t.Fatalf("semua gagal tetap start: want 1 got %d", got)
	}
	if got := pickHealthy(0, 0, isBad); got != 0 {
		t.Fatalf("kosong: want 0 got %d", got)
	}
}
