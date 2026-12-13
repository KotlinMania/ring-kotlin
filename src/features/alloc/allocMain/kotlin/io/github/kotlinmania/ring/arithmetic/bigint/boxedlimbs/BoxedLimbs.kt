// port-lint: source arithmetic/bigint/boxed_limbs.rs
package io.github.kotlinmania.ring.arithmetic.bigint.boxedlimbs

import io.github.kotlinmania.ring.arithmetic.bigint.modulus.Modulus
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.ring.limb.parseBigEndianAndPadConsttime
import io.github.kotlinmania.ring.limb.verifyLimbsLessThanLimbsLeakBit
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.marker.PhantomData
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.untrusted.input.Input

/**
 * All `BoxedLimbs<M>` are stored in the same number of limbs.
 */
public open class BoxedLimbs<M>(
    public var limbs: List<Limb>,
    /**
     * The modulus *m* that determines the size of `limbx`.
     */
    public var m: PhantomData<M>,
) {
    public open fun deref(): List<Limb> = this.limbs

    public open fun derefMut(): List<Limb> = this.limbs

    // Note: `derive(Clone)` after https://github.com/rust-lang/rust/issues/26925
    // is resolved or restrict `M: Clone`.
    public open fun clone(): BoxedLimbs<M> = BoxedLimbs<M>(limbs = this.limbs.clone(), m = this.m)

    public open fun intoLimbs(): List<Limb> = this.limbs

    public companion object {
        public fun <M> fromBeBytesPaddedLessThan(input: Input, m: Modulus<M>): Result<BoxedLimbs<M>, Unspecified> {
            val r = BoxedLimbs.zero<M>(m.limbs().size)
            when (val tryResult = parseBigEndianAndPadConsttime(input, r.deref())) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<BoxedLimbs<M>, Unspecified>(tryResult.errValue())
            }
            when (val tryResult = verifyLimbsLessThanLimbsLeakBit(r.deref(), m.limbs())) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<BoxedLimbs<M>, Unspecified>(tryResult.errValue())
            }
            return Result.Ok<BoxedLimbs<M>, Unspecified>(r)
        }

        public fun <M> zero(len: Int): BoxedLimbs<M> = BoxedLimbs<M>(limbs = Vec.fromElem(0, len).intoBoxedSlice(), m = PhantomData())
    }
}
