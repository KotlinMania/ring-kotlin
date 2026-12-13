#ifndef RING_EC_CURVE25519_X25519_EC_CURVE25519_X25519_WRAPPER_H
#define RING_EC_CURVE25519_X25519_EC_CURVE25519_X25519_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(void* publicKeyOut, void* privateKey, int32_t useAdx);
void ringEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked(void* out, void* scalar, void* point);
void ringEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx(void* out, void* scalar, void* point);

#ifdef __cplusplus
}
#endif

#endif /* RING_EC_CURVE25519_X25519_EC_CURVE25519_X25519_WRAPPER_H */
