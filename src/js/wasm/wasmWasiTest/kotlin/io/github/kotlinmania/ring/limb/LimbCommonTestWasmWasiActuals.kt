@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.c.SizeT

// The host provides the C wrapper as import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringLimbCommonTestLimbShr")
private external fun wasiRingLimbCommonTestLimbShr(p0: Long, p1: Long): Long

public actual fun limbShr(a: Limb, shift: SizeT): Limb =
    wasiRingLimbCommonTestLimbShr(a.toLong(), shift.toLong()).toULong()
