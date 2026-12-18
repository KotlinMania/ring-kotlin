#ifndef RING_EC_SUITEB_OPS_P256_AARCH64MAIN_EC_SUITEB_OPS_P256_AARCH64MAIN_WRAPPER_H
#define RING_EC_SUITEB_OPS_P256_AARCH64MAIN_EC_SUITEB_OPS_P256_AARCH64MAIN_WRAPPER_H
#if defined(__aarch64__) || defined(_M_ARM64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringEcSuitebOpsP256Aarch64mainPointMulBaseVartimeExternP256PointMulBaseVartime(void* r, void* gScalar);

#ifdef __cplusplus
}
#endif

#endif /* defined(__aarch64__) || defined(_M_ARM64) */
#endif /* RING_EC_SUITEB_OPS_P256_AARCH64MAIN_EC_SUITEB_OPS_P256_AARCH64MAIN_WRAPPER_H */
