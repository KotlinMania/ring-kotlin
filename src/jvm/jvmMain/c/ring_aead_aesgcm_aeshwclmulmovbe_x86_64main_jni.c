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
extern uint64_t ring_core_0_17_14__aesni_gcm_encrypt(void*, void*, uint64_t, void*, void*, void*, void*);
extern uint64_t ring_core_0_17_14__aesni_gcm_decrypt(void*, void*, uint64_t, void*, void*, void*, void*);

JNIEXPORT jlong JNICALL Java_io_github_kotlinmania_ring_aead_aesgcm_aeshwclmulmovbe_AeadAesgcmAeshwclmulmovbeX8664mainJniBridge_ringAeadAesgcmAeshwclmulmovbeX8664mainSealExternAesniGcmEncrypt(JNIEnv* km_env, jclass km_clazz, jlong input, jlong output, jlong len, jlong key, jlong ivec, jlong htable, jlong xi) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__x86_64__) || defined(_M_X64))
    uint64_t km_res = ring_core_0_17_14__aesni_gcm_encrypt((void*)(uintptr_t)input, (void*)(uintptr_t)output, (uint64_t)len, (void*)(uintptr_t)key, (void*)(uintptr_t)ivec, (void*)(uintptr_t)htable, (void*)(uintptr_t)xi);
#else
    (void)input;
    (void)output;
    (void)len;
    (void)key;
    (void)ivec;
    (void)htable;
    (void)xi;
    errno = ENOSYS;
    uint64_t km_res = 0;
#endif
    return (jlong)km_res;
}

JNIEXPORT jlong JNICALL Java_io_github_kotlinmania_ring_aead_aesgcm_aeshwclmulmovbe_AeadAesgcmAeshwclmulmovbeX8664mainJniBridge_ringAeadAesgcmAeshwclmulmovbeX8664mainOpenExternAesniGcmDecrypt(JNIEnv* km_env, jclass km_clazz, jlong input, jlong output, jlong len, jlong key, jlong ivec, jlong htable, jlong xi) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__x86_64__) || defined(_M_X64))
    uint64_t km_res = ring_core_0_17_14__aesni_gcm_decrypt((void*)(uintptr_t)input, (void*)(uintptr_t)output, (uint64_t)len, (void*)(uintptr_t)key, (void*)(uintptr_t)ivec, (void*)(uintptr_t)htable, (void*)(uintptr_t)xi);
#else
    (void)input;
    (void)output;
    (void)len;
    (void)key;
    (void)ivec;
    (void)htable;
    (void)xi;
    errno = ENOSYS;
    uint64_t km_res = 0;
#endif
    return (jlong)km_res;
}

#endif /* defined(__x86_64__) || defined(_M_X64) */
