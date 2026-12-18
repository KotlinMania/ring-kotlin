// port-lint: source pbkdf2.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.pbkdf2

import io.github.kotlinmania.ring.bb.verifySlicesAreEqual
import io.github.kotlinmania.ring.bb.xorAssignAtStart
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.digest.InputTooLongError
import io.github.kotlinmania.ring.digest.MAX_OUTPUT_LEN
import io.github.kotlinmania.ring.error.TooMuchOutputRequestedError
import io.github.kotlinmania.ring.error.erase
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.hmac.Context
import io.github.kotlinmania.ring.hmac.HMAC_SHA1_FOR_LEGACY_USE_ONLY
import io.github.kotlinmania.ring.hmac.HMAC_SHA256
import io.github.kotlinmania.ring.hmac.HMAC_SHA384
import io.github.kotlinmania.ring.hmac.HMAC_SHA512
import io.github.kotlinmania.ring.hmac.Key
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.num.checkedAdd
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU32
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.chunks
import io.github.kotlinmania.rustlang.core.slice.chunksExactMut
import io.github.kotlinmania.rustlang.core.slice.chunksMut
import io.github.kotlinmania.rustlang.core.toUsize

// PBKDF2 derivation and verification.
//
// Use `derive` to derive PBKDF2 outputs. Use `verify` to verify secret
// against previously-derived outputs.
//
// PBKDF2 is specified in [RFC 2898 Section 5.2] with test vectors given in
// [RFC 6070]. See also [NIST Special Publication 800-132].
//
// [RFC 2898 Section 5.2]: https://tools.ietf.org/html/rfc2898#section-5.2
// [RFC 6070]: https://tools.ietf.org/html/rfc6070
// [NIST Special Publication 800-132]:
//    http://nvlpubs.nist.gov/nistpubs/Legacy/SP/nistspecialpublication800-132.pdf
//
// # Examples
//
// ## Password Database Example
//
// ```kotlin
// @file:OptIn(ExperimentalUnsignedTypes::class)
//
// import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
// import io.github.kotlinmania.rustlang.core.result.Result
// import io.github.kotlinmania.rustlang.std.num.NonZeroU32
// import ring.digest
// import ring.digest.SHA256_OUTPUT_LEN
// import ring.pbkdf2
// import ring.pbkdf2.Algorithm
// import ring.pbkdf2.PBKDF2_HMAC_SHA256
// import ring.pbkdf2.derive
// import ring.pbkdf2.verify
//
// private val PBKDF2_ALG: Algorithm = PBKDF2_HMAC_SHA256
//
// public typealias Credential = UByteArray
//
// internal fun doctestEntry() {
//     val CREDENTIAL_LEN: Usize = SHA256_OUTPUT_LEN
//     sealed class Error {
//         public data object WrongUsernameOrPassword : Error()
//
//         private fun kmDiscriminant(): Int =
//             when (this) {
//                 WrongUsernameOrPassword -> 0
//             }
//
//         public fun toByte(): Byte = kmDiscriminant().toByte()
//
//         public fun toUByte(): UByte = kmDiscriminant().toUByte()
//
//         public fun toShort(): Short = kmDiscriminant().toShort()
//
//         public fun toUShort(): UShort = kmDiscriminant().toUShort()
//
//         public fun toInt(): Int = kmDiscriminant()
//
//         public fun toUInt(): UInt = kmDiscriminant().toUInt()
//
//         public fun toLong(): Long = kmDiscriminant().toLong()
//
//         public fun toULong(): ULong = kmDiscriminant().toULong()
//
//         public fun toIsize(): Isize = kmDiscriminant().toIsize()
//
//         public fun toUsize(): Usize = kmDiscriminant().toUsize()
//     }
//     open class PasswordDatabase(
//         public var pbkdf2Iterations: NonZeroU32,
//         public var dbSaltComponent: UByteArray,
//         // Normally this would be a persistent database.
//         public var storage: MutableMap<RustAllocString, Credential>,
//     ) {
//         public open fun storePassword(username: String, password: String) {
//             val salt = this.salt(username)
//             val toStore: Credential = UByteArray(CREDENTIAL_LEN.toIndex()) { 0u.toUByte() }
//             derive(PBKDF2_ALG, this.pbkdf2Iterations, salt, password.encodeToByteArray().map { it.toUByte() }, toStore)
//             this.storage.put(RustAllocString.from(username), toStore)
//         }
//
//         public open fun verifyPassword(username: String, attemptedPassword: String): Result<Unit, Error> {
//             return when (val matchVal = this.storage.get(RustAllocString.from(username))) {
//                 null -> Result.Err<Unit, Error>(Error.WrongUsernameOrPassword)
//                 else -> {
//                     val actualPassword = matchVal
//                     val salt = this.salt(username)
//                     verify(PBKDF2_ALG, this.pbkdf2Iterations, salt, attemptedPassword.encodeToByteArray().map { it.toUByte() }, actualPassword).mapErr({ Error.WrongUsernameOrPassword })
//                 }
//             }
//         }
//
//         // The salt should have a user-specific component so that an attacker
//         // cannot crack one password for multiple users in the database. It
//         // should have a database-unique component so that an attacker cannot
//         // crack the same user's password across databases in the unfortunate
//         // but common case that the user has used the same password for
//         // multiple systems.
//         public open fun salt(username: String): Vec<UByte, Global> {
//             val salt = Vec.withCapacity<UByte>(this.dbSaltComponent.size.toUsize() + (username.encodeToByteArray().map { it.toUByte() }).size.toUsize(), PrimitiveLayouts.U8)
//             salt.extend(this.dbSaltComponent)
//             salt.extend(username.encodeToByteArray().map { it.toUByte() })
//             return salt
//         }
//     }
//     fun main() {
//         // Normally these parameters would be loaded from a configuration file.
//         var db = PasswordDatabase(pbkdf2Iterations = NonZeroU32.new(100000)!!, dbSaltComponent = ubyteArrayOf(0xd6u.toUByte(), 0x26u.toUByte(), 0x98u.toUByte(), 0xdau.toUByte(), 0xf4u.toUByte(), 0xdcu.toUByte(), 0x50u.toUByte(), 0x52u.toUByte(), 0x24u.toUByte(), 0xf2u.toUByte(), 0x27u.toUByte(), 0xd1u.toUByte(), 0xfeu.toUByte(), 0x39u.toUByte(), 0x01u.toUByte(), 0x8au.toUByte()), storage = mutableMapOf())
//         db.storePassword("alice", "@74d7]404j|W}6u")
//         // An attempt to log in with the wrong password fails.
//         check(db.verifyPassword("alice", "wrong password").isErr())
//         // Normally there should be an expoentially-increasing delay between
//         // attempts to further protect against online attacks.
//         // An attempt to log in with the right password succeeds.
//         check(db.verifyPassword("alice", "@74d7]404j|W}6u").isOk())
//     }
// }
// ```

/**
 * A PBKDF2 algorithm.
 */
public open class Algorithm(
    public var value: io.github.kotlinmania.ring.hmac.Algorithm,
) {
    public var field0: io.github.kotlinmania.ring.hmac.Algorithm
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Algorithm = Algorithm(value.clone())

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Algorithm) return false
        if (this.value != other.value) return false
        return true
    }

    override fun hashCode(): Int = this.value.hashCode()

    public companion object
}

/**
 * PBKDF2 using HMAC-SHA1.
 */
public val PBKDF2_HMAC_SHA1: Algorithm = Algorithm(HMAC_SHA1_FOR_LEGACY_USE_ONLY)

/**
 * PBKDF2 using HMAC-SHA256.
 */
public val PBKDF2_HMAC_SHA256: Algorithm = Algorithm(HMAC_SHA256)

/**
 * PBKDF2 using HMAC-SHA384.
 */
public val PBKDF2_HMAC_SHA384: Algorithm = Algorithm(HMAC_SHA384)

/**
 * PBKDF2 using HMAC-SHA512.
 */
public val PBKDF2_HMAC_SHA512: Algorithm = Algorithm(HMAC_SHA512)

/**
 * Fills `out` with the key derived using PBKDF2 with the given inputs.
 *
 * Do not use `derive` as part of verifying a secret; use `verify` instead, to
 * minimize the effectiveness of timing attacks.
 *
 * `out.len()` must be no larger than the digest length * (2**32 - 1), per the
 * PBKDF2 specification.
 *
 * | Parameter   | RFC 2898 Section 5.2 Term
 * |-------------|-------------------------------------------
 * | digestAlg  | PRF (HMAC with the given digest algorithm)
 * | iterations  | c (iteration count)
 * | salt        | S (salt)
 * | secret      | P (password)
 * | out         | dk (derived key)
 * | out.len()   | dkLen (derived key length)
 *
 * # Panics
 *
 * Panics if `out.len()> UInt.MAX * digestAlg.outputLen()`, where
 * `digestAlg` is the underlying HMAC/digest algorithm.
 *
 * Panics if `salt` is so astronomically gigantic that it isn't a valid input
 * to the underlying digest function.
 *
 * Panics if `secret` is so astronomically gigantic that it isn't a valid
 * input to the underlying digest function.
 */
public fun derive(algorithm: Algorithm, iterations: NonZeroU32, salt: List<UByte>, secret: List<UByte>, out: MutableList<UByte>) {
    val cpu = features()
    tryDerive(algorithm, iterations, salt, secret, out, cpu).mapErr({ erase<DeriveError>(it) }).unwrap()
}

internal fun tryDerive(algorithm: Algorithm, iterations: NonZeroU32, salt: List<UByte>, secret: List<UByte>, out: MutableList<UByte>, cpu: Features): Result<Unit, DeriveError> {
    val digestAlg = algorithm.value.digestAlgorithm()
    val outputLen = digestAlg.outputLen()
    // This implementation's performance is asymptotically optimal as described
    // in https://jbp.io/2015/08/11/pbkdf2-performance-matters/. However, it
    // hasn't been optimized to the same extent as fastpbkdf2. In particular,
    // this implementation is probably doing a lot of unnecessary copying.
    val secret1 =
        when (val tryResult = Key.tryNew(algorithm.value, secret, cpu).mapErr(DeriveError::secretTooLong)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, DeriveError>(tryResult.errValue())
        }
    // Clear |out|.
    out.fill(0u.toUByte())
    var idx: UInt = 0u
    val outLen = out.size.toUsize()
    for (chunk in out.chunksMut(outputLen)) {
        idx =
            when (val tryResult = (idx.checkedAdd(1u)?.let { Result.Ok<UInt, DeriveError>(it) } ?: Result.Err<UInt, DeriveError>(DeriveError.tooMuchOutputRequested(TooMuchOutputRequestedError.new(outLen))))) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, DeriveError>(tryResult.errValue())
            }
        // If the salt is too long, then we'll detect this on the first
        // iteration before we've written any output.
        when (val tryResult = deriveBlock(secret1, iterations, salt, idx, chunk, cpu).mapErr(DeriveError::saltTooLong)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, DeriveError>(tryResult.errValue())
        }
    }
    return Result.Ok<Unit, DeriveError>(Unit)
}

internal fun deriveBlock(secret: Key, iterations: NonZeroU32, salt: List<UByte>, idx: UInt, out: MutableList<UByte>, cpu: Features): Result<Unit, InputTooLongError> {
    val ctx = Context.withKey(secret)
    ctx.update(salt)
    ctx.update(
        run {
            val rawBits = idx
            ubyteArrayOf((rawBits shr 24).toUByte(), (rawBits shr 16).toUByte(), (rawBits shr 8).toUByte(), rawBits.toUByte())
        }.asList(),
    )
    var u =
        when (val tryResult = ctx.trySign(cpu)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, InputTooLongError>(tryResult.errValue())
        }
    var remaining: UInt = iterations.get()
    while (true) {
        xorAssignAtStart(out, u.asRef())
        if (remaining == 1u) {
            break
        }
        remaining -= 1u
        // This will not fail, because the output of HMAC is never too long to
        // be an input for the same algorithm, but we can't prove that with
        // only locally-available information.
        u =
            when (val tryResult = secret.sign(u.asRef(), cpu)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, InputTooLongError>(tryResult.errValue())
            }
    }
    return Result.Ok<Unit, InputTooLongError>(Unit)
}

public sealed class DeriveError {
    public data class SecretTooLong(
        public var value: InputTooLongError,
    ) : DeriveError()
    public data class SaltTooLong(
        public var value: InputTooLongError,
    ) : DeriveError()
    public data class TooMuchOutputRequested(
        public var value: TooMuchOutputRequestedError,
    ) : DeriveError()

    public companion object {
        public fun secretTooLong(value: InputTooLongError): DeriveError = DeriveError.SecretTooLong(value)

        public fun saltTooLong(value: InputTooLongError): DeriveError = DeriveError.SaltTooLong(value)

        public fun tooMuchOutputRequested(value: TooMuchOutputRequestedError): DeriveError = DeriveError.TooMuchOutputRequested(value)
    }
}

public sealed class VerifyError {
    public data class Mismatch(
        public var value: Unit,
    ) : VerifyError()
    public data class SecretTooLong(
        public var value: InputTooLongError,
    ) : VerifyError()
    public data class SaltTooLong(
        public var value: InputTooLongError,
    ) : VerifyError()
    public data class PreviouslyDerivedEmpty(
        public var value: Usize,
    ) : VerifyError()

    public companion object {
        public fun mismatch(value: Unit): VerifyError = VerifyError.Mismatch(value)

        public fun secretTooLong(value: InputTooLongError): VerifyError = VerifyError.SecretTooLong(value)

        public fun saltTooLong(value: InputTooLongError): VerifyError = VerifyError.SaltTooLong(value)

        public fun previouslyDerivedEmpty(value: Usize): VerifyError = VerifyError.PreviouslyDerivedEmpty(value)
    }
}

/**
 * Verifies that a previously-derived (e.g., using `derive`) PBKDF2 value
 * matches the PBKDF2 value derived from the other inputs.
 *
 * The comparison is done in constant time to prevent timing attacks. The
 * comparison will fail if `previouslyDerived` is empty (has a length of
 * zero).
 *
 * | Parameter                  | RFC 2898 Section 5.2 Term
 * |----------------------------|--------------------------------------------
 * | digestAlg                 | PRF (HMAC with the given digest algorithm).
 * | `iterations`               | c (iteration count)
 * | `salt`                     | S (salt)
 * | `secret`                   | P (password)
 * | `previouslyDerived`       | dk (derived key)
 * | `previouslyDerived.len()` | dkLen (derived key length)
 */
public fun verify(algorithm: Algorithm, iterations: NonZeroU32, salt: List<UByte>, secret: List<UByte>, previouslyDerived: List<UByte>): Result<Unit, Unspecified> {
    val cpu = features()
    return tryVerify(algorithm, iterations, salt, secret, previouslyDerived, cpu).mapErr({ erase<VerifyError>(it) })
}

internal fun tryVerify(algorithm: Algorithm, iterations: NonZeroU32, salt: List<UByte>, secret: List<UByte>, previouslyDerived: List<UByte>, cpu: Features): Result<Unit, VerifyError> {
    val digestAlg = algorithm.value.digestAlgorithm()
    if (previouslyDerived.isEmpty()) {
        return Result.Err<Unit, VerifyError>(VerifyError.previouslyDerivedEmpty(0u.toUsize()))
    }
    val derivedBuf = UByteArray(MAX_OUTPUT_LEN.toIndex()) { 0u.toUByte() }
    val outputLen = digestAlg.outputLen()
    val secret1 =
        when (val tryResult = Key.tryNew(algorithm.value, secret, cpu).mapErr(VerifyError::secretTooLong)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, VerifyError>(tryResult.errValue())
        }
    var idx: UInt = 0u
    var matches = 1
    for (previouslyDerivedChunk in previouslyDerived.chunks(outputLen)) {
        idx =
            when (
                val tryResult = (
                    idx.checkedAdd(1u)?.let { Result.Ok<UInt, VerifyError>(it) } ?: Result.Err<UInt, VerifyError>(
                        run {
                            // `previouslyDerived` is so gigantic that PBKDF2 couldn't
                            // have been used to compute it.
                            VerifyError.mismatch(Unit)
                        },
                    )
                )
            ) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, VerifyError>(tryResult.errValue())
            }
        val derivedChunk = derivedBuf.chunksExactMut((derivedBuf.size + 1).toUsize()).intoRemainder().subList(0, previouslyDerivedChunk.size)
        derivedChunk.fill(0u.toUByte())
        when (val tryResult = deriveBlock(secret1, iterations, salt, idx, derivedChunk, cpu).mapErr(VerifyError::saltTooLong)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, VerifyError>(tryResult.errValue())
        }
        // Note: This isn't fully constant-time-safe. Note: Fix that.
        val currentBlockMatches =
            if (verifySlicesAreEqual(derivedChunk, previouslyDerivedChunk).isOk()) {
                1
            } else {
                0
            }
        matches = matches and currentBlockMatches
    }
    if (matches == 0) {
        return Result.Err<Unit, VerifyError>(VerifyError.mismatch(Unit))
    }
    return Result.Ok<Unit, VerifyError>(Unit)
}
