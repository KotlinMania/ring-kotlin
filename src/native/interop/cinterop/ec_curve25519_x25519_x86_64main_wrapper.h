#ifndef RING_EC_CURVE25519_X25519_X86_64MAIN_EC_CURVE25519_X25519_X86_64MAIN_WRAPPER_H
#define RING_EC_CURVE25519_X25519_X86_64MAIN_EC_CURVE25519_X25519_X86_64MAIN_WRAPPER_H
#if defined(__x86_64__) || defined(_M_X64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringEcCurve25519X25519X8664mainX25519ScalarMultAdx(void* out, void* scalar, void* point);

#ifdef __cplusplus
}
#endif

#endif /* defined(__x86_64__) || defined(_M_X64) */
#endif /* RING_EC_CURVE25519_X25519_X86_64MAIN_EC_CURVE25519_X25519_X86_64MAIN_WRAPPER_H */
