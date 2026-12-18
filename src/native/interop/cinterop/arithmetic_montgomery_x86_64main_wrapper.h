#ifndef RING_ARITHMETIC_MONTGOMERY_X86_64MAIN_ARITHMETIC_MONTGOMERY_X86_64MAIN_WRAPPER_H
#define RING_ARITHMETIC_MONTGOMERY_X86_64MAIN_ARITHMETIC_MONTGOMERY_X86_64MAIN_WRAPPER_H
#if defined(__x86_64__) || defined(_M_X64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringArithmeticMontgomeryX8664mainLimbsMulMontExternBnMulMontNohw(void* r, void* a, void* b, void* n, void* n0, uint64_t len);

#ifdef __cplusplus
}
#endif

#endif /* defined(__x86_64__) || defined(_M_X64) */
#endif /* RING_ARITHMETIC_MONTGOMERY_X86_64MAIN_ARITHMETIC_MONTGOMERY_X86_64MAIN_WRAPPER_H */
