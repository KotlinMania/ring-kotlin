#ifndef RING_EC_SUITEB_OPS_P256_EC_SUITEB_OPS_P256_WRAPPER_H
#define RING_EC_SUITEB_OPS_P256_EC_SUITEB_OPS_P256_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringEcSuitebOpsP256P256PointMulBaseImplExternP256PointMulBase(void* r, void* gScalar);
void ringEcSuitebOpsP256PointMulBaseVartimeExternP256PointMulBaseVartime(void* r, void* gScalar);
void ringEcSuitebOpsP256P256MulMont(void* r, void* a, void* b);
void ringEcSuitebOpsP256P256SqrMont(void* r, void* a);
void ringEcSuitebOpsP256P256PointAdd(void* r, void* a, void* b);
void ringEcSuitebOpsP256P256PointMul(void* r, void* pScalar, void* pX, void* pY);
void ringEcSuitebOpsP256P256ScalarMulMont(void* r, void* a, void* b);
void ringEcSuitebOpsP256P256ScalarSqrRepMont(void* r, void* a, uint64_t rep);

#ifdef __cplusplus
}
#endif

#endif /* RING_EC_SUITEB_OPS_P256_EC_SUITEB_OPS_P256_WRAPPER_H */
