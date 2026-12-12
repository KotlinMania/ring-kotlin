@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.ops

import io.github.kotlinmania.ring.bssl.Result
import io.github.kotlinmania.ring.ec.curve25519.scalar.Scalar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

private object EcCurve25519OpsJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringEcCurve25519OpsX25519FeIsnegative(elem: Long): Byte

    @JvmStatic
    external fun ringEcCurve25519OpsX25519FeTobytes(bytes: Long, elem: Long)
}

internal actual fun fromScalarmultBaseExternX25519GeScalarmultBase(h: ExtPoint, a: Scalar, hasFe25519Adx: CInt) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for fromScalarmultBaseExternX25519GeScalarmultBase")
}

public actual fun x25519FeInvert(out: Elem<T>, z: ConstPtr) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for x25519FeInvert")
}

public actual fun x25519FeIsnegative(elem: ConstPtr): UByte =
    EcCurve25519OpsJniBridge.ringEcCurve25519OpsX25519FeIsnegative(elem.rawAddress).toUByte()

public actual fun x25519FeMulTtt(h: Elem<T>, f: ConstPtr, g: ConstPtr) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for x25519FeMulTtt")
}

public actual fun x25519FeNeg(f: Elem<T>) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for x25519FeNeg")
}

public actual fun x25519FeTobytes(bytes: EncodedPoint, elem: ConstPtr) {
    val bytesLayout = PrimitiveArrayLayouts.uByteArray(bytes.size)
    val bytesSize = maxOf(1L, bytesLayout.sizeBytes)
    val bytesAlign = maxOf(1L, bytesLayout.alignBytes)
    var bytesAddr = 0L
    try {
        bytesAddr = kmAlloc(bytesSize, bytesAlign)
        bytesLayout.writeNative(bytesAddr, bytes)
        EcCurve25519OpsJniBridge.ringEcCurve25519OpsX25519FeTobytes(bytesAddr, elem.rawAddress)
        val bytesAfter = bytesLayout.readNative(bytesAddr)
        bytesAfter.copyInto(bytes)
    } finally {
        if (bytesAddr != 0L) kmDealloc(bytesAddr, bytesSize, bytesAlign)
    }
}

public actual fun x25519GeFrombytesVartime(h: ExtPoint, s: EncodedPoint): Result =
    throw UnsupportedOperationException("Unsupported C ABI bridge for x25519GeFrombytesVartime")
