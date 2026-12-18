// port-lint: source arithmetic/bigint/private_exponent.rs
package io.github.kotlinmania.ring.arithmetic.bigint.privateexponent

import io.github.kotlinmania.ring.arithmetic.bigint.boxedlimbs.BoxedLimbs
import io.github.kotlinmania.ring.arithmetic.bigint.modulus.Modulus
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.ring.limb.limbsRejectEvenLeakBit
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.untrusted.input.Input

public open class PrivateExponent(
    // Unlike most `[Limb]` we deal with, these are stored most significant
    // word first.
    internal var limbs: List<Limb>,
) {
    public open fun limbs(): List<Limb> = this.limbs

    public companion object {
        // `p` is the modulus for which the exponent is in the interval [1, `p` - 1).
        public fun <M> fromBeBytesPadded(input: Input, p: Modulus<M>): Result<PrivateExponent, Unspecified> {
            val dP =
                when (val tryResult = BoxedLimbs.fromBeBytesPaddedLessThan(input, p)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<PrivateExponent, Unspecified>(tryResult.errValue())
                }
            // Proof that `dP<p - 1`:
            //
            // If `dP<p` then either `dP == p - 1` or `dP<p - 1`. Since `p` is
            // odd, `p - 1` is even. `d` is odd, and an odd number modulo an even
            // number is odd. Therefore `dP` must be odd. But then it cannot be
            // `p - 1` and so we know `dP<p - 1`.
            //
            // Further we know `dP != 0` because `dP` is not even.
            when (val tryResult = limbsRejectEvenLeakBit(dP.deref())) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<PrivateExponent, Unspecified>(tryResult.errValue())
            }
            dP.derefMut().reverse()
            return Result.Ok<PrivateExponent, Unspecified>(PrivateExponent(limbs = dP.intoLimbs()))
        }
    }
}
