#ifndef RING_AEAD_AESGCM_AARCH64_AARCH64MAIN_AEAD_AESGCM_AARCH64_AARCH64MAIN_WRAPPER_H
#define RING_AEAD_AESGCM_AARCH64_AARCH64MAIN_AEAD_AESGCM_AARCH64_AARCH64MAIN_WRAPPER_H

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

#endif /* RING_AEAD_AESGCM_AARCH64_AARCH64MAIN_AEAD_AESGCM_AARCH64_AARCH64MAIN_WRAPPER_H */
