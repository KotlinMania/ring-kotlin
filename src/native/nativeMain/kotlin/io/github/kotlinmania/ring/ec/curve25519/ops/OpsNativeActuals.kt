@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.ops

import io.github.kotlinmania.ring.bssl.Result
import io.github.kotlinmania.ring.ec.curve25519.ops.cinterop.ringEcCurve25519OpsX25519FeIsnegative
import io.github.kotlinmania.ring.ec.curve25519.ops.cinterop.ringEcCurve25519OpsX25519FeTobytes
import io.github.kotlinmania.ring.ec.curve25519.scalar.Scalar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal actual fun fromScalarmultBaseExternX25519GeScalarmultBase(h: ExtPoint, a: Scalar, hasFe25519Adx: CInt) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for fromScalarmultBaseExternX25519GeScalarmultBase")
}

public actual fun x25519FeInvert(out: Elem<T>, z: ConstPtr) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for x25519FeInvert")
}

public actual fun x25519FeIsnegative(elem: ConstPtr): UByte =
    ringEcCurve25519OpsX25519FeIsnegative(elem.rawAddress.toCPointer<ByteVar>())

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
        ringEcCurve25519OpsX25519FeTobytes(bytesAddr.toCPointer<ByteVar>(), elem.rawAddress.toCPointer<ByteVar>())
        val bytesAfter = bytesLayout.readNative(bytesAddr)
        bytesAfter.copyInto(bytes)
    } finally {
        if (bytesAddr != 0L) kmDealloc(bytesAddr, bytesSize, bytesAlign)
    }
}

public actual fun x25519GeFrombytesVartime(h: ExtPoint, s: EncodedPoint): Result =
    throw UnsupportedOperationException("Unsupported C ABI bridge for x25519GeFrombytesVartime")
