#include "bb_common_test_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern int ring_core_0_17_14__bssl_constant_time_test_main(void);
extern void ring_core_0_17_14__bssl_constant_time_test_conditional_memcpy(void*, void*, uint64_t);
extern void ring_core_0_17_14__bssl_constant_time_test_conditional_memxor(void*, void*, uint64_t);

void ringBbCommonTestTestConstantTimeExternBsslConstantTimeTestMain(void* km_ret) {
    *(int*)km_ret = ring_core_0_17_14__bssl_constant_time_test_main();
}

void ringBbCommonTestConstantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(void* dst, void* src, uint64_t b) {
    ring_core_0_17_14__bssl_constant_time_test_conditional_memcpy(dst, src, b);
}

void ringBbCommonTestConstantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(void* dst, void* src, uint64_t b) {
    ring_core_0_17_14__bssl_constant_time_test_conditional_memxor(dst, src, b);
}

