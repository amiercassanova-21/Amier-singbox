#!/usr/bin/env bash

_ENV_NDK_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
if [ -f "$_ENV_NDK_DIR/../lib/core/get_source_env.sh" ]; then
  # shellcheck source=../lib/core/get_source_env.sh
  source "$_ENV_NDK_DIR/../lib/core/get_source_env.sh"
fi
ANDROID_NDK_VERSION="${ANDROID_NDK_VERSION:-30.0.16248370}"

if [ -z "${ANDROID_HOME:-}" ]; then
  if [ -n "${ANDROID_SDK_ROOT:-}" ] && [ -d "$ANDROID_SDK_ROOT" ]; then
    export ANDROID_HOME="$ANDROID_SDK_ROOT"
  elif [ -d "$HOME/Android/Sdk" ]; then
    export ANDROID_HOME="$HOME/Android/Sdk"
  elif [ -d "$HOME/.local/lib/android/sdk" ]; then
    export ANDROID_HOME="$HOME/.local/lib/android/sdk"
  elif [ -d "$HOME/Library/Android/sdk" ]; then
    export ANDROID_HOME="$HOME/Library/Android/sdk"
  fi
fi

_NDK="${ANDROID_HOME:-}/ndk/$ANDROID_NDK_VERSION"
[ -f "$_NDK/source.properties" ] || _NDK="${ANDROID_NDK_HOME:-}"
[ -f "$_NDK/source.properties" ] || _NDK="${NDK:-}"
[ -f "$_NDK/source.properties" ] || _NDK="${ANDROID_HOME:-}/ndk-bundle"

if [ ! -f "$_NDK/source.properties" ]; then
  echo "Error: Android NDK ($ANDROID_NDK_VERSION) not found." >&2
  echo "Install it via: sdkmanager \"ndk;${ANDROID_NDK_VERSION}\" or set ANDROID_NDK_HOME." >&2
  exit 1
fi

export ANDROID_NDK_HOME="$_NDK"
export NDK="$_NDK"
