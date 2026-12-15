#if defined(__x86_64__) || defined(_M_X64)
#include "aead_gcm_clmul_x86_64main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__gcm_init_clmul(void*, void*);
extern void ring_core_0_17_14__gcm_ghash_clmul(void*, void*, void*, uint64_t);

void ringAeadGcmClmulX8664mainNewExternGcmInitClmul(void* hTable, void* h) {
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__i386__) || defined(_M_IX86)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__gcm_init_clmul(hTable, h);
#else
    (void)hTable;
    (void)h;
    errno = ENOSYS;
#endif
}

void ringAeadGcmClmulX8664mainUpdateBlocksExternGcmGhashClmul(void* xi, void* htable, void* inp, uint64_t len) {
#if (defined(__i386__) || defined(_M_IX86)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__gcm_ghash_clmul(xi, htable, inp, len);
#else
    (void)xi;
    (void)htable;
    (void)inp;
    (void)len;
    errno = ENOSYS;
#endif
}

#endif /* defined(__x86_64__) || defined(_M_X64) */
