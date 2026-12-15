#if defined(__x86_64__) || defined(_M_X64)
#include "arithmetic_limbs_x8664_mont_x86_64main_wrapper.h"
#include <errno.h>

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

void ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMulx4xMont(void* r, void* a, void* b, void* n, void* n0, uint64_t len) {
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_mulx4x_mont(r, a, b, n, n0, len);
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

void ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMul4xMont(void* r, void* a, void* b, void* n, void* n0, uint64_t len) {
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

void ringArithmeticLimbsX8664MontX8664mainSqrMont5ExternBnSqr8xMont(void* rp, void* ap, uint64_t mulxAdxCapable, void* np, void* n0, uint64_t num) {
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_sqr8x_mont(rp, ap, mulxAdxCapable, np, n0, num);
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

void ringArithmeticLimbsX8664MontX8664mainScatter5ExternBnScatter5(void* inp, uint64_t num, void* table, uint64_t power) {
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_scatter5(inp, num, table, power);
#else
    (void)inp;
    (void)num;
    (void)table;
    (void)power;
    errno = ENOSYS;
#endif
}

void ringArithmeticLimbsX8664MontX8664mainGather5ExternBnGather5(void* out, uint64_t num, void* table, uint64_t power) {
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_gather5(out, num, table, power);
#else
    (void)out;
    (void)num;
    (void)table;
    (void)power;
    errno = ENOSYS;
#endif
}

void ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMul4xMontGather5(void* rp, void* ap, void* table, void* np, void* n0, uint64_t num, uint64_t power) {
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_mul4x_mont_gather5(rp, ap, table, np, n0, num, power);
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

void ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMulx4xMontGather5(void* rp, void* ap, void* table, void* np, void* n0, uint64_t num, uint64_t power) {
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_mulx4x_mont_gather5(rp, ap, table, np, n0, num, power);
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

void ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPower5Nohw(void* rp, void* ap, void* table, void* np, void* n0, uint64_t num, uint64_t power) {
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_power5_nohw(rp, ap, table, np, n0, num, power);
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

void ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPowerx5(void* rp, void* ap, void* table, void* np, void* n0, uint64_t num, uint64_t power) {
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_powerx5(rp, ap, table, np, n0, num, power);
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
