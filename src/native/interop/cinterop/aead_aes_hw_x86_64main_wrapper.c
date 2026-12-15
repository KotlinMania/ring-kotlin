#if defined(__x86_64__) || defined(_M_X64)
#include "aead_aes_hw_x86_64main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern int32_t ring_core_0_17_14__aes_hw_set_encrypt_key_alt(void*, int, void*);
extern int32_t ring_core_0_17_14__aes_hw_set_encrypt_key_base(void*, int, void*);
extern void ring_core_0_17_14__aes_hw_ctr32_encrypt_blocks(void*, void*, uint64_t, void*, void*);

int32_t ringAeadAesHwX8664mainNewExternAesHwSetEncryptKeyAlt(void* userKey, void* bits, void* key) {
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__i386__) || defined(_M_IX86)) || (defined(__x86_64__) || defined(_M_X64))
    return (int32_t)ring_core_0_17_14__aes_hw_set_encrypt_key_alt(userKey, *(int*)bits, key);
#else
    (void)userKey;
    (void)bits;
    (void)key;
    errno = ENOSYS;
    return -1;
#endif
}

int32_t ringAeadAesHwX8664mainNewExternAesHwSetEncryptKeyBase(void* userKey, void* bits, void* key) {
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__i386__) || defined(_M_IX86)) || (defined(__x86_64__) || defined(_M_X64))
    return (int32_t)ring_core_0_17_14__aes_hw_set_encrypt_key_base(userKey, *(int*)bits, key);
#else
    (void)userKey;
    (void)bits;
    (void)key;
    errno = ENOSYS;
    return -1;
#endif
}

void ringAeadAesHwX8664mainCtr32EncryptWithinExternAesHwCtr32EncryptBlocks(void* input, void* output, uint64_t blocks, void* key, void* ivec) {
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__i386__) || defined(_M_IX86)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__aes_hw_ctr32_encrypt_blocks(input, output, blocks, key, ivec);
#else
    (void)input;
    (void)output;
    (void)blocks;
    (void)key;
    (void)ivec;
    errno = ENOSYS;
#endif
}

#endif /* defined(__x86_64__) || defined(_M_X64) */
