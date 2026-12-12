#ifndef RING_AEAD_GCM_NEON_AARCH64MAIN_AEAD_GCM_NEON_AARCH64MAIN_WRAPPER_H
#define RING_AEAD_GCM_NEON_AARCH64MAIN_AEAD_GCM_NEON_AARCH64MAIN_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringAeadGcmNeonAarch64mainUpdateBlockExternGcmGmultNeon(void* xi, void* htable);

#ifdef __cplusplus
}
#endif

#endif /* RING_AEAD_GCM_NEON_AARCH64MAIN_AEAD_GCM_NEON_AARCH64MAIN_WRAPPER_H */
