#ifndef RING_AEAD_GCM_VCLMULAVX2_X86_64MAIN_AEAD_GCM_VCLMULAVX2_X86_64MAIN_WRAPPER_H
#define RING_AEAD_GCM_VCLMULAVX2_X86_64MAIN_AEAD_GCM_VCLMULAVX2_X86_64MAIN_WRAPPER_H
#if defined(__x86_64__) || defined(_M_X64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringAeadGcmVclmulavx2X8664mainNewExternGcmInitVpclmulqdqAvx2(void* hTable, void* h);
void ringAeadGcmVclmulavx2X8664mainUpdateBlockExternGcmGhashVpclmulqdqAvx21(void* xi, void* htable, void* inp, uint64_t len);

#ifdef __cplusplus
}
#endif

#endif /* defined(__x86_64__) || defined(_M_X64) */
#endif /* RING_AEAD_GCM_VCLMULAVX2_X86_64MAIN_AEAD_GCM_VCLMULAVX2_X86_64MAIN_WRAPPER_H */
