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
extern int32_t ring_core_0_17_14__aes_hw_set_encrypt_key_alt(void*, int, void*);
extern int32_t ring_core_0_17_14__aes_hw_set_encrypt_key_base(void*, int, void*);
extern void ring_core_0_17_14__aes_hw_ctr32_encrypt_blocks(void*, void*, uint64_t, void*, void*);

JNIEXPORT jint JNICALL Java_io_github_kotlinmania_ring_aead_aes_hw_AeadAesHwX8664mainJniBridge_ringAeadAesHwX8664mainNewExternAesHwSetEncryptKeyAlt(JNIEnv* km_env, jclass km_clazz, jlong userKey, jlong bits, jlong key) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__i386__) || defined(_M_IX86)) || (defined(__x86_64__) || defined(_M_X64))
    int32_t km_res = ring_core_0_17_14__aes_hw_set_encrypt_key_alt((void*)(uintptr_t)userKey, *(int*)(void*)(uintptr_t)bits, (void*)(uintptr_t)key);
#else
    (void)userKey;
    (void)bits;
    (void)key;
    errno = ENOSYS;
    int32_t km_res = -1;
#endif
    return (jint)km_res;
}

JNIEXPORT jint JNICALL Java_io_github_kotlinmania_ring_aead_aes_hw_AeadAesHwX8664mainJniBridge_ringAeadAesHwX8664mainNewExternAesHwSetEncryptKeyBase(JNIEnv* km_env, jclass km_clazz, jlong userKey, jlong bits, jlong key) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__i386__) || defined(_M_IX86)) || (defined(__x86_64__) || defined(_M_X64))
    int32_t km_res = ring_core_0_17_14__aes_hw_set_encrypt_key_base((void*)(uintptr_t)userKey, *(int*)(void*)(uintptr_t)bits, (void*)(uintptr_t)key);
#else
    (void)userKey;
    (void)bits;
    (void)key;
    errno = ENOSYS;
    int32_t km_res = -1;
#endif
    return (jint)km_res;
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_aead_aes_hw_AeadAesHwX8664mainJniBridge_ringAeadAesHwX8664mainCtr32EncryptWithinExternAesHwCtr32EncryptBlocks(JNIEnv* km_env, jclass km_clazz, jlong input, jlong output, jlong blocks, jlong key, jlong ivec) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__i386__) || defined(_M_IX86)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__aes_hw_ctr32_encrypt_blocks((void*)(uintptr_t)input, (void*)(uintptr_t)output, (uint64_t)blocks, (void*)(uintptr_t)key, (void*)(uintptr_t)ivec);
#else
    (void)input;
    (void)output;
    (void)blocks;
    (void)key;
    (void)ivec;
    errno = ENOSYS;
#endif
}

#endif /* defined(__x86_64__) || defined(_M_X64) */
