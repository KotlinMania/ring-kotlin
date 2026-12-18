// port-lint: source ec/suite_b/public_key.rs
package io.github.kotlinmania.ring.ec.suiteb.publickey

import io.github.kotlinmania.ring.arithmetic.montgomery.R
import io.github.kotlinmania.ring.ec.suiteb.ops.Elem
import io.github.kotlinmania.ring.ec.suiteb.ops.Modulus
import io.github.kotlinmania.ring.ec.suiteb.ops.PublicKeyOps
import io.github.kotlinmania.ring.ec.suiteb.ops.Q
import io.github.kotlinmania.ring.ec.suiteb.verifyAffinePointIsOnTheCurve
import io.github.kotlinmania.ring.error.intounspecified.fromUnspecified
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.untrusted.input.Input

// Functionality shared by operations on public keys (ECDSA verification and
// ECDH agreement).

/**
 * Parses a public key encoded in uncompressed form. The key is validated
 * using the ECC Partial Public-Key Validation Routine from
 * [NIST SP 800-56A, revision 2] Section 5.6.2.3.3, the NSA's
 * "Suite B Implementer's Guide to NIST SP 800-56A," Appendix B.3, and the
 * NSA's "Suite B Implementer's Guide to FIPS 186-3 (ECDSA)," Appendix A.3.
 *
 * [NIST SP 800-56A, revision 2]:
 *     http://nvlpubs.nist.gov/nistpubs/SpecialPublications/NIST.SP.800-56Ar2.pdf
 */
public fun parseUncompressedPoint(ops: PublicKeyOps, q: Modulus<Q>, input: Input): Result<Pair<Elem<R>, Elem<R>>, Unspecified> {
    // NIST SP 800-56A Step 1: "Verify that Q is not the point at infinity.
    // This can be done by inspection if the point is entered in the standard
    // affine representation." (We do it by inspection since we only accept
    // the affine representation.)
    val (x, y) =
        when (
            val tryResult =
                input.readAll(
                    Unspecified(),
                    closure@{ input1 ->
                        // The encoding must be 4, which is the encoding for "uncompressed".
                        val encoding =
                            when (val tryResult = input1.readByte()) {
                                is Result.Ok<*, *> -> tryResult.okValue()
                                is Result.Err<*, *> -> return@closure Result.Err<Pair<io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<Q, R>, io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<Q, R>>, Unspecified>(fromUnspecified(tryResult.errValue()))
                            }
                        if (encoding != 4u.toUByte()) {
                            return@closure Result.Err<Pair<io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<Q, R>, io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<Q, R>>, Unspecified>(Unspecified())
                        }
                        // NIST SP 800-56A Step 2: "Verify that xQ and yQ are integers in the
                        // interval [0, p-1] in the case that q is an odd prime p[.]"
                        val x =
                            when (val tryResult = ops.elemParse(q, input1)) {
                                is Result.Ok<*, *> -> tryResult.okValue()
                                is Result.Err<*, *> -> return@closure Result.Err<Pair<io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<Q, R>, io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<Q, R>>, Unspecified>(tryResult.errValue())
                            }
                        val y =
                            when (val tryResult = ops.elemParse(q, input1)) {
                                is Result.Ok<*, *> -> tryResult.okValue()
                                is Result.Err<*, *> -> return@closure Result.Err<Pair<io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<Q, R>, io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<Q, R>>, Unspecified>(tryResult.errValue())
                            }
                        Result.Ok<Pair<io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<Q, R>, io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<Q, R>>, Unspecified>(Pair(x, y))
                    },
                )
        ) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Pair<Elem<R>, Elem<R>>, Unspecified>(tryResult.errValue())
        }
    // NIST SP 800-56A Step 3: "If q is an odd prime p, verify that
    // yQ**2 = xQ**3 + axQ + b in GF(p), where the arithmetic is performed
    // modulo p."
    when (val tryResult = verifyAffinePointIsOnTheCurve(q, Pair(x, y))) {
        is Result.Ok<*, *> -> tryResult.okValue()
        is Result.Err<*, *> -> return Result.Err<Pair<Elem<R>, Elem<R>>, Unspecified>(tryResult.errValue())
    }
    // NIST SP 800-56A Note: "Since its order is not verified, there is no
    // check that the public key is in the correct EC subgroup."
    //
    // NSA Suite B Implementer's Guide Note: "ECC Full Public-Key Validation
    // includes an additional check to ensure that the point has the correct
    // order. This check is not necessary for curves having prime order (and
    // cofactor h = 1), such as P-256 and P-384."
    return Result.Ok<Pair<Elem<R>, Elem<R>>, Unspecified>(Pair(x, y))
}
