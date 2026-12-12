@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.ops

import io.github.kotlinmania.ring.bssl.Result
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

private object EcCurve25519OpsJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringEcCurve25519OpsFromScalarmultBaseExternX25519GeScalarmultBase(h: Long, a: Long, hasFe25519Adx: Int)

    @JvmStatic
    external fun ringEcCurve25519OpsX25519FeInvert(out: Long, z: Long)

    @JvmStatic
    external fun ringEcCurve25519OpsX25519FeIsnegative(elem: Long): Byte

    @JvmStatic
    external fun ringEcCurve25519OpsX25519FeMulTtt(h: Long, f: Long, g: Long)

    @JvmStatic
    external fun ringEcCurve25519OpsX25519FeNeg(f: Long)

    @JvmStatic
    external fun ringEcCurve25519OpsX25519FeTobytes(bytes: Long, elem: Long)

    @JvmStatic
    external fun ringEcCurve25519OpsX25519GeFrombytesVartime(h: Long, s: Long): Int
}

internal actual fun fromScalarmultBaseExternX25519GeScalarmultBase(h: ExtPoint, a: ConstPtr, hasFe25519Adx: CInt) {
    EcCurve25519OpsJniBridge.ringEcCurve25519OpsFromScalarmultBaseExternX25519GeScalarmultBase(h.rawAddress, a.rawAddress, hasFe25519Adx)
}

public actual fun x25519FeInvert(out: Elem<T>, z: ConstPtr) {
    EcCurve25519OpsJniBridge.ringEcCurve25519OpsX25519FeInvert(out.rawAddress, z.rawAddress)
}

public actual fun x25519FeIsnegative(elem: ConstPtr): UByte =
    EcCurve25519OpsJniBridge.ringEcCurve25519OpsX25519FeIsnegative(elem.rawAddress).toUByte()

public actual fun x25519FeMulTtt(h: Elem<T>, f: ConstPtr, g: ConstPtr) {
    EcCurve25519OpsJniBridge.ringEcCurve25519OpsX25519FeMulTtt(h.rawAddress, f.rawAddress, g.rawAddress)
}

public actual fun x25519FeNeg(f: Elem<T>) {
    EcCurve25519OpsJniBridge.ringEcCurve25519OpsX25519FeNeg(f.rawAddress)
}

public actual fun x25519FeTobytes(bytes: EncodedPoint, elem: ConstPtr) {
    EcCurve25519OpsJniBridge.ringEcCurve25519OpsX25519FeTobytes(bytes.rawAddress, elem.rawAddress)
}

public actual fun x25519GeFrombytesVartime(h: ExtPoint, s: ConstPtr): Result =
    Result(EcCurve25519OpsJniBridge.ringEcCurve25519OpsX25519GeFrombytesVartime(h.rawAddress, s.rawAddress))
