// port-lint: source arithmetic/limbs/aarch64/mont.rs
package io.github.kotlinmania.ring.arithmetic.limbs.aarch64.mont

import io.github.kotlinmania.ring.arithmetic.LimbSliceError
import io.github.kotlinmania.ring.arithmetic.MAX_LIMBS
import io.github.kotlinmania.ring.arithmetic.inout.AliasingSlices3OfMutSlice
import io.github.kotlinmania.ring.arithmetic.n0.N0
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.ring.polyfill.slice.aschunksmut.AsChunksMut
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroUsize
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize

public fun sqrMont5(inOut: AsChunksMut<Limb>, n: AsChunks<Limb>, n0: N0): Result<Unit, LimbSliceError> {
    fun bnSqr8xMont(rp: MutPtr, ap: ConstPtr, apAgain: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT) = sqrMont5ExternBnSqr8xMont(rp, ap, apAgain, np, n01, num)
    val inOut1 = inOut.asFlattenedMut()
    val n1 = n.asFlattened()
    val numLimbs =
        when (val tryResult = (NonZeroUsize.new(n1.size.toUsize())?.let { Result.Ok<NonZeroUsize, LimbSliceError>(it) } ?: Result.Err<NonZeroUsize, LimbSliceError>(LimbSliceError.tooShort(n1.size.toUsize())))) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, LimbSliceError>(tryResult.errValue())
        }
    // Avoid stack overflow from the alloca inside.
    if (numLimbs.get() > MAX_LIMBS) {
        return Result.Err<Unit, LimbSliceError>(LimbSliceError.tooLong(numLimbs.get()))
    }
    return AliasingSlices3OfMutSlice(inOut1)
        .withNonDanglingNonNullPointersRab(numLimbs, { r: MutPtr, a: ConstPtr, aAgain: ConstPtr ->
            withStackFrame { stackFrame1 ->
                val n2 = stackFrame1.allocPtr(n1)
                // Non-dangling because numLimbs > 0.
                bnSqr8xMont(r, a, aAgain, n2, n0, numLimbs)
            }
        })
        .mapErr(LimbSliceError::lenMismatch)
}

internal expect fun sqrMont5ExternBnSqr8xMont(rp: MutPtr, ap: ConstPtr, apAgain: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT)
