#include "ec_suiteb_ops_android_native_x64test_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__ecp_nistz256_neg(void*, void*);

void ringEcSuitebOpsAndroidNativeX64testP256ElemNegTestExternEcpNistz256Neg(void* r, void* a) {
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__ecp_nistz256_neg(r, a);
#else
    (void)r;
    (void)a;
    errno = ENOSYS;
#endif
}

