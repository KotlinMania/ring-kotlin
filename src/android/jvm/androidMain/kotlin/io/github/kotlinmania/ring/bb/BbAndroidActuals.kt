@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.bb

import io.github.kotlinmania.ring.bb.boolmask.BoolMask
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.result.Result

private object BbJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringBbTestConstantTimeExternBsslConstantTimeTestMain(): Int
}

internal actual fun testConstantTimeExternBsslConstantTimeTestMain(): io.github.kotlinmania.ring.bssl.Result =
    Result(BbJniBridge.ringBbTestConstantTimeExternBsslConstantTimeTestMain())

internal actual fun constantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(dst: UByteArray, src: ConstPtr, b: BoolMask) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for constantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy")
}

internal actual fun constantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(dst: UByteArray, src: ConstPtr, b: BoolMask) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for constantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor")
}
