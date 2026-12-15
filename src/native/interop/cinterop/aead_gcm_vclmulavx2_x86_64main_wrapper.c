#if defined(__x86_64__) || defined(_M_X64)
#include "aead_gcm_vclmulavx2_x86_64main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__gcm_init_vpclmulqdq_avx2(void*, void*);
extern void ring_core_0_17_14__gcm_ghash_vpclmulqdq_avx2_1(void*, void*, void*, uint64_t);

void ringAeadGcmVclmulavx2X8664mainNewExternGcmInitVpclmulqdqAvx2(void* hTable, void* h) {
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__gcm_init_vpclmulqdq_avx2(hTable, h);
#else
    (void)hTable;
    (void)h;
    errno = ENOSYS;
#endif
}

void ringAeadGcmVclmulavx2X8664mainUpdateBlockExternGcmGhashVpclmulqdqAvx21(void* xi, void* htable, void* inp, uint64_t len) {
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__gcm_ghash_vpclmulqdq_avx2_1(xi, htable, inp, len);
#else
    (void)xi;
    (void)htable;
    (void)inp;
    (void)len;
    errno = ENOSYS;
#endif
}

#endif /* defined(__x86_64__) || defined(_M_X64) */
