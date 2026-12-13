#ifndef RING_AEAD_GCM_CLMULAVXMOVBE_X86_64MAIN_AEAD_GCM_CLMULAVXMOVBE_X86_64MAIN_WRAPPER_H
#define RING_AEAD_GCM_CLMULAVXMOVBE_X86_64MAIN_AEAD_GCM_CLMULAVXMOVBE_X86_64MAIN_WRAPPER_H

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

#endif /* RING_AEAD_GCM_CLMULAVXMOVBE_X86_64MAIN_AEAD_GCM_CLMULAVXMOVBE_X86_64MAIN_WRAPPER_H */
