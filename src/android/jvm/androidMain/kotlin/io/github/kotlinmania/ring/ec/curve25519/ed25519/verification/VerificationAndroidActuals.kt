@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.ed25519.verification

import io.github.kotlinmania.ring.ec.curve25519.ops.Point
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

private object EcCurve25519Ed25519VerificationJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringEcCurve25519Ed25519VerificationX25519GeDoubleScalarmultVartime(r: Long, aCoeff: Long, a: Long, bCoeff: Long)
}

public actual fun x25519GeDoubleScalarmultVartime(r: Point, aCoeff: ConstPtr, a: ConstPtr, bCoeff: ConstPtr) {
    EcCurve25519Ed25519VerificationJniBridge.ringEcCurve25519Ed25519VerificationX25519GeDoubleScalarmultVartime(r.rawAddress, aCoeff.rawAddress, a.rawAddress, bCoeff.rawAddress)
}
