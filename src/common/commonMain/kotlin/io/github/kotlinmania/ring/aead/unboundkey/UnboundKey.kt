// port-lint: source aead/unbound_key.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.unboundkey

import io.github.kotlinmania.ring.aead.MAX_KEY_LEN
import io.github.kotlinmania.ring.aead.algorithm.Algorithm
import io.github.kotlinmania.ring.aead.lesssafekey.LessSafeKey
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.hkdf.Okm
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.chunksExactMut
import io.github.kotlinmania.rustlang.core.toUsize

// Authenticated Encryption with Associated Data (AEAD).
//
// See [Authenticated encryption: relations among notions and analysis of the
// generic composition paradigm][AEAD] for an introduction to the concept of
// AEADs.
//
// [AEAD]: https://eprint.iacr.org/2000/025.pdf
// [crypto.cipher.Aead]: https://golang.org/pkg/crypto/cipher/#AEAD

/**
 * An AEAD key without a designated role or nonce sequence.
 */
public open class UnboundKey(
    public var inner: LessSafeKey,
) {
    /**
     * The key's AEAD algorithm.
     */
    public open fun algorithm(): Algorithm = this.inner.algorithm()

    public open fun intoInner(): LessSafeKey = this.inner

    public open fun fmt(f: StringBuilder): Result<Unit, Error> = this.inner.fmtDebug("UnboundKey", f)

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        /**
         * Constructs a `UnboundKey`.
         *
         * Fails if `keyBytes.len() != algorithm.keyLen()`.
         */
        public fun new(algorithm: Algorithm, keyBytes: List<UByte>): Result<UnboundKey, Unspecified> {
            return Result.Ok<UnboundKey, Unspecified>(
                UnboundKey(
                    inner =
                        when (val tryResult = LessSafeKey.new(algorithm, keyBytes, features())) {
                            is Result.Ok<*, *> -> tryResult.okValue()
                            is Result.Err<*, *> -> return Result.Err<UnboundKey, Unspecified>(tryResult.errValue())
                        },
                ),
            )
        }

        public fun from(okm: Okm<Algorithm>): UnboundKey {
            val keyBytes = UByteArray(MAX_KEY_LEN.toIndex()) { 0u.toUByte() }
            val keyBytes1 = keyBytes.chunksExactMut((keyBytes.size + 1).toUsize()).intoRemainder().subList(0, okm.len().keyLen().toIndex())
            val algorithm = okm.len()
            okm.fill(keyBytes1).unwrap()
            return UnboundKey(inner = LessSafeKey.new(algorithm, keyBytes1, features()).unwrap())
        }
    }
}
