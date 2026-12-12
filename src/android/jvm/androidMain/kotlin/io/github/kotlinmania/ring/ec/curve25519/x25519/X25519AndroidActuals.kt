@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.x25519

import io.github.kotlinmania.ring.ec.curve25519.ops.EncodedPoint
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

private object EcCurve25519X25519JniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOut: Long, privateKey1: Long, useAdx: Int)

    @JvmStatic
    external fun ringEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked(out2: Long, scalar1: Long, point1: Long)

    @JvmStatic
    external fun ringEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx(out2: Long, scalar1: Long, point1: Long)
}

internal actual fun x25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOut: PublicKey, privateKey1: ConstPtr, useAdx: CInt) {
    EcCurve25519X25519JniBridge.ringEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOut.rawAddress, privateKey1.rawAddress, useAdx)
}

internal actual fun scalarMultExternX25519ScalarMultGenericMasked(out2: EncodedPoint, scalar1: ConstPtr, point1: ConstPtr) {
    EcCurve25519X25519JniBridge.ringEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked(out2.rawAddress, scalar1.rawAddress, point1.rawAddress)
}

internal actual fun scalarMultExternX25519ScalarMultAdx(out2: EncodedPoint, scalar1: ConstPtr, point1: ConstPtr) {
    EcCurve25519X25519JniBridge.ringEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx(out2.rawAddress, scalar1.rawAddress, point1.rawAddress)
}
