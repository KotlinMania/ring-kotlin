@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.ed25519.verification

import io.github.kotlinmania.ring.ec.curve25519.ed25519.verification.cinterop.ringEcCurve25519Ed25519VerificationX25519GeDoubleScalarmultVartime
import io.github.kotlinmania.ring.ec.curve25519.ops.Point
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

public actual fun x25519GeDoubleScalarmultVartime(r: Point, aCoeff: ConstPtr, a: ConstPtr, bCoeff: ConstPtr) {
    ringEcCurve25519Ed25519VerificationX25519GeDoubleScalarmultVartime(r.rawAddress.toCPointer<ByteVar>(), aCoeff.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>(), bCoeff.rawAddress.toCPointer<ByteVar>())
}
