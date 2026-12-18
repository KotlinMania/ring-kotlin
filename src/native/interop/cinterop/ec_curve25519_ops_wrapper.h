#ifndef RING_EC_CURVE25519_OPS_EC_CURVE25519_OPS_WRAPPER_H
#define RING_EC_CURVE25519_OPS_EC_CURVE25519_OPS_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringEcCurve25519OpsFromScalarmultBaseExternX25519GeScalarmultBase(void* h, void* a, int32_t hasFe25519Adx);
void ringEcCurve25519OpsX25519FeInvert(void* out, void* z);
uint8_t ringEcCurve25519OpsX25519FeIsnegative(void* elem);
void ringEcCurve25519OpsX25519FeMulTtt(void* h, void* f, void* g);
void ringEcCurve25519OpsX25519FeNeg(void* f);
void ringEcCurve25519OpsX25519FeTobytes(void* bytes, void* elem);
void ringEcCurve25519OpsX25519GeFrombytesVartime(void* h, void* s, void* km_ret);

#ifdef __cplusplus
}
#endif

#endif /* RING_EC_CURVE25519_OPS_EC_CURVE25519_OPS_WRAPPER_H */
