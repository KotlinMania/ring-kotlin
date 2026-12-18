#include "limb_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern uint64_t ring_core_0_17_14__LIMBS_less_than(void*, void*, size_t);
extern uint64_t ring_core_0_17_14__LIMB_is_zero(uint64_t);
extern void ring_core_0_17_14__LIMBS_reduce_once(void*, void*, size_t);
extern void ring_core_0_17_14__LIMBS_add_mod(void*, void*, void*, void*, size_t);
extern void ring_core_0_17_14__LIMBS_shl_mod(void*, void*, void*, size_t);
extern uint64_t ring_core_0_17_14__LIMB_shr(uint64_t, size_t);

uint64_t ringLimbLimbsLessThanLimbsExternLimbsLessThan(void* a, void* b, uint64_t numLimbs) {
    return (uint64_t)ring_core_0_17_14__LIMBS_less_than(a, b, numLimbs);
}

uint64_t ringLimbLimbIsZeroExternLimbIsZero(uint64_t limb) {
    return (uint64_t)ring_core_0_17_14__LIMB_is_zero(limb);
}

void ringLimbLimbsReduceOnceExternLimbsReduceOnce(void* r, void* m, uint64_t numLimbs) {
    ring_core_0_17_14__LIMBS_reduce_once(r, m, numLimbs);
}

void ringLimbLimbsAddAssignModExternLimbsAddMod(void* r, void* a, void* b, void* m, uint64_t numLimbs) {
    ring_core_0_17_14__LIMBS_add_mod(r, a, b, m, numLimbs);
}

void ringLimbLimbsDoubleModExternLimbsShlMod(void* r, void* a, void* m, uint64_t numLimbs) {
    ring_core_0_17_14__LIMBS_shl_mod(r, a, m, numLimbs);
}

uint64_t ringLimbLimbShr(uint64_t a, uint64_t shift) {
    return (uint64_t)ring_core_0_17_14__LIMB_shr(a, shift);
}

