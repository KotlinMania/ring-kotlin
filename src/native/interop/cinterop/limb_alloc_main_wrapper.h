#ifndef RING_LIMB_ALLOC_MAIN_LIMB_ALLOC_MAIN_WRAPPER_H
#define RING_LIMB_ALLOC_MAIN_LIMB_ALLOC_MAIN_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

uint64_t ringLimbAllocMainFold5BitWindowsExternLimbsWindow5SplitWindow(uint64_t lowerLimb, uint64_t higherLimb, uint64_t indexWithinWord);
uint64_t ringLimbAllocMainFold5BitWindowsExternLimbsWindow5UnsplitWindow(uint64_t limb, uint64_t indexWithinWord);

#ifdef __cplusplus
}
#endif

#endif /* RING_LIMB_ALLOC_MAIN_LIMB_ALLOC_MAIN_WRAPPER_H */
