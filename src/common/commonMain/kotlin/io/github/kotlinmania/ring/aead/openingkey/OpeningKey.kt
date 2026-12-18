// port-lint: source aead/opening_key.rs
package io.github.kotlinmania.ring.aead.openingkey

import io.github.kotlinmania.ring.aead.Aad
import io.github.kotlinmania.ring.aead.BoundKey
import io.github.kotlinmania.ring.aead.NonceSequence
import io.github.kotlinmania.ring.aead.algorithm.Algorithm
import io.github.kotlinmania.ring.aead.lesssafekey.LessSafeKey
import io.github.kotlinmania.ring.aead.unboundkey.UnboundKey
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.ops.range.RangeFrom
import io.github.kotlinmania.rustlang.core.result.Result

// Authenticated Encryption with Associated Data (AEAD).
//
// See [Authenticated encryption: relations among notions and analysis of the
// generic composition paradigm][AEAD] for an introduction to the concept of
// AEADs.
//
// [AEAD]: https://eprint.iacr.org/2000/025.pdf
// [crypto.cipher.Aead]: https://golang.org/pkg/crypto/cipher/#AEAD

/**
 * An AEAD key for authenticating and decrypting ("opening"), bound to a nonce
 * sequence.
 *
 * Intentionally not `Clone` or `Copy` since cloning would allow duplication
 * of the nonce sequence.
 */
public open class OpeningKey<N : NonceSequence>(
    public var key: LessSafeKey,
    public var nonceSequence: N,
) : BoundKey<N, OpeningKey<N>> {
    public override fun new(key: UnboundKey, nonceSequence: N): OpeningKey<N> = Companion.new<N>(key, nonceSequence)

    public override fun algorithm(): Algorithm = this.key.algorithm()

    public open fun fmt(f: StringBuilder): Result<Unit, Error> = this.key.fmtDebug("OpeningKey", f)

    /**
     * Authenticates and decrypts (“opens”) data in place.
     *
     * `aad` is the additional authenticated data (AAD), if any.
     *
     * On input, `inOut` must be the ciphertext followed by the tag. When
     * `openInPlace()` returns `Ok(plaintext)`, the input ciphertext
     * has been overwritten by the plaintext; `plaintext` will refer to the
     * plaintext without the tag.
     *
     * When `openInPlace()` returns `Err(..)`, `inOut` may have been
     * overwritten in an unspecified way.
     */
    public open fun openInPlace(aad: Aad<List<UByte>>, inOut: MutableList<UByte>): Result<MutableList<UByte>, Unspecified> {
        return this.key.openInPlace(
            when (val tryResult = this.nonceSequence.advance()) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<MutableList<UByte>, Unspecified>(tryResult.errValue())
            },
            aad,
            inOut,
        )
    }

    /**
     * Authenticates and decrypts (“opens”) data in place, with a shift.
     *
     * `aad` is the additional authenticated data (AAD), if any.
     *
     * On input, `inOut[ciphertextAndTag]` must be the ciphertext followed
     * by the tag. When `openWithin()` returns `Ok(plaintext)`, the plaintext
     * will be at `inOut[0 .. plaintext.len()]`. In other words, the following
     * two code fragments are equivalent for valid values of
     * `ciphertextAndTag`, except `openWithin` will often be more efficient:
     *
     * ```kotlin
     * import io.github.kotlinmania.rustlang.core.result.Result
     *
     * val plaintext = when (val tryResult = key.openWithin(aad, inOut, cipertextAndTag)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
     * return Result.Ok(Unit)
     * ```
     *
     * ```kotlin
     * import io.github.kotlinmania.rustlang.core.result.Result
     *
     * val ciphertextAndTagLen = inOut[ciphertextAndTag].len()
     * inOut.copyWithin(ciphertextAndTag, 0)
     * val plaintext = when (val tryResult = key.openInPlace(aad, inOut[0 until ciphertextAndTagLen.toIndex()])) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
     * return Result.Ok(Unit)
     * ```
     *
     * Similarly, `key.openWithin(aad, inOut, 0 ..)` is equivalent to
     * `key.openInPlace(aad, inOut)`.
     *
     *  When `openInPlace()` returns `Err(..)`, `inOut` may have been
     * overwritten in an unspecified way.
     *
     * The shifting feature is useful in the case where multiple packets are
     * being reassembled in place. Consider this example where the peer has
     * sent the message “Split stream reassembled in place” split into
     * three sealed packets:
     *
     * ```kotlin
     * Packet 1 Packet 2 Packet 3
     * Input: [Header][Ciphertext][Tag][Header][Ciphertext][Tag][Header][Ciphertext][Tag]
     * | + - - - - - - - - - - - - - - + |
     * + - - - - - - + + - - - - - + + - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - +
     * v v v
     * Output: [Plaintext][Plaintext][Plaintext]
     *        “Split stream reassembled in place”
     * ```
     *
     * This reassembly can be accomplished with three calls to `openWithin()`.
     */
    public open fun openWithin(aad: Aad<List<UByte>>, inOut: MutableList<UByte>, ciphertextAndTag: RangeFrom<Usize>): Result<MutableList<UByte>, Unspecified> {
        return this.key.openWithin(
            when (val tryResult = this.nonceSequence.advance()) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<MutableList<UByte>, Unspecified>(tryResult.errValue())
            },
            aad,
            inOut,
            ciphertextAndTag,
        )
    }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        public fun <N : NonceSequence> new(key: UnboundKey, nonceSequence: N): OpeningKey<N> = OpeningKey(key = key.intoInner(), nonceSequence = nonceSequence)
    }
}
