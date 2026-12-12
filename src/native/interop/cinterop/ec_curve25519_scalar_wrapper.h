#ifndef RING_EC_CURVE25519_SCALAR_EC_CURVE25519_SCALAR_WRAPPER_H
#define RING_EC_CURVE25519_SCALAR_EC_CURVE25519_SCALAR_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringEcCurve25519ScalarFromSha512DigestReducedExternX25519ScReduce(void* s);
void ringEcCurve25519ScalarFromBytesMaskedExternX25519ScMask(void* a);

#ifdef __cplusplus
}
#endif

#endif /* RING_EC_CURVE25519_SCALAR_EC_CURVE25519_SCALAR_WRAPPER_H */
