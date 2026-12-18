@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.ec.curve25519.ed25519.signing

import io.github.kotlinmania.ring.ec.curve25519.scalar.Scalar
import io.github.kotlinmania.ring.withFunctionsCalledByC
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts

// The C wrapper is import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringEcCurve25519Ed25519SigningSignExternX25519ScMuladd")
private external fun wasiRingEcCurve25519Ed25519SigningSignExternX25519ScMuladd(p0: Int, p1: Int, p2: Int, p3: Int)

internal actual fun signExternX25519ScMuladd(s: UByteArray, a: Scalar, b: Scalar, c: Scalar) {
    val sLayout = PrimitiveArrayLayouts.uByteArray(s.size)
    val sSize = maxOf(1L, sLayout.sizeBytes)
    val sAlign = maxOf(1L, sLayout.alignBytes)
    var sAddr = 0L
    val aValue = a.value
    val aLayout = PrimitiveArrayLayouts.uByteArray(aValue.size)
    val aSize = maxOf(1L, aLayout.sizeBytes)
    val aAlign = maxOf(1L, aLayout.alignBytes)
    var aAddr = 0L
    val bValue = b.value
    val bLayout = PrimitiveArrayLayouts.uByteArray(bValue.size)
    val bSize = maxOf(1L, bLayout.sizeBytes)
    val bAlign = maxOf(1L, bLayout.alignBytes)
    var bAddr = 0L
    val cValue = c.value
    val cLayout = PrimitiveArrayLayouts.uByteArray(cValue.size)
    val cSize = maxOf(1L, cLayout.sizeBytes)
    val cAlign = maxOf(1L, cLayout.alignBytes)
    var cAddr = 0L
    try {
        sAddr = kmAlloc(sSize, sAlign)
        sLayout.writeNative(sAddr, s)
        aAddr = kmAlloc(aSize, aAlign)
        aLayout.writeNative(aAddr, aValue)
        bAddr = kmAlloc(bSize, bAlign)
        bLayout.writeNative(bAddr, bValue)
        cAddr = kmAlloc(cSize, cAlign)
        cLayout.writeNative(cAddr, cValue)
        withFunctionsCalledByC { wasiRingEcCurve25519Ed25519SigningSignExternX25519ScMuladd(sAddr.toInt(), aAddr.toInt(), bAddr.toInt(), cAddr.toInt()) }
        val sAfter = sLayout.readNative(sAddr)
        sAfter.copyInto(s)
    } finally {
        if (cAddr != 0L) kmDealloc(cAddr, cSize, cAlign)
        if (bAddr != 0L) kmDealloc(bAddr, bSize, bAlign)
        if (aAddr != 0L) kmDealloc(aAddr, aSize, aAlign)
        if (sAddr != 0L) kmDealloc(sAddr, sSize, sAlign)
    }
}
