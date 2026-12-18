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
extern void ring_core_0_17_14__ChaCha20_ctr32_avx2(void*, void*, size_t, void*, void*);
extern void ring_core_0_17_14__ChaCha20_ctr32_ssse3_4x(void*, void*, size_t, void*, void*);
extern void ring_core_0_17_14__ChaCha20_ctr32_nohw(void*, void*, size_t, void*, void*);

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_aead_chacha_AeadChachaX8664mainJniBridge_ringAeadChachaX8664mainEncryptExternChaCha20Ctr32Avx2(JNIEnv* km_env, jclass km_clazz, jlong out, jlong in, jlong inLen, jlong key, jlong counter) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__ChaCha20_ctr32_avx2((void*)(uintptr_t)out, (void*)(uintptr_t)in, (uint64_t)inLen, (void*)(uintptr_t)key, (void*)(uintptr_t)counter);
#else
    (void)out;
    (void)in;
    (void)inLen;
    (void)key;
    (void)counter;
    errno = ENOSYS;
#endif
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_aead_chacha_AeadChachaX8664mainJniBridge_ringAeadChachaX8664mainEncryptExternChaCha20Ctr32Ssse34x(JNIEnv* km_env, jclass km_clazz, jlong out, jlong in, jlong inLen, jlong key, jlong counter) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__ChaCha20_ctr32_ssse3_4x((void*)(uintptr_t)out, (void*)(uintptr_t)in, (uint64_t)inLen, (void*)(uintptr_t)key, (void*)(uintptr_t)counter);
#else
    (void)out;
    (void)in;
    (void)inLen;
    (void)key;
    (void)counter;
    errno = ENOSYS;
#endif
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_aead_chacha_AeadChachaX8664mainJniBridge_ringAeadChachaX8664mainEncryptExternChaCha20Ctr32Nohw(JNIEnv* km_env, jclass km_clazz, jlong out, jlong in, jlong inLen, jlong key, jlong counter) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__arm__) || defined(_M_ARM)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__ChaCha20_ctr32_nohw((void*)(uintptr_t)out, (void*)(uintptr_t)in, (uint64_t)inLen, (void*)(uintptr_t)key, (void*)(uintptr_t)counter);
#else
    (void)out;
    (void)in;
    (void)inLen;
    (void)key;
    (void)counter;
    errno = ENOSYS;
#endif
}

#endif /* defined(__x86_64__) || defined(_M_X64) */
