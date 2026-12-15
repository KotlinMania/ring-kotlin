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
extern void ring_core_0_17_14__x25519_public_from_private_generic_masked(void*, void*, int32_t);
extern void ring_core_0_17_14__x25519_scalar_mult_generic_masked(void*, void*, void*);
extern void ring_core_0_17_14__x25519_scalar_mult_adx(void*, void*, void*);

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_ec_curve25519_x25519_EcCurve25519X25519JniBridge_ringEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(JNIEnv* km_env, jclass km_clazz, jlong publicKeyOut, jlong privateKey, jint useAdx) {
    (void)km_env;
    (void)km_clazz;
    ring_core_0_17_14__x25519_public_from_private_generic_masked((void*)(uintptr_t)publicKeyOut, (void*)(uintptr_t)privateKey, (int32_t)useAdx);
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_ec_curve25519_x25519_EcCurve25519X25519JniBridge_ringEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked(JNIEnv* km_env, jclass km_clazz, jlong out, jlong scalar, jlong point) {
    (void)km_env;
    (void)km_clazz;
    ring_core_0_17_14__x25519_scalar_mult_generic_masked((void*)(uintptr_t)out, (void*)(uintptr_t)scalar, (void*)(uintptr_t)point);
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_ec_curve25519_x25519_EcCurve25519X25519JniBridge_ringEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx(JNIEnv* km_env, jclass km_clazz, jlong out, jlong scalar, jlong point) {
    (void)km_env;
    (void)km_clazz;
#if (defined(__x86_64__) || defined(_M_X64)) && !defined(_WIN32)
    ring_core_0_17_14__x25519_scalar_mult_adx((void*)(uintptr_t)out, (void*)(uintptr_t)scalar, (void*)(uintptr_t)point);
#else
    (void)out;
    (void)scalar;
    (void)point;
    errno = ENOSYS;
#endif
}

