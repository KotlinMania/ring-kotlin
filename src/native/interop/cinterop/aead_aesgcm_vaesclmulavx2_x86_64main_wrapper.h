#ifndef RING_AEAD_AESGCM_VAESCLMULAVX2_X86_64MAIN_AEAD_AESGCM_VAESCLMULAVX2_X86_64MAIN_WRAPPER_H
#define RING_AEAD_AESGCM_VAESCLMULAVX2_X86_64MAIN_AEAD_AESGCM_VAESCLMULAVX2_X86_64MAIN_WRAPPER_H
#if defined(__x86_64__) || defined(_M_X64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringAeadAesgcmVaesclmulavx2X8664mainSealWholeVaesClmulAvx2ExternAesGcmEncUpdateVaesAvx2(void* input, void* output, uint64_t len, void* key, void* ivec, void* htable, void* xi);
void ringAeadAesgcmVaesclmulavx2X8664mainOpenWholeVaesClmulAvx2ExternAesGcmDecUpdateVaesAvx2(void* input, void* output, uint64_t len, void* key, void* ivec, void* htable, void* xi);

#ifdef __cplusplus
}
#endif

#endif /* defined(__x86_64__) || defined(_M_X64) */
#endif /* RING_AEAD_AESGCM_VAESCLMULAVX2_X86_64MAIN_AEAD_AESGCM_VAESCLMULAVX2_X86_64MAIN_WRAPPER_H */
