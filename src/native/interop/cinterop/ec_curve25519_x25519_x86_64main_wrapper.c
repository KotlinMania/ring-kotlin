#if defined(__x86_64__) || defined(_M_X64)
#include "ec_curve25519_x25519_x86_64main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__x25519_scalar_mult_adx(void*, void*, void*);

void ringEcCurve25519X25519X8664mainX25519ScalarMultAdx(void* out, void* scalar, void* point) {
#if (defined(__x86_64__) || defined(_M_X64)) && !defined(_WIN32)
    ring_core_0_17_14__x25519_scalar_mult_adx(out, scalar, point);
#else
    (void)out;
    (void)scalar;
    (void)point;
    errno = ENOSYS;
#endif
}

#endif /* defined(__x86_64__) || defined(_M_X64) */
