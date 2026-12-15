#if defined(__aarch64__) || defined(_M_ARM64)
#include "aead_aes_vp_aarch64main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern int32_t ring_core_0_17_14__vpaes_set_encrypt_key(void*, int, void*);
extern void ring_core_0_17_14__vpaes_ctr32_encrypt_blocks(void*, void*, uint64_t, void*, void*);

int32_t ringAeadAesVpAarch64mainNewExternVpaesSetEncryptKey(void* userKey, void* bits, void* key) {
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__arm__) || defined(_M_ARM)) || (defined(__i386__) || defined(_M_IX86)) || (defined(__x86_64__) || defined(_M_X64))
    return (int32_t)ring_core_0_17_14__vpaes_set_encrypt_key(userKey, *(int*)bits, key);
#else
    (void)userKey;
    (void)bits;
    (void)key;
    errno = ENOSYS;
    return -1;
#endif
}

void ringAeadAesVpAarch64mainCtr32EncryptWithinExternVpaesCtr32EncryptBlocks(void* input, void* output, uint64_t blocks, void* key, void* ivec) {
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__x86_64__) || defined(_M_X64)) || (defined(__arm__) || defined(_M_ARM))
    ring_core_0_17_14__vpaes_ctr32_encrypt_blocks(input, output, blocks, key, ivec);
#else
    (void)input;
    (void)output;
    (void)blocks;
    (void)key;
    (void)ivec;
    errno = ENOSYS;
#endif
}

#endif /* defined(__aarch64__) || defined(_M_ARM64) */
