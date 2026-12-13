#if defined(__aarch64__) || defined(_M_ARM64)
#include "aead_gcm_clmul_aarch64main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__gcm_init_clmul(void*, void*);
extern void ring_core_0_17_14__gcm_gmult_clmul(void*, void*);

void ringAeadGcmClmulAarch64mainNewExternGcmInitClmul(void* hTable, void* h) {
    ring_core_0_17_14__gcm_init_clmul(hTable, h);
}

void ringAeadGcmClmulAarch64mainUpdateBlockExternGcmGmultClmul(void* xi, void* htable) {
    ring_core_0_17_14__gcm_gmult_clmul(xi, htable);
}

#endif /* defined(__aarch64__) || defined(_M_ARM64) */
