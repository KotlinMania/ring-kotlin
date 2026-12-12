#ifndef _GNU_SOURCE
#define _GNU_SOURCE
#endif
#include "arithmetic_limbs_x8664_mont_x86_64main_wrapper.h"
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

void ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMulx4xMont(void* r, void* a, void* b, void* n, void* n0, uint64_t len) {
    typedef void (*km_fn_t)(void*, void*, void*, void*, void*, uint64_t);
    static km_fn_t km_fn_ptr = NULL;
#ifdef _WIN32
    if (km_fn_ptr == NULL) {
        HMODULE km_h_msvcrt = GetModuleHandleA("msvcrt.dll");
        if (km_h_msvcrt == NULL) km_h_msvcrt = LoadLibraryA("msvcrt.dll");
        if (km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "ring_core_0_17_14__bn_mulx4x_mont");
        if (km_fn_ptr == NULL && km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "_ring_core_0_17_14__bn_mulx4x_mont");
        if (km_fn_ptr == NULL) {
            HMODULE km_h_ucrt = GetModuleHandleA("ucrtbase.dll");
            if (km_h_ucrt == NULL) km_h_ucrt = LoadLibraryA("ucrtbase.dll");
            if (km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "ring_core_0_17_14__bn_mulx4x_mont");
            if (km_fn_ptr == NULL && km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "_ring_core_0_17_14__bn_mulx4x_mont");
        }
    }
#else
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "ring_core_0_17_14__bn_mulx4x_mont");
    }
#endif
    if (km_fn_ptr != NULL) {
        km_fn_ptr(r, a, b, n, n0, len);
        return;
    }
    errno = ENOSYS;
}

void ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMul4xMont(void* r, void* a, void* b, void* n, void* n0, uint64_t len) {
    typedef void (*km_fn_t)(void*, void*, void*, void*, void*, uint64_t);
    static km_fn_t km_fn_ptr = NULL;
#ifdef _WIN32
    if (km_fn_ptr == NULL) {
        HMODULE km_h_msvcrt = GetModuleHandleA("msvcrt.dll");
        if (km_h_msvcrt == NULL) km_h_msvcrt = LoadLibraryA("msvcrt.dll");
        if (km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "ring_core_0_17_14__bn_mul4x_mont");
        if (km_fn_ptr == NULL && km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "_ring_core_0_17_14__bn_mul4x_mont");
        if (km_fn_ptr == NULL) {
            HMODULE km_h_ucrt = GetModuleHandleA("ucrtbase.dll");
            if (km_h_ucrt == NULL) km_h_ucrt = LoadLibraryA("ucrtbase.dll");
            if (km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "ring_core_0_17_14__bn_mul4x_mont");
            if (km_fn_ptr == NULL && km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "_ring_core_0_17_14__bn_mul4x_mont");
        }
    }
#else
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "ring_core_0_17_14__bn_mul4x_mont");
    }
#endif
    if (km_fn_ptr != NULL) {
        km_fn_ptr(r, a, b, n, n0, len);
        return;
    }
    errno = ENOSYS;
}

void ringArithmeticLimbsX8664MontX8664mainSqrMont5ExternBnSqr8xMont(void* rp, void* ap, uint64_t mulxAdxCapable, void* np, void* n0, uint64_t num) {
    typedef void (*km_fn_t)(void*, void*, uint64_t, void*, void*, uint64_t);
    static km_fn_t km_fn_ptr = NULL;
#ifdef _WIN32
    if (km_fn_ptr == NULL) {
        HMODULE km_h_msvcrt = GetModuleHandleA("msvcrt.dll");
        if (km_h_msvcrt == NULL) km_h_msvcrt = LoadLibraryA("msvcrt.dll");
        if (km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "ring_core_0_17_14__bn_sqr8x_mont");
        if (km_fn_ptr == NULL && km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "_ring_core_0_17_14__bn_sqr8x_mont");
        if (km_fn_ptr == NULL) {
            HMODULE km_h_ucrt = GetModuleHandleA("ucrtbase.dll");
            if (km_h_ucrt == NULL) km_h_ucrt = LoadLibraryA("ucrtbase.dll");
            if (km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "ring_core_0_17_14__bn_sqr8x_mont");
            if (km_fn_ptr == NULL && km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "_ring_core_0_17_14__bn_sqr8x_mont");
        }
    }
#else
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "ring_core_0_17_14__bn_sqr8x_mont");
    }
#endif
    if (km_fn_ptr != NULL) {
        km_fn_ptr(rp, ap, mulxAdxCapable, np, n0, num);
        return;
    }
    errno = ENOSYS;
}

void ringArithmeticLimbsX8664MontX8664mainScatter5ExternBnScatter5(void* inp, uint64_t num, void* table, uint64_t power) {
    typedef void (*km_fn_t)(void*, uint64_t, void*, uint64_t);
    static km_fn_t km_fn_ptr = NULL;
#ifdef _WIN32
    if (km_fn_ptr == NULL) {
        HMODULE km_h_msvcrt = GetModuleHandleA("msvcrt.dll");
        if (km_h_msvcrt == NULL) km_h_msvcrt = LoadLibraryA("msvcrt.dll");
        if (km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "ring_core_0_17_14__bn_scatter5");
        if (km_fn_ptr == NULL && km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "_ring_core_0_17_14__bn_scatter5");
        if (km_fn_ptr == NULL) {
            HMODULE km_h_ucrt = GetModuleHandleA("ucrtbase.dll");
            if (km_h_ucrt == NULL) km_h_ucrt = LoadLibraryA("ucrtbase.dll");
            if (km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "ring_core_0_17_14__bn_scatter5");
            if (km_fn_ptr == NULL && km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "_ring_core_0_17_14__bn_scatter5");
        }
    }
#else
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "ring_core_0_17_14__bn_scatter5");
    }
#endif
    if (km_fn_ptr != NULL) {
        km_fn_ptr(inp, num, table, power);
        return;
    }
    errno = ENOSYS;
}

void ringArithmeticLimbsX8664MontX8664mainGather5ExternBnGather5(void* out, uint64_t num, void* table, uint64_t power) {
    typedef void (*km_fn_t)(void*, uint64_t, void*, uint64_t);
    static km_fn_t km_fn_ptr = NULL;
#ifdef _WIN32
    if (km_fn_ptr == NULL) {
        HMODULE km_h_msvcrt = GetModuleHandleA("msvcrt.dll");
        if (km_h_msvcrt == NULL) km_h_msvcrt = LoadLibraryA("msvcrt.dll");
        if (km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "ring_core_0_17_14__bn_gather5");
        if (km_fn_ptr == NULL && km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "_ring_core_0_17_14__bn_gather5");
        if (km_fn_ptr == NULL) {
            HMODULE km_h_ucrt = GetModuleHandleA("ucrtbase.dll");
            if (km_h_ucrt == NULL) km_h_ucrt = LoadLibraryA("ucrtbase.dll");
            if (km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "ring_core_0_17_14__bn_gather5");
            if (km_fn_ptr == NULL && km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "_ring_core_0_17_14__bn_gather5");
        }
    }
#else
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "ring_core_0_17_14__bn_gather5");
    }
#endif
    if (km_fn_ptr != NULL) {
        km_fn_ptr(out, num, table, power);
        return;
    }
    errno = ENOSYS;
}

void ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMul4xMontGather5(void* rp, void* ap, void* table, void* np, void* n0, uint64_t num, uint64_t power) {
    typedef void (*km_fn_t)(void*, void*, void*, void*, void*, uint64_t, uint64_t);
    static km_fn_t km_fn_ptr = NULL;
#ifdef _WIN32
    if (km_fn_ptr == NULL) {
        HMODULE km_h_msvcrt = GetModuleHandleA("msvcrt.dll");
        if (km_h_msvcrt == NULL) km_h_msvcrt = LoadLibraryA("msvcrt.dll");
        if (km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "ring_core_0_17_14__bn_mul4x_mont_gather5");
        if (km_fn_ptr == NULL && km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "_ring_core_0_17_14__bn_mul4x_mont_gather5");
        if (km_fn_ptr == NULL) {
            HMODULE km_h_ucrt = GetModuleHandleA("ucrtbase.dll");
            if (km_h_ucrt == NULL) km_h_ucrt = LoadLibraryA("ucrtbase.dll");
            if (km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "ring_core_0_17_14__bn_mul4x_mont_gather5");
            if (km_fn_ptr == NULL && km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "_ring_core_0_17_14__bn_mul4x_mont_gather5");
        }
    }
#else
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "ring_core_0_17_14__bn_mul4x_mont_gather5");
    }
#endif
    if (km_fn_ptr != NULL) {
        km_fn_ptr(rp, ap, table, np, n0, num, power);
        return;
    }
    errno = ENOSYS;
}

void ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMulx4xMontGather5(void* rp, void* ap, void* table, void* np, void* n0, uint64_t num, uint64_t power) {
    typedef void (*km_fn_t)(void*, void*, void*, void*, void*, uint64_t, uint64_t);
    static km_fn_t km_fn_ptr = NULL;
#ifdef _WIN32
    if (km_fn_ptr == NULL) {
        HMODULE km_h_msvcrt = GetModuleHandleA("msvcrt.dll");
        if (km_h_msvcrt == NULL) km_h_msvcrt = LoadLibraryA("msvcrt.dll");
        if (km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "ring_core_0_17_14__bn_mulx4x_mont_gather5");
        if (km_fn_ptr == NULL && km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "_ring_core_0_17_14__bn_mulx4x_mont_gather5");
        if (km_fn_ptr == NULL) {
            HMODULE km_h_ucrt = GetModuleHandleA("ucrtbase.dll");
            if (km_h_ucrt == NULL) km_h_ucrt = LoadLibraryA("ucrtbase.dll");
            if (km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "ring_core_0_17_14__bn_mulx4x_mont_gather5");
            if (km_fn_ptr == NULL && km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "_ring_core_0_17_14__bn_mulx4x_mont_gather5");
        }
    }
#else
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "ring_core_0_17_14__bn_mulx4x_mont_gather5");
    }
#endif
    if (km_fn_ptr != NULL) {
        km_fn_ptr(rp, ap, table, np, n0, num, power);
        return;
    }
    errno = ENOSYS;
}

void ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPower5Nohw(void* rp, void* ap, void* table, void* np, void* n0, uint64_t num, uint64_t power) {
    typedef void (*km_fn_t)(void*, void*, void*, void*, void*, uint64_t, uint64_t);
    static km_fn_t km_fn_ptr = NULL;
#ifdef _WIN32
    if (km_fn_ptr == NULL) {
        HMODULE km_h_msvcrt = GetModuleHandleA("msvcrt.dll");
        if (km_h_msvcrt == NULL) km_h_msvcrt = LoadLibraryA("msvcrt.dll");
        if (km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "ring_core_0_17_14__bn_power5_nohw");
        if (km_fn_ptr == NULL && km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "_ring_core_0_17_14__bn_power5_nohw");
        if (km_fn_ptr == NULL) {
            HMODULE km_h_ucrt = GetModuleHandleA("ucrtbase.dll");
            if (km_h_ucrt == NULL) km_h_ucrt = LoadLibraryA("ucrtbase.dll");
            if (km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "ring_core_0_17_14__bn_power5_nohw");
            if (km_fn_ptr == NULL && km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "_ring_core_0_17_14__bn_power5_nohw");
        }
    }
#else
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "ring_core_0_17_14__bn_power5_nohw");
    }
#endif
    if (km_fn_ptr != NULL) {
        km_fn_ptr(rp, ap, table, np, n0, num, power);
        return;
    }
    errno = ENOSYS;
}

void ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPowerx5(void* rp, void* ap, void* table, void* np, void* n0, uint64_t num, uint64_t power) {
    typedef void (*km_fn_t)(void*, void*, void*, void*, void*, uint64_t, uint64_t);
    static km_fn_t km_fn_ptr = NULL;
#ifdef _WIN32
    if (km_fn_ptr == NULL) {
        HMODULE km_h_msvcrt = GetModuleHandleA("msvcrt.dll");
        if (km_h_msvcrt == NULL) km_h_msvcrt = LoadLibraryA("msvcrt.dll");
        if (km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "ring_core_0_17_14__bn_powerx5");
        if (km_fn_ptr == NULL && km_h_msvcrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_msvcrt, "_ring_core_0_17_14__bn_powerx5");
        if (km_fn_ptr == NULL) {
            HMODULE km_h_ucrt = GetModuleHandleA("ucrtbase.dll");
            if (km_h_ucrt == NULL) km_h_ucrt = LoadLibraryA("ucrtbase.dll");
            if (km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "ring_core_0_17_14__bn_powerx5");
            if (km_fn_ptr == NULL && km_h_ucrt != NULL) km_fn_ptr = (km_fn_t)(void*)GetProcAddress(km_h_ucrt, "_ring_core_0_17_14__bn_powerx5");
        }
    }
#else
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "ring_core_0_17_14__bn_powerx5");
    }
#endif
    if (km_fn_ptr != NULL) {
        km_fn_ptr(rp, ap, table, np, n0, num, power);
        return;
    }
    errno = ENOSYS;
}

