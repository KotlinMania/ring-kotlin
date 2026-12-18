@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.arithmetic.montgomery

import io.github.kotlinmania.ring.arithmetic.n0.N0
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.ring.withFunctionsCalledByC
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmAllocZeroed
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result

// The C wrapper is import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringArithmeticMontgomeryLimbsFromMontInPlaceExternBnFromMontgomeryInPlace")
private external fun wasiRingArithmeticMontgomeryLimbsFromMontInPlaceExternBnFromMontgomeryInPlace(p0: Int, p1: Long, p2: Int, p3: Long, p4: Int, p5: Long, p6: Int, p7: Int)

internal actual fun limbsFromMontInPlaceExternBnFromMontgomeryInPlace(r1: MutPtr, numR: SizeT, a: MutPtr, numA: SizeT, n: ConstPtr, numN: SizeT, n01: N0): io.github.kotlinmania.ring.bssl.Result {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    val kmRetLayout =
        io.github.kotlinmania.ring.bssl.Result
            .typeLayout()
    val kmRetSize = maxOf(1L, kmRetLayout.sizeBytes)
    val kmRetAlign = maxOf(1L, kmRetLayout.alignBytes)
    var kmRetAddr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        kmRetAddr = kmAllocZeroed(kmRetSize, kmRetAlign)
        withFunctionsCalledByC { wasiRingArithmeticMontgomeryLimbsFromMontInPlaceExternBnFromMontgomeryInPlace(r1.rawAddress.toInt(), numR.toLong(), a.rawAddress.toInt(), numA.toLong(), n.rawAddress.toInt(), numN.toLong(), n01Addr.toInt(), kmRetAddr.toInt()) }
        return io.github.kotlinmania.ring.bssl
            .Result(kmRetLayout.readNative(kmRetAddr).value)
    } finally {
        if (kmRetAddr != 0L) kmDealloc(kmRetAddr, kmRetSize, kmRetAlign)
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

@kotlin.wasm.WasmImport("ring", "ringArithmeticMontgomeryLimbsMulAddLimb")
private external fun wasiRingArithmeticMontgomeryLimbsMulAddLimb(p0: Int, p1: Int, p2: Long, p3: Long): Long

public actual fun limbsMulAddLimb(r: MutPtr, a: ConstPtr, b: Limb, numLimbs: SizeT): Limb =
    withFunctionsCalledByC { wasiRingArithmeticMontgomeryLimbsMulAddLimb(r.rawAddress.toInt(), a.rawAddress.toInt(), b.toLong(), numLimbs.toLong()) }.toULong()
