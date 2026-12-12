#ifndef RING_DIGEST_SHA2_SHA2_32_DIGEST_SHA2_SHA2_32_WRAPPER_H
#define RING_DIGEST_SHA2_SHA2_32_DIGEST_SHA2_SHA2_32_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringDigestSha2Sha232BlockDataOrder32ExternSha256BlockDataOrderNohw(void* state, void* data, uint64_t num);
void ringDigestSha2Sha232BlockDataOrder32ExternSha256BlockDataOrderHw(void* state, void* data, uint64_t num);

#ifdef __cplusplus
}
#endif

#endif /* RING_DIGEST_SHA2_SHA2_32_DIGEST_SHA2_SHA2_32_WRAPPER_H */
