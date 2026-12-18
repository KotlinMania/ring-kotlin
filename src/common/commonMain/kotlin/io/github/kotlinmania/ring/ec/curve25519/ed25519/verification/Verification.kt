// port-lint: source ec/curve25519/ed25519/verification.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.ed25519.verification

import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.ec.curve25519.ed25519.eddsaDigest
import io.github.kotlinmania.ring.ec.curve25519.ops.ELEM_LEN
import io.github.kotlinmania.ring.ec.curve25519.ops.ExtPoint
import io.github.kotlinmania.ring.ec.curve25519.ops.Point
import io.github.kotlinmania.ring.ec.curve25519.scalar.SCALAR_LEN
import io.github.kotlinmania.ring.ec.curve25519.scalar.Scalar
import io.github.kotlinmania.ring.error.intounspecified.fromUnspecified
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.signature.VerificationAlgorithm
import io.github.kotlinmania.rustlang.core.array.TryFromSliceError
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.untrusted.input.Input

// EdDSA Signatures.

/**
 * Parameters for EdDSA signing and verification.
 */
public open class EdDSAParameters : VerificationAlgorithm {
    public open fun fmt(f: StringBuilder): Result<Unit, Error> =
        run {
            f.append("ring::signature::ED25519")
            Result.Ok<Unit, Error>(Unit)
        }

    public override fun verify(publicKey: Input, msg: Input, signature: Input): Result<Unit, Unspecified> {
        val cpuFeatures = features()
        val publicKey1: UByteArray =
            when (
                val tryResult =
                    run {
                        val slice = publicKey.asSliceLessSafe()
                        if (slice.size == ELEM_LEN.toIndex()) Result.Ok<UByteArray, TryFromSliceError>(slice.toUByteArray()) else Result.Err<UByteArray, TryFromSliceError>(TryFromSliceError(Unit))
                    }
            ) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(fromUnspecified(tryResult.errValue()))
            }
        val (signatureR, signatureS) =
            when (
                val tryResult =
                    signature.readAll(
                        Unspecified(),
                        closure@{ input ->
                            val signatureR: UByteArray =
                                when (
                                    val tryResult =
                                        run {
                                            val slice = (
                                                when (val tryResult = input.readBytes(ELEM_LEN)) {
                                                    is Result.Ok<*, *> -> tryResult.okValue()
                                                    is Result.Err<*, *> -> return@closure Result.Err<Pair<UByteArray, UByteArray>, Unspecified>(fromUnspecified(tryResult.errValue()))
                                                }.asSliceLessSafe()
                                            )
                                            if (slice.size == ELEM_LEN.toIndex()) Result.Ok<UByteArray, TryFromSliceError>(slice.toUByteArray()) else Result.Err<UByteArray, TryFromSliceError>(TryFromSliceError(Unit))
                                        }
                                ) {
                                    is Result.Ok<*, *> -> tryResult.okValue()
                                    is Result.Err<*, *> -> return@closure Result.Err<Pair<UByteArray, UByteArray>, Unspecified>(fromUnspecified(tryResult.errValue()))
                                }
                            val signatureS: UByteArray =
                                when (
                                    val tryResult =
                                        run {
                                            val slice = (
                                                when (val tryResult = input.readBytes(SCALAR_LEN)) {
                                                    is Result.Ok<*, *> -> tryResult.okValue()
                                                    is Result.Err<*, *> -> return@closure Result.Err<Pair<UByteArray, UByteArray>, Unspecified>(fromUnspecified(tryResult.errValue()))
                                                }.asSliceLessSafe()
                                            )
                                            if (slice.size == SCALAR_LEN.toIndex()) Result.Ok<UByteArray, TryFromSliceError>(slice.toUByteArray()) else Result.Err<UByteArray, TryFromSliceError>(TryFromSliceError(Unit))
                                        }
                                ) {
                                    is Result.Ok<*, *> -> tryResult.okValue()
                                    is Result.Err<*, *> -> return@closure Result.Err<Pair<UByteArray, UByteArray>, Unspecified>(fromUnspecified(tryResult.errValue()))
                                }
                            Result.Ok<Pair<UByteArray, UByteArray>, Unspecified>(Pair(signatureR, signatureS))
                        },
                    )
            ) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
            }
        val signatureS1 =
            when (val tryResult = Scalar.fromBytesChecked(signatureS)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
            }
        val a =
            when (val tryResult = ExtPoint.fromEncodedPointVartime(publicKey1)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
            }
        a.invertVartime()
        val hDigest = eddsaDigest(signatureR.asList(), publicKey1.asList(), msg.asSliceLessSafe())
        val h = Scalar.fromSha512DigestReduced(hDigest)
        val r = Point.newAtInfinity()
        x25519GeDoubleScalarmultVartime(r, h, a, signatureS1)
        val rCheck = r.intoEncodedPoint(cpuFeatures)
        if (!signatureR.contentEquals(rCheck)) {
            return Result.Err<Unit, Unspecified>(Unspecified())
        }
        return Result.Ok<Unit, Unspecified>(Unit)
    }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<EdDSAParameters> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "EdDSAParameters",
                    fields = emptyList(),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    EdDSAParameters()
                },
                { addr, value ->
                },
            )

        public fun typeLayout(): StructTypeLayout<EdDSAParameters> = TYPE_LAYOUT
    }
}

/**
 * Verification of [Ed25519] signatures.
 *
 * Ed25519 uses SHA-512 as the digest algorithm.
 *
 * [Ed25519]: https://ed25519.cr.yp.to/
 */
public val ED25519: EdDSAParameters = EdDSAParameters()

public expect fun x25519GeDoubleScalarmultVartime(r: Point, aCoeff: Scalar, a: ExtPoint, bCoeff: Scalar)
