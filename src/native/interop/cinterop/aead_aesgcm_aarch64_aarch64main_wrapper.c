#ifndef _GNU_SOURCE
#define _GNU_SOURCE
#endif
#include "aead_aesgcm_aarch64_aarch64main_wrapper.h"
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

void ringAeadAesgcmAarch64Aarch64mainSealWholeExternAesGcmEncKernel(void* input, uint64_t inBits, void* output, void* xi, void* ivec, void* key, void* htable) {
    typedef void (*km_fn_t)(void*, uint64_t, void*, void*, void*, void*, void*);
    static km_fn_t km_fn_ptr = NULL;
#ifdef _WIN32
    if (km_fn_ptr == NULL) {
        HMODULE km_h_msvcrt = GetModuleHandleA("msvcrt.dll");
        if (km_h_msvcrt == NULL) km_h_msvcrt = LoadLibraryA("msvcrt.dll");
        if (km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "ring_core_0_17_14__aes_gcm_enc_kernel");
        if (km_fn_ptr == NULL && km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "_ring_core_0_17_14__aes_gcm_enc_kernel");
        if (km_fn_ptr == NULL) {
            HMODULE km_h_ucrt = GetModuleHandleA("ucrtbase.dll");
            if (km_h_ucrt == NULL) km_h_ucrt = LoadLibraryA("ucrtbase.dll");
            if (km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "ring_core_0_17_14__aes_gcm_enc_kernel");
            if (km_fn_ptr == NULL && km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "_ring_core_0_17_14__aes_gcm_enc_kernel");
        }
    }
#else
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "ring_core_0_17_14__aes_gcm_enc_kernel");
    }
#endif
    if (km_fn_ptr != NULL) {
        km_fn_ptr(input, inBits, output, xi, ivec, key, htable);
        return;
    }
    errno = ENOSYS;
}

void ringAeadAesgcmAarch64Aarch64mainOpenWholeExternAesGcmDecKernel(void* input, uint64_t inBits, void* output, void* xi, void* ivec, void* key, void* htable) {
    typedef void (*km_fn_t)(void*, uint64_t, void*, void*, void*, void*, void*);
    static km_fn_t km_fn_ptr = NULL;
#ifdef _WIN32
    if (km_fn_ptr == NULL) {
        HMODULE km_h_msvcrt = GetModuleHandleA("msvcrt.dll");
        if (km_h_msvcrt == NULL) km_h_msvcrt = LoadLibraryA("msvcrt.dll");
        if (km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "ring_core_0_17_14__aes_gcm_dec_kernel");
        if (km_fn_ptr == NULL && km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "_ring_core_0_17_14__aes_gcm_dec_kernel");
        if (km_fn_ptr == NULL) {
            HMODULE km_h_ucrt = GetModuleHandleA("ucrtbase.dll");
            if (km_h_ucrt == NULL) km_h_ucrt = LoadLibraryA("ucrtbase.dll");
            if (km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "ring_core_0_17_14__aes_gcm_dec_kernel");
            if (km_fn_ptr == NULL && km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "_ring_core_0_17_14__aes_gcm_dec_kernel");
        }
    }
#else
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "ring_core_0_17_14__aes_gcm_dec_kernel");
    }
#endif
    if (km_fn_ptr != NULL) {
        km_fn_ptr(input, inBits, output, xi, ivec, key, htable);
        return;
    }
    errno = ENOSYS;
}

