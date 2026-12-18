#ifndef RING_AEAD_AES_HW_X86_64MAIN_AEAD_AES_HW_X86_64MAIN_WRAPPER_H
#define RING_AEAD_AES_HW_X86_64MAIN_AEAD_AES_HW_X86_64MAIN_WRAPPER_H
#if defined(__x86_64__) || defined(_M_X64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

int32_t ringAeadAesHwX8664mainNewExternAesHwSetEncryptKeyAlt(void* userKey, int32_t bits, void* key);
int32_t ringAeadAesHwX8664mainNewExternAesHwSetEncryptKeyBase(void* userKey, int32_t bits, void* key);
void ringAeadAesHwX8664mainCtr32EncryptWithinExternAesHwCtr32EncryptBlocks(void* input, void* output, uint64_t blocks, void* key, void* ivec);

#ifdef __cplusplus
}
#endif

#endif /* defined(__x86_64__) || defined(_M_X64) */
#endif /* RING_AEAD_AES_HW_X86_64MAIN_AEAD_AES_HW_X86_64MAIN_WRAPPER_H */
