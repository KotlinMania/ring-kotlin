#ifndef RING_AEAD_AESGCM_AARCH64_AARCH64MAIN_AEAD_AESGCM_AARCH64_AARCH64MAIN_WRAPPER_H
#define RING_AEAD_AESGCM_AARCH64_AARCH64MAIN_AEAD_AESGCM_AARCH64_AARCH64MAIN_WRAPPER_H
#if defined(__aarch64__) || defined(_M_ARM64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringAeadAesgcmAarch64Aarch64mainSealWholeExternAesGcmEncKernel(void* input, uint64_t inBits, void* output, void* xi, void* ivec, void* key, void* htable);
void ringAeadAesgcmAarch64Aarch64mainOpenWholeExternAesGcmDecKernel(void* input, uint64_t inBits, void* output, void* xi, void* ivec, void* key, void* htable);

#ifdef __cplusplus
}
#endif

#endif /* defined(__aarch64__) || defined(_M_ARM64) */
#endif /* RING_AEAD_AESGCM_AARCH64_AARCH64MAIN_AEAD_AESGCM_AARCH64_AARCH64MAIN_WRAPPER_H */
