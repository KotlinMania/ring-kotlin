#ifndef RING_EC_CURVE25519_ED25519_SIGNING_EC_CURVE25519_ED25519_SIGNING_WRAPPER_H
#define RING_EC_CURVE25519_ED25519_SIGNING_EC_CURVE25519_ED25519_SIGNING_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringEcCurve25519Ed25519SigningSignExternX25519ScMuladd(void* s, void* a, void* b, void* c);

#ifdef __cplusplus
}
#endif

#endif /* RING_EC_CURVE25519_ED25519_SIGNING_EC_CURVE25519_ED25519_SIGNING_WRAPPER_H */
