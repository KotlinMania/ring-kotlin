#if defined(__x86_64__) || defined(_M_X64)
#include "aead_aes_hw_x86_64main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern int32_t ring_core_0_17_14__aes_hw_set_encrypt_key_alt(void*, int, void*);
extern int32_t ring_core_0_17_14__aes_hw_set_encrypt_key_base(void*, int, void*);
extern void ring_core_0_17_14__aes_hw_ctr32_encrypt_blocks(void*, void*, uint64_t, void*, void*);

int32_t ringAeadAesHwX8664mainNewExternAesHwSetEncryptKeyAlt(void* userKey, void* bits, void* key) {
    return (int32_t)ring_core_0_17_14__aes_hw_set_encrypt_key_alt(userKey, *(int*)bits, key);
}

int32_t ringAeadAesHwX8664mainNewExternAesHwSetEncryptKeyBase(void* userKey, void* bits, void* key) {
    return (int32_t)ring_core_0_17_14__aes_hw_set_encrypt_key_base(userKey, *(int*)bits, key);
}

void ringAeadAesHwX8664mainCtr32EncryptWithinExternAesHwCtr32EncryptBlocks(void* input, void* output, uint64_t blocks, void* key, void* ivec) {
    ring_core_0_17_14__aes_hw_ctr32_encrypt_blocks(input, output, blocks, key, ivec);
}

#endif /* defined(__x86_64__) || defined(_M_X64) */
