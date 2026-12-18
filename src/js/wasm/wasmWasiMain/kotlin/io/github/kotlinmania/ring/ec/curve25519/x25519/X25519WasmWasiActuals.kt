@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.ec.curve25519.x25519

import io.github.kotlinmania.ring.ec.curve25519.ops.EncodedPoint
import io.github.kotlinmania.ring.ec.curve25519.scalar.MaskedScalar
import io.github.kotlinmania.ring.withFunctionsCalledByC
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts

// The C wrapper is import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked")
private external fun wasiRingEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(p0: Int, p1: Int, p2: Int)

internal actual fun x25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOut: PublicKey, privateKey1: PrivateKey, useAdx: CInt) {
    val publicKeyOutLayout = PrimitiveArrayLayouts.uByteArray(publicKeyOut.size)
    val publicKeyOutSize = maxOf(1L, publicKeyOutLayout.sizeBytes)
    val publicKeyOutAlign = maxOf(1L, publicKeyOutLayout.alignBytes)
    var publicKeyOutAddr = 0L
    val privateKey1Value = privateKey1.value
    val privateKey1Layout = PrimitiveArrayLayouts.uByteArray(privateKey1Value.size)
    val privateKey1Size = maxOf(1L, privateKey1Layout.sizeBytes)
    val privateKey1Align = maxOf(1L, privateKey1Layout.alignBytes)
    var privateKey1Addr = 0L
    try {
        publicKeyOutAddr = kmAlloc(publicKeyOutSize, publicKeyOutAlign)
        publicKeyOutLayout.writeNative(publicKeyOutAddr, publicKeyOut)
        privateKey1Addr = kmAlloc(privateKey1Size, privateKey1Align)
        privateKey1Layout.writeNative(privateKey1Addr, privateKey1Value)
        withFunctionsCalledByC { wasiRingEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOutAddr.toInt(), privateKey1Addr.toInt(), useAdx.toInt()) }
        val publicKeyOutAfter = publicKeyOutLayout.readNative(publicKeyOutAddr)
        publicKeyOutAfter.copyInto(publicKeyOut)
    } finally {
        if (privateKey1Addr != 0L) kmDealloc(privateKey1Addr, privateKey1Size, privateKey1Align)
        if (publicKeyOutAddr != 0L) kmDealloc(publicKeyOutAddr, publicKeyOutSize, publicKeyOutAlign)
    }
}

@kotlin.wasm.WasmImport("ring", "ringEcCurve25519X25519X25519ScalarMultGenericMasked")
private external fun wasiRingEcCurve25519X25519X25519ScalarMultGenericMasked(p0: Int, p1: Int, p2: Int)

public actual fun x25519ScalarMultGenericMasked(out: EncodedPoint, scalar: MaskedScalar, point: EncodedPoint) {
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
        withFunctionsCalledByC { wasiRingEcCurve25519X25519X25519ScalarMultGenericMasked(outAddr.toInt(), scalarAddr.toInt(), pointAddr.toInt()) }
        val outAfter = outLayout.readNative(outAddr)
        outAfter.copyInto(out)
    } finally {
        if (pointAddr != 0L) kmDealloc(pointAddr, pointSize, pointAlign)
        if (scalarAddr != 0L) kmDealloc(scalarAddr, scalarSize, scalarAlign)
        if (outAddr != 0L) kmDealloc(outAddr, outSize, outAlign)
    }
}
