@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.x25519

import io.github.kotlinmania.ring.ec.curve25519.ops.EncodedPoint
import io.github.kotlinmania.ring.ec.curve25519.x25519.cinterop.ringEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx
import io.github.kotlinmania.ring.ec.curve25519.x25519.cinterop.ringEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked
import io.github.kotlinmania.ring.ec.curve25519.x25519.cinterop.ringEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal actual fun x25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOut: PublicKey, privateKey1: ConstPtr, useAdx: CInt) {
    ringEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOut.rawAddress.toCPointer<ByteVar>(), privateKey1.rawAddress.toCPointer<ByteVar>(), useAdx)
}

internal actual fun scalarMultExternX25519ScalarMultGenericMasked(out2: EncodedPoint, scalar1: ConstPtr, point1: ConstPtr) {
    ringEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked(out2.rawAddress.toCPointer<ByteVar>(), scalar1.rawAddress.toCPointer<ByteVar>(), point1.rawAddress.toCPointer<ByteVar>())
}

internal actual fun scalarMultExternX25519ScalarMultAdx(out2: EncodedPoint, scalar1: ConstPtr, point1: ConstPtr) {
    ringEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx(out2.rawAddress.toCPointer<ByteVar>(), scalar1.rawAddress.toCPointer<ByteVar>(), point1.rawAddress.toCPointer<ByteVar>())
}
