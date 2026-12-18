// port-lint: source arithmetic/montgomery.rs
package io.github.kotlinmania.ring.arithmetic.montgomery

import io.github.kotlinmania.ring.arithmetic.LimbSliceError
import io.github.kotlinmania.ring.arithmetic.MIN_LIMBS
import io.github.kotlinmania.ring.arithmetic.ffi.bnMulMontFfi
import io.github.kotlinmania.ring.arithmetic.inout.AliasingSlices3
import io.github.kotlinmania.ring.arithmetic.inout.AliasingSlices3OfMutSlice
import io.github.kotlinmania.ring.arithmetic.limbs.aarch64.mont.sqrMont5
import io.github.kotlinmania.ring.arithmetic.n0.N0
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.ring.polyfill.slice.aschunks.asChunks
import io.github.kotlinmania.ring.polyfill.slice.aschunksmut.asChunksMut
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize

public fun interface FnCallback {
    public operator fun invoke(r: MutPtr, a: ConstPtr, b: ConstPtr, n: ConstPtr, n0: N0, len: NonZeroSizeT)
}

public actual fun limbsMulMont(inOut: AliasingSlices3<Limb>, n: List<Limb>, n0: N0, cpu: Features): Result<Unit, LimbSliceError> {
    val MOD_FALLBACK: Usize = 1u.toUsize()
    val MIN_4X: Usize = 4u.toUsize()
    val MOD_4X: Usize = 4u.toUsize()
    run<Features> { cpu }
    return if (n.size.toUsize() >= MIN_4X && n.size.toUsize() % MOD_4X == 0u.toUsize()) {
        run {
            fun bnMul4xMont(r: MutPtr, a: ConstPtr, b: ConstPtr, n1: ConstPtr, n01: N0, len: NonZeroSizeT) = limbsMulMontExternBnMul4xMont(r, a, b, n1, n01, len)
            bnMulMontFfi<Unit>(inOut, n, n0, Unit, ::bnMul4xMont, MIN_4X, MOD_4X)
        }
    } else {
        run {
            fun bnMulMontNohw(r: MutPtr, a: ConstPtr, b: ConstPtr, n1: ConstPtr, n01: N0, len: NonZeroSizeT) = limbsMulMontExternBnMulMontNohw(r, a, b, n1, n01, len)
            bnMulMontFfi<Unit>(inOut, n, n0, Unit, ::bnMulMontNohw, MIN_LIMBS, MOD_FALLBACK)
        }
    }
}

/**
 * r = r**2
 */
public actual fun limbsSquareMont(r: MutableList<Limb>, n: List<Limb>, n0: N0, cpu: Features): Result<Unit, LimbSliceError> {
    run {
        run {
            val matchVal = Pair(asChunksMut(r, 8u.toUsize()), asChunks(n, 8u.toUsize()))
            if (matchVal.first.second.isEmpty() && matchVal.second.second.isEmpty()) {
                val r1 = matchVal.first.first
                val n1 = matchVal.second.first
                return sqrMont5(r1, n1, n0)
            }
            Unit
        }
    }
    return limbsMulMont(AliasingSlices3OfMutSlice(r), n, n0, cpu)
}

internal expect fun limbsMulMontExternBnMul4xMont(r: MutPtr, a: ConstPtr, b: ConstPtr, n1: ConstPtr, n01: N0, len: NonZeroSizeT)

internal expect fun limbsMulMontExternBnMulMontNohw(r: MutPtr, a: ConstPtr, b: ConstPtr, n1: ConstPtr, n01: N0, len: NonZeroSizeT)
