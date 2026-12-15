#if defined(__aarch64__) || defined(_M_ARM64)
#include "aead_gcm_clmul_aarch64main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__gcm_init_clmul(void*, void*);
extern void ring_core_0_17_14__gcm_gmult_clmul(void*, void*);

void ringAeadGcmClmulAarch64mainNewExternGcmInitClmul(void* hTable, void* h) {
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__i386__) || defined(_M_IX86)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__gcm_init_clmul(hTable, h);
#else
    (void)hTable;
    (void)h;
    errno = ENOSYS;
#endif
}

void ringAeadGcmClmulAarch64mainUpdateBlockExternGcmGmultClmul(void* xi, void* htable) {
#if (defined(__aarch64__) || defined(_M_ARM64))
    ring_core_0_17_14__gcm_gmult_clmul(xi, htable);
#else
    (void)xi;
    (void)htable;
    errno = ENOSYS;
#endif
}

#endif /* defined(__aarch64__) || defined(_M_ARM64) */
