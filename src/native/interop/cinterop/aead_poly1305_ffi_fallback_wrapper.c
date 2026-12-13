#include "aead_poly1305_ffi_fallback_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__CRYPTO_poly1305_init(void*, void*);
extern void ring_core_0_17_14__CRYPTO_poly1305_update(void*, void*, uint64_t);
extern void ring_core_0_17_14__CRYPTO_poly1305_finish(void*, void*);

void ringAeadPoly1305FfiFallbackNewContextExternCryptoPoly1305Init(void* state, void* key) {
    ring_core_0_17_14__CRYPTO_poly1305_init(state, key);
}

void ringAeadPoly1305FfiFallbackUpdateInternalExternCryptoPoly1305Update(void* state, void* input, uint64_t inLen) {
    ring_core_0_17_14__CRYPTO_poly1305_update(state, input, inLen);
}

void ringAeadPoly1305FfiFallbackFinishExternCryptoPoly1305Finish(void* statep, void* mac) {
    ring_core_0_17_14__CRYPTO_poly1305_finish(statep, mac);
}

