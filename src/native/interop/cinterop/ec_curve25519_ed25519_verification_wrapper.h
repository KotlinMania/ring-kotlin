#ifndef RING_EC_CURVE25519_ED25519_VERIFICATION_EC_CURVE25519_ED25519_VERIFICATION_WRAPPER_H
#define RING_EC_CURVE25519_ED25519_VERIFICATION_EC_CURVE25519_ED25519_VERIFICATION_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringEcCurve25519Ed25519VerificationX25519GeDoubleScalarmultVartime(void* r, void* aCoeff, void* a, void* bCoeff);

#ifdef __cplusplus
}
#endif

#endif /* RING_EC_CURVE25519_ED25519_VERIFICATION_EC_CURVE25519_ED25519_VERIFICATION_WRAPPER_H */
