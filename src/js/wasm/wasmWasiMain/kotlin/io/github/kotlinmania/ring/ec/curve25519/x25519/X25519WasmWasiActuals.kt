@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.ec.curve25519.x25519

import io.github.kotlinmania.ring.ec.curve25519.ops.EncodedPoint
import io.github.kotlinmania.ring.ec.curve25519.scalar.MaskedScalar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

// The host provides the C wrapper as import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked")
private external fun wasiRingEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(p0: Int, p1: Int, p2: Int)

internal actual fun x25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOut: PublicKey, privateKey1: ConstPtr, useAdx: CInt) {
    val publicKeyOutLayout = PrimitiveArrayLayouts.uByteArray(publicKeyOut.size)
    val publicKeyOutSize = maxOf(1L, publicKeyOutLayout.sizeBytes)
    val publicKeyOutAlign = maxOf(1L, publicKeyOutLayout.alignBytes)
    var publicKeyOutAddr = 0L
    try {
        publicKeyOutAddr = kmAlloc(publicKeyOutSize, publicKeyOutAlign)
        publicKeyOutLayout.writeNative(publicKeyOutAddr, publicKeyOut)
        wasiRingEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOutAddr.toInt(), privateKey1.rawAddress.toInt(), useAdx)
        val publicKeyOutAfter = publicKeyOutLayout.readNative(publicKeyOutAddr)
        publicKeyOutAfter.copyInto(publicKeyOut)
    } finally {
        if (publicKeyOutAddr != 0L) kmDealloc(publicKeyOutAddr, publicKeyOutSize, publicKeyOutAlign)
    }
}

@kotlin.wasm.WasmImport("ring", "ringEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked")
private external fun wasiRingEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked(p0: Int, p1: Int, p2: Int)

internal actual fun scalarMultExternX25519ScalarMultGenericMasked(out2: EncodedPoint, scalar1: MaskedScalar, point1: EncodedPoint) {
    val out2Layout = PrimitiveArrayLayouts.uByteArray(out2.size)
    val out2Size = maxOf(1L, out2Layout.sizeBytes)
    val out2Align = maxOf(1L, out2Layout.alignBytes)
    var out2Addr = 0L
    val scalar1Value = scalar1.value
    val scalar1Layout = PrimitiveArrayLayouts.uByteArray(scalar1Value.size)
    val scalar1Size = maxOf(1L, scalar1Layout.sizeBytes)
    val scalar1Align = maxOf(1L, scalar1Layout.alignBytes)
    var scalar1Addr = 0L
    val point1Layout = PrimitiveArrayLayouts.uByteArray(point1.size)
    val point1Size = maxOf(1L, point1Layout.sizeBytes)
    val point1Align = maxOf(1L, point1Layout.alignBytes)
    var point1Addr = 0L
    try {
        out2Addr = kmAlloc(out2Size, out2Align)
        out2Layout.writeNative(out2Addr, out2)
        scalar1Addr = kmAlloc(scalar1Size, scalar1Align)
        scalar1Layout.writeNative(scalar1Addr, scalar1Value)
        point1Addr = kmAlloc(point1Size, point1Align)
        point1Layout.writeNative(point1Addr, point1)
        wasiRingEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked(out2Addr.toInt(), scalar1Addr.toInt(), point1Addr.toInt())
        val out2After = out2Layout.readNative(out2Addr)
        out2After.copyInto(out2)
    } finally {
        if (point1Addr != 0L) kmDealloc(point1Addr, point1Size, point1Align)
        if (scalar1Addr != 0L) kmDealloc(scalar1Addr, scalar1Size, scalar1Align)
        if (out2Addr != 0L) kmDealloc(out2Addr, out2Size, out2Align)
    }
}

@kotlin.wasm.WasmImport("ring", "ringEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx")
private external fun wasiRingEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx(p0: Int, p1: Int, p2: Int)

internal actual fun scalarMultExternX25519ScalarMultAdx(out2: EncodedPoint, scalar1: MaskedScalar, point1: EncodedPoint) {
    val out2Layout = PrimitiveArrayLayouts.uByteArray(out2.size)
    val out2Size = maxOf(1L, out2Layout.sizeBytes)
    val out2Align = maxOf(1L, out2Layout.alignBytes)
    var out2Addr = 0L
    val scalar1Value = scalar1.value
    val scalar1Layout = PrimitiveArrayLayouts.uByteArray(scalar1Value.size)
    val scalar1Size = maxOf(1L, scalar1Layout.sizeBytes)
    val scalar1Align = maxOf(1L, scalar1Layout.alignBytes)
    var scalar1Addr = 0L
    val point1Layout = PrimitiveArrayLayouts.uByteArray(point1.size)
    val point1Size = maxOf(1L, point1Layout.sizeBytes)
    val point1Align = maxOf(1L, point1Layout.alignBytes)
    var point1Addr = 0L
    try {
        out2Addr = kmAlloc(out2Size, out2Align)
        out2Layout.writeNative(out2Addr, out2)
        scalar1Addr = kmAlloc(scalar1Size, scalar1Align)
        scalar1Layout.writeNative(scalar1Addr, scalar1Value)
        point1Addr = kmAlloc(point1Size, point1Align)
        point1Layout.writeNative(point1Addr, point1)
        wasiRingEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx(out2Addr.toInt(), scalar1Addr.toInt(), point1Addr.toInt())
        val out2After = out2Layout.readNative(out2Addr)
        out2After.copyInto(out2)
    } finally {
        if (point1Addr != 0L) kmDealloc(point1Addr, point1Size, point1Align)
        if (scalar1Addr != 0L) kmDealloc(scalar1Addr, scalar1Size, scalar1Align)
        if (out2Addr != 0L) kmDealloc(out2Addr, out2Size, out2Align)
    }
}
