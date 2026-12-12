@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.ec.curve25519.x25519

import io.github.kotlinmania.ring.ec.curve25519.ops.EncodedPoint
import io.github.kotlinmania.ring.ec.curve25519.scalar.MaskedScalar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

// The host must provide the C companion wrapper exports in import module ring.
internal actual fun x25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOut: PublicKey, privateKey1: ConstPtr, useAdx: CInt) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked")
}

internal actual fun scalarMultExternX25519ScalarMultGenericMasked(out2: EncodedPoint, scalar1: MaskedScalar, point1: EncodedPoint) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked")
}

internal actual fun scalarMultExternX25519ScalarMultAdx(out2: EncodedPoint, scalar1: MaskedScalar, point1: EncodedPoint) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx")
}
