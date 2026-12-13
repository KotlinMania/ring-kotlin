#include "ec_suiteb_ops_common_test_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__p384_elem_sub(void*, void*, void*);
extern void ring_core_0_17_14__p384_elem_div_by_2(void*, void*);
extern void ring_core_0_17_14__p384_elem_neg(void*, void*);
extern void ring_core_0_17_14__p256_scalar_sqr_rep_mont(void*, void*, uint64_t);
extern void ring_core_0_17_14__p256_point_add_affine(void*, void*, void*);
extern void ring_core_0_17_14__p256_point_double(void*, void*);
extern void ring_core_0_17_14__p384_point_double(void*, void*);

void ringEcSuitebOpsCommonTestP384ElemSubTestExternP384ElemSub(void* r, void* a, void* b) {
    ring_core_0_17_14__p384_elem_sub(r, a, b);
}

void ringEcSuitebOpsCommonTestP384ElemDivBy2TestExternP384ElemDivBy2(void* r, void* a) {
    ring_core_0_17_14__p384_elem_div_by_2(r, a);
}

void ringEcSuitebOpsCommonTestP384ElemNegTestExternP384ElemNeg(void* r, void* a) {
    ring_core_0_17_14__p384_elem_neg(r, a);
}

void ringEcSuitebOpsCommonTestP256ScalarSquareTestExternP256ScalarSqrRepMont(void* r, void* a, uint64_t rep) {
    ring_core_0_17_14__p256_scalar_sqr_rep_mont(r, a, rep);
}

void ringEcSuitebOpsCommonTestP256PointSumMixedTestExternP256PointAddAffine(void* r, void* a, void* b) {
    ring_core_0_17_14__p256_point_add_affine(r, a, b);
}

void ringEcSuitebOpsCommonTestP256PointDoubleTestExternP256PointDouble(void* r, void* a) {
    ring_core_0_17_14__p256_point_double(r, a);
}

void ringEcSuitebOpsCommonTestP384PointDoubleTestExternP384PointDouble(void* r, void* a) {
    ring_core_0_17_14__p384_point_double(r, a);
}

