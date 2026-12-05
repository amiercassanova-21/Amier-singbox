#!/usr/bin/env bash
# Build the Xray-core native plugin executable (libxray.so) for all Android ABIs
# and place the artifacts under plugin/xray/src/main/jniLibs/<abi>/libxray.so.
#
# Source version is managed centrally in buildScript/lib/core/get_source_env.sh
# (same Xray-core version as v2rayNG / 2dust/AndroidLibXrayLite).
#
# Usage:
#   bash buildScript/compile-xray.sh
#
# Optional environment overrides:
#   XRAY_CORE_REPO     Upstream Xray-core git repo (default from get_source_env.sh)
#   XRAY_CORE_VERSION  Explicit git tag/branch/commit (default from get_source_env.sh)
#   FORCE_XRAY         Set to 1 to rebuild even when libxray.so already exists
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
source "$SCRIPT_DIR/init/env_ndk.sh"
source "$SCRIPT_DIR/lib/core/get_source_env.sh"

XRAY_CORE_REPO="${XRAY_CORE_REPO:-https://github.com/XTLS/Xray-core.git}"
XRAY_CORE_VERSION="${XRAY_CORE_VERSION:-v26.11.9}"
FORCE_XRAY="${FORCE_XRAY:-0}"
API_LEVEL="${XRAY_ANDROID_API:-${ANDROID_MIN_API:-24}}"

OUT_DIR="$REPO_DIR/plugin/xray/src/main/jniLibs"
BUILD_DIR="$REPO_DIR/.xray-build"
XRAY_SRC="$BUILD_DIR/Xray-core"

ABIS=(arm64-v8a armeabi-v7a x86 x86_64)

if [ "$FORCE_XRAY" != "1" ]; then
    ALL_PRESENT=1
    for abi in "${ABIS[@]}"; do
        if [ ! -f "$OUT_DIR/$abi/libxray.so" ]; then
            ALL_PRESENT=0
            break
        fi
    done
    if [ "$ALL_PRESENT" = "1" ]; then
        echo ">> libxray.so already present for all ABIs (set FORCE_XRAY=1 to rebuild)"
        exit 0
    fi
fi

echo ">> syncing Xray-core ($XRAY_CORE_VERSION) from $XRAY_CORE_REPO"
mkdir -p "$BUILD_DIR"
if [ ! -d "$XRAY_SRC/.git" ]; then
    if ! git clone --depth 1 --branch "$XRAY_CORE_VERSION" "$XRAY_CORE_REPO" "$XRAY_SRC" 2>/dev/null; then
        git clone --filter=blob:none "$XRAY_CORE_REPO" "$XRAY_SRC"
    fi
fi

pushd "$XRAY_SRC" > /dev/null
git remote set-url origin "$XRAY_CORE_REPO"
if ! git fetch --depth 1 origin "refs/tags/${XRAY_CORE_VERSION}" 2>/dev/null; then
    git fetch --depth 1 origin "$XRAY_CORE_VERSION"
fi
git checkout --force FETCH_HEAD
git clean -fdxq
COMMIT_SHORT="$(git rev-parse --short=7 HEAD)"
echo ">> building Xray-core ${XRAY_CORE_VERSION} @ ${COMMIT_SHORT}"

# Locate NDK LLVM toolchain
HOST_TAG=""
for candidate in linux-x86_64 darwin-arm64 darwin-x86_64; do
    if [ -d "$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/$candidate/bin" ]; then
        HOST_TAG="$candidate"
        break
    fi
done
if [ -z "$HOST_TAG" ]; then
    echo "error: NDK LLVM toolchain not found under $ANDROID_NDK_HOME" >&2
    exit 1
fi
TOOLCHAIN_BIN="$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/$HOST_TAG/bin"

export GOTOOLCHAIN=auto
go mod download

build_abi() {
    local abi="$1"
    local goarch="$2"
    local goarm="$3"
    local cc_bin="$4"
    local out_file="$OUT_DIR/$abi/libxray.so"

    if [ "$FORCE_XRAY" != "1" ] && [ -f "$out_file" ]; then
        echo ">> skipping $abi (already exists)"
        return 0
    fi

    mkdir -p "$OUT_DIR/$abi"
    echo ">> building libxray.so for $abi (GOARCH=$goarch, CC=$(basename "$cc_bin"))"

    local ldflags="-X github.com/xtls/xray-core/core.build=MeowBox-${COMMIT_SHORT} -s -w -buildid= -checklinkname=0"
    if [ -n "$goarm" ]; then
        GOOS=android GOARCH="$goarch" GOARM="$goarm" CGO_ENABLED=1 CC="$cc_bin" \
            go build -v -trimpath -buildvcs=false -ldflags="$ldflags" -o "$out_file" ./main
    else
        GOOS=android GOARCH="$goarch" CGO_ENABLED=1 CC="$cc_bin" \
            go build -v -trimpath -buildvcs=false -ldflags="$ldflags" -o "$out_file" ./main
    fi
    chmod 755 "$out_file"
}

build_abi "arm64-v8a"   "arm64" ""  "$TOOLCHAIN_BIN/aarch64-linux-android${API_LEVEL}-clang"
build_abi "armeabi-v7a" "arm"   "7" "$TOOLCHAIN_BIN/armv7a-linux-androideabi${API_LEVEL}-clang"
build_abi "x86"         "386"   ""  "$TOOLCHAIN_BIN/i686-linux-android${API_LEVEL}-clang"
build_abi "x86_64"      "amd64" ""  "$TOOLCHAIN_BIN/x86_64-linux-android${API_LEVEL}-clang"

popd > /dev/null
echo ">> Xray-core plugin binaries built successfully:"
ls -lh "$OUT_DIR"/*/libxray.so
