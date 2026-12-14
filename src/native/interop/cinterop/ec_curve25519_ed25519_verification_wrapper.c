#include "ec_curve25519_ed25519_verification_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__x25519_ge_double_scalarmult_vartime(void*, void*, void*, void*);

void ringEcCurve25519Ed25519VerificationX25519GeDoubleScalarmultVartime(void* r, void* aCoeff, void* a, void* bCoeff) {
    ring_core_0_17_14__x25519_ge_double_scalarmult_vartime(r, aCoeff, a, bCoeff);
}

