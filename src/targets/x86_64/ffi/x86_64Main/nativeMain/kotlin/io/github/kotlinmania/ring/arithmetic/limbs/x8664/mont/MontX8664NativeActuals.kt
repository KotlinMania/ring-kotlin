@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont

import io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont.cinterop.ringArithmeticLimbsX8664MontX8664mainGather5ExternBnGather5
import io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont.cinterop.ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMul4xMont
import io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont.cinterop.ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMulx4xMont
import io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont.cinterop.ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMul4xMontGather5
import io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont.cinterop.ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMulx4xMontGather5
import io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont.cinterop.ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPower5Nohw
import io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont.cinterop.ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPowerx5
import io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont.cinterop.ringArithmeticLimbsX8664MontX8664mainScatter5ExternBnScatter5
import io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont.cinterop.ringArithmeticLimbsX8664MontX8664mainSqrMont5ExternBnSqr8xMont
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
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal actual fun mulMont54xExternBnMulx4xMont(r: MutPtr, a: ConstPtr, b: ConstPtr, n2: ConstPtr, n01: N0, len: NonZeroSizeT) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMulx4xMont(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>(), b.rawAddress.toCPointer<ByteVar>(), n2.rawAddress.toCPointer<ByteVar>(), n01Addr.toCPointer<ByteVar>(), len.get().toULong())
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
        ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMul4xMont(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>(), b.rawAddress.toCPointer<ByteVar>(), n2.rawAddress.toCPointer<ByteVar>(), n01Addr.toCPointer<ByteVar>(), len.get().toULong())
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
        ringArithmeticLimbsX8664MontX8664mainSqrMont5ExternBnSqr8xMont(rp.rawAddress.toCPointer<ByteVar>(), ap.rawAddress.toCPointer<ByteVar>(), mulxAdxCapable, np.rawAddress.toCPointer<ByteVar>(), n01Addr.toCPointer<ByteVar>(), num.get().toULong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

internal actual fun scatter5ExternBnScatter5(inp: ConstPtr, num: NonZeroSizeT, table1: MutPtr, power1: LeakyWindow) {
    ringArithmeticLimbsX8664MontX8664mainScatter5ExternBnScatter5(inp.rawAddress.toCPointer<ByteVar>(), num.get().toULong(), table1.rawAddress.toCPointer<ByteVar>(), power1)
}

internal actual fun gather5ExternBnGather5(out: MutPtr, num: NonZeroSizeT, table1: ConstPtr, power1: Window) {
    ringArithmeticLimbsX8664MontX8664mainGather5ExternBnGather5(out.rawAddress.toCPointer<ByteVar>(), num.get().toULong(), table1.rawAddress.toCPointer<ByteVar>(), power1)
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
        ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMul4xMontGather5(rp.rawAddress.toCPointer<ByteVar>(), ap.rawAddress.toCPointer<ByteVar>(), table1.rawAddress.toCPointer<ByteVar>(), np.rawAddress.toCPointer<ByteVar>(), n01Addr.toCPointer<ByteVar>(), num.get().toULong(), power1)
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
        ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMulx4xMontGather5(rp.rawAddress.toCPointer<ByteVar>(), ap.rawAddress.toCPointer<ByteVar>(), table1.rawAddress.toCPointer<ByteVar>(), np.rawAddress.toCPointer<ByteVar>(), n01Addr.toCPointer<ByteVar>(), num.get().toULong(), power1)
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
        ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPower5Nohw(rp.rawAddress.toCPointer<ByteVar>(), ap.rawAddress.toCPointer<ByteVar>(), table1.rawAddress.toCPointer<ByteVar>(), np.rawAddress.toCPointer<ByteVar>(), n01Addr.toCPointer<ByteVar>(), num.get().toULong(), power1)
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
        ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPowerx5(rp.rawAddress.toCPointer<ByteVar>(), ap.rawAddress.toCPointer<ByteVar>(), table1.rawAddress.toCPointer<ByteVar>(), np.rawAddress.toCPointer<ByteVar>(), n01Addr.toCPointer<ByteVar>(), num.get().toULong(), power1)
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}
