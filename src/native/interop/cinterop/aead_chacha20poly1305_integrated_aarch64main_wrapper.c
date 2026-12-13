#if defined(__aarch64__) || defined(_M_ARM64)
#include "aead_chacha20poly1305_integrated_aarch64main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__chacha20_poly1305_seal(void*, void*, uint64_t, void*, uint64_t, void*);
extern void ring_core_0_17_14__chacha20_poly1305_open(void*, void*, uint64_t, void*, uint64_t, void*);

void ringAeadChacha20poly1305IntegratedAarch64mainSealExternChacha20Poly1305Seal(void* outCiphertext, void* plaintext, uint64_t plaintextLen, void* ad, uint64_t adLen, void* data) {
    ring_core_0_17_14__chacha20_poly1305_seal(outCiphertext, plaintext, plaintextLen, ad, adLen, data);
}

void ringAeadChacha20poly1305IntegratedAarch64mainOpenExternChacha20Poly1305Open(void* outPlaintext, void* ciphertext, uint64_t plaintextLen, void* ad, uint64_t adLen, void* data) {
    ring_core_0_17_14__chacha20_poly1305_open(outPlaintext, ciphertext, plaintextLen, ad, adLen, data);
}

#endif /* defined(__aarch64__) || defined(_M_ARM64) */
