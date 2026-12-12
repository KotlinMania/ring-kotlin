@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.arithmetic.montgomery

import io.github.kotlinmania.ring.arithmetic.n0.N0
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result

// The host provides the C wrapper as import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringArithmeticMontgomeryLimbsMulMontExternBnMul4xMont")
private external fun wasiRingArithmeticMontgomeryLimbsMulMontExternBnMul4xMont(p0: Int, p1: Int, p2: Int, p3: Int, p4: Int, p5: Long)

internal actual fun limbsMulMontExternBnMul4xMont(r: MutPtr, a: ConstPtr, b: ConstPtr, n1: ConstPtr, n01: N0, len: NonZeroSizeT) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        wasiRingArithmeticMontgomeryLimbsMulMontExternBnMul4xMont(r.rawAddress.toInt(), a.rawAddress.toInt(), b.rawAddress.toInt(), n1.rawAddress.toInt(), n01Addr.toInt(), len.get().toLong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

@kotlin.wasm.WasmImport("ring", "ringArithmeticMontgomeryLimbsMulMontExternBnMulMontNohw")
private external fun wasiRingArithmeticMontgomeryLimbsMulMontExternBnMulMontNohw(p0: Int, p1: Int, p2: Int, p3: Int, p4: Int, p5: Long)

internal actual fun limbsMulMontExternBnMulMontNohw(r: MutPtr, a: ConstPtr, b: ConstPtr, n1: ConstPtr, n01: N0, len: NonZeroSizeT) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        wasiRingArithmeticMontgomeryLimbsMulMontExternBnMulMontNohw(r.rawAddress.toInt(), a.rawAddress.toInt(), b.rawAddress.toInt(), n1.rawAddress.toInt(), n01Addr.toInt(), len.get().toLong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

@kotlin.wasm.WasmImport("ring", "ringArithmeticMontgomeryLimbsFromMontInPlaceExternBnFromMontgomeryInPlace")
private external fun wasiRingArithmeticMontgomeryLimbsFromMontInPlaceExternBnFromMontgomeryInPlace(p0: Int, p1: Long, p2: Int, p3: Long, p4: Int, p5: Long, p6: Int): Int

internal actual fun limbsFromMontInPlaceExternBnFromMontgomeryInPlace(r1: MutPtr, numR: SizeT, a: MutPtr, numA: SizeT, n: ConstPtr, numN: SizeT, n01: N0): io.github.kotlinmania.ring.bssl.Result {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        val kmResult = Result(wasiRingArithmeticMontgomeryLimbsFromMontInPlaceExternBnFromMontgomeryInPlace(r1.rawAddress.toInt(), numR.toLong(), a.rawAddress.toInt(), numA.toLong(), n.rawAddress.toInt(), numN.toLong(), n01Addr.toInt()))
        return kmResult
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

@kotlin.wasm.WasmImport("ring", "ringArithmeticMontgomeryLimbsMulAddLimb")
private external fun wasiRingArithmeticMontgomeryLimbsMulAddLimb(p0: Int, p1: Int, p2: Long, p3: Long): Long

public actual fun limbsMulAddLimb(r: MutPtr, a: ConstPtr, b: Limb, numLimbs: SizeT): Limb =
    wasiRingArithmeticMontgomeryLimbsMulAddLimb(r.rawAddress.toInt(), a.rawAddress.toInt(), b.toLong(), numLimbs.toLong()).toULong()
