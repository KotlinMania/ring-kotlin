#include "ec_suiteb_ops_p256_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__p256_point_mul_base(void*, void*);
extern void ring_core_0_17_14__p256_point_mul_base_vartime(void*, void*);
extern void ring_core_0_17_14__p256_mul_mont(void*, void*, void*);
extern void ring_core_0_17_14__p256_sqr_mont(void*, void*);
extern void ring_core_0_17_14__p256_point_add(void*, void*, void*);
extern void ring_core_0_17_14__p256_point_mul(void*, void*, void*, void*);
extern void ring_core_0_17_14__p256_scalar_mul_mont(void*, void*, void*);
extern void ring_core_0_17_14__p256_scalar_sqr_rep_mont(void*, void*, uint64_t);

void ringEcSuitebOpsP256P256PointMulBaseImplExternP256PointMulBase(void* r, void* gScalar) {
    ring_core_0_17_14__p256_point_mul_base(r, gScalar);
}

void ringEcSuitebOpsP256PointMulBaseVartimeExternP256PointMulBaseVartime(void* r, void* gScalar) {
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__p256_point_mul_base_vartime(r, gScalar);
#else
    (void)r;
    (void)gScalar;
    errno = ENOSYS;
#endif
}

void ringEcSuitebOpsP256P256MulMont(void* r, void* a, void* b) {
    ring_core_0_17_14__p256_mul_mont(r, a, b);
}

void ringEcSuitebOpsP256P256SqrMont(void* r, void* a) {
    ring_core_0_17_14__p256_sqr_mont(r, a);
}

void ringEcSuitebOpsP256P256PointAdd(void* r, void* a, void* b) {
    ring_core_0_17_14__p256_point_add(r, a, b);
}

void ringEcSuitebOpsP256P256PointMul(void* r, void* pScalar, void* pX, void* pY) {
    ring_core_0_17_14__p256_point_mul(r, pScalar, pX, pY);
}

void ringEcSuitebOpsP256P256ScalarMulMont(void* r, void* a, void* b) {
    ring_core_0_17_14__p256_scalar_mul_mont(r, a, b);
}

void ringEcSuitebOpsP256P256ScalarSqrRepMont(void* r, void* a, uint64_t rep) {
    ring_core_0_17_14__p256_scalar_sqr_rep_mont(r, a, rep);
}

