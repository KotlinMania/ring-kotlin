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
extern uint64_t ring_core_0_17_14__LIMBS_less_than(void*, void*, size_t);
extern uint64_t ring_core_0_17_14__LIMB_is_zero(uint64_t);
extern void ring_core_0_17_14__LIMBS_reduce_once(void*, void*, size_t);
extern void ring_core_0_17_14__LIMBS_add_mod(void*, void*, void*, void*, size_t);
extern void ring_core_0_17_14__LIMBS_shl_mod(void*, void*, void*, size_t);
extern uint64_t ring_core_0_17_14__LIMB_shr(uint64_t, size_t);

JNIEXPORT jlong JNICALL Java_io_github_kotlinmania_ring_limb_LimbJniBridge_ringLimbLimbsLessThanLimbsExternLimbsLessThan(JNIEnv* km_env, jclass km_clazz, jlong a, jlong b, jlong numLimbs) {
    (void)km_env;
    (void)km_clazz;
    uint64_t km_res = ring_core_0_17_14__LIMBS_less_than((void*)(uintptr_t)a, (void*)(uintptr_t)b, (uint64_t)numLimbs);
    return (jlong)km_res;
}

JNIEXPORT jlong JNICALL Java_io_github_kotlinmania_ring_limb_LimbJniBridge_ringLimbLimbIsZeroExternLimbIsZero(JNIEnv* km_env, jclass km_clazz, jlong limb) {
    (void)km_env;
    (void)km_clazz;
    uint64_t km_res = ring_core_0_17_14__LIMB_is_zero((uint64_t)limb);
    return (jlong)km_res;
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_limb_LimbJniBridge_ringLimbLimbsReduceOnceExternLimbsReduceOnce(JNIEnv* km_env, jclass km_clazz, jlong r, jlong m, jlong numLimbs) {
    (void)km_env;
    (void)km_clazz;
    ring_core_0_17_14__LIMBS_reduce_once((void*)(uintptr_t)r, (void*)(uintptr_t)m, (uint64_t)numLimbs);
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_limb_LimbJniBridge_ringLimbLimbsAddAssignModExternLimbsAddMod(JNIEnv* km_env, jclass km_clazz, jlong r, jlong a, jlong b, jlong m, jlong numLimbs) {
    (void)km_env;
    (void)km_clazz;
    ring_core_0_17_14__LIMBS_add_mod((void*)(uintptr_t)r, (void*)(uintptr_t)a, (void*)(uintptr_t)b, (void*)(uintptr_t)m, (uint64_t)numLimbs);
}

JNIEXPORT void JNICALL Java_io_github_kotlinmania_ring_limb_LimbJniBridge_ringLimbLimbsDoubleModExternLimbsShlMod(JNIEnv* km_env, jclass km_clazz, jlong r, jlong a, jlong m, jlong numLimbs) {
    (void)km_env;
    (void)km_clazz;
    ring_core_0_17_14__LIMBS_shl_mod((void*)(uintptr_t)r, (void*)(uintptr_t)a, (void*)(uintptr_t)m, (uint64_t)numLimbs);
}

JNIEXPORT jlong JNICALL Java_io_github_kotlinmania_ring_limb_LimbJniBridge_ringLimbLimbShr(JNIEnv* km_env, jclass km_clazz, jlong a, jlong shift) {
    (void)km_env;
    (void)km_clazz;
    uint64_t km_res = ring_core_0_17_14__LIMB_shr((uint64_t)a, (uint64_t)shift);
    return (jlong)km_res;
}

