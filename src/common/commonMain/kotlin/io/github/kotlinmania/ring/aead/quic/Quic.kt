// port-lint: source aead/quic.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.quic

import io.github.kotlinmania.ring.aead.MAX_KEY_LEN
import io.github.kotlinmania.ring.aead.TAG_LEN
import io.github.kotlinmania.ring.aead.aes.Key
import io.github.kotlinmania.ring.aead.aes.KeyBytes
import io.github.kotlinmania.ring.aead.chacha.KEY_LEN
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.hkdf.KeyType
import io.github.kotlinmania.ring.hkdf.Okm
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

// QUIC Header Protection.
//
// See draft-ietf-quic-tls.

public fun interface FnCallback {
    public operator fun invoke(key: List<UByte>, cpuFeatures: Features): Result<KeyInner, Unspecified>
}

public fun interface FnCallback1 {
    public operator fun invoke(key: KeyInner, sample: Sample): UByteArray
}

/**
 * A key for generating QUIC Header Protection masks.
 */
public open class HeaderProtectionKey(
    public var inner: KeyInner,
    internal var algorithm: Algorithm,
) {
    /**
     * Generate a new QUIC Header Protection mask.
     *
     * `sample` must be exactly `self.algorithm().sampleLen()` bytes long.
     */
    public open fun newMask(sample: List<UByte>): Result<UByteArray, Unspecified> {
        val sample1 =
            when (val tryResult = UByteArray.tryFrom(sample)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<UByteArray, Unspecified>(tryResult.errValue())
            }
        val out = (this.algorithm.newMask)(this.inner, sample1)
        return Result.Ok<UByteArray, Unspecified>(out)
    }

    /**
     * The key's algorithm.
     */
    public open fun algorithm(): Algorithm = this.algorithm

    public companion object {
        public fun from(okm: Okm<Algorithm>): HeaderProtectionKey {
            val keyBytes = MutableList(MAX_KEY_LEN) { 0u.toUByte() }
            val algorithm = okm.len()
            val keyBytes1 = keyBytes.subList(0, algorithm.keyLen())
            okm.fill(keyBytes1).unwrap()
            return HeaderProtectionKey.new(algorithm, keyBytes1).unwrap()
        }

        /**
         * Create a new header protection key.
         *
         * `keyBytes` must be exactly `algorithm.keyLen` bytes long.
         */
        public fun new(algorithm: Algorithm, keyBytes: List<UByte>): Result<HeaderProtectionKey, Unspecified> {
            return Result.Ok<HeaderProtectionKey, Unspecified>(
                HeaderProtectionKey(
                    inner =
                        when (val tryResult = (algorithm.init)(keyBytes, features())) {
                            is Result.Ok<*, *> -> tryResult.okValue()
                            is Result.Err<*, *> -> return Result.Err<HeaderProtectionKey, Unspecified>(tryResult.errValue())
                        },
                    algorithm = algorithm,
                ),
            )
        }
    }
}

public sealed class KeyInner {
    public data class Aes(
        public var value: Key,
    ) : KeyInner()
    public data class ChaCha20(
        public var value: io.github.kotlinmania.ring.aead.chacha.Key,
    ) : KeyInner()
}

public val SAMPLE_LEN: Int = TAG_LEN

/**
 * QUIC sample for new key masks
 */
public typealias Sample = UByteArray

/**
 * A QUIC Header Protection Algorithm.
 */
public open class Algorithm(
    public var init: FnCallback,
    public var newMask: FnCallback1,
    internal var keyLen: Int,
    public var id: AlgorithmID,
) : KeyType {
    public override fun len(): Int = this.keyLen()

    /**
     * The length of the key.
     */
    public open fun keyLen(): Int = this.keyLen

    /**
     * The required sample length.
     */
    public open fun sampleLen(): Int = SAMPLE_LEN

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
    public data object Aes128 : AlgorithmID()
    public data object Aes256 : AlgorithmID()
    public data object Chacha20 : AlgorithmID()

    public fun rustEquals(other: AlgorithmID): Boolean = this == other

    private fun kmDiscriminant(): Int =
        when (this) {
            Aes128 -> 0
            Aes256 -> 1
            Chacha20 -> 2
        }

    public fun toByte(): Byte = kmDiscriminant().toByte()

    public fun toUByte(): UByte = kmDiscriminant().toUByte()

    public fun toShort(): Short = kmDiscriminant().toShort()

    public fun toUShort(): UShort = kmDiscriminant().toUShort()

    public fun toInt(): Int = kmDiscriminant()

    public fun toUInt(): UInt = kmDiscriminant().toUInt()

    public fun toLong(): Long = kmDiscriminant().toLong()

    public fun toULong(): ULong = kmDiscriminant().toULong()
}

/**
 * AES-128.
 */
public val AES_128: Algorithm = Algorithm(keyLen = 16, init = ::aesInit128, newMask = ::aesNewMask, id = AlgorithmID.Aes128)

/**
 * AES-256.
 */
public val AES_256: Algorithm = Algorithm(keyLen = 32, init = ::aesInit256, newMask = ::aesNewMask, id = AlgorithmID.Aes256)

internal fun aesInit128(key: List<UByte>, cpuFeatures: Features): Result<KeyInner, Unspecified> {
    val key1 =
        when (val tryResult = key.tryInto().mapErr({ Unspecified() })) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<KeyInner, Unspecified>(tryResult.errValue())
        }
    val aesKey =
        when (val tryResult = Key.new(KeyBytes.Aes128(key1), cpuFeatures)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<KeyInner, Unspecified>(tryResult.errValue())
        }
    return Result.Ok<KeyInner, Unspecified>(KeyInner.Aes(aesKey))
}

internal fun aesInit256(key: List<UByte>, cpuFeatures: Features): Result<KeyInner, Unspecified> {
    val key1 =
        when (val tryResult = key.tryInto().mapErr({ Unspecified() })) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<KeyInner, Unspecified>(tryResult.errValue())
        }
    val aesKey =
        when (val tryResult = Key.new(KeyBytes.Aes256(key1), cpuFeatures)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<KeyInner, Unspecified>(tryResult.errValue())
        }
    return Result.Ok<KeyInner, Unspecified>(KeyInner.Aes(aesKey))
}

internal fun aesNewMask(key: KeyInner, sample: Sample): UByteArray {
    val aesKey =
        when (key) {
            is KeyInner.Aes -> {
                val (key1) = key
                key1
            }
            else -> error("unreachable")
        }
    return aesKey.newMask(sample)
}

/**
 * ChaCha20.
 */
public val CHACHA20: Algorithm = Algorithm(keyLen = KEY_LEN, init = ::chacha20Init, newMask = ::chacha20NewMask, id = AlgorithmID.Chacha20)

internal fun chacha20Init(key: List<UByte>, cpuFeatures: Features): Result<KeyInner, Unspecified> {
    val chacha20Key: UByteArray =
        when (val tryResult = key.tryInto()) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<KeyInner, Unspecified>(tryResult.errValue())
        }
    return Result.Ok<KeyInner, Unspecified>(
        KeyInner.ChaCha20(
            io.github.kotlinmania.ring.aead.chacha.Key
                .new(chacha20Key),
        ),
    )
}

internal fun chacha20NewMask(key: KeyInner, sample: Sample): UByteArray {
    val chacha20Key =
        when (key) {
            is KeyInner.ChaCha20 -> {
                val (key1) = key
                key1
            }
            else -> error("unreachable")
        }
    return chacha20Key.newMask(sample)
}
