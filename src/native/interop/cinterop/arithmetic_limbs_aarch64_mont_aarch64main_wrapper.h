#ifndef RING_ARITHMETIC_LIMBS_AARCH64_MONT_AARCH64MAIN_ARITHMETIC_LIMBS_AARCH64_MONT_AARCH64MAIN_WRAPPER_H
#define RING_ARITHMETIC_LIMBS_AARCH64_MONT_AARCH64MAIN_ARITHMETIC_LIMBS_AARCH64_MONT_AARCH64MAIN_WRAPPER_H
#if defined(__aarch64__) || defined(_M_ARM64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringArithmeticLimbsAarch64MontAarch64mainSqrMont5ExternBnSqr8xMont(void* rp, void* ap, void* apAgain, void* np, void* n0, uint64_t num);

#ifdef __cplusplus
}
#endif

#endif /* defined(__aarch64__) || defined(_M_ARM64) */
#endif /* RING_ARITHMETIC_LIMBS_AARCH64_MONT_AARCH64MAIN_ARITHMETIC_LIMBS_AARCH64_MONT_AARCH64MAIN_WRAPPER_H */
