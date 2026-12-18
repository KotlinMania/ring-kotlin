#ifndef RING_AEAD_CHACHA_X86_64MAIN_AEAD_CHACHA_X86_64MAIN_WRAPPER_H
#define RING_AEAD_CHACHA_X86_64MAIN_AEAD_CHACHA_X86_64MAIN_WRAPPER_H
#if defined(__x86_64__) || defined(_M_X64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringAeadChachaX8664mainEncryptExternChaCha20Ctr32Avx2(void* out, void* in, uint64_t inLen, void* key, void* counter);
void ringAeadChachaX8664mainEncryptExternChaCha20Ctr32Ssse34x(void* out, void* in, uint64_t inLen, void* key, void* counter);
void ringAeadChachaX8664mainEncryptExternChaCha20Ctr32Nohw(void* out, void* in, uint64_t inLen, void* key, void* counter);

#ifdef __cplusplus
}
#endif

#endif /* defined(__x86_64__) || defined(_M_X64) */
#endif /* RING_AEAD_CHACHA_X86_64MAIN_AEAD_CHACHA_X86_64MAIN_WRAPPER_H */
