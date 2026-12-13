// port-lint: source rsa.rs
package io.github.kotlinmania.ring.rsa

import io.github.kotlinmania.ring.Sealed
import io.github.kotlinmania.ring.aead.Tag
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.bits.asUsizeBytesRoundedUp
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.io.der.nested
import io.github.kotlinmania.ring.io.der.positiveInteger
import io.github.kotlinmania.ring.io.positive.Positive
import io.github.kotlinmania.ring.rsa.padding.Verification
import io.github.kotlinmania.ring.rsa.verification.kmVerificationAlgorithmVerify
import io.github.kotlinmania.ring.signature.VerificationAlgorithm
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.untrusted.input.Input
import io.github.kotlinmania.untrusted.reader.Reader

// RSA.

// Maximum RSA modulus size supported for signature verification (in bytes).
public val PUBLIC_KEY_PUBLIC_MODULUS_MAX_LEN: Int = BitLength.fromBits(8192).asUsizeBytesRoundedUp()

// Keep in sync with the documentation comment for `KeyPair`.
public val PRIVATE_KEY_PUBLIC_MODULUS_MAX_BITS: BitLength<Int> = BitLength.fromBits(4096)

/**
 * Parameters for RSA verification.
 */
public open class RsaParameters internal constructor(
    public var paddingAlg: Verification,
    minBitsCtorArg: BitLength<Int>,
) : VerificationAlgorithm,
    Sealed {
    public var minBits: BitLength<Int> = minBitsCtorArg
        internal set

    public override fun verify(publicKey: Input, msg: Input, signature: Input): Result<Unit, Unspecified> = this.kmVerificationAlgorithmVerify(publicKey, msg, signature)

    override fun toString(): String = "RsaParameters(paddingAlg=$paddingAlg, minBits=$minBits)"

    public companion object {
        public operator fun invoke(
            paddingAlg: Verification,
            minBits: BitLength<Int>,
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
                        is Result.Err<*, *> -> return@closure Result.Err<R, E>(tryResult.errValue())
                    }
                val e =
                    when (val tryResult = positiveInteger(input2)) {
                        is Result.Ok<*, *> -> tryResult.okValue()
                        is Result.Err<*, *> -> return@closure Result.Err<R, E>(tryResult.errValue())
                    }
                Result.Ok<R, E>(Pair(n, e))
            },
        )
    })
}

// Type-level representation of an RSA public modulus *n*. See
// `bigint`s modulue-level documentation.
public object N : io.github.kotlinmania.ring.arithmetic.bigint.PublicModulus
