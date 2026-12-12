#ifndef RING_EC_SUITEB_OPS_P384_EC_SUITEB_OPS_P384_WRAPPER_H
#define RING_EC_SUITEB_OPS_P384_EC_SUITEB_OPS_P384_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringEcSuitebOpsP384P384ElemMulMont(void* r, void* a, void* b);
void ringEcSuitebOpsP384P384PointAdd(void* r, void* a, void* b);
void ringEcSuitebOpsP384P384PointMul(void* r, void* pScalar, void* pX, void* pY);
void ringEcSuitebOpsP384P384ScalarMulMont(void* r, void* a, void* b);

#ifdef __cplusplus
}
#endif

#endif /* RING_EC_SUITEB_OPS_P384_EC_SUITEB_OPS_P384_WRAPPER_H */
