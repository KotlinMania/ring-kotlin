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
extern void ring_core_0_17_14__p384_elem_mul_mont(void*, void*, void*);
extern void ring_core_0_17_14__p384_point_add(void*, void*, void*);
extern void ring_core_0_17_14__p384_point_mul(void*, void*, void*, void*);
extern void ring_core_0_17_14__p384_scalar_mul_mont(void*, void*, void*);

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_ec_suiteb_ops_p384_EcSuitebOpsP384JniBridge_ringEcSuitebOpsP384P384ElemMulMont(JNIEnv* km_env, jclass km_clazz, jlong r, jlong a, jlong b) {
    (void)km_env;
    (void)km_clazz;
    ring_core_0_17_14__p384_elem_mul_mont((void*)(uintptr_t)r, (void*)(uintptr_t)a, (void*)(uintptr_t)b);
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_ec_suiteb_ops_p384_EcSuitebOpsP384JniBridge_ringEcSuitebOpsP384P384PointAdd(JNIEnv* km_env, jclass km_clazz, jlong r, jlong a, jlong b) {
    (void)km_env;
    (void)km_clazz;
    ring_core_0_17_14__p384_point_add((void*)(uintptr_t)r, (void*)(uintptr_t)a, (void*)(uintptr_t)b);
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_ec_suiteb_ops_p384_EcSuitebOpsP384JniBridge_ringEcSuitebOpsP384P384PointMul(JNIEnv* km_env, jclass km_clazz, jlong r, jlong pScalar, jlong pX, jlong pY) {
    (void)km_env;
    (void)km_clazz;
    ring_core_0_17_14__p384_point_mul((void*)(uintptr_t)r, (void*)(uintptr_t)pScalar, (void*)(uintptr_t)pX, (void*)(uintptr_t)pY);
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_ec_suiteb_ops_p384_EcSuitebOpsP384JniBridge_ringEcSuitebOpsP384P384ScalarMulMont(JNIEnv* km_env, jclass km_clazz, jlong r, jlong a, jlong b) {
    (void)km_env;
    (void)km_clazz;
    ring_core_0_17_14__p384_scalar_mul_mont((void*)(uintptr_t)r, (void*)(uintptr_t)a, (void*)(uintptr_t)b);
}

