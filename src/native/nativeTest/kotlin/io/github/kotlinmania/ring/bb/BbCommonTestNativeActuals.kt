@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.bb

import io.github.kotlinmania.ring.bb.boolmask.BoolMask
import io.github.kotlinmania.ring.bb.cinterop.ringBbCommonTestConstantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy
import io.github.kotlinmania.ring.bb.cinterop.ringBbCommonTestConstantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor
import io.github.kotlinmania.ring.bb.cinterop.ringBbCommonTestTestConstantTimeExternBsslConstantTimeTestMain
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.result.Result
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal actual fun testConstantTimeExternBsslConstantTimeTestMain(): io.github.kotlinmania.ring.bssl.Result =
    Result(ringBbCommonTestTestConstantTimeExternBsslConstantTimeTestMain())

internal actual fun constantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(dst: UByteArray, src: ConstPtr, b: BoolMask) {
    ringBbCommonTestConstantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(dst.rawAddress.toCPointer<ByteVar>(), src.rawAddress.toCPointer<ByteVar>(), b.value)
}

internal actual fun constantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(dst: UByteArray, src: ConstPtr, b: BoolMask) {
    ringBbCommonTestConstantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(dst.rawAddress.toCPointer<ByteVar>(), src.rawAddress.toCPointer<ByteVar>(), b.value)
}
