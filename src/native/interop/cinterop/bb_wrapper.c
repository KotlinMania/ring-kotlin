#include "bb_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern int32_t ring_core_0_17_14__CRYPTO_memcmp(void*, void*, uint64_t);

int32_t ringBbCryptoMemcmp(void* a, void* b, uint64_t len) {
    return (int32_t)ring_core_0_17_14__CRYPTO_memcmp(a, b, len);
}

