@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.ec.curve25519.scalar

// The host must provide the C companion wrapper exports in import module ring.
internal actual fun fromSha512DigestReducedExternX25519ScReduce(s: UnreducedScalar) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringEcCurve25519ScalarFromSha512DigestReducedExternX25519ScReduce")
}

internal actual fun fromBytesMaskedExternX25519ScMask(a: UByteArray) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringEcCurve25519ScalarFromBytesMaskedExternX25519ScMask")
}
