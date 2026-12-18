#if defined(__aarch64__) || defined(_M_ARM64)
#include "ec_suiteb_ops_p256_aarch64main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__p256_point_mul_base_vartime(void*, void*);

void ringEcSuitebOpsP256Aarch64mainPointMulBaseVartimeExternP256PointMulBaseVartime(void* r, void* gScalar) {
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__p256_point_mul_base_vartime(r, gScalar);
#else
    (void)r;
    (void)gScalar;
    errno = ENOSYS;
#endif
}

#endif /* defined(__aarch64__) || defined(_M_ARM64) */
