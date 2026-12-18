@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.x25519

import io.github.kotlinmania.ring.ec.curve25519.ops.EncodedPoint
import io.github.kotlinmania.ring.ec.curve25519.scalar.MaskedScalar
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts

private object EcCurve25519X25519X8664mainJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringEcCurve25519X25519X8664mainX25519ScalarMultAdx(out: Long, scalar: Long, point: Long)
}

public actual fun x25519ScalarMultAdx(out: EncodedPoint, scalar: MaskedScalar, point: EncodedPoint) {
    val outLayout = PrimitiveArrayLayouts.uByteArray(out.size)
    val outSize = maxOf(1L, outLayout.sizeBytes)
    val outAlign = maxOf(1L, outLayout.alignBytes)
    var outAddr = 0L
    val scalarValue = scalar.value
    val scalarLayout = PrimitiveArrayLayouts.uByteArray(scalarValue.size)
    val scalarSize = maxOf(1L, scalarLayout.sizeBytes)
    val scalarAlign = maxOf(1L, scalarLayout.alignBytes)
    var scalarAddr = 0L
    val pointLayout = PrimitiveArrayLayouts.uByteArray(point.size)
    val pointSize = maxOf(1L, pointLayout.sizeBytes)
    val pointAlign = maxOf(1L, pointLayout.alignBytes)
    var pointAddr = 0L
    try {
        outAddr = kmAlloc(outSize, outAlign)
        outLayout.writeNative(outAddr, out)
        scalarAddr = kmAlloc(scalarSize, scalarAlign)
        scalarLayout.writeNative(scalarAddr, scalarValue)
        pointAddr = kmAlloc(pointSize, pointAlign)
        pointLayout.writeNative(pointAddr, point)
        EcCurve25519X25519X8664mainJniBridge.ringEcCurve25519X25519X8664mainX25519ScalarMultAdx(outAddr, scalarAddr, pointAddr)
        val outAfter = outLayout.readNative(outAddr)
        outAfter.copyInto(out)
    } finally {
        if (pointAddr != 0L) kmDealloc(pointAddr, pointSize, pointAlign)
        if (scalarAddr != 0L) kmDealloc(scalarAddr, scalarSize, scalarAlign)
        if (outAddr != 0L) kmDealloc(outAddr, outSize, outAlign)
    }
}
