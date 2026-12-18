@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.montgomery

import io.github.kotlinmania.ring.arithmetic.n0.N0
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmAllocZeroed
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result

private object ArithmeticMontgomeryJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringArithmeticMontgomeryLimbsFromMontInPlaceExternBnFromMontgomeryInPlace(r1: Long, numR: Long, a: Long, numA: Long, n: Long, numN: Long, n01: Long, kmRetAddr: Long)

    @JvmStatic
    external fun ringArithmeticMontgomeryLimbsMulAddLimb(r: Long, a: Long, b: Long, numLimbs: Long): Long
}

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
        ArithmeticMontgomeryJniBridge.ringArithmeticMontgomeryLimbsFromMontInPlaceExternBnFromMontgomeryInPlace(r1.rawAddress, numR.toLong(), a.rawAddress, numA.toLong(), n.rawAddress, numN.toLong(), n01Addr, kmRetAddr)
        return io.github.kotlinmania.ring.bssl
            .Result(kmRetLayout.readNative(kmRetAddr).value)
    } finally {
        if (kmRetAddr != 0L) kmDealloc(kmRetAddr, kmRetSize, kmRetAlign)
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

public actual fun limbsMulAddLimb(r: MutPtr, a: ConstPtr, b: Limb, numLimbs: SizeT): Limb =
    ArithmeticMontgomeryJniBridge.ringArithmeticMontgomeryLimbsMulAddLimb(r.rawAddress, a.rawAddress, b.toLong(), numLimbs.toLong()).toULong()
