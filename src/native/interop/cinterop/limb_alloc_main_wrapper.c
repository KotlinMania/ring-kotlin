#include "limb_alloc_main_wrapper.h"
#include <errno.h>

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern uint64_t ring_core_0_17_14__LIMBS_window5_split_window(uint64_t, uint64_t, size_t);
extern uint64_t ring_core_0_17_14__LIMBS_window5_unsplit_window(uint64_t, size_t);

uint64_t ringLimbAllocMainFold5BitWindowsExternLimbsWindow5SplitWindow(uint64_t lowerLimb, uint64_t higherLimb, uint64_t indexWithinWord) {
    return (uint64_t)ring_core_0_17_14__LIMBS_window5_split_window(lowerLimb, higherLimb, indexWithinWord);
}

uint64_t ringLimbAllocMainFold5BitWindowsExternLimbsWindow5UnsplitWindow(uint64_t limb, uint64_t indexWithinWord) {
    return (uint64_t)ring_core_0_17_14__LIMBS_window5_unsplit_window(limb, indexWithinWord);
}

