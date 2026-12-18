#ifndef RING_BB_COMMON_TEST_BB_COMMON_TEST_WRAPPER_H
#define RING_BB_COMMON_TEST_BB_COMMON_TEST_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringBbCommonTestTestConstantTimeExternBsslConstantTimeTestMain(void* km_ret);
void ringBbCommonTestConstantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(void* dst, void* src, uint64_t b);
void ringBbCommonTestConstantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(void* dst, void* src, uint64_t b);

#ifdef __cplusplus
}
#endif

#endif /* RING_BB_COMMON_TEST_BB_COMMON_TEST_WRAPPER_H */
