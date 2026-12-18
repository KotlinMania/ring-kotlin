#ifndef RING_AEAD_AES_VP_AARCH64MAIN_AEAD_AES_VP_AARCH64MAIN_WRAPPER_H
#define RING_AEAD_AES_VP_AARCH64MAIN_AEAD_AES_VP_AARCH64MAIN_WRAPPER_H
#if defined(__aarch64__) || defined(_M_ARM64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

int32_t ringAeadAesVpAarch64mainNewExternVpaesSetEncryptKey(void* userKey, int32_t bits, void* key);
void ringAeadAesVpAarch64mainCtr32EncryptWithinExternVpaesCtr32EncryptBlocks(void* input, void* output, uint64_t blocks, void* key, void* ivec);

#ifdef __cplusplus
}
#endif

#endif /* defined(__aarch64__) || defined(_M_ARM64) */
#endif /* RING_AEAD_AES_VP_AARCH64MAIN_AEAD_AES_VP_AARCH64MAIN_WRAPPER_H */
