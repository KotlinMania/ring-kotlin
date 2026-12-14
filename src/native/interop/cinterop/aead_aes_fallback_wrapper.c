#include "aead_aes_fallback_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern int32_t ring_core_0_17_14__aes_nohw_set_encrypt_key(void*, int, void*);
extern void ring_core_0_17_14__aes_nohw_encrypt(void*, void*, void*);
extern void ring_core_0_17_14__aes_nohw_ctr32_encrypt_blocks(void*, void*, uint64_t, void*, void*);

int32_t ringAeadAesFallbackNewExternAesNohwSetEncryptKey(void* userKey, void* bits, void* key) {
    return (int32_t)ring_core_0_17_14__aes_nohw_set_encrypt_key(userKey, *(int*)bits, key);
}

void ringAeadAesFallbackEncryptBlockExternAesNohwEncrypt(void* a, void* r, void* key) {
    ring_core_0_17_14__aes_nohw_encrypt(a, r, key);
}

void ringAeadAesFallbackCtr32EncryptWithinExternAesNohwCtr32EncryptBlocks(void* input, void* output, uint64_t blocks, void* key, void* ivec) {
    ring_core_0_17_14__aes_nohw_ctr32_encrypt_blocks(input, output, blocks, key, ivec);
}

