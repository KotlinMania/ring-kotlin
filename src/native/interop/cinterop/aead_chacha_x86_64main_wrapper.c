#if defined(__x86_64__) || defined(_M_X64)
#include "aead_chacha_x86_64main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__ChaCha20_ctr32_avx2(void*, void*, size_t, void*, void*);
extern void ring_core_0_17_14__ChaCha20_ctr32_ssse3_4x(void*, void*, size_t, void*, void*);
extern void ring_core_0_17_14__ChaCha20_ctr32_nohw(void*, void*, size_t, void*, void*);

void ringAeadChachaX8664mainEncryptExternChaCha20Ctr32Avx2(void* out, void* in, uint64_t inLen, void* key, void* counter) {
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__ChaCha20_ctr32_avx2(out, in, inLen, key, counter);
#else
    (void)out;
    (void)in;
    (void)inLen;
    (void)key;
    (void)counter;
    errno = ENOSYS;
#endif
}

void ringAeadChachaX8664mainEncryptExternChaCha20Ctr32Ssse34x(void* out, void* in, uint64_t inLen, void* key, void* counter) {
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__ChaCha20_ctr32_ssse3_4x(out, in, inLen, key, counter);
#else
    (void)out;
    (void)in;
    (void)inLen;
    (void)key;
    (void)counter;
    errno = ENOSYS;
#endif
}

void ringAeadChachaX8664mainEncryptExternChaCha20Ctr32Nohw(void* out, void* in, uint64_t inLen, void* key, void* counter) {
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__arm__) || defined(_M_ARM)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__ChaCha20_ctr32_nohw(out, in, inLen, key, counter);
#else
    (void)out;
    (void)in;
    (void)inLen;
    (void)key;
    (void)counter;
    errno = ENOSYS;
#endif
}

#endif /* defined(__x86_64__) || defined(_M_X64) */
