#if defined(__aarch64__) || defined(_M_ARM64)
#include "aead_aesgcm_aarch64_aarch64main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__aes_gcm_enc_kernel(void*, uint64_t, void*, void*, void*, void*, void*);
extern void ring_core_0_17_14__aes_gcm_dec_kernel(void*, uint64_t, void*, void*, void*, void*, void*);

void ringAeadAesgcmAarch64Aarch64mainSealWholeExternAesGcmEncKernel(void* input, uint64_t inBits, void* output, void* xi, void* ivec, void* key, void* htable) {
#if (defined(__aarch64__) || defined(_M_ARM64))
    ring_core_0_17_14__aes_gcm_enc_kernel(input, inBits, output, xi, ivec, key, htable);
#else
    (void)input;
    (void)inBits;
    (void)output;
    (void)xi;
    (void)ivec;
    (void)key;
    (void)htable;
    errno = ENOSYS;
#endif
}

void ringAeadAesgcmAarch64Aarch64mainOpenWholeExternAesGcmDecKernel(void* input, uint64_t inBits, void* output, void* xi, void* ivec, void* key, void* htable) {
#if (defined(__aarch64__) || defined(_M_ARM64))
    ring_core_0_17_14__aes_gcm_dec_kernel(input, inBits, output, xi, ivec, key, htable);
#else
    (void)input;
    (void)inBits;
    (void)output;
    (void)xi;
    (void)ivec;
    (void)key;
    (void)htable;
    errno = ENOSYS;
#endif
}

#endif /* defined(__aarch64__) || defined(_M_ARM64) */
