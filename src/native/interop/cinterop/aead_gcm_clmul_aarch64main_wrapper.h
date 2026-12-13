#ifndef RING_AEAD_GCM_CLMUL_AARCH64MAIN_AEAD_GCM_CLMUL_AARCH64MAIN_WRAPPER_H
#define RING_AEAD_GCM_CLMUL_AARCH64MAIN_AEAD_GCM_CLMUL_AARCH64MAIN_WRAPPER_H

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

#endif /* RING_AEAD_GCM_CLMUL_AARCH64MAIN_AEAD_GCM_CLMUL_AARCH64MAIN_WRAPPER_H */
