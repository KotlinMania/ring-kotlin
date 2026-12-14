#include "digest_sha2_sha2_64_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern void ring_core_0_17_14__sha512_block_data_order_nohw(void*, void*, uint64_t);
extern void ring_core_0_17_14__sha512_block_data_order_hw(void*, void*, uint64_t);

void ringDigestSha2Sha264BlockDataOrder64ExternSha512BlockDataOrderNohw(void* state, void* data, uint64_t num) {
    ring_core_0_17_14__sha512_block_data_order_nohw(state, data, num);
}

void ringDigestSha2Sha264BlockDataOrder64ExternSha512BlockDataOrderHw(void* state, void* data, uint64_t num) {
    ring_core_0_17_14__sha512_block_data_order_hw(state, data, num);
}

