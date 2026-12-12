@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.bb

import io.github.kotlinmania.ring.bb.boolmask.BoolMask
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.result.Result

// The host must provide the C companion wrapper exports in import module ring.
@kotlin.wasm.WasmImport("ring", "ringBbTestConstantTimeExternBsslConstantTimeTestMain")
private external fun wasiRingBbTestConstantTimeExternBsslConstantTimeTestMain(): Int

internal actual fun testConstantTimeExternBsslConstantTimeTestMain(): io.github.kotlinmania.ring.bssl.Result =
    wasiRingBbTestConstantTimeExternBsslConstantTimeTestMain()

internal actual fun constantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(dst: UByteArray, src: ConstPtr, b: BoolMask) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringBbConstantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy")
}

internal actual fun constantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(dst: UByteArray, src: ConstPtr, b: BoolMask) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringBbConstantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor")
}
