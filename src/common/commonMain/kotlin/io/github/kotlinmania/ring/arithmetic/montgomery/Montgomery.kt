// port-lint: source arithmetic/montgomery.rs
package io.github.kotlinmania.ring.arithmetic.montgomery

import io.github.kotlinmania.cfgif.cfgif.cfgIf
import io.github.kotlinmania.ring.arithmetic.LimbSliceError
import io.github.kotlinmania.ring.arithmetic.MAX_LIMBS
import io.github.kotlinmania.ring.arithmetic.MIN_LIMBS
import io.github.kotlinmania.ring.arithmetic.ffi.bnMulMontFfi
import io.github.kotlinmania.ring.arithmetic.inout.AliasingSlices3
import io.github.kotlinmania.ring.arithmetic.limbs.aarch64.mont.sqrMont5
import io.github.kotlinmania.ring.arithmetic.n0.N0
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.GetFeature
import io.github.kotlinmania.ring.cpu.getFeature
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.ring.polyfill.slice.aschunks.asChunks
import io.github.kotlinmania.ring.polyfill.slice.aschunksmut.asChunksMut
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.linearMutSliceView
import io.github.kotlinmania.rustlang.core.mem.linearSliceView
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.asMutPtr
import io.github.kotlinmania.rustlang.core.slice.asPtr

public fun interface FnCallback {
    public operator fun invoke(r: MutPtr, a: ConstPtr, b: ConstPtr, n: ConstPtr, n0: N0, len: NonZeroSizeT)
}

// Indicates that the element is not encoded; there is no *R* factor
// that needs to be canceled out.
public object Unencoded : Encoding, ReductionEncoding<RInverse>

// Indicates that the element is encoded; the value has one *R*
// factor that needs to be canceled out.
public object R : Encoding, ReductionEncoding<Unencoded>

// Indicates the element is encoded three times; the value has three
// *R* factors that need to be canceled out.
public object Rrr : Encoding, ReductionEncoding<RR>

// Indicates the element is encoded twice; the value has two *R*
// factors that need to be canceled out.
public object RR : Encoding, ReductionEncoding<R>

// Indicates the element is inversely encoded; the value has one
// 1/ *R* factor that needs to be canceled out.
public object RInverse : Encoding

public interface Encoding

/**
 * The encoding of the result of a reduction.
 */
public interface ReductionEncoding<out Output>

/**
 * The encoding of the result of a multiplication.
 */
public interface ProductEncoding<out Output>

// Note: Rust doesn't allow overlapping impls,
// Note (if/when Rust allows it):
// impl<E1, E2: ReductionEncoding> ProductEncoding for
// (E1, E2) (
// type Output = <(E2, E1) as ProductEncoding>::Output;
// )

public fun limbsMulMont(inOut: AliasingSlices3<Limb>, n: List<Limb>, n0: N0, cpu: Features): Result<Unit, LimbSliceError> {
    val MOD_FALLBACK: Int = 1
    val MIN_4X: Int = 4
    val MOD_4X: Int = 4
    run<Features> { cpu }
    return if (n.size >= MIN_4X && n.size % MOD_4X == 0) {
        run {
            // Note: Stop calling this from C and un-export it.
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
    val tmp = MutableList(2 * MAX_LIMBS) { 0uL }
    val tmp1 = tmp.subList(0, (2 * numLimbs1))
    run {
        val a1: List<Limb> = linearSliceView(a, numLimbs1, PrimitiveLayouts.U64)
        val b1: List<Limb> = linearSliceView(b, numLimbs1, PrimitiveLayouts.U64)
        limbsMul(tmp1, a1, b1)
    }
    val r1: MutableList<Limb> = linearMutSliceView(r, numLimbs1, PrimitiveLayouts.U64)
    limbsFromMontInPlace(r1, tmp1, n1, n0)
}

// `bigint` needs then when the `alloc` feature is enabled. `bnMulMont` above needs this when
// we are using the platforms for which we don't have `bnMulMont` in assembly.
public fun limbsFromMontInPlace(r: MutableList<Limb>, tmp: MutableList<Limb>, m: List<Limb>, n0: N0) {
    fun bnFromMontgomeryInPlace(r1: MutPtr, numR: SizeT, a: MutPtr, numA: SizeT, n: ConstPtr, numN: SizeT, n01: N0): io.github.kotlinmania.ring.bssl.Result = limbsFromMontInPlaceExternBnFromMontgomeryInPlace(r1, numR, a, numA, n, numN, n01)
    Result.from(bnFromMontgomeryInPlace(r.asMutPtr(), r.size.toULong(), tmp.asMutPtr(), tmp.size.toULong(), m.asPtr(), m.size.toULong(), n0)).unwrap()
}

internal fun limbsMul(r: MutableList<Limb>, a: List<Limb>, b: List<Limb>) {
    check(r.size == 2 * a.size)
    check(a.size == b.size)
    val abLen = a.size
    ((r).subList(0, abLen)).fill(0)
    for ((i, bLimb) in b.mapIndexed { index, item -> Pair(index, item) }) {
        r[abLen + i] = limbsMulAddLimb(((((r).subList(i, (r).size))).subList(0, abLen)).asMutPtr(), a.asPtr(), bLimb, abLen.toULong())
    }
}

public expect fun limbsMulAddLimb(r: MutPtr, a: ConstPtr, b: Limb, numLimbs: SizeT): Limb

/**
 * r = r**2
 */
public fun limbsSquareMont(r: MutableList<Limb>, n: List<Limb>, n0: N0, cpu: Features): Result<Unit, LimbSliceError> {
    run {
        run {
            val matchVal = Pair(asChunksMut(r), asChunks(n))
            if (matchVal.first.second.isEmpty() && matchVal.second.second.isEmpty()) {
                val r1 = matchVal.first.first
                val n1 = matchVal.second.first
                return sqrMont5(r1, n1, n0)
            } else {
            }
        }
    }
    run {
        run {
            val matchVal1 = Pair(asChunksMut(r), asChunks(n))
            if (matchVal1.first.second.isEmpty() && matchVal1.second.second.isEmpty()) {
                val r2 = matchVal1.first.first
                val n2 = matchVal1.second.first
                return io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont
                    .sqrMont5(r2, n2, n0, cpu.getFeature())
            } else {
            }
        }
    }
    return limbsMulMont(r, n, n0, cpu)
}

internal expect fun limbsMulMontExternBnMul4xMont(r: MutPtr, a: ConstPtr, b: ConstPtr, n1: ConstPtr, n01: N0, len: NonZeroSizeT)

internal expect fun limbsMulMontExternBnMulMontNohw(r: MutPtr, a: ConstPtr, b: ConstPtr, n1: ConstPtr, n01: N0, len: NonZeroSizeT)

internal expect fun limbsFromMontInPlaceExternBnFromMontgomeryInPlace(r1: MutPtr, numR: SizeT, a: MutPtr, numA: SizeT, n: ConstPtr, numN: SizeT, n01: N0): io.github.kotlinmania.ring.bssl.Result
