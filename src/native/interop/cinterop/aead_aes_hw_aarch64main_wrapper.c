#if defined(__aarch64__) || defined(_M_ARM64)
#include "aead_aes_hw_aarch64main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern int32_t ring_core_0_17_14__aes_hw_set_encrypt_key(void*, int, void*);
extern void ring_core_0_17_14__aes_hw_ctr32_encrypt_blocks(void*, void*, uint64_t, void*, void*);

int32_t ringAeadAesHwAarch64mainNewExternAesHwSetEncryptKey(void* userKey, void* bits, void* key) {
    return (int32_t)ring_core_0_17_14__aes_hw_set_encrypt_key(userKey, *(int*)bits, key);
}

void ringAeadAesHwAarch64mainCtr32EncryptWithinExternAesHwCtr32EncryptBlocks(void* input, void* output, uint64_t blocks, void* key, void* ivec) {
    ring_core_0_17_14__aes_hw_ctr32_encrypt_blocks(input, output, blocks, key, ivec);
}

#endif /* defined(__aarch64__) || defined(_M_ARM64) */
