// port-lint: source rsa/padding/pss.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.rsa.padding.pss

import io.github.kotlinmania.ring.Sealed
import io.github.kotlinmania.ring.bb.xorAssignAtStart
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.bits.asUsizeBytesRoundedUp
import io.github.kotlinmania.ring.bits.trySub1
import io.github.kotlinmania.ring.digest.Algorithm
import io.github.kotlinmania.ring.digest.Context
import io.github.kotlinmania.ring.digest.Digest
import io.github.kotlinmania.ring.digest.SHA256
import io.github.kotlinmania.ring.digest.SHA384
import io.github.kotlinmania.ring.digest.SHA512
import io.github.kotlinmania.ring.error.intounspecified.fromUnspecified
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.rand.SecureRandom
import io.github.kotlinmania.ring.rsa.PUBLIC_KEY_PUBLIC_MODULUS_MAX_LEN
import io.github.kotlinmania.ring.rsa.padding.Padding
import io.github.kotlinmania.ring.rsa.padding.RsaEncoding
import io.github.kotlinmania.ring.rsa.padding.Verification
import io.github.kotlinmania.ring.rsa.padding.mgf1
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.num.checkedSub
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.splitAtMut
import io.github.kotlinmania.untrusted.reader.Reader

// Note: Until we implement cargo-semver-checks

/**
 * RSA PSS padding as described in [RFC 3447 Section 8.1].
 *
 * See "`RSA_PSS_ *` Details\" in `ring.signature`s module-level
 * documentation for more details.
 *
 * [RFC 3447 Section 8.1]: https://tools.ietf.org/html/rfc3447#section-8.1
 */
public open class Pss(
    internal var digestAlg: Algorithm,
) : Sealed,
    Padding,
    RsaEncoding,
    Verification {
    override fun toString(): String = "Pss(digestAlg=$digestAlg)"

    public override fun digestAlg(): Algorithm = this.digestAlg

    // Implement padding procedure per EMSA-PSS,
    // https://tools.ietf.org/html/rfc3447#section-9.1.
    public override fun encode(mHash: Digest, mOut: MutableList<UByte>, modBits: BitLength<Int>, rng: SecureRandom): Result<Unit, Unspecified> {
        val metrics =
            when (val tryResult = PSSMetrics.new(this.digestAlg, modBits)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
            }
        // The `mOut` this function fills is the big-endian-encoded value of `m`
        // from the specification, padded to `k` bytes, where `k` is the length
        // in bytes of the public modulus. The spec says "Note that emLen will
        // be one less than k if modBits - 1 is divisible by 8 and equal to k
        // otherwise." In other words we might need to prefix `em` with a
        // leading zero byte to form a correct value of `m`.
        val em =
            if (metrics.topByteMask == 0xffu.toUByte()) {
                mOut[0] = 0u.toUByte()
                mOut.subList(1, mOut.size)
            } else {
                mOut
            }
        check(em.size == metrics.emLen)
        // Steps 1 and 2 are done by the caller to produce `mHash`.
        // Step 3 is done by `PSSMetrics.new()` above.
        val (db, digestTerminator) = em.splitAtMut(metrics.dbLen)
        val separatorPos = db.size - 1 - metrics.sLen
        // Step 4.
        val salt1: List<UByte> =
            run {
                val salt = db.subList((separatorPos + 1), db.size)
                when (val tryResult = rng.fill(salt)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
                }
                // salt
                salt
            }
        // Steps 5 and 6.
        val h = pssDigest(this.digestAlg, mHash, salt1)
        // Step 7.
        ((db).subList(0, separatorPos)).fill(0)
        // ps
        // Step 8.
        db[separatorPos] = 0x01u.toUByte()
        // Steps 9 and 10.
        mgf1(this.digestAlg, h.asRef(), db)
        // Step 11.
        db[0] = db[0] and metrics.topByteMask
        // Step 12.
        run {
            val dstTmp0 = digestTerminator
            val srcTmp0 = h.asRef()
            for (idxTmp0 in srcTmp0.indices) dstTmp0[idxTmp0] = srcTmp0[idxTmp0]
        }
        digestTerminator[metrics.hLen] = 0xbcu.toUByte()
        return Result.Ok<Unit, Unspecified>(Unit)
    }

    // RSASSA-PSS-VERIFY from https://tools.ietf.org/html/rfc3447#section-8.1.2
    // where steps 1, 2(a), and 2(b) have been done for us.
    public override fun verify(mHash: Digest, m: Reader, modBits: BitLength<Int>): Result<Unit, Unspecified> {
        val metrics =
            when (val tryResult = PSSMetrics.new(this.digestAlg, modBits)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
            }
        // RSASSA-PSS-VERIFY Step 2(c). The `m` this function is given is the
        // big-endian-encoded value of `m` from the specification, padded to
        // `k` bytes, where `k` is the length in bytes of the public modulus.
        // The spec. says "Note that emLen will be one less than k if
        // modBits - 1 is divisible by 8 and equal to k otherwise," where `k`
        // is the length in octets of the RSA public modulus `n`. In other
        // words, `em` might have an extra leading zero byte that we need to
        // strip before we start the PSS decoding steps which is an artifact of
        // the `Verification` interface.
        if (metrics.topByteMask == 0xffu.toUByte()) {
            if (when (val tryResult = m.readByte()) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(fromUnspecified(tryResult.errValue()))
                } != 0u.toUByte()
            ) {
                return Result.Err<Unit, Unspecified>(Unspecified())
            }
        }
        val em = m
        // The rest of this function is EMSA-PSS-VERIFY from
        // https://tools.ietf.org/html/rfc3447#section-9.1.2.
        // Steps 1 and 2 are done by the caller to produce `mHash`.
        // Step 3 is done by `PSSMetrics.new()` above.
        // Step 5, out of order.
        val maskedDb =
            when (val tryResult = em.readBytes(metrics.dbLen)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(fromUnspecified(tryResult.errValue()))
            }
        val hHash =
            when (val tryResult = em.readBytes(metrics.hLen)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(fromUnspecified(tryResult.errValue()))
            }
        // Step 4.
        if (when (val tryResult = em.readByte()) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(fromUnspecified(tryResult.errValue()))
            } != 0xbcu.toUByte()
        ) {
            return Result.Err<Unit, Unspecified>(Unspecified())
        }
        // Step 7.
        val db = UByteArray(PUBLIC_KEY_PUBLIC_MODULUS_MAX_LEN) { 0u.toUByte() }
        val db1 = ((db).sliceArray(0 until metrics.dbLen))
        mgf1(this.digestAlg, hHash.asSliceLessSafe(), db1.asList())
        when (
            val tryResult =
                maskedDb.readAll(
                    Unspecified(),
                    closure1@{ maskedBytes ->
                        // Step 6. Check the top bits of first byte are zero.
                        val b =
                            when (val tryResult = maskedBytes.readByte()) {
                                is Result.Ok<*, *> -> tryResult.okValue()
                                is Result.Err<*, *> -> return@closure1 Result.Err(tryResult.errValue())
                            }
                        if (b and metrics.topByteMask.inv() != 0u.toUByte()) {
                            return@closure1 Result.Err(Unspecified())
                        }
                        db1[0] = db1[0] xor b
                        // Step 8.
                        val dbRest = ((db1).sliceArray(1 until db1.size))
                        val maskedBytes1 =
                            when (val tryResult = maskedBytes.readBytes(dbRest.size)) {
                                is Result.Ok<*, *> -> tryResult.okValue()
                                is Result.Err<*, *> -> return@closure1 Result.Err(tryResult.errValue())
                            }
                        xorAssignAtStart(dbRest, maskedBytes1.asSliceLessSafe())
                        Result.Ok<Unit, Unspecified>(Unit)
                    },
                )
        ) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
        }
        // Step 9.
        db1[0] = db1[0] and metrics.topByteMask
        // Step 10.
        val psLen = metrics.psLen
        if (((db1).sliceArray(0 until psLen)).any({ db2 -> db2 != 0u.toUByte() })) {
            return Result.Err<Unit, Unspecified>(Unspecified())
        }
        if (db1[metrics.psLen] != 1u.toUByte()) {
            return Result.Err<Unit, Unspecified>(Unspecified())
        }
        // Step 11.
        val salt = ((db1).sliceArray((db1.size - metrics.sLen) until db1.size))
        // Step 12 and 13.
        val hPrime = pssDigest(this.digestAlg, mHash, salt.asList())
        // Step 14.
        if (hHash.asSliceLessSafe() != hPrime.asRef()) {
            return Result.Err<Unit, Unspecified>(Unspecified())
        }
        return Result.Ok<Unit, Unspecified>(Unit)
    }

    public companion object
}

public open class PSSMetrics(
    public var emLen: Int,
    public var dbLen: Int,
    public var psLen: Int,
    public var sLen: Int,
    public var hLen: Int,
    public var topByteMask: UByte,
) {
    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<PSSMetrics> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "PSSMetrics",
                    fields =
                        listOf(
                            FieldSpec("emLen", 4L, 4L),
                            FieldSpec("dbLen", 4L, 4L),
                            FieldSpec("psLen", 4L, 4L),
                            FieldSpec("sLen", 4L, 4L),
                            FieldSpec("hLen", 4L, 4L),
                            FieldSpec("topByteMask", 1L, 1L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    PSSMetrics(
                        (PrimitiveLayouts.USIZE32).readNative(addr),
                        (PrimitiveLayouts.USIZE32).readNative(addr + 4L),
                        (PrimitiveLayouts.USIZE32).readNative(addr + 8L),
                        (PrimitiveLayouts.USIZE32).readNative(addr + 12L),
                        (PrimitiveLayouts.USIZE32).readNative(addr + 16L),
                        (PrimitiveLayouts.U8).readNative(addr + 20L),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.USIZE32).writeNative(addr, value.emLen)
                    (PrimitiveLayouts.USIZE32).writeNative(addr + 4L, value.dbLen)
                    (PrimitiveLayouts.USIZE32).writeNative(addr + 8L, value.psLen)
                    (PrimitiveLayouts.USIZE32).writeNative(addr + 12L, value.sLen)
                    (PrimitiveLayouts.USIZE32).writeNative(addr + 16L, value.hLen)
                    (PrimitiveLayouts.U8).writeNative(addr + 20L, value.topByteMask)
                },
            )

        public fun typeLayout(): StructTypeLayout<PSSMetrics> = TYPE_LAYOUT

        public fun new(digestAlg: Algorithm, modBits: BitLength<Int>): Result<PSSMetrics, Unspecified> {
            val emBits =
                when (val tryResult = modBits.trySub1()) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<PSSMetrics, Unspecified>(tryResult.errValue())
                }
            val emLen = emBits.asUsizeBytesRoundedUp()
            val leadingZeroBits = (8 * emLen) - emBits.asBits()
            check(leadingZeroBits < 8)
            val topByteMask = ((0xffu.toUByte()).toUInt() shr leadingZeroBits).toUByte()
            val hLen = digestAlg.outputLen()
            // We require the salt length to be equal to the digest length.
            val sLen = hLen
            // Step 3 of both `EMSA - PSS - ENCODE` is `EMSA - PSS - VERIFY` requires that
            // we reject inputs where "emLen < hLen + sLen + 2". The definition of
            // `emBits` in RFC 3447 Sections 9.1.1 and 9.1.2 says `emBits` must be
            // "at least 8hLen + 8sLen + 9". Since 9 bits requires two bytes, these
            // two conditions are equivalent. 9 bits are required as the 0x01
            // before the salt requires 1 bit and the 0xbc after the digest
            // requires 8 bits.
            val dbLen =
                when (val tryResult = (emLen.checkedSub(1 + sLen)?.let { Result.Ok<Int, Unspecified>(it) } ?: Result.Err<Int, Unspecified>(Unspecified()))) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<PSSMetrics, Unspecified>(tryResult.errValue())
                }
            val psLen =
                when (val tryResult = (dbLen.checkedSub(hLen + 1)?.let { Result.Ok<Int, Unspecified>(it) } ?: Result.Err<Int, Unspecified>(Unspecified()))) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<PSSMetrics, Unspecified>(tryResult.errValue())
                }
            check(emBits.asBits() >= (8 * hLen) + (8 * sLen) + 9)
            return Result.Ok<PSSMetrics, Unspecified>(PSSMetrics(emLen = emLen, dbLen = dbLen, psLen = psLen, sLen = sLen, hLen = hLen, topByteMask = topByteMask))
        }
    }
}

internal fun pssDigest(digestAlg: Algorithm, mHash: Digest, salt: List<UByte>): Digest {
    // Fixed prefix.
    val PREFIX_ZEROS: UByteArray = UByteArray(8) { 0u.toUByte() }
    // Encoding step 5 and 6, Verification step 12 and 13.
    val ctx = Context.new(digestAlg)
    ctx.update(PREFIX_ZEROS.asList())
    ctx.update(mHash.asRef())
    ctx.update(salt)
    return ctx.finish()
}

/**
 * RSA PSS padding using SHA-256 for RSA signatures.
 *
 * See
 *                 "`RSA_PSS_ *` Details" in `ring.signature`s module-level
 *                 documentation for more details.
 */
public val RSA_PSS_SHA256: Pss = Pss(digestAlg = SHA256)

/**
 * RSA PSS padding using SHA-384 for RSA signatures.
 *
 * See
 *                 "`RSA_PSS_ *` Details" in `ring.signature`s module-level
 *                 documentation for more details.
 */
public val RSA_PSS_SHA384: Pss = Pss(digestAlg = SHA384)

/**
 * RSA PSS padding using SHA-512 for RSA signatures.
 *
 * See
 *                 "`RSA_PSS_ *` Details" in `ring.signature`s module-level
 *                 documentation for more details.
 */
public val RSA_PSS_SHA512: Pss = Pss(digestAlg = SHA512)
