#if defined(__aarch64__) || defined(_M_ARM64)
#ifndef _GNU_SOURCE
#define _GNU_SOURCE
#endif
#include <stdbool.h>
#include <stdint.h>
#if defined(__has_include)
#  if __has_include(<jni.h>)
#    include <jni.h>
#    define KM_HAS_JNI_H 1
#  endif
#endif
#ifndef KM_HAS_JNI_H
typedef uint8_t jboolean;
typedef int8_t jbyte;
typedef uint16_t jchar;
typedef int16_t jshort;
typedef int32_t jint;
typedef int64_t jlong;
typedef float jfloat;
typedef double jdouble;
typedef jint jsize;
typedef void* jobject;
typedef jobject jclass;
typedef jobject jstring;
typedef jobject jthrowable;
typedef jobject jarray;
typedef jarray jbyteArray;
struct JNINativeInterface_;
typedef const struct JNINativeInterface_* JNIEnv;
struct JNINativeInterface_ {
    const char* (*GetStringUTFChars)(JNIEnv*, jstring, jboolean*);
    void (*ReleaseStringUTFChars)(JNIEnv*, jstring, const char*);
};
#ifdef _WIN32
#  define JNIEXPORT __declspec(dllexport)
#  define JNICALL __stdcall
#else
#  define JNIEXPORT __attribute__((visibility("default")))
#  define JNICALL
#endif
#endif
#include <stddef.h>
#include <stdint.h>
#include <stdlib.h>
#include <errno.h>
#ifdef _WIN32
#ifndef WIN32_LEAN_AND_MEAN
#define WIN32_LEAN_AND_MEAN
#endif
#include <windows.h>
#else
#include <dlfcn.h>
#ifndef RTLD_DEFAULT
#define RTLD_DEFAULT ((void*)0)
#endif
#endif

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__gcm_init_neon(void*, void*);
extern void ring_core_0_17_14__gcm_gmult_neon(void*, void*);
extern void ring_core_0_17_14__gcm_ghash_neon(void*, void*, void*, uint64_t);

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_aead_gcm_neon_AeadGcmNeonAarch64mainJniBridge_ringAeadGcmNeonAarch64mainNewExternGcmInitNeon(JNIEnv* km_env, jclass km_clazz, jlong hTable, jlong h) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__arm__) || defined(_M_ARM))
    ring_core_0_17_14__gcm_init_neon((void*)(uintptr_t)hTable, (void*)(uintptr_t)h);
#else
    (void)hTable;
    (void)h;
    errno = ENOSYS;
#endif
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_aead_gcm_neon_AeadGcmNeonAarch64mainJniBridge_ringAeadGcmNeonAarch64mainUpdateBlockExternGcmGmultNeon(JNIEnv* km_env, jclass km_clazz, jlong xi, jlong htable) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__arm__) || defined(_M_ARM))
    ring_core_0_17_14__gcm_gmult_neon((void*)(uintptr_t)xi, (void*)(uintptr_t)htable);
#else
    (void)xi;
    (void)htable;
    errno = ENOSYS;
#endif
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_aead_gcm_neon_AeadGcmNeonAarch64mainJniBridge_ringAeadGcmNeonAarch64mainUpdateBlocksExternGcmGhashNeon(JNIEnv* km_env, jclass km_clazz, jlong xi, jlong htable, jlong inp, jlong len) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__arm__) || defined(_M_ARM))
    ring_core_0_17_14__gcm_ghash_neon((void*)(uintptr_t)xi, (void*)(uintptr_t)htable, (void*)(uintptr_t)inp, (uint64_t)len);
#else
    (void)xi;
    (void)htable;
    (void)inp;
    (void)len;
    errno = ENOSYS;
#endif
}

#endif /* defined(__aarch64__) || defined(_M_ARM64) */
