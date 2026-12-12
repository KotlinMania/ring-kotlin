#ifndef RING_EC_SUITEB_OPS_COMMON_TEST_EC_SUITEB_OPS_COMMON_TEST_WRAPPER_H
#define RING_EC_SUITEB_OPS_COMMON_TEST_EC_SUITEB_OPS_COMMON_TEST_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringEcSuitebOpsCommonTestP384ElemSubTestExternP384ElemSub(void* r, void* a, void* b);
void ringEcSuitebOpsCommonTestP384ElemDivBy2TestExternP384ElemDivBy2(void* r, void* a);
void ringEcSuitebOpsCommonTestP384ElemNegTestExternP384ElemNeg(void* r, void* a);
void ringEcSuitebOpsCommonTestP256ScalarSquareTestExternP256ScalarSqrRepMont(void* r, void* a, uint64_t rep);
void ringEcSuitebOpsCommonTestP256PointSumMixedTestExternP256PointAddAffine(void* r, void* a, void* b);
void ringEcSuitebOpsCommonTestP256PointDoubleTestExternP256PointDouble(void* r, void* a);
void ringEcSuitebOpsCommonTestP384PointDoubleTestExternP384PointDouble(void* r, void* a);

#ifdef __cplusplus
}
#endif

#endif /* RING_EC_SUITEB_OPS_COMMON_TEST_EC_SUITEB_OPS_COMMON_TEST_WRAPPER_H */
