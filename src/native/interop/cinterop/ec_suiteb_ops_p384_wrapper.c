#include "ec_suiteb_ops_p384_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__p384_elem_mul_mont(void*, void*, void*);
extern void ring_core_0_17_14__p384_point_add(void*, void*, void*);
extern void ring_core_0_17_14__p384_point_mul(void*, void*, void*, void*);
extern void ring_core_0_17_14__p384_scalar_mul_mont(void*, void*, void*);

void ringEcSuitebOpsP384P384ElemMulMont(void* r, void* a, void* b) {
    ring_core_0_17_14__p384_elem_mul_mont(r, a, b);
}

void ringEcSuitebOpsP384P384PointAdd(void* r, void* a, void* b) {
    ring_core_0_17_14__p384_point_add(r, a, b);
}

void ringEcSuitebOpsP384P384PointMul(void* r, void* pScalar, void* pX, void* pY) {
    ring_core_0_17_14__p384_point_mul(r, pScalar, pX, pY);
}

void ringEcSuitebOpsP384P384ScalarMulMont(void* r, void* a, void* b) {
    ring_core_0_17_14__p384_scalar_mul_mont(r, a, b);
}

