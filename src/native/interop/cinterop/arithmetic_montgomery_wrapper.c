#include "arithmetic_montgomery_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__bn_mul4x_mont(void*, void*, void*, void*, void*, uint64_t);
extern void ring_core_0_17_14__bn_mul_mont_nohw(void*, void*, void*, void*, void*, uint64_t);
extern int32_t ring_core_0_17_14__bn_from_montgomery_in_place(void*, uint64_t, void*, uint64_t, void*, uint64_t, void*);
extern uint64_t ring_core_0_17_14__limbs_mul_add_limb(void*, void*, uint64_t, uint64_t);

void ringArithmeticMontgomeryLimbsMulMontExternBnMul4xMont(void* r, void* a, void* b, void* n, void* n0, uint64_t len) {
    ring_core_0_17_14__bn_mul4x_mont(r, a, b, n, n0, len);
}

void ringArithmeticMontgomeryLimbsMulMontExternBnMulMontNohw(void* r, void* a, void* b, void* n, void* n0, uint64_t len) {
    ring_core_0_17_14__bn_mul_mont_nohw(r, a, b, n, n0, len);
}

int32_t ringArithmeticMontgomeryLimbsFromMontInPlaceExternBnFromMontgomeryInPlace(void* r, uint64_t numR, void* a, uint64_t numA, void* n, uint64_t numN, void* n0) {
    return (int32_t)ring_core_0_17_14__bn_from_montgomery_in_place(r, numR, a, numA, n, numN, n0);
}

uint64_t ringArithmeticMontgomeryLimbsMulAddLimb(void* r, void* a, uint64_t b, uint64_t numLimbs) {
    return (uint64_t)ring_core_0_17_14__limbs_mul_add_limb(r, a, b, numLimbs);
}

