#ifndef RING_AEAD_GCM_CLMUL_AARCH64MAIN_AEAD_GCM_CLMUL_AARCH64MAIN_WRAPPER_H
#define RING_AEAD_GCM_CLMUL_AARCH64MAIN_AEAD_GCM_CLMUL_AARCH64MAIN_WRAPPER_H
#if defined(__aarch64__) || defined(_M_ARM64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringAeadGcmClmulAarch64mainNewExternGcmInitClmul(void* hTable, void* h);
void ringAeadGcmClmulAarch64mainUpdateBlockExternGcmGmultClmul(void* xi, void* htable);

#ifdef __cplusplus
}
#endif

#endif /* defined(__aarch64__) || defined(_M_ARM64) */
#endif /* RING_AEAD_GCM_CLMUL_AARCH64MAIN_AEAD_GCM_CLMUL_AARCH64MAIN_WRAPPER_H */
