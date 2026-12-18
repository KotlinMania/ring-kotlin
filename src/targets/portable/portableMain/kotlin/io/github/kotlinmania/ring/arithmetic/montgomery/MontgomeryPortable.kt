// port-lint: source arithmetic/montgomery.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.montgomery

import io.github.kotlinmania.ring.arithmetic.LimbSliceError
import io.github.kotlinmania.ring.arithmetic.MAX_LIMBS
import io.github.kotlinmania.ring.arithmetic.MIN_LIMBS
import io.github.kotlinmania.ring.arithmetic.ffi.bnMulMontFfi
import io.github.kotlinmania.ring.arithmetic.inout.AliasingSlices3
import io.github.kotlinmania.ring.arithmetic.inout.AliasingSlices3OfMutSlice
import io.github.kotlinmania.ring.arithmetic.n0.N0
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.linearMutSliceView
import io.github.kotlinmania.rustlang.core.mem.linearSliceView
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.get
import io.github.kotlinmania.rustlang.core.slice.set
import io.github.kotlinmania.rustlang.core.toUsize

public fun interface FnCallback {
    public operator fun invoke(r: MutPtr, a: ConstPtr, b: ConstPtr, n: ConstPtr, n0: N0, len: NonZeroSizeT)
}

public actual fun limbsMulMont(inOut: AliasingSlices3<Limb>, n: List<Limb>, n0: N0, cpu: Features): Result<Unit, LimbSliceError> {
    val MOD_FALLBACK: Usize = 1u.toUsize()
    return run {
        // Note: Stop calling this from C and un-export it.
        fun bnMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr, n1: ConstPtr, n01: N0, len: NonZeroSizeT) =
            io.github.kotlinmania.ring.arithmetic.montgomery
                .bnMulMont(r, a, b, n1, n01, len)
        bnMulMontFfi<Features>(inOut, n, n0, cpu, ::bnMulMont, MIN_LIMBS, MOD_FALLBACK)
    }
}

internal fun bnMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr, n: ConstPtr, n0: N0, numLimbs: NonZeroSizeT) {
    bnMulMontFallback(r, a, b, n, n0, numLimbs)
}

internal fun bnMulMontFallback(r: MutPtr, a: ConstPtr, b: ConstPtr, n: ConstPtr, n0: N0, numLimbs: NonZeroSizeT) {
    val numLimbs1 = numLimbs.get()
    // The mutable pointer `r` may alias `a` and/or `b`, so the scopes of
    // any slices for `a` or `b` must not overlap with the scope of any
    // mutable for `r`.
    // Nothing aliases `n`
    val n1 = linearSliceView(n, numLimbs1, PrimitiveLayouts.U64)
    val tmp = ULongArray((2u.toUsize() * MAX_LIMBS).toIndex()) { 0uL }
    val tmp1 =
        run {
            val array = tmp
            object : AbstractMutableList<ULong>() {
                override val size: Int get() = array.size
                override fun get(index: Int): ULong = array[index]
                override fun set(index: Int, element: ULong): ULong = array[index].also { array[index] = element }
                override fun add(index: Int, element: ULong): Unit = throw UnsupportedOperationException("a slice has a fixed length")
                override fun removeAt(index: Int): ULong = throw UnsupportedOperationException("a slice has a fixed length")
            }
        }.subList(0, (2u.toUsize() * numLimbs1).toIndex())
    run {
        val a1: List<Limb> = linearSliceView(a, numLimbs1, PrimitiveLayouts.U64)
        val b1: List<Limb> = linearSliceView(b, numLimbs1, PrimitiveLayouts.U64)
        limbsMul(tmp1, a1, b1)
    }
    val r1: MutableList<Limb> = linearMutSliceView(r, numLimbs1, PrimitiveLayouts.U64)
    limbsFromMontInPlace(r1, tmp1, n1, n0)
}

internal fun limbsMul(r: MutableList<Limb>, a: List<Limb>, b: List<Limb>) {
    check(r.size.toUsize() == 2u.toUsize() * a.size.toUsize())
    check(a.size.toUsize() == b.size.toUsize())
    val abLen = a.size.toUsize()
    ((r).subList(0, abLen.toIndex())).fill(0uL)
    for ((i, bLimb) in b.mapIndexed { index, item -> Pair(index.toUsize(), item) }) {
        r[abLen + i] =
            withStackFrame { callFrame ->
                val subPlace0 = ((((r).subList(i.toIndex(), (r).size))).subList(0, abLen.toIndex()))
                val subSlice0 = callFrame.allocMutPtr(subPlace0)
                val subSlice1 = callFrame.allocPtr(a)
                try {
                    limbsMulAddLimb(subSlice0, subSlice1, bLimb, abLen)
                } finally {
                    for (subIdx0 in subPlace0.indices) subPlace0[subIdx0] = PrimitiveLayouts.U64.readNative(subSlice0.rawAddress + subIdx0 * PrimitiveLayouts.U64.strideBytes)
                }
            }
    }
}

/**
 * r = r**2
 */
public actual fun limbsSquareMont(r: MutableList<Limb>, n: List<Limb>, n0: N0, cpu: Features): Result<Unit, LimbSliceError> = limbsMulMont(AliasingSlices3OfMutSlice(r), n, n0, cpu)
