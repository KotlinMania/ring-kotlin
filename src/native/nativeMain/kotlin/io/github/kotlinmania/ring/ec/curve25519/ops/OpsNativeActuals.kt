@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.ops

import io.github.kotlinmania.ring.bssl.Result
import io.github.kotlinmania.ring.ec.curve25519.ops.cinterop.ringEcCurve25519OpsFromScalarmultBaseExternX25519GeScalarmultBase
import io.github.kotlinmania.ring.ec.curve25519.ops.cinterop.ringEcCurve25519OpsX25519FeInvert
import io.github.kotlinmania.ring.ec.curve25519.ops.cinterop.ringEcCurve25519OpsX25519FeIsnegative
import io.github.kotlinmania.ring.ec.curve25519.ops.cinterop.ringEcCurve25519OpsX25519FeMulTtt
import io.github.kotlinmania.ring.ec.curve25519.ops.cinterop.ringEcCurve25519OpsX25519FeNeg
import io.github.kotlinmania.ring.ec.curve25519.ops.cinterop.ringEcCurve25519OpsX25519FeTobytes
import io.github.kotlinmania.ring.ec.curve25519.ops.cinterop.ringEcCurve25519OpsX25519GeFrombytesVartime
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal actual fun fromScalarmultBaseExternX25519GeScalarmultBase(h: ExtPoint, a: ConstPtr, hasFe25519Adx: CInt) {
    ringEcCurve25519OpsFromScalarmultBaseExternX25519GeScalarmultBase(h.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>(), hasFe25519Adx)
}

public actual fun x25519FeInvert(out: Elem<T>, z: ConstPtr) {
    ringEcCurve25519OpsX25519FeInvert(out.rawAddress.toCPointer<ByteVar>(), z.rawAddress.toCPointer<ByteVar>())
}

public actual fun x25519FeIsnegative(elem: ConstPtr): UByte =
    ringEcCurve25519OpsX25519FeIsnegative(elem.rawAddress.toCPointer<ByteVar>())

public actual fun x25519FeMulTtt(h: Elem<T>, f: ConstPtr, g: ConstPtr) {
    ringEcCurve25519OpsX25519FeMulTtt(h.rawAddress.toCPointer<ByteVar>(), f.rawAddress.toCPointer<ByteVar>(), g.rawAddress.toCPointer<ByteVar>())
}

public actual fun x25519FeNeg(f: Elem<T>) {
    ringEcCurve25519OpsX25519FeNeg(f.rawAddress.toCPointer<ByteVar>())
}

public actual fun x25519FeTobytes(bytes: EncodedPoint, elem: ConstPtr) {
    ringEcCurve25519OpsX25519FeTobytes(bytes.rawAddress.toCPointer<ByteVar>(), elem.rawAddress.toCPointer<ByteVar>())
}

public actual fun x25519GeFrombytesVartime(h: ExtPoint, s: ConstPtr): Result =
    Result(ringEcCurve25519OpsX25519GeFrombytesVartime(h.rawAddress.toCPointer<ByteVar>(), s.rawAddress.toCPointer<ByteVar>()))
