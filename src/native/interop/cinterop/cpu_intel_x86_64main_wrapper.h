#ifndef RING_CPU_INTEL_X86_64MAIN_CPU_INTEL_X86_64MAIN_WRAPPER_H
#define RING_CPU_INTEL_X86_64MAIN_CPU_INTEL_X86_64MAIN_WRAPPER_H
#if defined(__x86_64__) || defined(_M_X64)

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void* ringCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternAVX2AVAILABLE(void);
void* ringCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternADXBMI2AVAILABLE(void);
void ringCpuIntelX8664mainGetOrInitExternOpensslCpuidSetup(void* out);

#ifdef __cplusplus
}
#endif

#endif /* defined(__x86_64__) || defined(_M_X64) */
#endif /* RING_CPU_INTEL_X86_64MAIN_CPU_INTEL_X86_64MAIN_WRAPPER_H */
