#include "ec_curve25519_x25519_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__x25519_public_from_private_generic_masked(void*, void*, int32_t);
extern void ring_core_0_17_14__x25519_scalar_mult_generic_masked(void*, void*, void*);
extern void ring_core_0_17_14__x25519_scalar_mult_adx(void*, void*, void*);

void ringEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(void* publicKeyOut, void* privateKey, int32_t useAdx) {
    ring_core_0_17_14__x25519_public_from_private_generic_masked(publicKeyOut, privateKey, useAdx);
}

void ringEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked(void* out, void* scalar, void* point) {
    ring_core_0_17_14__x25519_scalar_mult_generic_masked(out, scalar, point);
}

void ringEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx(void* out, void* scalar, void* point) {
#if (defined(__x86_64__) || defined(_M_X64)) && !defined(_WIN32)
    ring_core_0_17_14__x25519_scalar_mult_adx(out, scalar, point);
#else
    (void)out;
    (void)scalar;
    (void)point;
    errno = ENOSYS;
#endif
}

