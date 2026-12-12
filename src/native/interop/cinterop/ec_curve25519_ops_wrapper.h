#ifndef RING_EC_CURVE25519_OPS_EC_CURVE25519_OPS_WRAPPER_H
#define RING_EC_CURVE25519_OPS_EC_CURVE25519_OPS_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

uint8_t ringEcCurve25519OpsX25519FeIsnegative(void* elem);
void ringEcCurve25519OpsX25519FeTobytes(void* bytes, void* elem);

#ifdef __cplusplus
}
#endif

#endif /* RING_EC_CURVE25519_OPS_EC_CURVE25519_OPS_WRAPPER_H */
