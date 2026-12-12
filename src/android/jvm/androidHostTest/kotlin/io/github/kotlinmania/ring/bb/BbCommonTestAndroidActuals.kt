@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.bb

import io.github.kotlinmania.ring.bb.boolmask.BoolMask
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.result.Result

private object BbCommonTestJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringBbCommonTestTestConstantTimeExternBsslConstantTimeTestMain(): Int

    @JvmStatic
    external fun ringBbCommonTestConstantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(dst: Long, src: Long, b: Long)

    @JvmStatic
    external fun ringBbCommonTestConstantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(dst: Long, src: Long, b: Long)
}

internal actual fun testConstantTimeExternBsslConstantTimeTestMain(): io.github.kotlinmania.ring.bssl.Result =
    Result(BbCommonTestJniBridge.ringBbCommonTestTestConstantTimeExternBsslConstantTimeTestMain())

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
        BbCommonTestJniBridge.ringBbCommonTestConstantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(dstAddr, srcAddr, b.value.toLong())
        val dstAfter = dstLayout.readNative(dstAddr)
        dstAfter.copyInto(dst)
    } finally {
        if (srcAddr != 0L) kmDealloc(srcAddr, srcSize, srcAlign)
        if (dstAddr != 0L) kmDealloc(dstAddr, dstSize, dstAlign)
    }
}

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
        BbCommonTestJniBridge.ringBbCommonTestConstantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(dstAddr, srcAddr, b.value.toLong())
        val dstAfter = dstLayout.readNative(dstAddr)
        dstAfter.copyInto(dst)
    } finally {
        if (srcAddr != 0L) kmDealloc(srcAddr, srcSize, srcAlign)
        if (dstAddr != 0L) kmDealloc(dstAddr, dstSize, dstAlign)
    }
}
