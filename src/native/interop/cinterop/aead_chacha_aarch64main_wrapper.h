#ifndef RING_AEAD_CHACHA_AARCH64MAIN_AEAD_CHACHA_AARCH64MAIN_WRAPPER_H
#define RING_AEAD_CHACHA_AARCH64MAIN_AEAD_CHACHA_AARCH64MAIN_WRAPPER_H
#if defined(__aarch64__) || defined(_M_ARM64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringAeadChachaAarch64mainEncryptExternChaCha20Ctr32Neon(void* out, void* in, uint64_t inLen, void* key, void* counter);
void ringAeadChachaAarch64mainEncryptExternChaCha20Ctr32Nohw(void* out, void* in, uint64_t inLen, void* key, void* counter);

#ifdef __cplusplus
}
#endif

#endif /* defined(__aarch64__) || defined(_M_ARM64) */
#endif /* RING_AEAD_CHACHA_AARCH64MAIN_AEAD_CHACHA_AARCH64MAIN_WRAPPER_H */
