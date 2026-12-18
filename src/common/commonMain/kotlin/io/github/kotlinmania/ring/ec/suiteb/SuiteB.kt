// port-lint: source ec/suite_b.rs
package io.github.kotlinmania.ring.ec.suiteb

import io.github.kotlinmania.ring.arithmetic.montgomery.R
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.ec.Curve
import io.github.kotlinmania.ring.ec.keys.KeyPair
import io.github.kotlinmania.ring.ec.keys.Seed
import io.github.kotlinmania.ring.ec.suiteb.ops.Elem
import io.github.kotlinmania.ring.ec.suiteb.ops.Modulus
import io.github.kotlinmania.ring.ec.suiteb.ops.Point
import io.github.kotlinmania.ring.ec.suiteb.ops.Q
import io.github.kotlinmania.ring.ec.suiteb.ops.a
import io.github.kotlinmania.ring.ec.suiteb.ops.b
import io.github.kotlinmania.ring.ec.suiteb.ops.elemMul
import io.github.kotlinmania.ring.ec.suiteb.ops.elemProduct
import io.github.kotlinmania.ring.ec.suiteb.ops.elemSquared
import io.github.kotlinmania.ring.ec.suiteb.ops.elemVerifyIsNotZero
import io.github.kotlinmania.ring.ec.suiteb.ops.elemsAreEqual
import io.github.kotlinmania.ring.ec.suiteb.ops.pointX
import io.github.kotlinmania.ring.ec.suiteb.ops.pointY
import io.github.kotlinmania.ring.ec.suiteb.ops.pointZ
import io.github.kotlinmania.ring.error.keyrejected.KeyRejected
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.io.der.bitStringWithNoUnusedBits
import io.github.kotlinmania.ring.io.der.expectTagAndGetValue
import io.github.kotlinmania.ring.io.der.from
import io.github.kotlinmania.ring.io.der.nested
import io.github.kotlinmania.ring.io.der.smallNonnegativeInteger
import io.github.kotlinmania.ring.pkcs8.Template
import io.github.kotlinmania.ring.pkcs8.Version
import io.github.kotlinmania.ring.pkcs8.unwrapKey
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.untrusted.input.Input
import io.github.kotlinmania.untrusted.reader.Reader

// Elliptic curve operations on P-256 & P-384.

public fun interface FnCallback {
    public operator fun invoke(r: MutPtr, a: ConstPtr, b: ConstPtr)
}

// NIST SP 800-56A Step 3: "If q is an odd prime p, verify that
// yQ**2 = xQ**3 + axQ + b in GF(p), where the arithmetic is performed modulo
// p."
//
// That is, verify that (x, y) is on the curve, which is true iif:
//
// y**2 == x**3 + a*x + b (mod q)
//
// Or, equivalently, but more efficiently:
//
// y**2 == (x**2 + a)*x + b  (mod q)
//
internal fun verifyAffinePointIsOnTheCurve(q: Modulus<Q>, tupleArg1: Pair<Elem<R>, Elem<R>>): Result<Unit, Unspecified> {
    val (x, y) = tupleArg1
    return verifyAffinePointIsOnTheCurveScaled(q, Pair(x, y), Elem.from(q.a()), Elem.from(q.b()))
}

// Use `verifyAffinePointIsOnTheCurve` instead of this function whenever
// the affine coordinates are available or will become available. This function
// should only be used then the affine coordinates are never calculated. See
// the notes for `verifyAffinePointIsOnTheCurveScaled`.
//
// The value `z * * 2` is returned on success because it is useful for ECDSA
// verification.
//
// This function also verifies that the point is not at infinity.
internal fun verifyJacobianPointIsOnTheCurve(q: Modulus<Q>, p: Point): Result<Elem<R>, Unspecified> {
    val z = q.pointZ(p)
    // Verify that the point is not at infinity.
    when (val tryResult = q.elemVerifyIsNotZero(z)) {
        is Result.Ok<*, *> -> tryResult.okValue()
        is Result.Err<*, *> -> return Result.Err<Elem<R>, Unspecified>(tryResult.errValue())
    }
    val x = q.pointX(p)
    val y = q.pointY(p)
    // We are given Jacobian coordinates (x, y, z). So, we have:
    //
    // (x/z**2, y/z**3) == (x', y'),
    //
    // where (x', y') are the affine coordinates. The curve equation is:
    //
    // y'**2  ==  x'**3 + a*x' + b  ==  (x'**2 + a)*x' + b
    //
    // Substituting our Jacobian coordinates, we get:
    //
    // /   y  \**2       /  /   x  \**2       \   /   x  \
    // | ---- |      ==  |  | ---- |    +  a  | * | ---- |  +  b
    // \ z**3 /          \  \ z**2 /          /   \ z**2 /
    //
    // Simplify:
    //
    // y**2      / x**2       \     x
    // ----  ==  | ----  +  a | * ----  +  b
    // z**6      \ z**4       /   z**2
    //
    // Multiply both sides by z**6:
    //
    // z**6             / x**2       \   z**6
    // ---- * y**2  ==  | ----  +  a | * ---- * x  +  (z**6) * b
    // z**6             \ z**4       /   z**2
    //
    // Simplify:
    //
    // / x**2       \
    // y**2  ==  | ----  +  a | * z**4 * x  +  (z**6) * b
    // \ z**4       /
    //
    // Distribute z**4:
    //
    // / z**4                     \
    // y**2  ==  | ---- * x**2  +  z**4 * a | * x  +  (z**6) * b
    // \ z**4                     /
    //
    // Simplify:
    //
    // y**2  ==  (x**2  +  z**4 * a) * x  +  (z**6) * b
    //
    val z2 = q.elemSquared(z)
    val z4 = q.elemSquared(z2)
    val z4A: io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<Q, R> = q.elemProduct(z4, Elem.from(q.a()))
    val z6: io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<Q, R> = q.elemProduct(z4, z2)
    val z6B: io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<Q, R> = q.elemProduct(z6, Elem.from(q.b()))
    when (val tryResult = verifyAffinePointIsOnTheCurveScaled(q, Pair(x, y), z4A, z6B)) {
        is Result.Ok<*, *> -> tryResult.okValue()
        is Result.Err<*, *> -> return Result.Err<Elem<R>, Unspecified>(tryResult.errValue())
    }
    return Result.Ok<Elem<R>, Unspecified>(z2)
}

// Handles the common logic of point-is-on-the-curve checks for both affine and
// Jacobian cases.
//
// When doing the check that the point is on the curve after a computation,
// to avoid fault attacks or mitigate potential bugs, it is better for security
// to use `verifyAffinePointIsOnTheCurve` on the affine coordinates,
// because it provides some protection against faults that occur in the
// computation of the inverse of `z`. See the paper and presentation "Fault
// Attacks on Projective-to-Affine Coordinates Conversion" by Diana Maimuţ,
// Cédric Murdica, David Naccache, Mehdi Tibouchi. That presentation concluded
// simply "Check the validity of the result after conversion to affine
// coordinates." (It seems like a good idea to verify that
// zInv * z == 1 mod q too).
//
// In the case of affine coordinates (x, y), `aScaled` and `bScaled` are
// `a` and `b`, respectively. In the case of Jacobian coordinates (x, y, z),
// the computation and comparison is the same, except `aScaled` and `bScaled`
// are (z**4 * a) and (z**6 * b), respectively. Thus, performance is another
// reason to prefer doing the check on the affine coordinates, as Jacobian
// computation requires 3 extra multiplications and 2 extra squarings.
//
// An example of a fault attack that isn't mitigated by a point-on-the-curve
// check after multiplication is given in "Sign Change Fault Attacks On
// Elliptic Curve Cryptosystems" by Johannes Blömer, Martin Otto, and
// Jean-Pierre Seifert.
internal fun verifyAffinePointIsOnTheCurveScaled(q: Modulus<Q>, tupleArg1: Pair<Elem<R>, Elem<R>>, aScaled: Elem<R>, bScaled: Elem<R>): Result<Unit, Unspecified> {
    val (x, y) = tupleArg1
    val lhs = q.elemSquared(y)
    val rhs = q.elemSquared(x)
    q.addAssign(rhs, aScaled)
    q.elemMul(rhs, x)
    q.addAssign(rhs, bScaled)
    if (!q.elemsAreEqual(lhs, rhs).leak()) {
        return Result.Err<Unit, Unspecified>(Unspecified())
    }
    return Result.Ok<Unit, Unspecified>(Unit)
}

public fun keyPairFromPkcs8(curve: Curve, template: Template, input: Input, cpuFeatures: Features): Result<KeyPair, KeyRejected> {
    val (ecPrivateKey, _) =
        when (val tryResult = unwrapKey(template, Version.V1Only, input)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
        }
    val (privateKey, publicKey) =
        when (
            val tryResult =
                ecPrivateKey.readAll(KeyRejected.invalidEncoding(), { input1 ->
                    // https://tools.ietf.org/html/rfc5915#section-3
                    nested(input1, io.github.kotlinmania.ring.io.der.Tag.Sequence, KeyRejected.invalidEncoding(), { input2: Reader ->
                        keyPairFromPkcs8Inner(template, input2)
                    })
                })
        ) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
        }
    return keyPairFromBytes(curve, privateKey, publicKey, cpuFeatures)
}

internal fun keyPairFromPkcs8Inner(template: Template, input: Reader): Result<Pair<Input, Input>, KeyRejected> {
    val version =
        when (val tryResult = smallNonnegativeInteger(input).mapErr({ param0 -> KeyRejected.invalidEncoding() })) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Pair<Input, Input>, KeyRejected>(tryResult.errValue())
        }
    if (version != 1u.toUByte()) {
        return Result.Err<Pair<Input, Input>, KeyRejected>(KeyRejected.versionNotSupported())
    }
    val privateKey =
        when (val tryResult = expectTagAndGetValue(input, io.github.kotlinmania.ring.io.der.Tag.OctetString).mapErr({ param0 -> KeyRejected.invalidEncoding() })) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Pair<Input, Input>, KeyRejected>(tryResult.errValue())
        }
    // [0] parameters (optional).
    if (input.peek(UByte.from(io.github.kotlinmania.ring.io.der.Tag.ContextSpecificConstructed0))) {
        val actualAlgId =
            when (val tryResult = expectTagAndGetValue(input, io.github.kotlinmania.ring.io.der.Tag.ContextSpecificConstructed0).mapErr({ param0 -> KeyRejected.invalidEncoding() })) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Pair<Input, Input>, KeyRejected>(tryResult.errValue())
            }
        if (actualAlgId.asSliceLessSafe() != template.curveOid().asSliceLessSafe()) {
            return Result.Err<Pair<Input, Input>, KeyRejected>(KeyRejected.wrongAlgorithm())
        }
    }
    // [1] publicKey. The RFC says it is optional, but we require it
    // to be present.
    val publicKey =
        when (val tryResult = nested(input, io.github.kotlinmania.ring.io.der.Tag.ContextSpecificConstructed1, Unspecified(), ::bitStringWithNoUnusedBits).mapErr({ param0 -> KeyRejected.invalidEncoding() })) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Pair<Input, Input>, KeyRejected>(tryResult.errValue())
        }
    return Result.Ok<Pair<Input, Input>, KeyRejected>(Pair(privateKey, publicKey))
}

public fun keyPairFromBytes(curve: Curve, privateKeyBytes: Input, publicKeyBytes: Input, cpuFeatures: Features): Result<KeyPair, KeyRejected> {
    val seed =
        when (val tryResult = Seed.fromBytes(curve, privateKeyBytes, cpuFeatures).mapErr({ param0 -> KeyRejected.invalidComponent() })) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
        }
    val r =
        when (val tryResult = KeyPair.derive(seed, cpuFeatures).mapErr({ param0 -> KeyRejected.unexpectedError() })) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
        }
    if (publicKeyBytes.asSliceLessSafe() != r.publicKey().asRef()) {
        return Result.Err<KeyPair, KeyRejected>(KeyRejected.inconsistentComponents())
    }
    return Result.Ok<KeyPair, KeyRejected>(r)
}
