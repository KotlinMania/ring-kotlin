// port-lint: source ec/curve25519/x25519.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.x25519

import io.github.kotlinmania.ring.agreement.Algorithm
import io.github.kotlinmania.ring.bb.verifySlicesAreEqual
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.ec.Curve
import io.github.kotlinmania.ring.ec.CurveID
import io.github.kotlinmania.ring.ec.curve25519.ops.ELEM_LEN
import io.github.kotlinmania.ring.ec.curve25519.ops.EncodedPoint
import io.github.kotlinmania.ring.ec.curve25519.ops.hasFe25519Adx
import io.github.kotlinmania.ring.ec.curve25519.scalar.MaskedScalar
import io.github.kotlinmania.ring.ec.keys.Seed
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.rand.SecureRandom
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.untrusted.input.Input

// X25519 Key agreement.

public val CURVE25519: Curve = Curve(publicKeyLen = PUBLIC_KEY_LEN, elemScalarSeedLen = ELEM_AND_SCALAR_LEN, id = CurveID.Curve25519, checkPrivateKeyBytes = ::x25519CheckPrivateKeyBytes, generatePrivateKey = ::x25519GeneratePrivateKey, publicFromPrivate = ::x25519PublicFromPrivate)

/**
 * X25519 (ECDH using Curve25519) as described in [RFC 7748].
 *
 * Everything is as described in RFC 7748. Key agreement will fail if the
 * result of the X25519 operation is zero; see the notes on the
 * "all-zero value" in [RFC 7748 section 6.1].
 *
 * [RFC 7748]: https://tools.ietf.org/html/rfc7748
 * [RFC 7748 section 6.1]: https://tools.ietf.org/html/rfc7748#section-6.1
 */
public val X25519: Algorithm = Algorithm(curve = CURVE25519, ecdh = ::x25519Ecdh)

internal fun x25519CheckPrivateKeyBytes(bytes: List<UByte>, arg1: Features): Result<Unit, Unspecified> {
    check(bytes.size == PRIVATE_KEY_LEN)
    return Result.Ok<Unit, Unspecified>(Unit)
}

internal fun x25519GeneratePrivateKey(rng: SecureRandom, out: MutableList<UByte>, arg2: Features): Result<Unit, Unspecified> = rng.fill(out)

internal fun x25519PublicFromPrivate(publicOut: MutableList<UByte>, privateKey: Seed, cpuFeatures: Features): Result<Unit, Unspecified> {
    fun x25519PublicFromPrivateGenericMasked(publicKeyOut: PublicKey, privateKey1: ConstPtr, useAdx: CInt) = x25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOut, privateKey1, useAdx)
    val publicOut1 =
        when (val tryResult = publicOut.tryInto()) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
        }
    val privateKey1: UByteArray =
        when (val tryResult = privateKey.bytesLessSafe().tryInto()) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
        }
    val privateKey2 = MaskedScalar.fromBytesMasked(privateKey1)
    run {
        x25519PublicFromPrivateGenericMasked(publicOut1, privateKey2, hasFe25519Adx(cpuFeatures).into())
    }
    return Result.Ok<Unit, Unspecified>(Unit)
}

internal fun x25519Ecdh(out: MutableList<UByte>, myPrivateKey: Seed, peerPublicKey: Input, cpuFeatures: Features): Result<Unit, Unspecified> {
    fun scalarMult(out1: EncodedPoint, scalar: MaskedScalar, point: EncodedPoint, cpuFeatures1: Features) {
        fun x25519ScalarMultGenericMasked(out2: EncodedPoint, scalar1: MaskedScalar, point1: EncodedPoint) = scalarMultExternX25519ScalarMultGenericMasked(out2, scalar1, point1)
        if (hasFe25519Adx(cpuFeatures1)) {
            fun x25519ScalarMultAdx(out2: EncodedPoint, scalar1: MaskedScalar, point1: EncodedPoint) = scalarMultExternX25519ScalarMultAdx(out2, scalar1, point1)
            return x25519ScalarMultAdx(out1, scalar, point)
        }
        run {
            x25519ScalarMultGenericMasked(out, scalar, point)
        }
    }
    val myPrivateKey1: UByteArray =
        when (val tryResult = myPrivateKey.bytesLessSafe().tryInto()) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
        }
    val myPrivateKey2 = MaskedScalar.fromBytesMasked(myPrivateKey1)
    val peerPublicKey1: UByteArray =
        when (val tryResult = peerPublicKey.asSliceLessSafe().tryInto()) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
        }
    scalarMult(
        when (val tryResult = out.tryInto()) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
        },
        myPrivateKey2,
        peerPublicKey1,
        cpuFeatures,
    )
    val zeros: SharedSecret = UByteArray(SHARED_SECRET_LEN) { 0u.toUByte() }
    if (verifySlicesAreEqual(out, zeros).isOk()) {
        // All-zero output results when the input is a point of small order.
        return Result.Err<Unit, Unspecified>(Unspecified())
    }
    return Result.Ok<Unit, Unspecified>(Unit)
}

public val ELEM_AND_SCALAR_LEN: Int = ELEM_LEN

public typealias PrivateKey = MaskedScalar

public val PRIVATE_KEY_LEN: Int = ELEM_AND_SCALAR_LEN

// An X25519 public key as an encoded Curve25519 point.
public typealias PublicKey = UByteArray

public val PUBLIC_KEY_LEN: Int = ELEM_AND_SCALAR_LEN

// An X25519 shared secret as an encoded Curve25519 point.
public typealias SharedSecret = UByteArray

public val SHARED_SECRET_LEN: Int = ELEM_AND_SCALAR_LEN

internal expect fun x25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOut: PublicKey, privateKey1: ConstPtr, useAdx: CInt)

internal expect fun scalarMultExternX25519ScalarMultGenericMasked(out2: EncodedPoint, scalar1: MaskedScalar, point1: EncodedPoint)

internal expect fun scalarMultExternX25519ScalarMultAdx(out2: EncodedPoint, scalar1: MaskedScalar, point1: EncodedPoint)
