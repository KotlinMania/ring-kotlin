#if defined(__x86_64__) || defined(_M_X64)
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
extern void ring_core_0_17_14__sha256_block_data_order_nohw(void*, void*, size_t);
extern void ring_core_0_17_14__sha256_block_data_order_ssse3(void*, void*, size_t);
extern void ring_core_0_17_14__sha256_block_data_order_avx(void*, void*, size_t);
extern void ring_core_0_17_14__sha256_block_data_order_hw(void*, void*, size_t);

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_digest_sha2_sha232_DigestSha2Sha232X8664mainJniBridge_ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderNohw(JNIEnv* km_env, jclass km_clazz, jlong state, jlong data, jlong num) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__arm__) || defined(_M_ARM)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__sha256_block_data_order_nohw((void*)(uintptr_t)state, (void*)(uintptr_t)data, (uint64_t)num);
#else
    (void)state;
    (void)data;
    (void)num;
    errno = ENOSYS;
#endif
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_digest_sha2_sha232_DigestSha2Sha232X8664mainJniBridge_ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderSsse3(JNIEnv* km_env, jclass km_clazz, jlong state, jlong data, jlong num) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__sha256_block_data_order_ssse3((void*)(uintptr_t)state, (void*)(uintptr_t)data, (uint64_t)num);
#else
    (void)state;
    (void)data;
    (void)num;
    errno = ENOSYS;
#endif
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_digest_sha2_sha232_DigestSha2Sha232X8664mainJniBridge_ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderAvx(JNIEnv* km_env, jclass km_clazz, jlong state, jlong data, jlong num) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__sha256_block_data_order_avx((void*)(uintptr_t)state, (void*)(uintptr_t)data, (uint64_t)num);
#else
    (void)state;
    (void)data;
    (void)num;
    errno = ENOSYS;
#endif
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_digest_sha2_sha232_DigestSha2Sha232X8664mainJniBridge_ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderHw(JNIEnv* km_env, jclass km_clazz, jlong state, jlong data, jlong num) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__sha256_block_data_order_hw((void*)(uintptr_t)state, (void*)(uintptr_t)data, (uint64_t)num);
#else
    (void)state;
    (void)data;
    (void)num;
    errno = ENOSYS;
#endif
}

#endif /* defined(__x86_64__) || defined(_M_X64) */
