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
extern void ring_core_0_17_14__x25519_ge_scalarmult_base(void*, void*, int32_t);
extern void ring_core_0_17_14__x25519_fe_invert(void*, void*);
extern uint8_t ring_core_0_17_14__x25519_fe_isnegative(void*);
extern void ring_core_0_17_14__x25519_fe_mul_ttt(void*, void*, void*);
extern void ring_core_0_17_14__x25519_fe_neg(void*);
extern void ring_core_0_17_14__x25519_fe_tobytes(void*, void*);
extern int ring_core_0_17_14__x25519_ge_frombytes_vartime(void*, void*);

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_ec_curve25519_ops_EcCurve25519OpsJniBridge_ringEcCurve25519OpsFromScalarmultBaseExternX25519GeScalarmultBase(JNIEnv* km_env, jclass km_clazz, jlong h, jlong a, jint hasFe25519Adx) {
    (void)km_env;
    (void)km_clazz;
    ring_core_0_17_14__x25519_ge_scalarmult_base((void*)(uintptr_t)h, (void*)(uintptr_t)a, (int32_t)hasFe25519Adx);
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_ec_curve25519_ops_EcCurve25519OpsJniBridge_ringEcCurve25519OpsX25519FeInvert(JNIEnv* km_env, jclass km_clazz, jlong out, jlong z) {
    (void)km_env;
    (void)km_clazz;
    ring_core_0_17_14__x25519_fe_invert((void*)(uintptr_t)out, (void*)(uintptr_t)z);
}

JNIEXPORT jbyte JNICALL Java_io_github_kotlinmania_ring_ec_curve25519_ops_EcCurve25519OpsJniBridge_ringEcCurve25519OpsX25519FeIsnegative(JNIEnv* km_env, jclass km_clazz, jlong elem) {
    (void)km_env;
    (void)km_clazz;
    uint8_t km_res = ring_core_0_17_14__x25519_fe_isnegative((void*)(uintptr_t)elem);
    return (jbyte)km_res;
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_ec_curve25519_ops_EcCurve25519OpsJniBridge_ringEcCurve25519OpsX25519FeMulTtt(JNIEnv* km_env, jclass km_clazz, jlong h, jlong f, jlong g) {
    (void)km_env;
    (void)km_clazz;
    ring_core_0_17_14__x25519_fe_mul_ttt((void*)(uintptr_t)h, (void*)(uintptr_t)f, (void*)(uintptr_t)g);
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_ec_curve25519_ops_EcCurve25519OpsJniBridge_ringEcCurve25519OpsX25519FeNeg(JNIEnv* km_env, jclass km_clazz, jlong f) {
    (void)km_env;
    (void)km_clazz;
    ring_core_0_17_14__x25519_fe_neg((void*)(uintptr_t)f);
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_ec_curve25519_ops_EcCurve25519OpsJniBridge_ringEcCurve25519OpsX25519FeTobytes(JNIEnv* km_env, jclass km_clazz, jlong bytes, jlong elem) {
    (void)km_env;
    (void)km_clazz;
    ring_core_0_17_14__x25519_fe_tobytes((void*)(uintptr_t)bytes, (void*)(uintptr_t)elem);
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_ec_curve25519_ops_EcCurve25519OpsJniBridge_ringEcCurve25519OpsX25519GeFrombytesVartime(JNIEnv* km_env, jclass km_clazz, jlong h, jlong s, jlong km_ret) {
    (void)km_env;
    (void)km_clazz;
    *(int*)(void*)(uintptr_t)km_ret = ring_core_0_17_14__x25519_ge_frombytes_vartime((void*)(uintptr_t)h, (void*)(uintptr_t)s);
}

