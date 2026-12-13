@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.digest.sha2.sha232

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

// The host provides the C wrapper as import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringDigestSha2Sha232BlockDataOrder32ExternSha256BlockDataOrderNohw")
private external fun wasiRingDigestSha2Sha232BlockDataOrder32ExternSha256BlockDataOrderNohw(p0: Int, p1: Int, p2: Long)

internal actual fun blockDataOrder32ExternSha256BlockDataOrderNohw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    wasiRingDigestSha2Sha232BlockDataOrder32ExternSha256BlockDataOrderNohw(state1.rawAddress.toInt(), data1.rawAddress.toInt(), num.get().toLong())
}

@kotlin.wasm.WasmImport("ring", "ringDigestSha2Sha232BlockDataOrder32ExternSha256BlockDataOrderHw")
private external fun wasiRingDigestSha2Sha232BlockDataOrder32ExternSha256BlockDataOrderHw(p0: Int, p1: Int, p2: Long)

internal actual fun blockDataOrder32ExternSha256BlockDataOrderHw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    wasiRingDigestSha2Sha232BlockDataOrder32ExternSha256BlockDataOrderHw(state1.rawAddress.toInt(), data1.rawAddress.toInt(), num.get().toLong())
}
