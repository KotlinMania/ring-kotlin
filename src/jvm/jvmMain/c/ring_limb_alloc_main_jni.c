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
extern uint64_t ring_core_0_17_14__LIMBS_window5_split_window(uint64_t, uint64_t, size_t);
extern uint64_t ring_core_0_17_14__LIMBS_window5_unsplit_window(uint64_t, size_t);

JNIEXPORT jlong JNICALL Java_io_github_kotlinmania_ring_limb_LimbAllocMainJniBridge_ringLimbAllocMainFold5BitWindowsExternLimbsWindow5SplitWindow(JNIEnv* km_env, jclass km_clazz, jlong lowerLimb, jlong higherLimb, jlong indexWithinWord) {
    (void)km_env;
    (void)km_clazz;
    uint64_t km_res = ring_core_0_17_14__LIMBS_window5_split_window((uint64_t)lowerLimb, (uint64_t)higherLimb, (uint64_t)indexWithinWord);
    return (jlong)km_res;
}

JNIEXPORT jlong JNICALL Java_io_github_kotlinmania_ring_limb_LimbAllocMainJniBridge_ringLimbAllocMainFold5BitWindowsExternLimbsWindow5UnsplitWindow(JNIEnv* km_env, jclass km_clazz, jlong limb, jlong indexWithinWord) {
    (void)km_env;
    (void)km_clazz;
    uint64_t km_res = ring_core_0_17_14__LIMBS_window5_unsplit_window((uint64_t)limb, (uint64_t)indexWithinWord);
    return (jlong)km_res;
}

