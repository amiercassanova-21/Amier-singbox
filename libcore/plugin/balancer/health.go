package balancer

// pickHealthy returns the first index from start (wrapping) whose outbound is not marked bad,
// or start when every outbound is bad (fall back to plain rotation).
func pickHealthy(start, n int, isBad func(int) bool) int {
	if n <= 0 {
		return 0
	}
	for k := 0; k < n; k++ {
		i := (start + k) % n
		if !isBad(i) {
			return i
		}
	}
	return start % n
}
