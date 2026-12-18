@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.arithmetic.montgomery

import io.github.kotlinmania.ring.arithmetic.n0.N0
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.toUsize

@kotlin.wasm.WasmExport("ring_core_0_17_14__bn_mul_mont")
internal fun bnMulMontCalledByC(r: Int, a: Int, b: Int, n: Int, n0: Int, numLimbs: Int) {
    bnMulMont(MutPtr(r.toUInt().toLong()), ConstPtr(a.toUInt().toLong()), ConstPtr(b.toUInt().toLong()), ConstPtr(n.toUInt().toLong()), N0.typeLayout().readNative(n0.toUInt().toLong()), NonZeroSizeT.newUnchecked((numLimbs.toUInt().toLong().toULong()).toUsize()))
}
