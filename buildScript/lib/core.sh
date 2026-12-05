#!/usr/bin/env bash
set -Eeuo pipefail

SRC_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
DEPS_DIR="$(cd "$SRC_ROOT/.." && pwd)"
CORE_DIR="$SRC_ROOT/buildScript/lib/core"
LIBCORE_DIR="$SRC_ROOT/libcore"
AAR_OUT="$SRC_ROOT/app/libs/libcore.aar"
SOURCE_NAMES=(sing-box sing-juicity sing-trusttunnel)

FORCE=0
FORCE_TIDY=0
SYNC_CHANGED=0
CHECK_ONLY=0

source "$CORE_DIR/get_source_env.sh"

log() { printf '>> %s\n' "$*"; }
warn() { printf '!! %s\n' "$*" >&2; }
die() { printf 'error: %s\n' "$*" >&2; exit 1; }
need_cmd() { command -v "$1" >/dev/null 2>&1 || die "$1 not found in PATH"; }
trap 'warn "failed at line $LINENO: $BASH_COMMAND"' ERR

sha1_stdin() {
  if command -v sha1sum >/dev/null 2>&1; then sha1sum; else shasum -a 1; fi | cut -d' ' -f1
}

fingerprint() {
  local repo="$1" ref="$2"
  shift 2
  { printf '%s\n%s\n' "$repo" "$ref"; cat "$@"; } | sha1_stdin
}

fetch_ref() {
  local dir="$1" repo="$2" ref="$3"
  local fresh=0
  need_cmd git
  if [ ! -d "$dir/.git" ]; then
    fresh=1
    mkdir -p "$dir"
    git -C "$dir" init -q
  fi
  if ! git -C "$dir" fetch -q --depth 1 "$repo" "refs/tags/${ref}"; then
    if [ "$fresh" = 1 ]; then rm -rf "$dir"; fi
    die "cannot fetch ${ref} from ${repo}"
  fi
  git -C "$dir" checkout -q --force --detach FETCH_HEAD
  git -C "$dir" clean -fdxq
}

patch_sing_box() {
  local dir="$1"
  git -C "$dir" apply -C1 --ignore-whitespace \
    --exclude=box.go --exclude=common/dialer/default.go \
    "$CORE_DIR/patches/android-preview.patch"
  python3 "$CORE_DIR/scripts/patch_sing_box.py" "$dir"
  git -C "$dir" apply -C1 --ignore-whitespace "$CORE_DIR/patches/core-compat.patch"
}

patch_qtls() {
  python3 "$CORE_DIR/scripts/patch_qtls.py" "$1"
}

sync_repo() {
  local name="$1" repo="$2" ref="$3" patcher="$4"
  shift 4
  local dir="$DEPS_DIR/$name"
  local stamp="$dir/.git/meowbox-stamp"
  local want have="" state
  want="$(fingerprint "$repo" "$ref" "$@")"
  if [ -f "$stamp" ]; then have="$(cat "$stamp")"; fi

  if [ ! -d "$dir/.git" ]; then
    state=missing
  elif [ "$want" = "$have" ]; then
    state=ok
  else
    state=stale
  fi

  if [ "$CHECK_ONLY" = 1 ]; then
    printf '  %-16s %-8s %s\n' "$name" "$state" "$ref"
    return 0
  fi
  if [ "$state" = ok ] && [ "$FORCE" != 1 ]; then
    log "$name $ref is up to date"
    return 0
  fi

  log "$name $ref: fetching"
  fetch_ref "$dir" "$repo" "$ref"
  "$patcher" "$dir"
  printf '%s' "$want" > "$stamp"
  SYNC_CHANGED=1
}

sync_sources() {
  need_cmd python3
  sync_repo sing-box "$SING_BOX_REPO" "v${CORE_VERSION#v}" patch_sing_box \
    "$CORE_DIR/patches/android-preview.patch" \
    "$CORE_DIR/patches/core-compat.patch" \
    "$CORE_DIR/scripts/patch_sing_box.py"
  sync_repo sing-juicity "$SING_JUICITY_REPO" "$SING_JUICITY_VERSION" patch_qtls \
    "$CORE_DIR/scripts/patch_qtls.py"
  sync_repo sing-trusttunnel "$SING_TRUSTTUNNEL_REPO" "$SING_TRUSTTUNNEL_VERSION" patch_qtls \
    "$CORE_DIR/scripts/patch_qtls.py"
}

setup_go() {
  need_cmd go
  export GOPATH="${GOPATH:-$(go env GOPATH)}"
  export PATH="$GOPATH/bin:$PATH"
}

ensure_gomobile() {
  setup_go
  if command -v gomobile >/dev/null 2>&1 && command -v gobind >/dev/null 2>&1; then
    return 0
  fi
  log "installing gomobile $GOMOBILE_VERSION"
  (
    cd "$LIBCORE_DIR"
    go install "github.com/sagernet/gomobile/cmd/gomobile@${GOMOBILE_VERSION}"
    go install "github.com/sagernet/gomobile/cmd/gobind@${GOMOBILE_VERSION}"
  )
}

prepare() {
  sync_sources
  ensure_gomobile
  if [ "$SYNC_CHANGED" = 1 ] || [ "$FORCE_TIDY" = 1 ] || [ ! -f "$LIBCORE_DIR/go.sum" ]; then
    log "go mod tidy"
    (cd "$LIBCORE_DIR" && go mod tidy)
  fi
}

build_aar() {
  export CGO_ENABLED=1
  export GO386=softfloat
  log "building libcore (sing-box ${CORE_VERSION#v}, target $CORE_TARGET)"
  (cd "$LIBCORE_DIR" && bash ./build.sh)
  [ -f "$AAR_OUT" ] || die "libcore.aar was not produced"
  log "done: ${AAR_OUT#"$SRC_ROOT"/} ($(du -h "$AAR_OUT" | cut -f1))"
}

cmd_test() {
  prepare
  (
    cd "$LIBCORE_DIR"
    go test -ldflags="-checklinkname=0" -tags="${CORE_TAGS//,with_naive_outbound/}" ${1+"$@"} ./...
  )
}

cmd_doctor() {
  local bad=0 ndk gobin go_have
  row() { printf '  %-16s %-8s %s\n' "$1" "$2" "${3:-}"; }

  printf 'Toolchain\n'
  for t in git python3; do
    if command -v "$t" >/dev/null 2>&1; then row "$t" ok; else row "$t" MISSING; bad=1; fi
  done
  if command -v go >/dev/null 2>&1; then
    go_have="$(go env GOVERSION)"
    if [ "${go_have#go}" = "$GO_VERSION" ]; then
      row go ok "$go_have"
    else
      row go warn "$go_have (expected go$GO_VERSION)"
    fi
    gobin="$(go env GOPATH)/bin"
    if (PATH="$gobin:$PATH"; command -v gomobile >/dev/null 2>&1 && command -v gobind >/dev/null 2>&1); then
      row gomobile ok
    else
      row gomobile warn "will be installed on first build"
    fi
  else
    row go MISSING "need go$GO_VERSION"
    bad=1
  fi
  ndk="$(bash -c 'source "$1" >/dev/null 2>&1 && printf %s "$ANDROID_NDK_HOME"' _ "$SRC_ROOT/buildScript/init/env_ndk.sh" 2>/dev/null || true)"
  if [ -n "$ndk" ]; then
    row ndk ok "$ndk"
  else
    row ndk MISSING "sdkmanager \"ndk;${ANDROID_NDK_VERSION}\""
    bad=1
  fi

  printf 'Config\n'
  row sing-box ok "$CORE_VERSION"
  row target ok "$CORE_TARGET"
  row min-api ok "$ANDROID_MIN_API"

  printf 'Sources (%s)\n' "$DEPS_DIR"
  CHECK_ONLY=1 sync_sources

  printf 'Output\n'
  if [ -f "$AAR_OUT" ]; then
    row libcore.aar ok "$(du -h "$AAR_OUT" | cut -f1), $(date -r "$AAR_OUT" '+%F %T')"
  else
    row libcore.aar none "run: buildScript/lib/core.sh dev"
  fi

  if [ "$bad" != 0 ]; then
    die "fix the MISSING items above"
  fi
  log "ready"
}

cmd_clean() {
  rm -f "$AAR_OUT" "$LIBCORE_DIR/libcore.aar" "$LIBCORE_DIR/libcore-sources.jar"
  log "removed built libcore.aar"
  if [ "${1:-}" = "--sources" ]; then
    local name dir
    for name in "${SOURCE_NAMES[@]}"; do
      dir="$DEPS_DIR/$name"
      if [ -f "$dir/.git/meowbox-stamp" ]; then
        rm -rf "$dir"
        log "removed $dir"
      elif [ -d "$dir" ]; then
        warn "$dir was not created by this script, left untouched"
      fi
    done
  fi
}

usage() {
  cat <<'USAGE'
Usage: buildScript/lib/core.sh [command] [options]

Commands:
  all             init + build for every ABI (default)
  dev             fast build for one ABI (default android/arm64)
  build           build libcore.aar for every ABI
  test [args]     run libcore Go tests, extra args go to go test
  init            sync sources, install gomobile, run go mod tidy
  sync            fetch and patch sources, skipped when up to date
  doctor          check toolchain, sources and output
  clean           remove built libcore.aar
  clean --sources also remove sources cloned by this script

Options:
  -f, --force     redo sync even when sources are up to date

Environment:
  DEV_TARGET      gomobile target used by dev, e.g. android/amd64
USAGE
}

main() {
  local cmd="${1:-all}" a
  local args=()
  if [ $# -gt 0 ]; then shift; fi

  if [ "$cmd" = test ]; then
    args=(${1+"$@"})
  else
    for a in "$@"; do
      case "$a" in
        -f|--force) FORCE=1 ;;
        *) args+=("$a") ;;
      esac
    done
  fi

  case "$cmd" in
    all)
      FORCE_TIDY=1
      prepare
      build_aar
      ;;
    init)
      FORCE_TIDY=1
      prepare
      ;;
    sync)
      prepare
      ;;
    build)
      prepare
      build_aar
      ;;
    dev)
      export CORE_TARGET="${DEV_TARGET:-android/arm64}"
      prepare
      build_aar
      ;;
    test)
      cmd_test ${args[@]+"${args[@]}"}
      ;;
    doctor)
      cmd_doctor
      ;;
    clean)
      cmd_clean ${args[@]+"${args[@]}"}
      ;;
    help|-h|--help)
      usage
      ;;
    *)
      usage >&2
      exit 2
      ;;
  esac
}

if [ "${BASH_SOURCE[0]}" = "$0" ]; then
  main "$@"
fi
