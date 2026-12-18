// port-lint: source aead/sealing_key.rs
package io.github.kotlinmania.ring.aead.sealingkey

import io.github.kotlinmania.ring.aead.Aad
import io.github.kotlinmania.ring.aead.BoundKey
import io.github.kotlinmania.ring.aead.NonceSequence
import io.github.kotlinmania.ring.aead.Tag
import io.github.kotlinmania.ring.aead.algorithm.Algorithm
import io.github.kotlinmania.ring.aead.lesssafekey.LessSafeKey
import io.github.kotlinmania.ring.aead.unboundkey.UnboundKey
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.convert.AsMut
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.iter.traits.collect.Extend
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
 * An AEAD key for encrypting and signing ("sealing"), bound to a nonce
 * sequence.
 *
 * Intentionally not `Clone` or `Copy` since cloning would allow duplication
 * of the nonce sequence.
 */
public open class SealingKey<N : NonceSequence>(
    public var key: LessSafeKey,
    public var nonceSequence: N,
) : BoundKey<N, SealingKey<N>> {
    public override fun new(key: UnboundKey, nonceSequence: N): SealingKey<N> = Companion.new<N>(key, nonceSequence)

    public override fun algorithm(): Algorithm = this.key.algorithm()

    public open fun fmt(f: StringBuilder): Result<Unit, Error> = this.key.fmtDebug("SealingKey", f)

    /**
     * Encrypts and signs (“seals”) data in place, appending the tag to the
     * resulting ciphertext.
     *
     * `key.sealInPlaceAppendTag(aad, inOut)` is equivalent to:
     *
     * ```kotlin
     * key.sealInPlaceSeparateTag(aad, inOut.asMut()).map({ tag -> inOut.extend(tag.asRef()) })
     * ```
     */
    public open fun <InOut> sealInPlaceAppendTag(aad: Aad<List<UByte>>, inOut: InOut): Result<Unit, Unspecified> where InOut : AsMut<MutableList<UByte>>, InOut : Extend<UByte> {
        return this.key.sealInPlaceAppendTag(
            when (val tryResult = this.nonceSequence.advance()) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
            },
            aad,
            inOut,
        )
    }

    /**
     * Encrypts and signs (“seals”) data in place.
     *
     * `aad` is the additional authenticated data (AAD), if any. This is
     * authenticated but not encrypted. The type `A` could be a byte slice
     * `[UByte]`, a byte array `[UByte; N]` for some constant `N`, `Vec<UByte>`, etc.
     * If there is no AAD then use `Aad.empty()`.
     *
     * The plaintext is given as the input value of `inOut`. `sealInPlace()`
     * will overwrite the plaintext with the ciphertext and return the tag.
     * For most protocols, the caller must append the tag to the ciphertext.
     * The tag will be `self.algorithm.tagLen()` bytes long.
     */
    public open fun sealInPlaceSeparateTag(aad: Aad<List<UByte>>, inOut: MutableList<UByte>): Result<Tag, Unspecified> {
        return this.key.sealInPlaceSeparateTag(
            when (val tryResult = this.nonceSequence.advance()) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Tag, Unspecified>(tryResult.errValue())
            },
            aad,
            inOut,
        )
    }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        public fun <N : NonceSequence> new(key: UnboundKey, nonceSequence: N): SealingKey<N> = SealingKey(key = key.intoInner(), nonceSequence = nonceSequence)
    }
}
