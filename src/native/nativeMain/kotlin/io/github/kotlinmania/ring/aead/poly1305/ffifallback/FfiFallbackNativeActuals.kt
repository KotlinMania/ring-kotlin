@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.poly1305.ffifallback

import io.github.kotlinmania.ring.aead.poly1305.ffifallback.cinterop.ringAeadPoly1305FfiFallbackFinishExternCryptoPoly1305Finish
import io.github.kotlinmania.ring.aead.poly1305.ffifallback.cinterop.ringAeadPoly1305FfiFallbackNewContextExternCryptoPoly1305Init
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal actual fun newContextExternCryptoPoly1305Init(state: Poly1305StateSt, key: ConstPtr) {
    ringAeadPoly1305FfiFallbackNewContextExternCryptoPoly1305Init(state.rawAddress.toCPointer<ByteVar>(), key.rawAddress.toCPointer<ByteVar>())
}

internal actual fun updateInternalExternCryptoPoly1305Update(state: Poly1305StateSt, input1: ConstPtr, inLen: NonZeroSizeT) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for updateInternalExternCryptoPoly1305Update")
}

internal actual fun finishExternCryptoPoly1305Finish(statep: Poly1305StateSt, mac: UByteArray) {
    ringAeadPoly1305FfiFallbackFinishExternCryptoPoly1305Finish(statep.rawAddress.toCPointer<ByteVar>(), mac.rawAddress.toCPointer<ByteVar>())
}
