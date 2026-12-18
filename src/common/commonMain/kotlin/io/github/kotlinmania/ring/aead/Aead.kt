// port-lint: source aead.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead

import io.github.kotlinmania.ring.aead.aesgcm.Key
import io.github.kotlinmania.ring.aead.algorithm.Algorithm
import io.github.kotlinmania.ring.aead.nonce.Nonce
import io.github.kotlinmania.ring.aead.unboundkey.UnboundKey
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.polyfill.u64FromUsize
import io.github.kotlinmania.ring.polyfill.usizeFromU64Saturated
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.array.TryFromSliceError
import io.github.kotlinmania.rustlang.core.convert.AsRef
import io.github.kotlinmania.rustlang.core.fmt.DebugTuple
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.result.Result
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
 * A sequences of unique nonces.
 *
 * A given `NonceSequence` must never return the same `Nonce` twice from
 * `advance()`.
 *
 * A simple counter is a reasonable (but probably not ideal) `NonceSequence`.
 *
 * Intentionally not `Clone` or `Copy` since cloning would allow duplication
 * of the sequence.
 */
public interface NonceSequence {
    /**
     * Returns the next nonce in the sequence.
     *
     * This may fail if "too many" nonces have been requested, where how many
     * is too many is up to the implementation of `NonceSequence`. An
     * implementation may that enforce a maximum number of records are
     * sent/received under a key this way. Once `advance()` fails, it must
     * fail for all subsequent calls.
     */
    public fun advance(): Result<Nonce, Unspecified>
}

/**
 * An AEAD key bound to a nonce sequence.
 */
public interface BoundKey<N : NonceSequence, T> {
    /**
     * Constructs a new key from the given `UnboundKey` and `NonceSequence`.
     */
    public fun new(key: UnboundKey, nonceSequence: N): T

    /**
     * The key's AEAD algorithm.
     */
    public fun algorithm(): Algorithm
}

/**
 * The additionally authenticated data (AAD) for an opening or sealing
 * operation. This data is authenticated but is **not** encrypted.
 *
 * The type `A` could be a byte slice `[UByte]`, a byte array `[UByte; N]`
 * for some constant `N`, `Vec<UByte>`, etc.
 */
public open class Aad<A>(
    public var value: A,
) {
    public var field0: A
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Aad<A> = Aad(value)

    public open fun fmt(f: StringBuilder): Result<Unit, Error> =
        run {
            DebugTuple(f, "Aad").field(this.value).finish()
            Result.Ok<Unit, Error>(Unit)
        }

    public open fun eq(other: Aad<A>): Boolean = (this.value == other.value)

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    @Suppress("UNCHECKED_CAST")
    override fun equals(other: Any?): Boolean =
        when (other) {
            is Aad<*> -> this.eq(other as Aad<A>)
            else -> false
        }

    public companion object {
        /**
         * Construct the `Aad` from the given bytes.
         */
        public fun from(aad: List<UByte>): Aad<List<UByte>> = Aad(aad)
    }
}

public fun Aad<List<UByte>>.asRef(): List<UByte> = this.value

/**
 * Construct an empty `Aad`.
 */
public fun Aad.Companion.empty(): Aad<List<UByte>> = Aad.from(listOf())

public sealed class KeyInner {
    public data class AesGcm(
        public var value: Key,
    ) : KeyInner()
    public data class ChaCha20Poly1305(
        public var value: io.github.kotlinmania.ring.aead.chacha20poly1305.Key,
    ) : KeyInner()

    public open fun clone(): KeyInner =
        when (this) {
            is AesGcm -> AesGcm(this.value.clone())
            is ChaCha20Poly1305 -> ChaCha20Poly1305(this.value.clone())
        }
}

internal fun maxInputLen(blockLen: Usize, overheadBlocksPerNonce: Usize): Usize {
    // Each of our AEADs use a 32-bit block counter so the maximum is the
    // largest input that will not overflow the counter.
    return usizeFromU64Saturated(((1uL shl 32) - u64FromUsize(overheadBlocksPerNonce)) * u64FromUsize(blockLen))
}

/**
 * A possibly valid authentication tag.
 */
public open class Tag(
    public var value: UByteArray,
) : AsRef<List<UByte>> {
    public var field0: UByteArray
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Tag = Tag(value.copyOf())

    public override fun asRef(): List<UByte> = this.value.asList()

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Tag> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Tag",
                    fields =
                        listOf(
                            FieldSpec("value", ((TAG_LEN).toLong() * (PrimitiveLayouts.U8).strideBytes), 1L),
                        ),
                    repr = ReprKind.C,
                ),
                { addr ->
                    Tag(
                        (PrimitiveArrayLayouts.uByteArray(TAG_LEN.toIndex())).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uByteArray(TAG_LEN.toIndex())).writeNative(addr, value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Tag> = TYPE_LAYOUT

        public fun tryFrom(value: List<UByte>): Result<Tag, Unspecified> {
            val rawTag: UByteArray =
                when (
                    val tryResult =
                        run {
                            val slice = value
                            if (slice.size == TAG_LEN.toIndex()) Result.Ok<UByteArray, TryFromSliceError>(slice.toUByteArray()) else Result.Err<UByteArray, TryFromSliceError>(TryFromSliceError(Unit))
                        }.mapErr({ Unspecified() })
                ) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Tag, Unspecified>(tryResult.errValue())
                }
            return Result.Ok<Tag, Unspecified>(Tag.from(rawTag))
        }

        public fun from(value: UByteArray): Tag = Tag(value)
    }
}

public val MAX_KEY_LEN: Usize = 32u.toUsize()

// All the AEADs we support use 128-bit tags.
public val TAG_LEN: Usize = 16u.toUsize()

/**
 * The maximum length of a tag for the algorithms in this module.
 */
public val MAX_TAG_LEN: Usize = TAG_LEN
