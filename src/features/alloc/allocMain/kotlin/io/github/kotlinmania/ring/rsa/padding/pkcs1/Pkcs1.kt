// port-lint: source rsa/padding/pkcs1.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.rsa.padding.pkcs1

import io.github.kotlinmania.ring.Sealed
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.bits.asUsizeBytesRoundedUp
import io.github.kotlinmania.ring.digest.Algorithm
import io.github.kotlinmania.ring.digest.Digest
import io.github.kotlinmania.ring.digest.SHA1_FOR_LEGACY_USE_ONLY
import io.github.kotlinmania.ring.digest.SHA256
import io.github.kotlinmania.ring.digest.SHA384
import io.github.kotlinmania.ring.digest.SHA512
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.io.der.Tag
import io.github.kotlinmania.ring.rand.SecureRandom
import io.github.kotlinmania.ring.rsa.PUBLIC_KEY_PUBLIC_MODULUS_MAX_LEN
import io.github.kotlinmania.ring.rsa.padding.Padding
import io.github.kotlinmania.ring.rsa.padding.RsaEncoding
import io.github.kotlinmania.ring.rsa.padding.Verification
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.splitAtMut
import io.github.kotlinmania.untrusted.reader.Reader

/**
 * PKCS#1 1.5 padding as described in [RFC 3447 Section 8.2].
 *
 * See "`RSA_PSS_ *` Details\" in `ring.signature`s module-level
 * documentation for more details.
 *
 * [RFC 3447 Section 8.2]: https://tools.ietf.org/html/rfc3447#section-8.2
 */
public open class Pkcs1(
    internal var digestAlg: Algorithm,
    public var digestinfoPrefix: List<UByte>,
) : Sealed,
    Padding,
    RsaEncoding,
    Verification {
    override fun toString(): String = "Pkcs1(digestAlg=$digestAlg, digestinfoPrefix=$digestinfoPrefix)"

    public override fun digestAlg(): Algorithm = this.digestAlg

    public override fun encode(mHash: Digest, mOut: MutableList<UByte>, modBits: BitLength<Int>, rng: SecureRandom): Result<Unit, Unspecified> {
        pkcs1Encode(this, mHash, mOut)
        return Result.Ok<Unit, Unspecified>(Unit)
    }

    public override fun verify(mHash: Digest, m: Reader, modBits: BitLength<Int>): Result<Unit, Unspecified> {
        // `modBits.asUsizeBytesRoundedUp() <=
        // PUBLIC_KEY_PUBLIC_MODULUS_MAX_LEN`is ensured by`verify_rsa_()`.
        val calculated = MutableList(PUBLIC_KEY_PUBLIC_MODULUS_MAX_LEN) { 0u.toUByte() }
        val calculated1 = calculated.subList(0, modBits.asUsizeBytesRoundedUp())
        pkcs1Encode(this, mHash, calculated1.toMutableList())
        if (!m.readBytesToEnd().asSliceLessSafe().contentEquals(calculated1)) {
            return Result.Err<Unit, Unspecified>(Unspecified())
        }
        return Result.Ok<Unit, Unspecified>(Unit)
    }

    public companion object
}

// Implement padding procedure per EMSA-PKCS1-v15,
// https://tools.ietf.org/html/rfc3447#section-9.2. This is used by both
// verification and signing so it needs to be able to handle moduli of the
// minimum and maximum sizes for both operations.
internal fun pkcs1Encode(pkcs1: Pkcs1, mHash: Digest, mOut: MutableList<UByte>) {
    val em = mOut
    val digestLen = pkcs1.digestinfoPrefix.size + pkcs1.digestAlg.outputLen()
    // The specification requires at least 8 bytes of padding. Since we
    // disallow keys smaller than 1024 bits, this should always be true.
    check(em.size >= digestLen + 11)
    val padLen = em.size - digestLen - 3
    em[0] = 0u.toUByte()
    em[1] = 1u.toUByte()
    for (i in 0 until padLen) {
        em[2 + i] = 0xffu.toUByte()
    }
    em[2 + padLen] = 0u.toUByte()
    val (digestPrefix, digestDst) = ((em).subList(3 + padLen, (em).size)).splitAtMut(pkcs1.digestinfoPrefix.size)
    run {
        val dstTmp0 = digestPrefix
        val srcTmp0 = pkcs1.digestinfoPrefix
        for (idxTmp0 in srcTmp0.indices) dstTmp0[idxTmp0] = srcTmp0[idxTmp0]
    }
    run {
        val dstTmp1 = digestDst
        val srcTmp1 = mHash.asRef()
        for (idxTmp1 in srcTmp1.indices) dstTmp1[idxTmp1] = srcTmp1[idxTmp1]
    }
}

// Intentionally not exposed except internally for signature verification. At a
// minimum, we'd need to create test vectors for signing with it, which we
// don't currently have. But, it's a bad idea to use SHA-1 anyway, so perhaps
// we just won't ever expose it.

/**
 * PKCS#1 1.5 padding using SHA-1 for RSA signatures.
 */
public val RSA_PKCS1_SHA1_FOR_LEGACY_USE_ONLY: Pkcs1 = Pkcs1(digestAlg = SHA1_FOR_LEGACY_USE_ONLY, digestinfoPrefix = SHA1_PKCS1_DIGESTINFO_PREFIX.asList())

/**
 * PKCS#1 1.5 padding using SHA-256 for RSA signatures.
 */
public val RSA_PKCS1_SHA256: Pkcs1 = Pkcs1(digestAlg = SHA256, digestinfoPrefix = SHA256_PKCS1_DIGESTINFO_PREFIX.asList())

/**
 * PKCS#1 1.5 padding using SHA-384 for RSA signatures.
 */
public val RSA_PKCS1_SHA384: Pkcs1 = Pkcs1(digestAlg = SHA384, digestinfoPrefix = SHA384_PKCS1_DIGESTINFO_PREFIX.asList())

/**
 * PKCS#1 1.5 padding using SHA-512 for RSA signatures.
 */
public val RSA_PKCS1_SHA512: Pkcs1 = Pkcs1(digestAlg = SHA512, digestinfoPrefix = SHA512_PKCS1_DIGESTINFO_PREFIX.asList())

public val SHA1_PKCS1_DIGESTINFO_PREFIX: UByteArray = ubyteArrayOf(Tag.Sequence.into(), (8u.toUByte() + 5u.toUByte() + 20u.toUByte()).toUByte(), Tag.Sequence.into(), (2u.toUByte() + 5u.toUByte() + 2u.toUByte()).toUByte(), Tag.Oid.into(), 5u.toUByte(), 0x2bu.toUByte(), 0x0eu.toUByte(), 0x03u.toUByte(), 0x02u.toUByte(), 0x1au.toUByte(), Tag.Null.into(), 0u.toUByte(), Tag.OctetString.into(), 20u.toUByte())

public val SHA256_PKCS1_DIGESTINFO_PREFIX: UByteArray = ubyteArrayOf(Tag.Sequence.into(), (8u.toUByte() + 9u.toUByte() + 32u.toUByte()).toUByte(), Tag.Sequence.into(), (2u.toUByte() + 9u.toUByte() + 2u.toUByte()).toUByte(), Tag.Oid.into(), 9u.toUByte(), 0x60u.toUByte(), 0x86u.toUByte(), 0x48u.toUByte(), 0x01u.toUByte(), 0x65u.toUByte(), 0x03u.toUByte(), 0x04u.toUByte(), 0x02u.toUByte(), 0x01u.toUByte(), Tag.Null.into(), 0u.toUByte(), Tag.OctetString.into(), 32u.toUByte())

public val SHA384_PKCS1_DIGESTINFO_PREFIX: UByteArray = ubyteArrayOf(Tag.Sequence.into(), (8u.toUByte() + 9u.toUByte() + 48u.toUByte()).toUByte(), Tag.Sequence.into(), (2u.toUByte() + 9u.toUByte() + 2u.toUByte()).toUByte(), Tag.Oid.into(), 9u.toUByte(), 0x60u.toUByte(), 0x86u.toUByte(), 0x48u.toUByte(), 0x01u.toUByte(), 0x65u.toUByte(), 0x03u.toUByte(), 0x04u.toUByte(), 0x02u.toUByte(), 0x02u.toUByte(), Tag.Null.into(), 0u.toUByte(), Tag.OctetString.into(), 48u.toUByte())

public val SHA512_PKCS1_DIGESTINFO_PREFIX: UByteArray = ubyteArrayOf(Tag.Sequence.into(), (8u.toUByte() + 9u.toUByte() + 64u.toUByte()).toUByte(), Tag.Sequence.into(), (2u.toUByte() + 9u.toUByte() + 2u.toUByte()).toUByte(), Tag.Oid.into(), 9u.toUByte(), 0x60u.toUByte(), 0x86u.toUByte(), 0x48u.toUByte(), 0x01u.toUByte(), 0x65u.toUByte(), 0x03u.toUByte(), 0x04u.toUByte(), 0x02u.toUByte(), 0x03u.toUByte(), Tag.Null.into(), 0u.toUByte(), Tag.OctetString.into(), 64u.toUByte())
