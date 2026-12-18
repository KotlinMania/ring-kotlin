// port-lint: source ec/suite_b/ecdh.rs
package io.github.kotlinmania.ring.ec.suiteb.ecdh

import io.github.kotlinmania.ring.agreement.Algorithm
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.ec.keys.Seed
import io.github.kotlinmania.ring.ec.suiteb.curve.P256
import io.github.kotlinmania.ring.ec.suiteb.curve.P384
import io.github.kotlinmania.ring.ec.suiteb.ops.PrivateKeyOps
import io.github.kotlinmania.ring.ec.suiteb.ops.PublicKeyOps
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.PRIVATE_KEY_OPS
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.PUBLIC_KEY_OPS
import io.github.kotlinmania.ring.ec.suiteb.privatekey.bigEndianAffineFromJacobian
import io.github.kotlinmania.ring.ec.suiteb.privatekey.privateKeyAsScalar
import io.github.kotlinmania.ring.ec.suiteb.publickey.parseUncompressedPoint
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.untrusted.input.Input

// ECDH key agreement using the P-256 and P-384 curves.
//
// A key agreement algorithm.

/**
 * ECDH using the NSA Suite B
 * P-256 (secp256r1)
 * curve.
 *
 * Public keys are encoding in uncompressed form using the
 * Octet-String-to-Elliptic-Curve-Point algorithm in
 * [SEC 1: Elliptic Curve Cryptography, Version 2.0]. Public keys are
 * validated during key agreement according to
 * [NIST Special Publication 800-56A, revision 2] and Appendix B.3 of
 * the NSA's [Suite B Implementer's Guide to NIST SP 800-56A].
 *
 * [SEC 1: Elliptic Curve Cryptography, Version 2.0]:
 *     http://www.secg.org/sec1-v2.pdf
 * [NIST Special Publication 800-56A, revision 2]:
 *     http://nvlpubs.nist.gov/nistpubs/SpecialPublications/NIST.SP.800-56Ar2.pdf
 * [Suite B Implementer's Guide to NIST SP 800-56A]:
 *     https://github.com/briansmith/ring/blob/main/doc/ecdh.pdf
 */
public val ECDH_P256: Algorithm = Algorithm(curve = P256, ecdh = ::p256Ecdh)

internal fun p256Ecdh(out: MutableList<UByte>, myPrivateKey: Seed, peerPublicKey: Input, cpu: Features): Result<Unit, Unspecified> = ecdh(PRIVATE_KEY_OPS, PUBLIC_KEY_OPS, out, myPrivateKey, peerPublicKey, cpu)

/**
 * ECDH using the NSA Suite B
 * P-384 (secp384r1)
 * curve.
 *
 * Public keys are encoding in uncompressed form using the
 * Octet-String-to-Elliptic-Curve-Point algorithm in
 * [SEC 1: Elliptic Curve Cryptography, Version 2.0]. Public keys are
 * validated during key agreement according to
 * [NIST Special Publication 800-56A, revision 2] and Appendix B.3 of
 * the NSA's [Suite B Implementer's Guide to NIST SP 800-56A].
 *
 * [SEC 1: Elliptic Curve Cryptography, Version 2.0]:
 *     http://www.secg.org/sec1-v2.pdf
 * [NIST Special Publication 800-56A, revision 2]:
 *     http://nvlpubs.nist.gov/nistpubs/SpecialPublications/NIST.SP.800-56Ar2.pdf
 * [Suite B Implementer's Guide to NIST SP 800-56A]:
 *     https://github.com/briansmith/ring/blob/main/doc/ecdh.pdf
 */
public val ECDH_P384: Algorithm = Algorithm(curve = P384, ecdh = ::p384Ecdh)

internal fun p384Ecdh(out: MutableList<UByte>, myPrivateKey: Seed, peerPublicKey: Input, cpu: Features): Result<Unit, Unspecified> = ecdh(io.github.kotlinmania.ring.ec.suiteb.ops.p384.PRIVATE_KEY_OPS, io.github.kotlinmania.ring.ec.suiteb.ops.p384.PUBLIC_KEY_OPS, out, myPrivateKey, peerPublicKey, cpu)

internal fun ecdh(privateKeyOps: PrivateKeyOps, publicKeyOps: PublicKeyOps, out: MutableList<UByte>, myPrivateKey: Seed, peerPublicKey: Input, cpu: Features): Result<Unit, Unspecified> {
    // The NIST SP 800-56Ar2 steps are from section 5.7.1.2 Elliptic Curve
    // Cryptography Cofactor Diffie-Hellman (ECC CDH) Primitive.
    //
    // The "NSA Guide" steps are from section 3.1 of the NSA guide, "Ephemeral
    // Unified Model."
    val q = publicKeyOps.common.elemModulus(cpu)
    // NSA Guide Step 1 is handled separately.
    // NIST SP 800-56Ar2 5.6.2.2.2.
    // NSA Guide Step 2.
    //
    // `parseUncompressedPoint` verifies that the point is not at infinity
    // and that it is on the curve, using the Partial Public-Key Validation
    // Routine.
    val peerPublicKey1 =
        when (val tryResult = parseUncompressedPoint(publicKeyOps, q, peerPublicKey)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
        }
    // NIST SP 800-56Ar2 Step 1.
    // NSA Guide Step 3 (except point at infinity check).
    //
    // Note that the cofactor (h) is one since we only support prime-order
    // curves, so we can safely ignore the cofactor.
    //
    // It is impossible for the result to be the point at infinity because our
    // private key is in the range [1, n) and the curve has prime order and
    // `parseUncompressedPoint` verified that the peer public key is on the
    // curve and not at infinity. However, since the standards require the
    // check, we do it using `assert`.
    //
    // NIST SP 800-56Ar2 defines "Destroy" thusly: "In this Recommendation, to
    // destroy is an action applied to a key or a piece of secret data. After
    // a key or a piece of secret data is destroyed, no information about its
    // value can be recovered." We interpret "destroy" somewhat liberally: we
    // assume that since we throw away the values to be destroyed, no
    // information about their values can be recovered. This doesn't meet the
    // NSA guide's explicit requirement to "zeroize" them though.
    // Note: this only needs common scalar ops
    val n = privateKeyOps.common.scalarModulus(cpu)
    val myPrivateKey1 = privateKeyAsScalar(n, myPrivateKey)
    val product = privateKeyOps.pointMul(myPrivateKey1, peerPublicKey1, cpu)
    // NIST SP 800-56Ar2 Steps 2, 3, 4, and 5.
    // NSA Guide Steps 3 (point at infinity check) and 4.
    //
    // Again, we have a pretty liberal interpretation of the NIST's spec's
    // "Destroy" that doesn't meet the NSA requirement to "zeroize."
    // `bigEndianAffineFromJacobian` verifies that the result is not at
    // infinity and also does an extra check to verify that the point is on
    // the curve.
    return bigEndianAffineFromJacobian(privateKeyOps, q, out, null, product)
    // NSA Guide Step 5 & 6 are deferred to the caller. Again, we have a
    // pretty liberal interpretation of the NIST's spec's "Destroy" that
    // doesn't meet the NSA requirement to "zeroize."
}
