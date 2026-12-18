#ifndef RING_AEAD_AES_FALLBACK_AEAD_AES_FALLBACK_WRAPPER_H
#define RING_AEAD_AES_FALLBACK_AEAD_AES_FALLBACK_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

int32_t ringAeadAesFallbackNewExternAesNohwSetEncryptKey(void* userKey, int32_t bits, void* key);
void ringAeadAesFallbackEncryptBlockExternAesNohwEncrypt(void* a, void* r, void* key);
void ringAeadAesFallbackCtr32EncryptWithinExternAesNohwCtr32EncryptBlocks(void* input, void* output, uint64_t blocks, void* key, void* ivec);

#ifdef __cplusplus
}
#endif

#endif /* RING_AEAD_AES_FALLBACK_AEAD_AES_FALLBACK_WRAPPER_H */
