// port-lint: source ec/suite_b/private_key.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.suiteb.privatekey

import io.github.kotlinmania.ring.arithmetic.montgomery.R
import io.github.kotlinmania.ring.arithmetic.montgomery.Unencoded
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.ec.SCALAR_MAX_BYTES
import io.github.kotlinmania.ring.ec.keys.Seed
import io.github.kotlinmania.ring.ec.suiteb.ops.Elem
import io.github.kotlinmania.ring.ec.suiteb.ops.Modulus
import io.github.kotlinmania.ring.ec.suiteb.ops.N
import io.github.kotlinmania.ring.ec.suiteb.ops.Point
import io.github.kotlinmania.ring.ec.suiteb.ops.PrivateKeyOps
import io.github.kotlinmania.ring.ec.suiteb.ops.Q
import io.github.kotlinmania.ring.ec.suiteb.ops.Scalar
import io.github.kotlinmania.ring.ec.suiteb.ops.elemProduct
import io.github.kotlinmania.ring.ec.suiteb.ops.elemSquared
import io.github.kotlinmania.ring.ec.suiteb.ops.elemUnencoded
import io.github.kotlinmania.ring.ec.suiteb.ops.elemVerifyIsNotZero
import io.github.kotlinmania.ring.ec.suiteb.ops.pointX
import io.github.kotlinmania.ring.ec.suiteb.ops.pointY
import io.github.kotlinmania.ring.ec.suiteb.ops.pointZ
import io.github.kotlinmania.ring.ec.suiteb.ops.scalarParseBigEndianFixedConsttime
import io.github.kotlinmania.ring.ec.suiteb.verifyAffinePointIsOnTheCurve
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.limb.bigEndianFromLimbs
import io.github.kotlinmania.ring.rand.SecureRandom
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.chunksExactMut
import io.github.kotlinmania.rustlang.core.slice.splitAtMut
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input

// Functionality shared by operations on private keys (ECC keygen and
// ECDSA signing).

public fun interface FnCallback {
    public operator fun invoke(r: MutPtr, a: ConstPtr, b: ConstPtr)
}

/**
 * Generates a random scalar in the range [1, n).
 */
public fun randomScalar(ops: PrivateKeyOps, n: Modulus<N>, rng: SecureRandom): Result<Scalar<Unencoded>, Unspecified> {
    val bytes = UByteArray(SCALAR_MAX_BYTES.toIndex()) { 0u.toUByte() }
    val bytes1 = bytes.chunksExactMut((bytes.size + 1).toUsize()).intoRemainder().subList(0, ops.common.len().toIndex())
    when (val tryResult = generatePrivateScalarBytes(ops, rng, bytes1, n.cpu())) {
        is Result.Ok<*, *> -> tryResult.okValue()
        is Result.Err<*, *> -> return Result.Err<Scalar<Unencoded>, Unspecified>(tryResult.errValue())
    }
    return scalarFromBigEndianBytes(n, bytes1)
}

public fun generatePrivateScalarBytes(ops: PrivateKeyOps, rng: SecureRandom, out: MutableList<UByte>, cpu: Features): Result<Unit, Unspecified> {
    // [NSA Suite B Implementer's Guide to ECDSA] Appendix A.1.2, and
    // [NSA Suite B Implementer's Guide to NIST SP 800-56A] Appendix B.2,
    // "Key Pair Generation by Testing Candidates".
    //
    // [NSA Suite B Implementer's Guide to ECDSA]: doc/ecdsa.pdf
    // [NSA Suite B Implementer's Guide to NIST SP 800-56A]: doc/ecdh.pdf
    // Note: The NSA guide also suggests, in appendix B.1, another mechanism
    // that would avoid the need to use `rng.fill()` more than once. It works
    // by generating an extra 64 bits of random bytes and then reducing the
    // output (mod n). Supposedly, this removes enough of the bias towards
    // small values from the modular reduction, but it isn't obvious that it is
    // sufficient. Note: Figure out what we can do to mitigate the bias issue
    // and switch to the other mechanism.
    val candidate = out
    // Note: The value 100 was chosen to match OpenSSL due to uncertainty of
    // what specific value would be better, but it seems bad to try 100 times.
    for (ignored in 0 until 100) {
        // NSA Guide Steps 1, 2, and 3.
        //
        // Since we calculate the length ourselves, it is pointless to check
        // it, since we can only check it by doing the same calculation.
        // NSA Guide Step 4.
        //
        // The requirement that the random number generator has the
        // requested security strength is delegated to `rng`.
        when (val tryResult = rng.fill(candidate)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
        }
        // NSA Guide Steps 5, 6, and 7.
        if (checkScalarBigEndianBytes(ops, candidate, cpu).isErr()) {
            continue
        }
        // NSA Guide Step 8 is done in `publicFromPrivate()`.
        // NSA Guide Step 9.
        return Result.Ok<Unit, Unspecified>(Unit)
    }
    return Result.Err<Unit, Unspecified>(Unspecified())
}

// The underlying X25519 and Ed25519 code uses an [u8; 32] to store the private
// key. To make the ECDH and ECDSA code similar to that, we also store the
// private key that way, which means we have to convert it to a Scalar whenever
// we need to use it.
public fun privateKeyAsScalar(n: Modulus<N>, privateKey: Seed): Scalar<Unencoded> {
    // This cannot fail because we know the private key is valid.
    return scalarFromBigEndianBytes(n, privateKey.bytesLessSafe()).unwrap()
}

public fun checkScalarBigEndianBytes(ops: PrivateKeyOps, bytes: List<UByte>, cpu: Features): Result<Unit, Unspecified> {
    check(bytes.size.toUsize() == ops.common.len())
    val n = ops.common.scalarModulus(cpu)
    return scalarFromBigEndianBytes(n, bytes).map({})
}

// Parses a fixed-length (zero-padded) big-endian-encoded scalar in the range
// [1, n). This is intended to be constant-time with respect to the actual
// value *only if* the value is actually in range. In other words, this won't
// leak anything about a valid value, but it might leak small amounts of
// information about an invalid value (which constraint it failed).
public fun scalarFromBigEndianBytes(n: Modulus<N>, bytes: List<UByte>): Result<Scalar<Unencoded>, Unspecified> {
    // [NSA Suite B Implementer's Guide to ECDSA] Appendix A.1.2, and
    // [NSA Suite B Implementer's Guide to NIST SP 800-56A] Appendix B.2,
    // "Key Pair Generation by Testing Candidates".
    //
    // [NSA Suite B Implementer's Guide to ECDSA]: doc/ecdsa.pdf
    // [NSA Suite B Implementer's Guide to NIST SP 800-56A]: doc/ecdh.pdf
    //
    // Steps 5, 6, and 7.
    //
    // Note: The NSA guide says that we should verify that the random scalar is
    // in the range [0, n - 1) and then add one to it so that it is in the range
    // [1, n). Instead, we verify that the scalar is in the range [1, n). This
    // way, we avoid needing to compute or store the value (n - 1), we avoid the
    // need to implement a function to add one to a scalar, and we avoid needing
    // to convert the scalar back into an array of bytes.
    return scalarParseBigEndianFixedConsttime(n, Input.from(bytes))
}

public fun publicFromPrivate(ops: PrivateKeyOps, publicOut: MutableList<UByte>, myPrivateKey: Seed, cpu: Features): Result<Unit, Unspecified> {
    val q = ops.common.elemModulus(cpu)
    val elemAndScalarBytes = ops.common.len()
    check(publicOut.size.toUsize() == 1u.toUsize() + (2u.toUsize() * elemAndScalarBytes))
    val n = ops.common.scalarModulus(cpu)
    val myPrivateKey1 = privateKeyAsScalar(n, myPrivateKey)
    val myPublicKey = ops.pointMulBase(myPrivateKey1, cpu)
    publicOut[0] = 4u.toUByte()
    // Uncompressed encoding.
    val (xOut, yOut) = ((publicOut).subList(1, (publicOut).size)).splitAtMut(elemAndScalarBytes)
    // `bigEndianAffineFromJacobian` verifies that the point is not at
    // infinity and is on the curve.
    return bigEndianAffineFromJacobian(ops, q, xOut, yOut, myPublicKey)
}

public fun affineFromJacobian(ops: PrivateKeyOps, q: Modulus<Q>, p: Point): Result<Pair<Elem<R>, Elem<R>>, Unspecified> {
    val z = q.pointZ(p)
    // Since we restrict our private key to the range [1, n), the curve has
    // prime order, and we verify that the peer's point is on the curve,
    // there's no way that the result can be at infinity. But, use `assert`
    // instead of `debugAssert` anyway
    check(q.elemVerifyIsNotZero(z).isOk())
    val x = q.pointX(p)
    val y = q.pointY(p)
    val zzInv = ops.elemInverseSquared(q, z)
    val xAff: io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<Q, R> = q.elemProduct(x, zzInv)
    // `yAff` is needed to validate the point is on the curve. It is also
    // needed in the non-ECDH case where we need to output it.
    val yAff: io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<Q, R> =
        run {
            val zzzzInv = q.elemSquared(zzInv)
            val zzzInv: io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<Q, R> = q.elemProduct(z, zzzzInv)
            q.elemProduct(y, zzzInv)
        }
    // If we validated our inputs correctly and then computed (x, y, z), then
    // (x, y, z) will be on the curve. See
    // `verifyAffinePointIsOnTheCurveScaled` for the motivation.
    when (val tryResult = verifyAffinePointIsOnTheCurve(q, Pair(xAff, yAff))) {
        is Result.Ok<*, *> -> tryResult.okValue()
        is Result.Err<*, *> -> return Result.Err<Pair<Elem<R>, Elem<R>>, Unspecified>(tryResult.errValue())
    }
    return Result.Ok<Pair<Elem<R>, Elem<R>>, Unspecified>(Pair(xAff, yAff))
}

public fun bigEndianAffineFromJacobian(ops: PrivateKeyOps, q: Modulus<Q>, xOut: MutableList<UByte>, yOut: MutableList<UByte>?, p: Point): Result<Unit, Unspecified> {
    val (xAff, yAff) =
        when (val tryResult = affineFromJacobian(ops, q, p)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
        }
    val x = q.elemUnencoded(xAff)
    bigEndianFromLimbs(ops.leakLimbs(x), xOut)
    if (yOut != null) {
        val yOut1 = yOut
        val y = q.elemUnencoded(yAff)
        bigEndianFromLimbs(ops.leakLimbs(y), yOut1)
    }
    return Result.Ok<Unit, Unspecified>(Unit)
}
