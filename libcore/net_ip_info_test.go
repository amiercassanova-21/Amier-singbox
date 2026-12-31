package libcore

import "testing"

func TestIPInfo(t *testing.T) {
	const want = "SG\n143.198.90.246\nSingapore\nSingapore\nDigitalOcean, LLC\nAS14061\nAsia/Singapore"
	for name, body := range map[string]string{
		"ip.sb":    `{"ip":"143.198.90.246","country_code":"SG","country":"Singapore","region":"Singapore","city":"Singapore","isp":"DigitalOcean, LLC","asn":14061,"asn_organization":"DIGITALOCEAN-ASN","timezone":"Asia/Singapore"}`,
		"ipwho.is": `{"ip":"143.198.90.246","success":true,"country":"Singapore","country_code":"SG","region":"Singapore","city":"Singapore","connection":{"asn":14061,"org":"DigitalOcean, LLC","isp":"DigitalOcean, LLC"},"timezone":{"id":"Asia/Singapore","utc":"+08:00"}}`,
		"ipinfo":   `{"ip":"143.198.90.246","city":"Singapore","region":"Singapore","country":"SG","org":"AS14061 DigitalOcean, LLC","timezone":"Asia/Singapore"}`,
	} {
		if got := parseIPInfo(body); got != want {
			t.Errorf("%s: %q", name, got)
		}
	}
	for body, want := range map[string]string{
		"1.2.3.4\n": "\n1.2.3.4\n\n\n\n\n",
		`{"query":"1.2.3.4","countryCode":"ID","city":"a\nb"}`: "ID\n1.2.3.4\na b\n\n\n\n",
		`{"error":"limit"}`:    "",
		"<html>blocked</html>": "",
		"":                     "",
	} {
		if got := parseIPInfo(body); got != want {
			t.Errorf("%s: %q, want %q", body, got, want)
		}
	}
}
