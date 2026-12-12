@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.ec.curve25519.ed25519.verification

import io.github.kotlinmania.ring.ec.curve25519.ops.ExtPoint
import io.github.kotlinmania.ring.ec.curve25519.ops.Point
import io.github.kotlinmania.ring.ec.curve25519.scalar.Scalar

// The host must provide the C companion wrapper exports in import module ring.
public actual fun x25519GeDoubleScalarmultVartime(r: Point, aCoeff: Scalar, a: ExtPoint, bCoeff: Scalar) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringEcCurve25519Ed25519VerificationX25519GeDoubleScalarmultVartime")
}
