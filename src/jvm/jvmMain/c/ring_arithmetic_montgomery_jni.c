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
extern void ring_core_0_17_14__bn_mul4x_mont(void*, void*, void*, void*, void*, uint64_t);
extern void ring_core_0_17_14__bn_mul_mont_nohw(void*, void*, void*, void*, void*, uint64_t);
extern int32_t ring_core_0_17_14__bn_from_montgomery_in_place(void*, uint64_t, void*, uint64_t, void*, uint64_t, void*);
extern uint64_t ring_core_0_17_14__limbs_mul_add_limb(void*, void*, uint64_t, uint64_t);

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_arithmetic_montgomery_ArithmeticMontgomeryJniBridge_ringArithmeticMontgomeryLimbsMulMontExternBnMul4xMont(JNIEnv* km_env, jclass km_clazz, jlong r, jlong a, jlong b, jlong n, jlong n0, jlong len) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_mul4x_mont((void*)(uintptr_t)r, (void*)(uintptr_t)a, (void*)(uintptr_t)b, (void*)(uintptr_t)n, (void*)(uintptr_t)n0, (uint64_t)len);
#else
    (void)r;
    (void)a;
    (void)b;
    (void)n;
    (void)n0;
    (void)len;
    errno = ENOSYS;
#endif
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_arithmetic_montgomery_ArithmeticMontgomeryJniBridge_ringArithmeticMontgomeryLimbsMulMontExternBnMulMontNohw(JNIEnv* km_env, jclass km_clazz, jlong r, jlong a, jlong b, jlong n, jlong n0, jlong len) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__arm__) || defined(_M_ARM)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_mul_mont_nohw((void*)(uintptr_t)r, (void*)(uintptr_t)a, (void*)(uintptr_t)b, (void*)(uintptr_t)n, (void*)(uintptr_t)n0, (uint64_t)len);
#else
    (void)r;
    (void)a;
    (void)b;
    (void)n;
    (void)n0;
    (void)len;
    errno = ENOSYS;
#endif
}

JNIEXPORT jint JNICALL Java_io_github_kotlinmania_ring_arithmetic_montgomery_ArithmeticMontgomeryJniBridge_ringArithmeticMontgomeryLimbsFromMontInPlaceExternBnFromMontgomeryInPlace(JNIEnv* km_env, jclass km_clazz, jlong r, jlong numR, jlong a, jlong numA, jlong n, jlong numN, jlong n0) {
    (void)km_env;
    (void)km_clazz;
    int32_t km_res = ring_core_0_17_14__bn_from_montgomery_in_place((void*)(uintptr_t)r, (uint64_t)numR, (void*)(uintptr_t)a, (uint64_t)numA, (void*)(uintptr_t)n, (uint64_t)numN, (void*)(uintptr_t)n0);
    return (jint)km_res;
}

JNIEXPORT jlong JNICALL Java_io_github_kotlinmania_ring_arithmetic_montgomery_ArithmeticMontgomeryJniBridge_ringArithmeticMontgomeryLimbsMulAddLimb(JNIEnv* km_env, jclass km_clazz, jlong r, jlong a, jlong b, jlong numLimbs) {
    (void)km_env;
    (void)km_clazz;
    uint64_t km_res = ring_core_0_17_14__limbs_mul_add_limb((void*)(uintptr_t)r, (void*)(uintptr_t)a, (uint64_t)b, (uint64_t)numLimbs);
    return (jlong)km_res;
}

