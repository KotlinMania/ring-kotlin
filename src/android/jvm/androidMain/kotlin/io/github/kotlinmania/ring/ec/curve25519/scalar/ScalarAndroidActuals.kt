@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.scalar

private object EcCurve25519ScalarJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringEcCurve25519ScalarFromSha512DigestReducedExternX25519ScReduce(s: Long)

    @JvmStatic
    external fun ringEcCurve25519ScalarFromBytesMaskedExternX25519ScMask(a: Long)
}

internal actual fun fromSha512DigestReducedExternX25519ScReduce(s: UnreducedScalar) {
    EcCurve25519ScalarJniBridge.ringEcCurve25519ScalarFromSha512DigestReducedExternX25519ScReduce(s.rawAddress)
}

internal actual fun fromBytesMaskedExternX25519ScMask(a: UByteArray) {
    EcCurve25519ScalarJniBridge.ringEcCurve25519ScalarFromBytesMaskedExternX25519ScMask(a.rawAddress)
}
