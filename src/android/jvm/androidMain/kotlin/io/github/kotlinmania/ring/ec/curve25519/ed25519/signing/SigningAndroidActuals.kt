@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.ed25519.signing

import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

private object EcCurve25519Ed25519SigningJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringEcCurve25519Ed25519SigningSignExternX25519ScMuladd(s: Long, a: Long, b: Long, c: Long)
}

internal actual fun signExternX25519ScMuladd(s: UByteArray, a: ConstPtr, b: ConstPtr, c: ConstPtr) {
    EcCurve25519Ed25519SigningJniBridge.ringEcCurve25519Ed25519SigningSignExternX25519ScMuladd(s.rawAddress, a.rawAddress, b.rawAddress, c.rawAddress)
}
