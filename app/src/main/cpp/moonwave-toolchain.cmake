# Host-side Android toolchain override for ARM64 build machines.
# Agent-supplied file for the MOONWAVE rebrand; does not modify the attachment.

set(CMAKE_SYSTEM_NAME Android)
set(CMAKE_SYSTEM_VERSION 26)

if(NOT DEFINED ANDROID_ABI)
    set(ANDROID_ABI "arm64-v8a")
endif()

if(ANDROID_ABI STREQUAL "arm64-v8a")
    set(MOONWAVE_TARGET "aarch64-linux-android26")
elseif(ANDROID_ABI STREQUAL "armeabi-v7a")
    set(MOONWAVE_TARGET "armv7-linux-androideabi26")
elseif(ANDROID_ABI STREQUAL "x86_64")
    set(MOONWAVE_TARGET "x86_64-linux-android26")
elseif(ANDROID_ABI STREQUAL "x86")
    set(MOONWAVE_TARGET "i686-linux-android26")
else()
    message(FATAL_ERROR "Unsupported ANDROID_ABI: ${ANDROID_ABI}")
endif()

set(MOONWAVE_NDK "/opt/android-sdk/ndk/27.0.12077973")
set(MOONWAVE_SYSROOT "${MOONWAVE_NDK}/toolchains/llvm/prebuilt/linux-x86_64/sysroot")

set(CMAKE_SYSROOT "${MOONWAVE_SYSROOT}")
set(CMAKE_C_COMPILER "/usr/bin/clang")
set(CMAKE_CXX_COMPILER "/usr/bin/clang++")
set(CMAKE_AR "/usr/bin/llvm-ar")
set(CMAKE_RANLIB "/usr/bin/llvm-ranlib")
set(CMAKE_STRIP "/usr/bin/llvm-strip")

set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} --target=${MOONWAVE_TARGET} -fuse-ld=lld")
set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} --target=${MOONWAVE_TARGET} -fuse-ld=lld -stdlib=libc++")
set(CMAKE_EXE_LINKER_FLAGS "${CMAKE_EXE_LINKER_FLAGS} --target=${MOONWAVE_TARGET} -fuse-ld=lld -stdlib=libc++")
set(CMAKE_SHARED_LINKER_FLAGS "${CMAKE_SHARED_LINKER_FLAGS} --target=${MOONWAVE_TARGET} -fuse-ld=lld -stdlib=libc++")

set(CMAKE_FIND_ROOT_PATH "${MOONWAVE_SYSROOT}")
set(CMAKE_FIND_ROOT_PATH_MODE_PROGRAM NEVER)
set(CMAKE_FIND_ROOT_PATH_MODE_LIBRARY ONLY)
set(CMAKE_FIND_ROOT_PATH_MODE_INCLUDE ONLY)
set(CMAKE_FIND_ROOT_PATH_MODE_PACKAGE ONLY)

set(CMAKE_TRY_COMPILE_TARGET_TYPE STATIC_LIBRARY)
