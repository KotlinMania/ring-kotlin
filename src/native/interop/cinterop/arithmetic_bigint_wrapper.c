#include "arithmetic_bigint_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__LIMBS_sub_mod(void*, void*, void*, void*, size_t);
extern int ring_core_0_17_14__LIMBS_select_512_32(void*, void*, size_t, uint64_t);

void ringArithmeticBigintElemSubExternLimbsSubMod(void* r, void* a, void* b, void* m, uint64_t numLimbs) {
    ring_core_0_17_14__LIMBS_sub_mod(r, a, b, m, numLimbs);
}

void ringArithmeticBigintGatherExternLimbsSelect51232(void* r, void* table, uint64_t numLimbs, uint64_t i, void* km_ret) {
    *(int*)km_ret = ring_core_0_17_14__LIMBS_select_512_32(r, table, numLimbs, i);
}

