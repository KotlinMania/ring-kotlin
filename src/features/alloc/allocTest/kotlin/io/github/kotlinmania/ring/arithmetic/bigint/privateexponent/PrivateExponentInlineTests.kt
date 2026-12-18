// port-lint: tests arithmetic/bigint/private_exponent.rs
package io.github.kotlinmania.ring.arithmetic.bigint.privateexponent

import io.github.kotlinmania.ring.arithmetic.bigint.boxedlimbs.BoxedLimbs
import io.github.kotlinmania.ring.arithmetic.bigint.modulus.Modulus
import io.github.kotlinmania.ring.error.intounspecified.fromUnspecified
import io.github.kotlinmania.ring.error.keyrejected.KeyRejected
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.limb.LIMB_BYTES
import io.github.kotlinmania.ring.limb.parseBigEndianAndPadConsttime
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.untrusted.input.Input

// Create a `PrivateExponent` with a value that we do not support in
// production use, to allow testing with additional test vectors.
public fun <M> PrivateExponent.Companion.fromBeBytesForTestOnly(input: Input, p: Modulus<M>): Result<PrivateExponent, Unspecified> {
    // Do exactly what `fromBeBytesPadded` does for any inputs it accepts.
    if (PrivateExponent.fromBeBytesPadded(input, p) is Result.Ok) {
        val r = PrivateExponent.fromBeBytesPadded(input, p)
        return r
    }
    val numLimbs = (input.len() + LIMB_BYTES - 1u) / LIMB_BYTES
    val limbs = BoxedLimbs.zero<M>(numLimbs)
    when (val tryResult = parseBigEndianAndPadConsttime(input, limbs.derefMut()).mapErr({ param0 -> KeyRejected.unexpectedError() })) {
        is Result.Ok<*, *> -> tryResult.okValue()
        is Result.Err<*, *> -> return Result.Err<PrivateExponent, Unspecified>(fromUnspecified(tryResult.errValue()))
    }
    limbs.derefMut().reverse()
    return Result.Ok<PrivateExponent, Unspecified>(PrivateExponent(limbs = limbs.intoLimbs()))
}
