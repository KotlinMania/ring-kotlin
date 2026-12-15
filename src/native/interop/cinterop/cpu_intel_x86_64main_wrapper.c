#if defined(__x86_64__) || defined(_M_X64)
#include "cpu_intel_x86_64main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__OPENSSL_cpuid_setup(void*);
extern void* ring_core_0_17_14__avx2_available;
extern void* ring_core_0_17_14__adx_bmi2_available;

void* ringCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternAVX2AVAILABLE(void) {
#if (defined(__x86_64__) || defined(_M_X64))
    void** km_sym_ptr = &ring_core_0_17_14__avx2_available;
#else
    void** km_sym_ptr = NULL;
#endif
    return km_sym_ptr;
}

void* ringCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternADXBMI2AVAILABLE(void) {
#if (defined(__x86_64__) || defined(_M_X64))
    void** km_sym_ptr = &ring_core_0_17_14__adx_bmi2_available;
#else
    void** km_sym_ptr = NULL;
#endif
    return km_sym_ptr;
}

void ringCpuIntelX8664mainGetOrInitExternOpensslCpuidSetup(void* out) {
    ring_core_0_17_14__OPENSSL_cpuid_setup(out);
}

#endif /* defined(__x86_64__) || defined(_M_X64) */
