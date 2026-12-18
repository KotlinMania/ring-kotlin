// port-lint: source aead/less_safe_key.rs
package io.github.kotlinmania.ring.aead.lesssafekey

import io.github.kotlinmania.ring.aead.Aad
import io.github.kotlinmania.ring.aead.KeyInner
import io.github.kotlinmania.ring.aead.TAG_LEN
import io.github.kotlinmania.ring.aead.Tag
import io.github.kotlinmania.ring.aead.algorithm.Algorithm
import io.github.kotlinmania.ring.aead.asRef
import io.github.kotlinmania.ring.aead.nonce.Nonce
import io.github.kotlinmania.ring.aead.unboundkey.UnboundKey
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.convert.AsMut
import io.github.kotlinmania.rustlang.core.fmt.DebugStruct
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.iter.traits.collect.Extend
import io.github.kotlinmania.rustlang.core.num.checkedSub
import io.github.kotlinmania.rustlang.core.ops.range.RangeFrom
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.splitAtMut
import io.github.kotlinmania.rustlang.core.toUsize

/**
 * Immutable keys for use in situations where `OpeningKey`/`SealingKey` and
 * `NonceSequence` cannot reasonably be used.
 *
 * Prefer to use `OpeningKey`/`SealingKey` and `NonceSequence` when practical.
 */
public open class LessSafeKey(
    public var inner: KeyInner,
    internal var algorithm: Algorithm,
) {
    public open fun clone(): LessSafeKey = LessSafeKey(inner.clone(), algorithm)

    /**
     * Like [openInPlace](Self.openInPlace), except the authentication tag is
     * passed separately.
     */
    public open fun openInPlaceSeparateTag(nonce: Nonce, aad: Aad<List<UByte>>, tag: Tag, inOut: MutableList<UByte>, ciphertext: RangeFrom<Usize>): Result<MutableList<UByte>, Unspecified> {
        val aad1 = Aad.from(aad.asRef())
        return this.algorithm.openWithin(this.inner, nonce, aad1, tag, inOut, ciphertext, features())
    }

    /**
     * Like [OpeningKey.openInPlace], except it accepts an
     * arbitrary nonce.
     *
     * `nonce` must be unique for every use of the key to open data.
     */
    public open fun openInPlace(nonce: Nonce, aad: Aad<List<UByte>>, inOut: MutableList<UByte>): Result<MutableList<UByte>, Unspecified> = this.openWithin(nonce, aad, inOut, RangeFrom(0u.toUsize()))

    /**
     * Like [OpeningKey.openWithin], except it accepts an
     * arbitrary nonce.
     *
     * `nonce` must be unique for every use of the key to open data.
     */
    public open fun openWithin(nonce: Nonce, aad: Aad<List<UByte>>, inOut: MutableList<UByte>, ciphertextAndTag: RangeFrom<Usize>): Result<MutableList<UByte>, Unspecified> {
        val tagOffset =
            when (
                val tryResult = (
                    inOut.size
                        .toUsize()
                        .checkedSub(TAG_LEN)
                        ?.let { Result.Ok<Usize, Unspecified>(it) } ?: Result.Err<Usize, Unspecified>(Unspecified())
                )
            ) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<MutableList<UByte>, Unspecified>(tryResult.errValue())
            }
        // Split the tag off the end of `inOut`.
        val (inOut1, receivedTag) = inOut.splitAtMut(tagOffset)
        val receivedTag1 =
            when (val tryResult = Tag.tryFrom(receivedTag)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<MutableList<UByte>, Unspecified>(tryResult.errValue())
            }
        val ciphertext = ciphertextAndTag
        return this.openInPlaceSeparateTag(nonce, aad, receivedTag1, inOut1, ciphertext)
    }

    /**
     * Like [SealingKey.sealInPlaceAppendTag], except it
     * accepts an arbitrary nonce.
     *
     * `nonce` must be unique for every use of the key to seal data.
     */
    public open fun <InOut> sealInPlaceAppendTag(nonce: Nonce, aad: Aad<List<UByte>>, inOut: InOut): Result<Unit, Unspecified> where InOut : AsMut<MutableList<UByte>>, InOut : Extend<UByte> = this.sealInPlaceSeparateTag(nonce, aad, inOut.asMut()).map({ tag -> tag.asRef().forEach { inOut.extendOne(it) } })

    /**
     * Like `SealingKey.sealInPlaceSeparateTag()`, except it
     * accepts an arbitrary nonce.
     *
     * `nonce` must be unique for every use of the key to seal data.
     */
    public open fun sealInPlaceSeparateTag(nonce: Nonce, aad: Aad<List<UByte>>, inOut: MutableList<UByte>): Result<Tag, Unspecified> = this.algorithm.seal(this.inner, nonce, Aad.from(aad.asRef()), inOut, features())

    /**
     * The key's AEAD algorithm.
     */
    public open fun algorithm(): Algorithm = this.algorithm

    public open fun fmtDebug(typeName: String, f: StringBuilder): Result<Unit, Error> =
        run {
            DebugStruct(f, typeName).field("algorithm", this.algorithm()).finish()
            Result.Ok<Unit, Error>(Unit)
        }

    public open fun fmt(f: StringBuilder): Result<Unit, Error> = this.fmtDebug("LessSafeKey", f)

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        /**
         * Constructs a `LessSafeKey`.
         */
        public fun new(key: UnboundKey): LessSafeKey = key.intoInner()

        public fun new(algorithm: Algorithm, keyBytes: List<UByte>, cpuFeatures: Features): Result<LessSafeKey, Unspecified> {
            return Result.Ok<LessSafeKey, Unspecified>(
                LessSafeKey(
                    inner =
                        when (val tryResult = algorithm.newKey(keyBytes, cpuFeatures)) {
                            is Result.Ok<*, *> -> tryResult.okValue()
                            is Result.Err<*, *> -> return Result.Err<LessSafeKey, Unspecified>(tryResult.errValue())
                        },
                    algorithm = algorithm,
                ),
            )
        }
    }
}
