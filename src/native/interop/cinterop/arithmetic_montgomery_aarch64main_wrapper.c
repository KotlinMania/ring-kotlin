#if defined(__aarch64__) || defined(_M_ARM64)
#include "arithmetic_montgomery_aarch64main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__bn_mul4x_mont(void*, void*, void*, void*, void*, size_t);
extern void ring_core_0_17_14__bn_mul_mont_nohw(void*, void*, void*, void*, void*, size_t);

void ringArithmeticMontgomeryAarch64mainLimbsMulMontExternBnMul4xMont(void* r, void* a, void* b, void* n, void* n0, uint64_t len) {
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_mul4x_mont(r, a, b, n, n0, len);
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

void ringArithmeticMontgomeryAarch64mainLimbsMulMontExternBnMulMontNohw(void* r, void* a, void* b, void* n, void* n0, uint64_t len) {
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__arm__) || defined(_M_ARM)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_mul_mont_nohw(r, a, b, n, n0, len);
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

#endif /* defined(__aarch64__) || defined(_M_ARM64) */
