// port-lint: source rsa/padding.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.rsa.padding

import io.github.kotlinmania.ring.bb.xorAssignAtStart
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.digest.Algorithm
import io.github.kotlinmania.ring.digest.Context
import io.github.kotlinmania.ring.digest.Digest
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.rand.SecureRandom
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.convert.num.tryFrom
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.chunksMut
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.reader.Reader

/**
 * Common features of both RSA padding encoding and RSA padding verification.
 */
public interface Padding {
    public fun digestAlg(): Algorithm
}

public fun encode(encoding: RsaEncoding, mHash: Digest, mOut: MutableList<UByte>, modBits: BitLength<Usize>, rng: SecureRandom): Result<Unit, Unspecified> = encoding.encode(mHash, mOut, modBits, rng)

/**
 * An RSA signature encoding as described in [RFC 3447 Section 8].
 *
 * [RFC 3447 Section 8]: https://tools.ietf.org/html/rfc3447#section-8
 */
public interface RsaEncoding : Padding {
    public fun encode(mHash: Digest, mOut: MutableList<UByte>, modBits: BitLength<Usize>, rng: SecureRandom): Result<Unit, Unspecified>
}

/**
 * Verification of an RSA signature encoding as described in
 * [RFC 3447 Section 8].
 *
 * [RFC 3447 Section 8]: https://tools.ietf.org/html/rfc3447#section-8
 */
public interface Verification : Padding {
    public fun verify(mHash: Digest, m: Reader, modBits: BitLength<Usize>): Result<Unit, Unspecified>
}

// Masks `out` with the output of the mask-generating function MGF1 as
// described in https://tools.ietf.org/html/rfc3447#appendix-B.2.1.
internal fun mgf1(digestAlg: Algorithm, seed: List<UByte>, out: MutableList<UByte>) {
    val digestLen = digestAlg.outputLen()
    // Maximum counter value is the value of (maskLen / digestLen) rounded up.
    for ((i, out1) in out.chunksMut(digestLen).mapIndexed { index, item -> Pair(index.toUsize(), item) }) {
        val ctx = Context.new(digestAlg)
        ctx.update(seed)
        // The counter will always fit in a `UInt` because we reject absurdly
        // long inputs very early.
        ctx.update(
            run {
                val rawBits = UInt.tryFrom(i).unwrap()
                ubyteArrayOf((rawBits shr 24).toUByte(), (rawBits shr 16).toUByte(), (rawBits shr 8).toUByte(), rawBits.toUByte())
            }.asList(),
        )
        val digest = ctx.finish()
        // The last chunk may legitimately be shorter than `digest`, but
        // `digest` will never be shorter than `out`.
        xorAssignAtStart(out1, digest.asRef())
    }
}
