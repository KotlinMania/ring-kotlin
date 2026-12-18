// port-lint: source rsa.rs
package io.github.kotlinmania.ring.rsa

import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.bits.asUsizeBytesRoundedUp
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.io.der.nested
import io.github.kotlinmania.ring.io.der.positiveInteger
import io.github.kotlinmania.ring.io.positive.Positive
import io.github.kotlinmania.ring.rsa.padding.Verification
import io.github.kotlinmania.ring.rsa.verification.kmVerificationAlgorithmVerify
import io.github.kotlinmania.ring.signature.VerificationAlgorithm
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input
import io.github.kotlinmania.untrusted.reader.Reader

// RSA.

// Maximum RSA modulus size supported for signature verification (in bytes).
public val PUBLIC_KEY_PUBLIC_MODULUS_MAX_LEN: Usize = BitLength.fromBits(8192u.toUsize()).asUsizeBytesRoundedUp()

// Keep in sync with the documentation comment for `KeyPair`.
public val PRIVATE_KEY_PUBLIC_MODULUS_MAX_BITS: BitLength<Usize> = BitLength.fromBits(4096u.toUsize())

/**
 * Parameters for RSA verification.
 */
public open class RsaParameters internal constructor(
    public var paddingAlg: Verification,
    minBitsCtorArg: BitLength<Usize>,
) : VerificationAlgorithm {
    public var minBits: BitLength<Usize> = minBitsCtorArg
        internal set

    public override fun verify(publicKey: Input, msg: Input, signature: Input): Result<Unit, Unspecified> = this.kmVerificationAlgorithmVerify(publicKey, msg, signature)

    override fun toString(): String = "RsaParameters { padding_alg: $paddingAlg, min_bits: $minBits }"

    public companion object {
        public operator fun invoke(
            paddingAlg: Verification,
            minBits: BitLength<Usize>,
        ): RsaParameters =
            RsaParameters(
                paddingAlg = paddingAlg,
                minBitsCtorArg = minBits,
            )
    }
}

internal fun parsePublicKey(input: Input): Result<Pair<Positive, Positive>, Unspecified> {
    return input.readAll(Unspecified(), { input1 ->
        nested(
            input1,
            io.github.kotlinmania.ring.io.der.Tag.Sequence,
            Unspecified(),
            closure@{ input2: Reader ->
                val n =
                    when (val tryResult = positiveInteger(input2)) {
                        is Result.Ok<*, *> -> tryResult.okValue()
                        is Result.Err<*, *> -> return@closure Result.Err<Pair<Positive, Positive>, Unspecified>(tryResult.errValue())
                    }
                val e =
                    when (val tryResult = positiveInteger(input2)) {
                        is Result.Ok<*, *> -> tryResult.okValue()
                        is Result.Err<*, *> -> return@closure Result.Err<Pair<Positive, Positive>, Unspecified>(tryResult.errValue())
                    }
                Result.Ok<Pair<Positive, Positive>, Unspecified>(Pair(n, e))
            },
        )
    })
}

// Type-level representation of an RSA public modulus *n*. See
// `bigint`s modulue-level documentation.
public object N : io.github.kotlinmania.ring.arithmetic.bigint.PublicModulus
