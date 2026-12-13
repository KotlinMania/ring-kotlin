@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.digest.sha2.sha264

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

// The host provides the C wrapper as import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringDigestSha2Sha264BlockDataOrder64ExternSha512BlockDataOrderNohw")
private external fun wasiRingDigestSha2Sha264BlockDataOrder64ExternSha512BlockDataOrderNohw(p0: Int, p1: Int, p2: Long)

internal actual fun blockDataOrder64ExternSha512BlockDataOrderNohw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    wasiRingDigestSha2Sha264BlockDataOrder64ExternSha512BlockDataOrderNohw(state1.rawAddress.toInt(), data1.rawAddress.toInt(), num.get().toLong())
}

@kotlin.wasm.WasmImport("ring", "ringDigestSha2Sha264BlockDataOrder64ExternSha512BlockDataOrderHw")
private external fun wasiRingDigestSha2Sha264BlockDataOrder64ExternSha512BlockDataOrderHw(p0: Int, p1: Int, p2: Long)

internal actual fun blockDataOrder64ExternSha512BlockDataOrderHw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    wasiRingDigestSha2Sha264BlockDataOrder64ExternSha512BlockDataOrderHw(state1.rawAddress.toInt(), data1.rawAddress.toInt(), num.get().toLong())
}
