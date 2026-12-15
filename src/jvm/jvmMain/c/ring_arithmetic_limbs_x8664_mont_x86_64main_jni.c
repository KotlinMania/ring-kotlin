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
extern void ring_core_0_17_14__bn_mulx4x_mont(void*, void*, void*, void*, void*, uint64_t);
extern void ring_core_0_17_14__bn_mul4x_mont(void*, void*, void*, void*, void*, uint64_t);
extern void ring_core_0_17_14__bn_sqr8x_mont(void*, void*, uint64_t, void*, void*, uint64_t);
extern void ring_core_0_17_14__bn_scatter5(void*, uint64_t, void*, uint64_t);
extern void ring_core_0_17_14__bn_gather5(void*, uint64_t, void*, uint64_t);
extern void ring_core_0_17_14__bn_mul4x_mont_gather5(void*, void*, void*, void*, void*, uint64_t, uint64_t);
extern void ring_core_0_17_14__bn_mulx4x_mont_gather5(void*, void*, void*, void*, void*, uint64_t, uint64_t);
extern void ring_core_0_17_14__bn_power5_nohw(void*, void*, void*, void*, void*, uint64_t, uint64_t);
extern void ring_core_0_17_14__bn_powerx5(void*, void*, void*, void*, void*, uint64_t, uint64_t);

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_arithmetic_limbs_x8664_mont_ArithmeticLimbsX8664MontX8664mainJniBridge_ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMulx4xMont(JNIEnv* km_env, jclass km_clazz, jlong r, jlong a, jlong b, jlong n, jlong n0, jlong len) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_mulx4x_mont((void*)(uintptr_t)r, (void*)(uintptr_t)a, (void*)(uintptr_t)b, (void*)(uintptr_t)n, (void*)(uintptr_t)n0, (uint64_t)len);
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

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_arithmetic_limbs_x8664_mont_ArithmeticLimbsX8664MontX8664mainJniBridge_ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMul4xMont(JNIEnv* km_env, jclass km_clazz, jlong r, jlong a, jlong b, jlong n, jlong n0, jlong len) {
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

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_arithmetic_limbs_x8664_mont_ArithmeticLimbsX8664MontX8664mainJniBridge_ringArithmeticLimbsX8664MontX8664mainSqrMont5ExternBnSqr8xMont(JNIEnv* km_env, jclass km_clazz, jlong rp, jlong ap, jlong mulxAdxCapable, jlong np, jlong n0, jlong num) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_sqr8x_mont((void*)(uintptr_t)rp, (void*)(uintptr_t)ap, (uint64_t)mulxAdxCapable, (void*)(uintptr_t)np, (void*)(uintptr_t)n0, (uint64_t)num);
#else
    (void)rp;
    (void)ap;
    (void)mulxAdxCapable;
    (void)np;
    (void)n0;
    (void)num;
    errno = ENOSYS;
#endif
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_arithmetic_limbs_x8664_mont_ArithmeticLimbsX8664MontX8664mainJniBridge_ringArithmeticLimbsX8664MontX8664mainScatter5ExternBnScatter5(JNIEnv* km_env, jclass km_clazz, jlong inp, jlong num, jlong table, jlong power) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_scatter5((void*)(uintptr_t)inp, (uint64_t)num, (void*)(uintptr_t)table, (uint64_t)power);
#else
    (void)inp;
    (void)num;
    (void)table;
    (void)power;
    errno = ENOSYS;
#endif
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_arithmetic_limbs_x8664_mont_ArithmeticLimbsX8664MontX8664mainJniBridge_ringArithmeticLimbsX8664MontX8664mainGather5ExternBnGather5(JNIEnv* km_env, jclass km_clazz, jlong out, jlong num, jlong table, jlong power) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_gather5((void*)(uintptr_t)out, (uint64_t)num, (void*)(uintptr_t)table, (uint64_t)power);
#else
    (void)out;
    (void)num;
    (void)table;
    (void)power;
    errno = ENOSYS;
#endif
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_arithmetic_limbs_x8664_mont_ArithmeticLimbsX8664MontX8664mainJniBridge_ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMul4xMontGather5(JNIEnv* km_env, jclass km_clazz, jlong rp, jlong ap, jlong table, jlong np, jlong n0, jlong num, jlong power) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_mul4x_mont_gather5((void*)(uintptr_t)rp, (void*)(uintptr_t)ap, (void*)(uintptr_t)table, (void*)(uintptr_t)np, (void*)(uintptr_t)n0, (uint64_t)num, (uint64_t)power);
#else
    (void)rp;
    (void)ap;
    (void)table;
    (void)np;
    (void)n0;
    (void)num;
    (void)power;
    errno = ENOSYS;
#endif
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_arithmetic_limbs_x8664_mont_ArithmeticLimbsX8664MontX8664mainJniBridge_ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMulx4xMontGather5(JNIEnv* km_env, jclass km_clazz, jlong rp, jlong ap, jlong table, jlong np, jlong n0, jlong num, jlong power) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_mulx4x_mont_gather5((void*)(uintptr_t)rp, (void*)(uintptr_t)ap, (void*)(uintptr_t)table, (void*)(uintptr_t)np, (void*)(uintptr_t)n0, (uint64_t)num, (uint64_t)power);
#else
    (void)rp;
    (void)ap;
    (void)table;
    (void)np;
    (void)n0;
    (void)num;
    (void)power;
    errno = ENOSYS;
#endif
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_arithmetic_limbs_x8664_mont_ArithmeticLimbsX8664MontX8664mainJniBridge_ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPower5Nohw(JNIEnv* km_env, jclass km_clazz, jlong rp, jlong ap, jlong table, jlong np, jlong n0, jlong num, jlong power) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_power5_nohw((void*)(uintptr_t)rp, (void*)(uintptr_t)ap, (void*)(uintptr_t)table, (void*)(uintptr_t)np, (void*)(uintptr_t)n0, (uint64_t)num, (uint64_t)power);
#else
    (void)rp;
    (void)ap;
    (void)table;
    (void)np;
    (void)n0;
    (void)num;
    (void)power;
    errno = ENOSYS;
#endif
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_arithmetic_limbs_x8664_mont_ArithmeticLimbsX8664MontX8664mainJniBridge_ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPowerx5(JNIEnv* km_env, jclass km_clazz, jlong rp, jlong ap, jlong table, jlong np, jlong n0, jlong num, jlong power) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_powerx5((void*)(uintptr_t)rp, (void*)(uintptr_t)ap, (void*)(uintptr_t)table, (void*)(uintptr_t)np, (void*)(uintptr_t)n0, (uint64_t)num, (uint64_t)power);
#else
    (void)rp;
    (void)ap;
    (void)table;
    (void)np;
    (void)n0;
    (void)num;
    (void)power;
    errno = ENOSYS;
#endif
}

#endif /* defined(__x86_64__) || defined(_M_X64) */
