@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.c.SizeT

public actual fun limbShr(a: Limb, shift: SizeT): Limb =
    throw UnsupportedOperationException("Native FFI addon is not available")
