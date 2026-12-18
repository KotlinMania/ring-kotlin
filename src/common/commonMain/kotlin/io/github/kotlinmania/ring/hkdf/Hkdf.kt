// port-lint: source hkdf.rs
package io.github.kotlinmania.ring.hkdf

import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.hmac.Context
import io.github.kotlinmania.ring.hmac.HMAC_SHA1_FOR_LEGACY_USE_ONLY
import io.github.kotlinmania.ring.hmac.HMAC_SHA256
import io.github.kotlinmania.ring.hmac.HMAC_SHA384
import io.github.kotlinmania.ring.hmac.HMAC_SHA512
import io.github.kotlinmania.ring.hmac.Key
import io.github.kotlinmania.ring.hmac.sign
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.num.checkedAdd
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.slice.splitAtMut
import io.github.kotlinmania.rustlang.core.str.len
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

// HMAC-based Extract-and-Expand Key Derivation Function.
//
// HKDF is specified in [RFC 5869].
//
// [RFC 5869]: https://tools.ietf.org/html/rfc5869

/**
 * An HKDF algorithm.
 */
public open class Algorithm(
    public var value: io.github.kotlinmania.ring.hmac.Algorithm,
) : KeyType {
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

    override fun toString(): String = "Algorithm($value)"

    /**
     * The underlying HMAC algorithm.
     */
    public open fun hmacAlgorithm(): io.github.kotlinmania.ring.hmac.Algorithm = this.value

    public override fun len(): Usize = this.value.digestAlgorithm().outputLen()

    public companion object
}

/**
 * HKDF using HMAC-SHA-1. Obsolete.
 */
public val HKDF_SHA1_FOR_LEGACY_USE_ONLY: Algorithm = Algorithm(HMAC_SHA1_FOR_LEGACY_USE_ONLY)

/**
 * HKDF using HMAC-SHA-256.
 */
public val HKDF_SHA256: Algorithm = Algorithm(HMAC_SHA256)

/**
 * HKDF using HMAC-SHA-384.
 */
public val HKDF_SHA384: Algorithm = Algorithm(HMAC_SHA384)

/**
 * HKDF using HMAC-SHA-512.
 */
public val HKDF_SHA512: Algorithm = Algorithm(HMAC_SHA512)

/**
 * A salt for HKDF operations.
 */
public open class Salt(
    public var value: Key,
) {
    public var field0: Key
        get() = value
        set(v) {
            value = v
        }

    override fun toString(): String = "Salt($value)"

    /**
     * The [HKDF-Extract] operation.
     *
     * [HKDF-Extract]: https://tools.ietf.org/html/rfc5869#section-2.2
     */
    public open fun extract(secret: List<UByte>): Prk {
        // The spec says that if no salt is provided then a key of
        // `digestAlg.outputLen` bytes of zeros is used. But, HMAC keys are
        // already zero-padded to the block length, which is larger than the output
        // length of the extract step (the length of the digest). Consequently the
        // `Key` constructor will automatically do the right thing for a
        // zero-length string.
        val salt = this.value
        val prk = sign(salt, secret)
        return Prk(Key.new(salt.algorithm(), prk.asRef()))
    }

    /**
     * The algorithm used to derive this salt.
     */
    public open fun algorithm(): Algorithm = Algorithm(this.value.algorithm())

    public companion object {
        /**
         * Constructs a new `Salt` with the given value based on the given digest
         * algorithm.
         *
         * Constructing a `Salt` is relatively expensive so it is good to reuse a
         * `Salt` object instead of re-constructing `Salt`s with the same value.
         */
        public fun new(algorithm: Algorithm, value: List<UByte>): Salt = Salt(Key.new(algorithm.value, value))

        public fun from(okm: Okm<Algorithm>): Salt = Salt(Key.from(Okm(prk = okm.prk, info = okm.info, len = okm.len().value, lenCached = okm.lenCached)))
    }
}

/**
 * The length of the OKM (Output Keying Material) for a `Prk.expand()` call.
 */
public interface KeyType {
    /**
     * The length that `Prk.expand()` should expand its input to.
     */
    public fun len(): Usize
}

/**
 * A HKDF PRK (pseudorandom key).
 */
public open class Prk(
    public var value: Key,
) {
    public var field0: Key
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Prk = Prk(value.clone())

    override fun toString(): String = "Prk($value)"

    /**
     * The [HKDF-Expand] operation.
     *
     * [HKDF-Expand]: https://tools.ietf.org/html/rfc5869#section-2.3
     *
     * Fails if (and only if) `len` is too large.
     */
    public open fun <L : KeyType> expand(info: List<List<UByte>>, len: L): RustResult<Okm<L>, Unspecified> {
        val lenCached = len.len()
        if (lenCached > 255u.toUsize() *
            this.value
                .algorithm()
                .digestAlgorithm()
                .outputLen()
        ) {
            return RustResult.Err<Okm<L>, Unspecified>(Unspecified())
        }
        return RustResult.Ok<Okm<L>, Unspecified>(Okm(prk = this, info = info, len = len, lenCached = lenCached))
    }

    public companion object {
        /**
         * Construct a new `Prk` directly with the given value.
         *
         * Usually one can avoid using this. It is useful when the application
         * intentionally wants to leak the PRK secret, e.g. to implement
         * `SSLKEYLOGFILE` functionality.
         */
        public fun newLessSafe(algorithm: Algorithm, value: List<UByte>): Prk = Prk(Key.new(algorithm.hmacAlgorithm(), value))

        public fun from(okm: Okm<Algorithm>): Prk = Prk(Key.from(Okm(prk = okm.prk, info = okm.info, len = okm.len().value, lenCached = okm.lenCached)))
    }
}

/**
 * An HKDF OKM (Output Keying Material)
 *
 * Intentionally not `Clone` or `Copy` as an OKM is generally only safe to
 * use once.
 */
public open class Okm<L : KeyType>(
    public var prk: Prk,
    public var info: List<List<UByte>>,
    internal var len: L,
    public var lenCached: Usize,
) {
    override fun toString(): String = "Okm { prk: $prk, info: $info, len: $len, len_cached: $lenCached }"

    /**
     * The `OkmLength` given to `Prk.expand()`.
     */
    public open fun len(): L = this.len

    /**
     * Fills `out` with the output of the HKDF-Expand operation for the given
     * inputs.
     *
     * Fails if (and only if) the requested output length is larger than 255
     * times the size of the digest algorithm's output. (This is the limit
     * imposed by the HKDF specification due to the way HKDF's counter is
     * constructed.)
     */
    public open fun fill(out: MutableList<UByte>): RustResult<Unit, Unspecified> = fillOkm(this.prk, this.info, out, this.lenCached)

    public companion object
}

internal fun fillOkm(prk: Prk, info: List<List<UByte>>, out: MutableList<UByte>, len: Usize): RustResult<Unit, Unspecified> {
    val out1 = out
    if (out1.size.toUsize() != len) {
        return RustResult.Err<Unit, Unspecified>(Unspecified())
    }
    val digestAlg = prk.value.algorithm().digestAlgorithm()
    check(digestAlg.blockLen() >= digestAlg.outputLen())
    var ctx = Context.withKey(prk.value)
    var n = 1u.toUByte()
    var out2 = out1
    while (true) {
        for (info1 in info) {
            ctx.update(info1)
        }
        ctx.update(listOf(n))
        val t = ctx.sign()
        val t1 = t.asRef()
        // Append `t` to the output.
        out2 =
            if (out2.size.toUsize() < digestAlg.outputLen()) {
                val len1 = out2.size.toUsize()
                run {
                    val srcTmp0 = ((t1).subList(0, len1.toIndex()))
                    check(srcTmp0.size == out2.size) { "source slice length (${srcTmp0.size}) does not match destination slice length (${out2.size})" }
                    for (idxTmp0 in srcTmp0.indices) out2[idxTmp0] = srcTmp0[idxTmp0]
                }
                mutableListOf()
            } else {
                val (thisChunk, rest) = out2.splitAtMut(digestAlg.outputLen())
                run {
                    val srcTmp1 = t1
                    check(srcTmp1.size == thisChunk.size) { "source slice length (${srcTmp1.size}) does not match destination slice length (${thisChunk.size})" }
                    for (idxTmp1 in srcTmp1.indices) thisChunk[idxTmp1] = srcTmp1[idxTmp1]
                }
                rest
            }
        if (out2.isEmpty()) {
            return RustResult.Ok<Unit, Unspecified>(Unit)
        }
        ctx = Context.withKey(prk.value)
        ctx.update(t1)
        n = n.checkedAdd(1u.toUByte())!!
    }
}
