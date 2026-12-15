#if defined(__x86_64__) || defined(_M_X64)
#include "aead_aesgcm_aeshwclmulmovbe_x86_64main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern uint64_t ring_core_0_17_14__aesni_gcm_encrypt(void*, void*, uint64_t, void*, void*, void*, void*);
extern uint64_t ring_core_0_17_14__aesni_gcm_decrypt(void*, void*, uint64_t, void*, void*, void*, void*);

uint64_t ringAeadAesgcmAeshwclmulmovbeX8664mainSealExternAesniGcmEncrypt(void* input, void* output, uint64_t len, void* key, void* ivec, void* htable, void* xi) {
#if (defined(__x86_64__) || defined(_M_X64))
    return (uint64_t)ring_core_0_17_14__aesni_gcm_encrypt(input, output, len, key, ivec, htable, xi);
#else
    (void)input;
    (void)output;
    (void)len;
    (void)key;
    (void)ivec;
    (void)htable;
    (void)xi;
    errno = ENOSYS;
    return 0;
#endif
}

uint64_t ringAeadAesgcmAeshwclmulmovbeX8664mainOpenExternAesniGcmDecrypt(void* input, void* output, uint64_t len, void* key, void* ivec, void* htable, void* xi) {
#if (defined(__x86_64__) || defined(_M_X64))
    return (uint64_t)ring_core_0_17_14__aesni_gcm_decrypt(input, output, len, key, ivec, htable, xi);
#else
    (void)input;
    (void)output;
    (void)len;
    (void)key;
    (void)ivec;
    (void)htable;
    (void)xi;
    errno = ENOSYS;
    return 0;
#endif
}

#endif /* defined(__x86_64__) || defined(_M_X64) */
