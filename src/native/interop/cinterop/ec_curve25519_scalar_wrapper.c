#include "ec_curve25519_scalar_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__x25519_sc_reduce(void*);
extern void ring_core_0_17_14__x25519_sc_mask(void*);

void ringEcCurve25519ScalarFromSha512DigestReducedExternX25519ScReduce(void* s) {
    ring_core_0_17_14__x25519_sc_reduce(s);
}

void ringEcCurve25519ScalarFromBytesMaskedExternX25519ScMask(void* a) {
    ring_core_0_17_14__x25519_sc_mask(a);
}

