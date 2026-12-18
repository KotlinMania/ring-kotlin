#include "ec_curve25519_ops_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__x25519_ge_scalarmult_base(void*, void*, int32_t);
extern void ring_core_0_17_14__x25519_fe_invert(void*, void*);
extern uint8_t ring_core_0_17_14__x25519_fe_isnegative(void*);
extern void ring_core_0_17_14__x25519_fe_mul_ttt(void*, void*, void*);
extern void ring_core_0_17_14__x25519_fe_neg(void*);
extern void ring_core_0_17_14__x25519_fe_tobytes(void*, void*);
extern int ring_core_0_17_14__x25519_ge_frombytes_vartime(void*, void*);

void ringEcCurve25519OpsFromScalarmultBaseExternX25519GeScalarmultBase(void* h, void* a, int32_t hasFe25519Adx) {
    ring_core_0_17_14__x25519_ge_scalarmult_base(h, a, hasFe25519Adx);
}

void ringEcCurve25519OpsX25519FeInvert(void* out, void* z) {
    ring_core_0_17_14__x25519_fe_invert(out, z);
}

uint8_t ringEcCurve25519OpsX25519FeIsnegative(void* elem) {
    return (uint8_t)ring_core_0_17_14__x25519_fe_isnegative(elem);
}

void ringEcCurve25519OpsX25519FeMulTtt(void* h, void* f, void* g) {
    ring_core_0_17_14__x25519_fe_mul_ttt(h, f, g);
}

void ringEcCurve25519OpsX25519FeNeg(void* f) {
    ring_core_0_17_14__x25519_fe_neg(f);
}

void ringEcCurve25519OpsX25519FeTobytes(void* bytes, void* elem) {
    ring_core_0_17_14__x25519_fe_tobytes(bytes, elem);
}

void ringEcCurve25519OpsX25519GeFrombytesVartime(void* h, void* s, void* km_ret) {
    *(int*)km_ret = ring_core_0_17_14__x25519_ge_frombytes_vartime(h, s);
}

