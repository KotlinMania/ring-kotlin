#ifndef RING_DIGEST_SHA2_SHA2_64_AARCH64MAIN_DIGEST_SHA2_SHA2_64_AARCH64MAIN_WRAPPER_H
#define RING_DIGEST_SHA2_SHA2_64_AARCH64MAIN_DIGEST_SHA2_SHA2_64_AARCH64MAIN_WRAPPER_H
#if defined(__aarch64__) || defined(_M_ARM64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringDigestSha2Sha264Aarch64mainBlockDataOrder64ExternSha512BlockDataOrderNohw(void* state, void* data, uint64_t num);
void ringDigestSha2Sha264Aarch64mainBlockDataOrder64ExternSha512BlockDataOrderHw(void* state, void* data, uint64_t num);

#ifdef __cplusplus
}
#endif

#endif /* defined(__aarch64__) || defined(_M_ARM64) */
#endif /* RING_DIGEST_SHA2_SHA2_64_AARCH64MAIN_DIGEST_SHA2_SHA2_64_AARCH64MAIN_WRAPPER_H */
