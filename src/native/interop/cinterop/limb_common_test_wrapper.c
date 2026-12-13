#include "limb_common_test_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern uint64_t ring_core_0_17_14__LIMB_shr(uint64_t, uint64_t);

uint64_t ringLimbCommonTestLimbShr(uint64_t a, uint64_t shift) {
    return (uint64_t)ring_core_0_17_14__LIMB_shr(a, shift);
}

