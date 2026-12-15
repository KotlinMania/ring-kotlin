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
extern int32_t ring_core_0_17_14__aes_nohw_set_encrypt_key(void*, int, void*);
extern void ring_core_0_17_14__aes_nohw_encrypt(void*, void*, void*);
extern void ring_core_0_17_14__aes_nohw_ctr32_encrypt_blocks(void*, void*, uint64_t, void*, void*);

JNIEXPORT jint JNICALL Java_io_github_kotlinmania_ring_aead_aes_fallback_AeadAesFallbackJniBridge_ringAeadAesFallbackNewExternAesNohwSetEncryptKey(JNIEnv* km_env, jclass km_clazz, jlong userKey, jlong bits, jlong key) {
    (void)km_env;
    (void)km_clazz;
    int32_t km_res = ring_core_0_17_14__aes_nohw_set_encrypt_key((void*)(uintptr_t)userKey, *(int*)(void*)(uintptr_t)bits, (void*)(uintptr_t)key);
    return (jint)km_res;
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_aead_aes_fallback_AeadAesFallbackJniBridge_ringAeadAesFallbackEncryptBlockExternAesNohwEncrypt(JNIEnv* km_env, jclass km_clazz, jlong a, jlong r, jlong key) {
    (void)km_env;
    (void)km_clazz;
    ring_core_0_17_14__aes_nohw_encrypt((void*)(uintptr_t)a, (void*)(uintptr_t)r, (void*)(uintptr_t)key);
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_aead_aes_fallback_AeadAesFallbackJniBridge_ringAeadAesFallbackCtr32EncryptWithinExternAesNohwCtr32EncryptBlocks(JNIEnv* km_env, jclass km_clazz, jlong input, jlong output, jlong blocks, jlong key, jlong ivec) {
    (void)km_env;
    (void)km_clazz;
    ring_core_0_17_14__aes_nohw_ctr32_encrypt_blocks((void*)(uintptr_t)input, (void*)(uintptr_t)output, (uint64_t)blocks, (void*)(uintptr_t)key, (void*)(uintptr_t)ivec);
}

