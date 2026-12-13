#include "arithmetic_bigint_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__LIMBS_sub_mod(void*, void*, void*, void*, uint64_t);
extern int32_t ring_core_0_17_14__LIMBS_select_512_32(void*, void*, uint64_t, uint64_t);

void ringArithmeticBigintElemSubExternLimbsSubMod(void* r, void* a, void* b, void* m, uint64_t numLimbs) {
    ring_core_0_17_14__LIMBS_sub_mod(r, a, b, m, numLimbs);
}

int32_t ringArithmeticBigintGatherExternLimbsSelect51232(void* r, void* table, uint64_t numLimbs, uint64_t i) {
    return (int32_t)ring_core_0_17_14__LIMBS_select_512_32(r, table, numLimbs, i);
}

