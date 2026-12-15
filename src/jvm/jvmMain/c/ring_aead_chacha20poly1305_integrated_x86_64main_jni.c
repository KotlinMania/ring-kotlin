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
extern void ring_core_0_17_14__chacha20_poly1305_seal_avx2(void*, void*, uint64_t, void*, uint64_t, void*);
extern void ring_core_0_17_14__chacha20_poly1305_seal_sse41(void*, void*, uint64_t, void*, uint64_t, void*);
extern void ring_core_0_17_14__chacha20_poly1305_open_avx2(void*, void*, uint64_t, void*, uint64_t, void*);
extern void ring_core_0_17_14__chacha20_poly1305_open_sse41(void*, void*, uint64_t, void*, uint64_t, void*);

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_aead_chacha20poly1305_integrated_AeadChacha20poly1305IntegratedX8664mainJniBridge_ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealAvx2(JNIEnv* km_env, jclass km_clazz, jlong outCiphertext, jlong plaintext, jlong plaintextLen, jlong ad, jlong adLen, jlong data) {
    (void)km_env;
    (void)km_clazz;
#if !(defined(__aarch64__) || defined(_M_ARM64))
    ring_core_0_17_14__chacha20_poly1305_seal_avx2((void*)(uintptr_t)outCiphertext, (void*)(uintptr_t)plaintext, (uint64_t)plaintextLen, (void*)(uintptr_t)ad, (uint64_t)adLen, (void*)(uintptr_t)data);
#else
    (void)outCiphertext;
    (void)plaintext;
    (void)plaintextLen;
    (void)ad;
    (void)adLen;
    (void)data;
    errno = ENOSYS;
#endif
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_aead_chacha20poly1305_integrated_AeadChacha20poly1305IntegratedX8664mainJniBridge_ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealSse41(JNIEnv* km_env, jclass km_clazz, jlong outCiphertext, jlong plaintext, jlong plaintextLen, jlong ad, jlong adLen, jlong data) {
    (void)km_env;
    (void)km_clazz;
#if !(defined(__aarch64__) || defined(_M_ARM64))
    ring_core_0_17_14__chacha20_poly1305_seal_sse41((void*)(uintptr_t)outCiphertext, (void*)(uintptr_t)plaintext, (uint64_t)plaintextLen, (void*)(uintptr_t)ad, (uint64_t)adLen, (void*)(uintptr_t)data);
#else
    (void)outCiphertext;
    (void)plaintext;
    (void)plaintextLen;
    (void)ad;
    (void)adLen;
    (void)data;
    errno = ENOSYS;
#endif
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_aead_chacha20poly1305_integrated_AeadChacha20poly1305IntegratedX8664mainJniBridge_ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenAvx2(JNIEnv* km_env, jclass km_clazz, jlong outPlaintext, jlong ciphertext, jlong plaintextLen, jlong ad, jlong adLen, jlong data) {
    (void)km_env;
    (void)km_clazz;
#if !(defined(__aarch64__) || defined(_M_ARM64))
    ring_core_0_17_14__chacha20_poly1305_open_avx2((void*)(uintptr_t)outPlaintext, (void*)(uintptr_t)ciphertext, (uint64_t)plaintextLen, (void*)(uintptr_t)ad, (uint64_t)adLen, (void*)(uintptr_t)data);
#else
    (void)outPlaintext;
    (void)ciphertext;
    (void)plaintextLen;
    (void)ad;
    (void)adLen;
    (void)data;
    errno = ENOSYS;
#endif
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_aead_chacha20poly1305_integrated_AeadChacha20poly1305IntegratedX8664mainJniBridge_ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenSse41(JNIEnv* km_env, jclass km_clazz, jlong outPlaintext, jlong ciphertext, jlong plaintextLen, jlong ad, jlong adLen, jlong data) {
    (void)km_env;
    (void)km_clazz;
#if !(defined(__aarch64__) || defined(_M_ARM64))
    ring_core_0_17_14__chacha20_poly1305_open_sse41((void*)(uintptr_t)outPlaintext, (void*)(uintptr_t)ciphertext, (uint64_t)plaintextLen, (void*)(uintptr_t)ad, (uint64_t)adLen, (void*)(uintptr_t)data);
#else
    (void)outPlaintext;
    (void)ciphertext;
    (void)plaintextLen;
    (void)ad;
    (void)adLen;
    (void)data;
    errno = ENOSYS;
#endif
}

#endif /* defined(__x86_64__) || defined(_M_X64) */
