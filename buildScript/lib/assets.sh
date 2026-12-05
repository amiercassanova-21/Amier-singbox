#!/usr/bin/env bash

set -euo pipefail

DIR="app/src/main/assets/sing-box"
rm -rf "$DIR"
mkdir -p "$DIR"

get_latest_release() {
  local repo="$1"
  local tag=""
  local token="${GH_TOKEN:-${GITHUB_TOKEN:-}}"

  # 1) Try GitHub REST API (authenticated when token is available)
  local api_resp=""
  if [ -n "$token" ]; then
    api_resp="$(curl -fsSL --retry 3 --retry-delay 2       -H "Authorization: Bearer ${token}"       -H "Accept: application/vnd.github+json"       "https://api.github.com/repos/${repo}/releases/latest" 2>/dev/null || true)"
  else
    api_resp="$(curl -fsSL --retry 2 --retry-delay 1       -H "Accept: application/vnd.github+json"       "https://api.github.com/repos/${repo}/releases/latest" 2>/dev/null || true)"
  fi
  tag="$(printf '%s' "$api_resp" | grep -m1 '"tag_name":' | sed -E 's/.*"([^"]+)".*/\1/' || true)"

  # 2) Fallback to web redirect (immune to unauthenticated GitHub REST API rate limits)
  if [ -z "$tag" ]; then
    local effective_url=""
    effective_url="$(curl -fsSLI --retry 3 --retry-delay 2 -o /dev/null -w '%{url_effective}'       "https://github.com/${repo}/releases/latest" 2>/dev/null || true)"
    if [[ "$effective_url" == *"/releases/tag/"* ]]; then
      tag="${effective_url##*/releases/tag/}"
    fi
  fi

  if [ -z "$tag" ]; then
    echo "Error: failed to resolve latest release tag for ${repo}" >&2
    exit 1
  fi
  printf '%s' "$tag"
}

pack_srs_branch() {
  local repo="$1"
  local branch="$2"
  local name="$3"
  local version="$4"

  local workdir
  workdir="$(mktemp -d)"
  trap 'rm -rf "$workdir"' RETURN

  echo "${name^^}_VERSION=${version}"
  printf '%s' "$version" > "$DIR/${name}.version.txt"

  curl -fLSs --retry 3 --retry-delay 2 "https://codeload.github.com/${repo}/tar.gz/refs/heads/${branch}" -o "$workdir/src.tar.gz"
  mkdir -p "$workdir/extracted" "$workdir/flat"
  tar -xzf "$workdir/src.tar.gz" -C "$workdir/extracted"
  find "$workdir/extracted" -type f -name '*.srs' -exec cp -f {} "$workdir/flat/" \;

  local count
  count="$(find "$workdir/flat" -maxdepth 1 -type f -name '*.srs' | wc -l | tr -d ' ')"
  if [ "$count" -eq 0 ]; then
    echo "Error: no .srs files found in ${repo}@${branch}" >&2
    exit 1
  fi
  echo "Packed ${count} .srs files into ${DIR}/${name}.tgz"

  tar -czf "$DIR/${name}.tgz" -C "$workdir/flat" .
}

VERSION_GEOIP="$(get_latest_release "SagerNet/sing-geoip")"
pack_srs_branch "SagerNet/sing-geoip" "rule-set" "geoip" "$VERSION_GEOIP"

VERSION_GEOSITE="$(get_latest_release "SagerNet/sing-geosite")"
pack_srs_branch "SagerNet/sing-geosite" "rule-set" "geosite" "$VERSION_GEOSITE"

sha256sum "$DIR"/*.tgz
