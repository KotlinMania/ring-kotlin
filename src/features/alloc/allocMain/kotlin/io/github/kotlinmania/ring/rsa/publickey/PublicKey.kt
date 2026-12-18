// port-lint: source rsa/public_key.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.rsa.publickey

import io.github.kotlinmania.ring.arithmetic.bigint.Elem
import io.github.kotlinmania.ring.arithmetic.bigint.Storage
import io.github.kotlinmania.ring.arithmetic.bigint.elemExpVartime
import io.github.kotlinmania.ring.arithmetic.bigint.elemMul
import io.github.kotlinmania.ring.arithmetic.bigint.elemMulInto
import io.github.kotlinmania.ring.arithmetic.bigint.fillBeBytes
import io.github.kotlinmania.ring.arithmetic.bigint.fromBeBytesPadded
import io.github.kotlinmania.ring.arithmetic.montgomery.R
import io.github.kotlinmania.ring.arithmetic.montgomery.Unencoded
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.bits.asUsizeBytesRoundedUp
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.debug.writeHexTuple
import io.github.kotlinmania.ring.error.keyrejected.KeyRejected
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.io.der.Tag
import io.github.kotlinmania.ring.io.derwriter.writeAll
import io.github.kotlinmania.ring.io.derwriter.writePositiveInteger
import io.github.kotlinmania.ring.io.positive.Positive
import io.github.kotlinmania.ring.io.writer.TooLongError
import io.github.kotlinmania.ring.limb.LIMB_BYTES
import io.github.kotlinmania.ring.rsa.N
import io.github.kotlinmania.ring.rsa.publicexponent.PublicExponent
import io.github.kotlinmania.ring.rsa.publicmodulus.PublicModulus
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.convert.AsRef
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU64
import io.github.kotlinmania.rustlang.core.num.nonzero.tryFromNonZeroULong
import io.github.kotlinmania.rustlang.core.ops.range.RangeInclusive
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.chunksExactMut
import io.github.kotlinmania.rustlang.core.slice.splitAt
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input

/**
 * An RSA Public Key.
 */
public open class PublicKey(
    internal var inner: Inner,
    public var serialized: List<UByte>,
) : AsRef<List<UByte>> {
    public open fun clone(): PublicKey = PublicKey(inner.clone(), serialized)

    public open fun fmt(f: StringBuilder): Result<Unit, Error> = writeHexTuple(f, "PublicKey", this)

    /**
     * The length, in bytes, of the public modulus.
     *
     * The modulus length is rounded up to a whole number of bytes if its
     * bit length isn't a multiple of 8.
     */
    public open fun modulusLen(): Usize =
        this.inner
            .n()
            .lenBits()
            .asUsizeBytesRoundedUp()

    public open fun inner(): Inner = this.inner

    // Note: Refactor `signature.KeyPair` to get rid of this.
    public override fun asRef(): List<UByte> = this.serialized

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        public fun fromModulusAndExponent(n: Input, e: Input, nMinBits: BitLength<Usize>, nMaxBits: BitLength<Usize>, eMinValue: PublicExponent, cpuFeatures: Features): Result<PublicKey, KeyRejected> {
            val inner =
                when (val tryResult = Inner.fromModulusAndExponent(n, e, nMinBits, nMaxBits, eMinValue, cpuFeatures)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<PublicKey, KeyRejected>(tryResult.errValue())
                }
            val nBytes = n
            val eBytes = e
            // Note: Remove this re-parsing, and stop allocating this here.
            // Instead we should serialize on demand without allocation, from
            // `Modulus.beBytes()` and `Exponent.beBytes()`. Once this is
            // fixed, merge `Inner` back into `PublicKey`.
            val nBytes1 =
                when (val tryResult = Positive.fromBeBytes(nBytes).mapErr({ KeyRejected.unexpectedError() })) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<PublicKey, KeyRejected>(tryResult.errValue())
                }
            val eBytes1 =
                when (val tryResult = Positive.fromBeBytes(eBytes).mapErr({ KeyRejected.unexpectedError() })) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<PublicKey, KeyRejected>(tryResult.errValue())
                }
            val serialized =
                when (
                    val tryResult =
                        writeAll(
                            Tag.Sequence,
                            closure1@{ output ->
                                when (val tryResult = writePositiveInteger(output, nBytes1)) {
                                    is Result.Ok<*, *> -> tryResult.okValue()
                                    is Result.Err<*, *> -> return@closure1 Result.Err<Unit, TooLongError>(tryResult.errValue())
                                }
                                writePositiveInteger(output, eBytes1)
                            },
                        ).mapErr({ KeyRejected.unexpectedError() })
                ) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<PublicKey, KeyRejected>(tryResult.errValue())
                }
            return Result.Ok<PublicKey, KeyRejected>(PublicKey(inner = inner, serialized = serialized))
        }
    }
}

/**
 * `PublicKey` but without any superfluous allocations, optimized for one-shot
 * RSA signature verification.
 */
public open class Inner(
    internal var n: PublicModulus,
    internal var e: PublicExponent,
) {
    public open fun clone(): Inner = Inner(n.clone(), e.clone())

    /**
     * The public modulus.
     */
    public open fun n(): PublicModulus = this.n

    /**
     * The public exponent.
     */
    public open fun e(): PublicExponent = this.e

    /**
     * Calculates base**e (mod n), filling the first part of `outBuffer` with
     * the result.
     *
     * This is constant-time with respect to the value in `base` (only).
     *
     * The result will be a slice of the encoded bytes of the result within
     * `outBuffer`, if successful.
     */
    public open fun exponentiate(base: Input, outBuffer: UByteArray, cpuFeatures: Features): Result<List<UByte>, Unspecified> {
        val n = this.n.value(cpuFeatures)
        // The encoded value of the base must be the same length as the modulus,
        // in bytes.
        if (base.len() != this.n.lenBits().asUsizeBytesRoundedUp()) {
            return Result.Err<List<UByte>, Unspecified>(Unspecified())
        }
        // RFC 8017 Section 5.2.2: RSAVP1.
        // Step 1.
        val s =
            when (val tryResult = Elem.fromBeBytesPadded(base, n)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<List<UByte>, Unspecified>(tryResult.errValue())
            }
        if (s.isZero()) {
            return Result.Err<List<UByte>, Unspecified>(Unspecified())
        }
        // Step 2.
        val m = n.allocZero()
        val m1 = this.exponentiateElem(m, s, cpuFeatures)
        // Step 3.
        return Result.Ok<List<UByte>, Unspecified>(fillBeBytesN(m1, this.n.lenBits(), outBuffer))
    }

    /**
     * Calculates base**e (mod n).
     *
     * This is constant-time with respect to `base` only.
     */
    public open fun exponentiateElem(out: Storage<N>, base: Elem<N, Unencoded>, cpuFeatures: Features): Elem<N, Unencoded> {
        // The exponent was already checked to be at least 3.
        val exponentWithoutLowBit = tryFromNonZeroULong(this.e.value().get() and 1uL.inv()).map { NonZeroU64.newUnchecked(it.get()) }.unwrap()
        // The exponent was already checked to be odd.
        check(exponentWithoutLowBit != this.e.value())
        val n = this.n.value(cpuFeatures)
        val tmp = n.allocZero()
        val baseR: Elem<N, R> = elemMulInto(tmp, this.n.oneRR(), base, n)
        // During RSA public key operations the exponent is almost always either
        // 65537 (0b10000000000000001) or 3 (0b11), both of which have a Hamming
        // weight of 2. The maximum bit length and maximum Hamming weight of the
        // exponent is bounded by the value of `PublicExponent.MAX`.
        val acc = elemExpVartime(out, baseR, exponentWithoutLowBit, n)
        // Now do the multiplication for the low bit and convert out of the Montgomery domain.
        return elemMul(base, acc, n)
    }

    public companion object {
        public fun fromModulusAndExponent(n: Input, e: Input, nMinBits: BitLength<Usize>, nMaxBits: BitLength<Usize>, eMinValue: PublicExponent, cpuFeatures: Features): Result<Inner, KeyRejected> {
            // This is an incomplete implementation of NIST SP800-56Br1 Section
            // 6.4.2.2, "Partial Public-Key Validation for RSA." That spec defers
            // to NIST SP800-89 Section 5.3.3, "(Explicit) Partial Public Key
            // Validation for RSA," "with the caveat that the length of the modulus
            // shall be a length that is specified in this Recommendation." In
            // SP800-89, two different sets of steps are given, one set numbered,
            // and one set lettered. Note: Document this in the end-user
            // documentation for RSA keys.
            val n1 =
                when (val tryResult = PublicModulus.fromBeBytes(n, RangeInclusive(nMinBits, nMaxBits, false), cpuFeatures)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Inner, KeyRejected>(tryResult.errValue())
                }
            val e1 =
                when (val tryResult = PublicExponent.fromBeBytes(e, eMinValue)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Inner, KeyRejected>(tryResult.errValue())
                }
            // If `n` is less than `e` then somebody has probably accidentally swapped
            // them. The largest acceptable `e` is smaller than the smallest acceptable
            // `n`, so no additional checks need to be done.
            // Note: Steps 4 & 5 / Steps d, e, & f are not implemented. This is also the
            // case in most other commonly-used crypto libraries.
            return Result.Ok<Inner, KeyRejected>(Inner(n = n1, e = e1))
        }
    }
}

/**
 * Returns the big-endian representation of `elem` that is
 * the same length as the minimal-length big-endian representation of
 * the modulus `n`.
 *
 * `nBits` must be the bit length of the public modulus `n`.
 */
internal fun fillBeBytesN(elem: Elem<N, Unencoded>, nBits: BitLength<Usize>, out: UByteArray): List<UByte> {
    val nBytes = nBits.asUsizeBytesRoundedUp()
    val nBytesPadded = ((nBytes + (LIMB_BYTES - 1u)) / LIMB_BYTES) * LIMB_BYTES
    val out1 = out.chunksExactMut((out.size + 1).toUsize()).intoRemainder().subList(0, nBytesPadded.toIndex())
    elem.fillBeBytes(out1)
    val (padding, out2) = out1.splitAt(nBytesPadded - nBytes)
    check(padding.all({ b -> b == 0u.toUByte() }))
    return out2
}
