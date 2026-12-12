@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.poly1305.ffifallback

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

private object AeadPoly1305FfiFallbackJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringAeadPoly1305FfiFallbackNewContextExternCryptoPoly1305Init(state: Long, key: Long)

    @JvmStatic
    external fun ringAeadPoly1305FfiFallbackFinishExternCryptoPoly1305Finish(statep: Long, mac: Long)
}

internal actual fun newContextExternCryptoPoly1305Init(state: Poly1305StateSt, key: ConstPtr) {
    AeadPoly1305FfiFallbackJniBridge.ringAeadPoly1305FfiFallbackNewContextExternCryptoPoly1305Init(state.rawAddress, key.rawAddress)
}

internal actual fun updateInternalExternCryptoPoly1305Update(state: Poly1305StateSt, input1: ConstPtr, inLen: NonZeroSizeT) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for updateInternalExternCryptoPoly1305Update")
}

internal actual fun finishExternCryptoPoly1305Finish(statep: Poly1305StateSt, mac: UByteArray) {
    AeadPoly1305FfiFallbackJniBridge.ringAeadPoly1305FfiFallbackFinishExternCryptoPoly1305Finish(statep.rawAddress, mac.rawAddress)
}
