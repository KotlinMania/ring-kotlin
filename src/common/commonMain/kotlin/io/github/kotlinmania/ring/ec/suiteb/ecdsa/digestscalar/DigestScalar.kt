// port-lint: source ec/suite_b/ecdsa/digest_scalar.rs
package io.github.kotlinmania.ring.ec.suiteb.ecdsa.digestscalar

import io.github.kotlinmania.ring.arithmetic.montgomery.Unencoded
import io.github.kotlinmania.ring.digest.Digest
import io.github.kotlinmania.ring.ec.suiteb.ops.Modulus
import io.github.kotlinmania.ring.ec.suiteb.ops.N
import io.github.kotlinmania.ring.ec.suiteb.ops.Scalar
import io.github.kotlinmania.ring.ec.suiteb.ops.scalarParseBigEndianPartiallyReducedVariableConsttime
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input

// ECDSA Signatures using the P-256 and P-384 curves.

/**
 * Calculate the digest of `msg` using the digest algorithm `digestAlg`. Then
 * convert the digest to a scalar in the range [0, n) as described in
 * NIST's FIPS 186-4 Section 4.2. Note that this is one of the few cases where
 * a `Scalar` is allowed to have the value zero.
 *
 * NIST's FIPS 186-4 4.2 says "When the length of the output of the hash
 * function is greater than N (i.e., the bit length of q), then the leftmost N
 * bits of the hash function output block shall be used in any calculation
 * using the hash function output during the generation or verification of a
 * digital signature."
 *
 * "Leftmost N bits" means "N most significant bits" because we interpret the
 * digest as a bit-endian encoded integer.
 *
 * The NSA guide instead vaguely suggests that we should convert the digest
 * value to an integer and then reduce it mod `n`. However, real-world
 * implementations (e.g. `digestToBn` in OpenSSL and `hashToInt` in Go) do
 * what FIPS 186-4 says to do, not what the NSA guide suggests.
 *
 * Why shifting the value right by at most one bit is sufficient: P-256's `n`
 * has its 256th bit set; i.e. 2**255 < n < 2**256. Once we've truncated the
 * digest to 256 bits and converted it to an integer, it will have a value
 * less than 2**256. If the value is larger than `n` then shifting it one bit
 * right will give a value less than 2**255, which is less than `n`. The
 * analogous argument applies for P-384. However, it does *not* apply in
 * general; for example, it doesn't apply to P-521.
 */
public fun digestScalar(n: Modulus<N>, msg: Digest): Scalar<Unencoded> = digestScalarInner(n, msg.asRef())

// This is a separate function solely so that we can test specific digest
// values like all-zero values and values larger than `n`.
internal fun digestScalarInner(n: Modulus<N>, digest: List<UByte>): Scalar<Unencoded> {
    val len = n.bytesLen()
    val digest1 =
        if (digest.size.toUsize() > len) {
            ((digest).subList(0, len.toIndex()))
        } else {
            digest
        }
    return scalarParseBigEndianPartiallyReducedVariableConsttime(n, Input.from(digest1)).unwrap()
}
