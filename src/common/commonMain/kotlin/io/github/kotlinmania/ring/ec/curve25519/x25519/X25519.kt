// port-lint: source ec/curve25519/x25519.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.x25519

import io.github.kotlinmania.ring.agreement.Algorithm
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.ec.Curve
import io.github.kotlinmania.ring.ec.CurveID
import io.github.kotlinmania.ring.ec.curve25519.ops.ELEM_LEN
import io.github.kotlinmania.ring.ec.curve25519.ops.EncodedPoint
import io.github.kotlinmania.ring.ec.curve25519.ops.hasFe25519Adx
import io.github.kotlinmania.ring.ec.curve25519.scalar.MaskedScalar
import io.github.kotlinmania.ring.ec.curve25519.scalar.SCALAR_LEN
import io.github.kotlinmania.ring.ec.keys.Seed
import io.github.kotlinmania.ring.error.intounspecified.fromUnspecified
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.rand.SecureRandom
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.array.TryFromSliceError
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.toCInt
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input

// X25519 Key agreement.

public val ELEM_AND_SCALAR_LEN: Usize = ELEM_LEN

public val PUBLIC_KEY_LEN: Usize = ELEM_AND_SCALAR_LEN

internal fun x25519CheckPrivateKeyBytes(bytes: List<UByte>, arg1: Features): Result<Unit, Unspecified> {
    check(bytes.size.toUsize() == PRIVATE_KEY_LEN)
    return Result.Ok<Unit, Unspecified>(Unit)
}

internal fun x25519GeneratePrivateKey(rng: SecureRandom, out: MutableList<UByte>, arg2: Features): Result<Unit, Unspecified> = rng.fill(out)

internal fun x25519PublicFromPrivate(publicOut: MutableList<UByte>, privateKey: Seed, cpuFeatures: Features): Result<Unit, Unspecified> {
    fun x25519PublicFromPrivateGenericMasked(publicKeyOut: PublicKey, privateKey1: PrivateKey, useAdx: CInt) = x25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOut, privateKey1, useAdx)
    val publicOut1 =
        when (
            val tryResult =
                run {
                    val slice = publicOut
                    if (slice.size == PUBLIC_KEY_LEN.toIndex()) Result.Ok<MutableList<UByte>, TryFromSliceError>(slice) else Result.Err<MutableList<UByte>, TryFromSliceError>(TryFromSliceError(Unit))
                }
        ) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(fromUnspecified(tryResult.errValue()))
        }
    val privateKey1: UByteArray =
        when (
            val tryResult =
                run {
                    val slice = privateKey.bytesLessSafe()
                    if (slice.size == SCALAR_LEN.toIndex()) Result.Ok<UByteArray, TryFromSliceError>(slice.toUByteArray()) else Result.Err<UByteArray, TryFromSliceError>(TryFromSliceError(Unit))
                }
        ) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(fromUnspecified(tryResult.errValue()))
        }
    val privateKey2 = MaskedScalar.fromBytesMasked(privateKey1)
    run {
        run {
            val subSlice0 = publicOut1.toUByteArray()
            try {
                x25519PublicFromPrivateGenericMasked(subSlice0, privateKey2, (if (hasFe25519Adx(cpuFeatures)) 1.toCInt() else 0.toCInt()))
            } finally {
                for (subIdx0 in subSlice0.indices) publicOut1[subIdx0] = subSlice0[subIdx0]
            }
        }
    }
    return Result.Ok<Unit, Unspecified>(Unit)
}

public expect fun x25519ScalarMultGenericMasked(out: EncodedPoint, scalar: MaskedScalar, point: EncodedPoint)

internal expect fun x25519Ecdh(out: MutableList<UByte>, myPrivateKey: Seed, peerPublicKey: Input, cpuFeatures: Features): Result<Unit, Unspecified>

public val CURVE25519: Curve = Curve(publicKeyLen = PUBLIC_KEY_LEN, elemScalarSeedLen = ELEM_AND_SCALAR_LEN, id = CurveID.Curve25519, checkPrivateKeyBytes = ::x25519CheckPrivateKeyBytes, generatePrivateKey = ::x25519GeneratePrivateKey, publicFromPrivate = ::x25519PublicFromPrivate)

public typealias PrivateKey = MaskedScalar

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

// An X25519 public key as an encoded Curve25519 point.
public typealias PublicKey = UByteArray

public val PRIVATE_KEY_LEN: Usize = ELEM_AND_SCALAR_LEN

// An X25519 shared secret as an encoded Curve25519 point.
public typealias SharedSecret = UByteArray

public val SHARED_SECRET_LEN: Usize = ELEM_AND_SCALAR_LEN

internal expect fun x25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOut: PublicKey, privateKey1: PrivateKey, useAdx: CInt)
