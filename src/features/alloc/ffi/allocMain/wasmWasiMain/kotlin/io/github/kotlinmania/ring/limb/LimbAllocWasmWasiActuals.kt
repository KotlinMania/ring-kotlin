@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.withFunctionsCalledByC

// The C wrapper is import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringLimbAllocMainFold5BitWindowsExternLimbsWindow5SplitWindow")
private external fun wasiRingLimbAllocMainFold5BitWindowsExternLimbsWindow5SplitWindow(p0: Long, p1: Long, p2: Long): Long

internal actual fun fold5BitWindowsExternLimbsWindow5SplitWindow(lowerLimb: Limb, higherLimb: Limb, indexWithinWord: ULong): Window =
    withFunctionsCalledByC { wasiRingLimbAllocMainFold5BitWindowsExternLimbsWindow5SplitWindow(lowerLimb.toLong(), higherLimb.toLong(), indexWithinWord.toLong()) }.toULong()

@kotlin.wasm.WasmImport("ring", "ringLimbAllocMainFold5BitWindowsExternLimbsWindow5UnsplitWindow")
private external fun wasiRingLimbAllocMainFold5BitWindowsExternLimbsWindow5UnsplitWindow(p0: Long, p1: Long): Long

internal actual fun fold5BitWindowsExternLimbsWindow5UnsplitWindow(limb: Limb, indexWithinWord: ULong): Window =
    withFunctionsCalledByC { wasiRingLimbAllocMainFold5BitWindowsExternLimbsWindow5UnsplitWindow(limb.toLong(), indexWithinWord.toLong()) }.toULong()
