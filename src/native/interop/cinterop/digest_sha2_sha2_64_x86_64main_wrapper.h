#ifndef RING_DIGEST_SHA2_SHA2_64_X86_64MAIN_DIGEST_SHA2_SHA2_64_X86_64MAIN_WRAPPER_H
#define RING_DIGEST_SHA2_SHA2_64_X86_64MAIN_DIGEST_SHA2_SHA2_64_X86_64MAIN_WRAPPER_H
#if defined(__x86_64__) || defined(_M_X64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringDigestSha2Sha264X8664mainBlockDataOrder64ExternSha512BlockDataOrderNohw(void* state, void* data, uint64_t num);
void ringDigestSha2Sha264X8664mainBlockDataOrder64ExternSha512BlockDataOrderAvx(void* state, void* data, uint64_t num);

#ifdef __cplusplus
}
#endif

#endif /* defined(__x86_64__) || defined(_M_X64) */
#endif /* RING_DIGEST_SHA2_SHA2_64_X86_64MAIN_DIGEST_SHA2_SHA2_64_X86_64MAIN_WRAPPER_H */
