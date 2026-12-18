#ifndef RING_DIGEST_SHA2_SHA2_32_X86_64MAIN_DIGEST_SHA2_SHA2_32_X86_64MAIN_WRAPPER_H
#define RING_DIGEST_SHA2_SHA2_32_X86_64MAIN_DIGEST_SHA2_SHA2_32_X86_64MAIN_WRAPPER_H
#if defined(__x86_64__) || defined(_M_X64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderNohw(void* state, void* data, uint64_t num);
void ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderSsse3(void* state, void* data, uint64_t num);
void ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderAvx(void* state, void* data, uint64_t num);
void ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderHw(void* state, void* data, uint64_t num);

#ifdef __cplusplus
}
#endif

#endif /* defined(__x86_64__) || defined(_M_X64) */
#endif /* RING_DIGEST_SHA2_SHA2_32_X86_64MAIN_DIGEST_SHA2_SHA2_32_X86_64MAIN_WRAPPER_H */
