#if defined(__aarch64__) || defined(_M_ARM64)
#include "aead_gcm_neon_aarch64main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__gcm_init_neon(void*, void*);
extern void ring_core_0_17_14__gcm_gmult_neon(void*, void*);
extern void ring_core_0_17_14__gcm_ghash_neon(void*, void*, void*, uint64_t);

void ringAeadGcmNeonAarch64mainNewExternGcmInitNeon(void* hTable, void* h) {
    ring_core_0_17_14__gcm_init_neon(hTable, h);
}

void ringAeadGcmNeonAarch64mainUpdateBlockExternGcmGmultNeon(void* xi, void* htable) {
    ring_core_0_17_14__gcm_gmult_neon(xi, htable);
}

void ringAeadGcmNeonAarch64mainUpdateBlocksExternGcmGhashNeon(void* xi, void* htable, void* inp, uint64_t len) {
    ring_core_0_17_14__gcm_ghash_neon(xi, htable, inp, len);
}

#endif /* defined(__aarch64__) || defined(_M_ARM64) */
