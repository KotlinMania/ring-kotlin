#ifndef RING_AEAD_POLY1305_FFI_FALLBACK_AEAD_POLY1305_FFI_FALLBACK_WRAPPER_H
#define RING_AEAD_POLY1305_FFI_FALLBACK_AEAD_POLY1305_FFI_FALLBACK_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringAeadPoly1305FfiFallbackNewContextExternCryptoPoly1305Init(void* state, void* key);
void ringAeadPoly1305FfiFallbackUpdateInternalExternCryptoPoly1305Update(void* state, void* input, uint64_t inLen);
void ringAeadPoly1305FfiFallbackFinishExternCryptoPoly1305Finish(void* statep, void* mac);

#ifdef __cplusplus
}
#endif

#endif /* RING_AEAD_POLY1305_FFI_FALLBACK_AEAD_POLY1305_FFI_FALLBACK_WRAPPER_H */
