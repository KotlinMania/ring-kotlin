#if defined(__x86_64__) || defined(_M_X64)
#include "aead_aesgcm_vaesclmulavx2_x86_64main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__aes_gcm_enc_update_vaes_avx2(void*, void*, uint64_t, void*, void*, void*, void*);
extern void ring_core_0_17_14__aes_gcm_dec_update_vaes_avx2(void*, void*, uint64_t, void*, void*, void*, void*);

void ringAeadAesgcmVaesclmulavx2X8664mainSealWholeVaesClmulAvx2ExternAesGcmEncUpdateVaesAvx2(void* input, void* output, uint64_t len, void* key, void* ivec, void* htable, void* xi) {
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__aes_gcm_enc_update_vaes_avx2(input, output, len, key, ivec, htable, xi);
#else
    (void)input;
    (void)output;
    (void)len;
    (void)key;
    (void)ivec;
    (void)htable;
    (void)xi;
    errno = ENOSYS;
#endif
}

void ringAeadAesgcmVaesclmulavx2X8664mainOpenWholeVaesClmulAvx2ExternAesGcmDecUpdateVaesAvx2(void* input, void* output, uint64_t len, void* key, void* ivec, void* htable, void* xi) {
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__aes_gcm_dec_update_vaes_avx2(input, output, len, key, ivec, htable, xi);
#else
    (void)input;
    (void)output;
    (void)len;
    (void)key;
    (void)ivec;
    (void)htable;
    (void)xi;
    errno = ENOSYS;
#endif
}

#endif /* defined(__x86_64__) || defined(_M_X64) */
