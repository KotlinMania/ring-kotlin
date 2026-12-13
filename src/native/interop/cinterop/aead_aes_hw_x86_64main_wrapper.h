#ifndef RING_AEAD_AES_HW_X86_64MAIN_AEAD_AES_HW_X86_64MAIN_WRAPPER_H
#define RING_AEAD_AES_HW_X86_64MAIN_AEAD_AES_HW_X86_64MAIN_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

int32_t ringAeadAesHwX8664mainNewExternAesHwSetEncryptKeyAlt(void* userKey, void* bits, void* key);
int32_t ringAeadAesHwX8664mainNewExternAesHwSetEncryptKeyBase(void* userKey, void* bits, void* key);
void ringAeadAesHwX8664mainCtr32EncryptWithinExternAesHwCtr32EncryptBlocks(void* input, void* output, uint64_t blocks, void* key, void* ivec);

#ifdef __cplusplus
}
#endif

#endif /* RING_AEAD_AES_HW_X86_64MAIN_AEAD_AES_HW_X86_64MAIN_WRAPPER_H */
