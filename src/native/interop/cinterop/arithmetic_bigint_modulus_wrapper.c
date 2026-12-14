#include "arithmetic_bigint_modulus_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern uint64_t ring_core_0_17_14__bn_neg_inv_mod_r_u64(uint64_t);

uint64_t ringArithmeticBigintModulusFromExternBnNegInvModRU64(uint64_t n) {
    return (uint64_t)ring_core_0_17_14__bn_neg_inv_mod_r_u64(n);
}

