// port-lint: source arithmetic/montgomery.rs
package io.github.kotlinmania.ring.arithmetic.montgomery

import io.github.kotlinmania.ring.arithmetic.LimbSliceError
import io.github.kotlinmania.ring.arithmetic.inout.AliasingSlices3
import io.github.kotlinmania.ring.arithmetic.n0.N0
import io.github.kotlinmania.ring.bssl.fromResultUnspecified
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize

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

public expect fun limbsMulMont(inOut: AliasingSlices3<Limb>, n: List<Limb>, n0: N0, cpu: Features): Result<Unit, LimbSliceError>

/**
 * r = r**2
 */
public expect fun limbsSquareMont(r: MutableList<Limb>, n: List<Limb>, n0: N0, cpu: Features): Result<Unit, LimbSliceError>

// `bigint` needs then when the `alloc` feature is enabled. `bnMulMont` above needs this when
// we are using the platforms for which we don't have `bnMulMont` in assembly.
public fun limbsFromMontInPlace(r: MutableList<Limb>, tmp: MutableList<Limb>, m: List<Limb>, n0: N0) {
    // Note: Stop calling this from C and un-export it.
    fun bnFromMontgomeryInPlace(r1: MutPtr, numR: SizeT, a: MutPtr, numA: SizeT, n: ConstPtr, numN: SizeT, n01: N0): io.github.kotlinmania.ring.bssl.Result = limbsFromMontInPlaceExternBnFromMontgomeryInPlace(r1, numR, a, numA, n, numN, n01)
    fromResultUnspecified(
        withStackFrame { callFrame1 ->
            val subSliceNested10 = callFrame1.allocMutPtr(r)
            val subSliceNested12 = callFrame1.allocMutPtr(tmp)
            val subSliceNested14 = callFrame1.allocPtr(m)
            try {
                bnFromMontgomeryInPlace(subSliceNested10, r.size.toUsize(), subSliceNested12, tmp.size.toUsize(), subSliceNested14, m.size.toUsize(), n0)
            } finally {
                for (subIdxNested10 in r.indices) r[subIdxNested10] = PrimitiveLayouts.U64.readNative(subSliceNested10.rawAddress + subIdxNested10 * PrimitiveLayouts.U64.strideBytes)
                for (subIdxNested12 in tmp.indices) tmp[subIdxNested12] = PrimitiveLayouts.U64.readNative(subSliceNested12.rawAddress + subIdxNested12 * PrimitiveLayouts.U64.strideBytes)
            }
        },
    ).unwrap()
}

public expect fun limbsMulAddLimb(r: MutPtr, a: ConstPtr, b: Limb, numLimbs: SizeT): Limb

internal expect fun limbsFromMontInPlaceExternBnFromMontgomeryInPlace(r1: MutPtr, numR: SizeT, a: MutPtr, numA: SizeT, n: ConstPtr, numN: SizeT, n01: N0): io.github.kotlinmania.ring.bssl.Result
