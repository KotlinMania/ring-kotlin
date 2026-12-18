@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.bb

import io.github.kotlinmania.ring.bb.boolmask.BoolMask
import io.github.kotlinmania.ring.withFunctionsCalledByC
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmAllocZeroed
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.result.Result

// The C wrapper is import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringBbCommonTestTestConstantTimeExternBsslConstantTimeTestMain")
private external fun wasiRingBbCommonTestTestConstantTimeExternBsslConstantTimeTestMain(p0: Int)

internal actual fun testConstantTimeExternBsslConstantTimeTestMain(): io.github.kotlinmania.ring.bssl.Result {
    val kmRetLayout =
        io.github.kotlinmania.ring.bssl.Result
            .typeLayout()
    val kmRetSize = maxOf(1L, kmRetLayout.sizeBytes)
    val kmRetAlign = maxOf(1L, kmRetLayout.alignBytes)
    var kmRetAddr = 0L
    try {
        kmRetAddr = kmAllocZeroed(kmRetSize, kmRetAlign)
        withFunctionsCalledByC { wasiRingBbCommonTestTestConstantTimeExternBsslConstantTimeTestMain(kmRetAddr.toInt()) }
        return io.github.kotlinmania.ring.bssl
            .Result(kmRetLayout.readNative(kmRetAddr).value)
    } finally {
        if (kmRetAddr != 0L) kmDealloc(kmRetAddr, kmRetSize, kmRetAlign)
    }
}

@kotlin.wasm.WasmImport("ring", "ringBbCommonTestConstantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy")
private external fun wasiRingBbCommonTestConstantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(p0: Int, p1: Int, p2: Long)

internal actual fun constantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(dst: UByteArray, src: UByteArray, b: BoolMask) {
    val dstLayout = PrimitiveArrayLayouts.uByteArray(dst.size)
    val dstSize = maxOf(1L, dstLayout.sizeBytes)
    val dstAlign = maxOf(1L, dstLayout.alignBytes)
    var dstAddr = 0L
    val srcLayout = PrimitiveArrayLayouts.uByteArray(src.size)
    val srcSize = maxOf(1L, srcLayout.sizeBytes)
    val srcAlign = maxOf(1L, srcLayout.alignBytes)
    var srcAddr = 0L
    try {
        dstAddr = kmAlloc(dstSize, dstAlign)
        dstLayout.writeNative(dstAddr, dst)
        srcAddr = kmAlloc(srcSize, srcAlign)
        srcLayout.writeNative(srcAddr, src)
        withFunctionsCalledByC { wasiRingBbCommonTestConstantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(dstAddr.toInt(), srcAddr.toInt(), b.value.toLong()) }
        val dstAfter = dstLayout.readNative(dstAddr)
        dstAfter.copyInto(dst)
    } finally {
        if (srcAddr != 0L) kmDealloc(srcAddr, srcSize, srcAlign)
        if (dstAddr != 0L) kmDealloc(dstAddr, dstSize, dstAlign)
    }
}

@kotlin.wasm.WasmImport("ring", "ringBbCommonTestConstantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor")
private external fun wasiRingBbCommonTestConstantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(p0: Int, p1: Int, p2: Long)

internal actual fun constantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(dst: UByteArray, src: UByteArray, b: BoolMask) {
    val dstLayout = PrimitiveArrayLayouts.uByteArray(dst.size)
    val dstSize = maxOf(1L, dstLayout.sizeBytes)
    val dstAlign = maxOf(1L, dstLayout.alignBytes)
    var dstAddr = 0L
    val srcLayout = PrimitiveArrayLayouts.uByteArray(src.size)
    val srcSize = maxOf(1L, srcLayout.sizeBytes)
    val srcAlign = maxOf(1L, srcLayout.alignBytes)
    var srcAddr = 0L
    try {
        dstAddr = kmAlloc(dstSize, dstAlign)
        dstLayout.writeNative(dstAddr, dst)
        srcAddr = kmAlloc(srcSize, srcAlign)
        srcLayout.writeNative(srcAddr, src)
        withFunctionsCalledByC { wasiRingBbCommonTestConstantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(dstAddr.toInt(), srcAddr.toInt(), b.value.toLong()) }
        val dstAfter = dstLayout.readNative(dstAddr)
        dstAfter.copyInto(dst)
    } finally {
        if (srcAddr != 0L) kmDealloc(srcAddr, srcSize, srcAlign)
        if (dstAddr != 0L) kmDealloc(dstAddr, dstSize, dstAlign)
    }
}
