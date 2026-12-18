#ifndef RING_ARITHMETIC_BIGINT_ARITHMETIC_BIGINT_WRAPPER_H
#define RING_ARITHMETIC_BIGINT_ARITHMETIC_BIGINT_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

void ringArithmeticBigintElemSubExternLimbsSubMod(void* r, void* a, void* b, void* m, uint64_t numLimbs);
void ringArithmeticBigintGatherExternLimbsSelect51232(void* r, void* table, uint64_t numLimbs, uint64_t i, void* km_ret);

#ifdef __cplusplus
}
#endif

#endif /* RING_ARITHMETIC_BIGINT_ARITHMETIC_BIGINT_WRAPPER_H */
