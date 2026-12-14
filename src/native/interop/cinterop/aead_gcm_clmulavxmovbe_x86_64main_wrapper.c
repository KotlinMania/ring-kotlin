#if defined(__x86_64__) || defined(_M_X64)
#include "aead_gcm_clmulavxmovbe_x86_64main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__gcm_init_avx(void*, void*);
extern void ring_core_0_17_14__gcm_ghash_avx(void*, void*, void*, uint64_t);

void ringAeadGcmClmulavxmovbeX8664mainNewExternGcmInitAvx(void* hTable, void* h) {
    ring_core_0_17_14__gcm_init_avx(hTable, h);
}

void ringAeadGcmClmulavxmovbeX8664mainUpdateBlocksExternGcmGhashAvx(void* xi, void* htable, void* inp, uint64_t len) {
    ring_core_0_17_14__gcm_ghash_avx(xi, htable, inp, len);
}

#endif /* defined(__x86_64__) || defined(_M_X64) */
