@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.montgomery

import io.github.kotlinmania.ring.arithmetic.n0.N0
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private object ArithmeticMontgomeryX8664mainJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringArithmeticMontgomeryX8664mainLimbsMulMontExternBnMulMontNohw(r: Long, a: Long, b: Long, n2: Long, n01: Long, len: Long)
}

internal actual fun limbsMulMontExternBnMulMontNohw(r: MutPtr, a: ConstPtr, b: ConstPtr, n2: ConstPtr, n01: N0, len: NonZeroSizeT) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        ArithmeticMontgomeryX8664mainJniBridge.ringArithmeticMontgomeryX8664mainLimbsMulMontExternBnMulMontNohw(r.rawAddress, a.rawAddress, b.rawAddress, n2.rawAddress, n01Addr, len.get().toLong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}
