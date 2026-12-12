#ifndef RING_EC_SUITEB_OPS_EC_SUITEB_OPS_WRAPPER_H
#define RING_EC_SUITEB_OPS_EC_SUITEB_OPS_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringEcSuitebOpsP384ElemSubTestExternP384ElemSub(void* r, void* a, void* b);
void ringEcSuitebOpsP384ElemDivBy2TestExternP384ElemDivBy2(void* r, void* a);
void ringEcSuitebOpsP384ElemNegTestExternP384ElemNeg(void* r, void* a);
void ringEcSuitebOpsP256PointSumMixedTestExternP256PointAddAffine(void* r, void* a, void* b);
void ringEcSuitebOpsP256PointDoubleTestExternP256PointDouble(void* r, void* a);
void ringEcSuitebOpsP384PointDoubleTestExternP384PointDouble(void* r, void* a);

#ifdef __cplusplus
}
#endif

#endif /* RING_EC_SUITEB_OPS_EC_SUITEB_OPS_WRAPPER_H */
