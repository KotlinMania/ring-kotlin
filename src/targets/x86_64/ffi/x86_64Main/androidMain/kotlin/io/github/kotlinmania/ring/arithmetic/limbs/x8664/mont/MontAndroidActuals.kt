@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont

import io.github.kotlinmania.ring.arithmetic.n0.N0
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.limb.LeakyWindow
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.ring.limb.Window
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private object ArithmeticLimbsX8664MontX8664mainJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMulx4xMont(r: Long, a: Long, b: Long, n2: Long, n01: Long, len: Long)

    @JvmStatic
    external fun ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMul4xMont(r: Long, a: Long, b: Long, n2: Long, n01: Long, len: Long)

    @JvmStatic
    external fun ringArithmeticLimbsX8664MontX8664mainSqrMont5ExternBnSqr8xMont(rp: Long, ap: Long, mulxAdxCapable: Long, np: Long, n01: Long, num: Long)

    @JvmStatic
    external fun ringArithmeticLimbsX8664MontX8664mainScatter5ExternBnScatter5(inp: Long, num: Long, table1: Long, power1: Long)

    @JvmStatic
    external fun ringArithmeticLimbsX8664MontX8664mainGather5ExternBnGather5(out: Long, num: Long, table1: Long, power1: Long)

    @JvmStatic
    external fun ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMul4xMontGather5(rp: Long, ap: Long, table1: Long, np: Long, n01: Long, num: Long, power1: Long)

    @JvmStatic
    external fun ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMulx4xMontGather5(rp: Long, ap: Long, table1: Long, np: Long, n01: Long, num: Long, power1: Long)

    @JvmStatic
    external fun ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPower5Nohw(rp: Long, ap: Long, table1: Long, np: Long, n01: Long, num: Long, power1: Long)

    @JvmStatic
    external fun ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPowerx5(rp: Long, ap: Long, table1: Long, np: Long, n01: Long, num: Long, power1: Long)
}

internal actual fun mulMont54xExternBnMulx4xMont(r: MutPtr, a: ConstPtr, b: ConstPtr, n2: ConstPtr, n01: N0, len: NonZeroSizeT) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        ArithmeticLimbsX8664MontX8664mainJniBridge.ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMulx4xMont(r.rawAddress, a.rawAddress, b.rawAddress, n2.rawAddress, n01Addr, len.get().toLong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

internal actual fun mulMont54xExternBnMul4xMont(r: MutPtr, a: ConstPtr, b: ConstPtr, n2: ConstPtr, n01: N0, len: NonZeroSizeT) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        ArithmeticLimbsX8664MontX8664mainJniBridge.ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMul4xMont(r.rawAddress, a.rawAddress, b.rawAddress, n2.rawAddress, n01Addr, len.get().toLong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

internal actual fun sqrMont5ExternBnSqr8xMont(rp: MutPtr, ap: ConstPtr, mulxAdxCapable: Limb, np: ConstPtr, n01: N0, num: NonZeroSizeT) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        ArithmeticLimbsX8664MontX8664mainJniBridge.ringArithmeticLimbsX8664MontX8664mainSqrMont5ExternBnSqr8xMont(rp.rawAddress, ap.rawAddress, mulxAdxCapable.toLong(), np.rawAddress, n01Addr, num.get().toLong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

internal actual fun scatter5ExternBnScatter5(inp: ConstPtr, num: NonZeroSizeT, table1: MutPtr, power1: LeakyWindow) {
    ArithmeticLimbsX8664MontX8664mainJniBridge.ringArithmeticLimbsX8664MontX8664mainScatter5ExternBnScatter5(inp.rawAddress, num.get().toLong(), table1.rawAddress, power1.toLong())
}

internal actual fun gather5ExternBnGather5(out: MutPtr, num: NonZeroSizeT, table1: ConstPtr, power1: Window) {
    ArithmeticLimbsX8664MontX8664mainJniBridge.ringArithmeticLimbsX8664MontX8664mainGather5ExternBnGather5(out.rawAddress, num.get().toLong(), table1.rawAddress, power1.toLong())
}

internal actual fun mulMontGather5AmmExternBnMul4xMontGather5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        ArithmeticLimbsX8664MontX8664mainJniBridge.ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMul4xMontGather5(rp.rawAddress, ap.rawAddress, table1.rawAddress, np.rawAddress, n01Addr, num.get().toLong(), power1.toLong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

internal actual fun mulMontGather5AmmExternBnMulx4xMontGather5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        ArithmeticLimbsX8664MontX8664mainJniBridge.ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMulx4xMontGather5(rp.rawAddress, ap.rawAddress, table1.rawAddress, np.rawAddress, n01Addr, num.get().toLong(), power1.toLong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

internal actual fun power5AmmExternBnPower5Nohw(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        ArithmeticLimbsX8664MontX8664mainJniBridge.ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPower5Nohw(rp.rawAddress, ap.rawAddress, table1.rawAddress, np.rawAddress, n01Addr, num.get().toLong(), power1.toLong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

internal actual fun power5AmmExternBnPowerx5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        ArithmeticLimbsX8664MontX8664mainJniBridge.ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPowerx5(rp.rawAddress, ap.rawAddress, table1.rawAddress, np.rawAddress, n01Addr, num.get().toLong(), power1.toLong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}
