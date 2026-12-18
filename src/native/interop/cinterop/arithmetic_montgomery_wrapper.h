#ifndef RING_ARITHMETIC_MONTGOMERY_ARITHMETIC_MONTGOMERY_WRAPPER_H
#define RING_ARITHMETIC_MONTGOMERY_ARITHMETIC_MONTGOMERY_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringArithmeticMontgomeryLimbsFromMontInPlaceExternBnFromMontgomeryInPlace(void* r, uint64_t numR, void* a, uint64_t numA, void* n, uint64_t numN, void* n0, void* km_ret);
uint64_t ringArithmeticMontgomeryLimbsMulAddLimb(void* r, void* a, uint64_t b, uint64_t numLimbs);

#ifdef __cplusplus
}
#endif

#endif /* RING_ARITHMETIC_MONTGOMERY_ARITHMETIC_MONTGOMERY_WRAPPER_H */
