#ifndef RING_DIGEST_SHA2_SHA2_64_DIGEST_SHA2_SHA2_64_WRAPPER_H
#define RING_DIGEST_SHA2_SHA2_64_DIGEST_SHA2_SHA2_64_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringDigestSha2Sha264BlockDataOrder64ExternSha512BlockDataOrderNohw(void* state, void* data, uint64_t num);
void ringDigestSha2Sha264BlockDataOrder64ExternSha512BlockDataOrderHw(void* state, void* data, uint64_t num);

#ifdef __cplusplus
}
#endif

#endif /* RING_DIGEST_SHA2_SHA2_64_DIGEST_SHA2_SHA2_64_WRAPPER_H */
