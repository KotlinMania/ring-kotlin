@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.bb

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

// The host provides the C wrapper as import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringBbCryptoMemcmp")
private external fun wasiRingBbCryptoMemcmp(p0: Int, p1: Int, p2: Long): Int

public actual fun cryptoMemcmp(a: ConstPtr, b: ConstPtr, len: NonZeroSizeT): CInt =
    wasiRingBbCryptoMemcmp(a.rawAddress.toInt(), b.rawAddress.toInt(), len.get().toLong())
