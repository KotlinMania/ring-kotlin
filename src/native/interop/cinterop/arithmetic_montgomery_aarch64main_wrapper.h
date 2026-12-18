#ifndef RING_ARITHMETIC_MONTGOMERY_AARCH64MAIN_ARITHMETIC_MONTGOMERY_AARCH64MAIN_WRAPPER_H
#define RING_ARITHMETIC_MONTGOMERY_AARCH64MAIN_ARITHMETIC_MONTGOMERY_AARCH64MAIN_WRAPPER_H
#if defined(__aarch64__) || defined(_M_ARM64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringArithmeticMontgomeryAarch64mainLimbsMulMontExternBnMul4xMont(void* r, void* a, void* b, void* n, void* n0, uint64_t len);
void ringArithmeticMontgomeryAarch64mainLimbsMulMontExternBnMulMontNohw(void* r, void* a, void* b, void* n, void* n0, uint64_t len);

#ifdef __cplusplus
}
#endif

#endif /* defined(__aarch64__) || defined(_M_ARM64) */
#endif /* RING_ARITHMETIC_MONTGOMERY_AARCH64MAIN_ARITHMETIC_MONTGOMERY_AARCH64MAIN_WRAPPER_H */
