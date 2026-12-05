#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")"

source ../buildScript/init/env_ndk.sh
source ../buildScript/lib/core/get_source_env.sh

export GOPATH="${GOPATH:-$(go env GOPATH)}"
export PATH="$GOPATH/bin:$PATH"
export CGO_ENABLED=1
export GO386=softfloat
export CGO_LDFLAGS="${CGO_LDFLAGS:-} -Wl,-z,max-page-size=16384"

SHADOW_SDK=""
trap '[ -z "$SHADOW_SDK" ] || rm -rf "$SHADOW_SDK"' EXIT

use_major_platform_dir() {
  [ -n "${ANDROID_HOME:-}" ] && [ -d "$ANDROID_HOME/platforms" ] || return 0
  local best="" dir ver entry
  for dir in "$ANDROID_HOME"/platforms/android-*; do
    [ -f "$dir/android.jar" ] || continue
    ver="${dir##*/android-}"
    if [[ "$ver" =~ ^[0-9]+(\.[0-9]+)?$ ]] && [ "${ver%%.*}" -ge "$ANDROID_MIN_API" ]; then
      best="$dir"
    fi
  done
  [[ "${best##*/android-}" == *.* ]] || return 0

  SHADOW_SDK="$(mktemp -d)"
  for entry in "$ANDROID_HOME"/*; do
    [ "${entry##*/}" = "platforms" ] || ln -s "$entry" "$SHADOW_SDK/${entry##*/}"
  done
  mkdir "$SHADOW_SDK/platforms"
  ver="${best##*/android-}"
  ln -s "$best" "$SHADOW_SDK/platforms/android-${ver%%.*}"
  export ANDROID_HOME="$SHADOW_SDK"
}

use_major_platform_dir

rm -f libcore.aar libcore-sources.jar

gomobile bind -v \
  -target="$CORE_TARGET" \
  -androidapi="$ANDROID_MIN_API" \
  -o libcore.aar \
  -trimpath \
  -buildvcs=false \
  -ldflags="-s -w -buildid= -checklinkname=0 -X github.com/sagernet/sing-box/constant.Version=${CORE_VERSION#v}" \
  -tags="$CORE_TAGS" \
  .

mkdir -p ../app/libs
cp -f libcore.aar ../app/libs/
echo ">> install app/libs/libcore.aar"
if command -v sha256sum >/dev/null 2>&1; then
  sha256sum ../app/libs/libcore.aar
elif command -v shasum >/dev/null 2>&1; then
  shasum -a 256 ../app/libs/libcore.aar
fi
