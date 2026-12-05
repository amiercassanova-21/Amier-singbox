#!/bin/bash
# Build the hev-socks5-tunnel JNI library (libhev-socks5-tunnel.so) for all
# Android ABIs and place the artifacts under app/src/main/jniLibs.
#
# Source: the hev-socks5-tunnel git submodule at the repository root
# (initialized automatically when missing). The app Gradle build invokes this
# script via the "buildHevTun" task whenever the .so artifacts are absent.
#
# The JNI entry points (TProxyStartService/TProxyStopService/TProxyIsRunning/
# TProxyGetStats) are bound at library load time via RegisterNatives to the
# class named by -DPKGNAME/-DCLSNAME below; keep them in sync with
# moe.matsuri.nb4a.hevtun.HevTunNative.
#
# Usage:
#   ./buildScript/compile-hevtun.sh
#
# Optional environment overrides:
#   HEV_SRC     path to a hev-socks5-tunnel checkout
#               (default: <repo root>/hev-socks5-tunnel submodule)
#   HEV_VERSION tag used when initializing the submodule is not possible
#               (default: 2.17.1)
set -o errexit
set -o pipefail
set -o nounset

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
source "$SCRIPT_DIR/init/env_ndk.sh"

HEV_VERSION="${HEV_VERSION:-2.17.1}"
HEV_SRC="${HEV_SRC:-$REPO_DIR/hev-socks5-tunnel}"
ABIS="armeabi-v7a arm64-v8a x86 x86_64"
OUT_DIR="$REPO_DIR/app/src/main/jniLibs"
BUILD_DIR="$REPO_DIR/.hev-build"

if [ ! -f "$HEV_SRC/Android.mk" ]; then
    if [ -e "$REPO_DIR/.git" ] || [ -d "$REPO_DIR/.git" ]; then
        echo ">> initializing hev-socks5-tunnel submodule"
        git -C "$REPO_DIR" submodule update --init --recursive hev-socks5-tunnel
    else
        echo ">> cloning hev-socks5-tunnel $HEV_VERSION into $HEV_SRC"
        mkdir -p "$(dirname "$HEV_SRC")"
        git clone --branch "$HEV_VERSION" --depth 1 --recursive \
            https://github.com/heiher/hev-socks5-tunnel "$HEV_SRC"
    fi
fi

# Persistent obj/libs dirs so ndk-build stays incremental between runs.
mkdir -p "$BUILD_DIR"
pushd "$BUILD_DIR" > /dev/null

if [ ! -e jni/hev-socks5-tunnel ]; then
    mkdir -p jni
    ln -sfn "$HEV_SRC" jni/hev-socks5-tunnel
    echo 'include $(call all-subdir-makefiles)' > jni/Android.mk
fi

"$ANDROID_NDK_HOME/ndk-build" \
    NDK_PROJECT_PATH=. \
    APP_BUILD_SCRIPT=jni/Android.mk \
    "APP_ABI=$ABIS" \
    APP_PLATFORM=android-21 \
    "APP_CFLAGS=-O3 -DPKGNAME=moe/matsuri/nb4a/hevtun -DCLSNAME=HevTunNative" \
    "APP_LDFLAGS=-Wl,--build-id=none -Wl,--hash-style=gnu" \
    NDK_LIBS_OUT="$BUILD_DIR/libs" \
    NDK_OUT="$BUILD_DIR/obj"


cat > jni/exec.mk <<'EXECMK'
TOP_PATH := $(call my-dir)/hev-socks5-tunnel

ifeq ($(filter $(modules-get-list),yaml),)
    include $(TOP_PATH)/third-part/yaml/Android.mk
endif
ifeq ($(filter $(modules-get-list),lwip),)
    include $(TOP_PATH)/third-part/lwip/Android.mk
endif
ifeq ($(filter $(modules-get-list),hev-task-system),)
    include $(TOP_PATH)/third-part/hev-task-system/Android.mk
endif

LOCAL_PATH := $(TOP_PATH)
SRCDIR := $(LOCAL_PATH)/src

include $(CLEAR_VARS)
include $(LOCAL_PATH)/build.mk
LOCAL_MODULE    := roottun
LOCAL_SRC_FILES := $(patsubst $(SRCDIR)/%,src/%,$(SRCFILES))
LOCAL_C_INCLUDES := \
	$(LOCAL_PATH)/src \
	$(LOCAL_PATH)/src/misc \
	$(LOCAL_PATH)/src/core/include \
	$(LOCAL_PATH)/third-part/yaml/include \
	$(LOCAL_PATH)/third-part/lwip/src/include \
	$(LOCAL_PATH)/third-part/lwip/src/ports/include \
	$(LOCAL_PATH)/third-part/hev-task-system/include
LOCAL_CFLAGS += -DFD_SET_DEFINED -DSOCKLEN_T_DEFINED
LOCAL_CFLAGS += $(VERSION_CFLAGS)
ifeq ($(TARGET_ARCH_ABI),armeabi-v7a)
LOCAL_CFLAGS += -mfpu=neon
endif
LOCAL_STATIC_LIBRARIES := yaml lwip hev-task-system
LOCAL_LDFLAGS += -Wl,-z,max-page-size=16384
LOCAL_LDFLAGS += -Wl,-z,common-page-size=16384
include $(BUILD_EXECUTABLE)
EXECMK

"$ANDROID_NDK_HOME/ndk-build" \
    NDK_PROJECT_PATH=. \
    APP_BUILD_SCRIPT=jni/exec.mk \
    "APP_ABI=$ABIS" \
    APP_PLATFORM=android-24 \
    "APP_CFLAGS=-O3" \
    "APP_LDFLAGS=-Wl,--build-id=none -Wl,--hash-style=gnu" \
    NDK_LIBS_OUT="$BUILD_DIR/libs-exec" \
    NDK_OUT="$BUILD_DIR/obj-exec"

popd > /dev/null

for abi in $ABIS; do
    mkdir -p "$OUT_DIR/$abi"
    cp -f "$BUILD_DIR/libs/$abi/libhev-socks5-tunnel.so" "$OUT_DIR/$abi/"
    echo ">> install $OUT_DIR/$abi/libhev-socks5-tunnel.so"
    cp -f "$BUILD_DIR/libs-exec/$abi/roottun" "$OUT_DIR/$abi/libroottun.so"
    echo ">> install $OUT_DIR/$abi/libroottun.so"
done
