#if defined(__x86_64__) || defined(_M_X64)
#include "digest_sha2_sha2_64_x86_64main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__sha512_block_data_order_nohw(void*, void*, size_t);
extern void ring_core_0_17_14__sha512_block_data_order_avx(void*, void*, size_t);

void ringDigestSha2Sha264X8664mainBlockDataOrder64ExternSha512BlockDataOrderNohw(void* state, void* data, uint64_t num) {
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__arm__) || defined(_M_ARM)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__sha512_block_data_order_nohw(state, data, num);
#else
    (void)state;
    (void)data;
    (void)num;
    errno = ENOSYS;
#endif
}

void ringDigestSha2Sha264X8664mainBlockDataOrder64ExternSha512BlockDataOrderAvx(void* state, void* data, uint64_t num) {
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__sha512_block_data_order_avx(state, data, num);
#else
    (void)state;
    (void)data;
    (void)num;
    errno = ENOSYS;
#endif
}

#endif /* defined(__x86_64__) || defined(_M_X64) */
