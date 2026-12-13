// port-lint: source hmac.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.hmac

import io.github.kotlinmania.ring.bb.verifySlicesAreEqual
import io.github.kotlinmania.ring.bb.xorAssign
import io.github.kotlinmania.ring.bb.xorAssignAtStart
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.digest.BlockContext
import io.github.kotlinmania.ring.digest.Digest
import io.github.kotlinmania.ring.digest.FinishError
import io.github.kotlinmania.ring.digest.InputTooLongError
import io.github.kotlinmania.ring.digest.MAX_BLOCK_LEN
import io.github.kotlinmania.ring.digest.MAX_OUTPUT_LEN
import io.github.kotlinmania.ring.digest.SHA1_FOR_LEGACY_USE_ONLY
import io.github.kotlinmania.ring.digest.SHA256
import io.github.kotlinmania.ring.digest.SHA384
import io.github.kotlinmania.ring.digest.SHA512
import io.github.kotlinmania.ring.error.erase
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.hkdf.KeyType
import io.github.kotlinmania.ring.hkdf.Okm
import io.github.kotlinmania.ring.rand.SecureRandom
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.convert.AsRef
import io.github.kotlinmania.rustlang.core.fmt.DebugStruct
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

// HMAC is specified in [RFC 2104].
//
// After a `Key` is constructed, it can be used for multiple signing or
// verification operations. Separating the construction of the key from the
// rest of the HMAC operation allows the per-key precomputation to be done
// only once, instead of it being done in every HMAC operation.
//
// Frequently all the data to be signed in a message is available in a single
// contiguous piece. In that case, the module-level `sign` function can be
// used. Otherwise, if the input is in multiple parts, `Context` should be
// used.
//
// # Examples:
//
// ## Signing a value and verifying it wasn't tampered with
//
// ```kotlin
// import io.github.kotlinmania.rustlang.core.result.Result
// import ring.hmac
// import ring.hmac.HMAC_SHA256
// import ring.hmac.Key
// import ring.hmac.sign
// import ring.hmac.verify
// import ring.rand
// import ring.rand.SystemRandom
//
// val rng = SystemRandom.new()
// val key = when (val tryResult = Key.generate(HMAC_SHA256, rng)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
// val msg = "hello, world"
// val tag = sign(key, msg.encodeToByteArray().map { it.toUByte() })
// // [We give access to the message to an untrusted party, and they give it
// // back to us. We need to verify they didn't tamper with it.]
// when (val tryResult = verify(key, msg.encodeToByteArray().map { it.toUByte() }, tag.asRef())) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
// return Result.Ok(Unit)
// ```
//
// ## Using the one-shot API:
//
// ```kotlin
// import io.github.kotlinmania.rustlang.core.result.Result
// import ring.digest
// import ring.hmac
// import ring.hmac.HMAC_SHA256
// import ring.hmac.Key
// import ring.hmac.sign
// import ring.hmac.verify
// import ring.rand
// import ring.rand.SecureRandom
// import ring.rand.SystemRandom
// import ring.rand.generate
//
// val msg = "hello, world"
// // The sender generates a secure key value and signs the message with it.
// // Note that in a real protocol, a key agreement protocol would be used to
// // derive `keyValue`.
// val rng = SystemRandom.new()
// val keyValue: UByteArray = when (val tryResult = generate(rng)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }.expose()
// val sKey = Key.new(HMAC_SHA256, keyValue.asRef())
// val tag = sign(sKey, msg.encodeToByteArray().map { it.toUByte() })
// // The receiver (somehow!) knows the key value, and uses it to verify the
// // integrity of the message.
// val vKey = Key.new(HMAC_SHA256, keyValue.asRef())
// when (val tryResult = verify(vKey, msg.encodeToByteArray().map { it.toUByte() }, tag.asRef())) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
// return Result.Ok(Unit)
// ```
//
// ## Using the multi-part API:
// ```kotlin
// import io.github.kotlinmania.rustlang.core.result.Result
// import ring.digest
// import ring.hmac
// import ring.hmac.Context
// import ring.hmac.HMAC_SHA384
// import ring.hmac.Key
// import ring.hmac.verify
// import ring.rand
// import ring.rand.SecureRandom
// import ring.rand.SystemRandom
// import ring.rand.generate
//
// val parts = listOf("hello", ", ", "world")
// // The sender generates a secure key value and signs the message with it.
// // Note that in a real protocol, a key agreement protocol would be used to
// // derive `keyValue`.
// val rng = SystemRandom.new()
// var keyValue: UByteArray = when (val tryResult = generate(rng)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }.expose()
// val sKey = Key.new(HMAC_SHA384, keyValue.asRef())
// var sCtx = Context.withKey(sKey)
// for (part in parts) {
//     sCtx.update(part.encodeToByteArray().map { it.toUByte() })
// }
// val tag = sCtx.sign()
// // The receiver (somehow!) knows the key value, and uses it to verify the
// // integrity of the message.
// val vKey = Key.new(HMAC_SHA384, keyValue.asRef())
// val msg = Vec.new()
// for (part1 in parts) {
//     msg.extend(part1.encodeToByteArray().map { it.toUByte() })
// }
// when (val tryResult = verify(vKey, msg.asRef(), tag.asRef())) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
// return Result.Ok(Unit)
// ```
//
// [RFC 2104]: https://tools.ietf.org/html/rfc2104

/**
 * An HMAC algorithm.
 */
public open class Algorithm(
    public var value: io.github.kotlinmania.ring.digest.Algorithm,
) : KeyType {
    public var field0: io.github.kotlinmania.ring.digest.Algorithm
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Algorithm = Algorithm(value)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Algorithm) return false
        if (this.value != other.value) return false
        return true
    }

    override fun hashCode(): Int = this.value.hashCode()

    override fun toString(): String = "Algorithm(value=$value)"

    /**
     * The digest algorithm this HMAC algorithm is based on.
     */
    public open fun digestAlgorithm(): io.github.kotlinmania.ring.digest.Algorithm = this.value

    public override fun len(): Int = this.digestAlgorithm().outputLen()

    public companion object
}

/**
 * HMAC using SHA-1. Obsolete.
 */
public val HMAC_SHA1_FOR_LEGACY_USE_ONLY: Algorithm = Algorithm(SHA1_FOR_LEGACY_USE_ONLY)

/**
 * HMAC using SHA-256.
 */
public val HMAC_SHA256: Algorithm = Algorithm(SHA256)

/**
 * HMAC using SHA-384.
 */
public val HMAC_SHA384: Algorithm = Algorithm(SHA384)

/**
 * HMAC using SHA-512.
 */
public val HMAC_SHA512: Algorithm = Algorithm(SHA512)

/**
 * An HMAC tag.
 *
 * For a given tag `t`, use `t.asRef()` to get the tag value as a byte slice.
 */
public open class Tag(
    public var value: Digest,
) : AsRef<List<UByte>> {
    public var field0: Digest
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Tag = Tag(value)

    override fun toString(): String = "Tag(value=$value)"

    public override fun asRef(): List<UByte> = this.value.asRef()

    public companion object
}

/**
 * A key to use for HMAC signing.
 */
public open class Key(
    public var inner: BlockContext,
    public var outer: BlockContext,
) {
    public open fun clone(): Key = Key(inner, outer)

    public open fun fmt(f: StringBuilder): Result<Unit, Error> =
        run {
            DebugStruct(f, "Key").field("algorithm", this.algorithm().digestAlgorithm()).finish()
            Result.Ok<Unit, Error>(Unit)
        }

    /**
     * The digest algorithm for the key.
     */
    public open fun algorithm(): Algorithm = Algorithm(this.inner.algorithm)

    public open fun sign(data: List<UByte>, cpu: Features): Result<Tag, InputTooLongError<Int>> {
        val ctx = Context.withKey(this)
        ctx.update(data)
        return ctx.trySign(cpu)
    }

    public open fun verify(data: List<UByte>, tag: List<UByte>, cpu: Features): Result<Unit, VerifyError> {
        val computed =
            when (val tryResult = this.sign(data, cpu).mapErr({ VerifyError.InputTooLongError(it) })) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, VerifyError>(tryResult.errValue())
            }
        return verifySlicesAreEqual(computed.asRef(), tag).mapErr({ VerifyError.Mismatch })
    }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        /**
         * Generate an HMAC signing key using the given digest algorithm with a
         * random value generated from `rng`.
         *
         * The key will be `digestAlg.outputLen` bytes long, based on the
         * recommendation in [RFC 2104 Section 3].
         *
         * [RFC 2104 Section 3]: https://tools.ietf.org/html/rfc2104#section-3
         */
        public fun generate(algorithm: Algorithm, rng: SecureRandom): Result<Key, Unspecified> = Key.construct(algorithm, { buf: MutableList<UByte> -> rng.fill(buf) }, features())

        public fun construct(algorithm: Algorithm, fill: (MutableList<UByte>) -> Result<Unit, Unspecified>, cpu: Features): Result<Key, Unspecified> {
            val keyBytes = MutableList((MAX_OUTPUT_LEN).toInt()) { 0u.toUByte() }
            val keyBytes1 = keyBytes.subList(0, algorithm.value.outputLen())
            when (val tryResult = fill(keyBytes1)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Key, Unspecified>(tryResult.errValue())
            }
            return Key.tryNew(algorithm, keyBytes1, cpu).mapErr({ erase<InputTooLongError<Int>>(it) })
        }

        /**
         * Construct an HMAC signing key using the given digest algorithm and key
         * value.
         *
         * `keyValue` should be a value generated using a secure random number
         * generator (e.g. the `keyValue` output by
         * `SealingKey.generateSerializable()`) or derived from a random key by
         * a key derivation function (e.g. `ring.hkdf`). In particular,
         * `keyValue` shouldn't be a password.
         *
         * As specified in RFC 2104, if `keyValue` is shorter than the digest
         * algorithm's block length (as returned by `digest.Algorithm.blockLen()`,
         * not the digest length returned by `digest.Algorithm.outputLen()`) then
         * it will be padded with zeros. Similarly, if it is longer than the block
         * length then it will be compressed using the digest algorithm.
         *
         * You should not use keys larger than the `digestAlg.blockLen` because
         * the truncation described above reduces their strength to only
         * `digestAlg.outputLen * 8` bits. Support for such keys is likely to be
         * removed in a future version of *ring*.
         */
        public fun new(algorithm: Algorithm, keyValue: List<UByte>): Key = Key.tryNew(algorithm, keyValue, features()).mapErr({ erase<InputTooLongError<Int>>(it) }).unwrap()

        public fun tryNew(algorithm: Algorithm, keyValue: List<UByte>, cpuFeatures: Features): Result<Key, InputTooLongError<Int>> {
            val IPAD: UByte = 0x36u.toUByte()
            val OPAD: UByte = 0x5Cu.toUByte()
            val digestAlg = algorithm.value
            val key = Key(inner = BlockContext.new(digestAlg), outer = BlockContext.new(digestAlg))
            val blockLen = digestAlg.blockLen()
            val keyHash: Digest
            val keyValue1 =
                if (keyValue.size <= blockLen) {
                    keyValue
                } else {
                    keyHash =
                        when (val tryResult = Digest.computeFrom(digestAlg, keyValue, cpuFeatures)) {
                            is Result.Ok<*, *> -> tryResult.okValue()
                            is Result.Err<*, *> -> return Result.Err<Key, InputTooLongError<Int>>(tryResult.errValue())
                        }
                    keyHash.asRef()
                }
            val paddedKey = UByteArray((MAX_BLOCK_LEN).toInt()) { IPAD }
            val paddedKey1 = ((paddedKey).sliceArray(0 until blockLen))
            // If the key is shorter than one block then we're supposed to act like
            // it is padded with zero bytes up to the block length. `x ^ 0 == x` so
            // we can just leave the trailing bytes of `paddedKey` untouched.
            xorAssignAtStart(paddedKey1, keyValue1)
            val leftover = key.inner.update(paddedKey1.asList(), cpuFeatures)
            check(leftover.size == 0)
            // Remove the `IPAD` masking, leaving the unmasked padded key, then
            // mask with `OPAD`, all in one step.
            xorAssign(paddedKey1, IPAD xor OPAD)
            val leftover1 = key.outer.update(paddedKey1.asList(), cpuFeatures)
            check(leftover1.size == 0)
            return Result.Ok<Key, InputTooLongError<Int>>(key)
        }

        public fun from(okm: Okm<Algorithm>): Key = Key.construct(okm.len(), { buf: MutableList<UByte> -> okm.fill(buf) }, features()).unwrap()
    }
}

/**
 * A context for multi-step (Init-Update-Finish) HMAC signing.
 *
 * Use `sign` for single-step HMAC signing.
 */
public open class Context(
    public var inner: io.github.kotlinmania.ring.digest.Context,
    public var outer: BlockContext,
) {
    public open fun clone(): Context = Context(inner, outer)

    public open fun fmt(f: StringBuilder): Result<Unit, Error> =
        run {
            DebugStruct(f, "Context").field("algorithm", this.inner.algorithm()).finish()
            Result.Ok<Unit, Error>(Unit)
        }

    /**
     * Updates the HMAC with all the data in `data`. `update` may be called
     * zero or more times until `finish` is called.
     */
    public open fun update(data: List<UByte>) {
        this.inner.update(data)
    }

    /**
     * Finalizes the HMAC calculation and returns the HMAC value. `sign`
     * consumes the context so it cannot be (mis-)used after `sign` has been
     * called.
     *
     * It is generally not safe to implement HMAC verification by comparing
     * the return value of `sign` to a tag. Use `verify` for verification
     * instead.
     */
    public open fun sign(): Tag = this.trySign(features()).mapErr({ erase<InputTooLongError<Int>>(it) }).unwrap()

    public open fun trySign(cpuFeatures: Features): Result<Tag, InputTooLongError<Int>> {
        check(MAX_OUTPUT_LEN < MAX_BLOCK_LEN)
        // Consequently, `numPending` is valid.
        check(this.inner.algorithm() == this.outer.algorithm)
        check(this.inner.algorithm().outputLen() < this.outer.algorithm.blockLen())
        val inner =
            when (val tryResult = this.inner.tryFinish(cpuFeatures)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Tag, InputTooLongError<Int>>(tryResult.errValue())
            }
        val inner1 = inner.asRef()
        val numPending = inner1.size
        val buffer = MutableList((MAX_BLOCK_LEN).toInt()) { 0u.toUByte() }
        run {
            val dstTmp0 = buffer
            val srcTmp0 = inner1
            for (idxTmp0 in srcTmp0.indices) dstTmp0[idxTmp0] = srcTmp0[idxTmp0]
        }
        return this.outer.tryFinish(buffer, numPending, cpuFeatures).map({ Tag(it) }).mapErr({ err ->
            when (err) {
                is FinishError.InputTooLong -> {
                    val (i) = err
                    // Unreachable, as we gave the inner context exactly the
                    // same input we gave the outer context, and
                    // `inner.tryFinish` already succeeded. However, it is
                    // quite difficult to prove this, and we already return
                    // `InputTooLongError`, so just forward it along.
                    i
                }
                is FinishError.PendingNotAPartialBlock -> {
                    // Follows from the assertions above.
                    error("unreachable")
                }
            }
        })
    }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        /**
         * Constructs a new HMAC signing context using the given digest algorithm
         * and key.
         */
        public fun withKey(signingKey: Key): Context =
            Context(
                inner =
                    io.github.kotlinmania.ring.digest.Context
                        .cloneFrom(signingKey.inner),
                outer = signingKey.outer.clone(),
            )
    }
}

/**
 * Calculates the HMAC of `data` using the key `key` in one step.
 *
 * Use `Context` to calculate HMACs where the input is in multiple parts.
 *
 * It is generally not safe to implement HMAC verification by comparing the
 * return value of `sign` to a tag. Use `verify` for verification instead.
 */
public fun sign(key: Key, data: List<UByte>): Tag = key.sign(data, features()).mapErr({ erase<InputTooLongError<Int>>(it) }).unwrap()

/**
 * Calculates the HMAC of `data` using the signing key `key`, and verifies
 * whether the resultant value equals `tag`, in one step.
 *
 * This is logically equivalent to, but more efficient than, constructing a
 * `Key` with the same value as `key` and then using `verify`.
 *
 * The verification will be done in constant time to prevent timing attacks.
 */
public fun verify(key: Key, data: List<UByte>, tag: List<UByte>): Result<Unit, Unspecified> = key.verify(data, tag, features()).mapErr({ Unspecified() })

public sealed class VerifyError {
    // Theoretically somebody could have calculated a valid tag with a gigantic
    // input that we do not support. If we were to support every theoretically
    // valid input length, for *every* digest algorithm, then we could argue
    // that hitting the input length limit implies a mismatch since nobody
    // could have calculated such a tag with the given input.
    public class InputTooLongError internal constructor(
        valueCtorArg: io.github.kotlinmania.ring.digest.InputTooLongError<Int>,
    ) : VerifyError() {
        public var value: io.github.kotlinmania.ring.digest.InputTooLongError<Int> = valueCtorArg
            internal set

        public operator fun component1(): io.github.kotlinmania.ring.digest.InputTooLongError<Int> = this.value

        public fun copy(value: io.github.kotlinmania.ring.digest.InputTooLongError<Int> = this.value): InputTooLongError = InputTooLongError(valueCtorArg = value)

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is InputTooLongError) return false
            if (this.value != other.value) return false
            return true
        }

        override fun hashCode(): Int = this.value.hashCode()

        public companion object {
            public operator fun invoke(
                value: io.github.kotlinmania.ring.digest.InputTooLongError<Int>,
            ): InputTooLongError =
                InputTooLongError(
                    valueCtorArg = value,
                )
        }
    }
    public data object Mismatch : VerifyError()
}
