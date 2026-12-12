@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.c.SizeT

// The host must provide the C companion wrapper exports in import module ring.
@kotlin.wasm.WasmImport("ring", "ringLimbCommonTestLimbShr")
private external fun wasiRingLimbCommonTestLimbShr(a: Long, shift: Long): Long

public actual fun limbShr(a: Limb, shift: SizeT): Limb =
    wasiRingLimbCommonTestLimbShr(a.toLong(), shift.toLong()).toULong()
