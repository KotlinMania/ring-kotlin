@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.arithmetic.limbs.aarch64.mont

import io.github.kotlinmania.ring.arithmetic.n0.N0
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

// The host provides the C wrapper as import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringArithmeticLimbsAarch64MontAarch64mainSqrMont5ExternBnSqr8xMont")
private external fun wasiRingArithmeticLimbsAarch64MontAarch64mainSqrMont5ExternBnSqr8xMont(p0: Int, p1: Int, p2: Int, p3: Int, p4: Int, p5: Long)

internal actual fun sqrMont5ExternBnSqr8xMont(rp: MutPtr, ap: ConstPtr, apAgain: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        wasiRingArithmeticLimbsAarch64MontAarch64mainSqrMont5ExternBnSqr8xMont(rp.rawAddress.toInt(), ap.rawAddress.toInt(), apAgain.rawAddress.toInt(), np.rawAddress.toInt(), n01Addr.toInt(), num.get().toLong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}
