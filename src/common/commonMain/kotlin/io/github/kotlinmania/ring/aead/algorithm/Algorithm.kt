// port-lint: source aead/algorithm.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.algorithm

import io.github.kotlinmania.ring.aead.Aad
import io.github.kotlinmania.ring.aead.KeyInner
import io.github.kotlinmania.ring.aead.TAG_LEN
import io.github.kotlinmania.ring.aead.Tag
import io.github.kotlinmania.ring.aead.aes.AES_128_KEY_LEN
import io.github.kotlinmania.ring.aead.aes.AES_256_KEY_LEN
import io.github.kotlinmania.ring.aead.aes.KeyBytes
import io.github.kotlinmania.ring.aead.aesgcm.Key
import io.github.kotlinmania.ring.aead.aesgcm.open
import io.github.kotlinmania.ring.aead.aesgcm.seal
import io.github.kotlinmania.ring.aead.chacha20poly1305.KEY_LEN
import io.github.kotlinmania.ring.aead.nonce.NONCE_LEN
import io.github.kotlinmania.ring.aead.nonce.Nonce
import io.github.kotlinmania.ring.aead.overlapping.base.IndexError
import io.github.kotlinmania.ring.aead.overlapping.base.Overlapping
import io.github.kotlinmania.ring.bb.verifySlicesAreEqual
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.error.erase
import io.github.kotlinmania.ring.error.inputtoolong.InputTooLongError
import io.github.kotlinmania.ring.error.intounspecified.fromUnspecified
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.hkdf.KeyType
import io.github.kotlinmania.rustlang.core.Isize
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.array.TryFromSliceError
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.ops.range.RangeFrom
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toIsize
import io.github.kotlinmania.rustlang.core.toUsize

public fun interface AlgorithmInitCallback {
    public operator fun invoke(key: List<UByte>, cpuFeatures: Features): Result<KeyInner, Unspecified>
}

public fun interface AlgorithmSealCallback {
    public operator fun invoke(key: KeyInner, nonce: Nonce, aad: Aad<List<UByte>>, inOut: MutableList<UByte>, cpuFeatures: Features): Result<Tag, Unspecified>
}

public fun interface AlgorithmOpenCallback {
    public operator fun invoke(key: KeyInner, nonce: Nonce, aad: Aad<List<UByte>>, inOut: MutableList<UByte>, src: RangeFrom<Usize>, cpuFeatures: Features): Result<Tag, Unspecified>
}

/**
 * An AEAD Algorithm.
 */
public open class Algorithm(
    public var init: AlgorithmInitCallback,
    internal var seal: AlgorithmSealCallback,
    public var open: AlgorithmOpenCallback,
    internal var keyLen: Usize,
    public var id: AlgorithmID,
) : KeyType {
    public override fun len(): Usize = this.keyLen()

    /**
     * The length of the key.
     */
    public open fun keyLen(): Usize = this.keyLen

    /**
     * The length of a tag.
     *
     * See also `MAX_TAG_LEN`.
     */
    public open fun tagLen(): Usize = TAG_LEN

    /**
     * The length of the nonces.
     */
    public open fun nonceLen(): Usize = NONCE_LEN

    public open fun newKey(keyBytes: List<UByte>, cpuFeatures: Features): Result<KeyInner, Unspecified> = (this.init)(keyBytes, cpuFeatures)

    public open fun openWithin(key: KeyInner, nonce: Nonce, aad: Aad<List<UByte>>, receivedTag: Tag, inOut: MutableList<UByte>, src: RangeFrom<Usize>, cpuFeatures: Features): Result<MutableList<UByte>, Unspecified> {
        val ciphertextLen =
            (
                when (
                    val tryResult = (
                        run {
                            val rRecv = inOut
                            val rStart = src.clone().start
                            if (rStart <= rRecv.size.toUsize()) rRecv.subList(rStart.toIndex(), rRecv.size) else null
                        }?.let { Result.Ok<List<UByte>, Unspecified>(it) } ?: Result.Err<List<UByte>, Unspecified>(Unspecified())
                    )
                ) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<MutableList<UByte>, Unspecified>(tryResult.errValue())
                }
            ).size.toUsize()
        val tupleStructVal =
            when (val tryResult = (this.open)(key, nonce, aad, inOut, src, cpuFeatures)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<MutableList<UByte>, Unspecified>(tryResult.errValue())
            }
        val calculatedTag = tupleStructVal.value
        if (verifySlicesAreEqual(calculatedTag.asList(), receivedTag.asRef()).isErr()) {
            // Zero out the plaintext so that it isn't accidentally leaked or used
            // after verification fails. It would be safest if we could check the
            // tag before decrypting, but some `open` implementations interleave
            // authentication with decryption for performance.
            for (idx in ((inOut).subList(0, ciphertextLen.toIndex())).indices) {
                ((inOut).subList(0, ciphertextLen.toIndex()))[idx] = 0u.toUByte()
            }
            return Result.Err<MutableList<UByte>, Unspecified>(Unspecified())
        }
        // `ciphertextLen` is also the plaintext length.
        return Result.Ok<MutableList<UByte>, Unspecified>(inOut.subList(0, ciphertextLen.toIndex()))
    }

    public open fun seal(key: KeyInner, nonce: Nonce, aad: Aad<List<UByte>>, inOut: MutableList<UByte>, cpuFeatures: Features): Result<Tag, Unspecified> = (this.seal)(key, nonce, aad, inOut, cpuFeatures)

    public open fun fmt(f: StringBuilder): Result<Unit, Error> =
        run {
            f.append((this.id).toString())
            Result.Ok<Unit, Error>(Unit)
        }

    public open fun eq(other: Algorithm): Boolean = this.id == other.id

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    override fun equals(other: Any?): Boolean =
        when (other) {
            is Algorithm -> this.eq(other)
            else -> false
        }

    public companion object
}

public sealed class AlgorithmID {
    public data object Aes128Gcm : AlgorithmID()
    public data object Aes256Gcm : AlgorithmID()
    public data object Chacha20Poly1305 : AlgorithmID()

    public fun rustEquals(other: AlgorithmID): Boolean = this == other

    private fun kmDiscriminant(): Int =
        when (this) {
            Aes128Gcm -> 0
            Aes256Gcm -> 1
            Chacha20Poly1305 -> 2
        }

    public fun toByte(): Byte = kmDiscriminant().toByte()

    public fun toUByte(): UByte = kmDiscriminant().toUByte()

    public fun toShort(): Short = kmDiscriminant().toShort()

    public fun toUShort(): UShort = kmDiscriminant().toUShort()

    public fun toInt(): Int = kmDiscriminant()

    public fun toUInt(): UInt = kmDiscriminant().toUInt()

    public fun toLong(): Long = kmDiscriminant().toLong()

    public fun toULong(): ULong = kmDiscriminant().toULong()

    public fun toIsize(): Isize = kmDiscriminant().toIsize()

    public fun toUsize(): Usize = kmDiscriminant().toUsize()

    final override fun toString(): String =
        when (this) {
            Aes128Gcm -> "AES_128_GCM"
            Aes256Gcm -> "AES_256_GCM"
            Chacha20Poly1305 -> "CHACHA20_POLY1305"
        }
}

/**
 * AES-128 in GCM mode with 128-bit tags and 96 bit nonces.
 */
public val AES_128_GCM: Algorithm = Algorithm(keyLen = AES_128_KEY_LEN, init = ::aesGcmInit128, seal = ::aesGcmSeal, open = ::aesGcmOpen, id = AlgorithmID.Aes128Gcm)

/**
 * AES-256 in GCM mode with 128-bit tags and 96 bit nonces.
 */
public val AES_256_GCM: Algorithm = Algorithm(keyLen = AES_256_KEY_LEN, init = ::aesGcmInit256, seal = ::aesGcmSeal, open = ::aesGcmOpen, id = AlgorithmID.Aes256Gcm)

internal fun aesGcmInit128(key: List<UByte>, cpuFeatures: Features): Result<KeyInner, Unspecified> {
    val key1 =
        when (
            val tryResult =
                run {
                    val slice = key
                    if (slice.size == 16) Result.Ok<UByteArray, TryFromSliceError>(slice.toUByteArray()) else Result.Err<UByteArray, TryFromSliceError>(TryFromSliceError(Unit))
                }.mapErr({ Unspecified() })
        ) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<KeyInner, Unspecified>(tryResult.errValue())
        }
    return Result.Ok<KeyInner, Unspecified>(
        KeyInner.AesGcm(
            when (val tryResult = Key.new(KeyBytes.Aes128(key1), cpuFeatures)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<KeyInner, Unspecified>(tryResult.errValue())
            },
        ),
    )
}

internal fun aesGcmInit256(key: List<UByte>, cpuFeatures: Features): Result<KeyInner, Unspecified> {
    val key1 =
        when (
            val tryResult =
                run {
                    val slice = key
                    if (slice.size == 32) Result.Ok<UByteArray, TryFromSliceError>(slice.toUByteArray()) else Result.Err<UByteArray, TryFromSliceError>(TryFromSliceError(Unit))
                }.mapErr({ Unspecified() })
        ) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<KeyInner, Unspecified>(tryResult.errValue())
        }
    return Result.Ok<KeyInner, Unspecified>(
        KeyInner.AesGcm(
            when (val tryResult = Key.new(KeyBytes.Aes256(key1), cpuFeatures)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<KeyInner, Unspecified>(tryResult.errValue())
            },
        ),
    )
}

internal fun aesGcmSeal(key: KeyInner, nonce: Nonce, aad: Aad<List<UByte>>, inOut: MutableList<UByte>, cpuFeatures: Features): Result<Tag, Unspecified> {
    val key2 =
        when (key) {
            is KeyInner.AesGcm -> {
                val (key1) = key
                key1
            }
            else -> error("unreachable")
        }
    return seal(key2, nonce, aad, inOut)
}

public fun aesGcmOpen(key: KeyInner, nonce: Nonce, aad: Aad<List<UByte>>, inOut: MutableList<UByte>, src: RangeFrom<Usize>, cpuFeatures: Features): Result<Tag, Unspecified> {
    val key2 =
        when (key) {
            is KeyInner.AesGcm -> {
                val (key1) = key
                key1
            }
            else -> error("unreachable")
        }
    return open(key2, nonce, aad, inOut, src)
}

/**
 * ChaCha20-Poly1305 as described in [RFC 8439].
 *
 * The keys are 256 bits long and the nonces are 96 bits long.
 *
 * [RFC 8439]: https://tools.ietf.org/html/rfc8439
 */
public val CHACHA20_POLY1305: Algorithm = Algorithm(keyLen = KEY_LEN, init = ::chacha20Poly1305Init, seal = ::chacha20Poly1305Seal, open = ::chacha20Poly1305Open, id = AlgorithmID.Chacha20Poly1305)

/**
 * Copies |key| into |ctxBuf|.
 */
internal fun chacha20Poly1305Init(key: List<UByte>, cpuFeatures: Features): Result<KeyInner, Unspecified> {
    val key1: UByteArray =
        when (
            val tryResult =
                run {
                    val slice = key
                    if (slice.size == KEY_LEN.toIndex()) Result.Ok<UByteArray, TryFromSliceError>(slice.toUByteArray()) else Result.Err<UByteArray, TryFromSliceError>(TryFromSliceError(Unit))
                }
        ) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<KeyInner, Unspecified>(fromUnspecified(tryResult.errValue()))
        }
    return Result.Ok<KeyInner, Unspecified>(
        KeyInner.ChaCha20Poly1305(
            io.github.kotlinmania.ring.aead.chacha20poly1305.Key
                .new(key1),
        ),
    )
}

internal fun chacha20Poly1305Seal(key: KeyInner, nonce: Nonce, aad: Aad<List<UByte>>, inOut: MutableList<UByte>, cpuFeatures: Features): Result<Tag, Unspecified> {
    val key2 =
        when (key) {
            is KeyInner.ChaCha20Poly1305 -> {
                val (key1) = key
                key1
            }
            else -> error("unreachable")
        }
    return io.github.kotlinmania.ring.aead.chacha20poly1305
        .seal(key2, nonce, aad, inOut, cpuFeatures)
        .mapErr({ erase<InputTooLongError<Usize>>(it) })
}

internal fun chacha20Poly1305Open(key: KeyInner, nonce: Nonce, aad: Aad<List<UByte>>, inOut: MutableList<UByte>, src: RangeFrom<Usize>, cpuFeatures: Features): Result<Tag, Unspecified> {
    val key2 =
        when (key) {
            is KeyInner.ChaCha20Poly1305 -> {
                val (key1) = key
                key1
            }
            else -> error("unreachable")
        }
    val inOut1 =
        when (val tryResult = Overlapping.new(inOut, src).mapErr({ erase<IndexError>(it) })) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Tag, Unspecified>(tryResult.errValue())
        }
    return io.github.kotlinmania.ring.aead.chacha20poly1305
        .open(key2, nonce, aad, inOut1, cpuFeatures)
        .mapErr({ erase<InputTooLongError<Usize>>(it) })
}
