@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.aead.poly1305.ffifallback

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

// The host must provide the C companion wrapper exports in import module ring.
internal actual fun newContextExternCryptoPoly1305Init(state: Poly1305StateSt, key: UByteArray) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringAeadPoly1305FfiFallbackNewContextExternCryptoPoly1305Init")
}

internal actual fun updateInternalExternCryptoPoly1305Update(state: Poly1305StateSt, input1: ConstPtr, inLen: NonZeroSizeT) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringAeadPoly1305FfiFallbackUpdateInternalExternCryptoPoly1305Update")
}

internal actual fun finishExternCryptoPoly1305Finish(statep: Poly1305StateSt, mac: UByteArray) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringAeadPoly1305FfiFallbackFinishExternCryptoPoly1305Finish")
}
