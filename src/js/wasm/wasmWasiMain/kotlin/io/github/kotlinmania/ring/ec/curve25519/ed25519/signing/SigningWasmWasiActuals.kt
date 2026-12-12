@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.ec.curve25519.ed25519.signing

import io.github.kotlinmania.ring.ec.curve25519.scalar.Scalar

// The host must provide the C companion wrapper exports in import module ring.
internal actual fun signExternX25519ScMuladd(s: UByteArray, a: Scalar, b: Scalar, c: Scalar) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringEcCurve25519Ed25519SigningSignExternX25519ScMuladd")
}
