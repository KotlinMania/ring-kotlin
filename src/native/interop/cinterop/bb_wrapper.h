#ifndef RING_BB_BB_WRAPPER_H
#define RING_BB_BB_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

int32_t ringBbCryptoMemcmp(void* a, void* b, uint64_t len);

#ifdef __cplusplus
}
#endif

#endif /* RING_BB_BB_WRAPPER_H */
