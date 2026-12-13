#ifndef RING_AEAD_GCM_NEON_AARCH64MAIN_AEAD_GCM_NEON_AARCH64MAIN_WRAPPER_H
#define RING_AEAD_GCM_NEON_AARCH64MAIN_AEAD_GCM_NEON_AARCH64MAIN_WRAPPER_H
#if defined(__aarch64__) || defined(_M_ARM64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringAeadGcmNeonAarch64mainNewExternGcmInitNeon(void* hTable, void* h);
void ringAeadGcmNeonAarch64mainUpdateBlockExternGcmGmultNeon(void* xi, void* htable);
void ringAeadGcmNeonAarch64mainUpdateBlocksExternGcmGhashNeon(void* xi, void* htable, void* inp, uint64_t len);

#ifdef __cplusplus
}
#endif

#endif /* defined(__aarch64__) || defined(_M_ARM64) */
#endif /* RING_AEAD_GCM_NEON_AARCH64MAIN_AEAD_GCM_NEON_AARCH64MAIN_WRAPPER_H */
