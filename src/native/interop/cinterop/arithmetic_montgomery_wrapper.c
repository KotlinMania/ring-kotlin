#include "arithmetic_montgomery_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern int ring_core_0_17_14__bn_from_montgomery_in_place(void*, size_t, void*, size_t, void*, size_t, void*);
extern uint64_t ring_core_0_17_14__limbs_mul_add_limb(void*, void*, uint64_t, size_t);

void ringArithmeticMontgomeryLimbsFromMontInPlaceExternBnFromMontgomeryInPlace(void* r, uint64_t numR, void* a, uint64_t numA, void* n, uint64_t numN, void* n0, void* km_ret) {
    *(int*)km_ret = ring_core_0_17_14__bn_from_montgomery_in_place(r, numR, a, numA, n, numN, n0);
}

uint64_t ringArithmeticMontgomeryLimbsMulAddLimb(void* r, void* a, uint64_t b, uint64_t numLimbs) {
    return (uint64_t)ring_core_0_17_14__limbs_mul_add_limb(r, a, b, numLimbs);
}

