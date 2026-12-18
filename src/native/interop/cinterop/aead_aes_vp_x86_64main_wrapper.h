#ifndef RING_AEAD_AES_VP_X86_64MAIN_AEAD_AES_VP_X86_64MAIN_WRAPPER_H
#define RING_AEAD_AES_VP_X86_64MAIN_AEAD_AES_VP_X86_64MAIN_WRAPPER_H
#if defined(__x86_64__) || defined(_M_X64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

int32_t ringAeadAesVpX8664mainNewExternVpaesSetEncryptKey(void* userKey, int32_t bits, void* key);
void ringAeadAesVpX8664mainCtr32EncryptWithinExternVpaesCtr32EncryptBlocks(void* input, void* output, uint64_t blocks, void* key, void* ivec);

#ifdef __cplusplus
}
#endif

#endif /* defined(__x86_64__) || defined(_M_X64) */
#endif /* RING_AEAD_AES_VP_X86_64MAIN_AEAD_AES_VP_X86_64MAIN_WRAPPER_H */
