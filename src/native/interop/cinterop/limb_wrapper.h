#ifndef RING_LIMB_LIMB_WRAPPER_H
#define RING_LIMB_LIMB_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

uint64_t ringLimbLimbsLessThanLimbsExternLimbsLessThan(void* a, void* b, uint64_t numLimbs);
uint64_t ringLimbLimbIsZeroExternLimbIsZero(uint64_t limb);
void ringLimbLimbsReduceOnceExternLimbsReduceOnce(void* r, void* m, uint64_t numLimbs);
void ringLimbLimbsAddAssignModExternLimbsAddMod(void* r, void* a, void* b, void* m, uint64_t numLimbs);
void ringLimbLimbsDoubleModExternLimbsShlMod(void* r, void* a, void* m, uint64_t numLimbs);
uint64_t ringLimbLimbShr(uint64_t a, uint64_t shift);

#ifdef __cplusplus
}
#endif

#endif /* RING_LIMB_LIMB_WRAPPER_H */
