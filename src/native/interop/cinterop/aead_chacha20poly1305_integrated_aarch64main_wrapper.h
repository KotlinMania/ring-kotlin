#ifndef RING_AEAD_CHACHA20POLY1305_INTEGRATED_AARCH64MAIN_AEAD_CHACHA20POLY1305_INTEGRATED_AARCH64MAIN_WRAPPER_H
#define RING_AEAD_CHACHA20POLY1305_INTEGRATED_AARCH64MAIN_AEAD_CHACHA20POLY1305_INTEGRATED_AARCH64MAIN_WRAPPER_H
#if defined(__aarch64__) || defined(_M_ARM64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringAeadChacha20poly1305IntegratedAarch64mainSealExternChacha20Poly1305Seal(void* outCiphertext, void* plaintext, uint64_t plaintextLen, void* ad, uint64_t adLen, void* data);
void ringAeadChacha20poly1305IntegratedAarch64mainOpenExternChacha20Poly1305Open(void* outPlaintext, void* ciphertext, uint64_t plaintextLen, void* ad, uint64_t adLen, void* data);

#ifdef __cplusplus
}
#endif

#endif /* defined(__aarch64__) || defined(_M_ARM64) */
#endif /* RING_AEAD_CHACHA20POLY1305_INTEGRATED_AARCH64MAIN_AEAD_CHACHA20POLY1305_INTEGRATED_AARCH64MAIN_WRAPPER_H */
