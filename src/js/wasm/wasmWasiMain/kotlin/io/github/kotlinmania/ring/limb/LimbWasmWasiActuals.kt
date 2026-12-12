@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.c.SizeT

// The host must provide the C companion wrapper exports in import module ring.
public actual fun limbShr(a: Limb, shift: SizeT): Limb =
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringLimbLimbShr")
