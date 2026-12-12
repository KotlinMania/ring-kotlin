@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.bb

import io.github.kotlinmania.ring.bb.boolmask.BoolMask
import io.github.kotlinmania.ring.bb.cinterop.ringBbTestConstantTimeExternBsslConstantTimeTestMain
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.result.Result
import kotlinx.cinterop.ExperimentalForeignApi

internal actual fun testConstantTimeExternBsslConstantTimeTestMain(): io.github.kotlinmania.ring.bssl.Result =
    Result(ringBbTestConstantTimeExternBsslConstantTimeTestMain())

internal actual fun constantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(dst: UByteArray, src: ConstPtr, b: BoolMask) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for constantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy")
}

internal actual fun constantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(dst: UByteArray, src: ConstPtr, b: BoolMask) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for constantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor")
}
