#if defined(__x86_64__) || defined(_M_X64)
#include "aead_chacha20poly1305_integrated_x86_64main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__chacha20_poly1305_seal_avx2(void*, void*, uint64_t, void*, uint64_t, void*);
extern void ring_core_0_17_14__chacha20_poly1305_seal_sse41(void*, void*, uint64_t, void*, uint64_t, void*);
extern void ring_core_0_17_14__chacha20_poly1305_open_avx2(void*, void*, uint64_t, void*, uint64_t, void*);
extern void ring_core_0_17_14__chacha20_poly1305_open_sse41(void*, void*, uint64_t, void*, uint64_t, void*);

void ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealAvx2(void* outCiphertext, void* plaintext, uint64_t plaintextLen, void* ad, uint64_t adLen, void* data) {
    ring_core_0_17_14__chacha20_poly1305_seal_avx2(outCiphertext, plaintext, plaintextLen, ad, adLen, data);
}

void ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealSse41(void* outCiphertext, void* plaintext, uint64_t plaintextLen, void* ad, uint64_t adLen, void* data) {
    ring_core_0_17_14__chacha20_poly1305_seal_sse41(outCiphertext, plaintext, plaintextLen, ad, adLen, data);
}

void ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenAvx2(void* outPlaintext, void* ciphertext, uint64_t plaintextLen, void* ad, uint64_t adLen, void* data) {
    ring_core_0_17_14__chacha20_poly1305_open_avx2(outPlaintext, ciphertext, plaintextLen, ad, adLen, data);
}

void ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenSse41(void* outPlaintext, void* ciphertext, uint64_t plaintextLen, void* ad, uint64_t adLen, void* data) {
    ring_core_0_17_14__chacha20_poly1305_open_sse41(outPlaintext, ciphertext, plaintextLen, ad, adLen, data);
}

#endif /* defined(__x86_64__) || defined(_M_X64) */
