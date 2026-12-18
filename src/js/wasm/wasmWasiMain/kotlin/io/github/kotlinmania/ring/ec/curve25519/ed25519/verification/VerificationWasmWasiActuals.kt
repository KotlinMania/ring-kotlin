@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.ec.curve25519.ed25519.verification

import io.github.kotlinmania.ring.ec.curve25519.ops.ExtPoint
import io.github.kotlinmania.ring.ec.curve25519.ops.Point
import io.github.kotlinmania.ring.ec.curve25519.scalar.Scalar
import io.github.kotlinmania.ring.withFunctionsCalledByC
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts

// The C wrapper is import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringEcCurve25519Ed25519VerificationX25519GeDoubleScalarmultVartime")
private external fun wasiRingEcCurve25519Ed25519VerificationX25519GeDoubleScalarmultVartime(p0: Int, p1: Int, p2: Int, p3: Int)

public actual fun x25519GeDoubleScalarmultVartime(r: Point, aCoeff: Scalar, a: ExtPoint, bCoeff: Scalar) {
    val rLayout = Point.typeLayout()
    val rSize = maxOf(1L, rLayout.sizeBytes)
    val rAlign = maxOf(1L, rLayout.alignBytes)
    var rAddr = 0L
    val aCoeffValue = aCoeff.value
    val aCoeffLayout = PrimitiveArrayLayouts.uByteArray(aCoeffValue.size)
    val aCoeffSize = maxOf(1L, aCoeffLayout.sizeBytes)
    val aCoeffAlign = maxOf(1L, aCoeffLayout.alignBytes)
    var aCoeffAddr = 0L
    val aLayout = ExtPoint.typeLayout()
    val aSize = maxOf(1L, aLayout.sizeBytes)
    val aAlign = maxOf(1L, aLayout.alignBytes)
    var aAddr = 0L
    val bCoeffValue = bCoeff.value
    val bCoeffLayout = PrimitiveArrayLayouts.uByteArray(bCoeffValue.size)
    val bCoeffSize = maxOf(1L, bCoeffLayout.sizeBytes)
    val bCoeffAlign = maxOf(1L, bCoeffLayout.alignBytes)
    var bCoeffAddr = 0L
    try {
        rAddr = kmAlloc(rSize, rAlign)
        rLayout.writeNative(rAddr, r)
        aCoeffAddr = kmAlloc(aCoeffSize, aCoeffAlign)
        aCoeffLayout.writeNative(aCoeffAddr, aCoeffValue)
        aAddr = kmAlloc(aSize, aAlign)
        aLayout.writeNative(aAddr, a)
        bCoeffAddr = kmAlloc(bCoeffSize, bCoeffAlign)
        bCoeffLayout.writeNative(bCoeffAddr, bCoeffValue)
        withFunctionsCalledByC { wasiRingEcCurve25519Ed25519VerificationX25519GeDoubleScalarmultVartime(rAddr.toInt(), aCoeffAddr.toInt(), aAddr.toInt(), bCoeffAddr.toInt()) }
        val rAfter = rLayout.readNative(rAddr)
        r.x = rAfter.x
        r.y = rAfter.y
        r.z = rAfter.z
    } finally {
        if (bCoeffAddr != 0L) kmDealloc(bCoeffAddr, bCoeffSize, bCoeffAlign)
        if (aAddr != 0L) kmDealloc(aAddr, aSize, aAlign)
        if (aCoeffAddr != 0L) kmDealloc(aCoeffAddr, aCoeffSize, aCoeffAlign)
        if (rAddr != 0L) kmDealloc(rAddr, rSize, rAlign)
    }
}
