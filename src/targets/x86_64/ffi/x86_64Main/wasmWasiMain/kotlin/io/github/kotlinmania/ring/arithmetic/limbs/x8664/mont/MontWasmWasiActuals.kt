@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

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

// The host provides the C wrapper as import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMulx4xMont")
private external fun wasiRingArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMulx4xMont(p0: Int, p1: Int, p2: Int, p3: Int, p4: Int, p5: Long)

internal actual fun mulMont54xExternBnMulx4xMont(r: MutPtr, a: ConstPtr, b: ConstPtr, n2: ConstPtr, n01: N0, len: NonZeroSizeT) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        wasiRingArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMulx4xMont(r.rawAddress.toInt(), a.rawAddress.toInt(), b.rawAddress.toInt(), n2.rawAddress.toInt(), n01Addr.toInt(), len.get().toLong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

@kotlin.wasm.WasmImport("ring", "ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMul4xMont")
private external fun wasiRingArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMul4xMont(p0: Int, p1: Int, p2: Int, p3: Int, p4: Int, p5: Long)

internal actual fun mulMont54xExternBnMul4xMont(r: MutPtr, a: ConstPtr, b: ConstPtr, n2: ConstPtr, n01: N0, len: NonZeroSizeT) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        wasiRingArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMul4xMont(r.rawAddress.toInt(), a.rawAddress.toInt(), b.rawAddress.toInt(), n2.rawAddress.toInt(), n01Addr.toInt(), len.get().toLong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

@kotlin.wasm.WasmImport("ring", "ringArithmeticLimbsX8664MontX8664mainSqrMont5ExternBnSqr8xMont")
private external fun wasiRingArithmeticLimbsX8664MontX8664mainSqrMont5ExternBnSqr8xMont(p0: Int, p1: Int, p2: Long, p3: Int, p4: Int, p5: Long)

internal actual fun sqrMont5ExternBnSqr8xMont(rp: MutPtr, ap: ConstPtr, mulxAdxCapable: Limb, np: ConstPtr, n01: N0, num: NonZeroSizeT) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        wasiRingArithmeticLimbsX8664MontX8664mainSqrMont5ExternBnSqr8xMont(rp.rawAddress.toInt(), ap.rawAddress.toInt(), mulxAdxCapable.toLong(), np.rawAddress.toInt(), n01Addr.toInt(), num.get().toLong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

@kotlin.wasm.WasmImport("ring", "ringArithmeticLimbsX8664MontX8664mainScatter5ExternBnScatter5")
private external fun wasiRingArithmeticLimbsX8664MontX8664mainScatter5ExternBnScatter5(p0: Int, p1: Long, p2: Int, p3: Long)

internal actual fun scatter5ExternBnScatter5(inp: ConstPtr, num: NonZeroSizeT, table1: MutPtr, power1: LeakyWindow) {
    wasiRingArithmeticLimbsX8664MontX8664mainScatter5ExternBnScatter5(inp.rawAddress.toInt(), num.get().toLong(), table1.rawAddress.toInt(), power1.toLong())
}

@kotlin.wasm.WasmImport("ring", "ringArithmeticLimbsX8664MontX8664mainGather5ExternBnGather5")
private external fun wasiRingArithmeticLimbsX8664MontX8664mainGather5ExternBnGather5(p0: Int, p1: Long, p2: Int, p3: Long)

internal actual fun gather5ExternBnGather5(out: MutPtr, num: NonZeroSizeT, table1: ConstPtr, power1: Window) {
    wasiRingArithmeticLimbsX8664MontX8664mainGather5ExternBnGather5(out.rawAddress.toInt(), num.get().toLong(), table1.rawAddress.toInt(), power1.toLong())
}

@kotlin.wasm.WasmImport("ring", "ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMul4xMontGather5")
private external fun wasiRingArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMul4xMontGather5(p0: Int, p1: Int, p2: Int, p3: Int, p4: Int, p5: Long, p6: Long)

internal actual fun mulMontGather5AmmExternBnMul4xMontGather5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        wasiRingArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMul4xMontGather5(rp.rawAddress.toInt(), ap.rawAddress.toInt(), table1.rawAddress.toInt(), np.rawAddress.toInt(), n01Addr.toInt(), num.get().toLong(), power1.toLong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

@kotlin.wasm.WasmImport("ring", "ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMulx4xMontGather5")
private external fun wasiRingArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMulx4xMontGather5(p0: Int, p1: Int, p2: Int, p3: Int, p4: Int, p5: Long, p6: Long)

internal actual fun mulMontGather5AmmExternBnMulx4xMontGather5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        wasiRingArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMulx4xMontGather5(rp.rawAddress.toInt(), ap.rawAddress.toInt(), table1.rawAddress.toInt(), np.rawAddress.toInt(), n01Addr.toInt(), num.get().toLong(), power1.toLong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

@kotlin.wasm.WasmImport("ring", "ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPower5Nohw")
private external fun wasiRingArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPower5Nohw(p0: Int, p1: Int, p2: Int, p3: Int, p4: Int, p5: Long, p6: Long)

internal actual fun power5AmmExternBnPower5Nohw(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        wasiRingArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPower5Nohw(rp.rawAddress.toInt(), ap.rawAddress.toInt(), table1.rawAddress.toInt(), np.rawAddress.toInt(), n01Addr.toInt(), num.get().toLong(), power1.toLong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

@kotlin.wasm.WasmImport("ring", "ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPowerx5")
private external fun wasiRingArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPowerx5(p0: Int, p1: Int, p2: Int, p3: Int, p4: Int, p5: Long, p6: Long)

internal actual fun power5AmmExternBnPowerx5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        wasiRingArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPowerx5(rp.rawAddress.toInt(), ap.rawAddress.toInt(), table1.rawAddress.toInt(), np.rawAddress.toInt(), n01Addr.toInt(), num.get().toLong(), power1.toLong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}
