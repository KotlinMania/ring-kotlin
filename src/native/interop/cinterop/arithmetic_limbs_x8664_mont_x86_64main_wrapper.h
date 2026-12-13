#ifndef RING_ARITHMETIC_LIMBS_X8664_MONT_X86_64MAIN_ARITHMETIC_LIMBS_X8664_MONT_X86_64MAIN_WRAPPER_H
#define RING_ARITHMETIC_LIMBS_X8664_MONT_X86_64MAIN_ARITHMETIC_LIMBS_X8664_MONT_X86_64MAIN_WRAPPER_H
#if defined(__x86_64__) || defined(_M_X64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMulx4xMont(void* r, void* a, void* b, void* n, void* n0, uint64_t len);
void ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMul4xMont(void* r, void* a, void* b, void* n, void* n0, uint64_t len);
void ringArithmeticLimbsX8664MontX8664mainSqrMont5ExternBnSqr8xMont(void* rp, void* ap, uint64_t mulxAdxCapable, void* np, void* n0, uint64_t num);
void ringArithmeticLimbsX8664MontX8664mainScatter5ExternBnScatter5(void* inp, uint64_t num, void* table, uint64_t power);
void ringArithmeticLimbsX8664MontX8664mainGather5ExternBnGather5(void* out, uint64_t num, void* table, uint64_t power);
void ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMul4xMontGather5(void* rp, void* ap, void* table, void* np, void* n0, uint64_t num, uint64_t power);
void ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMulx4xMontGather5(void* rp, void* ap, void* table, void* np, void* n0, uint64_t num, uint64_t power);
void ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPower5Nohw(void* rp, void* ap, void* table, void* np, void* n0, uint64_t num, uint64_t power);
void ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPowerx5(void* rp, void* ap, void* table, void* np, void* n0, uint64_t num, uint64_t power);

#ifdef __cplusplus
}
#endif

#endif /* defined(__x86_64__) || defined(_M_X64) */
#endif /* RING_ARITHMETIC_LIMBS_X8664_MONT_X86_64MAIN_ARITHMETIC_LIMBS_X8664_MONT_X86_64MAIN_WRAPPER_H */
