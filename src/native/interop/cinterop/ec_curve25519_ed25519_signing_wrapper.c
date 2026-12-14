#include "ec_curve25519_ed25519_signing_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__x25519_sc_muladd(void*, void*, void*, void*);

void ringEcCurve25519Ed25519SigningSignExternX25519ScMuladd(void* s, void* a, void* b, void* c) {
    ring_core_0_17_14__x25519_sc_muladd(s, a, b, c);
}

