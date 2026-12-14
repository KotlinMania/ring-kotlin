#ifndef RING_AEAD_CHACHA20POLY1305_INTEGRATED_X86_64MAIN_AEAD_CHACHA20POLY1305_INTEGRATED_X86_64MAIN_WRAPPER_H
#define RING_AEAD_CHACHA20POLY1305_INTEGRATED_X86_64MAIN_AEAD_CHACHA20POLY1305_INTEGRATED_X86_64MAIN_WRAPPER_H
#if defined(__x86_64__) || defined(_M_X64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealAvx2(void* outCiphertext, void* plaintext, uint64_t plaintextLen, void* ad, uint64_t adLen, void* data);
void ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealSse41(void* outCiphertext, void* plaintext, uint64_t plaintextLen, void* ad, uint64_t adLen, void* data);
void ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenAvx2(void* outPlaintext, void* ciphertext, uint64_t plaintextLen, void* ad, uint64_t adLen, void* data);
void ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenSse41(void* outPlaintext, void* ciphertext, uint64_t plaintextLen, void* ad, uint64_t adLen, void* data);

#ifdef __cplusplus
}
#endif

#endif /* defined(__x86_64__) || defined(_M_X64) */
#endif /* RING_AEAD_CHACHA20POLY1305_INTEGRATED_X86_64MAIN_AEAD_CHACHA20POLY1305_INTEGRATED_X86_64MAIN_WRAPPER_H */
