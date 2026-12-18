// port-lint: source ec/curve25519/x25519.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.x25519

import io.github.kotlinmania.ring.bb.verifySlicesAreEqual
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.ec.curve25519.ops.EncodedPoint
import io.github.kotlinmania.ring.ec.curve25519.ops.hasFe25519Adx
import io.github.kotlinmania.ring.ec.curve25519.scalar.MaskedScalar
import io.github.kotlinmania.ring.ec.curve25519.scalar.SCALAR_LEN
import io.github.kotlinmania.ring.ec.keys.Seed
import io.github.kotlinmania.ring.error.intounspecified.fromUnspecified
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.array.TryFromSliceError
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.untrusted.input.Input

// X25519 Key agreement.

internal actual fun x25519Ecdh(out: MutableList<UByte>, myPrivateKey: Seed, peerPublicKey: Input, cpuFeatures: Features): Result<Unit, Unspecified> {
    fun scalarMult(out1: EncodedPoint, scalar: MaskedScalar, point: EncodedPoint, cpuFeatures1: Features) {
        if (hasFe25519Adx(cpuFeatures1)) {
            return x25519ScalarMultAdx(out1, scalar, point)
        }
        run {
            x25519ScalarMultGenericMasked(out1, scalar, point)
        }
    }
    val myPrivateKey1: UByteArray =
        when (
            val tryResult =
                run {
                    val slice = myPrivateKey.bytesLessSafe()
                    if (slice.size == SCALAR_LEN.toIndex()) Result.Ok<UByteArray, TryFromSliceError>(slice.toUByteArray()) else Result.Err<UByteArray, TryFromSliceError>(TryFromSliceError(Unit))
                }
        ) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(fromUnspecified(tryResult.errValue()))
        }
    val myPrivateKey2 = MaskedScalar.fromBytesMasked(myPrivateKey1)
    val peerPublicKey1: UByteArray =
        when (
            val tryResult =
                run {
                    val slice = peerPublicKey.asSliceLessSafe()
                    if (slice.size == PUBLIC_KEY_LEN.toIndex()) Result.Ok<UByteArray, TryFromSliceError>(slice.toUByteArray()) else Result.Err<UByteArray, TryFromSliceError>(TryFromSliceError(Unit))
                }
        ) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(fromUnspecified(tryResult.errValue()))
        }
    run {
        val subList0 =
            when (
                val tryResult =
                    run {
                        val slice = out
                        if (slice.size == 32) Result.Ok<MutableList<UByte>, TryFromSliceError>(slice) else Result.Err<MutableList<UByte>, TryFromSliceError>(TryFromSliceError(Unit))
                    }
            ) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(fromUnspecified(tryResult.errValue()))
            }
        val subSlice0 = subList0.toUByteArray()
        try {
            scalarMult(subSlice0, myPrivateKey2, peerPublicKey1, cpuFeatures)
        } finally {
            for (subIdx0 in subSlice0.indices) subList0[subIdx0] = subSlice0[subIdx0]
        }
    }
    val zeros: SharedSecret = UByteArray(SHARED_SECRET_LEN.toIndex()) { 0u.toUByte() }
    if (verifySlicesAreEqual(out, zeros.toList()).isOk()) {
        // All-zero output results when the input is a point of small order.
        return Result.Err<Unit, Unspecified>(Unspecified())
    }
    return Result.Ok<Unit, Unspecified>(Unit)
}
