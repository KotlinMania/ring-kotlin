#ifndef _GNU_SOURCE
#define _GNU_SOURCE
#endif
#include "aead_chacha20poly1305_integrated_x86_64main_wrapper.h"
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

void ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealAvx2(void* outCiphertext, void* plaintext, uint64_t plaintextLen, void* ad, uint64_t adLen, void* data) {
    typedef void (*km_fn_t)(void*, void*, uint64_t, void*, uint64_t, void*);
    static km_fn_t km_fn_ptr = NULL;
#ifdef _WIN32
    if (km_fn_ptr == NULL) {
        HMODULE km_h_msvcrt = GetModuleHandleA("msvcrt.dll");
        if (km_h_msvcrt == NULL) km_h_msvcrt = LoadLibraryA("msvcrt.dll");
        if (km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "ring_core_0_17_14__chacha20_poly1305_seal_avx2");
        if (km_fn_ptr == NULL && km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "_ring_core_0_17_14__chacha20_poly1305_seal_avx2");
        if (km_fn_ptr == NULL) {
            HMODULE km_h_ucrt = GetModuleHandleA("ucrtbase.dll");
            if (km_h_ucrt == NULL) km_h_ucrt = LoadLibraryA("ucrtbase.dll");
            if (km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "ring_core_0_17_14__chacha20_poly1305_seal_avx2");
            if (km_fn_ptr == NULL && km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "_ring_core_0_17_14__chacha20_poly1305_seal_avx2");
        }
    }
#else
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "ring_core_0_17_14__chacha20_poly1305_seal_avx2");
    }
#endif
    if (km_fn_ptr != NULL) {
        km_fn_ptr(outCiphertext, plaintext, plaintextLen, ad, adLen, data);
        return;
    }
    errno = ENOSYS;
}

void ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealSse41(void* outCiphertext, void* plaintext, uint64_t plaintextLen, void* ad, uint64_t adLen, void* data) {
    typedef void (*km_fn_t)(void*, void*, uint64_t, void*, uint64_t, void*);
    static km_fn_t km_fn_ptr = NULL;
#ifdef _WIN32
    if (km_fn_ptr == NULL) {
        HMODULE km_h_msvcrt = GetModuleHandleA("msvcrt.dll");
        if (km_h_msvcrt == NULL) km_h_msvcrt = LoadLibraryA("msvcrt.dll");
        if (km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "ring_core_0_17_14__chacha20_poly1305_seal_sse41");
        if (km_fn_ptr == NULL && km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "_ring_core_0_17_14__chacha20_poly1305_seal_sse41");
        if (km_fn_ptr == NULL) {
            HMODULE km_h_ucrt = GetModuleHandleA("ucrtbase.dll");
            if (km_h_ucrt == NULL) km_h_ucrt = LoadLibraryA("ucrtbase.dll");
            if (km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "ring_core_0_17_14__chacha20_poly1305_seal_sse41");
            if (km_fn_ptr == NULL && km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "_ring_core_0_17_14__chacha20_poly1305_seal_sse41");
        }
    }
#else
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "ring_core_0_17_14__chacha20_poly1305_seal_sse41");
    }
#endif
    if (km_fn_ptr != NULL) {
        km_fn_ptr(outCiphertext, plaintext, plaintextLen, ad, adLen, data);
        return;
    }
    errno = ENOSYS;
}

void ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenAvx2(void* outPlaintext, void* ciphertext, uint64_t plaintextLen, void* ad, uint64_t adLen, void* data) {
    typedef void (*km_fn_t)(void*, void*, uint64_t, void*, uint64_t, void*);
    static km_fn_t km_fn_ptr = NULL;
#ifdef _WIN32
    if (km_fn_ptr == NULL) {
        HMODULE km_h_msvcrt = GetModuleHandleA("msvcrt.dll");
        if (km_h_msvcrt == NULL) km_h_msvcrt = LoadLibraryA("msvcrt.dll");
        if (km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "ring_core_0_17_14__chacha20_poly1305_open_avx2");
        if (km_fn_ptr == NULL && km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "_ring_core_0_17_14__chacha20_poly1305_open_avx2");
        if (km_fn_ptr == NULL) {
            HMODULE km_h_ucrt = GetModuleHandleA("ucrtbase.dll");
            if (km_h_ucrt == NULL) km_h_ucrt = LoadLibraryA("ucrtbase.dll");
            if (km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "ring_core_0_17_14__chacha20_poly1305_open_avx2");
            if (km_fn_ptr == NULL && km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "_ring_core_0_17_14__chacha20_poly1305_open_avx2");
        }
    }
#else
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "ring_core_0_17_14__chacha20_poly1305_open_avx2");
    }
#endif
    if (km_fn_ptr != NULL) {
        km_fn_ptr(outPlaintext, ciphertext, plaintextLen, ad, adLen, data);
        return;
    }
    errno = ENOSYS;
}

void ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenSse41(void* outPlaintext, void* ciphertext, uint64_t plaintextLen, void* ad, uint64_t adLen, void* data) {
    typedef void (*km_fn_t)(void*, void*, uint64_t, void*, uint64_t, void*);
    static km_fn_t km_fn_ptr = NULL;
#ifdef _WIN32
    if (km_fn_ptr == NULL) {
        HMODULE km_h_msvcrt = GetModuleHandleA("msvcrt.dll");
        if (km_h_msvcrt == NULL) km_h_msvcrt = LoadLibraryA("msvcrt.dll");
        if (km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "ring_core_0_17_14__chacha20_poly1305_open_sse41");
        if (km_fn_ptr == NULL && km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "_ring_core_0_17_14__chacha20_poly1305_open_sse41");
        if (km_fn_ptr == NULL) {
            HMODULE km_h_ucrt = GetModuleHandleA("ucrtbase.dll");
            if (km_h_ucrt == NULL) km_h_ucrt = LoadLibraryA("ucrtbase.dll");
            if (km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "ring_core_0_17_14__chacha20_poly1305_open_sse41");
            if (km_fn_ptr == NULL && km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "_ring_core_0_17_14__chacha20_poly1305_open_sse41");
        }
    }
#else
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "ring_core_0_17_14__chacha20_poly1305_open_sse41");
    }
#endif
    if (km_fn_ptr != NULL) {
        km_fn_ptr(outPlaintext, ciphertext, plaintextLen, ad, adLen, data);
        return;
    }
    errno = ENOSYS;
}

