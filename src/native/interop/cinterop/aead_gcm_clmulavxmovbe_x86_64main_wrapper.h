#ifndef RING_AEAD_GCM_CLMULAVXMOVBE_X86_64MAIN_AEAD_GCM_CLMULAVXMOVBE_X86_64MAIN_WRAPPER_H
#define RING_AEAD_GCM_CLMULAVXMOVBE_X86_64MAIN_AEAD_GCM_CLMULAVXMOVBE_X86_64MAIN_WRAPPER_H
#if defined(__x86_64__) || defined(_M_X64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringAeadGcmClmulavxmovbeX8664mainNewExternGcmInitAvx(void* hTable, void* h);
void ringAeadGcmClmulavxmovbeX8664mainUpdateBlocksExternGcmGhashAvx(void* xi, void* htable, void* inp, uint64_t len);

#ifdef __cplusplus
}
#endif

#endif /* defined(__x86_64__) || defined(_M_X64) */
#endif /* RING_AEAD_GCM_CLMULAVXMOVBE_X86_64MAIN_AEAD_GCM_CLMULAVXMOVBE_X86_64MAIN_WRAPPER_H */
