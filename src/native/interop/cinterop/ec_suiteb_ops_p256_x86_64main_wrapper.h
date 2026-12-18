#ifndef RING_EC_SUITEB_OPS_P256_X86_64MAIN_EC_SUITEB_OPS_P256_X86_64MAIN_WRAPPER_H
#define RING_EC_SUITEB_OPS_P256_X86_64MAIN_EC_SUITEB_OPS_P256_X86_64MAIN_WRAPPER_H
#if defined(__x86_64__) || defined(_M_X64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringEcSuitebOpsP256X8664mainPointMulBaseVartimeExternP256PointMulBaseVartime(void* r, void* gScalar);

#ifdef __cplusplus
}
#endif

#endif /* defined(__x86_64__) || defined(_M_X64) */
#endif /* RING_EC_SUITEB_OPS_P256_X86_64MAIN_EC_SUITEB_OPS_P256_X86_64MAIN_WRAPPER_H */
