@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.bb

import io.github.kotlinmania.ring.bb.boolmask.BoolMask
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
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

internal actual fun constantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(dst: UByteArray, src: ConstPtr, b: BoolMask) {
    BbCommonTestJniBridge.ringBbCommonTestConstantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(dst.rawAddress, src.rawAddress, b.value.toLong())
}

internal actual fun constantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(dst: UByteArray, src: ConstPtr, b: BoolMask) {
    BbCommonTestJniBridge.ringBbCommonTestConstantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(dst.rawAddress, src.rawAddress, b.value.toLong())
}
