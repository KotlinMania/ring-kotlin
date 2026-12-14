#if defined(__aarch64__) || defined(_M_ARM64)
#include "arithmetic_limbs_aarch64_mont_aarch64main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__bn_sqr8x_mont(void*, void*, void*, void*, void*, uint64_t);

void ringArithmeticLimbsAarch64MontAarch64mainSqrMont5ExternBnSqr8xMont(void* rp, void* ap, void* apAgain, void* np, void* n0, uint64_t num) {
    ring_core_0_17_14__bn_sqr8x_mont(rp, ap, apAgain, np, n0, num);
}

#endif /* defined(__aarch64__) || defined(_M_ARM64) */
